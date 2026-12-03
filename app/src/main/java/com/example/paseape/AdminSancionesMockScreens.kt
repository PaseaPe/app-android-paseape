package com.example.paseape

import android.widget.Toast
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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange

enum class AdminSeccionNav {
    REPORTES,
    CLIENTES,
    PASEADORES,
    CATALOGOS,
    PERFIL
}

/**
 * OVERLAY_ADM_NavDrawer_Reportes (Mock / Navegación lateral):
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

private data class PenalidadAdminMock(
    val id: Int,
    val descripcion: String,
    val puntos: Int,
    val expira: String
)

/**
 * SCR_S4_06_Admin_UsuarioSanciones (Mock):
 * Vista administrativa de puntos, penalidades y sanciones de un cliente o paseador.
 */
@Composable
fun AdminUsuarioSancionesScreen(
    nombreUsuario: String,
    rolUsuario: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var puntosAcumulados by remember(nombreUsuario) { mutableIntStateOf(5) }
    var sancionActivaTexto by remember(nombreUsuario) {
        mutableStateOf<String?>("Suspensión temporal (24h) · Automática por puntos")
    }
    var sancionFinTexto by remember(nombreUsuario) {
        mutableStateOf<String?>("Fin: 28/11/2026 09:30 (Lima)")
    }
    var penalidades by remember(nombreUsuario) {
        mutableStateOf(
            listOf(
                PenalidadAdminMock(1, "Ausencia en paseo confirmado", 3, "Expira 27/12"),
                PenalidadAdminMock(2, "Cancelación tardía de servicio", 2, "Expira 25/12")
            )
        )
    }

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
            // 1. PUNTOS ACUMULADOS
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
                            text = "$puntosAcumulados pts acumulados",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryOrange
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (sancionActivaTexto != null) Color(0xFFFEF2F2) else Color(0xFFECFDF5)
                        ) {
                            Text(
                                text = if (sancionActivaTexto != null) "SUSPENDIDO" else "ACTIVO",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (sancionActivaTexto != null) Color(0xFFDC2626) else Color(0xFF15803D),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Escalamiento: 4–6 pts (24h) · 7–9 pts (7 días) · ≥10 pts (30 días + revisión)",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            // 2. PENALIDADES RECIENTES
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
                        text = "Penalidades recientes",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDark
                    )
                    if (penalidades.isEmpty()) {
                        Text(
                            text = "Sin penalidades vigentes.",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    } else {
                        penalidades.forEach { pen ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${pen.descripcion} (+${pen.puntos} pts) · ${pen.expira}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFF1F5F9),
                                    modifier = Modifier.clickable {
                                        penalidades = penalidades.filterNot { it.id == pen.id }
                                        puntosAcumulados = (puntosAcumulados - pen.puntos).coerceAtLeast(0)
                                        Toast.makeText(context, "Penalidad anulada (mock).", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Text(
                                        text = "Anular",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryDark,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. SANCIÓN ACTIVA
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
                    if (sancionActivaTexto == null) {
                        Text(
                            text = "Este usuario no tiene sanciones activas actualmente.",
                            fontSize = 12.sp,
                            color = Color(0xFF15803D)
                        )
                    } else {
                        Text(
                            text = sancionActivaTexto.orEmpty(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF334155)
                        )
                        sancionFinTexto?.let { fin ->
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = fin, fontSize = 12.sp, color = Color(0xFF64748B))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { mostrarModalLevantar = true },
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

            // 4. BOTÓN APLICAR SANCIÓN MANUAL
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
            onDismiss = { mostrarModalAplicar = false },
            onConfirmar = { tipo, horas, motivo ->
                sancionActivaTexto = if (tipo == "PERMANENTE") {
                    "Bloqueo permanente · Manual ($motivo)"
                } else {
                    "Suspensión temporal (${horas}h) · Manual ($motivo)"
                }
                sancionFinTexto = if (tipo == "PERMANENTE") null else "Duración aplicada: $horas horas"
                mostrarModalAplicar = false
                Toast.makeText(context, "Sanción aplicada (simulación mock).", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (mostrarModalLevantar) {
        LevantarSancionModal(
            onDismiss = { mostrarModalLevantar = false },
            onConfirmar = {
                sancionActivaTexto = null
                sancionFinTexto = null
                mostrarModalLevantar = false
                Toast.makeText(context, "Sanción levantada (simulación mock).", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

/**
 * MODAL_S4_AplicarSancion (Mock)
 */
@Composable
fun AplicarSancionManualModal(
    onDismiss: () -> Unit,
    onConfirmar: (tipoSancion: String, duracionHoras: String, motivo: String) -> Unit
) {
    var tipo by remember { mutableStateOf("TEMPORAL") }
    var horas by remember { mutableStateOf("72") }
    var motivo by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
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
                        if (tipo == "TEMPORAL" && horasNum <= 0) {
                            errorMsg = "Ingresa una duración en horas mayor a 0."
                        } else if (motivo.trim().length < 5) {
                            errorMsg = "Ingresa el motivo (mínimo 5 caracteres)."
                        } else {
                            onConfirmar(tipo, horas, motivo.trim())
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) {
                    Text("Confirmar Sanción", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * MODAL_S4_LevantarSancion (Mock)
 */
@Composable
fun LevantarSancionModal(
    onDismiss: () -> Unit,
    onConfirmar: (motivo: String) -> Unit
) {
    var motivo by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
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
                        if (motivo.trim().length < 5) {
                            errorMsg = "Ingresa el motivo de levantamiento."
                        } else {
                            onConfirmar(motivo.trim())
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Text("Confirmar Reactivación", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
