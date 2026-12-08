package com.example.paseape

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import com.example.paseape.data.SessionManager
import com.example.paseape.ui.theme.PaseaPETheme

class PaseadorDetalleActivity : ComponentActivity() {

    companion object {
        const val EXTRA_USUARIO_UUID = "extra_usuario_uuid"
    }

    private val viewModel by lazy {
        ViewModelProvider(this)[PaseadorDetalleViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val usuarioUuid = intent.getStringExtra(EXTRA_USUARIO_UUID)
            ?: intent.getStringExtra("usuario_uuid")
            ?: intent.getStringExtra("uuid")
            ?: ""

        cargarDetalle(usuarioUuid)

        setContent {
            PaseaPETheme {
                val uiState by viewModel.uiState.collectAsState()
                val isDocumentLoading by viewModel.isDocumentLoading.collectAsState()
                val resenasUiState by viewModel.resenasUiState.collectAsState()
                var mostrandoResenas by remember { mutableStateOf(false) }

                BackHandler(enabled = mostrandoResenas) {
                    mostrandoResenas = false
                }

                if (mostrandoResenas) {
                    val detalle = (uiState as? PaseadorDetalleUiState.Success)?.detalle
                    val paseador = detalle?.paseador
                    val targetUuid = paseador?.uuid ?: usuarioUuid
                    val authHeader = SessionManager.getAuthHeader(this@PaseadorDetalleActivity)

                    OpinionesPaseadorPublicoScreen(
                        nombrePaseador = detalle?.nombreCompleto ?: "Paseador",
                        distritoPaseador = paseador?.distritoCoberturaDescripcion,
                        uiState = resenasUiState,
                        onBackClick = { mostrandoResenas = false },
                        onRetry = {
                            viewModel.cargarResenasPublicas(
                                authHeader = authHeader,
                                paseadorUuid = targetUuid,
                                page = 0
                            )
                        },
                        onPageChange = { nuevaPagina ->
                            viewModel.cargarResenasPublicas(
                                authHeader = authHeader,
                                paseadorUuid = targetUuid,
                                page = nuevaPagina
                            )
                        }
                    )
                } else {
                    PaseadorDetalleScreen(
                        uiState = uiState,
                        isDocumentLoading = isDocumentLoading,
                        onBackClick = { finish() },
                        onRetry = { cargarDetalle(usuarioUuid) },
                        onObtenerUrlDescarga = { documentUuid, onUrl ->
                            val authHeader = SessionManager.getAuthHeader(this@PaseadorDetalleActivity)
                            viewModel.obtenerUrlDescarga(
                                authHeader = authHeader,
                                documentUuid = documentUuid,
                                onUrl = onUrl,
                                onError = { errorMsg ->
                                    Toast.makeText(
                                        this@PaseadorDetalleActivity,
                                        errorMsg,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        },
                        onVerResenasClick = {
                            val detalle = (uiState as? PaseadorDetalleUiState.Success)?.detalle
                            val targetUuid = detalle?.paseador?.uuid ?: usuarioUuid
                            val authHeader = SessionManager.getAuthHeader(this@PaseadorDetalleActivity)
                            viewModel.cargarResenasPublicas(
                                authHeader = authHeader,
                                paseadorUuid = targetUuid,
                                page = 0
                            )
                            mostrandoResenas = true
                        },
                        onReservarClick = {
                            val detalle = (uiState as? PaseadorDetalleUiState.Success)?.detalle
                            val paseador = detalle?.paseador
                            val intent = Intent(this@PaseadorDetalleActivity, ReservaPaseoActivity::class.java).apply {
                                putExtra(ReservaPaseoActivity.EXTRA_PASEADOR_UUID, paseador?.uuid ?: usuarioUuid)
                                putExtra(ReservaPaseoActivity.EXTRA_PASEADOR_NOMBRE, detalle?.nombreCompleto ?: "Paseador")
                                putExtra(ReservaPaseoActivity.EXTRA_TARIFA_HORA, paseador?.tarifaHoraPen ?: 25.0)
                                putExtra(ReservaPaseoActivity.EXTRA_FOTO_URL, detalle?.fotoPerfilUrl)
                                putExtra(ReservaPaseoActivity.EXTRA_BIOGRAFIA, paseador?.biografia)
                                putExtra(ReservaPaseoActivity.EXTRA_DISTRITO, paseador?.distritoCoberturaDescripcion)
                                putExtra(ReservaPaseoActivity.EXTRA_DISTRITO_ID, paseador?.distritoCoberturaId ?: 0)
                            }
                            startActivity(intent)
                        }
                    )
                }
            }
        }
    }

    private fun cargarDetalle(usuarioUuid: String) {
        val authHeader = SessionManager.getAuthHeader(this)
        viewModel.cargarDetalle(authHeader = authHeader, usuarioUuid = usuarioUuid)
    }
}
