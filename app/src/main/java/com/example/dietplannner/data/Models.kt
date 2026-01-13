package com.example.dietplannner.data

import java.util.UUID

data class FamilyMember(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val dietaryPreference: String = ""
)

enum class MealType {
    BREAKFAST, LUNCH, DINNER
}

enum class DayOfWeek {
    MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY;

    fun displayName(): String = name.lowercase().replaceFirstChar { it.uppercase() }
    fun shortName(): String = name.take(3)
}

data class WeeklyPlan(
    val meals: Map<Pair<DayOfWeek, MealType>, String> = emptyMap()
) {
    fun getMeal(day: DayOfWeek, type: MealType): String {
        return meals[day to type] ?: ""
    }

    fun setMeal(day: DayOfWeek, type: MealType, mealName: String): WeeklyPlan {
        return copy(meals = meals + (day to type to mealName))
    }

    fun clear(): WeeklyPlan = WeeklyPlan()
}

object MealSuggestions {
    val breakfast = listOf(
        "Toast & Eggs",
        "Oatmeal",
        "Cereal",
        "Pancakes",
        "Fruit Bowl",
        "Sandwich",
        "Milk & Bread",
        "Poha",
        "Upma",
        "Paratha",
        "Idli",
        "Dosa"
    )

    val lunch = listOf(
        "Rice & Dal",
        "Roti & Sabzi",
        "Fried Rice",
        "Pasta",
        "Noodles",
        "Salad",
        "Biryani",
        "Khichdi",
        "Sandwich",
        "Pulao",
        "Rajma Rice",
        "Chole Rice"
    )

    val dinner = listOf(
        "Roti & Curry",
        "Rice & Curry",
        "Soup & Bread",
        "Pasta",
        "Noodles",
        "Dal & Rice",
        "Khichdi",
        "Pizza",
        "Salad",
        "Paratha",
        "Dosa",
        "Light Snacks"
    )

    fun forMealType(type: MealType): List<String> = when (type) {
        MealType.BREAKFAST -> breakfast
        MealType.LUNCH -> lunch
        MealType.DINNER -> dinner
    }
}
