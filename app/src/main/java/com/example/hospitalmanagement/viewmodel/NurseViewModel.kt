package com.example.hospitalmanagement.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hospitalmanagement.model.Nurse
import com.example.hospitalmanagement.network.NurseApiService
import com.example.hospitalmanagement.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

//guarda los datos de la app en un solo sitio para todas las pantallas
//los metodos estan vacios: la logica se hace en sus issues
class NurseViewModel(
    //la api del backend (se puede cambiar por una falsa para pruebas)
    private val api: NurseApiService = RetrofitClient.api
) : ViewModel() {

    //lista de enfermeros
    private val _nurses = MutableStateFlow<List<Nurse>>(emptyList())
    val nurses: StateFlow<List<Nurse>> = _nurses.asStateFlow()

    //enfermero que ha hecho login (null = nadie)
    private val _loggedNurse = MutableStateFlow<Nurse?>(null)
    val loggedNurse: StateFlow<Nurse?> = _loggedNurse.asStateFlow()

    //resultados de la busqueda
    private val _searchResults = MutableStateFlow<List<Nurse>>(emptyList())
    val searchResults: StateFlow<List<Nurse>> = _searchResults.asStateFlow()

    //true mientras se espera al backend (para enseñar un cargando)
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    //mensaje de error para las pantallas (null = sin error)
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    //GET /nurse/index -> #17 / #20
    fun getAllNurses() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = api.getAll()
                if (response.isSuccessful) {
                    _nurses.value = response.body() ?: emptyList()
                } else {
                    _errorMessage.value = "Error del servidor: ${response.code()}"
                }
            } catch (e: Exception) {
                //sin conexion, backend apagado, url mal...
                _errorMessage.value = "No se puede conectar con el servidor"
            } finally {
                _isLoading.value = false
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
        // TODO
    }

    //GET /nurse/{id} (el id es el user) -> #21 / #22
    fun findByUser(user: String) {
        // TODO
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
