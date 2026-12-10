package com.example.paseape

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.paseape.data.model.EstadoSancionesCuentaResDto
import com.example.paseape.data.model.UsuarioPenalidadResDto
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

sealed interface EstadoSancionesUiState {
    data object Loading : EstadoSancionesUiState
    data class Success(val data: EstadoSancionesCuentaResDto) : EstadoSancionesUiState
    data class Error(val message: String) : EstadoSancionesUiState
}

private val FMT_FECHA_HORA_LIMA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm", Locale.US)
private val FMT_FECHA_CORTA = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US)

/**
 * Pantalla SCR_S4_08_MiEstadoCuenta_SancionesPuntos:
 * Muestra puntos de penalidad vigentes, barra de progreso hacia umbrales,
 * estado de sanción activa y detalle de faltas vigentes.
 */
@Composable
fun EstadoCuentaSancionesScreen(
    uiState: EstadoSancionesUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onVerVistaSuspendida: (EstadoSancionesCuentaResDto) -> Unit = {}
) {
    var mostrarModalInfo by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Surface(color = Color.White, shadowElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = PrimaryDark
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Estado de mi cuenta",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        Text(
                            text = "Sanciones y puntos activos",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFF7ED),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clickable { mostrarModalInfo = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Información",
                                tint = PrimaryOrange,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Info",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryOrange
                            )
                        }
                    }
                }
            }
        },
        containerColor = BackgroundOffWhite
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (uiState) {
                is EstadoSancionesUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = PrimaryOrange
                    )
                }

                is EstadoSancionesUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No pudimos consultar tu estado de cuenta",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.message,
                            fontSize = 13.sp,
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onRetry,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                        ) {
                            Text("Reintentar", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                is EstadoSancionesUiState.Success -> {
                    val data = uiState.data
                    val puntos = data.puntosVigentes ?: 0
                    val umbral24h = (data.umbralSuspension24h ?: 4).coerceAtLeast(1)
                    val tieneSancion = data.tieneSancionActiva == true && data.sancionActiva != null
                    val penalidades = data.penalidadesVigentes.orEmpty()
                    val progreso = (puntos.toFloat() / umbral24h.toFloat()).coerceIn(0f, 1f)

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Banner de pausa activa si tiene sanción
                        if (tieneSancion) {
                            val sancion = data.sancionActiva!!
                            val finTexto = formatearFechaHoraLima(sancion.fechaFin)
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFFFF7ED),
                                    border = BorderStroke(1.dp, Color(0xFFFDBA74))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (sancion.tipoSancion == "PERMANENTE") {
                                                    "Cuenta bloqueada"
                                                } else {
                                                    "Pausa temporal activa"
                                                },
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFC2410C)
                                            )
                                            Text(
                                                text = "Vista suspendida",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryOrange,
                                                modifier = Modifier.clickable { onVerVistaSuspendida(data) }
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (finTexto != null) {
                                                "Tu cuenta volverá a estar activa el $finTexto (Hora Lima)."
                                            } else {
                                                sancion.motivo ?: "Tu cuenta presenta una restricción vigente."
                                            },
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569)
                                        )
                                    }
                                }
                            }
                        }

                        // 1. TARJETA PUNTOS ACTIVOS
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Puntos activos",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryDark
                                        )

                                        val esActiva = data.estadoCuenta.equals("ACTIVO", ignoreCase = true) && !tieneSancion
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (esActiva) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                                        ) {
                                            Text(
                                                text = if (esActiva) "Cuenta activa" else (data.estadoCuenta ?: "Suspendida"),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (esActiva) Color(0xFF15803D) else Color(0xFFDC2626),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = "$puntos",
                                            fontSize = 34.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = PrimaryOrange
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "/ $umbral24h puntos para pausa de 24h",
                                            fontSize = 13.sp,
                                            color = Color(0xFF64748B),
                                            modifier = Modifier.padding(bottom = 5.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    LinearProgressIndicator(
                                        progress = { progreso },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = PrimaryOrange,
                                        trackColor = Color(0xFFE2E8F0)
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = data.mensajeEstado?.takeIf { it.isNotBlank() }
                                            ?: "Mantén tus puntos bajos para evitar pausas temporales. Los puntos se borran solos tras 30 días.",
                                        fontSize = 12.sp,
                                        color = Color(0xFF64748B),
                                        lineHeight = 17.sp
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { mostrarModalInfo = true },
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFFFF7ED)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null,
                                                tint = PrimaryOrange,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "¿Cómo funciona el sistema de puntos?",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryOrange
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 2. SECCIÓN SANCIÓN ACTIVA
                        item {
                            Text(
                                text = "Sanción activa",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            if (!tieneSancion) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFF0FDF4),
                                    border = BorderStroke(1.dp, Color(0xFF86EFAC))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = Color(0xFF15803D),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "No tienes sanciones activas",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF15803D)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Puedes solicitar y realizar paseos con total normalidad.",
                                            fontSize = 12.sp,
                                            color = Color(0xFF334155)
                                        )
                                    }
                                }
                            } else {
                                val sancion = data.sancionActiva!!
                                val finTexto = formatearFechaHoraLima(sancion.fechaFin)
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFFEF2F2),
                                    border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = if (sancion.tipoSancion == "PERMANENTE") {
                                                "Suspensión permanente"
                                            } else {
                                                "Suspensión temporal activa"
                                            },
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFDC2626)
                                        )
                                        if (!sancion.motivo.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Motivo: ${sancion.motivo}",
                                                fontSize = 12.sp,
                                                color = Color(0xFF334155)
                                            )
                                        }
                                        if (finTexto != null) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Habilitación automática: $finTexto (Hora Lima)",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFFC2410C)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 3. DETALLE DE TUS PUNTOS ACTIVOS
                        item {
                            Text(
                                text = "Detalle de tus puntos activos",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                        }

                        if (penalidades.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                ) {
                                    Text(
                                        text = "No tienes penalidades vigentes registradas.",
                                        fontSize = 13.sp,
                                        color = Color(0xFF64748B),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(18.dp)
                                    )
                                }
                            }
                        } else {
                            items(penalidades, key = { it.uuid ?: it.hashCode().toString() }) { pen ->
                                PenalidadVigenteCard(penalidad = pen)
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarModalInfo) {
        InfoPuntajeAmigableModal(
            umbral24h = (uiState as? EstadoSancionesUiState.Success)?.data?.umbralSuspension24h ?: 4,
            umbral7d = (uiState as? EstadoSancionesUiState.Success)?.data?.umbralSuspension7d ?: 7,
            umbral30d = (uiState as? EstadoSancionesUiState.Success)?.data?.umbralSuspension30d ?: 10,
            onDismiss = { mostrarModalInfo = false }
        )
    }
}

