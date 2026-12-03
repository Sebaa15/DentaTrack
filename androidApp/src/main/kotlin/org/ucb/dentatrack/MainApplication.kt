package org.ucb.dentatrack

import android.app.Application
import com.google.firebase.FirebaseApp
import org.ucb.dentatrack.di.initKoinAndroid
import org.ucb.dentatrack.scheduler.OdontogramCheckScheduler

class MainApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        FirebaseApp.initializeApp(this)
        configureAiAppCheck()
        initKoinAndroid(this)
    }
}
