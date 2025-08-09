package com.example.musicplayeronewithhilt

import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.support.v4.media.session.MediaSessionCompat
import androidx.core.app.NotificationCompat

class MusicService:Service() {
    private var myBinder = MyBinder()
    var mediaPlayer:MediaPlayer? = null
    private lateinit var meddiaSession:MediaSessionCompat
    private lateinit var runnable:Runnable

    override fun onBind(intent: Intent?): IBinder? {
        meddiaSession = MediaSessionCompat(baseContext,"My Fucking Music")
        return myBinder
    }
    inner class MyBinder:Binder(){
        fun currentService(): MusicService {
            return this@MusicService
        }
    }
    fun showNotification(playPauseBtn:Int){
        val prevIntent = Intent(baseContext,notificationReceiver::class.java).setAction(ApplicationClass.PREVIOUS)
        val prevPendingIntent = PendingIntent.getBroadcast(baseContext,0,prevIntent,PendingIntent.FLAG_IMMUTABLE)

        val playIntent = Intent(baseContext,notificationReceiver::class.java).setAction(ApplicationClass.PLAY)
        val playPendingIntent = PendingIntent.getBroadcast(baseContext,0,playIntent,PendingIntent.FLAG_IMMUTABLE)

        val nextIntent = Intent(baseContext,notificationReceiver::class.java).setAction(ApplicationClass.NEXT)
        val nextPendingIntent = PendingIntent.getBroadcast(baseContext,0,nextIntent,PendingIntent.FLAG_IMMUTABLE)

        val exitIntent = Intent(baseContext,notificationReceiver::class.java).setAction(ApplicationClass.EXIT)
        val exitPendingIntent = PendingIntent.getBroadcast(baseContext,0,exitIntent,PendingIntent.FLAG_IMMUTABLE)



        val notification = NotificationCompat.Builder(baseContext,ApplicationClass.CHANNEL_ID)
            .setContentTitle(PlayerActivity.musicListPA[PlayerActivity.songPosition].title)
            .setContentText(PlayerActivity.musicListPA[PlayerActivity.songPosition].artist)
            .setSmallIcon(R.drawable.fly_kick_icon)
            .setLargeIcon(BitmapFactory.decodeResource(resources,R.drawable.musicnotes))
            .setStyle(androidx.media.app.NotificationCompat.MediaStyle().setMediaSession(meddiaSession.sessionToken))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .addAction(R.drawable.baseline_skip_previous_24,"previous",prevPendingIntent)
            .addAction(playPauseBtn,"play",playPendingIntent)
            .addAction(R.drawable.baseline_skip_next_24,"next",nextPendingIntent)
            .addAction(R.drawable.baseline_close_24,"close",exitPendingIntent)
            .build()
        startForeground(13,notification)
    }
    fun seekBarSetup(){
        runnable = Runnable {
            PlayerActivity.binding.seekBarStart.text = Global().formateDuration(PlayerActivity.musicService!!.mediaPlayer!!.currentPosition.toLong())
            PlayerActivity.binding.seekBarPA.progress = mediaPlayer!!.currentPosition
            Handler(Looper.getMainLooper()).postDelayed(runnable,100)
        }
        Handler(Looper.getMainLooper()).postDelayed(runnable,0)
    }
}