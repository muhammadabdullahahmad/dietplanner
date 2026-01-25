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

enum class WeightLossType(val displayName: String, val description: String) {
    FAST_WEIGHT_LOSS("Fast Weight Loss", "Aggressive calorie deficit for quick results"),
    BALANCED_WEIGHT_LOSS("Balanced Weight Loss", "Moderate deficit for sustainable results"),
    HEALTHY_LIFESTYLE("Healthy Lifestyle", "Maintain weight with healthy eating"),
    MUSCLE_FAT_LOSS("Muscle + Fat Loss", "Build muscle while losing fat")
}

enum class DietPreference(val displayName: String) {
    PAKISTANI_FOOD("Pakistani Food"),
    VEGETARIAN("Vegetarian"),
    HIGH_PROTEIN("High Protein")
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
    val goalWeightKg: Float = 65f,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
    val weightLossType: WeightLossType = WeightLossType.BALANCED_WEIGHT_LOSS,
    val dietPreference: DietPreference = DietPreference.PAKISTANI_FOOD,
    val dailyCalorieTarget: Int = 2000,
    val dailyProteinTarget: Int = 100,
    val dailyCarbsTarget: Int = 250,
    val dailyFatTarget: Int = 65,
    val useMetricUnits: Boolean = true,
    val mealRemindersEnabled: Boolean = true,
    val waterRemindersEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false
)
