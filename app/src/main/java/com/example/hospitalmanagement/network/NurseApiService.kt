package com.example.hospitalmanagement.network

import com.example.hospitalmanagement.model.LoginRequest
import com.example.hospitalmanagement.model.Nurse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

//los endpoints del NurseController del backend
//si el backend responde un error (400, 401, 404...) Retrofit lanza una excepcion
interface NurseApiService {

    //todas las enfermeras
    @GET("nurse/index")
    suspend fun getAll(): List<Nurse>

    //login: la enfermera, o excepcion (401) si esta mal
    @POST("nurse/login")
    suspend fun login(@Body login: LoginRequest): Nurse

    //buscar por nombre (el backend busca el nombre exacto), excepcion (404) si no hay
    @GET("nurse/name/{name}")
    suspend fun findByName(@Path("name") name: String): List<Nurse>

    //buscar por id (el id es el user), excepcion (404) si no existe
    @GET("nurse/{id}")
    suspend fun findById(@Path("id") user: String): Nurse

    //crear: la enfermera creada, excepcion (400) si faltan datos o el user ya existe
    @POST("nurse/create")
    suspend fun create(@Body nurse: Nurse): Nurse

    //actualizar: excepcion (400) si faltan datos, (404) si no existe
    @PUT("nurse/{id}")
    suspend fun update(@Path("id") user: String, @Body nurse: Nurse): Nurse

    //borrar: la enfermera borrada, excepcion (404) si no existe
    @DELETE("nurse/delete/{id}")
    suspend fun delete(@Path("id") user: String): Nurse
}
