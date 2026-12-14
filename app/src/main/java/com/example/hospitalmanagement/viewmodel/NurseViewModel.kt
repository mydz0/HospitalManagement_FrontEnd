package com.example.hospitalmanagement.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
        // TODO
    }

    //cerrar sesion -> #22 / #23
    fun logout() {
        // TODO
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

    //POST /nurse/create -> #19
    fun createNurse(nurse: Nurse) {
        // TODO
    }

    //PUT /nurse/{id} -> #22
    fun updateNurse(nurse: Nurse) {
        // TODO
    }

    //DELETE /nurse/delete/{id} -> #22
    fun deleteNurse(user: String) {
        // TODO
    }
}