@Composable
private fun PenalidadVigenteCard(penalidad: UsuarioPenalidadResDto) {
    val fechaCreada = formatearFechaCortaLima(penalidad.creadoEl)
    val fechaExpira = formatearFechaCortaLima(penalidad.fechaExpiracionPuntos)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = penalidad.descripcionPenalidad ?: penalidad.codigoPenalidad ?: "Infracción",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFF7ED)
                ) {
                    Text(
                        text = "+${penalidad.puntosAplicados ?: 0} pts",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            val detallePaseo = listOfNotNull(
                penalidad.codigoReserva?.takeIf { it.isNotBlank() }?.let { "Paseo $it" },
                fechaCreada
            ).joinToString(" · ")

            if (detallePaseo.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = detallePaseo,
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }

            if (fechaExpira != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Vence automáticamente el $fechaExpira",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryOrange
                )
            }
        }
    }
}

/**
 * Modal MODAL_S4_InfoPuntajeAmigable:
 * Explica en lenguaje sencillo cómo se acumulan y caducan los puntos.
 */
@Composable
fun InfoPuntajeAmigableModal(
    umbral24h: Int = 4,
    umbral7d: Int = 7,
    umbral30d: Int = 10,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF7ED)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = PrimaryOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "¿Cómo funcionan los puntos?",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDark
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "En PaseaPe cuidamos la puntualidad y el bienestar de cada mascota. Solo sumas puntos si ocurre un incumplimiento.",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FAFC)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "¿Qué acciones suman puntos?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        FilaReglaPuntaje("Cancelar a última hora por causa propia", "+1 a +2 pts")
                        FilaReglaPuntaje("No presentarse o no entregar la mascota", "+2 a +3 pts")
                        FilaReglaPuntaje("Terminar un paseo muy antes de tiempo", "+2 pts")
                        FilaReglaPuntaje("Falta grave confirmada por soporte", "+5 pts")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FAFC)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "¿Qué pasa si acumulo puntos?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        FilaUmbralPuntaje("0 a ${umbral24h - 1} pts", "Sin sanción, sigues usando la app normal", Color(0xFFECFDF5), Color(0xFF15803D))
                        FilaUmbralPuntaje("$umbral24h a ${umbral7d - 1} pts", "Pausa temporal de 24 horas", Color(0xFFFFF7ED), PrimaryOrange)
                        FilaUmbralPuntaje("$umbral7d a ${umbral30d - 1} pts", "Pausa temporal de 7 días", Color(0xFFFFF7ED), Color(0xFFC2410C))
                        FilaUmbralPuntaje("$umbral30d+ pts", "Pausa de 30 días y revisión de cuenta", Color(0xFFFEF2F2), Color(0xFFDC2626))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF0FDF4)
                ) {
                    Text(
                        text = "✓ Los puntos no son para siempre: se eliminan automáticamente después de 30 días (60 días en faltas graves).",
                        fontSize = 11.sp,
                        color = Color(0xFF15803D),
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) {
                    Text("Entendido", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FilaReglaPuntaje(accion: String, puntos: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = accion,
            fontSize = 11.sp,
            color = Color(0xFF334155),
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFFFF7ED)
        ) {
            Text(
                text = puntos,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryOrange,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun FilaUmbralPuntaje(rango: String, efecto: String, badgeBg: Color, badgeColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = badgeBg
        ) {
            Text(
                text = rango,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = badgeColor,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = efecto,
            fontSize = 11.sp,
            color = Color(0xFF334155),
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Pantalla SCR_S4_07_CuentaSuspendida:
 * Se muestra cuando la cuenta del usuario está suspendida temporalmente o bloqueada.
 */
@Composable
fun CuentaSuspendidaScreen(
    data: EstadoSancionesCuentaResDto? = null,
    mensajeFallback: String? = null,
    onCerrarSesionClick: () -> Unit,
    onVolverClick: (() -> Unit)? = null
) {
    val sancion = data?.sancionActiva
    val esPermanente = data?.estadoCuenta.equals("BLOQUEADO", ignoreCase = true) ||
        sancion?.tipoSancion.equals("PERMANENTE", ignoreCase = true)
    val motivo = sancion?.motivo?.takeIf { it.isNotBlank() }
        ?: mensajeFallback?.takeIf { it.isNotBlank() }
        ?: "Tu cuenta presenta una restricción vigente por incumplimiento de normas."
    val fechaHabilitacion = formatearFechaHoraLima(sancion?.fechaFin)

    Scaffold(containerColor = Color.White) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFEF2F2)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Block,
                    contentDescription = null,
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (esPermanente) "Cuenta Bloqueada" else "Cuenta Suspendida Temporalmente",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryDark,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFFFBFB),
                border = BorderStroke(1.dp, Color(0xFFFECACA))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFEE2E2)
                    ) {
                        Text(
                            text = if (esPermanente) "Cuenta bloqueada" else "Cuenta suspendida",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFDC2626),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Motivo: $motivo",
                        fontSize = 13.sp,
                        color = Color(0xFF334155),
                        lineHeight = 18.sp
                    )

                    if (!esPermanente && fechaHabilitacion != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Habilitación automática: $fechaHabilitacion (Hora Lima)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryOrange
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onCerrarSesionClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryDark)
            ) {
                Text(
                    text = "Cerrar Sesión",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            if (onVolverClick != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Volver",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF64748B),
                    modifier = Modifier
                        .clickable(onClick = onVolverClick)
                        .padding(8.dp)
                )
            }
        }
    }
}

private fun formatearFechaHoraLima(isoString: String?): String? {
    val limpio = isoString?.trim()?.removeSuffix("Z")?.take(19)?.takeIf { it.isNotBlank() } ?: return null
    return runCatching {
        LocalDateTime.parse(limpio).format(FMT_FECHA_HORA_LIMA)
    }.getOrNull()
}

private fun formatearFechaCortaLima(isoString: String?): String? {
    val limpio = isoString?.trim()?.removeSuffix("Z")?.take(19)?.takeIf { it.isNotBlank() } ?: return null
    return runCatching {
        LocalDateTime.parse(limpio).format(FMT_FECHA_CORTA)
    }.getOrNull()
}
