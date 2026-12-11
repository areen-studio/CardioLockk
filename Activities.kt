package com.cardiolock.app

data class CardioItem(val name: String, val category: String)

object Activities {

    private fun group(category: String, vararg names: String): List<CardioItem> =
        names.map { CardioItem(it, category) }

    val all: List<CardioItem> =
        group(
            "Outdoors",
            "Brisk walking", "Jogging", "Sprint intervals", "Hill repeats", "Trail running",
            "Hiking", "Road cycling", "Mountain biking", "Nordic walking", "Inline skating"
        ) + group(
            "Gym machines",
            "Treadmill run", "Incline treadmill walk", "Stationary bike", "Spin class", "Elliptical",
            "Rowing machine", "Stair climber", "Air bike", "Ski erg", "Recumbent bike"
        ) + group(
            "At home, no equipment",
            "Jumping jacks", "High knees", "Burpees", "Mountain climbers", "Jump rope",
            "Skater jumps", "Butt kicks", "Squat jumps", "Shadow boxing", "Dance cardio"
        ) + group(
            "Water and sports",
            "Swimming laps", "Water aerobics", "Aqua jogging", "Kayaking", "Football (soccer)",
            "Basketball", "Tennis", "Badminton", "Volleyball", "Squash"
        ) + group(
            "Intense and mixed",
            "HIIT circuit", "Tabata", "Battle ropes", "Kettlebell swings", "Sled push",
            "Boxing bag rounds", "Kickboxing", "Step aerobics", "Stair running", "Circuit training"
        )
}
