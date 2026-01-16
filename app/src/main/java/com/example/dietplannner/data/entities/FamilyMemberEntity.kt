package com.example.dietplannner.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val age: Int = 0,
    val dietaryPreference: String = "", // e.g., "Vegetarian", "No restrictions"
    val dailyCalorieTarget: Int = 2000
)
