package com.example.hospitalmanagement.network

import com.example.hospitalmanagement.model.LoginRequest
import com.example.hospitalmanagement.model.Nurse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

//los endpoints del NurseController del backend
//devuelven Response para poder mirar el codigo (200, 201, 400, 401, 404)
interface NurseApiService {

    //todas las enfermeras
    @GET("nurse/index")
    suspend fun getAll(): Response<List<Nurse>>

    //login: 200 con la enfermera o 401 si esta mal
    @POST("nurse/login")
    suspend fun login(@Body login: LoginRequest): Response<Nurse>

    //buscar por nombre (el backend busca el nombre exacto), 404 si no hay
    @GET("nurse/name/{name}")
    suspend fun findByName(@Path("name") name: String): Response<List<Nurse>>

    //buscar por id (el id es el user), 404 si no existe
    @GET("nurse/{id}")
    suspend fun findById(@Path("id") user: String): Response<Nurse>

    //crear: 201 si va bien, 400 si faltan datos o el user ya existe
    @POST("nurse/create")
    suspend fun create(@Body nurse: Nurse): Response<Nurse>

    //actualizar: 200, 400 si faltan datos, 404 si no existe
    @PUT("nurse/{id}")
    suspend fun update(@Path("id") user: String, @Body nurse: Nurse): Response<Nurse>

    //borrar: 200 con la enfermera borrada, 404 si no existe
    @DELETE("nurse/delete/{id}")
    suspend fun delete(@Path("id") user: String): Response<Nurse>
}
