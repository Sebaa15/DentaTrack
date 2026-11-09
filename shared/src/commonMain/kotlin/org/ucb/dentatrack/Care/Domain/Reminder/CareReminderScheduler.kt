package org.ucb.dentatrack.Care.Domain.Reminder

interface CareReminderScheduler {
    fun isSupported(): Boolean
    fun canNotify(): Boolean
    fun isEnabled(userId: String): Boolean
    fun setEnabled(userId: String, enabled: Boolean)
    fun scheduleTest(userId: String)
}