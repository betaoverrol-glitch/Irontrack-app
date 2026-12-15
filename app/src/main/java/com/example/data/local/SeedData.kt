package com.example.data.local

import com.example.data.local.entity.Exercise
import com.example.data.local.entity.FitnessGoal
import com.example.data.local.entity.FoodItem
import com.example.data.local.entity.WorkoutCategory

object SeedData {

    fun defaultCategories(): List<WorkoutCategory> = listOf(
        WorkoutCategory(name = "Chest", isCustom = false),
        WorkoutCategory(name = "Back", isCustom = false),
        WorkoutCategory(name = "Shoulders", isCustom = false),
        WorkoutCategory(name = "Biceps", isCustom = false),
        WorkoutCategory(name = "Triceps", isCustom = false),
        WorkoutCategory(name = "Forearms", isCustom = false),
        WorkoutCategory(name = "Legs", isCustom = false),
        WorkoutCategory(name = "Abs", isCustom = false),
        WorkoutCategory(name = "Cardio", isCustom = false)
    )

    /**
     * Realistic reference nutrition estimates per 100 g (or standard serving where noted).
     * Users can edit any item's values at any time.
     */
    fun defaultFoodItems(): List<FoodItem> = listOf(
        // Ethiopian Foods
        FoodItem(
            name = "Injera (Teff)",
            category = "Ethiopian",
            servingSizeGrams = 100.0,
            servingLabel = "100 g (~1/2 piece)",
            caloriesPerServing = 148.0,
            proteinPerServing = 4.5,
            carbsPerServing = 29.0,
            fatPerServing = 1.1
        ),
        FoodItem(
            name = "Shiro Wat",
            category = "Ethiopian",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 128.0,
            proteinPerServing = 6.2,
            carbsPerServing = 13.5,
            fatPerServing = 5.4
        ),
        FoodItem(
            name = "Misir Wat (Red Lentil Stew)",
            category = "Ethiopian",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 135.0,
            proteinPerServing = 7.5,
            carbsPerServing = 16.0,
            fatPerServing = 4.5
        ),
        FoodItem(
            name = "Kik Alicha (Split Pea Stew)",
            category = "Ethiopian",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 122.0,
            proteinPerServing = 6.8,
            carbsPerServing = 15.5,
            fatPerServing = 3.6
        ),
        FoodItem(
            name = "Doro Wat (Chicken Stew)",
            category = "Ethiopian",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 185.0,
            proteinPerServing = 15.5,
            carbsPerServing = 5.5,
            fatPerServing = 11.2
        ),
        FoodItem(
            name = "Firfir (Injera Stir-Fry)",
            category = "Ethiopian",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 165.0,
            proteinPerServing = 5.0,
            carbsPerServing = 23.0,
            fatPerServing = 5.8
        ),
        FoodItem(
            name = "Genfo (Barley Porridge)",
            category = "Ethiopian",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 142.0,
            proteinPerServing = 3.8,
            carbsPerServing = 24.5,
            fatPerServing = 3.2
        ),
        FoodItem(
            name = "Ethiopian Bread (Dabo)",
            category = "Ethiopian",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 265.0,
            proteinPerServing = 8.2,
            carbsPerServing = 51.0,
            fatPerServing = 2.8
        ),
        FoodItem(
            name = "Boiled Beans (Ful)",
            category = "Ethiopian",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 118.0,
            proteinPerServing = 7.8,
            carbsPerServing = 19.5,
            fatPerServing = 1.2
        ),
        FoodItem(
            name = "Cooked Lentils",
            category = "Ethiopian",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 116.0,
            proteinPerServing = 9.0,
            carbsPerServing = 20.1,
            fatPerServing = 0.4
        ),
        FoodItem(
            name = "Boiled Potatoes",
            category = "Ethiopian",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 87.0,
            proteinPerServing = 1.9,
            carbsPerServing = 20.1,
            fatPerServing = 0.1
        ),

        // Affordable Options
        FoodItem(
            name = "Roasted Peanuts",
            category = "Affordable",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 585.0,
            proteinPerServing = 24.4,
            carbsPerServing = 21.3,
            fatPerServing = 49.7
        ),
        FoodItem(
            name = "Banana",
            category = "Affordable",
            servingSizeGrams = 100.0,
            servingLabel = "100 g (~1 medium)",
            caloriesPerServing = 89.0,
            proteinPerServing = 1.1,
            carbsPerServing = 22.8,
            fatPerServing = 0.3
        ),
        FoodItem(
            name = "Whole Milk",
            category = "Affordable",
            servingSizeGrams = 100.0,
            servingLabel = "100 ml",
            caloriesPerServing = 61.0,
            proteinPerServing = 3.2,
            carbsPerServing = 4.8,
            fatPerServing = 3.3
        ),
        FoodItem(
            name = "Plain Yogurt",
            category = "Affordable",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 61.0,
            proteinPerServing = 3.5,
            carbsPerServing = 4.7,
            fatPerServing = 3.3
        ),
        FoodItem(
            name = "Cooked White Rice",
            category = "Affordable",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 130.0,
            proteinPerServing = 2.7,
            carbsPerServing = 28.2,
            fatPerServing = 0.3
        ),
        FoodItem(
            name = "Cooked Pasta",
            category = "Affordable",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 158.0,
            proteinPerServing = 5.8,
            carbsPerServing = 30.9,
            fatPerServing = 0.9
        ),
        FoodItem(
            name = "Rolled Oats (Dry)",
            category = "Affordable",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 389.0,
            proteinPerServing = 16.9,
            carbsPerServing = 66.3,
            fatPerServing = 6.9
        ),
        FoodItem(
            name = "Boiled Eggs",
            category = "Affordable",
            servingSizeGrams = 100.0,
            servingLabel = "100 g (~2 eggs)",
            caloriesPerServing = 155.0,
            proteinPerServing = 12.6,
            carbsPerServing = 1.1,
            fatPerServing = 10.6
        ),
        FoodItem(
            name = "Whole Wheat Bread",
            category = "Affordable",
            servingSizeGrams = 100.0,
            servingLabel = "100 g (~3 slices)",
            caloriesPerServing = 247.0,
            proteinPerServing = 13.0,
            carbsPerServing = 41.3,
            fatPerServing = 3.4
        ),

        // General Options
        FoodItem(
            name = "Grilled Chicken Breast",
            category = "General",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 165.0,
            proteinPerServing = 31.0,
            carbsPerServing = 0.0,
            fatPerServing = 3.6
        ),
        FoodItem(
            name = "Lean Beef",
            category = "General",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 215.0,
            proteinPerServing = 26.0,
            carbsPerServing = 0.0,
            fatPerServing = 11.8
        ),
        FoodItem(
            name = "Grilled Tilapia Fish",
            category = "General",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 128.0,
            proteinPerServing = 26.2,
            carbsPerServing = 0.0,
            fatPerServing = 2.7
        ),
        FoodItem(
            name = "Cooked Brown Rice",
            category = "General",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 112.0,
            proteinPerServing = 2.3,
            carbsPerServing = 23.5,
            fatPerServing = 0.8
        ),
        FoodItem(
            name = "Avocado",
            category = "General",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 160.0,
            proteinPerServing = 2.0,
            carbsPerServing = 8.5,
            fatPerServing = 14.7
        ),
        FoodItem(
            name = "Mixed Vegetables (Steamed)",
            category = "General",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 54.0,
            proteinPerServing = 2.8,
            carbsPerServing = 11.2,
            fatPerServing = 0.4
        ),
        FoodItem(
            name = "Fresh Mixed Fruit (Apple / Orange)",
            category = "General",
            servingSizeGrams = 100.0,
            servingLabel = "100 g",
            caloriesPerServing = 50.0,
            proteinPerServing = 0.6,
            carbsPerServing = 12.6,
            fatPerServing = 0.2
        )
    )

