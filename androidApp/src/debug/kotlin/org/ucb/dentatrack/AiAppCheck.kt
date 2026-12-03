package org.ucb.dentatrack

import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

fun configureAiAppCheck() {
    FirebaseAppCheck.getInstance()
        .installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )
}