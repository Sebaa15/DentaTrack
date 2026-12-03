package org.ucb.dentatrack.ArtificialIntelligence.Data.Security

import android.content.Context
import org.ucb.dentatrack.ArtificialIntelligence.Domain.Security.AiTokenStore

class AndroidAiTokenStore(
    context: Context
) : AiTokenStore {

    private val preferences = context.getSharedPreferences(
        "dentatrack_ai_demo",
        Context.MODE_PRIVATE
    )

    override fun load(): String {
        return preferences.getString(
            "access_token",
            ""
        ).orEmpty()
    }

    override fun save(token: String) {
        preferences.edit()
            .putString("access_token", token)
            .apply()
    }
}