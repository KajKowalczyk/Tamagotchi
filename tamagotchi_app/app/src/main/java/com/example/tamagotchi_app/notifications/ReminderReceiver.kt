package com.example.tamagotchi_app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

// Odbiera zdarzenia alarmu systemowego i wyświetla odpowiednie powiadomienie.
class ReminderReceiver : BroadcastReceiver(){
    override fun onReceive(context: Context?, intent: Intent?) {
        if(intent?.action == "ACTION_SET_EXACT_ALARM"){
            val appContext = context!!.applicationContext ?: return
            val alarmTypeName = intent.getStringExtra("EXTRA_MESSAGE") ?: return
            val alarmType = AlarmType.valueOf(alarmTypeName)
            Notifications(appContext).showNotification(
                alarmType.notificationId,
                alarmType.title,
                alarmType.message
            )
        }
    }
}