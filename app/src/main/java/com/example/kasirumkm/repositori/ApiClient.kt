package com.example.kasirumkm.repositori

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    // Emulator Android Studio mengakses localhost Windows melalui 10.0.2.2
    // Port forwarding ADB: emulator 127.0.0.1:3000 -> Windows localhost:3000
    private const val BASE_URL = "http://127.0.0.1:3000/"
    private val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
    private val client = OkHttpClient.Builder().addInterceptor(logging).build()
    val service: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
