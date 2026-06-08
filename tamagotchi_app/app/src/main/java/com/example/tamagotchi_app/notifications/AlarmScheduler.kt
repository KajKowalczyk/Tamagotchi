package com.example.tamagotchi_app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

// Planuje i anuluje alarmy systemowe wywołujące powiadomienia.
class AlarmScheduler {
    // Ustawia dokładny alarm, który wyzwoli się w podanym czasie.
    fun triggerAtMillis(context: Context, time: Long, alarmType: AlarmType) {
        val intent = Intent(
            context,
            ReminderReceiver::class.java
        ).apply {
            action = "ACTION_SET_EXACT_ALARM"
            putExtra("EXTRA_MESSAGE", alarmType.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmType.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        // Sprawdzenie wersji API
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                time,
                pendingIntent
            )
            return
        }
        alarmManager.setExact(
            AlarmManager.RTC_WAKEUP,
            time,
            pendingIntent
        )
    }
    // Anuluje wcześniej zaplanowany alarm danego typu.
    fun cancelAlarm(context: Context, alarmType: AlarmType){
        val intent = Intent(context, ReminderReceiver::class.java).apply{
            action = "ACTION_SET_EXACT_ALARM"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmType.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)

    }
}
