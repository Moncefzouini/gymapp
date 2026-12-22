package ma.gymapp.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import ma.gymapp.ai.GeminiClient;
import ma.gymapp.dao.JpaUtil;
import ma.gymapp.model.User;
import ma.gymapp.page.*;
import ma.gymapp.service.AppException;
import ma.gymapp.service.PlanService;
import ma.gymapp.service.ProgressService;
import ma.gymapp.service.UserService;

/** Reçoit toutes les requêtes : GET affiche une page, POST exécute une action. */
public class WebHandler implements HttpHandler {
    private final JpaUtil jpa;
    private final UserService userService = new UserService();
    private final ProgressService progressService = new ProgressService();
    private final PlanService planService;

    /** Sessions ouvertes : jeton du cookie -> session. */
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public WebHandler(JpaUtil jpa, Properties config) {
        this.jpa = jpa;
        this.planService = new PlanService(new GeminiClient(config));

        EntityManager em = jpa.open();
        em.getTransaction().begin();
        userService.createAdmin(em, config);
        em.getTransaction().commit();
        em.close();
    }

    /** Une requête = une transaction : tout est enregistré, ou rien. */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        boolean isAction = exchange.getRequestMethod().equals("POST");
        Session session = findSession(exchange);
        EntityManager em = jpa.open();
        try {
            em.getTransaction().begin();
            if (isAction) {
                Map<String, String> form = readForm(exchange);
                String nextPage = doAction(path, form, session, em, exchange);
                em.getTransaction().commit();
                redirect(exchange, nextPage);
            } else {
                Map<String, String> params = readValues(exchange.getRequestURI().getRawQuery());
                String html = showPage(path, params, session, em);
                em.getTransaction().commit();
                send(exchange, 200, html);
            }
        } catch (AppException e) {
            if (path.equals("/login") || path.equals("/register")) {
                send(exchange, e.getStatus(), LoginPage.show(path.equals("/register"), e.getMessage()));
            } else if (isAction && session != null) {
                // On retourne sur la page du formulaire, qui affichera l'erreur : /progress/save -> /progress
                session.error = e.getMessage();
                redirect(exchange, "/" + path.split("/")[1]);
            } else {
                send(exchange, e.getStatus(), LoginPage.show(false, e.getMessage()));
            }
        } catch (Exception e) {
            e.printStackTrace();
            send(exchange, 500, LoginPage.show(false, "Erreur interne. Réessayez plus tard."));
        } finally {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            em.close();
            exchange.close();
        }
    }

    // ---------- Pages (GET) ----------

    private String showPage(String path, Map<String, String> params, Session session, EntityManager em) {
        User user = connectedUser(session, em);
        if (user == null) return LoginPage.show(path.equals("/register"), "");
        if (user.getRole().equals("ADMIN")) return UsersPage.show(user, session, userService.list(em), params);

        switch (path) {
            case "/workouts": return WorkoutsPage.show(user, session, planService.listWorkouts(em, user), params);
            case "/meals": return MealsPage.show(user, session, planService.listMeals(em, user), params);
            case "/progress": return ProgressPage.show(user, session, progressService.list(em, user), params);
            case "/profile": return ProfilePage.show(user, session);
            default: return DashboardPage.show(user, session,
                    planService.listWorkouts(em, user), planService.listMeals(em, user), progressService.list(em, user));
        }
    }

    // ---------- Actions (POST) : chacune renvoie l'adresse de la page suivante ----------

    private String doAction(String path, Map<String, String> form, Session session, EntityManager em, HttpExchange exchange) {
        if (path.equals("/login")) {
            openSession(exchange, userService.login(em, form));
            return "/";
        }
        if (path.equals("/register")) {
            openSession(exchange, userService.register(em, form));
            return "/profile";
        }
        if (path.equals("/logout")) {
            sessions.remove(readCookie(exchange));
            return "/";
        }

        User user = connectedUser(session, em);
        if (user == null) throw new AppException(401, "Veuillez vous connecter.");
        if (path.equals("/theme")) {
            // Passe du mode sombre au mode clair (ou l'inverse), puis revient sur la même page
            session.light = !session.light;
            String back = form.getOrDefault("back", "/");
            return back.startsWith("/") && !back.startsWith("//") ? back : "/";
        }
        if (user.getRole().equals("ADMIN")) return doAdminAction(path, form, session, user, em);
        return doUserAction(path, form, session, user, em);
    }

    private String doAdminAction(String path, Map<String, String> form, Session session, User admin, EntityManager em) {
        switch (path) {
            case "/users/save":
                userService.save(em, form);
                session.message = "Utilisateur enregistré.";
                return "/users";
            case "/users/delete":
                userService.delete(em, form, admin);
                session.message = "Utilisateur supprimé.";
                return "/users";
            default: throw new AppException(404, "Action introuvable.");
        }
    }

    private String doUserAction(String path, Map<String, String> form, Session session, User user, EntityManager em) {
        switch (path) {
            case "/profile":
                userService.updateProfile(user, form);
                session.message = "Profil enregistré.";
                return "/profile";
            case "/workouts/generate":
                generate(session, () -> planService.generateWorkout(em, user, form));
                session.message = "Votre programme est prêt.";
                return "/workouts";
            case "/workouts/delete-day":
                planService.deleteWorkoutDay(em, user, form);
                session.message = "Jour supprimé.";
                return "/workouts";
            case "/meals/generate":
                generate(session, () -> planService.generateMeals(em, user));
                session.message = "Votre menu est prêt.";
                return "/meals";
            case "/progress/save":
                progressService.save(em, user, form);
                session.message = "Mesure enregistrée.";
                return "/progress";
            case "/progress/delete":
                progressService.delete(em, user, form);
                session.message = "Mesure supprimée.";
                return "/progress";
            default: throw new AppException(404, "Action introuvable.");
        }
    }

    /** Lance un appel à l'IA, sauf si un autre est déjà en cours pour cet utilisateur. */
    private void generate(Session session, Runnable action) {
        if (session.generating) throw new AppException(409, "Une génération est déjà en cours. Patientez puis rechargez la page.");
        session.generating = true;
        try {
            action.run();
        } finally {
            session.generating = false;
        }
    }

    // ---------- Session ----------

    /** Crée un jeton impossible à deviner et l'envoie dans un cookie valable 2 heures. */
    private void openSession(HttpExchange exchange, User user) {
        String token = UUID.randomUUID().toString();
        sessions.put(token, new Session(user.getId()));
        exchange.getResponseHeaders().add("Set-Cookie",
                "GYMSESSION=" + token + "; HttpOnly; SameSite=Strict; Path=/; Max-Age=7200");
    }

    private Session findSession(HttpExchange exchange) {
        return sessions.get(readCookie(exchange));
    }

    private User connectedUser(Session session, EntityManager em) {
        return session == null ? null : em.find(User.class, session.userId);
    }

    private String readCookie(HttpExchange exchange) {
        String cookies = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookies == null) return "";
        for (String cookie : cookies.split("; ")) {
            if (cookie.startsWith("GYMSESSION=")) return cookie.substring("GYMSESSION=".length());
        }
        return "";
    }

    // ---------- Lecture et envoi ----------

    private Map<String, String> readForm(HttpExchange exchange) throws IOException {
        return readValues(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
    }

    /** Lit un texte de la forme nom=valeur&nom=valeur. */
    private Map<String, String> readValues(String text) {
        Map<String, String> values = new HashMap<>();
        if (text == null) return values;
        for (String pair : text.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) values.put(parts[0], URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
        }
        return values;
    }

    private void send(HttpExchange exchange, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        // Le navigateur refuse tout script : protection contre l'injection de code.
        exchange.getResponseHeaders().set("Content-Security-Policy", "script-src 'none'");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }

    /** Demande au navigateur d'ouvrir une autre page. */
    private void redirect(HttpExchange exchange, String page) throws IOException {
        exchange.getResponseHeaders().set("Location", page);
        exchange.sendResponseHeaders(303, -1);
    }
}
