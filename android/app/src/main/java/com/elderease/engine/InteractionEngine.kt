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
    fun onRequestScreenshot(): Triple<Bitmap?, String, Unit>? = null
    fun onRequestInference(text: String, screenshot: Bitmap?, screenText: String): AssistanceResponse? = null
    fun onRequestTts(text: String) {}
    fun onError(message: String) {}
}

class InteractionEngine(private val listener: EngineEventListener) {

    var state: EngineState = EngineState.IDLE
        private set

    private var lastSpeechText: String = ""
    private var lastResponse: AssistanceResponse? = null

    fun onBallClick() {
        when (state) {
            EngineState.IDLE -> transition(EngineState.LISTENING) {
                listener.onRequestSpeechRecognition()
            }
            EngineState.WAITING_USER -> transition(EngineState.LISTENING) {
                listener.onRequestSpeechRecognition()
            }
            else -> { /* ignore */ }
        }
    }

    fun onSpeechResult(text: String) {
        if (state != EngineState.LISTENING) return
        lastSpeechText = text
        transition(EngineState.PROCESSING) {
            val screenData = listener.onRequestScreenshot()
            val screenshot = screenData?.first
            val screenText = screenData?.second ?: ""
            listener.onRequestInference(text, screenshot, screenText)
        }
    }

    fun onInferenceResult(response: AssistanceResponse) {
        if (state != EngineState.PROCESSING) return
        lastResponse = response
        transition(EngineState.SPEAKING) {
            listener.onRequestTts(response.nextStep)
        }
    }

    fun onTtsComplete() {
        if (state != EngineState.SPEAKING) return
        if (lastResponse?.isComplete == true) {
            transition(EngineState.IDLE) {}
        } else {
            transition(EngineState.WAITING_USER) {}
        }
    }

    fun reset() {
        transition(EngineState.IDLE) {}
    }

    private fun transition(newState: EngineState, action: () -> Unit) {
        state = newState
        listener.onStateChanged(newState)
        action()
    }
}
