package org.ucb.dentatrack.ArtificialIntelligence.Domain.Model

enum class AiMood {
    STARTING,
    PROGRESSING,
    COMPLETED
}

data class AiFeedback(
    val mood: AiMood,
    val message: String
)

data class AiAnalysis(
    val explanation: String,
    val feedback: AiFeedback
)