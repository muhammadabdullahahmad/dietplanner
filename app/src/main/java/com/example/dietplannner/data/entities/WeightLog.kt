package com.example.dietplannner.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weight_log")
data class WeightLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // ISO format: "2024-01-15"
    val weightKg: Float,
    val notes: String = ""
)
