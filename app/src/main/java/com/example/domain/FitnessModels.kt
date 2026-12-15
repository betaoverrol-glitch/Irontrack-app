package com.example.domain

enum class Gender(val label: String) {
    MALE("Male"),
    FEMALE("Female")
}

enum class ExperienceLevel(val label: String, val subtitle: String) {
    BEGINNER("Beginner", "0–1 years of structured training"),
    INTERMEDIATE("Intermediate", "1–3 years consistent lifting"),
    ADVANCED("Advanced", "3+ years progressive overload")
}

enum class FitnessGoalType(val label: String, val description: String) {
    MUSCLE_GAIN("Muscle Gain", "Controlled calorie surplus with progressive resistance"),
    FAT_LOSS("Fat Loss", "Moderate calorie deficit while preserving lean strength"),
    MAINTAIN("Maintain Weight", "Energy balance around estimated TDEE"),
    GENERAL_FITNESS("General Fitness", "Balanced conditioning, strength, and recovery")
}

enum class ActivityLevel(val label: String, val multiplier: Double, val description: String) {
    SEDENTARY("Sedentary", 1.2, "Desk job, minimal daily movement"),
    LIGHTLY_ACTIVE("Lightly Active", 1.375, "Light walking or 1–2 sessions/week"),
    MODERATELY_ACTIVE("Moderately Active", 1.55, "Active lifestyle or 3–5 workouts/week"),
    VERY_ACTIVE("Very Active", 1.725, "Hard training 6–7 days/week"),
    EXTREMELY_ACTIVE("Extremely Active", 1.9, "Physical labor + intense daily training")
}

enum class MeasurementUnit(val label: String) {
    METRIC("Metric (kg, cm, ml)"),
    IMPERIAL("Imperial (lbs, in, oz)")
}

enum class CalendarSystem(val label: String) {
    ETHIOPIAN("Ethiopian"),
    GREGORIAN("Gregorian")
}

enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACKS("Snacks")
}

enum class SleepQuality(val label: String, val score: Int) {
    POOR("Poor", 1),
    FAIR("Fair", 2),
    GOOD("Good", 3),
    EXCELLENT("Excellent", 4)
}

enum class PhotoCategory(val label: String) {
    FRONT("Front"),
    SIDE("Side"),
    BACK("Back")
}

enum class TimeRangeFilter(val label: String, val days: Int?) {
    DAYS_7("7D", 7),
    DAYS_30("30D", 30),
    DAYS_90("90D", 90),
    MONTHS_6("6M", 180),
    YEAR_1("1Y", 365),
    ALL_TIME("All", null)
}

enum class MuscleGainPace(val label: String, val guidance: String) {
    TOO_SLOW("Below Target Pace", "Average weekly weight change is slower than your gradual gain target."),
    ON_TARGET("On Target", "Average weekly trend matches a sustainable lean-gain pace."),
    TOO_FAST("Above Target Pace", "Weight is rising faster than target; consider trimming surplus slightly."),
    INSUFFICIENT_DATA("Need More Logs", "Log weight across at least 2 weeks to evaluate weekly average pace.")
}
