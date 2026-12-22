package ma.gymapp.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/** Connexion à la base : une factory pour l'application, un EntityManager par requête. */
public class JpaUtil {
    private final EntityManagerFactory factory;

    public JpaUtil(Properties config) {
        Map<String, String> options = new HashMap<>();
        options.put("jakarta.persistence.jdbc.url", config.getProperty("db.url"));
        options.put("jakarta.persistence.jdbc.user", config.getProperty("db.user", ""));
        options.put("jakarta.persistence.jdbc.password", config.getProperty("db.password", ""));
        factory = Persistence.createEntityManagerFactory("GymAppPU", options);
    }

    public EntityManager open() {
        return factory.createEntityManager();
    }
}
