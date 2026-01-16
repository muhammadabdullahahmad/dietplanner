package com.example.dietplannner.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dietplannner.data.entities.WeightLog
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightLogDao {
    @Query("SELECT * FROM weight_log ORDER BY date DESC")
    fun getAllWeightLogs(): Flow<List<WeightLog>>

    @Query("SELECT * FROM weight_log ORDER BY date DESC LIMIT 1")
    fun getLatestWeight(): Flow<WeightLog?>

    @Query("SELECT * FROM weight_log ORDER BY date DESC LIMIT 1")
    suspend fun getLatestWeightOnce(): WeightLog?

    @Query("SELECT * FROM weight_log WHERE date = :date")
    suspend fun getWeightForDate(date: String): WeightLog?

    @Query("SELECT * FROM weight_log WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getWeightLogsForRange(startDate: String, endDate: String): Flow<List<WeightLog>>

    @Query("SELECT * FROM weight_log ORDER BY date DESC LIMIT :limit")
    fun getRecentWeightLogs(limit: Int): Flow<List<WeightLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(weightLog: WeightLog): Long

    @Update
    suspend fun update(weightLog: WeightLog)

    @Delete
    suspend fun delete(weightLog: WeightLog)

    @Query("DELETE FROM weight_log WHERE id = :id")
    suspend fun deleteById(id: Long)

    // Get weight change between two dates
    @Query("""
        SELECT
            (SELECT weightKg FROM weight_log WHERE date <= :endDate ORDER BY date DESC LIMIT 1) -
            (SELECT weightKg FROM weight_log WHERE date <= :startDate ORDER BY date DESC LIMIT 1)
    """)
    suspend fun getWeightChange(startDate: String, endDate: String): Float?

    // Get average weight for a date range
    @Query("SELECT AVG(weightKg) FROM weight_log WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getAverageWeight(startDate: String, endDate: String): Float?
}
