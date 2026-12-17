
package com.example.hospitalmanagement.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hospitalmanagement.R
import com.example.hospitalmanagement.model.Nurse

@Composable
fun RegisterScreen(
    onNavigateBack: () -> Unit = {},
    onRegister: (Nurse) -> Unit = {},
    errorMessage: String? = null,
    isRegistering: Boolean = false
) {
    var nombre by remember { mutableStateOf("") }
    var usuario by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensajeEstado by remember { mutableStateOf("") }

    val colorPrincipal = colorResource(id = R.color.medical_primary)
    val colorFondo = colorResource(id = R.color.medical_background)
    val colorError = colorResource(id = R.color.medical_error)
    val colorTexto = colorResource(id = R.color.text_dark)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorFondo)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Logo
        Icon(
            imageVector = Icons.Default.LocalHospital,
            contentDescription = "Logo hospital",
            tint = colorPrincipal,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Título
        Text(
            text = "Registrar enfermero",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colorTexto
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Campo nombre
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre completo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Campo usuario
        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it },
            label = { Text("Usuario") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Campo contraseña
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        // Mensaje de error
        val mensaje = errorMessage ?: mensajeEstado

        if (mensaje.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = mensaje,
                color = colorError,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Botón registrar
        Button(
            onClick = {
                if (nombre.isBlank() || usuario.isBlank() || password.isBlank()) {
                    mensajeEstado = "Rellena todos los campos"
                } else {
                    mensajeEstado = ""

                    val enfermero = Nurse(
                        user = usuario.trim(),
                        password = password,
                        name = nombre.trim()
                    )

                    onRegister(enfermero)
                }
            },
            enabled = !isRegistering,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorPrincipal
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isRegistering) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Registrarse")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Botón volver
        TextButton(
            onClick = onNavigateBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Volver",
                color = colorPrincipal
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen()
}
