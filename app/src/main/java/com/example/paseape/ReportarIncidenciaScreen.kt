package com.example.paseape

import android.content.Context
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.paseape.data.model.CategoriaReporteParamDto
import com.example.paseape.data.model.RegistrarReporteReqDto
import com.example.paseape.data.model.SolicitudReportableResDto
import com.example.paseape.data.network.RetrofitClient
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

private val CATEGORIAS_REPORTE_FALLBACK = listOf(
    CategoriaReporteParamDto(id = 1, descripcion = "Maltrato o riesgo de mascota", requierePaseo = true),
    CategoriaReporteParamDto(id = 2, descripcion = "Incumplimiento horario", requierePaseo = true),
    CategoriaReporteParamDto(id = 3, descripcion = "Paseo incompleto", requierePaseo = true),
    CategoriaReporteParamDto(id = 4, descripcion = "Comportamiento inapropiado", requierePaseo = false),
    CategoriaReporteParamDto(id = 5, descripcion = "Problema de pago", requierePaseo = false),
    CategoriaReporteParamDto(id = 6, descripcion = "Otro", requierePaseo = false)
)

private data class EvidenciaSeleccionada(
    val uri: Uri,
    val nombre: String
)

/**
 * Pantalla SCR_S4_03_CrearReporte:
 * Formulario conectado al backend para registrar incidencias con paseo opcional y evidencias multipart.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportarIncidenciaScreen(
    authHeader: String = "",
    solicitudInicialUuid: String? = null,
    onBackClick: () -> Unit,
    onReporteEnviado: () -> Unit = onBackClick
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var categorias by remember { mutableStateOf<List<CategoriaReporteParamDto>>(emptyList()) }
    var categoriaSeleccionada by remember {
        mutableStateOf<CategoriaReporteParamDto?>(null)
    }
    var dropdownCategoriaExpanded by remember { mutableStateOf(false) }

    var solicitudesDisponibles by remember { mutableStateOf<List<SolicitudReportableResDto>>(emptyList()) }
    var solicitudSeleccionada by remember { mutableStateOf<SolicitudReportableResDto?>(null) }
    var dropdownSolicitudExpanded by remember { mutableStateOf(false) }

    var cargandoCatalogos by remember { mutableStateOf(true) }
    var enviando by remember { mutableStateOf(false) }

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var evidencias by remember { mutableStateOf<List<EvidenciaSeleccionada>>(emptyList()) }
    var errorValidacion by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(authHeader, solicitudInicialUuid) {
        cargandoCatalogos = true
        val cargadoRemoto = runCatching {
            val paramsResp = RetrofitClient.apiService.getApplicationParameters()
            if (paramsResp.isSuccessful) {
                val remoteCats = paramsResp.body()?.response?.categoriasReporte
                if (!remoteCats.isNullOrEmpty()) {
                    categorias = remoteCats
                    categoriaSeleccionada = remoteCats.firstOrNull { it.id == 3 } ?: remoteCats.first()
                    true
                } else {
                    false
                }
            } else {
                false
            }
        }.getOrDefault(false)

        if (!cargadoRemoto) {
            categorias = CATEGORIAS_REPORTE_FALLBACK
            categoriaSeleccionada = CATEGORIAS_REPORTE_FALLBACK.firstOrNull { it.id == 3 }
                ?: CATEGORIAS_REPORTE_FALLBACK.first()
        }
        if (authHeader.isNotBlank()) {
            runCatching {
                val solResp = RetrofitClient.apiService.listarSolicitudesReportables(authHeader)
                if (solResp.isSuccessful) {
                    val lista = solResp.body()?.response.orEmpty()
                    solicitudesDisponibles = lista
                    if (!solicitudInicialUuid.isNullOrBlank()) {
                        solicitudSeleccionada = lista.firstOrNull { it.uuid == solicitudInicialUuid }
                    }
                }
            }
        }
        cargandoCatalogos = false
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val nuevos = uris.map { uri ->
                val nombre = obtenerNombreArchivoUri(context, uri)
                EvidenciaSeleccionada(uri = uri, nombre = nombre)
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
                    IconButton(onClick = onBackClick, enabled = !enviando) {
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
                            .clickable(enabled = !enviando) { dropdownCategoriaExpanded = true }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (cargandoCatalogos && categoriaSeleccionada == null) {
                                "Cargando categorías..."
                            } else {
                                categoriaSeleccionada?.descripcion ?: "Seleccionar categoría"
                            },
                            fontSize = 14.sp,
                            color = if (categoriaSeleccionada == null) Color(0xFF64748B) else PrimaryDark,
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
                        expanded = dropdownCategoriaExpanded,
                        onDismissRequest = { dropdownCategoriaExpanded = false }
                    ) {
                        categorias.forEach { cat ->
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
                                    dropdownCategoriaExpanded = false
                                    errorValidacion = null
                                }
                            )
                        }
                    }
                }
                val detalleCat = categoriaSeleccionada?.detalle
                if (!detalleCat.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = detalleCat,
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            // 2. PASEO RELACIONADO
            Column {
                val esObligatorio = categoriaSeleccionada?.requierePaseo == true
                Text(
                    text = if (esObligatorio) {
                        "Paseo relacionado *"
                    } else {
                        "Paseo relacionado (opcional)"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    val etiquetaActual = solicitudSeleccionada?.let { sol ->
                        sol.etiquetaCombo ?: listOfNotNull(
                            sol.codigoReserva,
                            sol.contraparteNombre,
                            sol.fecha
                        ).joinToString(" • ")
                    } ?: "Ninguno / No aplica a un paseo"

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                            .clickable(enabled = !enviando && !cargandoCatalogos) {
                                dropdownSolicitudExpanded = true
                            }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (cargandoCatalogos) "Cargando paseos..." else etiquetaActual,
                            fontSize = 14.sp,
                            color = if (solicitudSeleccionada == null) Color(0xFF64748B) else PrimaryDark,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Desplegar paseos",
                            tint = Color(0xFF64748B)
                        )
                    }

                    DropdownMenu(
                        expanded = dropdownSolicitudExpanded,
                        onDismissRequest = { dropdownSolicitudExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Ninguno / No aplica a un paseo",
                                    fontSize = 14.sp,
                                    color = Color(0xFF64748B)
                                )
                            },
                            onClick = {
                                solicitudSeleccionada = null
                                dropdownSolicitudExpanded = false
                                errorValidacion = null
                            }
                        )
                        solicitudesDisponibles.forEach { sol ->
                            val label = sol.etiquetaCombo ?: listOfNotNull(
                                sol.codigoReserva,
                                sol.contraparteNombre,
                                sol.fecha
                            ).joinToString(" • ")
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        fontSize = 14.sp,
                                        color = PrimaryDark
                                    )
                                },
                                onClick = {
                                    solicitudSeleccionada = sol
                                    dropdownSolicitudExpanded = false
                                    errorValidacion = null
                                }
                            )
                        }
                    }
                }
            }

            // 3. TÍTULO DEL REPORTE *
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
                    enabled = !enviando,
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

            // 4. DESCRIPCIÓN DETALLADA *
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
                    enabled = !enviando,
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

            // 5. ADJUNTAR FOTOS O CAPTURAS (OPCIONAL)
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
                            .clickable(enabled = !enviando && evidencias.size < 5) {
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
                                                .clickable(enabled = !enviando) {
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

            // 6. MENSAJE DE CONFIRMACIÓN VERDE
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

            // 7. BOTÓN ENVIAR REPORTE
            Button(
                onClick = {
                    val cat = categoriaSeleccionada
                    when {
                        cat == null -> {
                            errorValidacion = "Selecciona una categoría para tu reporte."
                        }
                        cat.requierePaseo == true && solicitudSeleccionada == null -> {
                            errorValidacion = "Esta categoría requiere seleccionar el paseo relacionado."
                        }
                        titulo.trim().length < 5 -> {
                            errorValidacion = "Ingresa un título breve (mínimo 5 caracteres)."
                        }
                        descripcion.trim().length < 10 -> {
                            errorValidacion = "Describe lo ocurrido con al menos 10 caracteres."
                        }
                        authHeader.isBlank() -> {
                            errorValidacion = "Sesión no válida. Inicia sesión nuevamente."
                        }
                        else -> {
                            enviando = true
                            errorValidacion = null
                            coroutineScope.launch {
                                try {
                                    val reqDto = RegistrarReporteReqDto(
                                        solicitudPaseoUuid = solicitudSeleccionada?.uuid,
                                        usuarioReportadoUuid = solicitudSeleccionada?.contraparteUuid,
                                        categoriaReporteId = cat.id,
                                        titulo = titulo.trim(),
                                        descripcion = descripcion.trim()
                                    )
                                    val dataBody = Gson().toJson(reqDto)
                                        .toRequestBody("application/json; charset=utf-8".toMediaType())

                                    val partesEvidencia = withContext(Dispatchers.IO) {
                                        construirPartesEvidencia(context, evidencias)
                                    }

                                    val resp = RetrofitClient.apiService.crearReporte(
                                        token = authHeader,
                                        data = dataBody,
                                        evidencias = partesEvidencia
                                    )
                                    if (resp.isSuccessful) {
                                        val codigo = resp.body()?.response?.codigoReporte
                                        val msg = if (!codigo.isNullOrBlank()) {
                                            "Reporte $codigo registrado. Nuestro equipo revisará tu caso."
                                        } else {
                                            "Reporte registrado. Nuestro equipo revisará tu caso."
                                        }
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        onReporteEnviado()
                                    } else {
                                        val rawErr = resp.errorBody()?.string()
                                        val msgApi = runCatching {
                                            rawErr?.let { errJson -> JSONObject(errJson).optString("message") }
                                        }.getOrNull()?.takeIf { msg -> msg.isNotBlank() }
                                        errorValidacion = msgApi ?: "No se pudo registrar el reporte (${resp.code()})."
                                    }
                                } catch (e: Exception) {
                                    errorValidacion = "Error de conexión: ${e.localizedMessage ?: "inténtalo nuevamente"}"
                                } finally {
                                    enviando = false
                                }
                            }
                        }
                    }
                },
                enabled = !enviando && !cargandoCatalogos,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
            ) {
                if (enviando) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Enviando...",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                } else {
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
}

private fun construirPartesEvidencia(
    context: Context,
    evidencias: List<EvidenciaSeleccionada>
): List<MultipartBody.Part> {
    val resolver = context.contentResolver
    return evidencias.mapNotNull { ev ->
        runCatching {
            val bytes = resolver.openInputStream(ev.uri)?.use { it.readBytes() } ?: return@mapNotNull null
            val mime = resolver.getType(ev.uri) ?: "image/jpeg"
            val reqBody = bytes.toRequestBody(mime.toMediaTypeOrNull())
            MultipartBody.Part.createFormData("evidencias", ev.nombre, reqBody)
        }.getOrNull()
    }
}

private fun obtenerNombreArchivoUri(context: Context, uri: Uri): String {
    var nombre = "evidencia.jpg"
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIdx >= 0 && cursor.moveToFirst()) {
            nombre = cursor.getString(nameIdx) ?: nombre
        }
    }
    return nombre
}
