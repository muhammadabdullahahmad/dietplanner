package com.example.dietplannner.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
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
    version = 1,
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

        fun getDatabase(context: Context): DietPlannerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DietPlannerDatabase::class.java,
                    "diet_planner_database"
                )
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
