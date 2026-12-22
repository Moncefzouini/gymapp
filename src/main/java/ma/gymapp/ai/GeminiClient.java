package ma.gymapp.ai;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import ma.gymapp.model.UserProfile;
import ma.gymapp.service.AppException;

/** Envoie une consigne à Google Gemini et lit sa réponse JSON. */
public class GeminiClient {
    private final String key;
    private final String url;
    private final HttpClient http = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public GeminiClient(Properties config) {
        key = config.getProperty("GEMINI_API_KEY", "").trim();
        url = "https://generativelanguage.googleapis.com/v1beta/models/"
                + config.getProperty("ai.gemini.model") + ":generateContent";
    }

    public AiPlans.Workout askWorkout(UserProfile profile, int weeks, int days) {
        String prompt = "Génère en français un programme d'entraînement de " + weeks + " semaines avec exactement "
                + days + " jours par semaine, numérotés de 1 à " + days + ". "
                + "Chaque jour a un thème court (focus) et 3 à 8 exercices différents. "
                + "Répartis les muscles sur la semaine pour permettre la récupération. "
                + "Exercices accessibles, descriptions courtes, pas de conseil médical. "
                + describe(profile);
        return ask(prompt, "workout", AiPlans.Workout.class);
    }

    public AiPlans.MealWeek askMeals(UserProfile profile, int calories) {
        String prompt = "Génère en français un menu varié et équilibré d'une semaine. "
                + "Exactement 21 repas : pour chaque jour de 1 à 7, un Petit-déjeuner, un Déjeuner et un Dîner. "
                + "Chaque repas contient 1 à 4 aliments simples avec une quantité en grammes. "
                + "Les valeurs calories, protein, carbs, fats et fiber sont données POUR 100 GRAMMES. "
                + "Chaque journée doit totaliser environ " + calories + " kcal. "
                + "dietType est un titre de 30 caractères maximum. Pas de conseil médical. "
                + describe(profile);
        return ask(prompt, "meals", AiPlans.MealWeek.class);
    }

    /** Le nom et l'email ne sont jamais envoyés. */
    private String describe(UserProfile profile) {
        return "Profil : " + profile.getAge() + " ans, " + profile.getHeight() + " cm, " + profile.getWeight()
                + " kg, objectif " + profile.getFitnessGoal() + ", niveau " + profile.getActivityLevel() + ".";
    }

    /** Envoie la consigne et transforme la réponse JSON en objet Java. */
    private <T> T ask(String prompt, String schemaName, Class<T> type) {
        HttpResponse<String> response;
        try {
            response = send(prompt, schemaName);
        } catch (Exception e) {
            throw new AppException(503, "Le service IA ne répond pas. Réessayez plus tard.");
        }
        if (response.statusCode() == 429) throw new AppException(429, "Limite de génération atteinte. Réessayez plus tard.");
        if (response.statusCode() != 200) throw new AppException(503, "Le service IA est indisponible. Réessayez plus tard.");
        try {
            return gson.fromJson(readText(response.body()), type);
        } catch (RuntimeException e) {
            throw new AppException(502, "La réponse du service IA est illisible. Réessayez.");
        }
    }

    private HttpResponse<String> send(String prompt, String schemaName) throws IOException, InterruptedException {
        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "responseJsonSchema", readSchema(schemaName)));

        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", key)
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
                .build();

        // Gemini est parfois saturé (code 503) : on essaie trois fois au maximum.
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        for (int retry = 1; retry <= 2 && response.statusCode() == 503; retry++) {
            Thread.sleep(2000);
            response = http.send(request, HttpResponse.BodyHandlers.ofString());
        }
        return response;
    }

    /** Le schéma décrit à Gemini la forme exacte du JSON attendu. */
    private JsonObject readSchema(String name) throws IOException {
        try (InputStream file = GeminiClient.class.getResourceAsStream("/ai/" + name + ".schema.json")) {
            String text = new String(file.readAllBytes(), StandardCharsets.UTF_8);
            return JsonParser.parseString(text).getAsJsonObject();
        }
    }

    /** Le texte utile se trouve dans candidates[0].content.parts[0].text. */
    private String readText(String body) {
        String text = JsonParser.parseString(body).getAsJsonObject()
                .getAsJsonArray("candidates").get(0).getAsJsonObject()
                .getAsJsonObject("content")
                .getAsJsonArray("parts").get(0).getAsJsonObject()
                .get("text").getAsString();
        return fixAccents(text);
    }

    /** Gemini écrit parfois &#224; au lieu de à. Les lettres accentuées ont les codes 192 à 255. */
    static String fixAccents(String text) {
        for (int code = 192; code <= 255; code++) {
            text = text.replace("&#" + code + ";", String.valueOf((char) code));
        }
        return text.replace("&#39;", "'");
    }
}
