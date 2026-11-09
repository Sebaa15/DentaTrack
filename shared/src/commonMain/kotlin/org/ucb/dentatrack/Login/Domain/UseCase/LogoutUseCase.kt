package org.ucb.dentatrack.Login.Domain.UseCase

import org.ucb.dentatrack.Login.Domain.Repository.LoginRepository
import org.ucb.dentatrack.Care.Domain.Reminder.CareReminderScheduler

class LogoutUseCase(
    private val repository: LoginRepository,
    private val careReminderScheduler: CareReminderScheduler
) {

    suspend operator fun invoke() {

        val userId = runCatching {
            repository.getCurrentUser()?.id
        }.getOrNull()

        if (userId != null) {
            runCatching {
                careReminderScheduler.setEnabled(
                    userId = userId,
                    enabled = false
                )
            }
        }

        repository.logout()
    }
}