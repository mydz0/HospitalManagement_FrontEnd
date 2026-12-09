package com.example.hospitalmanagement.data

import com.example.hospitalmanagement.model.Nurse

//datos de prueba: la misma lista para login, listar y buscar
//hay 3 que se llaman Ana para que al buscar "Ana" salgan 3 resultados
val listaEnfermeros = listOf(
    Nurse("agarcia", "1234", "Ana García"),
    Nurse("cperez", "1234", "Carlos Pérez"),
    Nurse("alopez", "1234", "Ana López"),
    Nurse("lmartin", "1234", "Laura Martín"),
    Nurse("atorres", "1234", "Ana Torres"),
    Nurse("jpuig", "1234", "Jordi Puig")
)

//login de prueba: se puede entrar con el usuario (agarcia) o el nombre (Ana García)
fun buscarEnfermeroLogin(identificador: String, password: String): Nurse? {
    val texto = identificador.trim()
    return listaEnfermeros.find {
        (it.user.equals(texto, ignoreCase = true) ||
            it.name.equals(texto, ignoreCase = true)) &&
            it.password == password
    }
}
