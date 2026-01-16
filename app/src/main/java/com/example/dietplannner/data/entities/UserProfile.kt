package com.example.dietplannner.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Gender {
    MALE, FEMALE
}

enum class ActivityLevel(val multiplier: Double, val displayName: String) {
    SEDENTARY(1.2, "Sedentary (little or no exercise)"),
    LIGHT(1.375, "Light (exercise 1-3 days/week)"),
    MODERATE(1.55, "Moderate (exercise 3-5 days/week)"),
    ACTIVE(1.725, "Active (exercise 6-7 days/week)"),
    VERY_ACTIVE(1.9, "Very Active (hard exercise daily)")
}

enum class DietGoal(val displayName: String) {
    LOSE("Lose Weight"),
    MAINTAIN("Maintain Weight"),
    GAIN("Gain Weight")
}

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val id: Int = 1, // Single user, always ID 1
    val name: String = "",
    val age: Int = 25,
    val gender: Gender = Gender.MALE,
    val heightCm: Float = 170f,
    val weightKg: Float = 70f,
    val goalWeightKg: Float = 70f,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
    val goal: DietGoal = DietGoal.MAINTAIN,
    val dailyCalorieTarget: Int = 2000,
    val dailyProteinTarget: Int = 100,
    val dailyCarbsTarget: Int = 250,
    val dailyFatTarget: Int = 65,
    val useMetricUnits: Boolean = true,
    val mealRemindersEnabled: Boolean = true,
    val waterRemindersEnabled: Boolean = true
)
