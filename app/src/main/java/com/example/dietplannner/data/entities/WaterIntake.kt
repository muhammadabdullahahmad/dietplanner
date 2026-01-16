package com.example.dietplannner.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_intake")
data class WaterIntake(
    @PrimaryKey
    val date: String, // ISO format: "2024-01-15"
    val glasses: Int = 0, // Each glass is ~250ml
    val targetGlasses: Int = 8
) {
    val totalMl: Int get() = glasses * 250
    val targetMl: Int get() = targetGlasses * 250
    val progressPercent: Float get() = if (targetGlasses > 0) (glasses.toFloat() / targetGlasses) * 100 else 0f
}
