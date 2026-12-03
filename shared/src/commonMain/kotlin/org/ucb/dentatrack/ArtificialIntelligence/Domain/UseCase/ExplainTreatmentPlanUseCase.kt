package org.ucb.dentatrack.ArtificialIntelligence.Domain.UseCase

import org.ucb.dentatrack.ArtificialIntelligence.Domain.Model.AiAnalysis
import org.ucb.dentatrack.ArtificialIntelligence.Domain.Repository.AiRepository
import org.ucb.dentatrack.TreatmentPlan.Domain.Model.TreatmentStep

class ExplainTreatmentPlanUseCase(
    private val repository: AiRepository
) {

    suspend operator fun invoke(
        steps: List<TreatmentStep>,
        accessToken: String
    ): AiAnalysis {

        require(steps.isNotEmpty()) {
            "No hay etapas para explicar"
        }

        require(steps.size <= 20) {
            "El máximo permitido es de 20 etapas"
        }

        require(accessToken.isNotBlank()) {
            "Introduce el token temporal"
        }

        return repository.explainTreatmentPlan(
            steps = steps,
            accessToken = accessToken.trim()
        )
    }
}