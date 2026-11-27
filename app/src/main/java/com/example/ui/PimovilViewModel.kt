package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.PimovilChatAdvisor
import com.example.data.model.ChatMessage
import com.example.data.model.MessageSender
import com.example.data.model.PimovilAnalysis
import com.example.data.repository.PimovilRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ScannerUiState {
    data object Idle : ScannerUiState
    data object Scanning : ScannerUiState
    data class Success(val analysis: PimovilAnalysis, val rawJson: String) : ScannerUiState
    data class Error(val message: String) : ScannerUiState
}

sealed interface StudioUiState {
    data object Idle : StudioUiState
    data object Generating : StudioUiState
    data class Success(val bitmap: Bitmap, val resolution: String) : StudioUiState
    data class Error(val message: String) : StudioUiState
}

class PimovilViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PimovilRepository(application)

    private val _scannerUiState = MutableStateFlow<ScannerUiState>(ScannerUiState.Idle)
    val scannerUiState: StateFlow<ScannerUiState> = _scannerUiState.asStateFlow()

    private val _studioUiState = MutableStateFlow<StudioUiState>(StudioUiState.Idle)
    val studioUiState: StateFlow<StudioUiState> = _studioUiState.asStateFlow()

    val historyState: StateFlow<List<PimovilAnalysis>> = repository.getAllAnalyses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedImage = MutableStateFlow<Bitmap?>(null)
    val selectedImage: StateFlow<Bitmap?> = _selectedImage.asStateFlow()

    // Multi-turn Chatbot State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = MessageSender.ASSISTANT,
                text = "¡Hola! Soy tu Asesor de Hardware de πmovil. Estoy aquí para guiarte sobre cómo funciona cada herramienta (Escáner OCR, Ergonomía Thumb Reach, Longevidad Térmica a 5 años, Cupones PIMOVIL y Teardown 1K-4K), o resolver cualquier duda sobre componentes de smartphones. ¿En qué te puedo asesorar hoy?"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    init {
        // Pre-run an initial flagship analysis (Xiaomi 14 Ultra from prompt specification)
        runAnalysis("Xiaomi 14 Ultra")
    }

    fun setSelectedImage(bitmap: Bitmap?) {
        _selectedImage.value = bitmap
    }

    fun runAnalysis(input: String, bitmap: Bitmap? = _selectedImage.value) {
        viewModelScope.launch {
            _scannerUiState.value = ScannerUiState.Scanning
            try {
                kotlinx.coroutines.delay(600) // Brief futuristic telemetry scan animation delay
                val result = repository.analyze(input, bitmap)
                val rawJson = result.toStrictJson()
                _scannerUiState.value = ScannerUiState.Success(result, rawJson)
                // Automatically save into scan history
                repository.saveAnalysis(result)
            } catch (e: Exception) {
                _scannerUiState.value = ScannerUiState.Error(e.localizedMessage ?: "Error en análisis OCR")
            }
        }
    }

    fun generateTeardown(title: String, chipset: String, resolution: String) {
        viewModelScope.launch {
            _studioUiState.value = StudioUiState.Generating
            try {
                kotlinx.coroutines.delay(800) // Realistic rendering pass simulation
                val bitmap = repository.generateTeardownImage(title, chipset, resolution)
                _studioUiState.value = StudioUiState.Success(bitmap, resolution)
            } catch (e: Exception) {
                _studioUiState.value = StudioUiState.Error(e.localizedMessage ?: "Error generando teardown")
            }
        }
    }

    fun sendChatMessage(query: String) {
        if (query.isBlank()) return
        val userMsg = ChatMessage(sender = MessageSender.USER, text = query)
        val currentList = _chatMessages.value.toMutableList().apply { add(userMsg) }
        _chatMessages.value = currentList

        viewModelScope.launch {
            kotlinx.coroutines.delay(400) // Natural thinking latency
            val replyText = PimovilChatAdvisor.generateAdvisorResponse(query, currentList)
            val assistantMsg = ChatMessage(sender = MessageSender.ASSISTANT, text = replyText)
            _chatMessages.value = _chatMessages.value + assistantMsg
        }
    }

    fun deleteAnalysis(analysis: PimovilAnalysis) {
        viewModelScope.launch {
            repository.deleteAnalysis(analysis)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}
