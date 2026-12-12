package com.example.hospitalmanagement.model

//lo que se envia a POST /nurse/login
//el backend lo recibe como un Nurse, solo mira user y password
data class LoginRequest(
    val user: String = "",
    val password: String = ""
)
