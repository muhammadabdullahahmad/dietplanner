package com.example.dietplannner.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.dietplannner.data.dao.FamilyMemberDao
import com.example.dietplannner.data.dao.FoodItemDao
import com.example.dietplannner.data.dao.MealEntryDao
import com.example.dietplannner.data.dao.UserProfileDao
import com.example.dietplannner.data.dao.WaterIntakeDao
import com.example.dietplannner.data.dao.WeightLogDao
import com.example.dietplannner.data.entities.FamilyMemberEntity
import com.example.dietplannner.data.entities.FoodItem
import com.example.dietplannner.data.entities.MealEntry
import com.example.dietplannner.data.entities.UserProfile
import com.example.dietplannner.data.entities.WaterIntake
import com.example.dietplannner.data.entities.WeightLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfile::class,
        FoodItem::class,
        MealEntry::class,
        WaterIntake::class,
        WeightLog::class,
        FamilyMemberEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DietPlannerDatabase : RoomDatabase() {

    abstract fun userProfileDao(): UserProfileDao
    abstract fun foodItemDao(): FoodItemDao
    abstract fun mealEntryDao(): MealEntryDao
    abstract fun waterIntakeDao(): WaterIntakeDao
    abstract fun weightLogDao(): WeightLogDao
    abstract fun familyMemberDao(): FamilyMemberDao

    companion object {
        @Volatile
        private var INSTANCE: DietPlannerDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Create a new table with the updated schema
                db.execSQL("""
                    CREATE TABLE user_profile_new (
                        id INTEGER PRIMARY KEY NOT NULL DEFAULT 1,
                        name TEXT NOT NULL DEFAULT '',
                        age INTEGER NOT NULL DEFAULT 25,
                        gender TEXT NOT NULL DEFAULT 'MALE',
                        heightCm REAL NOT NULL DEFAULT 170.0,
                        weightKg REAL NOT NULL DEFAULT 70.0,
                        goalWeightKg REAL NOT NULL DEFAULT 65.0,
                        activityLevel TEXT NOT NULL DEFAULT 'MODERATE',
                        weightLossType TEXT NOT NULL DEFAULT 'BALANCED_WEIGHT_LOSS',
                        dietPreference TEXT NOT NULL DEFAULT 'PAKISTANI_FOOD',
                        dailyCalorieTarget INTEGER NOT NULL DEFAULT 2000,
                        dailyProteinTarget INTEGER NOT NULL DEFAULT 100,
                        dailyCarbsTarget INTEGER NOT NULL DEFAULT 250,
                        dailyFatTarget INTEGER NOT NULL DEFAULT 65,
                        useMetricUnits INTEGER NOT NULL DEFAULT 1,
                        mealRemindersEnabled INTEGER NOT NULL DEFAULT 1,
                        waterRemindersEnabled INTEGER NOT NULL DEFAULT 1,
                        onboardingCompleted INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())

                // Copy data from old table, mapping goal to weightLossType
                db.execSQL("""
                    INSERT INTO user_profile_new (
                        id, name, age, gender, heightCm, weightKg, goalWeightKg,
                        activityLevel, weightLossType, dietPreference,
                        dailyCalorieTarget, dailyProteinTarget, dailyCarbsTarget, dailyFatTarget,
                        useMetricUnits, mealRemindersEnabled, waterRemindersEnabled, onboardingCompleted
                    )
                    SELECT
                        id, name, age, gender, heightCm, weightKg, goalWeightKg,
                        activityLevel,
                        CASE goal
                            WHEN 'LOSE' THEN 'BALANCED_WEIGHT_LOSS'
                            WHEN 'MAINTAIN' THEN 'HEALTHY_LIFESTYLE'
                            WHEN 'GAIN' THEN 'MUSCLE_FAT_LOSS'
                            ELSE 'BALANCED_WEIGHT_LOSS'
                        END,
                        'PAKISTANI_FOOD',
                        dailyCalorieTarget, dailyProteinTarget, dailyCarbsTarget, dailyFatTarget,
                        useMetricUnits, mealRemindersEnabled, waterRemindersEnabled, 1
                    FROM user_profile
                """.trimIndent())

                // Drop old table
                db.execSQL("DROP TABLE user_profile")

                // Rename new table
                db.execSQL("ALTER TABLE user_profile_new RENAME TO user_profile")
            }
        }

        fun getDatabase(context: Context): DietPlannerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DietPlannerDatabase::class.java,
                    "diet_planner_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Pre-populate the database with Pakistani foods
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database)
                    }
                }
            }
        }

        private suspend fun populateDatabase(database: DietPlannerDatabase) {
            // Insert default user profile
            database.userProfileDao().insertOrUpdate(UserProfile())

            // Insert all Pakistani foods
            val foods = PakistaniFoodData.getAllFoods()
            database.foodItemDao().insertAll(foods)
        }
    }
}
