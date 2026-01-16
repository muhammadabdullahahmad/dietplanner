package com.example.dietplannner.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDate

enum class MealType(val displayName: String, val order: Int) {
    BREAKFAST("Breakfast", 0),
    LUNCH("Lunch", 1),
    SNACK("Snack", 2),
    DINNER("Dinner", 3)
}

@Entity(
    tableName = "meal_entries",
    foreignKeys = [
        ForeignKey(
            entity = FoodItem::class,
            parentColumns = ["id"],
            childColumns = ["foodItemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("foodItemId"), Index("date")]
)
data class MealEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // ISO format: "2024-01-15"
    val mealType: MealType,
    val foodItemId: Long,
    val foodName: String, // Denormalized for quick display
    val servingSize: Float, // in grams
    val servingCount: Float = 1f, // number of servings
    val totalCalories: Int,
    val totalProtein: Float,
    val totalCarbs: Float,
    val totalFat: Float,
    val notes: String = ""
)
