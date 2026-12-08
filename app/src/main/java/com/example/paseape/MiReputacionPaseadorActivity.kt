package com.example.paseape

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.example.paseape.data.SessionManager
import com.example.paseape.ui.theme.PaseaPETheme

/**
 * Contenedor de la vista "Mi Reputación" del paseador (HU34 / SCR_S4_01).
 * El panel es privado: se consulta con el token de la sesión autenticada.
 */
class MiReputacionPaseadorActivity : ComponentActivity() {

    private val viewModel by lazy {
        ViewModelProvider(this)[MiReputacionPaseadorViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val token = SessionManager.getToken(this).orEmpty()

        setContent {
            PaseaPETheme {
                MiReputacionPaseadorScreen(
                    viewModel = viewModel,
                    token = token,
                    onBack = { finish() }
                )
            }
        }
    }
}
