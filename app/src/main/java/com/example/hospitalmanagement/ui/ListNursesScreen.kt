package com.example.hospitalmanagement.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.hospitalmanagement.R
import com.example.hospitalmanagement.model.Nurse
import com.example.hospitalmanagement.viewmodel.NurseUiState
import com.example.hospitalmanagement.viewmodel.NurseViewModel

@Composable
fun ListNursesScreen(
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    nurseViewModel: NurseViewModel = viewModel()
) {
    // mutableState modificado con un click: id del enfermero desplegado
    var seleccionado by remember { mutableStateOf<String?>(null) }

    // al entrar en la pantalla pido la lista al backend (GET /nurse/index)
    LaunchedEffect(Unit) {
        nurseViewModel.getAllNurses()
    }

    val estado = nurseViewModel.nurseUiState

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorResource(R.color.enf_background))
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(colorResource(R.color.enf_primary), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.listar_desc_logo),
                tint = colorResource(R.color.enf_white),
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.listar_titulo),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = colorResource(R.color.enf_title)
        )
        Text(
            text = stringResource(R.string.listar_subtitulo),
            fontSize = 15.sp,
            color = colorResource(R.color.enf_subtitle),
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        // segun el estado de la peticion pinto una cosa u otra
        when (estado) {

            is NurseUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colorResource(R.color.enf_primary))
                }
            }

            is NurseUiState.Error -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.listar_error),
                        color = colorResource(R.color.enf_subtitle)
                    )
                    TextButton(onClick = { nurseViewModel.getAllNurses() }) {
                        Text(
                            text = stringResource(R.string.listar_reintentar),
                            color = colorResource(R.color.enf_primary),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            is NurseUiState.Success -> {
                if (estado.nurses.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.listar_vacio),
                            color = colorResource(R.color.enf_subtitle)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // key = user (clave primaria) para que Compose no mezcle las filas
                        items(estado.nurses, key = { it.user }) { enfermero ->
                            EnfermeroItem(
                                enfermero = enfermero,
                                expandido = seleccionado == enfermero.user,
                                onClick = {
                                    seleccionado =
                                        if (seleccionado == enfermero.user) null else enfermero.user
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        TextButton(onClick = onNavigateBack) {
            Text(
                text = stringResource(R.string.listar_volver),
                color = colorResource(R.color.enf_primary),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun EnfermeroItem(
    enfermero: Nurse,
    expandido: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colorResource(R.color.enf_tile), RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FotoEnfermero(
                url = enfermero.profileImage,
                nombre = enfermero.name
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = enfermero.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.enf_title)
                )
                Text(
                    text = enfermero.user,
                    fontSize = 14.sp,
                    color = colorResource(R.color.enf_subtitle)
                )
            }
        }

        if (expandido) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.listar_etiqueta_id, enfermero.user),
                color = colorResource(R.color.enf_title)
            )
        }
    }
}

// foto de perfil: si la enfermera no tiene URL, o la imagen falla al cargar,
// se queda el icono de persona de siempre
@Composable
fun FotoEnfermero(
    url: String?,
    nombre: String,
    modifier: Modifier = Modifier
) {
    // si la carga falla lo apunto para pintar el icono (se reinicia si cambia la url)
    var fallo by remember(url) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colorResource(R.color.enf_white)),
        contentAlignment = Alignment.Center
    ) {
        if (url.isNullOrBlank() || fallo) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = stringResource(R.string.listar_desc_enfermero),
                tint = colorResource(R.color.enf_primary)
            )
        } else {
            AsyncImage(
                model = url,
                contentDescription = stringResource(R.string.listar_desc_foto, nombre),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onError = { fallo = true }
            )
        }
    }
}

// la preview ya no puede ser la pantalla entera (usa ViewModel y red), asi que pinto una fila
@Preview(showBackground = true)
@Composable
fun EnfermeroItemPreview() {
    EnfermeroItem(
        enfermero = Nurse("agarcia", "1234", "Ana García"),
        expandido = false,
        onClick = {}
    )
}
