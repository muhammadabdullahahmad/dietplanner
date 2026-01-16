package com.example.dietplannner.data

import androidx.room.TypeConverter
import com.example.dietplannner.data.entities.ActivityLevel
import com.example.dietplannner.data.entities.DietGoal
import com.example.dietplannner.data.entities.FoodCategory
import com.example.dietplannner.data.entities.Gender
import com.example.dietplannner.data.entities.MealType

class Converters {
    // Gender
    @TypeConverter
    fun fromGender(value: Gender): String = value.name

    @TypeConverter
    fun toGender(value: String): Gender = Gender.valueOf(value)

    // ActivityLevel
    @TypeConverter
    fun fromActivityLevel(value: ActivityLevel): String = value.name

    @TypeConverter
    fun toActivityLevel(value: String): ActivityLevel = ActivityLevel.valueOf(value)

    // DietGoal
    @TypeConverter
    fun fromDietGoal(value: DietGoal): String = value.name

    @TypeConverter
    fun toDietGoal(value: String): DietGoal = DietGoal.valueOf(value)

    // FoodCategory
    @TypeConverter
    fun fromFoodCategory(value: FoodCategory): String = value.name

    @TypeConverter
    fun toFoodCategory(value: String): FoodCategory = FoodCategory.valueOf(value)

    // MealType
    @TypeConverter
    fun fromMealType(value: MealType): String = value.name

    @TypeConverter
    fun toMealType(value: String): MealType = MealType.valueOf(value)
}
