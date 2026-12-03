package org.ucb.dentatrack.di

import org.koin.dsl.module
import org.ucb.dentatrack.ArtificialIntelligence.Domain.Model.AiAnalysis
import org.ucb.dentatrack.ArtificialIntelligence.Domain.Repository.AiRepository
import org.ucb.dentatrack.TreatmentPlan.Domain.Model.TreatmentStep

val iosAiModule = module {

    single<AiRepository> {

        object : AiRepository {

            override suspend fun explainTreatmentPlan(
                steps: List<TreatmentStep>,
                accessToken: String
            ): AiAnalysis {

                throw UnsupportedOperationException(
                    "La demostración de IA está habilitada solo en Android"
                )
            }
        }
    }
}