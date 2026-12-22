package ma.gymapp.service;

import java.util.List;
import java.util.Map;

/** Vérifie les valeurs reçues des formulaires. */
public class Inputs {
    public static String text(Map<String, String> form, String name, int maxLength) {
        String value = form.getOrDefault(name, "").trim();
        if (value.isEmpty() || value.length() > maxLength) {
            throw new AppException(400, "Champ invalide : " + name);
        }
        return value;
    }

    public static String email(Map<String, String> form) {
        String value = text(form, "email", 150).toLowerCase();
        if (!value.contains("@")) throw new AppException(400, "Email invalide.");
        return value;
    }

    public static String password(Map<String, String> form) {
        String value = form.getOrDefault("password", "");
        if (value.length() < 8) throw new AppException(400, "Le mot de passe doit contenir au moins 8 caractères.");
        return value;
    }

    public static String choice(Map<String, String> form, String name, List<String> choices) {
        String value = form.getOrDefault(name, "");
        if (!choices.contains(value)) throw new AppException(400, "Choix invalide : " + name);
        return value;
    }

    public static float decimal(Map<String, String> form, String name, int min, int max) {
        float value;
        try {
            value = Float.parseFloat(form.getOrDefault(name, ""));
        } catch (NumberFormatException e) {
            throw new AppException(400, "Nombre invalide : " + name);
        }
        if (value >= min && value <= max) return value;
        throw new AppException(400, "Nombre hors limites : " + name + " (de " + min + " à " + max + ")");
    }

    public static int integer(Map<String, String> form, String name, int min, int max) {
        float value = decimal(form, name, min, max);
        if (value != (int) value) throw new AppException(400, "Nombre entier attendu : " + name);
        return (int) value;
    }

    /** Identifiant d'une ligne de la base. */
    public static int id(Map<String, String> form) {
        try {
            return Integer.parseInt(form.getOrDefault("id", ""));
        } catch (NumberFormatException e) {
            throw new AppException(400, "Identifiant invalide.");
        }
    }
}
