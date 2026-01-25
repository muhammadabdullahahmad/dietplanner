package com.example.dietplannner.data

import androidx.room.TypeConverter
import com.example.dietplannner.data.entities.ActivityLevel
import com.example.dietplannner.data.entities.DietPreference
import com.example.dietplannner.data.entities.FoodCategory
import com.example.dietplannner.data.entities.Gender
import com.example.dietplannner.data.entities.MealType
import com.example.dietplannner.data.entities.WeightLossType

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

    // WeightLossType
    @TypeConverter
    fun fromWeightLossType(value: WeightLossType): String = value.name

    @TypeConverter
    fun toWeightLossType(value: String): WeightLossType = WeightLossType.valueOf(value)

    // DietPreference
    @TypeConverter
    fun fromDietPreference(value: DietPreference): String = value.name

    @TypeConverter
    fun toDietPreference(value: String): DietPreference = DietPreference.valueOf(value)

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
