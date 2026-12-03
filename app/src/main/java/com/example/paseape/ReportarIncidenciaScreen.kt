package com.example.paseape

import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange

data class CategoriaReporteMock(
    val id: Int,
    val descripcion: String
)

private val CATEGORIAS_REPORTE_MOCK = listOf(
    CategoriaReporteMock(1, "Maltrato o riesgo de mascota"),
    CategoriaReporteMock(2, "Incumplimiento horario"),
    CategoriaReporteMock(3, "Paseo incompleto"),
    CategoriaReporteMock(4, "Comportamiento inapropiado"),
    CategoriaReporteMock(5, "Problema de pago"),
    CategoriaReporteMock(6, "Otro")
)

private data class EvidenciaSeleccionadaMock(
    val uri: Uri,
    val nombre: String
)

/**
 * Pantalla SCR_S4_03_CrearReporte (Mock local):
 * Formulario para reportar incidencias sin paseo relacionado por el momento.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportarIncidenciaScreen(
    onBackClick: () -> Unit,
    onReporteEnviado: () -> Unit = onBackClick
) {
    val context = LocalContext.current
    var categoriaSeleccionada by remember { mutableStateOf(CATEGORIAS_REPORTE_MOCK[2]) } // Paseo incompleto por defecto
    var dropdownExpanded by remember { mutableStateOf(false) }
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var evidencias by remember { mutableStateOf<List<EvidenciaSeleccionadaMock>>(emptyList()) }
    var errorValidacion by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val nuevos = uris.map { uri ->
                val nombre = obtenerNombreArchivoUri(context, uri)
                EvidenciaSeleccionadaMock(uri = uri, nombre = nombre)
            }
            val combinados = (evidencias + nuevos)
                .distinctBy { it.uri }
                .take(5)
            if (evidencias.size + nuevos.size > 5) {
                Toast.makeText(context, "Máximo 5 imágenes permitidas.", Toast.LENGTH_SHORT).show()
            }
            evidencias = combinados
        }
    }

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
                            text = "Reportar Incidencia",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        Text(
                            text = "Cuéntanos qué ocurrió para ayudarte",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        },
        containerColor = BackgroundOffWhite
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. CATEGORÍA DEL REPORTE *
            Column {
                Text(
                    text = "Categoría del reporte *",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                            .clickable { dropdownExpanded = true }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = categoriaSeleccionada.descripcion,
                            fontSize = 14.sp,
                            color = PrimaryDark,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Desplegar categorías",
                            tint = Color(0xFF64748B)
                        )
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        CATEGORIAS_REPORTE_MOCK.forEach { cat ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = cat.descripcion,
                                        fontSize = 14.sp,
                                        color = PrimaryDark
                                    )
                                },
                                onClick = {
                                    categoriaSeleccionada = cat
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // 2. TÍTULO DEL REPORTE *
            Column {
                Text(
                    text = "Título del reporte *",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = titulo,
                    onValueChange = {
                        if (it.length <= 120) {
                            titulo = it
                            errorValidacion = null
                        }
                    },
                    placeholder = {
                        Text(
                            text = "Ej. El paseador finalizó 25 minutos antes de tiempo",
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = PrimaryOrange,
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    )
                )
            }

            // 3. DESCRIPCIÓN DETALLADA *
            Column {
                Text(
                    text = "Descripción detallada *",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = {
                        if (it.length <= 1000) {
                            descripcion = it
                            errorValidacion = null
                        }
                    },
                    placeholder = {
                        Text(
                            text = "Cuéntanos con detalle qué ocurrió...",
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                    },
                    minLines = 4,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = PrimaryOrange,
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    )
                )
            }

            // 4. ADJUNTAR FOTOS O CAPTURAS (OPCIONAL)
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
                    Text(
                        text = "Adjuntar fotos o capturas (opcional)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDark
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val dashColor = Color(0xFFF97316)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                val stroke = Stroke(
                                    width = 1.5.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                                )
                                drawRoundRect(
                                    color = dashColor,
                                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                    style = stroke
                                )
                            }
                            .background(Color(0xFFFFFBF7), RoundedCornerShape(12.dp))
                            .clickable(enabled = evidencias.size < 5) {
                                imagePickerLauncher.launch("image/*")
                            }
                            .padding(vertical = 16.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "+ Seleccionar fotos o capturas",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryOrange
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Formatos JPG o PNG (máx. 5 imágenes)",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    if (evidencias.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            evidencias.forEach { ev ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFFF1F5F9)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Image,
                                            contentDescription = null,
                                            tint = Color(0xFF475569),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = ev.nombre,
                                            fontSize = 11.sp,
                                            color = PrimaryDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.width(110.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Quitar",
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clickable {
                                                    evidencias = evidencias.filterNot { it.uri == ev.uri }
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. MENSAJE DE CONFIRMACIÓN VERDE
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFECFDF5),
                border = BorderStroke(1.dp, Color(0xFFA7F3D0))
            ) {
                Text(
                    text = "Recibirás una confirmación y nuestro equipo revisará tu caso a la brevedad.",
                    fontSize = 12.sp,
                    color = Color(0xFF15803D),
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }

            errorValidacion?.let { err ->
                Text(
                    text = err,
                    fontSize = 12.sp,
                    color = Color(0xFFDC2626),
                    fontWeight = FontWeight.Medium
                )
            }

            // 6. BOTÓN ENVIAR REPORTE
            Button(
                onClick = {
                    when {
                        titulo.trim().length < 5 -> {
                            errorValidacion = "Ingresa un título breve (mínimo 5 caracteres)."
                        }
                        descripcion.trim().length < 10 -> {
                            errorValidacion = "Describe lo ocurrido con al menos 10 caracteres."
                        }
                        else -> {
                            Toast.makeText(
                                context,
                                "Reporte registrado (vista mock). Nuestro equipo revisará tu caso.",
                                Toast.LENGTH_LONG
                            ).show()
                            onReporteEnviado()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
            ) {
                Text(
                    text = "Enviar Reporte",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

private fun obtenerNombreArchivoUri(context: android.content.Context, uri: Uri): String {
    var nombre = "evidencia.jpg"
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIdx >= 0 && cursor.moveToFirst()) {
            nombre = cursor.getString(nameIdx) ?: nombre
        }
    }
    return nombre
}
