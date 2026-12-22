package ma.gymapp.service;

import jakarta.persistence.EntityManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import ma.gymapp.dao.UserDao;
import ma.gymapp.model.User;
import ma.gymapp.model.UserProfile;
import ma.gymapp.util.Passwords;

/** Comptes et profils. */
public class UserService {
    public static final List<String> GOALS = List.of("Forme", "Perte de poids", "Prise de muscle");
    public static final List<String> LEVELS = List.of("Débutant", "Intermédiaire", "Avancé");

    private final UserDao userDao = new UserDao();
    private String adminEmail;

    /** Crée le compte administrateur au premier démarrage. */
    public void createAdmin(EntityManager em, Properties config) {
        adminEmail = config.getProperty("admin.email");
        if (userDao.findByEmail(em, adminEmail) != null) return;

        Map<String, String> form = new HashMap<>();
        form.put("name", "Administrateur");
        form.put("email", adminEmail);
        form.put("password", config.getProperty("admin.password"));
        User admin = register(em, form);
        admin.setRole("ADMIN");
    }

    public User register(EntityManager em, Map<String, String> form) {
        String email = Inputs.email(form);
        if (userDao.findByEmail(em, email) != null) throw new AppException(409, "Cet email est déjà utilisé.");

        User user = new User();
        user.setName(Inputs.text(form, "name", 100));
        user.setEmail(email);
        user.setPassword(Passwords.hash(Inputs.password(form)));
        user.setRole("USER");

        UserProfile profile = new UserProfile();
        profile.setFitnessGoal("Forme");
        profile.setActivityLevel("Débutant");
        profile.setUser(user);
        user.setProfile(profile);

        em.persist(user); // Le profil est enregistré en même temps par cascade.
        return user;
    }

    public User login(EntityManager em, Map<String, String> form) {
        String email = Inputs.text(form, "email", 150).toLowerCase();
        if (email.equals("admin")) email = adminEmail;

        User user = userDao.findByEmail(em, email);
        if (user == null) throw new AppException(401, "Ce compte n'existe pas.");
        if (!Passwords.matches(form.getOrDefault("password", ""), user.getPassword())) {
            throw new AppException(401, "Mot de passe incorrect.");
        }
        return user;
    }

    public void updateProfile(User user, Map<String, String> form) {
        UserProfile profile = user.getProfile();
        profile.setAge(Inputs.integer(form, "age", 12, 100));
        profile.setHeight(Inputs.decimal(form, "height", 100, 250));
        profile.setWeight(Inputs.decimal(form, "weight", 25, 300));
        profile.setFitnessGoal(Inputs.choice(form, "fitnessGoal", GOALS));
        profile.setActivityLevel(Inputs.choice(form, "activityLevel", LEVELS));
    }

    public List<User> list(EntityManager em) {
        return userDao.findAll(em);
    }

    /** Crée un compte, ou le modifie si le formulaire contient un id. */
    public void save(EntityManager em, Map<String, String> form) {
        if (form.getOrDefault("id", "").isEmpty()) register(em, form);
        else update(em, form);
    }

    private void update(EntityManager em, Map<String, String> form) {
        User user = find(em, form);
        String email = Inputs.email(form);
        User sameEmail = userDao.findByEmail(em, email);
        if (sameEmail != null && sameEmail != user) throw new AppException(409, "Cet email est déjà utilisé.");

        user.setName(Inputs.text(form, "name", 100));
        user.setEmail(email);
        // Un mot de passe vide signifie : garder l'ancien.
        if (!form.getOrDefault("password", "").isEmpty()) {
            user.setPassword(Passwords.hash(Inputs.password(form)));
        }
    }

    public void delete(EntityManager em, Map<String, String> form, User admin) {
        User user = find(em, form);
        if (user == admin) throw new AppException(400, "Vous ne pouvez pas supprimer votre propre compte.");
        em.remove(user); // Le profil, les plans et le suivi sont supprimés par cascade.
    }

    private User find(EntityManager em, Map<String, String> form) {
        User user = em.find(User.class, Inputs.id(form));
        if (user == null) throw new AppException(404, "Utilisateur introuvable.");
        return user;
    }
}
