package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val timestamp: Long,
    val type: String,
    val productName: String,
    val estimatedGram: String,
    val calories: String,
    val macrosSummary: String,
    val healthScore: Int,
    val shortResult: String
)
