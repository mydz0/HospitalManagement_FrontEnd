package com.example.hospitalmanagement.viewmodel

import com.example.hospitalmanagement.model.Nurse

//con sealed definimos la lista de valores posibles de la peticion
sealed interface NurseUiState {
    //ha ido bien: tenemos la lista de enfermeros
    data class Success(val nurses: List<Nurse>) : NurseUiState
    //ha fallado (sin conexion, backend apagado, error del servidor...)
    object Error : NurseUiState
    //esperando la respuesta del backend
    object Loading : NurseUiState
}
