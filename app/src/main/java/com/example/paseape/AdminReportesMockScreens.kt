package com.example.paseape

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange

enum class EstadoReporteMock(val etiqueta: String, val codigoBackend: String) {
    PENDIENTE("Pendiente", "PENDIENTE"),
    EN_REVISION("En Revisión", "EN_REVISION"),
    RESUELTO("Resuelto", "RESUELTO"),
    DESESTIMADO("Desestimado", "DESESTIMADO")
}

data class SeguimientoReporteMock(
    val fechaHora: String,
    val detalle: String
)

data class ReporteAdminMock(
    val codigo: String,
    val titulo: String,
    val categoria: String,
    val fechaHora: String,
    val prioridad: String,
    val estado: EstadoReporteMock,
    val reportante: String,
    val reportado: String,
    val codigoPaseo: String,
    val fotosAdjuntas: Int,
    val descripcion: String,
    val resolucionResumen: String = "",
    val historial: List<SeguimientoReporteMock>
)

fun crearReportesMockIniciales(): List<ReporteAdminMock> = listOf(
    ReporteAdminMock(
        codigo = "REP-202611-0014",
        titulo = "Paseador jaló fuerte la correa en parque",
        categoria = "Maltrato o riesgo de mascota",
        fechaHora = "27/11/2026 09:15",
        prioridad = "Alta",
        estado = EstadoReporteMock.PENDIENTE,
        reportante = "Diego Aparicio (Cliente)",
        reportado = "Roberto Gómez (Paseador)",
        codigoPaseo = "PAS-PROG-202611-032A",
        fotosAdjuntas = 2,
        descripcion = "Durante el paseo se observó trato brusco con la correa al cruzar la avenida.",
        historial = listOf(
            SeguimientoReporteMock("27/11 09:15", "Reporte recibido (Pendiente)"),
            SeguimientoReporteMock("27/11 09:30", "Asignado a Carlos Ruiz (En revisión)")
        )
    ),
    ReporteAdminMock(
        codigo = "REP-202611-0013",
        titulo = "Servicio finalizado 25 min antes de lo pagado",
        categoria = "Paseo incompleto",
        fechaHora = "26/11/2026 19:40",
        prioridad = "Media",
        estado = EstadoReporteMock.EN_REVISION,
        reportante = "Maria Andrade (Cliente)",
        reportado = "Marcos Perez (Paseador)",
        codigoPaseo = "PAS-INM-202611-019F",
        fotosAdjuntas = 1,
        descripcion = "El recorrido terminó a los 35 minutos aunque se contrató el bloque de 60 minutos.",
        historial = listOf(
            SeguimientoReporteMock("26/11 19:40", "Reporte recibido (Pendiente)"),
            SeguimientoReporteMock("26/11 20:05", "En revisión de traza GPS")
        )
    ),
    ReporteAdminMock(
        codigo = "REP-202611-0010",
        titulo = "Diferencia en cobro en efectivo",
        categoria = "Problema de pago",
        fechaHora = "24/11/2026 14:10",
        prioridad = "Media",
        estado = EstadoReporteMock.RESUELTO,
        reportante = "Valeria Mendoza (Cliente)",
        reportado = "Luis Torres (Paseador)",
        codigoPaseo = "PAS-PROG-202611-011B",
        fotosAdjuntas = 0,
        descripcion = "Se aclaró el monto correspondiente a la tarifa snapshot registrada.",
        resolucionResumen = "Se validó el recibo digital y se regularizó la diferencia.",
        historial = listOf(
            SeguimientoReporteMock("24/11 14:10", "Reporte recibido (Pendiente)"),
            SeguimientoReporteMock("24/11 16:00", "Resuelto por Administrador")
        )
    )
)

/**
 * SCR_S4_04_Admin_BandejaReportes (Mock):
 * Bandeja de incidencias y reclamos con filtros por estado.
 */
