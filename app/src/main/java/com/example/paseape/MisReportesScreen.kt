package com.example.paseape

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paseape.data.model.ReporteDetalleResDto
import com.example.paseape.data.model.ReporteResumenResDto
import com.example.paseape.data.network.RetrofitClient
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange
import kotlinx.coroutines.launch

@Composable
fun MisReportesScreen(
    authHeader: String,
    onBackClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var reporteSeleccionadoUuid by remember { mutableStateOf<String?>(null) }

    if (reporteSeleccionadoUuid != null) {
        BackHandler { reporteSeleccionadoUuid = null }
        DetalleMiReporteScreen(
            authHeader = authHeader,
            reporteUuid = reporteSeleccionadoUuid!!,
            onBackClick = { reporteSeleccionadoUuid = null }
        )
        return
    }

    var reportes by remember { mutableStateOf<List<ReporteResumenResDto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var errorCarga by remember { mutableStateOf<String?>(null) }
    // Cambiarlo dispara la recarga (botón de actualizar y filtro por estado).
    var versionCarga by remember { mutableStateOf(0) }
    var filtroEstado by remember { mutableStateOf<Int?>(null) }

    fun cargarReportes() {
        cargando = true
        errorCarga = null
        coroutineScope.launch {
            try {
                val res = RetrofitClient.apiService.listarMisReportes(
                    token = authHeader,
                    estadoId = null,
                    page = 0,
                    size = 50
                )
                val items = res.body()?.response?.items.orEmpty()
                if (res.isSuccessful) {
                    reportes = items
                    cargando = false
                } else {
                    cargando = false
                    errorCarga = "No pudimos cargar tus reportes (${res.code()})."
                }
            } catch (e: Exception) {
                cargando = false
                errorCarga = "Sin conexión al servidor. Inténtalo nuevamente."
            }
        }
    }

    LaunchedEffect(authHeader, versionCarga) {
        if (authHeader.isBlank()) {
            cargando = false
            errorCarga = "Tu sesión expiró. Inicia sesión nuevamente."
        } else {
            cargarReportes()
        }
    }

    val reportesFiltrados = remember(reportes, filtroEstado) {
        if (filtroEstado == null) reportes
        else reportes.filter { it.estadoId == filtroEstado }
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
                            text = "Mis Reportes",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        Text(
                            text = "Seguimiento de incidencias enviadas",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                    IconButton(onClick = { versionCarga++ }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar",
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
            val opcionesFiltro = listOf(
                null to "Todos",
                1 to "Pendiente",
                2 to "En revisión",
                3 to "Resuelto",
                4 to "Descartado"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                opcionesFiltro.forEach { (valor, etiqueta) ->
                    val seleccionado = filtroEstado == valor
                    FilterChip(
                        selected = seleccionado,
                        onClick = { filtroEstado = valor },
                        label = {
                            Text(
                                text = etiqueta,
                                fontSize = 12.sp,
                                fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryOrange.copy(alpha = 0.14f),
                            selectedLabelColor = PrimaryOrange
                        )
                    )
                }
            }

            when {
                cargando -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryDark)
                }

                errorCarga != null -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = errorCarga.orEmpty(),
                            fontSize = 13.sp,
                            color = Color(0xFFDC2626),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { versionCarga++ },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Reintentar",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                        }
                    }
                }

                reportesFiltrados.isEmpty() -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (filtroEstado == null) {
                                "Aún no has enviado reportes"
                            } else {
                                "No hay reportes en este estado"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Si tuviste algún problema en un paseo, puedes reportarlo desde el resumen de ese paseo.",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(reportesFiltrados, key = { it.uuid }) { rep ->
                        ReporteResumenCard(
                            reporte = rep,
                            onClick = { reporteSeleccionadoUuid = rep.uuid }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReporteResumenCard(
    reporte: ReporteResumenResDto,
    onClick: () -> Unit
) {
    val (bgEstado, txtEstado) = coloresEstadoReporte(reporte.estadoDescripcion)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = reporte.codigoReporte ?: "Reporte",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = bgEstado
                ) {
                    Text(
                        text = formatearEstadoReporte(reporte.estadoDescripcion),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = txtEstado,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = reporte.titulo ?: "Sin título",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = reporte.categoriaDescripcion ?: "Incidencia",
                fontSize = 12.sp,
                color = Color(0xFF64748B)
            )
            val meta = buildList {
                reporte.codigoReserva?.takeIf { it.isNotBlank() }?.let { add("Paseo $it") }
                reporte.creadoEl?.take(10)?.takeIf { it.isNotBlank() }?.let { add(it) }
            }.joinToString(" • ")
            if (meta.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = meta,
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}

@Composable
fun DetalleMiReporteScreen(
    authHeader: String,
    reporteUuid: String,
    onBackClick: () -> Unit
) {
    var detalle by remember { mutableStateOf<ReporteDetalleResDto?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var errorCarga by remember { mutableStateOf<String?>(null) }
    var versionCarga by remember { mutableStateOf(0) }

    LaunchedEffect(reporteUuid, versionCarga) {
        cargando = true
        errorCarga = null
        try {
            val res = RetrofitClient.apiService.obtenerMiDetalleReporte(
                token = authHeader,
                uuid = reporteUuid
            )
            val data = res.body()?.response
            if (res.isSuccessful && data != null) {
                detalle = data
                cargando = false
            } else {
                cargando = false
                errorCarga = "No pudimos cargar el reporte (${res.code()})."
            }
        } catch (e: Exception) {
            cargando = false
            errorCarga = "Sin conexión al servidor. Inténtalo nuevamente."
        }
    }

    if (cargando) {
        Scaffold(containerColor = BackgroundOffWhite) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryDark)
            }
        }
        return
    }

    val reporteActual = detalle
    if (reporteActual == null || errorCarga != null) {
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
                                text = "Detalle de Reporte",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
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
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = errorCarga ?: "No pudimos cargar el reporte.",
                        fontSize = 13.sp,
                        color = Color(0xFFDC2626),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { versionCarga++ },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Reintentar",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                    }
                }
            }
        }
        return
    }

    val rep = reporteActual
    val (bgEstado, txtEstado) = coloresEstadoReporte(rep.estadoDescripcion)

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
                            text = rep.codigoReporte ?: "Detalle de Reporte",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        Text(
                            text = rep.categoriaDescripcion ?: "Seguimiento del caso",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(8.dp), color = bgEstado) {
                            Text(
                                text = formatearEstadoReporte(rep.estadoDescripcion),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = txtEstado,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        rep.creadoEl?.take(10)?.let { fecha ->
                            Text(text = fecha, fontSize = 12.sp, color = Color(0xFF94A3B8))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = rep.titulo ?: "Sin título",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = rep.descripcion ?: "",
                        fontSize = 13.sp,
                        color = Color(0xFF475569),
                        lineHeight = 19.sp
                    )
                    if (!rep.codigoReserva.isNullOrBlank() || !rep.reportadoNombre.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        rep.codigoReserva?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                text = "Paseo relacionado: $it",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                        rep.reportadoNombre?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                text = "Usuario reportado: $it",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
            }

            if (!rep.resolucionResumen.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFECFDF5),
                    border = BorderStroke(1.dp, Color(0xFFA7F3D0))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Resolución del equipo",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = rep.resolucionResumen,
                            fontSize = 13.sp,
                            color = Color(0xFF166534),
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            val evidencias = rep.evidencias.orEmpty()
            if (evidencias.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Evidencias adjuntas (${evidencias.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        evidencias.forEach { ev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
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
                                    text = ev.nombreOriginal ?: "Evidencia",
                                    fontSize = 13.sp,
                                    color = PrimaryDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            val seguimientos = rep.seguimientos.orEmpty()
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Historial de seguimiento",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDark
                    )
                    if (seguimientos.isEmpty()) {
                        Text(
                            text = "Tu reporte aún está pendiente de actualización por el equipo de soporte.",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    } else {
                        seguimientos.forEach { seg ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = formatearEstadoReporte(seg.estadoNuevo),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryOrange
                                    )
                                    seg.creadoEl?.take(10)?.let { fecha ->
                                        Text(
                                            text = fecha,
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                }
                                if (!seg.comentarioInterno.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = seg.comentarioInterno,
                                        fontSize = 12.sp,
                                        color = Color(0xFF334155)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatearEstadoReporte(estado: String?): String {
    return when (estado?.uppercase()) {
        "PENDIENTE" -> "Pendiente"
        "EN_REVISION" -> "En revisión"
        "RESUELTO" -> "Resuelto"
        "DESCARTADO" -> "Descartado"
        else -> estado ?: "Pendiente"
    }
}

private fun coloresEstadoReporte(estado: String?): Pair<Color, Color> {
    return when (estado?.uppercase()) {
        "RESUELTO" -> Color(0xFFDCFCE7) to Color(0xFF15803D)
        "EN_REVISION" -> Color(0xFFDBEAFE) to Color(0xFF1D4ED8)
        "DESCARTADO" -> Color(0xFFF1F5F9) to Color(0xFF475569)
        else -> Color(0xFFFEF3C7) to Color(0xFFB45309)
    }
}
