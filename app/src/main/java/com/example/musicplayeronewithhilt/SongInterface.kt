package com.example.musicplayeronewithhilt

import retrofit2.Response
import retrofit2.http.GET

interface SongInterface {
    @GET("/kicker-music/wordpress/wp-json/kicker-api/get-all-music")
    suspend fun getAllSongs(): Response<List<Music>>
}