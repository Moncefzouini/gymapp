package ma.gymapp.page;

import static ma.gymapp.page.Html.*;

import java.time.LocalDate;
import java.util.List;
import ma.gymapp.model.*;
import ma.gymapp.web.Session;

/** Tableau de bord : résumé de la situation de l'utilisateur. */
public class DashboardPage {
    public static String show(User user, Session session, List<WorkoutPlan> workouts, List<MealPlan> meals, List<ProgressTracker> entries) {
        UserProfile profile = user.getProfile();
        double weight = entries.isEmpty() ? profile.getWeight() : entries.get(0).getWeight();

        String content = """
            <div class="hero-card">
              <div><h2>Bonjour, %s</h2><p class="muted">Voici où vous en êtes.</p></div>
              <div class="hero-actions">
                <a href="/progress" class="btn btn-primary">%sAjouter un suivi</a>
                <a href="/workouts" class="btn btn-ghost">Mes séances</a>
              </div>
            </div>""".formatted(esc(user.getName()), icon("check"));

        if (profile.getAge() == 0) {
            content += """
                <div class="callout">%s
                  <p><strong>Complétez votre profil</strong> pour générer vos plans personnalisés.</p>
                  <a href="/profile" class="btn btn-small">Compléter</a>
                </div>""".formatted(icon("spark"));
        }

        content += "<div class=\"kpis\">"
                + indicator("scale", "tone-a", "Poids actuel", weight == 0 ? "—" : number(weight) + " kg", weightChange(entries))
                + indicator("dumbbell", "tone-b", "Programmes", String.valueOf(workouts.size()), "générés")
                + indicator("meal", "tone-c", "Menus", String.valueOf(meals.size()), "semaines planifiées")
                + indicator("flame", "tone-d", "Séances terminées", String.valueOf(countSessions(entries)), entries.size() + " mesure(s) de suivi")
                + "</div>";

        content += "<div class=\"grid-2\">"
                + panel("Évolution du poids", "/progress", WeightChart.draw(entries))
                + panel("Indice de masse corporelle", "/profile", BmiView.show(profile.getHeight(), weight))
                + "</div><div class=\"grid-2\">"
                + panel("Mon programme", "/workouts", lastWorkout(workouts))
                + panel("Au menu aujourd’hui", "/meals", todayMeals(meals))
                + "</div>";

        return page(user, session, "/", "Tableau de bord", content);
    }

    private static String indicator(String icon, String color, String label, String value, String detail) {
        return """
            <article class="kpi"><span class="kpi-icon %s">%s</span><span class="kpi-label">%s</span>
              <strong>%s</strong><span class="kpi-foot">%s</span></article>""".formatted(color, icon(icon), label, value, detail);
    }

    private static String panel(String title, String address, String content) {
        return """
            <article class="panel">
              <div class="panel-head"><h3>%s</h3><a href="%s" class="link">Voir →</a></div>%s
            </article>""".formatted(title, address, content);
    }

    /** Différence entre la mesure la plus récente et la plus ancienne. */
    private static String weightChange(List<ProgressTracker> entries) {
        if (entries.size() < 2) return "";
        double change = entries.get(0).getWeight() - entries.get(entries.size() - 1).getWeight();
        return (change > 0 ? "+" : "") + number(change) + " kg depuis le début";
    }

    private static int countSessions(List<ProgressTracker> entries) {
        int total = 0;
        for (ProgressTracker entry : entries) total += entry.getWorkoutsCompleted();
        return total;
    }

    private static String lastWorkout(List<WorkoutPlan> workouts) {
        if (workouts.isEmpty()) return empty("dumbbell", "Aucun programme pour le moment.");
        String html = "<div class=\"mini-list\">";
        for (int day = 1; day <= workouts.get(0).getDaysPerWeek(); day++) {
            List<WorkoutExercise> exercises = WorkoutsPage.exercisesOf(workouts.get(0), day);
            html += "<div class=\"mini-ex\"><span><b>Jour " + day + "</b> · " + esc(WorkoutsPage.focusOf(exercises))
                    + "</span><span class=\"pill\">" + exercises.size() + " exercices</span></div>";
        }
        return html + "</div>";
    }

    private static String todayMeals(List<MealPlan> meals) {
        if (meals.isEmpty()) return empty("meal", "Aucun menu pour le moment.");
        int today = LocalDate.now().getDayOfWeek().getValue(); // 1 = lundi
        String html = "<div class=\"mini-meals\">";
        for (MealPlanMeal line : meals.get(0).getMeals()) {
            if (line.getDayOfWeek() != today) continue;
            html += "<div class=\"mini-meal\"><div><small>" + line.getTimeOfDay() + "</small><b>" + esc(line.getMeal().getName())
                    + "</b></div><span class=\"pill\">" + line.getMeal().getCalories() + " kcal</span></div>";
        }
        return html + "</div>";
    }
}
