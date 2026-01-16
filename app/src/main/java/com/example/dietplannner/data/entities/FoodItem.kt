package com.example.dietplannner.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class FoodCategory(val displayName: String, val displayNameUrdu: String) {
    ROTI_BREAD("Roti & Bread", "روٹی"),
    RICE("Rice", "چاول"),
    DAAL("Daal & Lentils", "دال"),
    VEGETABLES("Vegetables", "سبزیاں"),
    MEAT("Meat", "گوشت"),
    EGGS("Eggs", "انڈے"),
    DAIRY("Dairy", "دودھ"),
    FRUITS("Fruits", "پھل"),
    SNACKS("Snacks", "ناشتہ"),
    BEVERAGES("Beverages", "مشروبات"),
    CUSTOM("Custom", "اپنی مرضی")
}

@Entity(tableName = "food_items")
data class FoodItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val nameUrdu: String = "",
    val category: FoodCategory = FoodCategory.CUSTOM,
    val caloriesPer100g: Int = 0,
    val proteinPer100g: Float = 0f,
    val carbsPer100g: Float = 0f,
    val fatPer100g: Float = 0f,
    val fiberPer100g: Float = 0f,
    val defaultServingSize: Float = 100f, // in grams
    val servingUnit: String = "g", // g, piece, cup, bowl, etc.
    val servingDescription: String = "", // e.g., "1 medium chapati", "1 cup"
    val isCustom: Boolean = false,
    val isFavorite: Boolean = false
) {
    // Calculate nutrition for a given serving size
    fun caloriesForServing(servingGrams: Float): Int =
        ((caloriesPer100g * servingGrams) / 100).toInt()

    fun proteinForServing(servingGrams: Float): Float =
        (proteinPer100g * servingGrams) / 100

    fun carbsForServing(servingGrams: Float): Float =
        (carbsPer100g * servingGrams) / 100

    fun fatForServing(servingGrams: Float): Float =
        (fatPer100g * servingGrams) / 100
}
