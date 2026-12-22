package ma.gymapp.service;

import jakarta.persistence.EntityManager;
import java.util.Date;
import java.util.List;
import java.util.Map;
import ma.gymapp.ai.AiPlans;
import ma.gymapp.ai.AiValidation;
import ma.gymapp.ai.GeminiClient;
import ma.gymapp.ai.MealTargets;
import ma.gymapp.model.*;

/** Programmes d'entraînement et menus. */
public class PlanService {
    private final GeminiClient gemini;

    public PlanService(GeminiClient gemini) {
        this.gemini = gemini;
    }

    // ---------- Programmes ----------

    public void generateWorkout(EntityManager em, User user, Map<String, String> form) {
        checkProfile(user);
        int weeks = Inputs.integer(form, "durationWeeks", 1, 12);
        int days = Inputs.integer(form, "daysPerWeek", 1, 6);

        AiPlans.Workout answer = gemini.askWorkout(user.getProfile(), weeks, days);
        AiValidation.checkWorkout(answer, days);

        WorkoutPlan plan = new WorkoutPlan();
        plan.setUser(user);
        plan.setGoal(user.getProfile().getFitnessGoal());
        plan.setDurationWeeks(weeks);
        plan.setDaysPerWeek(days);
        plan.setCreatedAt(new Date());

        for (AiPlans.Day day : answer.days) {
            for (AiPlans.Exercise item : day.exercises) addExercise(plan, day, item);
        }
        em.persist(plan); // Les exercices sont enregistrés en même temps par cascade.
    }

    private void addExercise(WorkoutPlan plan, AiPlans.Day day, AiPlans.Exercise item) {
        Exercise exercise = new Exercise();
        exercise.setName(item.name);
        exercise.setMuscleGroup(item.muscleGroup);
        exercise.setDescription(item.description);
        exercise.setDefaultSets(item.sets);
        exercise.setDefaultReps(item.reps);
        exercise.setCaloriesPerRep(item.caloriesPerRep);

        WorkoutExercise line = new WorkoutExercise();
        line.setWorkoutPlan(plan);
        line.setExercise(exercise);
        line.setDayNumber(day.day);
        line.setDayFocus(day.focus);
        line.setSets(item.sets);
        line.setReps(item.reps);
        line.setRestTimeSec(item.restTimeSec);
        line.setOrderIndex(plan.getExercises().size() + 1);
        plan.getExercises().add(line);
    }

    public List<WorkoutPlan> listWorkouts(EntityManager em, User user) {
        return em.createQuery("SELECT p FROM WorkoutPlan p WHERE p.user = :user ORDER BY p.id DESC", WorkoutPlan.class)
                .setParameter("user", user)
                .getResultList();
    }

    /** Supprime un jour et renumérote les suivants. S'il ne reste aucun jour, le programme est supprimé. */
    public void deleteWorkoutDay(EntityManager em, User user, Map<String, String> form) {
        WorkoutPlan plan = em.find(WorkoutPlan.class, Inputs.id(form));
        if (plan == null || plan.getUser() != user) throw new AppException(404, "Programme introuvable.");
        int day = Inputs.integer(form, "day", 1, plan.getDaysPerWeek());

        plan.getExercises().removeIf(line -> line.getDayNumber() == day);
        for (WorkoutExercise line : plan.getExercises()) {
            if (line.getDayNumber() > day) line.setDayNumber(line.getDayNumber() - 1);
        }
        plan.setDaysPerWeek(plan.getDaysPerWeek() - 1);
        if (plan.getDaysPerWeek() == 0) em.remove(plan);
    }

    // ---------- Menus ----------

    public void generateMeals(EntityManager em, User user) {
        checkProfile(user);
        int target = MealTargets.dailyCalories(user.getProfile());

        AiPlans.MealWeek answer = gemini.askMeals(user.getProfile(), target);
        AiValidation.checkMeals(answer);
        MealTargets.adjustPortions(answer, target);
        AiValidation.checkMinimumCalories(answer);

        MealPlan plan = new MealPlan();
        plan.setUser(user);
        plan.setDietType(answer.dietType);
        plan.setCreatedAt(new Date());

        int weekCalories = 0;
        for (AiPlans.Meal item : answer.meals) {
            Meal meal = new Meal();
            meal.setName(item.name);
            meal.setMealType(item.timeOfDay);
            meal.setCalories((int) Math.round(MealTargets.mealCalories(item)));
            for (AiPlans.Food food : item.foods) addFood(meal, food);
            weekCalories += meal.getCalories();

            MealPlanMeal line = new MealPlanMeal();
            line.setMealPlan(plan);
            line.setMeal(meal);
            line.setDayOfWeek(item.dayOfWeek);
            line.setTimeOfDay(item.timeOfDay);
            line.setOrderIndex(AiValidation.MEAL_TIMES.indexOf(item.timeOfDay) + 1);
            plan.getMeals().add(line);
        }
        plan.setDailyCalories(weekCalories / 7);
        em.persist(plan); // Les repas et les aliments sont enregistrés en même temps par cascade.
    }

    private void addFood(Meal meal, AiPlans.Food item) {
        FoodItem food = new FoodItem();
        food.setName(item.name);
        food.setQuantityPerUnit(100);
        food.setUnit("g");

        NutritionInfo nutrition = new NutritionInfo(); // Valeurs pour 100 g.
        nutrition.setCalories(item.calories);
        nutrition.setProtein(item.protein);
        nutrition.setCarbs(item.carbs);
        nutrition.setFats(item.fats);
        nutrition.setFiber(item.fiber);
        nutrition.setFoodItem(food);
        food.setNutritionInfo(nutrition);

        MealFoodItem line = new MealFoodItem();
        line.setMeal(meal);
        line.setFoodItem(food);
        line.setQuantity(item.quantity);
        line.setUnit("g");
        meal.getFoodItems().add(line);
    }

    public List<MealPlan> listMeals(EntityManager em, User user) {
        return em.createQuery("SELECT p FROM MealPlan p WHERE p.user = :user ORDER BY p.id DESC", MealPlan.class)
                .setParameter("user", user)
                .getResultList();
    }

    // ---------- Outils ----------

    private void checkProfile(User user) {
        if (user.getProfile().getAge() == 0) {
            throw new AppException(400, "Complétez votre profil avant de générer un plan.");
        }
    }
}
