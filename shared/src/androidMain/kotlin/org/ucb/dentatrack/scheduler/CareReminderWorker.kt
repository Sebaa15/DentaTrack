package org.ucb.dentatrack.scheduler

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.ucb.dentatrack.Care.Domain.UseCase.GetDailyCareUseCase
import org.ucb.dentatrack.Care.Platform.todayLocalDate
import org.ucb.dentatrack.Login.Domain.UseCase.GetCurrentUserUseCase

class CareReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams),
    KoinComponent {

    private val getDailyCareUseCase:
            GetDailyCareUseCase by inject()

    private val getCurrentUserUseCase:
            GetCurrentUserUseCase by inject()

    override suspend fun doWork(): Result {

        return try {

            val userId = inputData.getString("userId")
                ?: return Result.success()

            val isTest = inputData.getBoolean(
                "isTest",
                false
            )

            val preferences =
                applicationContext.getSharedPreferences(
                    "care_reminders",
                    Context.MODE_PRIVATE
                )

            if (!preferences.getBoolean(
                    "enabled_$userId",
                    false
                )
            ) {
                return Result.success()
            }

            val currentUser = getCurrentUserUseCase()

            if (currentUser?.id != userId) {
                Log.d(
                    "DentaCare",
                    "No hay sesión válida para el recordatorio"
                )
                return Result.success()
            }

            if (!hasNotificationPermission()) {
                Log.d(
                    "DentaCare",
                    "No existe permiso de notificaciones"
                )
                return Result.success()
            }

            val date = todayLocalDate()

            if (
                !isTest &&
                preferences.getString(
                    "sent_$userId",
                    null
                ) == date
            ) {
                return Result.success()
            }

            val items = getDailyCareUseCase(
                userId,
                date
            )

            val pending = items.count {
                !it.completedToday
            }

            if (pending == 0) {
                Log.d(
                    "DentaCare",
                    "No existen cuidados pendientes"
                )
                return Result.success()
            }

            showNotification(
                pending = pending,
                notificationId = userId.toInt()
            )

            if (!isTest) {
                preferences.edit()
                    .putString("sent_$userId", date)
                    .commit()
            }

            Log.d(
                "DentaCare",
                "Recordatorio enviado. Pendientes: $pending"
            )

            Result.success()

        } catch (e: Exception) {

            Log.e(
                "DentaCare",
                "Error en CareReminderWorker",
                e
            )

            Result.retry()
        }
    }

    private fun hasNotificationPermission(): Boolean {

        return Build.VERSION.SDK_INT <
                Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun showNotification(
        pending: Int,
        notificationId: Int
    ) {

        val manager =
            applicationContext.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O
        ) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Recordatorios de cuidados",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            manager.createNotificationChannel(channel)
        }

        val message = if (pending == 1) {
            "Tienes 1 indicación pendiente hoy."
        } else {
            "Tienes $pending indicaciones pendientes hoy."
        }

        val notification =
            NotificationCompat.Builder(
                applicationContext,
                CHANNEL_ID
            )
                .setSmallIcon(
                    android.R.drawable.ic_dialog_info
                )
                .setContentTitle(
                    "DentaTrack · Mis cuidados"
                )
                .setContentText(message)
                .setAutoCancel(true)
                .build()

        manager.notify(
            notificationId,
            notification
        )
    }

    companion object {
        private const val CHANNEL_ID = "care_reminders"
    }
}