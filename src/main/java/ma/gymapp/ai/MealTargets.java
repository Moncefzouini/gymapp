package ma.gymapp.ai;

import ma.gymapp.model.UserProfile;

/** Calcule les calories utiles à un profil et adapte les portions du menu. */
public class MealTargets {
    /** Formule de Mifflin-St Jeor. C'est une estimation, pas un avis médical. */
    public static int dailyCalories(UserProfile profile) {
        // Le sexe n'est pas demandé : 78 est la moyenne entre les formules homme et femme.
        double calories = 10 * profile.getWeight() + 6.25 * profile.getHeight() - 5 * profile.getAge() - 78;

        String level = profile.getActivityLevel();
        if (level.equals("Débutant")) calories = calories * 1.4;
        if (level.equals("Intermédiaire")) calories = calories * 1.55;
        if (level.equals("Avancé")) calories = calories * 1.7;

        String goal = profile.getFitnessGoal();
        if (goal.equals("Prise de muscle")) calories = calories * 1.10;
        // Pas de restriction pour un mineur.
        if (goal.equals("Perte de poids") && profile.getAge() >= 18) calories = calories * 0.85;

        return (int) Math.max(1500, calories);
    }

    /** L'IA additionne mal les calories : on multiplie les quantités de chaque jour pour atteindre l'objectif. */
    public static void adjustPortions(AiPlans.MealWeek week, int target) {
        for (int day = 1; day <= 7; day++) {
            double factor = target / dayCalories(week, day);
            factor = Math.max(0.5, Math.min(2.5, factor));
            for (AiPlans.Meal meal : week.meals) {
                if (meal.dayOfWeek == day) {
                    for (AiPlans.Food food : meal.foods) food.quantity = Math.round(food.quantity * factor);
                }
            }
        }
    }

    public static double dayCalories(AiPlans.MealWeek week, int day) {
        double total = 0;
        for (AiPlans.Meal meal : week.meals) {
            if (meal.dayOfWeek == day) total += mealCalories(meal);
        }
        return total;
    }

    public static double mealCalories(AiPlans.Meal meal) {
        double total = 0;
        for (AiPlans.Food food : meal.foods) total += food.quantity * food.calories / 100;
        return total;
    }
}
