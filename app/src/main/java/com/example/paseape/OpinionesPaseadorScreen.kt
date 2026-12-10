package com.example.paseape

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paseape.data.model.OpinionPaseadorResDto
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FORMATO_FECHA_RESENA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.US)

/**

 */
@Composable
fun OpinionesPaseadorPublicoScreen(
    nombrePaseador: String,
    distritoPaseador: String?,
    uiState: ResenasPaseadorUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onPageChange: (Int) -> Unit = {}
) {
    val subtitulo = listOfNotNull(
        nombrePaseador.takeIf { it.isNotBlank() },
        distritoPaseador?.takeIf { it.isNotBlank() }
    ).joinToString(" · ")

    Scaffold(
        topBar = {
            Surface(
                color = Color.White,
                shadowElevation = 1.dp
            ) {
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
                            text = "Reseñas del Paseador",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        if (subtitulo.isNotBlank()) {
                            Text(
                                text = subtitulo,
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = onBackClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) {
                    Text(
                        text = "Volver a Horarios y Reservar",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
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
                is ResenasPaseadorUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = PrimaryOrange
                    )
                }

                is ResenasPaseadorUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No pudimos cargar las reseñas",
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

                is ResenasPaseadorUiState.Success -> {
                    val resumen = uiState.resumen
                    val promedio = resumen.calificacionPromedio ?: 0.0
                    val total = resumen.totalCalificaciones ?: 0
                    val tieneCalificaciones = resumen.tieneCalificaciones ?: (total > 0)
                    val pagina = resumen.opiniones
                    val items = pagina?.items.orEmpty()

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Tarjeta de resumen superior
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%.1f", promedio),
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PrimaryOrange
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = PrimaryOrange,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = nombrePaseador,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryDark
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        val descResumen = if (tieneCalificaciones) {
                                            val distritoPart = distritoPaseador?.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
                                            "$total ${if (total == 1) "reseña verificada" else "reseñas verificadas"}$distritoPart"
                                        } else {
                                            resumen.mensajeEstado?.takeIf { it.isNotBlank() }
                                                ?: "Este paseador aún no tiene calificaciones."
                                        }
                                        Text(
                                            text = descResumen,
                                            fontSize = 12.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }
                            }
                        }

                        if (items.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFF1F5F9)
                                ) {
                                    Text(
                                        text = resumen.mensajeEstado?.takeIf { it.isNotBlank() }
                                            ?: "Aún no hay opiniones escritas para este paseador.",
                                        fontSize = 13.sp,
                                        color = Color(0xFF64748B),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(20.dp)
                                    )
                                }
                            }
                        } else {
                            items(items, key = { it.uuid ?: it.hashCode().toString() }) { opinion ->
                                OpinionPaseadorCard(opinion = opinion)
                            }

                            if ((pagina?.totalPages ?: 1) > 1) {
                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = { onPageChange((pagina?.page ?: 0) - 1) },
                                            enabled = pagina?.hasPrevious == true,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Anterior")
                                        }
                                        Text(
                                            text = "Página ${(pagina?.page ?: 0) + 1} de ${pagina?.totalPages ?: 1}",
                                            fontSize = 12.sp,
                                            color = Color(0xFF64748B)
                                        )
                                        OutlinedButton(
                                            onClick = { onPageChange((pagina?.page ?: 0) + 1) },
                                            enabled = pagina?.hasNext == true,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Siguiente")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpinionPaseadorCard(opinion: OpinionPaseadorResDto) {
    val puntuacion = (opinion.puntuacion ?: 0).coerceIn(0, 5)
    val fechaTexto = formatearFechaOpinionLima(opinion.fechaComentario ?: opinion.creadoEl)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = opinion.clienteNombreCompleto?.takeIf { it.isNotBlank() } ?: "Cliente PaseaPe",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark,
                    modifier = Modifier.weight(1f)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (i in 1..5) {
                        Icon(
                            imageVector = if (i <= puntuacion) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = PrimaryOrange,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f", puntuacion.toDouble()),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange
                    )
                }
            }

            if (!opinion.comentario.isNullOrBlank()) {
                var expandido by remember(opinion.uuid) { mutableStateOf(false) }
                var tieneMasTexto by remember(opinion.uuid) { mutableStateOf(false) }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = opinion.comentario,
                    fontSize = 13.sp,
                    color = Color(0xFF334155),
                    lineHeight = 18.sp,
                    maxLines = if (expandido) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { layoutResult ->
                        if (!expandido) {
                            tieneMasTexto = layoutResult.hasVisualOverflow
                        }
                    }
                )

                if (tieneMasTexto) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (expandido) "Ver menos" else "Ver más",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryOrange,
                        modifier = Modifier.clickable { expandido = !expandido }
                    )
                }
            }

            if (!fechaTexto.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$fechaTexto (Hora Lima)",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}

private fun formatearFechaOpinionLima(isoString: String?): String? {
    val limpio = isoString?.trim()?.removeSuffix("Z")?.take(19)?.takeIf { it.isNotBlank() } ?: return null
    return runCatching {
        LocalDateTime.parse(limpio).format(FORMATO_FECHA_RESENA)
    }.getOrNull()
}
