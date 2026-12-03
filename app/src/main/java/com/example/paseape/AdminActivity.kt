package com.example.paseape

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paseape.data.SessionManager
import com.example.paseape.data.model.ClienteAdminDto
import com.example.paseape.data.model.PaseadorAdminDto
import com.example.paseape.ui.components.descargarDocumento
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PaseaPETheme
import com.example.paseape.ui.theme.PrimaryDark

class AdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PaseaPETheme {
                AdminScreen(
                    onBack = { finish() },
                    onLogout = {
                        // Limpia ambos archivos de preferencias (paseape_prefs y PaseaPePrefs)
                        SessionManager.clear(this)

                        // Redirige al Login limpiando el historial de pantallas
                        val intent = Intent(this, LoginActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun AdminScreen(
    viewModel: AdminViewModel = remember { AdminViewModel() },
    onBack: () -> Unit,
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val authToken = remember(context) { SessionManager.getAuthHeader(context) }

    var drawerAbierto by remember { mutableStateOf(false) }
    var seccionActual by remember { mutableStateOf(AdminSeccionNav.PASEADORES) }
    var reportesMock by remember { mutableStateOf(crearReportesMockIniciales()) }
    var reporteSeleccionado by remember { mutableStateOf<ReporteAdminMock?>(null) }
    var usuarioSancionesTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    val tabs = listOf("Paseadores", "Clientes")
    val pendientesCount = remember(reportesMock) {
        reportesMock.count { it.estado == EstadoReporteMock.PENDIENTE }
    }

    LaunchedEffect(authToken) {
        viewModel.cargarDatos(authToken)
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(
        enabled = drawerAbierto ||
            usuarioSancionesTarget != null ||
            reporteSeleccionado != null ||
            seccionActual != AdminSeccionNav.PASEADORES && seccionActual != AdminSeccionNav.CLIENTES
    ) {
        when {
            drawerAbierto -> drawerAbierto = false
            usuarioSancionesTarget != null -> usuarioSancionesTarget = null
            reporteSeleccionado != null -> reporteSeleccionado = null
            else -> seccionActual = if (uiState.selectedTab == 0) AdminSeccionNav.PASEADORES else AdminSeccionNav.CLIENTES
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            usuarioSancionesTarget != null -> {
                val (nombre, rol) = usuarioSancionesTarget!!
                AdminUsuarioSancionesScreen(
                    nombreUsuario = nombre,
                    rolUsuario = rol,
                    onBackClick = { usuarioSancionesTarget = null }
                )
            }

            reporteSeleccionado != null -> {
                AdminDetalleReporteScreen(
                    reporte = reporteSeleccionado!!,
                    onBackClick = { reporteSeleccionado = null },
                    onGuardarGestion = { nuevoEstado, resumen, aplicarPenalidad ->
                        val actual = reporteSeleccionado!!
                        val notaPenalidad = if (aplicarPenalidad) " (+5 pts penalidad grave)" else ""
                        val nuevoHito = SeguimientoReporteMock(
                            fechaHora = "Ahora",
                            detalle = "Actualizado a ${nuevoEstado.etiqueta}$notaPenalidad"
                        )
                        val actualizado = actual.copy(
                            estado = nuevoEstado,
                            resolucionResumen = resumen,
                            historial = actual.historial + nuevoHito
                        )
                        reportesMock = reportesMock.map {
                            if (it.codigo == actual.codigo) actualizado else it
                        }
                        reporteSeleccionado = null
                    }
                )
            }

            seccionActual == AdminSeccionNav.REPORTES -> {
                AdminBandejaReportesScreen(
                    reportes = reportesMock,
                    onBackClick = {
                        seccionActual = if (uiState.selectedTab == 0) AdminSeccionNav.PASEADORES else AdminSeccionNav.CLIENTES
                    },
                    onMenuClick = { drawerAbierto = true },
                    onReporteClick = { reporteSeleccionado = it }
                )
            }

            seccionActual == AdminSeccionNav.CATALOGOS -> {
                Scaffold(containerColor = BackgroundOffWhite) { pv ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(pv)
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Catálogos Maestros",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                            IconButton(onClick = { drawerAbierto = true }) {
                                Icon(imageVector = Icons.Default.Menu, contentDescription = "Menú", tint = PrimaryDark)
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Módulo de Catálogos",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryDark
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Esta sección se integra con el mantenedor de catálogos del Sprint 4.",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }

            seccionActual == AdminSeccionNav.PERFIL -> {
                Scaffold(containerColor = BackgroundOffWhite) { pv ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(pv)
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Mi Perfil",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                            IconButton(onClick = { drawerAbierto = true }) {
                                Icon(imageVector = Icons.Default.Menu, contentDescription = "Menú", tint = PrimaryDark)
                            }
                        }
                        Spacer(modifier = Modifier.height(48.dp))
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(Color(0xFFFFF7ED)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(64.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Administrador PaseaPe",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        Text(
                            text = "Gestión de reportes, usuarios y sanciones",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(28.dp))
                        Button(
                            onClick = onLogout,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(46.dp)
                        ) {
                            Text("Cerrar sesión", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            else -> {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    containerColor = BackgroundOffWhite
                ) { paddingValues ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        // ENCABEZADO CON ÍCONO HAMBURGUESA (OVERLAY_ADM_NavDrawer_Reportes)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onBack) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Regresar",
                                        tint = PrimaryDark
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Panel de Administrador",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryDark
                                    )
                                    Text(
                                        text = "Gestión de usuarios y validaciones",
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                }
                            }

                            IconButton(onClick = { drawerAbierto = true }) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Abrir menú",
                                    tint = PrimaryDark
                                )
                            }
                        }

                        // PESTAÑAS (TABS)
                        PrimaryTabRow(
                            selectedTabIndex = uiState.selectedTab,
                            containerColor = Color.White,
                            contentColor = PrimaryDark
                        ) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = uiState.selectedTab == index,
                                    onClick = {
                                        viewModel.selectTab(index)
                                        seccionActual = if (index == 0) AdminSeccionNav.PASEADORES else AdminSeccionNav.CLIENTES
                                    },
                                    text = {
                                        Text(
                                            text = title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // LISTADOS SEGÚN PESTAÑA
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(color = PrimaryDark)
                            } else {
                                if (uiState.selectedTab == 0) {
                                    // TAB PASEADORES
                                    if (uiState.paseadores.isEmpty()) {
                                        Text("No hay paseadores registrados", color = Color.Gray)
                                    } else {
                                        LazyColumn(
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            items(uiState.paseadores) { paseador ->
                                                AdminPaseadorCardReal(
                                                    paseador = paseador,
                                                    tieneAntecedentes = paseador.detalleIdentifier?.let {
                                                        uiState.antecedentesPorUsuario[it]
                                                    },
                                                    cargandoAntecedentes = uiState.cargandoAntecedentes,
                                                    onClick = { viewModel.openPaseadorDialog(paseador) }
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    // TAB CLIENTES
                                    if (uiState.clientes.isEmpty()) {
                                        Text("No hay clientes registrados", color = Color.Gray)
                                    } else {
                                        LazyColumn(
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            items(uiState.clientes) { cliente ->
                                                AdminClienteCardReal(
                                                    cliente = cliente,
                                                    onClick = { viewModel.openClienteDialog(cliente) }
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
        }

        if (drawerAbierto) {
            AdminNavDrawerOverlay(
                seccionActiva = seccionActual,
                reportesPendientesCount = pendientesCount,
                onDismiss = { drawerAbierto = false },
                onSelectSeccion = { nueva ->
                    drawerAbierto = false
                    reporteSeleccionado = null
                    usuarioSancionesTarget = null
                    seccionActual = nueva
                    if (nueva == AdminSeccionNav.PASEADORES) viewModel.selectTab(0)
                    if (nueva == AdminSeccionNav.CLIENTES) viewModel.selectTab(1)
                },
                onCerrarSesion = {
                    drawerAbierto = false
                    onLogout()
                }
            )
        }
    }

    // DIÁLOGO DE ACTUALIZACIÓN DE ESTADO DE CLIENTE
    uiState.selectedClienteForDialog?.let { cliente ->
        ActualizarEstadoClienteDialog(
            cliente = cliente,
            isUpdating = uiState.isUpdating,
            onDismiss = { viewModel.closeClienteDialog() },
            onConfirm = { nuevoEstado ->
                val uuid = cliente.clienteIdentifier ?: ""
                viewModel.actualizarEstadoCliente(
                    token = authToken,
                    clienteUuid = uuid,
                    nuevoEstado = nuevoEstado
                )
            },
            onVerSancionesClick = {
                val nombre = "${cliente.nombres} ${cliente.apellidos}".trim().ifBlank { "Cliente" }
                viewModel.closeClienteDialog()
                usuarioSancionesTarget = nombre to "Cliente"
            }
        )
    }

    // DIÁLOGO DE ACTUALIZACIÓN DE VERIFICACIÓN DE PASEADOR
    uiState.selectedPaseadorForDialog?.let { paseador ->
        // El listado de admin no incluye los documentos: se piden al abrir el diálogo.
        LaunchedEffect(paseador.detalleIdentifier) {
            paseador.detalleIdentifier?.let { uuid ->
                viewModel.cargarDocumentosPaseador(token = authToken, usuarioUuid = uuid)
            }
        }

        ActualizarVerificacionPaseadorDialog(
            paseador = paseador,
            documentos = uiState.documentosPaseador,
            cargandoDocumentos = uiState.cargandoDocumentos,
            documentosError = uiState.documentosError,
            isUpdating = uiState.isUpdating,
            onDismiss = { viewModel.closePaseadorDialog() },
            onConfirm = { nuevoEstado ->
                val uuid = paseador.paseadorIdentifier ?: ""
                viewModel.actualizarVerificacionPaseador(
                    token = authToken,
                    paseadorUuid = uuid,
                    nuevoEstado = nuevoEstado
                )
            },
            onDescargarDocumento = { documento ->
                documento.uuid?.let { documentUuid ->
                    viewModel.obtenerUrlDescarga(
                        token = authToken,
                        documentUuid = documentUuid
                    ) { url ->
                        context.descargarDocumento(
                            url = url,
                            nombreArchivo = documento.nombreOriginal
                        )
                    }
                }
            },
            onVerSancionesClick = {
                val nombre = "${paseador.nombres} ${paseador.apellidos}".trim().ifBlank { "Paseador" }
                viewModel.closePaseadorDialog()
                usuarioSancionesTarget = nombre to "Paseador"
            }
        )
    }
}

@Composable
fun AdminPaseadorCardReal(
    paseador: PaseadorAdminDto,
    tieneAntecedentes: Boolean? = null,
    cargandoAntecedentes: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${paseador.nombres} ${paseador.apellidos}".trim(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Text(
                    text = "Distrito: ${paseador.distrito}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = paseador.correo ?: "Sin correo",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val tarifa = paseador.tarifaHoraPen?.let {
                        String.format(java.util.Locale.US, "S/ %.2f/h", it)
                    }
                    if (tarifa != null) {
                        Text(
                            text = tarifa,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryDark
                        )
                    }
                    Text(
                        text = "${paseador.paseosCompletados ?: 0} paseos",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                    Text(
                        text = String.format(
                            java.util.Locale.US,
                            "%.1f ⭐",
                            paseador.calificacionPromedio ?: 0.0
                        ),
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                // Los documentos reales llegan en segundo plano (`digital_documents`).
                // La URL legada es solo respaldo y, mientras no haya dato, no se
                // afirma que falten antecedentes.
                val urlLegada = paseador.antecedentesPolicialesUrl?.takeIf { it.isNotBlank() }
                val estadoAntecedentes = when {
                    tieneAntecedentes == true -> true
                    // Un certificado legado también cuenta como antecedente adjunto.
                    urlLegada != null -> true
                    tieneAntecedentes == false -> false
                    else -> null
                }
                val (textoAntecedentes, colorAntecedentes) = when {
                    estadoAntecedentes == true ->
                        "✔ Antecedentes adjuntos" to Color(0xFF16A34A)
                    estadoAntecedentes == false ->
                        "⚠ Sin antecedentes adjuntos" to Color(0xFFD97706)
                    cargandoAntecedentes ->
                        "… Verificando antecedentes" to Color(0xFF64748B)
                    else ->
                        "— Antecedentes sin verificar" to Color(0xFF64748B)
                }
                Text(
                    text = textoAntecedentes,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorAntecedentes
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Toca para cambiar verificación",
                    fontSize = 10.sp,
                    color = Color.LightGray
                )
            }

            val estado = paseador.estadoVerificacion
            val (badgeBg, badgeText) = when (estado) {
                "APROBADO" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
                "EN_REVISION" -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
                "PENDIENTE" -> Color(0xFFFFF3E0) to Color(0xFFE65100)
                "OBSERVADO" -> Color(0xFFFFFDE7) to Color(0xFFF57F17)
                "RECHAZADO" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
                else -> Color(0xFFF1F5F9) to Color(0xFF475569)
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = badgeBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isAprobado = estado == "APROBADO"
                    Icon(
                        imageVector = if (isAprobado) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = "Estado",
                        tint = badgeText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = estado,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeText
                    )
                }
            }
        }
    }
}

@Composable
fun AdminClienteCardReal(
    cliente: ClienteAdminDto,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${cliente.nombres} ${cliente.apellidos}".trim(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Text(
                    text = cliente.correo ?: "Sin correo",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Toca para cambiar estado",
                    fontSize = 10.sp,
                    color = Color.LightGray
                )
            }

            val estadoUser = cliente.estadoUsuario
            val (badgeBg, badgeText) = when (estadoUser) {
                "ACTIVO" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
                "INACTIVO" -> Color(0xFFEEEEEE) to Color(0xFF757575)
                "PENDIENTE_ACTIVACION" -> Color(0xFFFFF3E0) to Color(0xFFE65100)
                "SUSPENDIDO" -> Color(0xFFFCE4EC) to Color(0xFFC2185B)
                "BLOQUEADO" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
                else -> Color(0xFFF1F5F9) to Color(0xFF475569)
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = badgeBg
            ) {
                Text(
                    text = estadoUser,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeText
                )
            }
        }
    }
}
