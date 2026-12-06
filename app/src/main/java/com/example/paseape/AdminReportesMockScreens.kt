package com.example.paseape

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paseape.data.SessionManager
import com.example.paseape.data.model.ReporteDetalleResDto
import com.example.paseape.data.model.ReporteResumenResDto
import com.example.paseape.data.network.ApiErrorContext
import com.example.paseape.data.network.ApiErrorMapper
import com.example.paseape.data.network.RetrofitClient
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange

/**
 * Estados de reporte (HU37). El enum se usa solo para etiquetas y colores;
 * los datos reales vienen del backend en `estado_id` / `estado_descripcion`.
 */
enum class EstadoReporteMock(val etiqueta: String, val idBackend: Int) {
    PENDIENTE("Pendiente", 1),
    EN_REVISION("En Revisión", 2),
    RESUELTO("Resuelto", 3),
    DESESTIMADO("Descartado", 4)
}

/** Traduce el `estado_id` del backend al estado de presentación. */
private fun estadoReporteDe(estadoId: Int?): EstadoReporteMock =
    EstadoReporteMock.values().firstOrNull { it.idBackend == estadoId }
        ?: EstadoReporteMock.PENDIENTE

/** Formatea una fecha ISO (ya en hora Lima desde el backend) para mostrarla. */
private fun formatearFechaLima(iso: String?): String {
    if (iso.isNullOrBlank()) return "—"
    val fecha = iso.substringBefore("T").replace('-', '/')
    val hora = iso.substringAfter("T", "").take(5)
    return if (hora.isEmpty()) fecha else "$fecha $hora"
}

/**
 * SCR_S4_04_Admin_BandejaReportes:
 * Bandeja de incidencias y reclamos con filtros por estado (HU37).
 *
 * @param filtroActual `estado_id` activo (null = Todos), para conservar el
 *   chip seleccionado al volver del detalle.
 * @param onCargarFiltro recarga la bandeja con el `estado_id` indicado.
 */
