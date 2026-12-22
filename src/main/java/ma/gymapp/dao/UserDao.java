package ma.gymapp.dao;

import jakarta.persistence.EntityManager;
import java.util.List;
import ma.gymapp.model.User;

/** Recherches d'utilisateurs en JPQL. */
public class UserDao {
    public User findByEmail(EntityManager em, String email) {
        List<User> users = em.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                .setParameter("email", email)
                .getResultList();
        return users.isEmpty() ? null : users.get(0);
    }

    public List<User> findAll(EntityManager em) {
        return em.createQuery("SELECT u FROM User u ORDER BY u.id", User.class).getResultList();
    }
}
