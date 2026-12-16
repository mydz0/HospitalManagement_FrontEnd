package com.example.hospitalmanagement.model

//la clase enfermero que usan todas las pantallas
//mismos campos que el Nurse del backend: user es el id (clave primaria)
//con valores por defecto para que Gson nunca deje un campo a null
data class Nurse(
    val user: String = "",
    val password: String = "",
    val name: String = "",
    val profileImage: String? = null
)
