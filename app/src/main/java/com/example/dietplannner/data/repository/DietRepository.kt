package com.example.dietplannner.data.repository

import com.example.dietplannner.data.DietPlannerDatabase
import com.example.dietplannner.data.dao.DailyNutritionSummary
import com.example.dietplannner.data.entities.FamilyMemberEntity
import com.example.dietplannner.data.entities.FoodCategory
import com.example.dietplannner.data.entities.FoodItem
import com.example.dietplannner.data.entities.MealEntry
import com.example.dietplannner.data.entities.MealType
import com.example.dietplannner.data.entities.UserProfile
import com.example.dietplannner.data.entities.WaterIntake
import com.example.dietplannner.data.entities.WeightLog
import kotlinx.coroutines.flow.Flow

class DietRepository(private val database: DietPlannerDatabase) {

    // User Profile
    fun getUserProfile(): Flow<UserProfile?> = database.userProfileDao().getProfile()

    suspend fun getUserProfileOnce(): UserProfile? = database.userProfileDao().getProfileOnce()

    suspend fun updateUserProfile(profile: UserProfile) {
        database.userProfileDao().insertOrUpdate(profile)
    }

    suspend fun updateNutritionTargets(calories: Int, protein: Int, carbs: Int, fat: Int) {
        database.userProfileDao().updateTargets(calories, protein, carbs, fat)
    }

    // Onboarding
    fun isOnboardingComplete(): Flow<Boolean?> = database.userProfileDao().isOnboardingComplete()

    suspend fun markOnboardingComplete() {
        database.userProfileDao().markOnboardingComplete()
    }

    // Food Items
    fun getAllFoods(): Flow<List<FoodItem>> = database.foodItemDao().getAllFoods()

    fun getFoodsByCategory(category: FoodCategory): Flow<List<FoodItem>> =
        database.foodItemDao().getFoodsByCategory(category)

    fun searchFoods(query: String): Flow<List<FoodItem>> =
        database.foodItemDao().searchFoods(query)

    fun getFavoriteFoods(): Flow<List<FoodItem>> =
        database.foodItemDao().getFavoriteFoods()

    fun getRecentlyUsedFoods(limit: Int = 10): Flow<List<FoodItem>> =
        database.foodItemDao().getRecentlyUsedFoods(limit)

    suspend fun getFoodById(id: Long): FoodItem? =
        database.foodItemDao().getFoodById(id)

    suspend fun addCustomFood(food: FoodItem): Long =
        database.foodItemDao().insert(food.copy(isCustom = true))

    suspend fun toggleFoodFavorite(id: Long, isFavorite: Boolean) {
        database.foodItemDao().updateFavorite(id, isFavorite)
    }

    // Meal Entries
    fun getMealsForDate(date: String): Flow<List<MealEntry>> =
        database.mealEntryDao().getMealsForDate(date)

    fun getMealsForDateAndType(date: String, mealType: MealType): Flow<List<MealEntry>> =
        database.mealEntryDao().getMealsForDateAndType(date, mealType)

    fun getDailyNutrition(date: String): Flow<DailyNutritionSummary?> =
        database.mealEntryDao().getDailyNutrition(date)

    fun getNutritionForDateRange(startDate: String, endDate: String): Flow<List<DailyNutritionSummary>> =
        database.mealEntryDao().getNutritionForDateRange(startDate, endDate)

    fun getTotalCaloriesForDate(date: String): Flow<Int?> =
        database.mealEntryDao().getTotalCaloriesForDate(date)

    suspend fun addMealEntry(meal: MealEntry): Long =
        database.mealEntryDao().insert(meal)

    suspend fun updateMealEntry(meal: MealEntry) =
        database.mealEntryDao().update(meal)

    suspend fun deleteMealEntry(meal: MealEntry) =
        database.mealEntryDao().delete(meal)

    suspend fun copyMealsToDate(fromDate: String, toDate: String) =
        database.mealEntryDao().copyMealsToDate(fromDate, toDate)

    suspend fun getAverageDailyCalories(startDate: String, endDate: String): Float? =
        database.mealEntryDao().getAverageDailyCalories(startDate, endDate)

    // Water Intake
    fun getWaterIntake(date: String): Flow<WaterIntake?> =
        database.waterIntakeDao().getWaterIntake(date)

    suspend fun initializeWaterIntake(date: String) {
        database.waterIntakeDao().initializeDateIfNeeded(date)
    }

    suspend fun incrementWater(date: String) {
        initializeWaterIntake(date)
        database.waterIntakeDao().incrementGlasses(date)
    }

    suspend fun decrementWater(date: String) {
        database.waterIntakeDao().decrementGlasses(date)
    }

    suspend fun updateWaterIntake(waterIntake: WaterIntake) {
        database.waterIntakeDao().insertOrUpdate(waterIntake)
    }

    fun getWaterIntakeForRange(startDate: String, endDate: String): Flow<List<WaterIntake>> =
        database.waterIntakeDao().getWaterIntakeForRange(startDate, endDate)

    // Weight Logging
    fun getAllWeightLogs(): Flow<List<WeightLog>> =
        database.weightLogDao().getAllWeightLogs()

    fun getLatestWeight(): Flow<WeightLog?> =
        database.weightLogDao().getLatestWeight()

    fun getWeightLogsForRange(startDate: String, endDate: String): Flow<List<WeightLog>> =
        database.weightLogDao().getWeightLogsForRange(startDate, endDate)

    fun getRecentWeightLogs(limit: Int): Flow<List<WeightLog>> =
        database.weightLogDao().getRecentWeightLogs(limit)

    suspend fun addWeightLog(weightLog: WeightLog): Long =
        database.weightLogDao().insert(weightLog)

    suspend fun deleteWeightLog(id: Long) =
        database.weightLogDao().deleteById(id)

    suspend fun getWeightChange(startDate: String, endDate: String): Float? =
        database.weightLogDao().getWeightChange(startDate, endDate)

    // Family Members
    fun getAllFamilyMembers(): Flow<List<FamilyMemberEntity>> =
        database.familyMemberDao().getAllMembers()

    fun getFamilyMemberCount(): Flow<Int> =
        database.familyMemberDao().getMemberCount()

    suspend fun addFamilyMember(member: FamilyMemberEntity): Long =
        database.familyMemberDao().insert(member)

    suspend fun updateFamilyMember(member: FamilyMemberEntity) =
        database.familyMemberDao().update(member)

    suspend fun deleteFamilyMember(id: Long) =
        database.familyMemberDao().deleteById(id)

    // Helper to create meal entry from food item
    fun createMealEntry(
        date: String,
        mealType: MealType,
        food: FoodItem,
        servingCount: Float = 1f
    ): MealEntry {
        val totalServingGrams = food.defaultServingSize * servingCount
        return MealEntry(
            date = date,
            mealType = mealType,
            foodItemId = food.id,
            foodName = food.name,
            servingSize = food.defaultServingSize,
            servingCount = servingCount,
            totalCalories = food.caloriesForServing(totalServingGrams),
            totalProtein = food.proteinForServing(totalServingGrams),
            totalCarbs = food.carbsForServing(totalServingGrams),
            totalFat = food.fatForServing(totalServingGrams)
        )
    }
}
