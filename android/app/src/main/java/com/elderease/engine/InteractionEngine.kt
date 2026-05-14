package com.elderease.engine

import android.graphics.Bitmap
import com.elderease.model.AssistanceResponse

enum class EngineState {
    IDLE,
    LISTENING,
    PROCESSING,
    SPEAKING,
    WAITING_USER
}

interface EngineEventListener {
    fun onStateChanged(state: EngineState) {}
    fun onRequestSpeechRecognition() {}
    fun onRequestScreenshot(): Triple<Bitmap?, String>? = null
    fun onRequestInference(text: String, screenshot: Bitmap?, screenText: String): AssistanceResponse? = null
    fun onRequestTts(text: String) {}
    fun onError(message: String) {}
}

class InteractionEngine(private val listener: EngineEventListener) {
    var state: EngineState = EngineState.IDLE
        private set

    fun onBallClick() {}
    fun onSpeechResult(text: String) {}
    fun onInferenceResult(response: AssistanceResponse) {}
    fun onTtsComplete() {}
    fun reset() {}
}
