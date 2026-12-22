package ma.gymapp.ai;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import ma.gymapp.model.UserProfile;
import ma.gymapp.service.AppException;
import ma.gymapp.service.Inputs;
import ma.gymapp.util.Passwords;
import org.junit.jupiter.api.Test;

/** Tests des règles principales, sans base de données ni appel à l'IA. */
class AppTest {
    @Test
    void passwordIsHashedAndChecked() {
        String stored = Passwords.hash("MonMotDePasse");
        assertFalse(stored.contains("MonMotDePasse"));
        assertTrue(Passwords.matches("MonMotDePasse", stored));
        assertFalse(Passwords.matches("autre", stored));
    }

    @Test
    void wrongInputsAreRefused() {
        assertEquals(20, Inputs.integer(Map.of("age", "20"), "age", 12, 100));
        assertThrows(AppException.class, () -> Inputs.integer(Map.of("age", "5"), "age", 12, 100));
        assertThrows(AppException.class, () -> Inputs.integer(Map.of("age", "20.5"), "age", 12, 100));
        assertThrows(AppException.class, () -> Inputs.decimal(Map.of("weight", "NaN"), "weight", 25, 300));
        assertThrows(AppException.class, () -> Inputs.email(Map.of("email", "pas-un-email")));
        assertThrows(AppException.class, () -> Inputs.password(Map.of("password", "court")));
    }

    @Test
    void workoutMustHaveTheRequestedDays() {
        AiPlans.Workout workout = workout(3);
        AiValidation.checkWorkout(workout, 3);
        assertThrows(AppException.class, () -> AiValidation.checkWorkout(workout, 2));

        workout.days.get(1).day = 1; // Deux fois le jour 1.
        assertThrows(AppException.class, () -> AiValidation.checkWorkout(workout, 3));
    }

    @Test
    void weekMustHave21Meals() {
        AiPlans.MealWeek week = week(200);
        AiValidation.checkMeals(week);
        week.meals.remove(0);
        assertThrows(AppException.class, () -> AiValidation.checkMeals(week));
    }

    @Test
    void portionsFollowTheCalorieTarget() {
        AiPlans.MealWeek week = week(90); // 810 kcal par jour : trop peu.
        assertThrows(AppException.class, () -> AiValidation.checkMinimumCalories(week));
        MealTargets.adjustPortions(week, 1800);
        assertEquals(1800, MealTargets.dayCalories(week, 1), 10);
        AiValidation.checkMinimumCalories(week);
    }

    @Test
    void calorieTargetDependsOnTheProfile() {
        int normal = MealTargets.dailyCalories(profile(25, "Forme"));
        assertTrue(MealTargets.dailyCalories(profile(25, "Perte de poids")) < normal);
        assertTrue(MealTargets.dailyCalories(profile(25, "Prise de muscle")) > normal);
        // Un mineur n'a jamais de restriction.
        assertEquals(MealTargets.dailyCalories(profile(15, "Forme")), MealTargets.dailyCalories(profile(15, "Perte de poids")));
    }

    @Test
    void accentsAreFixed() {
        assertEquals("Brocoli à la vapeur", GeminiClient.fixAccents("Brocoli &#224; la vapeur"));
    }

    // ---------- Données d'exemple ----------

    private UserProfile profile(int age, String goal) {
        UserProfile profile = new UserProfile();
        profile.setAge(age);
        profile.setHeight(175);
        profile.setWeight(72);
        profile.setActivityLevel("Débutant");
        profile.setFitnessGoal(goal);
        return profile;
    }

    private AiPlans.Workout workout(int days) {
        AiPlans.Workout workout = new AiPlans.Workout();
        workout.days = new ArrayList<>();
        for (int number = 1; number <= days; number++) {
            AiPlans.Exercise exercise = new AiPlans.Exercise();
            exercise.name = "Pompes";
            exercise.muscleGroup = "Pectoraux";
            exercise.description = "Corps aligné.";
            exercise.sets = 3;
            exercise.reps = 12;
            exercise.restTimeSec = 60;

            AiPlans.Day day = new AiPlans.Day();
            day.day = number;
            day.focus = "Haut du corps";
            day.exercises = List.of(exercise, exercise, exercise);
            workout.days.add(day);
        }
        return workout;
    }

    /** Une semaine de 21 repas de 300 g. */
    private AiPlans.MealWeek week(int caloriesPer100g) {
        AiPlans.MealWeek week = new AiPlans.MealWeek();
        week.dietType = "Équilibré";
        week.meals = new ArrayList<>();
        for (int day = 1; day <= 7; day++) {
            for (String time : AiValidation.MEAL_TIMES) {
                AiPlans.Food food = new AiPlans.Food();
                food.name = "Riz";
                food.quantity = 300;
                food.calories = caloriesPer100g;

                AiPlans.Meal meal = new AiPlans.Meal();
                meal.dayOfWeek = day;
                meal.timeOfDay = time;
                meal.name = "Repas";
                meal.foods = List.of(food);
                week.meals.add(meal);
            }
        }
        return week;
    }
}
