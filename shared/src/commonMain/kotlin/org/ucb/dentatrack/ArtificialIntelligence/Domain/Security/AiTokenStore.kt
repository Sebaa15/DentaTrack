package org.ucb.dentatrack.ArtificialIntelligence.Domain.Security

interface AiTokenStore {
    fun load(): String
    fun save(token: String)
}