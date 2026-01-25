package com.example.dietplannner.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dietplannner.data.entities.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(profile: UserProfile)

    @Update
    suspend fun update(profile: UserProfile)

    @Query("UPDATE user_profile SET dailyCalorieTarget = :calories, dailyProteinTarget = :protein, dailyCarbsTarget = :carbs, dailyFatTarget = :fat WHERE id = 1")
    suspend fun updateTargets(calories: Int, protein: Int, carbs: Int, fat: Int)

    @Query("UPDATE user_profile SET weightKg = :weight WHERE id = 1")
    suspend fun updateWeight(weight: Float)

    @Query("SELECT onboardingCompleted FROM user_profile WHERE id = 1")
    fun isOnboardingComplete(): Flow<Boolean?>

    @Query("UPDATE user_profile SET onboardingCompleted = 1 WHERE id = 1")
    suspend fun markOnboardingComplete()
}
