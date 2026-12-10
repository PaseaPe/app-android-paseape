package com.example.paseape

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.paseape.data.model.UsuarioSancionDto
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange

enum class AdminSeccionNav {
    REPORTES,
    CLIENTES,
    PASEADORES,
    CATALOGOS,
    CODIGO_ADMIN,
    PERFIL
}

/** Usuario seleccionado en el listado para ver sus sanciones (HU40). */
data class AdminSancionesTarget(
    val nombre: String,
    val rol: String,
    val usuarioUuid: String
)

/** Formatea una fecha ISO (ya en hora Lima desde el backend) para mostrarla. */
internal fun formatearFechaLima(iso: String?): String {
    if (iso.isNullOrBlank()) return "—"
    val fecha = iso.substringBefore("T").replace('-', '/')
    val hora = iso.substringAfter("T", "").take(5)
    return if (hora.isEmpty()) fecha else "$fecha $hora"
}

private fun tipoSancionTexto(sancion: UsuarioSancionDto): String {
    val tipo = when (sancion.tipoSancion) {
        "PERMANENTE" -> "Bloqueo permanente"
        "TEMPORAL" -> "Suspensión temporal"
        else -> "Sanción"
    }
    val origen = sancion.origenSancion?.takeIf { it.isNotBlank() }
    return listOfNotNull(tipo, origen).joinToString(" · ")
}

/**
 * OVERLAY_ADM_NavDrawer_Reportes (Navegación lateral):
 * Menú hamburguesa lateral del Panel de Administrador.
 */
