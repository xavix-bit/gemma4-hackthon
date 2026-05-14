package com.elderease.engine

import com.elderease.model.AssistanceResponse
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class InteractionEngineTest {

    private lateinit var engine: InteractionEngine
    private val stateChanges = mutableListOf<EngineState>()

    @Before
    fun setup() {
        stateChanges.clear()
        engine = InteractionEngine(object : EngineEventListener {
            override fun onStateChanged(state: EngineState) {
                stateChanges.add(state)
            }
        })
    }

    @Test
    fun `initial state is IDLE`() {
        assertEquals(EngineState.IDLE, engine.state)
    }

    @Test
    fun `ball click in IDLE transitions to LISTENING`() {
        engine.onBallClick()
        assertEquals(EngineState.LISTENING, engine.state)
        assertEquals(listOf(EngineState.LISTENING), stateChanges)
    }

    @Test
    fun `speech result in LISTENING transitions to PROCESSING`() {
        engine.onBallClick()
        stateChanges.clear()

        engine.onSpeechResult("微信发照片")
        assertEquals(EngineState.PROCESSING, engine.state)
        assertTrue(stateChanges.contains(EngineState.PROCESSING))
    }

    @Test
    fun `inference result in PROCESSING transitions to SPEAKING`() {
        engine.onBallClick()
        engine.onSpeechResult("test")
        stateChanges.clear()

        val response = AssistanceResponse("理解", "屏幕", "点这个按钮", false)
        engine.onInferenceResult(response)
        assertEquals(EngineState.SPEAKING, engine.state)
        assertTrue(stateChanges.contains(EngineState.SPEAKING))
    }

    @Test
    fun `tts complete in SPEAKING transitions to WAITING_USER when not done`() {
        engine.onBallClick()
        engine.onSpeechResult("test")
        engine.onInferenceResult(AssistanceResponse("", "", "step", false))
        stateChanges.clear()

        engine.onTtsComplete()
        assertEquals(EngineState.WAITING_USER, engine.state)
        assertTrue(stateChanges.contains(EngineState.WAITING_USER))
    }

    @Test
    fun `tts complete in SPEAKING transitions to IDLE when complete`() {
        engine.onBallClick()
        engine.onSpeechResult("test")
        engine.onInferenceResult(AssistanceResponse("", "", "done", true))
        stateChanges.clear()

        engine.onTtsComplete()
        assertEquals(EngineState.IDLE, engine.state)
    }

    @Test
    fun `ball click in WAITING_USER loops back to LISTENING`() {
        engine.onBallClick()
        engine.onSpeechResult("test")
        engine.onInferenceResult(AssistanceResponse("", "", "step", false))
        engine.onTtsComplete()
        stateChanges.clear()

        engine.onBallClick()
        assertEquals(EngineState.LISTENING, engine.state)
    }

    @Test
    fun `ball click in LISTENING is ignored`() {
        engine.onBallClick()
        val stateBefore = engine.state
        stateChanges.clear()

        engine.onBallClick()
        assertEquals(stateBefore, engine.state)
        assertTrue(stateChanges.isEmpty())
    }

    @Test
    fun `speech result in IDLE is ignored`() {
        engine.onSpeechResult("test")
        assertEquals(EngineState.IDLE, engine.state)
        assertTrue(stateChanges.isEmpty())
    }

    @Test
    fun `inference result in IDLE is ignored`() {
        engine.onInferenceResult(AssistanceResponse("", "", "", false))
        assertEquals(EngineState.IDLE, engine.state)
    }

    @Test
    fun `tts complete in IDLE is ignored`() {
        engine.onTtsComplete()
        assertEquals(EngineState.IDLE, engine.state)
    }

    @Test
    fun `reset goes to IDLE from any state`() {
        engine.onBallClick()
        engine.onSpeechResult("test")
        engine.reset()
        assertEquals(EngineState.IDLE, engine.state)
    }

    @Test
    fun `full cycle IDLE to IDLE via complete`() {
        engine.onBallClick()
        assertEquals(EngineState.LISTENING, engine.state)

        engine.onSpeechResult("打电话")
        assertEquals(EngineState.PROCESSING, engine.state)

        engine.onInferenceResult(AssistanceResponse("打电话", "主屏幕", "点电话图标", true))
        assertEquals(EngineState.SPEAKING, engine.state)

        engine.onTtsComplete()
        assertEquals(EngineState.IDLE, engine.state)
    }
}
