package org.ucb.dentatrack

import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

fun configureAiAppCheck() {
    FirebaseAppCheck.getInstance()
        .installAppCheckProviderFactory(
            PlayIntegrityAppCheckProviderFactory.getInstance()
        )
}