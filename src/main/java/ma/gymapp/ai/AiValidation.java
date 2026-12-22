package ma.gymapp.ai;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import ma.gymapp.service.AppException;

/** Contrôle les réponses de l'IA avant de les enregistrer. */
public class AiValidation {
    public static final List<String> MEAL_TIMES = List.of("Petit-déjeuner", "Déjeuner", "Dîner");

    public static void checkWorkout(AiPlans.Workout workout, int expectedDays) {
        check(workout != null && workout.days != null && workout.days.size() == expectedDays);
        Set<Integer> numbers = new HashSet<>();
        for (AiPlans.Day day : workout.days) {
            checkNumber(day.day, 1, expectedDays);
            check(numbers.add(day.day)); // add renvoie false si le jour existe déjà.
            checkText(day.focus, 100);
            check(day.exercises != null && day.exercises.size() >= 3 && day.exercises.size() <= 8);
            for (AiPlans.Exercise exercise : day.exercises) {
                checkText(exercise.name, 100);
                checkText(exercise.muscleGroup, 100);
                checkText(exercise.description, 500);
                checkNumber(exercise.sets, 1, 6);
                checkNumber(exercise.reps, 1, 50);
                checkNumber(exercise.restTimeSec, 15, 300);
            }
        }
    }

    public static void checkMeals(AiPlans.MealWeek week) {
        check(week != null && week.meals != null && week.meals.size() == 21);
        checkText(week.dietType, 30);
        Set<String> moments = new HashSet<>();
        for (AiPlans.Meal meal : week.meals) {
            checkNumber(meal.dayOfWeek, 1, 7);
            check(MEAL_TIMES.contains(meal.timeOfDay));
            check(moments.add(meal.dayOfWeek + meal.timeOfDay)); // Un seul déjeuner par jour, etc.
            checkText(meal.name, 100);
            check(meal.foods != null && !meal.foods.isEmpty());
            for (AiPlans.Food food : meal.foods) {
                checkText(food.name, 100);
                checkNumber(food.quantity, 1, 1000);
                checkNumber(food.calories, 0, 1000);
                checkNumber(food.protein, 0, 100);
                checkNumber(food.carbs, 0, 100);
                checkNumber(food.fats, 0, 100);
                checkNumber(food.fiber, 0, 100);
            }
        }
    }

    public static void checkMinimumCalories(AiPlans.MealWeek week) {
        for (int day = 1; day <= 7; day++) {
            check(MealTargets.dayCalories(week, day) >= 1200);
        }
    }

    private static void checkText(String text, int maxLength) {
        check(text != null && !text.isBlank() && text.length() <= maxLength);
    }

    private static void checkNumber(float number, float min, float max) {
        check(number >= min && number <= max);
    }

    private static void check(boolean valid) {
        if (!valid) throw new AppException(502, "Le plan reçu est invalide. Réessayez.");
    }
}
