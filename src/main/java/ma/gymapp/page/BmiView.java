package ma.gymapp.page;

import static ma.gymapp.page.Html.*;

/** Calcule et affiche l'indice de masse corporelle (IMC). */
public class BmiView {
    /** IMC = poids / taille², avec la taille en mètres. */
    public static double compute(double height, double weight) {
        double meters = height / 100;
        return weight / (meters * meters);
    }

    public static String label(double bmi) {
        if (bmi < 18.5) return "Insuffisance pondérale";
        if (bmi < 25) return "Corpulence normale";
        if (bmi < 30) return "Surpoids";
        return "Obésité";
    }

    public static String show(double height, double weight) {
        if (height == 0) return empty("scale", "Renseignez votre taille et votre poids.");

        double bmi = compute(height, weight);
        // L'échelle colorée va de 15 à 35 : on calcule la position du repère en pourcentage.
        long position = Math.round(Math.max(0, Math.min(100, (bmi - 15) / 20 * 100)));
        return """
            <div class="bmi-value"><strong>%s</strong><span class="badge badge-teal">%s</span></div>
            <div class="bmi-scale"><span class="bmi-marker" style="left:%d%%"></span></div>
            <div class="bmi-legend"><span>15</span><span>18,5</span><span>25</span><span>30</span><span>35</span></div>
            <div class="facts">
              <div class="fact"><span>Poids</span><b>%s kg</b></div>
              <div class="fact"><span>Taille</span><b>%s cm</b></div>
            </div>""".formatted(number(bmi), label(bmi), position, number(weight), number(height));
    }
}
