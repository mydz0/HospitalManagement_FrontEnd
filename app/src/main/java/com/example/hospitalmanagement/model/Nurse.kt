package com.example.hospitalmanagement.model

//la clase enfermero que usan todas las pantallas
//mismos campos que el Nurse del backend: user es el id (clave primaria)
data class Nurse(
    val user: String,
    val password: String,
    val name: String
)
