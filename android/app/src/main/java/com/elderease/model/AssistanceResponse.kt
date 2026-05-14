package com.elderease.model

data class AssistanceResponse(
    val understanding: String,
    val currentScreen: String,
    val nextStep: String,
    val isComplete: Boolean
)
