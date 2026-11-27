package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import com.example.data.ai.PimovilAnalyzerEngine
import com.example.data.local.PimovilDatabase
import com.example.data.model.PimovilAnalysis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PimovilRepository(context: Context) {
    private val db = PimovilDatabase.getDatabase(context)
    private val dao = db.analysisDao()

    fun getAllAnalyses(): Flow<List<PimovilAnalysis>> = dao.getAllAnalyses()

    suspend fun saveAnalysis(analysis: PimovilAnalysis): Long = withContext(Dispatchers.IO) {
        dao.insertAnalysis(analysis)
    }

    suspend fun deleteAnalysis(analysis: PimovilAnalysis) = withContext(Dispatchers.IO) {
        dao.deleteAnalysis(analysis)
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        dao.clearAll()
    }

    suspend fun analyze(input: String, image: Bitmap? = null): PimovilAnalysis = withContext(Dispatchers.Default) {
        PimovilAnalyzerEngine.analyzeInput(input, image)
    }

    suspend fun generateTeardownImage(title: String, chipset: String, resolutionChoice: String): Bitmap =
        withContext(Dispatchers.Default) {
            val resPx = when (resolutionChoice) {
                "4K" -> 4096
                "2K" -> 2048
                else -> 1024
            }
            PimovilAnalyzerEngine.renderTeardownBitmap(title, chipset, resPx)
        }
}
