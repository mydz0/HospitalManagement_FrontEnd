package com.example.hospitalmanagement.ui

//Para poder abrir la galeria y subir las imagenes
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
//para que funcione la imagen
import androidx.compose.ui.layout.ContentScale
//para que la img se quede (persistencia)
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

import androidx.compose.ui.unit.sp

import coil3.compose.AsyncImage
import com.example.hospitalmanagement.R
import com.example.hospitalmanagement.model.Nurse

@Composable
fun ProfileScreen(
    nurse: Nurse?,
    statusMessage: String? = null,
    isError: Boolean = false,
    onUpdateNurse: (Nurse) -> Unit = {},
    onDeleteNurse: (String) -> Unit = {},
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current

    val colorPrincipal = colorResource(id = R.color.medical_primary)
    val colorFondo = colorResource(id = R.color.medical_background)
    val colorTarjeta = colorResource(id = R.color.medical_card)
    val colorError = colorResource(id = R.color.medical_error)
    val colorCorrecto = colorResource(id = R.color.medical_success)
    val colorTexto = colorResource(id = R.color.text_dark)
    val colorSubtitulo = colorResource(id = R.color.enf_subtitle)

    val textoCamposVacios = stringResource(id = R.string.error_empty_fields)

    //cargo los datos actuales de la enfermera logueada
    var nombre by remember(nurse) { mutableStateOf(nurse?.name ?: "") }
    var password by remember(nurse) { mutableStateOf(nurse?.password ?: "") }

    //se guarda la foto que se elija
    var imagenUri by remember(nurse) {
        mutableStateOf(nurse?.profileImage?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) })
    }
    var passwordVisible by remember { mutableStateOf(false) }

    var falloImagen by remember(imagenUri) { mutableStateOf(false) }

    var localError by remember { mutableStateOf<String?>(null) }
    var mostrarDialogoBorrar by remember { mutableStateOf(false) }

    val selectorImagen = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                //
            }
            imagenUri = uri
            falloImagen = false
            localError = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorFondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable { selectorImagen.launch(arrayOf("image/*")) }
        ) {
            //vista previa de la imagen de perfil (si no hay url o falla, sale el icono)
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colorTarjeta),
                contentAlignment = Alignment.Center
            ) {
                if (imagenUri == null || falloImagen) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = stringResource(id = R.string.home_profile_desc),
                        tint = colorPrincipal,
                        modifier = Modifier.size(64.dp)
                    )
                } else {
                    AsyncImage(
                        model = imagenUri,
                        contentDescription = stringResource(id = R.string.profile_image_preview_desc),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        onError = { falloImagen = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Subir Imagen",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colorPrincipal
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(id = R.string.profile_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colorTexto
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (nurse == null) {
            Text(
                text = stringResource(id = R.string.profile_not_logged),
                color = colorError,
                fontSize = 15.sp
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colorTarjeta)
                    .padding(16.dp)
            ) {
                //user es el id en el backend, asi que lo dejo bloqueado
                OutlinedTextField(
                    value = nurse.user,
                    onValueChange = {},
                    enabled = false,
                    label = { Text(stringResource(id = R.string.profile_user_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        localError = null
                    },
                    label = { Text(stringResource(id = R.string.profile_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        localError = null
                    },
                    label = { Text(stringResource(id = R.string.profile_password_label)) },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Default.VisibilityOff
                                } else {
                                    Icons.Default.Visibility
                                },
                                contentDescription = stringResource(id = R.string.toggle_password_desc)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        val mensajeMostrar = localError ?: statusMessage
        val esError = localError != null || isError

        if (!mensajeMostrar.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = mensajeMostrar,
                color = if (esError) colorError else colorCorrecto,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        //guardar cambios -> PUT /nurse/{id}
        Button(
            onClick = {
                val nombreLimpio = nombre.trim()
                //si esta vacia sale null
                val fotoLimpia = imagenUri?.toString()
                if (nombreLimpio.isBlank() || password.isBlank()) {
                    localError = textoCamposVacios
                } else {
                    localError = null
                    onUpdateNurse(
                        Nurse(
                            user = nurse?.user ?: "",
                            password = password,
                            name = nombreLimpio,
                            profileImage = fotoLimpia
                        )
                    )
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = colorPrincipal),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(id = R.string.profile_save_button))
        }

        Spacer(modifier = Modifier.height(10.dp))

        //eliminar cuenta -> DELETE /nurse/delete/{id}
        OutlinedButton(
            onClick = { mostrarDialogoBorrar = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colorError),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(id = R.string.profile_delete_button))
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    TextButton(
        onClick = onNavigateBack,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(id = R.string.back_home_button),
            color = colorPrincipal
        )
    }


    if (mostrarDialogoBorrar && nurse != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoBorrar = false },
            title = { Text(stringResource(id = R.string.profile_delete_confirm_title)) },
            text = { Text(stringResource(id = R.string.profile_delete_confirm_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarDialogoBorrar = false
                        onDeleteNurse(nurse.user)
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.profile_delete_confirm_yes),
                        color = colorError,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoBorrar = false }) {
                    Text(stringResource(id = R.string.profile_delete_confirm_no))
                }
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen(
        nurse = Nurse(user = "enfermero1", password = "123", name = "Carlos")
    )
}