package ma.gymapp.page;

import static ma.gymapp.page.Html.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import ma.gymapp.model.*;
import ma.gymapp.web.Session;

/** Menus de la semaine. L'adresse /meals?plan=2&day=5 affiche le vendredi du menu 2. */
public class MealsPage {
    private static final String[] DAYS = {"Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche"};

    public static String show(User user, Session session, List<MealPlan> plans, Map<String, String> params) {
        String content = generator();
        content += "<div class=\"section-head\"><h2>Mes menus</h2></div>";
        if (plans.isEmpty()) content += empty("meal", "Aucun menu. Générez votre première semaine ci-dessus.");

        for (MealPlan plan : plans) {
            int day = LocalDate.now().getDayOfWeek().getValue(); // Par défaut : aujourd'hui (1 = lundi).
            if (String.valueOf(plan.getId()).equals(params.get("plan"))) {
                for (int i = 1; i <= 7; i++) {
                    if (String.valueOf(i).equals(params.get("day"))) day = i;
                }
            }
            content += card(plan, day);
        }
        return page(user, session, "/meals", "Nutrition", content);
    }

    private static String generator() {
        return """
            <article class="generator">
              <div class="generator-text">
                <span class="badge badge-accent">%sGénéré par IA</span>
                <h3>Nouveau menu de la semaine</h3>
                <p class="muted small">21 repas avec valeurs nutritionnelles estimées. La préparation peut prendre une minute : attendez que la page se recharge.</p>
                <p class="muted small">Votre âge, taille, poids, objectif et niveau sont transmis à Google Gemini.</p>
              </div>
              <form method="post" action="/meals/generate" class="generator-form"><button class="btn btn-primary">Générer un menu</button></form>
            </article>""".formatted(icon("spark"));
    }

    private static String card(MealPlan plan, int selected) {
        String tabs = "";
        for (int day = 1; day <= 7; day++) {
            tabs += "<a class=\"day" + (day == selected ? " active" : "") + "\" href=\"/meals?plan=" + plan.getId() + "&day=" + day
                    + "#plan-" + plan.getId() + "\"><b>" + DAYS[day - 1] + "</b></a>";
        }

        String cards = "";
        double calories = 0, protein = 0, carbs = 0, fats = 0;
        for (MealPlanMeal line : plan.getMeals()) {
            if (line.getDayOfWeek() != selected) continue;
            cards += meal(line);
            calories += line.getMeal().getCalories();
            for (MealFoodItem item : line.getMeal().getFoodItems()) {
                NutritionInfo nutrition = item.getFoodItem().getNutritionInfo();
                protein += nutrition.getProtein() * item.getQuantity() / 100;
                carbs += nutrition.getCarbs() * item.getQuantity() / 100;
                fats += nutrition.getFats() * item.getQuantity() / 100;
            }
        }

        return """
            <article class="plan" id="plan-%d">
              <div class="plan-header">
                <div><h3>%s</h3><span class="muted small">Menu créé le %s</span></div>
                <div class="plan-meta"><span class="badge badge-accent">%d kcal / jour</span></div>
              </div>
              <div class="plan-body">
                <div class="days">%s</div>
                <div class="macros">%s%s%s%s</div>
                <div class="meal-grid">%s</div>
              </div>
            </article>""".formatted(plan.getId(), esc(plan.getDietType()), date(plan.getCreatedAt()), plan.getDailyCalories(), tabs,
                total("Calories", calories, "kcal"), total("Protéines", protein, "g"), total("Glucides", carbs, "g"), total("Lipides", fats, "g"), cards);
    }

    private static String total(String label, double value, String unit) {
        return "<div class=\"macro\"><span>" + label + "</span><b>" + Math.round(value) + " " + unit + "</b></div>";
    }

    private static String meal(MealPlanMeal line) {
        String foods = "";
        for (MealFoodItem item : line.getMeal().getFoodItems()) foods += food(item);
        return """
            <div class="meal">
              <div class="meal-top"><span class="badge">%s</span><span class="pill">%d kcal</span></div>
              <h4>%s</h4>
              <ul>%s</ul>
            </div>""".formatted(line.getTimeOfDay(), line.getMeal().getCalories(), esc(line.getMeal().getName()), foods);
    }

    /** Les valeurs enregistrées sont pour 100 g : on les adapte à la portion. */
    private static String food(MealFoodItem item) {
        NutritionInfo nutrition = item.getFoodItem().getNutritionInfo();
        double portion = item.getQuantity() / 100;
        return "<li>" + esc(item.getFoodItem().getName()) + " · " + number(item.getQuantity()) + " g<span>"
                + Math.round(nutrition.getCalories() * portion) + " kcal · Protéines " + Math.round(nutrition.getProtein() * portion)
                + " g · Glucides " + Math.round(nutrition.getCarbs() * portion) + " g · Lipides " + Math.round(nutrition.getFats() * portion)
                + " g · Fibres " + Math.round(nutrition.getFiber() * portion) + " g</span></li>";
    }
}
