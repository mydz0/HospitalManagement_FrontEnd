package com.example.hospitalmanagement.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.hospitalmanagement.ui.HomeScreen
import com.example.hospitalmanagement.ui.ListNursesScreen
import com.example.hospitalmanagement.ui.LoginScreen
import com.example.hospitalmanagement.ui.SearchScreen
import com.example.hospitalmanagement.ui.RegisterScreen
import com.example.hospitalmanagement.viewmodel.NurseViewModel
import com.example.hospitalmanagement.ui.ProfileScreen

//las rutas de cada pantalla
object Rutas {
    const val HOME = "home"
    const val LOGIN = "login"
    const val LISTAR = "listar"
    const val BUSCAR = "buscar"
    const val REGISTER = "register"

    const val PROFILE = "profile"
}

//Home -> Registro -> Login -> Buscar / Listar
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val nurseViewModel: NurseViewModel = viewModel()

    val enfermeroLogueado = nurseViewModel.loggedNurse

    //volver siempre a la Home
    val volverHome: () -> Unit = { navController.popBackStack(Rutas.HOME, inclusive = false) }

    NavHost(navController = navController, startDestination = Rutas.HOME) {

        composable(Rutas.HOME) {
            HomeScreen(
                enfermeroLogueado = enfermeroLogueado?.name,
                //para que se pueda ver la imagen del icono pequeñp
                profileImage = enfermeroLogueado?.profileImage,
                onOpenProfileScreen = {
                    //limpio mensajes viejos antes de abrir el perfil
                    nurseViewModel.clearProfileMessage()
                    navController.navigate(Rutas.PROFILE)
                },

                onLogout = {
                    nurseViewModel.logout()
                },
                onOptionClick = { option ->
                    when (option.id) {
                        //solo se puede ir al login si todavia no hay nadie logueado
                        "register" -> if (enfermeroLogueado == null) navController.navigate(Rutas.REGISTER)
                        "login" -> if (enfermeroLogueado == null) navController.navigate(Rutas.LOGIN)
                        "listar_enfermeros" -> navController.navigate(Rutas.LISTAR)
                        "buscar_enfermeras" -> navController.navigate(Rutas.BUSCAR)
                    }
                }
            )
        }

        composable(Rutas.LOGIN) {
            LoginScreen(
                viewModel = nurseViewModel,

                onNavigateBack = volverHome,
                onLoginSuccess = { enfermero ->
                    volverHome()
                },
                onNavigateRegister = {
                    navController.navigate(Rutas.REGISTER)
                }

            )
        }

        composable(Rutas.LISTAR) {

            //si no hay nadie logueado lo mando al login
            if (enfermeroLogueado == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(Rutas.LOGIN) { popUpTo(Rutas.HOME) }
                }
            } else {
                ListNursesScreen(onNavigateBack = volverHome)
            }

        }

        composable(Rutas.BUSCAR) {

            //lo mismo que en listar
            if (enfermeroLogueado == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(Rutas.LOGIN) { popUpTo(Rutas.HOME) }
                }
            } else {
                SearchScreen(onNavigateBack = volverHome)
            }

        }
        composable(Rutas.REGISTER) {
            RegisterScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onRegister = { enfermero ->
                    nurseViewModel.createNurse(enfermero) {

                        //despues de registrarse va directo al login
                        navController.navigate(Rutas.LOGIN) {
                            popUpTo(Rutas.HOME)
                        }

                    }
                },
                errorMessage = nurseViewModel.registerError,
                isRegistering = nurseViewModel.isRegistering
            )
        }

        composable(Rutas.PROFILE) {
            ProfileScreen(
                nurse = enfermeroLogueado,
                statusMessage = nurseViewModel.profileMessage,
                isError = nurseViewModel.profileIsError,
                onUpdateNurse = { nurseActualizada ->
                    nurseViewModel.updateNurse(nurseActualizada)
                },
                onDeleteNurse = { user ->
                    nurseViewModel.deleteNurse(user) {
                        volverHome()
                    }
                },
                onNavigateBack = volverHome
            )
        }

    }
}
