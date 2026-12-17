package com.example.hospitalmanagement.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hospitalmanagement.model.LoginRequest
import com.example.hospitalmanagement.model.Nurse
import com.example.hospitalmanagement.network.NurseApiService
import com.example.hospitalmanagement.network.RetrofitClient
import kotlinx.coroutines.launch
import retrofit2.HttpException

//el ViewModel gestiona las peticiones y actualiza nurseUiState con la respuesta
//guarda los datos de la app en un solo sitio para todas las pantallas
class NurseViewModel(
    //la api del backend (se crea una sola vez en RetrofitClient)
    private val api: NurseApiService = RetrofitClient.api
) : ViewModel() {

    //estado de la peticion de la lista de enfermeros
    var nurseUiState: NurseUiState by mutableStateOf(NurseUiState.Loading)
        private set

    //enfermero que ha hecho login (null = nadie)
    var loggedNurse: Nurse? by mutableStateOf(null)
        private set

    //texto del ultimo error (para la pantalla de prueba)
    var lastError: String? by mutableStateOf(null)
        private set

    //estado de la busqueda (null = todavia no he buscado nada)
    var searchUiState: NurseUiState? by mutableStateOf(null)
        private set

    //mensaje para la pantalla de perfil (exito o error)
    var profileMessage: String? by mutableStateOf(null)
        private set

    var profileIsError: Boolean by mutableStateOf(false)
        private set

    //GET /nurse/index -> leer todos los enfermeros
    fun getAllNurses() {
        viewModelScope.launch {
            nurseUiState = NurseUiState.Loading
            try {
                val response = api.getAll()
                Log.d("NurseViewModel", "RESPONSE ${response.size} enfermeros: $response")
                nurseUiState = NurseUiState.Success(response)
            } catch (e: Exception) {
                Log.d("NurseViewModel", "RESPONSE ERROR ${e.message}", e)
                lastError = "${e::class.simpleName}: ${e.message}"
                nurseUiState = NurseUiState.Error
            }
        }
    }

    //POST /nurse/login -> #18
    fun login(user: String, password: String) {
        viewModelScope.launch {
            lastError = null
            try {
                //manda el user y el password al backend y recibe la nurse
                val response = api.login(LoginRequest(user = user.trim(), password = password))
                Log.d("NurseViewModel", "LOGIN OK: $response")
                //guarda la enfermera que ha iniciado sesión en el viewmodel como pide el ejercicio
                loggedNurse = response
            } catch (e: HttpException) {
                //por si el usuario o la contraseña estan mal
                Log.d("NurseViewModel", "LOGIN HTTP ERROR ${e.code()}: ${e.message}", e)
                loggedNurse = null
                lastError = if (e.code() == 401) {
                    "Usuario o contraseña incorrectos"
                } else {
                    "Error ${e.code()}: ${e.message()}"
                }
            } catch (e: Exception) {
                //por si no hay inernet o el servidor estuviese apagado entonces saldria este error
                Log.d("NurseViewModel", "LOGIN ERROR ${e.message}", e)
                loggedNurse = null
                lastError = "${e::class.simpleName}: ${e.message}"
            }
        }
    }

    //cerrar sesion -> #22 / #23
    fun logout() {
        loggedNurse = null
        lastError = null
    }

    //GET /nurse/name/{name} -> #21
    fun searchByName(name: String) {

        viewModelScope.launch {

            searchUiState = NurseUiState.Loading

            try {

                val response = api.findByName(name.trim())

                Log.d("NurseViewModel", "BUSQUEDA nombre ${response.size} enfermeros: $response")

                searchUiState = NurseUiState.Success(response)

            } catch (e: HttpException) {

                //si no hay ninguna el backend da 404, asi que lo pongo como lista vacia
                if (e.code() == 404) {
                    searchUiState = NurseUiState.Success(emptyList())
                } else {
                    lastError = "${e::class.simpleName}: ${e.message}"
                    searchUiState = NurseUiState.Error
                }

            } catch (e: Exception) {

                //sin conexion o el backend apagado
                Log.d("NurseViewModel", "BUSQUEDA ERROR ${e.message}", e)
                lastError = "${e::class.simpleName}: ${e.message}"
                searchUiState = NurseUiState.Error

            }

        }

    }

    //GET /nurse/{id} (el id es el user) -> #21 / #22
    fun findByUser(user: String) {

        viewModelScope.launch {

            searchUiState = NurseUiState.Loading

            try {

                val response = api.findById(user.trim())

                Log.d("NurseViewModel", "BUSQUEDA id: $response")

                //por id solo sale uno, lo meto en una lista para pintarlo igual
                searchUiState = NurseUiState.Success(listOf(response))

            } catch (e: HttpException) {

                //404 = no existe ese user
                if (e.code() == 404) {
                    searchUiState = NurseUiState.Success(emptyList())
                } else {
                    lastError = "${e::class.simpleName}: ${e.message}"
                    searchUiState = NurseUiState.Error
                }

            } catch (e: Exception) {

                //sin conexion o el backend apagado
                Log.d("NurseViewModel", "BUSQUEDA ERROR ${e.message}", e)
                lastError = "${e::class.simpleName}: ${e.message}"
                searchUiState = NurseUiState.Error

            }

        }

    }

    //para borrar los resultados cuando cambio entre id y nombre
    fun clearSearch() {
        searchUiState = null
    }

    // Estado del registro
    var isRegistering by mutableStateOf(false)
        private set

    var registerError: String? by mutableStateOf(null)
        private set

    // POST /nurse/create -> #19
    fun createNurse(nurse: Nurse, onSuccess: () -> Unit) {

        viewModelScope.launch {

            isRegistering = true
            registerError = null

            try {

                val response = api.create(nurse)

                Log.d("NurseViewModel", "REGISTRO CORRECTO: $response")

                onSuccess()

            } catch (e: HttpException) {

                Log.d("NurseViewModel", "REGISTRO HTTP ERROR ${e.code()}", e)

                registerError = if (e.code() == 400) {
                    "Este usuario ya está registrado. Prueba con otro."
                } else {
                    "Error del servidor: ${e.code()}"
                }

            } catch (e: Exception) {

                Log.d("NurseViewModel", "REGISTRO ERROR ${e.message}", e)

                registerError = "No se ha podido conectar con el servidor."

            } finally {

                isRegistering = false

            }
        }
    }

    //PUT /nurse/{id} -> #22
    fun updateNurse(nurse: Nurse) {
        viewModelScope.launch {
            profileMessage = null
            profileIsError = false
            try {
                //mantenemos profileImage si ya tenia uno
                val enfermeraConFoto = nurse.copy(
                    profileImage = nurse.profileImage ?: loggedNurse?.profileImage
                )
                val response = api.update(enfermeraConFoto.user, enfermeraConFoto)
                Log.d("NurseViewModel", "UPDATE OK: $response")
                loggedNurse = response
                profileIsError = false
                profileMessage = "Datos actualizados correctamente"
            } catch (e: HttpException) {
                Log.d("NurseViewModel", "UPDATE HTTP ERROR ${e.code()}: ${e.message}", e)
                profileIsError = true
                profileMessage = "Error ${e.code()}: no se han podido guardar los cambios"
            } catch (e: Exception) {
                Log.d("NurseViewModel", "UPDATE ERROR ${e.message}", e)
                lastError = "${e::class.simpleName}: ${e.message}"
                profileIsError = true
                profileMessage = "No se han podido guardar los cambios"
            }
        }
    }

    //DELETE /nurse/delete/{id} -> #22
    fun deleteNurse(user: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            profileMessage = null
            profileIsError = false
            try {
                val response = api.delete(user.trim())
                Log.d("NurseViewModel", "DELETE OK: $response")
                //al borrar su propia cuenta, cerramos sesion y volvemos al inicio
                loggedNurse = null
                lastError = null
                onDeleted()
            } catch (e: HttpException) {
                Log.d("NurseViewModel", "DELETE HTTP ERROR ${e.code()}: ${e.message}", e)
                profileIsError = true
                profileMessage = "Error ${e.code()}: no se ha podido eliminar la cuenta"
            } catch (e: Exception) {
                Log.d("NurseViewModel", "DELETE ERROR ${e.message}", e)
                lastError = "${e::class.simpleName}: ${e.message}"
                profileIsError = true
                profileMessage = "No se ha podido eliminar la cuenta"
            }
        }
    }

    //Para limpiar los mensajes, una vez te da un error
    // si vuelves a intentarlo que no siga saliendo
    fun clearProfileMessage() {
        profileMessage = null
        profileIsError = false
    }
}
