package com.example.musicplayeronewithhilt

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ApplicationClass:Application() {
    companion object{
        const val CHANNEL_ID = "channel1"
        const val PLAY = "play"
        const val NEXT = "next"
        const val PREVIOUS = "previous"
        const val EXIT = "exit"
    }
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            val notificationChannel = NotificationChannel(CHANNEL_ID,"Now Playing from foreground",NotificationManager.IMPORTANCE_HIGH)
            notificationChannel.description = "this is important"

            val notificationmanager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationmanager.createNotificationChannel(notificationChannel)
        }
    }
}