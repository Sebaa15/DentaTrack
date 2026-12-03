package org.ucb.dentatrack.di

import org.koin.dsl.module
import org.ucb.dentatrack.Care.Domain.Reminder.CareReminderScheduler
import org.ucb.dentatrack.sheduler.OdontogramWorkScheduler

fun initKoinIos() {

    initKoin {

        modules(
            iosDatabaseModule,
            iosWorkModule,
            iosAiModule
        )
    }
}
val iosWorkModule = module {
    single<OdontogramWorkScheduler> {
        object : OdontogramWorkScheduler {
            override fun schedule(userId: String) {}
            override fun cancel() {}
        }
    }
    single<CareReminderScheduler> {
        object : CareReminderScheduler {

            override fun isSupported() = false

            override fun canNotify() = false

            override fun isEnabled(userId: String) = false

            override fun setEnabled(
                userId: String,
                enabled: Boolean
            ) {}

            override fun scheduleTest(userId: String) {}
        }
    }
}