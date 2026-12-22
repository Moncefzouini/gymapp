package ma.gymapp.page;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import ma.gymapp.model.User;
import ma.gymapp.web.Session;

/** Outils communs à toutes les pages, et cadre de l'application (menu, titre, message). */
public class Html {
    /** Empêche un texte saisi par quelqu'un d'être lu comme du HTML. */
    public static String esc(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    public static String icon(String name) {
        return "<svg class=\"ico\"><use href=\"/icons.svg#" + name + "\"/></svg>";
    }

    /** 66.4 devient 66,4 et 168.0 devient 168. */
    public static String number(double value) {
        return new DecimalFormat("0.#", new DecimalFormatSymbols(Locale.FRANCE)).format(value);
    }

    public static String date(Date date) {
        return new SimpleDateFormat("dd/MM/yyyy").format(date);
    }

    public static String empty(String icon, String text) {
        return "<div class=\"empty\">" + icon(icon) + text + "</div>";
    }

    /** Une option de liste déroulante. */
    public static String option(String value, String label, boolean selected) {
        return "<option value=\"" + value + "\"" + (selected ? " selected" : "") + ">" + label + "</option>";
    }

    /** Bouton de suppression en deux temps : un premier clic ouvre la balise details, le second confirme. */
    public static String deleteButton(String action, String hiddenFields, String label) {
        return """
            <details class="confirm">
              <summary class="btn btn-small btn-delete">%s%s</summary>
              <form method="post" action="%s">%s<button class="btn btn-small">Confirmer</button></form>
            </details>""".formatted(icon("trash"), label, action, hiddenFields);
    }

    public static String hidden(String name, Object value) {
        return "<input type=\"hidden\" name=\"" + name + "\" value=\"" + value + "\">";
    }

    /** Début et fin communs à tous les documents HTML. */
    public static String document(String body) {
        return document(body, false);
    }

    /** Même chose, en mode clair si light est vrai. */
    public static String document(String body, boolean light) {
        return """
            <!DOCTYPE html>
            <html lang="fr">
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
              <title>GymApp — Votre coach fitness</title>
              <link rel="stylesheet" href="/style.css">
              <link rel="icon" href="/icons.svg">
            </head>
            <body""" + (light ? " class=\"light\"" : "") + ">\n" + body + "\n</body>\n</html>";
    }

    /** Le cadre de l'application : menu à gauche, titre et contenu à droite. */
    public static String page(User user, Session session, String path, String title, String content) {
        String menu;
        if (user.getRole().equals("ADMIN")) {
            menu = link("/users", "users", "Utilisateurs", path);
        } else {
            menu = link("/", "home", "Tableau de bord", path)
                    + link("/workouts", "dumbbell", "Entraînements", path)
                    + link("/meals", "meal", "Nutrition", path)
                    + link("/progress", "chart", "Suivi", path)
                    + link("/profile", "user", "Profil", path);
        }
        return document(message(session) + """
            <div class="shell">
              <aside class="sidebar">
                <div class="logo"><span class="logo-mark">%s</span>Gym<b>App</b></div>
                <nav>%s</nav>
                <div class="account">
                  <span class="avatar">%s</span>
                  <div class="account-text"><p>%s</p><p class="muted small">%s</p></div>
                  <form method="post" action="/theme">%s<button class="icon-btn" title="%s">%s</button></form>
                  <form method="post" action="/logout"><button class="icon-btn" title="Se déconnecter">%s</button></form>
                </div>
              </aside>
              <main class="workspace">
                <header class="topbar"><h1>%s</h1></header>
                <section class="page">%s</section>
              </main>
            </div>""".formatted(icon("dumbbell"), menu, esc(user.getName().substring(0, 1).toUpperCase()),
                esc(user.getName()), esc(user.getEmail()),
                hidden("back", path), session.light ? "Mode sombre" : "Mode clair", icon(session.light ? "moon" : "sun"),
                icon("logout"), title, content), session.light);
    }

    private static String link(String address, String icon, String label, String path) {
        String active = address.equals(path) ? " class=\"active\"" : "";
        return "<a href=\"" + address + "\"" + active + ">" + icon(icon) + "<span>" + label + "</span></a>";
    }

    /** Le message de la dernière action. Il est effacé pour n'apparaître qu'une fois. */
    private static String message(Session session) {
        String html = "";
        if (!session.error.isEmpty()) html = "<div class=\"notice error\">" + esc(session.error) + "</div>";
        else if (!session.message.isEmpty()) html = "<div class=\"notice\">" + esc(session.message) + "</div>";
        session.error = "";
        session.message = "";
        return html;
    }
}
