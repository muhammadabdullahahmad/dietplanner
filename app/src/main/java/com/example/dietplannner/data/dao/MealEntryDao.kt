package com.example.dietplannner.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dietplannner.data.entities.MealEntry
import com.example.dietplannner.data.entities.MealType
import kotlinx.coroutines.flow.Flow

data class DailyNutritionSummary(
    val date: String,
    val totalCalories: Int,
    val totalProtein: Float,
    val totalCarbs: Float,
    val totalFat: Float,
    val mealCount: Int
)

@Dao
interface MealEntryDao {
    @Query("SELECT * FROM meal_entries WHERE date = :date ORDER BY mealType ASC")
    fun getMealsForDate(date: String): Flow<List<MealEntry>>

    @Query("SELECT * FROM meal_entries WHERE date = :date AND mealType = :mealType ORDER BY id ASC")
    fun getMealsForDateAndType(date: String, mealType: MealType): Flow<List<MealEntry>>

    @Query("SELECT * FROM meal_entries WHERE id = :id")
    suspend fun getMealById(id: Long): MealEntry?

    @Query("""
        SELECT date,
               SUM(totalCalories) as totalCalories,
               SUM(totalProtein) as totalProtein,
               SUM(totalCarbs) as totalCarbs,
               SUM(totalFat) as totalFat,
               COUNT(*) as mealCount
        FROM meal_entries
        WHERE date = :date
        GROUP BY date
    """)
    fun getDailyNutrition(date: String): Flow<DailyNutritionSummary?>

    @Query("""
        SELECT date,
               SUM(totalCalories) as totalCalories,
               SUM(totalProtein) as totalProtein,
               SUM(totalCarbs) as totalCarbs,
               SUM(totalFat) as totalFat,
               COUNT(*) as mealCount
        FROM meal_entries
        WHERE date BETWEEN :startDate AND :endDate
        GROUP BY date
        ORDER BY date ASC
    """)
    fun getNutritionForDateRange(startDate: String, endDate: String): Flow<List<DailyNutritionSummary>>

    @Query("SELECT SUM(totalCalories) FROM meal_entries WHERE date = :date")
    fun getTotalCaloriesForDate(date: String): Flow<Int?>

    @Query("SELECT SUM(totalProtein) FROM meal_entries WHERE date = :date")
    fun getTotalProteinForDate(date: String): Flow<Float?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meal: MealEntry): Long

    @Update
    suspend fun update(meal: MealEntry)

    @Delete
    suspend fun delete(meal: MealEntry)

    @Query("DELETE FROM meal_entries WHERE date = :date")
    suspend fun deleteAllForDate(date: String)

    @Query("DELETE FROM meal_entries WHERE date = :date AND mealType = :mealType")
    suspend fun deleteAllForDateAndType(date: String, mealType: MealType)

    // Copy meals from one date to another
    @Query("""
        INSERT INTO meal_entries (date, mealType, foodItemId, foodName, servingSize, servingCount, totalCalories, totalProtein, totalCarbs, totalFat, notes)
        SELECT :toDate, mealType, foodItemId, foodName, servingSize, servingCount, totalCalories, totalProtein, totalCarbs, totalFat, notes
        FROM meal_entries
        WHERE date = :fromDate
    """)
    suspend fun copyMealsToDate(fromDate: String, toDate: String)

    // Get average daily calories for a date range
    @Query("""
        SELECT AVG(dailyTotal) FROM (
            SELECT SUM(totalCalories) as dailyTotal
            FROM meal_entries
            WHERE date BETWEEN :startDate AND :endDate
            GROUP BY date
        )
    """)
    suspend fun getAverageDailyCalories(startDate: String, endDate: String): Float?
}
