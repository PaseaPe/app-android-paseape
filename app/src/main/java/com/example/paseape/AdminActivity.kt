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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.paseape.ui.theme.PrimaryOrange

class AdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PaseaPETheme {
                AdminScreen(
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
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val authToken = remember(context) { SessionManager.getAuthHeader(context) }

    var drawerAbierto by remember { mutableStateOf(false) }
    var seccionActual by remember { mutableStateOf(AdminSeccionNav.PASEADORES) }
    var reporteSeleccionadoUuid by remember { mutableStateOf<String?>(null) }
    var reportesFiltro by remember { mutableStateOf<Int?>(null) }
    var usuarioSancionesTarget by remember { mutableStateOf<AdminSancionesTarget?>(null) }

    /** Navegación a una sección principal desde el menú o la barra inferior. */
    val navASeccion: (AdminSeccionNav) -> Unit = { nueva ->
        reporteSeleccionadoUuid = null
        usuarioSancionesTarget = null
        seccionActual = nueva
        if (nueva == AdminSeccionNav.PASEADORES) viewModel.selectTab(0)
        if (nueva == AdminSeccionNav.CLIENTES) viewModel.selectTab(1)
        if (nueva == AdminSeccionNav.CATALOGOS) viewModel.cargarCatalogo(authToken)
        if (nueva == AdminSeccionNav.CODIGO) viewModel.cargarCodigoAdmin(authToken)
        if (nueva == AdminSeccionNav.REPORTES) {
            reportesFiltro = null
            viewModel.cargarReportes(authToken)
        }
    }

    LaunchedEffect(authToken) {
        viewModel.cargarDatos(authToken)
    }

    // Historial de sanciones y puntos del usuario seleccionado (HU40).
    val sancionesUuid = usuarioSancionesTarget?.usuarioUuid
    LaunchedEffect(sancionesUuid) {
        sancionesUuid?.let { uuid ->
            viewModel.cargarSanciones(authToken, uuid)
            viewModel.cargarResumenSanciones(authToken, uuid)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(
        enabled = drawerAbierto ||
            usuarioSancionesTarget != null ||
            reporteSeleccionadoUuid != null ||
            seccionActual != AdminSeccionNav.PASEADORES && seccionActual != AdminSeccionNav.CLIENTES
    ) {
        when {
            drawerAbierto -> drawerAbierto = false
            usuarioSancionesTarget != null -> usuarioSancionesTarget = null
            reporteSeleccionadoUuid != null -> reporteSeleccionadoUuid = null
            else -> seccionActual = if (uiState.selectedTab == 0) AdminSeccionNav.PASEADORES else AdminSeccionNav.CLIENTES
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            usuarioSancionesTarget != null -> {
                val target = usuarioSancionesTarget!!
                AdminUsuarioSancionesScreen(
                    nombreUsuario = target.nombre,
                    rolUsuario = target.rol,
                    uiState = uiState,
                    onBackClick = { usuarioSancionesTarget = null },
                    onReintentarCargarSanciones = {
                        viewModel.cargarSanciones(authToken, target.usuarioUuid)
                    },
                    onReintentarResumenSanciones = {
                        viewModel.cargarResumenSanciones(authToken, target.usuarioUuid)
                    },
                    onAplicarSancion = { tipo, horas, motivo, onExito ->
                        viewModel.aplicarSancion(
                            token = authToken,
                            usuarioUuid = target.usuarioUuid,
                            tipoSancion = tipo,
                            duracionHoras = horas,
                            motivo = motivo,
                            onExito = onExito
                        )
                    },
                    onLevantarSancion = { sancionUuid, motivo, onExito ->
                        viewModel.levantarSancion(
                            token = authToken,
                            usuarioUuid = target.usuarioUuid,
                            sancionUuid = sancionUuid,
                            motivo = motivo,
                            onExito = onExito
                        )
                    }
                )
            }

            reporteSeleccionadoUuid != null -> {
                AdminDetalleReporteScreen(
                    reporteUuid = reporteSeleccionadoUuid!!,
                    guardando = uiState.gestionandoReporte,
                    onBackClick = { reporteSeleccionadoUuid = null },
                    onGuardarGestion = { estadoNuevoId, resumen, aplicarPenalidad ->
                        viewModel.gestionarReporte(
                            token = authToken,
                            reporteUuid = reporteSeleccionadoUuid!!,
                            estadoNuevoId = estadoNuevoId,
                            comentarioInterno = resumen,
                            resolucionResumen = resumen,
                            aplicarPenalidadGrave = aplicarPenalidad,
                            onExito = {
                                reportesFiltro = null
                                reporteSeleccionadoUuid = null
                            }
                        )
                    }
                )
            }

            seccionActual == AdminSeccionNav.REPORTES -> {
                AdminBandejaReportesScreen(
                    reportes = uiState.reportes,
                    cargando = uiState.reportesCargando,
                    error = uiState.reportesError,
                    filtroActual = reportesFiltro,
                    onBackClick = {
                        seccionActual = if (uiState.selectedTab == 0) AdminSeccionNav.PASEADORES else AdminSeccionNav.CLIENTES
                    },
                    onMenuClick = { drawerAbierto = true },
                    onReintentar = { viewModel.cargarReportes(authToken, reportesFiltro) },
                    onCargarFiltro = { estadoId ->
                        reportesFiltro = estadoId
                        viewModel.cargarReportes(authToken, estadoId)
                    },
                    onReporteClick = { reporteSeleccionadoUuid = it }
                )
            }

            seccionActual == AdminSeccionNav.CATALOGOS -> {
                AdminCatalogosScreen(
                    uiState = uiState,
                    navSeleccion = AdminSeccionNav.CATALOGOS,
                    onNavSelect = navASeccion,
                    onMenuClick = { drawerAbierto = true },
                    onSeleccionarCatalogo = { catalogo ->
                        viewModel.seleccionarCatalogo(authToken, catalogo)
                    },
                    onRecargar = { viewModel.cargarCatalogo(authToken) },
                    onGuardar = { uuid, request, onExito ->
                        viewModel.guardarCatalogo(
                            token = authToken,
                            tipo = uiState.catalogoTipo,
                            uuid = uuid,
                            request = request,
                            onExito = onExito
                        )
                    },
                    onDesactivar = { uuid, onExito ->
                        viewModel.cambiarEstadoCatalogo(
                            token = authToken,
                            tipo = uiState.catalogoTipo,
                            uuid = uuid,
                            activar = false,
                            onExito = onExito
                        )
                    },
                    onReactivar = { uuid, onExito ->
                        viewModel.cambiarEstadoCatalogo(
                            token = authToken,
                            tipo = uiState.catalogoTipo,
                            uuid = uuid,
                            activar = true,
                            onExito = onExito
                        )
                    },
                    onCargarTiposMascota = {
                        viewModel.cargarTiposMascotaParaRaza(authToken)
                    }
                )
            }

            seccionActual == AdminSeccionNav.CODIGO -> {
                AdminCodigoScreen(
                    uiState = uiState,
                    onBackClick = {
                        seccionActual = if (uiState.selectedTab == 0) AdminSeccionNav.PASEADORES else AdminSeccionNav.CLIENTES
                    },
                    onMenuClick = { drawerAbierto = true },
                    onReintentar = { viewModel.cargarCodigoAdmin(authToken) },
                    onActualizarCodigo = { nuevoCodigo, onExito ->
                        viewModel.actualizarCodigoAdmin(
                            token = authToken,
                            codigo = nuevoCodigo,
                            onExito = onExito
                        )
                    }
                )
            }

            seccionActual == AdminSeccionNav.PERFIL -> {
                Scaffold(
                    containerColor = BackgroundOffWhite,
                    bottomBar = {
                        AdminBottomNav(
                            selected = AdminSeccionNav.PERFIL,
                            onSelect = navASeccion
                        )
                    }
                ) { pv ->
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
                    containerColor = BackgroundOffWhite,
                    bottomBar = {
                        AdminBottomNav(
                            selected = seccionActual,
                            onSelect = navASeccion
                        )
                    }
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
                            Column(modifier = Modifier.weight(1f)) {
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

                            IconButton(onClick = { drawerAbierto = true }) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Abrir menú",
                                    tint = PrimaryDark
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // LISTADO SEGÚN LA SECCIÓN DEL NAVBAR INFERIOR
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
                                    // SECCIÓN PASEADORES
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
                                    // SECCIÓN CLIENTES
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

        // Snackbar global: visible en listados, sanciones y catálogos.
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        if (drawerAbierto) {
            AdminNavDrawerOverlay(
                seccionActiva = seccionActual,
                reportesPendientesCount = uiState.reportesPendientesCount,
                onDismiss = { drawerAbierto = false },
                onSelectSeccion = { nueva ->
                    drawerAbierto = false
                    navASeccion(nueva)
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
                usuarioSancionesTarget = AdminSancionesTarget(
                    nombre = nombre,
                    rol = "Cliente",
                    usuarioUuid = cliente.clienteIdentifier.orEmpty()
                )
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
                usuarioSancionesTarget = AdminSancionesTarget(
                    nombre = nombre,
                    rol = "Paseador",
                    usuarioUuid = paseador.detalleIdentifier.orEmpty()
                )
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

/**
 * Barra de navegación inferior del panel de administrador
 * (Clientes · Paseadores · Catálogos · Perfil), según el Figma de
 * "Catálogos Maestros".
 */
@Composable
fun AdminBottomNav(
    selected: AdminSeccionNav,
    onSelect: (AdminSeccionNav) -> Unit
) {
    Surface(color = Color.White, shadowElevation = 10.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AdminBottomNavItem(
                icon = Icons.Default.Person,
                label = "Clientes",
                selected = selected == AdminSeccionNav.CLIENTES,
                onClick = { onSelect(AdminSeccionNav.CLIENTES) }
            )
            AdminBottomNavItem(
                icon = Icons.Default.Pets,
                label = "Paseadores",
                selected = selected == AdminSeccionNav.PASEADORES,
                onClick = { onSelect(AdminSeccionNav.PASEADORES) }
            )
            AdminBottomNavItem(
                icon = Icons.Default.GridView,
                label = "Catálogos",
                selected = selected == AdminSeccionNav.CATALOGOS,
                onClick = { onSelect(AdminSeccionNav.CATALOGOS) }
            )
            AdminBottomNavItem(
                icon = Icons.Default.AccountCircle,
                label = "Perfil",
                selected = selected == AdminSeccionNav.PERFIL,
                onClick = { onSelect(AdminSeccionNav.PERFIL) }
            )
        }
    }
}

@Composable
private fun AdminBottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) PrimaryOrange else Color(0xFF64748B),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) PrimaryOrange else Color(0xFF64748B)
        )
    }
}