@Composable
fun AdminNavDrawerOverlay(
    seccionActiva: AdminSeccionNav,
    reportesPendientesCount: Int,
    nombreAdmin: String = "Administrador PaseaPe",
    onDismiss: () -> Unit,
    onSelectSeccion: (AdminSeccionNav) -> Unit,
    onCerrarSesion: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onDismiss)
    ) {
        Surface(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(290.dp)
                .clickable(enabled = false) {},
            color = Color.White,
            shadowElevation = 12.dp,
            shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Menú Administrador",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                            Text(
                                text = nombreAdmin,
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar menú",
                                tint = PrimaryDark
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    DrawerItemAdmin(
                        icon = Icons.Default.Flag,
                        titulo = "Reportes",
                        subtitulo = "Incidencias y reclamos",
                        badgeCount = reportesPendientesCount.takeIf { it > 0 },
                        selected = seccionActiva == AdminSeccionNav.REPORTES,
                        onClick = { onSelectSeccion(AdminSeccionNav.REPORTES) }
                    )

                    DrawerItemAdmin(
                        icon = Icons.Default.Person,
                        titulo = "Clientes",
                        subtitulo = "Cuentas y sanciones",
                        selected = seccionActiva == AdminSeccionNav.CLIENTES,
                        onClick = { onSelectSeccion(AdminSeccionNav.CLIENTES) }
                    )

                    DrawerItemAdmin(
                        icon = Icons.Default.Pets,
                        titulo = "Paseadores",
                        subtitulo = "Verificación y perfiles",
                        selected = seccionActiva == AdminSeccionNav.PASEADORES,
                        onClick = { onSelectSeccion(AdminSeccionNav.PASEADORES) }
                    )

                    DrawerItemAdmin(
                        icon = Icons.Default.GridView,
                        titulo = "Catálogos",
                        subtitulo = "Distritos, razas y más",
                        selected = seccionActiva == AdminSeccionNav.CATALOGOS,
                        onClick = { onSelectSeccion(AdminSeccionNav.CATALOGOS) }
                    )

                    DrawerItemAdmin(
                        icon = Icons.Default.Lock,
                        titulo = "Código de acceso",
                        subtitulo = "Registro de administradores",
                        selected = seccionActiva == AdminSeccionNav.CODIGO_ADMIN,
                        onClick = { onSelectSeccion(AdminSeccionNav.CODIGO_ADMIN) }
                    )

                    DrawerItemAdmin(
                        icon = Icons.Default.AccountCircle,
                        titulo = "Mi Perfil",
                        subtitulo = "Datos de administrador",
                        selected = seccionActiva == AdminSeccionNav.PERFIL,
                        onClick = { onSelectSeccion(AdminSeccionNav.PERFIL) }
                    )
                }

                // Footer: Cerrar sesión
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onCerrarSesion),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFF7ED)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar sesión",
                            tint = Color(0xFFC2410C),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Cerrar sesión",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC2410C)
                            )
                            Text(
                                text = "Salir de tu cuenta PaseaPe",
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

@Composable
private fun DrawerItemAdmin(
    icon: ImageVector,
    titulo: String,
    subtitulo: String,
    badgeCount: Int? = null,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Color(0xFFFFF7ED) else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = titulo,
                tint = if (selected) PrimaryOrange else Color(0xFF475569),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (selected) PrimaryOrange else PrimaryDark
                )
                Text(
                    text = subtitulo,
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }
            if (badgeCount != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(PrimaryOrange)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$badgeCount",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * SCR_S4_06_Admin_UsuarioSanciones:
 * Vista administrativa de puntos, penalidades y sanciones de un cliente o paseador.
 *
 * Sanciones (historial, puntos vigentes, penalidades vigentes, aplicar y levantar)
 * usan los endpoints reales de HU40 (`GET /admin/usuarios/{uuid}/sanciones`).
 */
@Composable
fun AdminUsuarioSancionesScreen(
    nombreUsuario: String,
    rolUsuario: String,
    uiState: AdminUiState,
    onBackClick: () -> Unit,
    onReintentarCargarSanciones: () -> Unit,
    onAplicarSancion: (
        tipoSancion: String,
        duracionHoras: Int?,
        motivo: String,
        onExito: () -> Unit
    ) -> Unit,
    onLevantarSancion: (
        sancionUuid: String,
        motivo: String,
        onExito: () -> Unit
    ) -> Unit
) {
    val detalle = uiState.sancionesDetalle
    val puntosAcumulados = detalle?.puntosVigentes ?: 0
    val penalidades = detalle?.penalidadesVigentes.orEmpty()

    val sanciones = uiState.sanciones
    val sancionActiva = detalle?.sancionActiva ?: sanciones.firstOrNull { it.activa == true }
    val haySancionActiva = detalle?.tieneSancionActiva == true || sancionActiva != null
    val estadoCuenta = detalle?.estadoCuenta?.takeIf { it.isNotBlank() }
        ?: if (haySancionActiva) "SUSPENDIDO" else "ACTIVO"
    val cuentaRestringida = haySancionActiva ||
        estadoCuenta.equals("SUSPENDIDO", ignoreCase = true) ||
        estadoCuenta.equals("BLOQUEADO", ignoreCase = true)
    val u24 = detalle?.umbralSuspension24h ?: 4
    val u7d = detalle?.umbralSuspension7d ?: 7
    val u30d = detalle?.umbralSuspension30d ?: 10

    var mostrarModalAplicar by remember { mutableStateOf(false) }
    var mostrarModalLevantar by remember { mutableStateOf(false) }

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
                            text = "Sanciones y Penalidades",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        Text(
                            text = "$nombreUsuario · $rolUsuario",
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
            // 1. PUNTOS VIGENTES (GET /admin/usuarios/{uuid}/sanciones)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    when {
                        uiState.sancionesCargando -> Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Cargando puntos…",
                                fontSize = 14.sp,
                                color = Color(0xFF64748B)
                            )
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = PrimaryOrange,
                                strokeWidth = 2.dp
                            )
                        }

                        uiState.sancionesError != null -> Column {
                            Text(
                                text = "No se pudieron cargar los puntos.",
                                fontSize = 13.sp,
                                color = Color(0xFFDC2626)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onReintentarCargarSanciones,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Reintentar",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryDark
                                )
                            }
                        }

                        else -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$puntosAcumulados pts acumulados",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PrimaryOrange
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (cuentaRestringida) Color(0xFFFEF2F2) else Color(0xFFECFDF5)
                                ) {
                                    Text(
                                        text = estadoCuenta,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (cuentaRestringida) Color(0xFFDC2626) else Color(0xFF15803D),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Escalamiento: $u24–${u7d - 1} pts (24h) · $u7d–${u30d - 1} pts (7 días) · ≥$u30d pts (30 días + revisión)",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
            }

            // 2. PENALIDADES VIGENTES (GET /admin/usuarios/{uuid}/sanciones)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Penalidades vigentes",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDark
                    )
                    when {
                        uiState.sancionesCargando -> Text(
                            text = "Cargando penalidades…",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )

                        uiState.sancionesError != null -> Text(
                            text = "No se pudieron cargar las penalidades.",
                            fontSize = 12.sp,
                            color = Color(0xFFDC2626)
                        )

                        penalidades.isEmpty() -> Text(
                            text = "Sin penalidades vigentes.",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )

                        else -> penalidades.forEach { pen ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pen.descripcionPenalidad?.takeIf { it.isNotBlank() }
                                            ?: pen.codigoPenalidad
                                            ?: "Penalidad",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF334155)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "+${pen.puntosAplicados ?: 0} pts",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryOrange
                                    )
                                    pen.fechaExpiracionPuntos?.takeIf { it.isNotBlank() }?.let { fin ->
                                        Text(
                                            text = "Expira: ${formatearFechaLima(fin)} (Lima)",
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                    pen.codigoReserva?.takeIf { it.isNotBlank() }?.let { reserva ->
                                        Text(
                                            text = "Reserva: $reserva",
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. SANCIÓN ACTIVA (endpoint real HU40)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Sanción Activa",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    when {
                        uiState.sancionesCargando -> Text(
                            text = "Cargando sanciones…",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )

                        uiState.sancionesError != null -> Text(
                            text = "No se pudo cargar la información de sanciones.",
                            fontSize = 12.sp,
                            color = Color(0xFFDC2626)
                        )

                        sancionActiva == null -> Text(
                            text = "Este usuario no tiene sanciones activas actualmente.",
                            fontSize = 12.sp,
                            color = Color(0xFF15803D)
                        )

                        else -> {
                            Text(
                                text = tipoSancionTexto(sancionActiva),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF334155)
                            )
                            sancionActiva.motivo?.takeIf { it.isNotBlank() }?.let { motivo ->
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = motivo, fontSize = 12.sp, color = Color(0xFF64748B))
                            }
                            sancionActiva.fechaFin?.let { fin ->
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Fin: ${formatearFechaLima(fin)} (Lima)",
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { mostrarModalLevantar = true },
                                enabled = !uiState.levantandoSancion,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFF16A34A))
                            ) {
                                Text(
                                    text = "Levantar Sanción Anticipadamente",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF16A34A)
                                )
                            }
                        }
                    }
                }
            }

            // 4. HISTORIAL DE SANCIONES (endpoint real HU40)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Historial de sanciones",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDark
                    )
                    when {
                        uiState.sancionesCargando -> Text(
                            text = "Cargando historial…",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )

                        uiState.sancionesError != null -> Column {
                            Text(
                                text = uiState.sancionesError.orEmpty(),
                                fontSize = 12.sp,
                                color = Color(0xFFDC2626)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onReintentarCargarSanciones,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Reintentar",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryDark
                                )
                            }
                        }

                        sanciones.isEmpty() -> Text(
                            text = "Sin sanciones registradas.",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )

                        else -> sanciones.forEachIndexed { index, sancion ->
                            if (index > 0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color(0xFFE2E8F0))
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tipoSancionTexto(sancion),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF334155),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val activa = sancion.activa == true
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (activa) Color(0xFFFEF2F2) else Color(0xFFECFDF5)
                                    ) {
                                        Text(
                                            text = if (activa) "ACTIVA" else "LEVANTADA",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (activa) Color(0xFFDC2626) else Color(0xFF15803D),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                sancion.motivo?.takeIf { it.isNotBlank() }?.let { motivo ->
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = motivo,
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Inicio: ${formatearFechaLima(sancion.fechaInicio)}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF94A3B8)
                                )
                                sancion.fechaFin?.let { fin ->
                                    Text(
                                        text = "Fin: ${formatearFechaLima(fin)}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                                if (sancion.activa != true) {
                                    sancion.levantadaEl?.let { levantada ->
                                        Text(
                                            text = "Levantada: ${formatearFechaLima(levantada)}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                    sancion.motivoLevantamiento?.takeIf { it.isNotBlank() }?.let { motivoLev ->
                                        Text(
                                            text = "Levantamiento: $motivoLev",
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. BOTÓN APLICAR SANCIÓN MANUAL
            Button(
                onClick = { mostrarModalAplicar = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
            ) {
                Text(
                    text = "Aplicar Sanción Manual",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }

    if (mostrarModalAplicar) {
        AplicarSancionManualModal(
            isEnviando = uiState.aplicandoSancion,
            onDismiss = { if (!uiState.aplicandoSancion) mostrarModalAplicar = false },
            onConfirmar = { tipo, horas, motivo ->
                onAplicarSancion(tipo, horas.toIntOrNull(), motivo) {
                    mostrarModalAplicar = false
                }
            }
        )
    }

    if (mostrarModalLevantar) {
        LevantarSancionModal(
            isEnviando = uiState.levantandoSancion,
            onDismiss = { if (!uiState.levantandoSancion) mostrarModalLevantar = false },
            onConfirmar = { motivo ->
                onLevantarSancion(sancionActiva?.uuid.orEmpty(), motivo) {
                    mostrarModalLevantar = false
                }
            }
        )
    }
}

/**
 * MODAL_S4_AplicarSancion.
 * Valida como `SancionValidator`: TEMPORAL exige 1–8760 horas y el motivo
 * 10–1000 caracteres.
 */
@Composable
fun AplicarSancionManualModal(
    isEnviando: Boolean = false,
    onDismiss: () -> Unit,
    onConfirmar: (tipoSancion: String, duracionHoras: String, motivo: String) -> Unit
) {
    var tipo by remember { mutableStateOf("TEMPORAL") }
    var horas by remember { mutableStateOf("72") }
    var motivo by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = { if (!isEnviando) onDismiss() }) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Aplicar Sanción Manual",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (tipo == "TEMPORAL") PrimaryOrange else Color(0xFFF1F5F9),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { tipo = "TEMPORAL" }
                    ) {
                        Text(
                            text = "Temporal (Suspensión)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (tipo == "TEMPORAL") Color.White else PrimaryDark,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (tipo == "PERMANENTE") PrimaryOrange else Color(0xFFF1F5F9),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { tipo = "PERMANENTE" }
                    ) {
                        Text(
                            text = "Permanente (Bloqueo)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (tipo == "PERMANENTE") Color.White else PrimaryDark,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)
                        )
                    }
                }

                if (tipo == "TEMPORAL") {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Duración en horas (solo TEMPORAL) *",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = horas,
                        onValueChange = {
                            horas = it.filter { c -> c.isDigit() }
                            errorMsg = null
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Motivo obligatorio *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = motivo,
                    onValueChange = {
                        motivo = it
                        errorMsg = null
                    },
                    placeholder = { Text("Ej. Reincidencia en cancelaciones injustificadas.", fontSize = 12.sp) },
                    minLines = 3,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                errorMsg?.let { msg ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = msg, fontSize = 12.sp, color = Color(0xFFDC2626))
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        val horasNum = horas.toIntOrNull() ?: 0
                        when {
                            tipo == "TEMPORAL" && (horasNum < 1 || horasNum > 8760) ->
                                errorMsg = "La duración debe estar entre 1 y 8760 horas."

                            motivo.trim().length < 10 ->
                                errorMsg = "Ingresa el motivo (mínimo 10 caracteres)."

                            motivo.trim().length > 1000 ->
                                errorMsg = "El motivo no debe superar los 1000 caracteres."

                            else -> onConfirmar(tipo, horas, motivo.trim())
                        }
                    },
                    enabled = !isEnviando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) {
                    if (isEnviando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Aplicando…", color = Color.White, fontWeight = FontWeight.Bold)
                    } else {
                        Text("Confirmar Sanción", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * MODAL_S4_LevantarSancion.
 * Valida como `SancionValidator`: el motivo de levantamiento exige 5–255
 * caracteres.
 */
@Composable
fun LevantarSancionModal(
    isEnviando: Boolean = false,
    onDismiss: () -> Unit,
    onConfirmar: (motivo: String) -> Unit
) {
    var motivo by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = { if (!isEnviando) onDismiss() }) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Levantar Sanción",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Se reactivará la cuenta del usuario si no tiene otras sanciones activas.",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Motivo de levantamiento *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = motivo,
                    onValueChange = {
                        motivo = it
                        errorMsg = null
                    },
                    placeholder = { Text("Ej. Descargo aceptado tras revisión de evidencias.", fontSize = 12.sp) },
                    minLines = 3,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                errorMsg?.let { msg ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = msg, fontSize = 12.sp, color = Color(0xFFDC2626))
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        when {
                            motivo.trim().length < 5 ->
                                errorMsg = "Ingresa el motivo de levantamiento (mínimo 5 caracteres)."

                            motivo.trim().length > 255 ->
                                errorMsg = "El motivo no debe superar los 255 caracteres."

                            else -> onConfirmar(motivo.trim())
                        }
                    },
                    enabled = !isEnviando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    if (isEnviando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Levantando…", color = Color.White, fontWeight = FontWeight.Bold)
                    } else {
                        Text("Confirmar Reactivación", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
