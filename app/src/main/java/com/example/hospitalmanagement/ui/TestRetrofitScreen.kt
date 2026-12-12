package com.example.hospitalmanagement.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hospitalmanagement.viewmodel.NurseUiState
import com.example.hospitalmanagement.viewmodel.NurseViewModel

//pantalla SOLO para probar que Retrofit conecta con el backend
//se activa con PROBAR_RETROFIT en MainActivity
@Composable
fun TestRetrofitScreen(nurseViewModel: NurseViewModel = viewModel()) {
    val nurseUiState = nurseViewModel.nurseUiState

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(32.dp))

        Button(onClick = { nurseViewModel.getAllNurses() }) {
            Text("Probar Retrofit: leer enfermeros")
        }

        Spacer(Modifier.height(16.dp))

        when (nurseUiState) {
            is NurseUiState.Loading -> Text("Pulsa el boton... (o cargando)")
            is NurseUiState.Error -> Text("Error: no se puede conectar con el backend.\n${nurseViewModel.lastError}")
            is NurseUiState.Success -> {
                Text("OK: ${nurseUiState.nurses.size} enfermeros del backend")
                Spacer(Modifier.height(8.dp))
                for (nurse in nurseUiState.nurses) {
                    Text("${nurse.user} - ${nurse.name}")
                }
            }
        }
    }
}
