package com.example.hospitalmanagement.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

//crea Retrofit una sola vez para toda la app
object RetrofitClient {

    //10.0.2.2 es el localhost del ordenador visto desde el emulador
    //si probais en un movil de verdad, poned la IP del ordenador (ej: http://192.168.1.20:8080/)
    private const val BASE_URL = "http://10.0.2.2:8080/"

    //la base de datos del backend esta en filess.io y a veces tarda,
    //asi que esperamos 30 segundos en vez de los 10 que vienen por defecto
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val api: NurseApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NurseApiService::class.java)
    }
}