@Composable
fun AdminBandejaReportesScreen(
    reportes: List<ReporteResumenResDto>,
    cargando: Boolean,
    error: String?,
    filtroActual: Int?,
    onBackClick: () -> Unit,
    onMenuClick: () -> Unit,
    onReintentar: () -> Unit,
    onCargarFiltro: (estadoId: Int?) -> Unit,
    onReporteClick: (reporteUuid: String) -> Unit
) {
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
                            text = "Bandeja de Reportes",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        Text(
                            text = "Gestión de incidencias y reclamos",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                    IconButton(onClick = onMenuClick) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menú",
                            tint = PrimaryDark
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
        ) {
            // Chips de filtro por estado_id
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FiltroChipReporte(
                    texto = "Todos",
                    selected = filtroActual == null,
                    selectedBg = PrimaryDark,
                    selectedText = Color.White,
                    onClick = { onCargarFiltro(null) }
                )
                EstadoReporteMock.values().forEach { estado ->
                    val (chipBg, chipText) = coloresEstadoReporte(estado)
                    FiltroChipReporte(
                        texto = estado.etiqueta,
                        selected = filtroActual == estado.idBackend,
                        selectedBg = chipBg,
                        selectedText = chipText,
                        onClick = { onCargarFiltro(estado.idBackend) }
                    )
                }
            }

            when {
                cargando -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryOrange)
                }

                error != null -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    ) {
                        Text(
                            text = error,
                            fontSize = 13.sp,
                            color = Color(0xFF64748B),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Button(
                            onClick = onReintentar,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                        ) {
                            Text("Reintentar", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                reportes.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay reportes para este filtro.",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(reportes, key = { it.uuid }) { reporte ->
                        ReporteAdminCard(
                            reporte = reporte,
                            onClick = { onReporteClick(reporte.uuid) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FiltroChipReporte(
    texto: String,
    selected: Boolean,
    selectedBg: Color,
    selectedText: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) selectedBg else Color.White,
        border = BorderStroke(1.dp, if (selected) selectedText.copy(alpha = 0.35f) else Color(0xFFE2E8F0)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = texto,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) selectedText else Color(0xFF475569),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun ReporteAdminCard(
    reporte: ReporteResumenResDto,
    onClick: () -> Unit
) {
    val estado = estadoReporteDe(reporte.estadoId)
    val (estadoBg, estadoText) = coloresEstadoReporte(estado)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                    text = reporte.codigoReporte ?: "—",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                )
                Surface(shape = RoundedCornerShape(10.dp), color = estadoBg) {
                    Text(
                        text = reporte.estadoDescripcion ?: estado.etiqueta,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = estadoText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = reporte.titulo ?: "Reporte sin título",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryDark
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${reporte.categoriaDescripcion ?: "Sin categoría"} · " +
                    formatearFechaLima(reporte.creadoEl),
                fontSize = 12.sp,
                color = Color(0xFF64748B)
            )
        }
    }
}

/**
 * SCR_S4_05_Admin_DetalleReporte:
 * Detalle del caso (cargado por uuid desde `GET admin/reportes/{uuid}`),
 * historial de seguimiento y formulario de gestión (HU37).
 */
@Composable
fun AdminDetalleReporteScreen(
    reporteUuid: String,
    guardando: Boolean,
    onBackClick: () -> Unit,
    onGuardarGestion: (
        estadoNuevoId: Int,
        resumenResumen: String,
        aplicarPenalidadGrave: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    var detalle by remember(reporteUuid) { mutableStateOf<ReporteDetalleResDto?>(null) }
    var cargando by remember(reporteUuid) { mutableStateOf(true) }
    var error by remember(reporteUuid) { mutableStateOf<String?>(null) }
    var intento by remember(reporteUuid) { mutableStateOf(0) }

    suspend fun cargarDetalle() {
        cargando = true
        error = null
        try {
            val token = SessionManager.getAuthHeader(context)
            val response = RetrofitClient.apiService.obtenerDetalleReporteAdmin(
                token = token,
                uuid = reporteUuid
            )
            val body = response.body()?.response
            if (response.isSuccessful && body != null) {
                detalle = body
            } else {
                error = ApiErrorMapper.fromResponse(response, ApiErrorContext.ADMIN)
            }
        } catch (e: Exception) {
            error = ApiErrorMapper.fromThrowable(e, ApiErrorContext.ADMIN)
        } finally {
            cargando = false
        }
    }

    LaunchedEffect(reporteUuid, intento) { cargarDetalle() }

    val estadoActual = detalle?.let { estadoReporteDe(it.estadoId) }
    var nuevoEstado by remember(detalle) {
        mutableStateOf(
            if (estadoActual == null || estadoActual == EstadoReporteMock.PENDIENTE) {
                EstadoReporteMock.RESUELTO
            } else {
                estadoActual
            }
        )
    }
    var dropdownExpanded by remember(detalle) { mutableStateOf(false) }
    var resumenResolucion by remember(detalle) {
        mutableStateOf(detalle?.resolucionResumen.orEmpty())
    }
    var aplicarPenalidadGrave by remember(detalle) { mutableStateOf(false) }

    val resumenValido = resumenResolucion.trim().length >= 5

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
                            text = detalle?.codigoReporte ?: "Detalle del reporte",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        Text(
                            text = "Detalle y seguimiento del caso",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        },
        containerColor = BackgroundOffWhite
    ) { paddingValues ->
        when {
            cargando && detalle == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryOrange)
            }

            error != null && detalle == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 32.dp)
                ) {
                    Text(
                        text = error ?: "No pudimos cargar el reporte.",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Button(
                        onClick = { intento++ },
                        enabled = !cargando,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.height(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Reintentar", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            else -> {
                val reporte = detalle ?: return@Scaffold
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. TARJETA RESUMEN DEL REPORTE
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = reporte.categoriaDescripcion ?: "Sin categoría",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryOrange,
                                    modifier = Modifier.weight(1f)
                                )
                                val (estadoBg, estadoText) = coloresEstadoReporte(estadoActual ?: EstadoReporteMock.PENDIENTE)
                                Surface(shape = RoundedCornerShape(10.dp), color = estadoBg) {
                                    Text(
                                        text = reporte.estadoDescripcion
                                            ?: (estadoActual ?: EstadoReporteMock.PENDIENTE).etiqueta,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = estadoText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = reporte.titulo ?: "Reporte sin título",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark,
                                lineHeight = 19.sp
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Reportante: ${reporte.reportanteNombre ?: "—"} → " +
                                    "Reportado: ${reporte.reportadoNombre ?: "—"}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryDark,
                                lineHeight = 17.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Paseo: ${reporte.codigoReserva ?: "—"} · " +
                                    "${reporte.evidencias?.size ?: 0} evidencias · " +
                                    formatearFechaLima(reporte.creadoEl),
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                            if (!reporte.descripcion.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = reporte.descripcion.orEmpty(),
                                    fontSize = 12.sp,
                                    color = Color(0xFF334155),
                                    lineHeight = 17.sp
                                )
                            }
                            if (!reporte.resolucionResumen.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Resolución: ${reporte.resolucionResumen}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF15803D),
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }

                    // 2. HISTORIAL DE SEGUIMIENTO
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Historial de Seguimiento",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val seguimientos = reporte.seguimientos.orEmpty()
                            if (seguimientos.isEmpty()) {
                                Text(
                                    text = "Sin seguimientos registrados aún.",
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B)
                                )
                            } else {
                                seguimientos.forEach { seg ->
                                    val detalleSeg = seg.comentarioInterno?.takeIf { it.isNotBlank() }
                                        ?: listOfNotNull(seg.estadoAnterior, seg.estadoNuevo)
                                            .filterNot { it.isNullOrBlank() }
                                            .joinToString(" → ")
                                    Text(
                                        text = "• ${formatearFechaLima(seg.creadoEl)} — " +
                                            "${seg.administradorNombre ?: "Administrador"}: $detalleSeg",
                                        fontSize = 12.sp,
                                        color = Color(0xFF475569),
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 3. RESOLVER / ACTUALIZAR ESTADO
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Resolver / Actualizar Estado",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Nuevo estado",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryDark
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                                        .clickable { dropdownExpanded = true }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = nuevoEstado.etiqueta,
                                        fontSize = 13.sp,
                                        color = PrimaryDark,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Desplegar",
                                        tint = Color(0xFF64748B)
                                    )
                                }

                                DropdownMenu(
                                    expanded = dropdownExpanded,
                                    onDismissRequest = { dropdownExpanded = false }
                                ) {
                                    listOf(
                                        EstadoReporteMock.EN_REVISION,
                                        EstadoReporteMock.RESUELTO,
                                        EstadoReporteMock.DESESTIMADO
                                    ).forEach { op ->
                                        DropdownMenuItem(
                                            text = { Text(op.etiqueta, fontSize = 13.sp) },
                                            onClick = {
                                                nuevoEstado = op
                                                dropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Resumen de resolución (visible al usuario)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryDark
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = resumenResolucion,
                                onValueChange = { resumenResolucion = it },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                maxLines = 4,
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { aplicarPenalidadGrave = !aplicarPenalidadGrave },
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFFF7ED)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = aplicarPenalidadGrave,
                                        onCheckedChange = { aplicarPenalidadGrave = it },
                                        colors = CheckboxDefaults.colors(checkedColor = PrimaryOrange)
                                    )
                                    Text(
                                        text = "Aplicar penalidad grave (5 pts / suspensión 30 días)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFC2410C)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    onGuardarGestion(
                                        nuevoEstado.idBackend,
                                        resumenResolucion.trim(),
                                        aplicarPenalidadGrave
                                    )
                                },
                                enabled = resumenValido && !guardando,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                            ) {
                                if (guardando) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.height(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        text = "Guardar Gestión y Notificar",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }

                            if (!resumenValido) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Escribe un resumen de al menos 5 caracteres.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun coloresEstadoReporte(estado: EstadoReporteMock): Pair<Color, Color> = when (estado) {
    EstadoReporteMock.PENDIENTE -> Color(0xFFFFF7ED) to PrimaryOrange
    EstadoReporteMock.EN_REVISION -> Color(0xFFEFF6FF) to Color(0xFF1D4ED8)
    EstadoReporteMock.RESUELTO -> Color(0xFFECFDF5) to Color(0xFF15803D)
    EstadoReporteMock.DESESTIMADO -> Color(0xFFF1F5F9) to Color(0xFF64748B)
}
