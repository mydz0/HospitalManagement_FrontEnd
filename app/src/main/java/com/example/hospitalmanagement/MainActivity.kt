package com.example.hospitalmanagement

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.hospitalmanagement.navigation.AppNavigation
import com.example.hospitalmanagement.ui.TestRetrofitScreen
import com.example.hospitalmanagement.ui.theme.HospitalManagementTheme

//true = abre la pantalla de prueba de Retrofit en vez de la app (poner a false antes de hacer commit)
const val PROBAR_RETROFIT = false

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HospitalManagementTheme {
                if (PROBAR_RETROFIT) {
                    TestRetrofitScreen()
                } else {
                    AppNavigation()
                }
            }
        }
    }
}
