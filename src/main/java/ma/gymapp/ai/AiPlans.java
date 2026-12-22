package ma.gymapp.ai;

import java.util.List;

/** Forme des réponses JSON de Gemini. Gson remplit ces objets. */
public class AiPlans {
    public static class Workout {
        public List<Day> days;
    }

    public static class Day {
        public int day;
        public String focus;
        public List<Exercise> exercises;
    }

    public static class Exercise {
        public String name;
        public String muscleGroup;
        public String description;
        public int sets;
        public int reps;
        public int restTimeSec;
        public float caloriesPerRep;
    }

    public static class MealWeek {
        public String dietType;
        public List<Meal> meals;
    }

    public static class Meal {
        public int dayOfWeek;
        public String timeOfDay;
        public String name;
        public List<Food> foods;
    }

    /** La quantité est en grammes, les autres valeurs sont pour 100 g. */
    public static class Food {
        public String name;
        public float quantity;
        public float calories;
        public float protein;
        public float carbs;
        public float fats;
        public float fiber;
    }
}
