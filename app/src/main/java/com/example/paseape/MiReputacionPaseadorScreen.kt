package com.example.paseape

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paseape.data.model.OpinionPaseadorResDto
import com.example.paseape.data.model.ResumenCalificacionesPaseadorResDto
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FORMATO_FECHA_OPINION = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US)

/**
 * Vista privada del paseador con su reputación (HU34 / SCR_S4_01).
 *
 * Muestra el promedio y los totales tal como los entrega el backend (la app no
 * recalcula nada) y la lista paginada de opiniones. Las fechas ya llegan en
 * hora de Lima, así que solo se formatean.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiReputacionPaseadorScreen(
    viewModel: MiReputacionPaseadorViewModel,
    token: String,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(token) {
        viewModel.cargar(token)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mi Reputación",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = PrimaryDark
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                            tint = PrimaryDark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundOffWhite)
            )
        },
        containerColor = BackgroundOffWhite
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(BackgroundOffWhite)
        ) {
            when (val state = uiState) {
                is ReputacionUiState.Loading -> {
                    CircularProgressIndicator(
                        color = PrimaryOrange,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is ReputacionUiState.Error -> {
                    EstadoError(
                        mensaje = state.message,
                        onReintentar = { viewModel.cargar(token, force = true) },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is ReputacionUiState.Success -> {
                    ContenidoReputacion(
                        resumen = state.resumen,
                        opiniones = state.opiniones,
                        hasNext = state.hasNext,
                        cargandoMas = state.cargandoMas,
                        onCargarMas = { viewModel.cargarMas() }
                    )
                }
            }
        }
    }
}

@Composable
private fun ContenidoReputacion(
    resumen: ResumenCalificacionesPaseadorResDto,
    opiniones: List<OpinionPaseadorResDto>,
    hasNext: Boolean,
    cargandoMas: Boolean,
    onCargarMas: () -> Unit
) {
    val tieneCalificaciones = resumen.tieneCalificaciones == true && opiniones.isNotEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = 16.dp,
            vertical = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // --- Card de promedio ---
        item {
            CardPromedio(resumen = resumen)
        }

        if (!tieneCalificaciones) {
            // --- Estado vacío ---
            item {
                EstadoVacio()
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Opiniones recientes",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "${resumen.totalCalificaciones ?: opiniones.size} en total",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            items(opiniones, key = { it.uuid ?: it.hashCode().toString() }) { opinion ->
                CardOpinion(opinion = opinion)
            }

            if (hasNext) {
                item {
                    Button(
                        onClick = onCargarMas,
                        enabled = !cargandoMas,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryDark)
                    ) {
                        if (cargandoMas) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "Cargar más",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardPromedio(resumen: ResumenCalificacionesPaseadorResDto) {
    val promedio = resumen.calificacionPromedio ?: 0.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = String.format(Locale.US, "%.1f", promedio),
                fontSize = 52.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PrimaryDark
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(5) { indice ->
                    val lleno = promedio >= indice + 0.5
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (lleno) Color(0xFFFFC107) else Color(0xFFE2E8F0),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = etiquetaReputacion(promedio),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF475569)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "${resumen.totalCalificaciones ?: 0} calificaciones",
                fontSize = 13.sp,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Badge "Reputación verificada"
            Surface(
                color = Color(0xFFE8F5E9),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "REPUTACIÓN VERIFICADA",
                        color = Color(0xFF2E7D32),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CardOpinion(opinion: OpinionPaseadorResDto) {
    val puntuacion = opinion.puntuacion ?: 0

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
                    text = opinion.clienteNombreCompleto ?: "Cliente",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatearFechaOpinion(opinion.fechaComentario ?: opinion.creadoEl),
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(5) { indice ->
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (indice < puntuacion) Color(0xFFFFC107) else Color(0xFFE2E8F0),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            val comentario = opinion.comentario?.takeIf { it.isNotBlank() }
            if (comentario != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = comentario,
                    fontSize = 13.sp,
                    color = Color(0xFF475569),
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun EstadoVacio() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = Color(0xFFCBD5E1),
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Aún no tienes calificaciones registradas",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Cuando tus clientes terminen un paseo podrán calificarte y dejar su opinión aquí.",
            fontSize = 13.sp,
            color = Color(0xFF94A3B8),
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun EstadoError(
    mensaje: String,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = mensaje,
            color = Color(0xFFDC2626),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onReintentar,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryDark)
        ) {
            Text(text = "Reintentar", fontWeight = FontWeight.Bold)
        }
    }
}

/** Rango de reputación mostrado junto al promedio. */
private fun etiquetaReputacion(promedio: Double): String = when {
    promedio >= 4.5 -> "Excelente reputación"
    promedio >= 4.0 -> "Muy buena reputación"
    promedio >= 3.0 -> "Buena reputación"
    else -> "Reputación regular"
}

/**
 * Formatea la fecha de una opinión. Ya viene en hora de Lima desde el backend,
 * aquí solo se aplica el formato local (sin conversiones de zona horaria).
 */
private fun formatearFechaOpinion(texto: String?): String {
    if (texto.isNullOrBlank()) return ""
    val limpio = texto.removeSuffix("Z").take(19)
    return runCatching {
        LocalDateTime.parse(limpio).format(FORMATO_FECHA_OPINION)
    }.getOrDefault("")
}
