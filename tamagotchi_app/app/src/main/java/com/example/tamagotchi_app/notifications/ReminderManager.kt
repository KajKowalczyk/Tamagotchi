package com.example.tamagotchi_app.notifications

import android.content.Context
import com.example.tamagotchi_app.character.CharacterStats

class ReminderManager(
    private val context: Context,
    private val alarmScheduler: AlarmScheduler = AlarmScheduler(),
    private val notifications: Notifications = Notifications(context)
) {
    private fun clearReminder(alarmType: AlarmType) {
        alarmScheduler.cancelAlarm(context, alarmType)
        notifications.cancelNotification(alarmType.notificationId)
    }

    fun clearAllReminders() {
        AlarmType.entries.forEach { alarmType ->
            clearReminder(alarmType)
        }
    }

    fun scheduleOfflineAlarms(stats: CharacterStats) {
        val now = System.currentTimeMillis()

        AlarmType.entries.forEach { alarmType ->
            val currentValue = when (alarmType) {
                AlarmType.HUNGER -> stats.hunger
                AlarmType.THIRST -> stats.thirst
                AlarmType.CLEANLINESS -> stats.cleanliness
                AlarmType.HAPPINESS -> stats.happiness
                AlarmType.FATIGUE -> stats.fatigue
            }

            val ticksUntilThreshold = when (alarmType.direction) {
                AlarmDirection.DECREASES -> currentValue - alarmType.threshold
                AlarmDirection.INCREASES -> alarmType.threshold - currentValue
            }

            val delayMillis = if (ticksUntilThreshold <= 0) {
                10_000L
            } else {
                ticksUntilThreshold * alarmType.tickSeconds * 1000L
            }

            alarmScheduler.triggerAtMillis(
                context,
                now + delayMillis,
                alarmType
            )
        }
    }
}