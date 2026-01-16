package com.example.dietplannner.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dietplannner.data.entities.FoodCategory
import com.example.dietplannner.data.entities.FoodItem
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodItemDao {
    @Query("SELECT * FROM food_items ORDER BY name ASC")
    fun getAllFoods(): Flow<List<FoodItem>>

    @Query("SELECT * FROM food_items WHERE id = :id")
    suspend fun getFoodById(id: Long): FoodItem?

    @Query("SELECT * FROM food_items WHERE category = :category ORDER BY name ASC")
    fun getFoodsByCategory(category: FoodCategory): Flow<List<FoodItem>>

    @Query("SELECT * FROM food_items WHERE name LIKE '%' || :query || '%' OR nameUrdu LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchFoods(query: String): Flow<List<FoodItem>>

    @Query("SELECT * FROM food_items WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteFoods(): Flow<List<FoodItem>>

    @Query("SELECT * FROM food_items WHERE isCustom = 1 ORDER BY name ASC")
    fun getCustomFoods(): Flow<List<FoodItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(food: FoodItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(foods: List<FoodItem>)

    @Update
    suspend fun update(food: FoodItem)

    @Delete
    suspend fun delete(food: FoodItem)

    @Query("UPDATE food_items SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun getFoodCount(): Int

    // Get recently used foods (foods that appear in meal entries)
    @Query("""
        SELECT f.* FROM food_items f
        INNER JOIN meal_entries m ON f.id = m.foodItemId
        GROUP BY f.id
        ORDER BY MAX(m.date) DESC
        LIMIT :limit
    """)
    fun getRecentlyUsedFoods(limit: Int = 10): Flow<List<FoodItem>>
}
