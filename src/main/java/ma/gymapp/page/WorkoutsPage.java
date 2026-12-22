package ma.gymapp.page;

import static ma.gymapp.page.Html.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import ma.gymapp.model.User;
import ma.gymapp.model.WorkoutExercise;
import ma.gymapp.model.WorkoutPlan;
import ma.gymapp.web.Session;

/** Programmes d'entraînement. L'adresse /workouts?plan=7&day=2 affiche le jour 2 du programme 7. */
public class WorkoutsPage {
    public static String show(User user, Session session, List<WorkoutPlan> plans, Map<String, String> params) {
        String content = generator();
        content += "<div class=\"section-head\"><h2>Mes programmes</h2></div>";
        if (plans.isEmpty()) content += empty("dumbbell", "Aucun programme. Générez votre premier plan ci-dessus.");

        for (WorkoutPlan plan : plans) {
            int day = 1;
            if (String.valueOf(plan.getId()).equals(params.get("plan"))) {
                for (int i = 1; i <= plan.getDaysPerWeek(); i++) {
                    if (String.valueOf(i).equals(params.get("day"))) day = i;
                }
            }
            content += card(plan, day);
        }
        return page(user, session, "/workouts", "Entraînements", content);
    }

    /** Le formulaire qui demande un nouveau programme. */
    private static String generator() {
        String days = "";
        for (int i = 1; i <= 6; i++) days += option("" + i, i + " jour(s)", i == 3);
        String weeks = "";
        for (int i = 1; i <= 12; i++) weeks += option("" + i, i + " semaine(s)", i == 4);

        return """
            <article class="generator">
              <div class="generator-text">
                <span class="badge badge-accent">%sGénéré par IA</span>
                <h3>Nouveau programme d’entraînement</h3>
                <p class="muted small">Chaque jour reçoit sa propre séance. La préparation peut prendre une minute : attendez que la page se recharge.</p>
                <p class="muted small">Votre âge, taille, poids, objectif et niveau sont transmis à Google Gemini.</p>
              </div>
              <form method="post" action="/workouts/generate" class="generator-form">
                <label><span>Jours par semaine</span><select name="daysPerWeek">%s</select></label>
                <label><span>Durée</span><select name="durationWeeks">%s</select></label>
                <button class="btn btn-primary">Générer</button>
              </form>
            </article>""".formatted(icon("spark"), days, weeks);
    }

    private static String card(WorkoutPlan plan, int selected) {
        String tabs = "";
        for (int day = 1; day <= plan.getDaysPerWeek(); day++) {
            tabs += "<a class=\"day" + (day == selected ? " active" : "") + "\" href=\"/workouts?plan=" + plan.getId() + "&day=" + day
                    + "#plan-" + plan.getId() + "\"><b>Jour " + day + "</b><small>" + esc(focusOf(exercisesOf(plan, day))) + "</small></a>";
        }

        List<WorkoutExercise> exercises = exercisesOf(plan, selected);
        String cards = "";
        for (WorkoutExercise line : exercises) cards += exercise(line);

        return """
            <article class="plan" id="plan-%d">
              <div class="plan-header">
                <div><h3>%s</h3><span class="muted small">Programme créé le %s</span></div>
                <div class="plan-meta"><span class="badge badge-accent">%d jour(s) / semaine</span><span class="badge">%d semaine(s)</span></div>
              </div>
              <div class="plan-body">
                <div class="days">%s</div>
                <div class="day-head"><h4>Jour %d · %s</h4>%s</div>
                <div class="exercise-grid">%s</div>
              </div>
            </article>""".formatted(plan.getId(), esc(plan.getGoal()), date(plan.getCreatedAt()), plan.getDaysPerWeek(),
                plan.getDurationWeeks(), tabs, selected, esc(focusOf(exercises)),
                deleteButton("/workouts/delete-day", hidden("id", plan.getId()) + hidden("day", selected), "Supprimer ce jour"), cards);
    }

    private static String exercise(WorkoutExercise line) {
        return """
            <div class="exercise">
              <span class="badge badge-teal">%s</span>
              <h4>%s</h4>
              <p>%s</p>
              <div class="exercise-stats"><span class="pill">%d séries</span><span class="pill">%d reps</span><span class="pill">%s%d s</span></div>
            </div>""".formatted(esc(line.getExercise().getMuscleGroup()), esc(line.getExercise().getName()),
                esc(line.getExercise().getDescription()), line.getSets(), line.getReps(), icon("clock"), line.getRestTimeSec());
    }

    /** Les exercices d'un jour du programme. */
    static List<WorkoutExercise> exercisesOf(WorkoutPlan plan, int day) {
        List<WorkoutExercise> result = new ArrayList<>();
        for (WorkoutExercise line : plan.getExercises()) {
            if (line.getDayNumber() == day) result.add(line);
        }
        return result;
    }

    /** Le thème du jour. Les anciens programmes n'en ont pas. */
    static String focusOf(List<WorkoutExercise> exercises) {
        if (exercises.isEmpty() || exercises.get(0).getDayFocus() == null) return "Séance";
        return exercises.get(0).getDayFocus();
    }
}
