package org.ucb.dentatrack.scheduler

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import org.ucb.dentatrack.Care.Domain.Reminder.CareReminderScheduler
import java.util.Calendar
import java.util.concurrent.TimeUnit

class CareReminderSchedulerImpl(
    private val context: Context
) : CareReminderScheduler {

    private val preferences = context.getSharedPreferences(
        "care_reminders",
        Context.MODE_PRIVATE
    )

    private val workManager = WorkManager.getInstance(context)

    override fun isSupported(): Boolean = true

    override fun canNotify(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
    }

    override fun isEnabled(userId: String): Boolean {
        return preferences.getBoolean(
            "enabled_$userId",
            false
        )
    }

    override fun setEnabled(
        userId: String,
        enabled: Boolean
    ) {
        if (enabled) {
            require(canNotify()) {
                "Activa el permiso de notificaciones"
            }

            val now = Calendar.getInstance()

            val next = (now.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, 20)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)

                if (!after(now)) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val delay = next.timeInMillis -
                    now.timeInMillis

            val request =
                PeriodicWorkRequestBuilder<CareReminderWorker>(
                    24,
                    TimeUnit.HOURS
                )
                    .setInitialDelay(
                        delay,
                        TimeUnit.MILLISECONDS
                    )
                    .setInputData(
                        workDataOf("userId" to userId)
                    )
                    .build()

            workManager.enqueueUniquePeriodicWork(
                "care_reminder_$userId",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )

            preferences.edit()
                .putBoolean("enabled_$userId", true)
                .apply()

        } else {

            preferences.edit()
                .putBoolean("enabled_$userId", false)
                .apply()

            workManager.cancelUniqueWork(
                "care_reminder_$userId"
            )
        }
    }

    override fun scheduleTest(userId: String) {

        require(isEnabled(userId)) {
            "Primero activa los recordatorios"
        }

        require(canNotify()) {
            "Activa el permiso de notificaciones"
        }

        val request =
            OneTimeWorkRequestBuilder<CareReminderWorker>()
                .setInputData(
                    workDataOf(
                        "userId" to userId,
                        "isTest" to true
                    )
                )
                .build()

        workManager.enqueueUniqueWork(
            "care_reminder_test_$userId",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}