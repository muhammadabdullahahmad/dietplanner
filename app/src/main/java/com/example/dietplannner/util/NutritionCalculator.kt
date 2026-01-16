package com.example.dietplannner.util

import com.example.dietplannner.data.entities.ActivityLevel
import com.example.dietplannner.data.entities.DietGoal
import com.example.dietplannner.data.entities.Gender
import com.example.dietplannner.data.entities.UserProfile
import kotlin.math.pow
import kotlin.math.roundToInt

object NutritionCalculator {

    /**
     * Calculate Basal Metabolic Rate using Mifflin-St Jeor equation
     * This is the number of calories your body needs at complete rest
     */
    fun calculateBMR(
        weightKg: Float,
        heightCm: Float,
        age: Int,
        gender: Gender
    ): Int {
        val bmr = when (gender) {
            Gender.MALE -> (10 * weightKg) + (6.25 * heightCm) - (5 * age) + 5
            Gender.FEMALE -> (10 * weightKg) + (6.25 * heightCm) - (5 * age) - 161
        }
        return bmr.roundToInt()
    }

    /**
     * Calculate Total Daily Energy Expenditure
     * BMR multiplied by activity level factor
     */
    fun calculateTDEE(bmr: Int, activityLevel: ActivityLevel): Int {
        return (bmr * activityLevel.multiplier).roundToInt()
    }

    /**
     * Calculate daily calorie target based on goal
     * Lose: -500 calories (approx 0.5kg/week loss)
     * Gain: +500 calories (approx 0.5kg/week gain)
     * Maintain: same as TDEE
     */
    fun calculateDailyCalorieTarget(tdee: Int, goal: DietGoal): Int {
        return when (goal) {
            DietGoal.LOSE -> (tdee - 500).coerceAtLeast(1200) // Never go below 1200
            DietGoal.GAIN -> tdee + 500
            DietGoal.MAINTAIN -> tdee
        }
    }

    /**
     * Calculate all nutrition targets from user profile
     */
    fun calculateTargetsFromProfile(profile: UserProfile): NutritionTargets {
        val bmr = calculateBMR(profile.weightKg, profile.heightCm, profile.age, profile.gender)
        val tdee = calculateTDEE(bmr, profile.activityLevel)
        val dailyCalories = calculateDailyCalorieTarget(tdee, profile.goal)
        val macros = calculateMacros(dailyCalories, profile.goal)

        return NutritionTargets(
            bmr = bmr,
            tdee = tdee,
            dailyCalories = dailyCalories,
            protein = macros.protein,
            carbs = macros.carbs,
            fat = macros.fat
        )
    }

    /**
     * Calculate macro split based on calories and goal
     * Lose: Higher protein (30%), moderate carbs (40%), lower fat (30%)
     * Gain: Moderate protein (25%), higher carbs (50%), moderate fat (25%)
     * Maintain: Balanced (25% protein, 50% carbs, 25% fat)
     */
    fun calculateMacros(dailyCalories: Int, goal: DietGoal): MacroTargets {
        val (proteinPercent, carbsPercent, fatPercent) = when (goal) {
            DietGoal.LOSE -> Triple(0.30, 0.40, 0.30)
            DietGoal.GAIN -> Triple(0.25, 0.50, 0.25)
            DietGoal.MAINTAIN -> Triple(0.25, 0.50, 0.25)
        }

        // Protein and carbs = 4 calories per gram, Fat = 9 calories per gram
        val proteinGrams = ((dailyCalories * proteinPercent) / 4).roundToInt()
        val carbsGrams = ((dailyCalories * carbsPercent) / 4).roundToInt()
        val fatGrams = ((dailyCalories * fatPercent) / 9).roundToInt()

        return MacroTargets(
            protein = proteinGrams,
            carbs = carbsGrams,
            fat = fatGrams
        )
    }

    /**
     * Calculate BMI (Body Mass Index)
     */
    fun calculateBMI(weightKg: Float, heightCm: Float): Float {
        val heightM = heightCm / 100
        return weightKg / heightM.pow(2)
    }

    /**
     * Get BMI category
     */
    fun getBMICategory(bmi: Float): BMICategory {
        return when {
            bmi < 18.5 -> BMICategory.UNDERWEIGHT
            bmi < 25 -> BMICategory.NORMAL
            bmi < 30 -> BMICategory.OVERWEIGHT
            else -> BMICategory.OBESE
        }
    }

    /**
     * Calculate ideal weight range based on height (BMI 18.5-24.9)
     */
    fun calculateIdealWeightRange(heightCm: Float): Pair<Float, Float> {
        val heightM = heightCm / 100
        val minWeight = 18.5f * heightM.pow(2)
        val maxWeight = 24.9f * heightM.pow(2)
        return Pair(minWeight, maxWeight)
    }

    /**
     * Calculate water intake target based on weight
     * General rule: 30-35ml per kg of body weight
     */
    fun calculateWaterTarget(weightKg: Float): Int {
        val mlPerDay = (weightKg * 33).roundToInt() // ~33ml per kg
        val glasses = (mlPerDay / 250f).roundToInt() // 250ml per glass
        return glasses.coerceIn(6, 12) // Between 6-12 glasses
    }

    /**
     * Calculate progress percentage
     */
    fun calculateProgress(current: Int, target: Int): Float {
        if (target <= 0) return 0f
        return (current.toFloat() / target * 100).coerceIn(0f, 100f)
    }

    /**
     * Calculate how many calories are remaining
     */
    fun calculateRemainingCalories(consumed: Int, target: Int): Int {
        return (target - consumed).coerceAtLeast(0)
    }

    /**
     * Calculate weight change needed to reach goal
     */
    fun calculateWeightToGoal(currentWeight: Float, goalWeight: Float): Float {
        return goalWeight - currentWeight
    }

    /**
     * Estimate weeks to reach goal weight
     * Assuming healthy rate of 0.5kg per week
     */
    fun estimateWeeksToGoal(currentWeight: Float, goalWeight: Float): Int {
        val difference = kotlin.math.abs(goalWeight - currentWeight)
        return (difference / 0.5f).roundToInt().coerceAtLeast(1)
    }
}

data class NutritionTargets(
    val bmr: Int,
    val tdee: Int,
    val dailyCalories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

data class MacroTargets(
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

enum class BMICategory(val displayName: String, val description: String) {
    UNDERWEIGHT("Underweight", "BMI < 18.5"),
    NORMAL("Normal", "BMI 18.5-24.9"),
    OVERWEIGHT("Overweight", "BMI 25-29.9"),
    OBESE("Obese", "BMI >= 30")
}