@Composable
fun AdminBandejaReportesScreen(
    reportes: List<ReporteAdminMock>,
    onBackClick: () -> Unit,
    onMenuClick: () -> Unit,
    onReporteClick: (ReporteAdminMock) -> Unit
) {
    var filtroSeleccionado by remember { mutableStateOf<EstadoReporteMock?>(null) }

    val reportesFiltrados = remember(reportes, filtroSeleccionado) {
        if (filtroSeleccionado == null) reportes
        else reportes.filter { it.estado == filtroSeleccionado }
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
            // Chips de filtro
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FiltroChipReporte(
                    texto = "Todos",
                    selected = filtroSeleccionado == null,
                    selectedBg = PrimaryDark,
                    selectedText = Color.White,
                    onClick = { filtroSeleccionado = null }
                )
                FiltroChipReporte(
                    texto = "Pendiente",
                    selected = filtroSeleccionado == EstadoReporteMock.PENDIENTE,
                    selectedBg = Color(0xFFFFF7ED),
                    selectedText = PrimaryOrange,
                    onClick = { filtroSeleccionado = EstadoReporteMock.PENDIENTE }
                )
                FiltroChipReporte(
                    texto = "En Revisión",
                    selected = filtroSeleccionado == EstadoReporteMock.EN_REVISION,
                    selectedBg = Color(0xFFEFF6FF),
                    selectedText = Color(0xFF1D4ED8),
                    onClick = { filtroSeleccionado = EstadoReporteMock.EN_REVISION }
                )
                FiltroChipReporte(
                    texto = "Resuelto",
                    selected = filtroSeleccionado == EstadoReporteMock.RESUELTO,
                    selectedBg = Color(0xFFECFDF5),
                    selectedText = Color(0xFF15803D),
                    onClick = { filtroSeleccionado = EstadoReporteMock.RESUELTO }
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reportesFiltrados, key = { it.codigo }) { reporte ->
                    ReporteAdminCard(
                        reporte = reporte,
                        onClick = { onReporteClick(reporte) }
                    )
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
    reporte: ReporteAdminMock,
    onClick: () -> Unit
) {
    val (estadoBg, estadoText) = coloresEstadoReporte(reporte.estado)
    val (prioBg, prioText) = if (reporte.prioridad.equals("Alta", ignoreCase = true)) {
        Color(0xFFFEF2F2) to Color(0xFFDC2626)
    } else {
        Color(0xFFFFF7ED) to PrimaryOrange
    }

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
                    text = reporte.codigo,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(10.dp), color = prioBg) {
                        Text(
                            text = reporte.prioridad,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = prioText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = estadoBg) {
                        Text(
                            text = reporte.estado.codigoBackend,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = estadoText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = reporte.titulo,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryDark
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${reporte.categoria} · ${reporte.fechaHora}",
                fontSize = 12.sp,
                color = Color(0xFF64748B)
            )
        }
    }
}

/**
 * SCR_S4_05_Admin_DetalleReporte (Mock):
 * Detalle del caso, historial de seguimiento y formulario de resolución.
 */
@Composable
fun AdminDetalleReporteScreen(
    reporte: ReporteAdminMock,
    onBackClick: () -> Unit,
    onGuardarGestion: (nuevoEstado: EstadoReporteMock, resumen: String, aplicarPenalidadGrave: Boolean) -> Unit
) {
    val context = LocalContext.current
    var nuevoEstado by remember(reporte) {
        mutableStateOf(
            if (reporte.estado == EstadoReporteMock.PENDIENTE) EstadoReporteMock.RESUELTO else reporte.estado
        )
    }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var resumenResolucion by remember(reporte) {
        mutableStateOf(
            reporte.resolucionResumen.ifBlank {
                "Se verificaron las evidencias y se procedió con sanción preventiva."
            }
        )
    }
    var aplicarPenalidadGrave by remember(reporte) { mutableStateOf(false) }

    val (estadoBg, estadoText) = coloresEstadoReporte(reporte.estado)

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
                            text = reporte.codigo,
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
                            text = reporte.categoria,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryOrange,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(shape = RoundedCornerShape(10.dp), color = estadoBg) {
                            Text(
                                text = reporte.estado.codigoBackend,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = estadoText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Reportante: ${reporte.reportante} → Reportado: ${reporte.reportado}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryDark,
                        lineHeight = 17.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Paseo: ${reporte.codigoPaseo} · ${reporte.fotosAdjuntas} fotos adjuntas",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                    if (reporte.descripcion.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = reporte.descripcion,
                            fontSize = 12.sp,
                            color = Color(0xFF334155),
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
                    reporte.historial.forEach { seg ->
                        Text(
                            text = "• ${seg.fechaHora} — ${seg.detalle}",
                            fontSize = 12.sp,
                            color = Color(0xFF475569),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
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
                            onGuardarGestion(nuevoEstado, resumenResolucion.trim(), aplicarPenalidadGrave)
                            Toast.makeText(
                                context,
                                "Gestión guardada (simulación mock).",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                    ) {
                        Text(
                            text = "Guardar Gestión y Notificar",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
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
