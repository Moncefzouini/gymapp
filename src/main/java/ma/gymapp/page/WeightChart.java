package ma.gymapp.page;

import static ma.gymapp.page.Html.*;

import java.util.List;
import ma.gymapp.model.ProgressTracker;

/** Dessine la courbe de poids en SVG (une image décrite par du texte). */
public class WeightChart {
    /** La liste va de la mesure la plus récente à la plus ancienne. */
    public static String draw(List<ProgressTracker> entries) {
        int count = entries.size();
        if (count < 2) return empty("chart", "Ajoutez au moins deux mesures pour voir la courbe.");

        double min = entries.get(0).getWeight();
        double max = min;
        for (ProgressTracker entry : entries) {
            min = Math.min(min, entry.getWeight());
            max = Math.max(max, entry.getWeight());
        }
        min = min - 1;
        max = max + 1;

        String points = "";
        String circles = "";
        for (int i = 0; i < count; i++) {
            ProgressTracker entry = entries.get(count - 1 - i); // On dessine de la plus ancienne à la plus récente.
            long x = 45 + i * 580L / (count - 1);
            long y = Math.round(15 + (max - entry.getWeight()) / (max - min) * 175); // y augmente vers le bas.
            points += x + "," + y + " ";
            circles += "<circle class=\"point\" cx=\"" + x + "\" cy=\"" + y + "\" r=\"4\"><title>"
                    + date(entry.getDate()) + " : " + number(entry.getWeight()) + " kg</title></circle>";
        }

        return """
            <div class="chart"><svg viewBox="0 0 640 220">
              <line class="grid-line" x1="45" x2="625" y1="15" y2="15"/><text class="axis-label" x="0" y="19">%s</text>
              <line class="grid-line" x1="45" x2="625" y1="190" y2="190"/><text class="axis-label" x="0" y="194">%s</text>
              <polygon class="area" points="45,190 %s 625,190"/>
              <polyline class="line" points="%s"/>%s
              <text class="axis-label" x="45" y="212">%s</text>
              <text class="axis-label" x="625" y="212" text-anchor="end">%s</text>
            </svg></div>""".formatted(number(max), number(min), points, points, circles,
                date(entries.get(count - 1).getDate()), date(entries.get(0).getDate()));
    }
}
