package com.example.data

import com.example.model.NutritionAnalysis
import kotlinx.coroutines.flow.Flow

class ScanHistoryRepository(
    private val dao: ScanHistoryDao
) {
    val history: Flow<List<ScanHistoryEntity>> = dao.observeAll()

    suspend fun saveAnalysis(analysis: NutritionAnalysis, retentionDays: Int) {
        val macros = "P: ${analysis.protein} • K: ${analysis.carbs} • Y: ${analysis.fat}"
        dao.insert(
            ScanHistoryEntity(
                timestamp = System.currentTimeMillis(),
                type = analysis.type.dbValue,
                productName = analysis.productName,
                estimatedGram = analysis.estimatedGram,
                calories = analysis.calories,
                macrosSummary = macros,
                healthScore = analysis.healthScore.coerceIn(0, 100),
                shortResult = analysis.scoreReason
            )
        )
        purgeExpired(retentionDays)
    }

    suspend fun purgeExpired(retentionDays: Int) {
        val clampedDays = retentionDays.coerceAtLeast(1)
        val cutoff = System.currentTimeMillis() - clampedDays * 24L * 60L * 60L * 1000L
        dao.deleteOlderThan(cutoff)
    }

    suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearAll() {
        dao.clearAll()
    }
}
