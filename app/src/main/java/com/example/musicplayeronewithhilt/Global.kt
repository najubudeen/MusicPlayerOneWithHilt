package com.example.musicplayeronewithhilt

import java.util.concurrent.TimeUnit

class Global {
    fun formateDuration(duration: Long):String{
        val minutes = TimeUnit.MINUTES.convert(duration, TimeUnit.MILLISECONDS)
        val seconds = (TimeUnit.SECONDS.convert(duration,
            TimeUnit.MILLISECONDS) - minutes* TimeUnit.SECONDS.convert(1, TimeUnit.MINUTES))
        return String.format("%2d:%2d",minutes,seconds)
    }

}