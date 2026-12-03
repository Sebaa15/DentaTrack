package org.ucb.dentatrack.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import org.koin.android.ext.koin.androidContext
import org.ucb.dentatrack.ArtificialIntelligence.Domain.Security.AiTokenStore
import org.ucb.dentatrack.ArtificialIntelligence.Data.Security.AndroidAiTokenStore
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import org.ucb.dentatrack.ArtificialIntelligence.Data.Repository.KtorAiRepository
import org.ucb.dentatrack.ArtificialIntelligence.Domain.Repository.AiRepository

val androidAiModule = module {
    single {

        HttpClient(OkHttp) {

            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                    }
                )
            }

            install(HttpTimeout) {
                requestTimeoutMillis = 90000
                connectTimeoutMillis = 15000
            }
        }
    }

    single<AiRepository> {
        KtorAiRepository(
            client = get(),
            baseUrl = "https://cb4f-200-58-87-194.ngrok-free.app"
        )
    }
    single<AiTokenStore> {
        AndroidAiTokenStore(androidContext())
    }
}