    fun defaultExercises(): List<Exercise> = listOf(
        // Chest
        Exercise(
            name = "Bench Press",
            category = "Chest",
            targetMuscle = "Pectoralis Major, Anterior Deltoids, Triceps",
            equipment = "Barbell & Flat Bench",
            instructions = "Set shoulder blades firmly on bench, lower bar under control to mid-chest, and press upward with stable feet.",
            defaultSets = 4, defaultReps = 8, defaultWeightKg = 40.0, defaultRestSeconds = 120
        ),
        Exercise(
            name = "Incline Dumbbell Press",
            category = "Chest",
            targetMuscle = "Upper Chest (Clavicular Head)",
            equipment = "Dumbbells & Incline Bench",
            instructions = "Set bench at 30-45 degrees, press dumbbells up over upper chest, and lower slowly to stretch.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 15.0, defaultRestSeconds = 90
        ),
        Exercise(
            name = "Chest Fly",
            category = "Chest",
            targetMuscle = "Pectoralis Major",
            equipment = "Dumbbells or Cable Machine",
            instructions = "Keep a slight elbow bend, open arms wide to feel chest stretch, and bring hands together smoothly.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 10.0, defaultRestSeconds = 75
        ),
        Exercise(
            name = "Push-ups",
            category = "Chest",
            targetMuscle = "Chest, Front Shoulders, Triceps, Core",
            equipment = "Bodyweight",
            instructions = "Maintain a rigid plank line from head to heels, lower chest near the floor, and push away cleanly.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 0.0, defaultRestSeconds = 60
        ),

        // Back
        Exercise(
            name = "Lat Pulldown",
            category = "Back",
            targetMuscle = "Latissimus Dorsi, Upper Back",
            equipment = "Cable Pulldown Machine",
            instructions = "Grip slightly wider than shoulders, pull bar toward upper chest by driving elbows down.",
            defaultSets = 4, defaultReps = 10, defaultWeightKg = 35.0, defaultRestSeconds = 90
        ),
        Exercise(
            name = "Seated Cable Row",
            category = "Back",
            targetMuscle = "Mid-Back, Rhomboids, Lats",
            equipment = "Seated Row Cable",
            instructions = "Keep torso upright, pull handle to lower ribs, and squeeze shoulder blades together.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 35.0, defaultRestSeconds = 90
        ),
        Exercise(
            name = "Barbell Row",
            category = "Back",
            targetMuscle = "Lats, Traps, Rear Delts, Lower Back",
            equipment = "Barbell",
            instructions = "Hinge at hips with a flat back, row barbell toward navel, and control the eccentric lowering.",
            defaultSets = 4, defaultReps = 8, defaultWeightKg = 40.0, defaultRestSeconds = 120
        ),
        Exercise(
            name = "Pull-ups",
            category = "Back",
            targetMuscle = "Lats, Biceps, Upper Back",
            equipment = "Pull-up Bar",
            instructions = "Start from a dead hang, pull chest toward bar without swinging, and lower slowly.",
            defaultSets = 3, defaultReps = 8, defaultWeightKg = 0.0, defaultRestSeconds = 120
        ),

        // Shoulders
        Exercise(
            name = "Shoulder Press",
            category = "Shoulders",
            targetMuscle = "Anterior & Medial Deltoids, Triceps",
            equipment = "Barbell or Dumbbells",
            instructions = "Brace core, press weight overhead until elbows lock softly, and lower to collarbone height.",
            defaultSets = 4, defaultReps = 8, defaultWeightKg = 25.0, defaultRestSeconds = 90
        ),
        Exercise(
            name = "Lateral Raises",
            category = "Shoulders",
            targetMuscle = "Lateral Deltoids",
            equipment = "Dumbbells",
            instructions = "Lift dumbbells out to the sides up to shoulder height with controlled tempo, avoiding momentum.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 7.5, defaultRestSeconds = 60
        ),
        Exercise(
            name = "Rear Delt Fly",
            category = "Shoulders",
            targetMuscle = "Posterior Deltoids, Upper Back",
            equipment = "Dumbbells or Reverse Pec Deck",
            instructions = "Hinge forward slightly and sweep arms outward squeezing rear shoulders.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 6.0, defaultRestSeconds = 60
        ),

        // Biceps
        Exercise(
            name = "Dumbbell Curl",
            category = "Biceps",
            targetMuscle = "Biceps Brachii",
            equipment = "Dumbbells",
            instructions = "Keep elbows tucked at your sides, curl dumbbells with palms up, and lower slowly.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 10.0, defaultRestSeconds = 60
        ),
        Exercise(
            name = "Hammer Curl",
            category = "Biceps",
            targetMuscle = "Brachialis, Biceps, Forearms",
            equipment = "Dumbbells",
            instructions = "Hold dumbbells with neutral palms facing each other and curl cleanly without shoulder swing.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 10.0, defaultRestSeconds = 60
        ),
        Exercise(
            name = "Barbell Curl",
            category = "Biceps",
            targetMuscle = "Biceps Brachii",
            equipment = "Barbell / EZ-Bar",
            instructions = "Grip at shoulder width, curl bar smoothly to shoulder level, and resist on the way down.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 20.0, defaultRestSeconds = 75
        ),

        // Triceps
        Exercise(
            name = "Triceps Pushdown",
            category = "Triceps",
            targetMuscle = "Triceps Lateral & Medial Heads",
            equipment = "Cable Machine (Rope / Bar)",
            instructions = "Pin elbows by your ribs and extend forearms fully downward.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 20.0, defaultRestSeconds = 60
        ),
        Exercise(
            name = "Overhead Extension",
            category = "Triceps",
            targetMuscle = "Triceps Long Head",
            equipment = "Dumbbell or Cable",
            instructions = "Keep upper arms close to ears, lower weight behind head for a deep stretch, and extend overhead.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 15.0, defaultRestSeconds = 60
        ),
        Exercise(
            name = "Skull Crushers",
            category = "Triceps",
            targetMuscle = "Triceps Brachii",
            equipment = "EZ-Bar or Dumbbells & Bench",
            instructions = "Lie on flat bench, hinge strictly at the elbows to lower weight toward forehead, and press back up.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 20.0, defaultRestSeconds = 75
        ),

        // Forearms
        Exercise(
            name = "Wrist Curl",
            category = "Forearms",
            targetMuscle = "Forearm Flexors",
            equipment = "Barbell or Dumbbells",
            instructions = "Rest forearms on thighs or bench with palms up, curl wrists smoothly through full range.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 10.0, defaultRestSeconds = 45
        ),
        Exercise(
            name = "Farmer's Walk",
            category = "Forearms",
            targetMuscle = "Grip, Forearms, Traps, Core",
            equipment = "Heavy Dumbbells",
            instructions = "Hold heavy weights at sides with tall posture and walk controlled steps for time/distance.",
            defaultSets = 3, defaultReps = 1, defaultWeightKg = 20.0, defaultRestSeconds = 90
        ),

        // Legs
        Exercise(
            name = "Barbell Squat",
            category = "Legs",
            targetMuscle = "Quadriceps, Glutes, Core",
            equipment = "Barbell & Squat Rack",
            instructions = "Brace core, sit hips back and down until thighs are at least parallel, and drive through mid-foot.",
            defaultSets = 4, defaultReps = 8, defaultWeightKg = 50.0, defaultRestSeconds = 150
        ),
        Exercise(
            name = "Romanian Deadlift",
            category = "Legs",
            targetMuscle = "Hamstrings, Glutes, Spinal Erectors",
            equipment = "Barbell or Dumbbells",
            instructions = "With soft knees and neutral spine, push hips back keeping bar close to legs until hamstrings stretch.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 45.0, defaultRestSeconds = 120
        ),
        Exercise(
            name = "Leg Press",
            category = "Legs",
            targetMuscle = "Quadriceps, Glutes",
            equipment = "Leg Press Machine",
            instructions = "Place feet shoulder-width on sled, lower knees deeply without lifting hips, and press firmly.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 80.0, defaultRestSeconds = 90
        ),
        Exercise(
            name = "Walking Lunges",
            category = "Legs",
            targetMuscle = "Quads, Glutes, Adductors",
            equipment = "Dumbbells or Bodyweight",
            instructions = "Step forward into a 90-degree lunge with upright torso and drive through front heel.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 10.0, defaultRestSeconds = 75
        ),

        // Abs
        Exercise(
            name = "Crunches",
            category = "Abs",
            targetMuscle = "Rectus Abdominis",
            equipment = "Mat",
            instructions = "Curl ribcage toward pelvis using abdominal tension without pulling on your neck.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 0.0, defaultRestSeconds = 45
        ),
        Exercise(
            name = "Leg Raises",
            category = "Abs",
            targetMuscle = "Lower Abs & Hip Flexors",
            equipment = "Mat or Captain's Chair",
            instructions = "Keep lower back pressed against mat/pad, raise straight legs up, and lower slowly.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 0.0, defaultRestSeconds = 45
        ),
        Exercise(
            name = "Plank",
            category = "Abs",
            targetMuscle = "Transverse Abdominis, Core Stabilizers",
            equipment = "Mat (seconds as reps)",
            instructions = "Hold forearm plank with glutes and abs braced for target duration (e.g., 45–60 sec).",
            defaultSets = 3, defaultReps = 45, defaultWeightKg = 0.0, defaultRestSeconds = 45
        ),

        // Cardio
        Exercise(
            name = "Treadmill Run",
            category = "Cardio",
            targetMuscle = "Cardiovascular Endurance",
            equipment = "Treadmill (minutes as reps)",
            instructions = "Maintain steady aerobic pace or intervals with upright running posture.",
            defaultSets = 1, defaultReps = 20, defaultWeightKg = 0.0, defaultRestSeconds = 60
        ),
        Exercise(
            name = "Stationary Cycling",
            category = "Cardio",
            targetMuscle = "Cardiovascular & Quads",
            equipment = "Stationary Bike (minutes as reps)",
            instructions = "Set comfortable saddle height and cycle at moderate-to-vigorous cadence.",
            defaultSets = 1, defaultReps = 25, defaultWeightKg = 0.0, defaultRestSeconds = 60
        ),
        Exercise(
            name = "Jump Rope",
            category = "Cardio",
            targetMuscle = "Calves, Conditioning, Coordination",
            equipment = "Jump Rope",
            instructions = "Jump lightly on the balls of your feet turning the rope from the wrists.",
            defaultSets = 4, defaultReps = 60, defaultWeightKg = 0.0, defaultRestSeconds = 45
        )
    )

    fun defaultGoals(): List<FitnessGoal> = listOf(
        FitnessGoal(goalKey = "TARGET_WEIGHT", title = "Target Body Weight", targetValue = 75.0, unit = "kg"),
        FitnessGoal(goalKey = "DAILY_CALORIES", title = "Daily Calories", targetValue = 2300.0, unit = "kcal"),
        FitnessGoal(goalKey = "DAILY_PROTEIN", title = "Daily Protein", targetValue = 130.0, unit = "g"),
        FitnessGoal(goalKey = "DAILY_WATER", title = "Daily Water", targetValue = 2800.0, unit = "ml"),
        FitnessGoal(goalKey = "WEEKLY_WORKOUTS", title = "Weekly Workouts", targetValue = 4.0, unit = "sessions"),
        FitnessGoal(goalKey = "SLEEP_DURATION", title = "Sleep Duration", targetValue = 8.0, unit = "hrs"),
        FitnessGoal(goalKey = "EXERCISE_STRENGTH", title = "Bench Press Strength", targetValue = 60.0, unit = "kg", exerciseName = "Bench Press")
    )
}
