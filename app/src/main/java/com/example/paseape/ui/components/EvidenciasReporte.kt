package com.example.paseape.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.paseape.data.model.DocumentUrlDto
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange

/**
 * Card "Evidencias adjuntas (N)" para el detalle de reportes (admin, paseador
 * y cliente): las imágenes se muestran en miniatura con visor a pantalla
 * completa en memoria y las demás en fila; todas con descarga automática a
 * Descargas (patrón de documentos).
 *
 * El visor no guarda ningún archivo en el dispositivo: la imagen vive en la
 * caché de la app.
 */
@Composable
fun EvidenciasReporteCard(
    evidencias: List<DocumentUrlDto>,
    modifier: Modifier = Modifier
) {
    if (evidencias.isEmpty()) return

    val context = LocalContext.current
    var ampliada by remember(evidencias) { mutableStateOf<DocumentUrlDto?>(null) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Evidencias adjuntas (${evidencias.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryDark
            )
            Spacer(modifier = Modifier.height(10.dp))

            val imagenes = evidencias.filter { esImagenEvidencia(it) }
            if (imagenes.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    imagenes.forEach { ev ->
                        EvidenciaMiniatura(
                            evidencia = ev,
                            onAmpliar = {
                                if (!ev.url.isNullOrBlank()) ampliada = ev
                            },
                            onDescargar = {
                                context.descargarDocumento(ev.url.orEmpty(), ev.nombreOriginal)
                            }
                        )
                    }
                }
            }

            val otros = evidencias.filterNot { esImagenEvidencia(it) }
            otros.forEach { ev ->
                if (imagenes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
                EvidenciaFila(
                    evidencia = ev,
                    onDescargar = {
                        context.descargarDocumento(ev.url.orEmpty(), ev.nombreOriginal)
                    }
                )
            }
        }
    }

    ampliada?.let { ev -> VisorEvidenciaDialog(evidencia = ev, onDismiss = { ampliada = null }) }
}

/** Visor a pantalla completa: la imagen se queda en memoria, no se guarda. */
@Composable
private fun VisorEvidenciaDialog(
    evidencia: DocumentUrlDto,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = evidencia.url,
                contentDescription = evidencia.nombreOriginal,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cerrar visor",
                    tint = Color.White
                )
            }
        }
    }
}

/** Miniatura de una evidencia de imagen: tocar amplía, el icono descarga. */
@Composable
private fun EvidenciaMiniatura(
    evidencia: DocumentUrlDto,
    onAmpliar: () -> Unit,
    onDescargar: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(96.dp)
            .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp))
            .clickable(onClick = onAmpliar)
    ) {
        val url = evidencia.url
        if (url.isNullOrBlank()) {
            Icon(
                imageVector = Icons.Default.AttachFile,
                contentDescription = evidencia.nombreOriginal ?: "Evidencia",
                tint = Color(0xFF94A3B8),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(28.dp)
            )
        } else {
            AsyncImage(
                model = url,
                contentDescription = evidencia.nombreOriginal ?: "Evidencia",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color.Black.copy(alpha = 0.45f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp)
                .clickable(onClick = onDescargar)
        ) {
            Icon(
                imageVector = Icons.Default.Download,
                contentDescription = "Descargar",
                tint = Color.White,
                modifier = Modifier.padding(4.dp)
            )
        }
    }
}

/** Fila de evidencia que no es imagen (PDF, Word, etc.) con descarga. */
@Composable
private fun EvidenciaFila(
    evidencia: DocumentUrlDto,
    onDescargar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.AttachFile,
            contentDescription = null,
            tint = PrimaryOrange,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = evidencia.nombreOriginal ?: "Evidencia",
            fontSize = 13.sp,
            color = PrimaryDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onDescargar) {
            Icon(
                imageVector = Icons.Default.Download,
                contentDescription = "Descargar",
                tint = PrimaryOrange
            )
        }
    }
}

/** Indica si la evidencia es imagen según su tipo MIME o su extensión. */
private fun esImagenEvidencia(evidencia: DocumentUrlDto): Boolean {
    val tipo = evidencia.contentType?.lowercase().orEmpty()
    if (tipo.startsWith("image/")) return true
    val nombre = (evidencia.nombreOriginal ?: evidencia.url ?: "").lowercase()
    return listOf(".jpg", ".jpeg", ".png", ".webp", ".gif").any { nombre.endsWith(it) }
}
