-- Crée la base et les 12 tables si elles n'existent pas. Rien n'est supprimé.
IF DB_ID(N'GymAppEtudiant') IS NULL CREATE DATABASE GymAppEtudiant;
GO
USE GymAppEtudiant;
GO
IF OBJECT_ID(N'dbo.Users', N'U') IS NULL
CREATE TABLE dbo.Users (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(10) NOT NULL
);
GO
IF OBJECT_ID(N'dbo.UserProfiles', N'U') IS NULL
CREATE TABLE dbo.UserProfiles (
    id INT IDENTITY(1,1) PRIMARY KEY,
    userId INT NOT NULL REFERENCES dbo.Users(id) UNIQUE,
    age INT NOT NULL,
    height REAL NOT NULL,
    weight REAL NOT NULL,
    fitnessGoal VARCHAR(30) NOT NULL,
    activityLevel VARCHAR(30) NOT NULL
);
GO
IF OBJECT_ID(N'dbo.Exercises', N'U') IS NULL
CREATE TABLE dbo.Exercises (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    muscleGroup VARCHAR(100) NOT NULL,
    description VARCHAR(500) NOT NULL,
    defaultSets INT NOT NULL,
    defaultReps INT NOT NULL,
    caloriesPerRep REAL NOT NULL
);
GO
IF OBJECT_ID(N'dbo.WorkoutPlans', N'U') IS NULL
CREATE TABLE dbo.WorkoutPlans (
    id INT IDENTITY(1,1) PRIMARY KEY,
    userId INT NOT NULL REFERENCES dbo.Users(id),
    goal VARCHAR(30) NOT NULL,
    durationWeeks INT NOT NULL,
    daysPerWeek INT NOT NULL,
    createdAt DATETIME2 NOT NULL
);
GO
IF OBJECT_ID(N'dbo.WorkoutExercises', N'U') IS NULL
CREATE TABLE dbo.WorkoutExercises (
    id INT IDENTITY(1,1) PRIMARY KEY,
    workoutPlanId INT NOT NULL REFERENCES dbo.WorkoutPlans(id),
    exerciseId INT NOT NULL REFERENCES dbo.Exercises(id),
    sets INT NOT NULL,
    reps INT NOT NULL,
    orderIndex INT NOT NULL,
    restTimeSec INT NOT NULL,
    dayNumber INT NOT NULL,
    dayFocus VARCHAR(100) NULL
);
GO
IF OBJECT_ID(N'dbo.FoodItems', N'U') IS NULL
CREATE TABLE dbo.FoodItems (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    quantityPerUnit REAL NOT NULL,
    unit VARCHAR(20) NOT NULL
);
GO
IF OBJECT_ID(N'dbo.NutritionInfo', N'U') IS NULL
CREATE TABLE dbo.NutritionInfo (
    id INT IDENTITY(1,1) PRIMARY KEY,
    foodItemId INT NOT NULL REFERENCES dbo.FoodItems(id) UNIQUE,
    calories REAL NOT NULL,
    protein REAL NOT NULL,
    carbs REAL NOT NULL,
    fats REAL NOT NULL,
    fiber REAL NOT NULL
);
GO
IF OBJECT_ID(N'dbo.Meals', N'U') IS NULL
CREATE TABLE dbo.Meals (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    mealType VARCHAR(30) NOT NULL,
    calories INT NOT NULL
);
GO
IF OBJECT_ID(N'dbo.MealFoodItems', N'U') IS NULL
CREATE TABLE dbo.MealFoodItems (
    id INT IDENTITY(1,1) PRIMARY KEY,
    mealId INT NOT NULL REFERENCES dbo.Meals(id),
    foodItemId INT NOT NULL REFERENCES dbo.FoodItems(id),
    quantity REAL NOT NULL,
    unit VARCHAR(20) NOT NULL
);
GO
IF OBJECT_ID(N'dbo.MealPlans', N'U') IS NULL
CREATE TABLE dbo.MealPlans (
    id INT IDENTITY(1,1) PRIMARY KEY,
    userId INT NOT NULL REFERENCES dbo.Users(id),
    dietType VARCHAR(30) NOT NULL,
    dailyCalories INT NOT NULL,
    createdAt DATETIME2 NOT NULL
);
GO
IF OBJECT_ID(N'dbo.MealPlanMeals', N'U') IS NULL
CREATE TABLE dbo.MealPlanMeals (
    id INT IDENTITY(1,1) PRIMARY KEY,
    mealPlanId INT NOT NULL REFERENCES dbo.MealPlans(id),
    mealId INT NOT NULL REFERENCES dbo.Meals(id),
    dayOfWeek INT NOT NULL,
    timeOfDay VARCHAR(30) NOT NULL,
    orderIndex INT NOT NULL
);
GO
IF OBJECT_ID(N'dbo.ProgressTracker', N'U') IS NULL
CREATE TABLE dbo.ProgressTracker (
    id INT IDENTITY(1,1) PRIMARY KEY,
    userId INT NOT NULL REFERENCES dbo.Users(id),
    entryDate DATE NOT NULL,
    weight REAL NOT NULL,
    caloriesConsumed INT NOT NULL,
    workoutsCompleted INT NOT NULL,
    notes VARCHAR(500) NOT NULL
);
GO
