package org.ucb.dentatrack.ArtificialIntelligence.Data.Repository

import org.ucb.dentatrack.ArtificialIntelligence.Domain.Model.AiAnalysis
import org.ucb.dentatrack.ArtificialIntelligence.Domain.Model.AiFeedback
import org.ucb.dentatrack.ArtificialIntelligence.Domain.Model.AiMood
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess

import kotlinx.serialization.Serializable

import org.ucb.dentatrack.ArtificialIntelligence.Domain.Repository.AiRepository
import org.ucb.dentatrack.TreatmentPlan.Domain.Model.TreatmentStep

@Serializable
private data class AiStepDto(
    val title: String,
    val status: String
)

@Serializable
private data class AiExplainRequest(
    val steps: List<AiStepDto>
)

@Serializable
private data class AiFeedbackDto(
    val mood: String,
    val message: String
)

@Serializable
private data class AiExplainResponse(
    val explanation: String,
    val feedback: AiFeedbackDto
)

class KtorAiRepository(
    private val client: HttpClient,
    private val baseUrl: String
) : AiRepository {

    override suspend fun explainTreatmentPlan(
        steps: List<TreatmentStep>,
        accessToken: String
    ): AiAnalysis {

        val request = AiExplainRequest(
            steps = steps.map {
                AiStepDto(
                    title = it.title,
                    status = it.status.name
                )
            }
        )

        val response = client.post(
            "${baseUrl.trimEnd('/')}/ai/explain"
        ) {
            contentType(ContentType.Application.Json)

            // Credencial temporal introducida en la app
            header("X-DentaTrack-Token", accessToken)

            // Evitar la página informativa de ngrok
            header("ngrok-skip-browser-warning", "1")

            setBody(request)
        }

        if (!response.status.isSuccess()) {

            val message = when (response.status) {
                HttpStatusCode.Unauthorized ->
                    "Token temporal incorrecto"

                HttpStatusCode.TooManyRequests ->
                    "Se alcanzó el límite de uso de IA"

                else ->
                    "Error HTTP ${response.status.value}"
            }

            throw IllegalStateException(message)
        }

        val result = response.body<AiExplainResponse>()

        if (
            result.explanation.isBlank() ||
            result.feedback.message.isBlank()
        ) {
            throw IllegalStateException(
                "La IA devolvió un análisis incompleto"
            )
        }

        val mood = AiMood.valueOf(
            result.feedback.mood
        )

        return AiAnalysis(
            explanation = result.explanation,
            feedback = AiFeedback(
                mood = mood,
                message = result.feedback.message
            )
        )
    }
}