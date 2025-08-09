package com.example.musicplayeronewithhilt

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MyModule {
    private const val BASE_URL = "http://192.168.210.85"
    @Singleton
    @Provides
    fun provideRetrofitService():SongInterface{
        return return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(SongInterface::class.java)
    }
}