package com.example.hospitalmanagement

import android.os.Build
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

        //en android 17 hay q pedir permiso para conectar con el backend del ordenador
        if (Build.VERSION.SDK_INT >= 37) {

            requestPermissions(arrayOf("android.permission.ACCESS_LOCAL_NETWORK"), 1)

        }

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
