package org.ucb.dentatrack.ArtificialIntelligence.Domain.Repository

import org.ucb.dentatrack.ArtificialIntelligence.Domain.Model.AiAnalysis
import org.ucb.dentatrack.TreatmentPlan.Domain.Model.TreatmentStep

interface AiRepository {

    suspend fun explainTreatmentPlan(
        steps: List<TreatmentStep>,
        accessToken: String
    ): AiAnalysis
}