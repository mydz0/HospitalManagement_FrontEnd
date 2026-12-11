package com.example.hospitalmanagement.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

//crea Retrofit una sola vez para toda la app
object RetrofitClient {

    //10.0.2.2 es el localhost del ordenador visto desde el emulador
    //si probais en un movil de verdad, poned la IP del ordenador (ej: http://192.168.1.20:8080/)
    private const val BASE_URL = "http://10.0.2.2:8080/"

    val api: NurseApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NurseApiService::class.java)
    }
}
