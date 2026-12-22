package ma.gymapp.service;

import jakarta.persistence.EntityManager;
import java.sql.Date;
import java.util.List;
import java.util.Map;
import ma.gymapp.model.ProgressTracker;
import ma.gymapp.model.User;

/** Mesures de suivi : poids, calories, séances. */
public class ProgressService {
    /** Les mesures de l'utilisateur, de la plus récente à la plus ancienne. */
    public List<ProgressTracker> list(EntityManager em, User user) {
        return em.createQuery("SELECT p FROM ProgressTracker p WHERE p.user = :user ORDER BY p.date DESC, p.id DESC", ProgressTracker.class)
                .setParameter("user", user)
                .getResultList();
    }

    /** Ajoute une mesure, ou la modifie si le formulaire contient un id. */
    public void save(EntityManager em, User user, Map<String, String> form) {
        ProgressTracker entry;
        if (form.getOrDefault("id", "").isEmpty()) {
            entry = new ProgressTracker();
            entry.setUser(user);
        } else {
            entry = find(em, user, form);
        }

        try {
            entry.setDate(Date.valueOf(form.get("date")));
        } catch (IllegalArgumentException e) {
            throw new AppException(400, "Date invalide.");
        }
        entry.setWeight(Inputs.decimal(form, "weight", 25, 300));
        entry.setCaloriesConsumed(Inputs.integer(form, "caloriesConsumed", 0, 15000));
        entry.setWorkoutsCompleted(Inputs.integer(form, "workoutsCompleted", 0, 10));
        String notes = form.getOrDefault("notes", "").trim();
        if (notes.length() > 500) throw new AppException(400, "La note dépasse 500 caractères.");
        entry.setNotes(notes);

        em.persist(entry);
    }

    public void delete(EntityManager em, User user, Map<String, String> form) {
        em.remove(find(em, user, form));
    }

    /** Un utilisateur ne peut toucher qu'à ses propres mesures. */
    private ProgressTracker find(EntityManager em, User user, Map<String, String> form) {
        ProgressTracker entry = em.find(ProgressTracker.class, Inputs.id(form));
        if (entry == null || entry.getUser() != user) throw new AppException(404, "Mesure introuvable.");
        return entry;
    }
}
