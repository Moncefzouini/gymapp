package ma.gymapp.page;

import static ma.gymapp.page.Html.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import ma.gymapp.model.ProgressTracker;
import ma.gymapp.model.User;
import ma.gymapp.web.Session;

/** Suivi du poids et des séances. L'adresse /progress?edit=5 remplit le formulaire avec la mesure 5. */
public class ProgressPage {
    public static String show(User user, Session session, List<ProgressTracker> entries, Map<String, String> params) {
        ProgressTracker edited = null;
        for (ProgressTracker entry : entries) {
            if (String.valueOf(entry.getId()).equals(params.get("edit"))) edited = entry;
        }

        String content = """
            <div class="grid-progress">
              <article class="panel">%s</article>
              <article class="panel"><div class="panel-head"><h3>Courbe de poids</h3></div>%s</article>
            </div>
            <div class="section-head"><h2>Historique</h2><span class="muted small">Du plus récent au plus ancien</span></div>
            <div class="panel table-wrap">%s</div>""".formatted(form(edited), WeightChart.draw(entries), table(entries));
        return page(user, session, "/progress", "Suivi", content);
    }

    /** Le même formulaire sert pour ajouter (edited = null) et pour modifier. */
    private static String form(ProgressTracker edited) {
        boolean isNew = edited == null;
        return """
            <div class="panel-head"><h3>%s</h3></div>
            <form method="post" action="/progress/save" class="form-grid">
              %s
              <label><span>Date</span><input type="date" name="date" value="%s" required></label>
              <label><span>Poids (kg)</span><input type="number" name="weight" min="25" max="300" step="0.1" value="%s" required></label>
              <label><span>Calories (kcal)</span><input type="number" name="caloriesConsumed" min="0" max="15000" value="%s" required></label>
              <label><span>Séances terminées</span><input type="number" name="workoutsCompleted" min="0" max="10" value="%s" required></label>
              <label class="wide"><span>Notes</span><textarea name="notes" maxlength="500" rows="2">%s</textarea></label>
              <div class="form-actions"><button class="btn btn-primary">Enregistrer</button>%s</div>
            </form>""".formatted(
                isNew ? "Nouvelle mesure" : "Modifier la mesure",
                hidden("id", isNew ? "" : edited.getId()),
                isNew ? LocalDate.now() : edited.getDate(),
                isNew ? "" : edited.getWeight(),
                isNew ? "" : edited.getCaloriesConsumed(),
                isNew ? "" : edited.getWorkoutsCompleted(),
                isNew ? "" : esc(edited.getNotes()),
                isNew ? "" : "<a href=\"/progress\" class=\"btn btn-ghost\">Annuler</a>");
    }

    private static String table(List<ProgressTracker> entries) {
        if (entries.isEmpty()) return empty("chart", "Votre historique est vide.");
        String rows = "";
        for (ProgressTracker entry : entries) {
            rows += """
                <tr><td>%s</td><td><b>%s kg</b></td><td>%d kcal</td><td>%d</td><td class="muted">%s</td>
                <td><div class="row-actions"><a class="btn btn-small" href="/progress?edit=%d">Modifier</a>%s</div></td></tr>""".formatted(
                    date(entry.getDate()), number(entry.getWeight()), entry.getCaloriesConsumed(), entry.getWorkoutsCompleted(),
                    esc(entry.getNotes()), entry.getId(), deleteButton("/progress/delete", hidden("id", entry.getId()), "Supprimer"));
        }
        return "<table><thead><tr><th>Date</th><th>Poids</th><th>Calories</th><th>Séances</th><th>Notes</th><th></th></tr></thead><tbody>"
                + rows + "</tbody></table>";
    }
}
