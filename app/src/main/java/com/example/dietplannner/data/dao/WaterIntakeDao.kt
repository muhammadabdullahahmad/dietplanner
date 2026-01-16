package com.example.dietplannner.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dietplannner.data.entities.WaterIntake
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterIntakeDao {
    @Query("SELECT * FROM water_intake WHERE date = :date")
    fun getWaterIntake(date: String): Flow<WaterIntake?>

    @Query("SELECT * FROM water_intake WHERE date = :date")
    suspend fun getWaterIntakeOnce(date: String): WaterIntake?

    @Query("SELECT * FROM water_intake WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getWaterIntakeForRange(startDate: String, endDate: String): Flow<List<WaterIntake>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(waterIntake: WaterIntake)

    @Update
    suspend fun update(waterIntake: WaterIntake)

    @Query("UPDATE water_intake SET glasses = glasses + 1 WHERE date = :date")
    suspend fun incrementGlasses(date: String)

    @Query("UPDATE water_intake SET glasses = MAX(0, glasses - 1) WHERE date = :date")
    suspend fun decrementGlasses(date: String)

    // Initialize today's water intake if not exists
    @Query("""
        INSERT OR IGNORE INTO water_intake (date, glasses, targetGlasses)
        VALUES (:date, 0, 8)
    """)
    suspend fun initializeDateIfNeeded(date: String)

    // Get average glasses per day for a date range
    @Query("SELECT AVG(glasses) FROM water_intake WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getAverageGlasses(startDate: String, endDate: String): Float?
}
