package com.example.paseape

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paseape.data.SessionManager
import com.example.paseape.data.model.EstadoSancionesCuentaResDto
import com.example.paseape.data.model.SolicitudPaseoResDto
import com.example.paseape.data.network.RetrofitClient
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

/** Zona en la que se cuentan los "paseos de hoy" del inicio (fechas ya llegan en Lima). */
private val ZONA_INICIO = ZoneId.of("America/Lima")

@Composable
fun WalkerDashboardScreen(
    token: String,
    usuarioUuid: String,
    viewModel: WalkerProfileViewModel,
    disponibilidadViewModel: DisponibilidadViewModel,
    paseosViewModel: BandejaPaseadorViewModel,
    onNotificacionesClick: () -> Unit,
    onVerReputacionClick: () -> Unit = {},
    onLogoutClick: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val uiState by viewModel.uiState.collectAsState()
    val distritos by viewModel.distritos.collectAsState()
    val isOperationLoading by viewModel.isOperationLoading.collectAsState()
    val isDocumentLoading by viewModel.isDocumentLoading.collectAsState()
    val uploadProgress by viewModel.uploadProgress.collectAsState()
    val documentError by viewModel.documentError.collectAsState()
    val isFotoLoading by viewModel.isFotoLoading.collectAsState()
    val fotoProgress by viewModel.fotoProgress.collectAsState()
    val fotoError by viewModel.fotoError.collectAsState()

    // Insignia numérica de notificaciones no leídas (misma fuente que el dashboard del cliente)
    val unreadCount by NotificacionesViewModel.unreadCount.collectAsState()

    LaunchedEffect(Unit) {
        while (true) {
            NotificacionesViewModel.sincronizarContadorRemoto(
                context = context,
                authHeader = SessionManager.getAuthHeader(context),
                userUuid = SessionManager.getUserUuid(context)
            )
            delay(15_000L)
        }
    }

    // Escuchar mensajes para el Snackbar
    LaunchedEffect(Unit) {
        viewModel.userMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Cargar perfil al iniciar
    LaunchedEffect(usuarioUuid) {
        viewModel.cargarPerfil(token = token, usuarioUuid = usuarioUuid)
    }

    // Overlays del menú hamburguesa: estado de la cuenta y mis reportes
    // (mismo patrón que el dashboard del dueño).
    var mostrarEstadoCuenta by remember { mutableStateOf(false) }
    var estadoSancionesUiState by remember {
        mutableStateOf<EstadoSancionesUiState>(EstadoSancionesUiState.Loading)
    }
    var vistaSuspendidaData by remember { mutableStateOf<EstadoSancionesCuentaResDto?>(null) }
    var mostrarVistaSuspendida by remember { mutableStateOf(false) }
    var mostrarMisReportes by remember { mutableStateOf(false) }

    val authHeader = remember(token) {
        if (token.startsWith("Bearer ")) token else "Bearer $token"
    }
    val coroutineScope = rememberCoroutineScope()

    fun cargarEstadoSanciones() {
        if (authHeader.isBlank()) {
            estadoSancionesUiState =
                EstadoSancionesUiState.Error("Tu sesión expiró. Inicia sesión nuevamente.")
            return
        }
        estadoSancionesUiState = EstadoSancionesUiState.Loading
        coroutineScope.launch(Dispatchers.IO) {
            try {
                val res = RetrofitClient.apiService.obtenerMiEstadoSanciones(authHeader)
                val data = res.body()?.response
                withContext(Dispatchers.Main) {
                    estadoSancionesUiState = if (res.isSuccessful && data != null) {
                        EstadoSancionesUiState.Success(data)
                    } else {
                        EstadoSancionesUiState.Error(
                            "No pudimos obtener el estado de tu cuenta (${res.code()})."
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    estadoSancionesUiState = EstadoSancionesUiState.Error(
                        "Sin conexión al servidor. Inténtalo nuevamente."
                    )
                }
            }
        }
    }

    if (mostrarVistaSuspendida || mostrarEstadoCuenta || mostrarMisReportes) {
        BackHandler(
            enabled = mostrarVistaSuspendida || mostrarEstadoCuenta || mostrarMisReportes
        ) {
            when {
                mostrarVistaSuspendida -> mostrarVistaSuspendida = false
                mostrarEstadoCuenta -> mostrarEstadoCuenta = false
                mostrarMisReportes -> mostrarMisReportes = false
            }
        }

        when {
            mostrarVistaSuspendida -> CuentaSuspendidaScreen(
                data = vistaSuspendidaData,
                onCerrarSesionClick = onLogoutClick,
                onVolverClick = { mostrarVistaSuspendida = false }
            )

            mostrarEstadoCuenta -> EstadoCuentaSancionesScreen(
                uiState = estadoSancionesUiState,
                onBackClick = { mostrarEstadoCuenta = false },
                onRetry = { cargarEstadoSanciones() },
                onVerVistaSuspendida = { data ->
                    vistaSuspendidaData = data
                    mostrarVistaSuspendida = true
                }
            )

            else -> MisReportesScreen(
                authHeader = authHeader,
                onBackClick = { mostrarMisReportes = false }
            )
        }
        return
    }

    // El perfil cambia en el backend durante el paseo (paseos completados,
    // calificación), así que se vuelve a consumir cada vez que se abre su pestaña.
    LaunchedEffect(selectedTab) {
        if (selectedTab == 3) {
            viewModel.refrescarPerfil(token = token, usuarioUuid = usuarioUuid)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Inicio"
                        )
                    },
                    label = { Text("Inicio", fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryDark,
                        selectedTextColor = PrimaryDark,
                        indicatorColor = PrimaryDark.copy(alpha = 0.12f),
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B)
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = "Paseos"
                        )
                    },
                    label = { Text("Paseos", fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryDark,
                        selectedTextColor = PrimaryDark,
                        indicatorColor = PrimaryDark.copy(alpha = 0.12f),
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B)
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Horario"
                        )
                    },
                    label = { Text("Horario", fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryDark,
                        selectedTextColor = PrimaryDark,
                        indicatorColor = PrimaryDark.copy(alpha = 0.12f),
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B)
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Perfil"
                        )
                    },
                    label = { Text("Perfil", fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryDark,
                        selectedTextColor = PrimaryDark,
                        indicatorColor = PrimaryDark.copy(alpha = 0.12f),
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B)
                    )
                )
            }
        },
        containerColor = BackgroundOffWhite
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> WalkerHomeContent(
                    uiState = uiState,
                    token = token,
                    unreadCount = unreadCount,
                    onNotificacionesClick = onNotificacionesClick,
                    onPerfilClick = { selectedTab = 3 },
                    onVerBandeja = { selectedTab = 1 },
                    onEstadoCuentaClick = {
                        cargarEstadoSanciones()
                        mostrarEstadoCuenta = true
                    },
                    onMisReportesClick = { mostrarMisReportes = true },
                    onLogoutClick = onLogoutClick
                )
                1 -> BandejaPaseadorScreen(
                    token = token,
                    viewModel = paseosViewModel
                )
                2 -> DisponibilidadScreen(
                    token = token,
                    viewModel = disponibilidadViewModel
                )
                3 -> WalkerProfileScreen(
                    uiState = uiState,
                    distritos = distritos,
                    isOperationLoading = isOperationLoading,
                    isDocumentLoading = isDocumentLoading,
                    uploadProgress = uploadProgress,
                    documentError = documentError,
                    isFotoLoading = isFotoLoading,
                    fotoProgress = fotoProgress,
                    fotoError = fotoError,
                    onRetry = { viewModel.cargarPerfil(token = token, usuarioUuid = usuarioUuid) },
                    onActualizarPerfil = { req, archivos, onSuccess ->
                        viewModel.actualizarPerfil(
                            token = token,
                            usuarioUuid = usuarioUuid,
                            req = req,
                            archivosPendientes = archivos,
                            resolver = context.contentResolver,
                            onSuccess = onSuccess
                        )
                    },
                    onCambiarFoto = { foto, onSuccess ->
                        viewModel.subirFotoPerfil(
                            token = token,
                            usuarioUuid = usuarioUuid,
                            foto = foto,
                            resolver = context.contentResolver,
                            onSuccess = onSuccess
                        )
                    },
                    onActualizarCobertura = { distritoId, onSuccess ->
                        viewModel.actualizarCobertura(
                            token = token,
                            usuarioUuid = usuarioUuid,
                            distritoId = distritoId,
                            onSuccess = onSuccess
                        )
                    },
                    onEliminarDocumento = { documentUuid, onSuccess ->
                        viewModel.eliminarDocumento(
                            token = token,
                            usuarioUuid = usuarioUuid,
                            documentUuid = documentUuid,
                            onSuccess = onSuccess
                        )
                    },
                    onVerReputacion = onVerReputacionClick,
                    onObtenerUrlDescarga = { documentUuid, onUrl ->
                        viewModel.obtenerUrlDescarga(
                            token = token,
                            documentUuid = documentUuid,
                            onUrl = onUrl
                        )
                    },
                    onLimpiarErrorDocumentos = { viewModel.limpiarErrorDocumentos() },
                    onLogoutClick = onLogoutClick
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalkerHomeContent(
    uiState: WalkerProfileUiState,
    token: String = "",
    onLogoutClick: () -> Unit,
    unreadCount: Int = 0,
    onNotificacionesClick: () -> Unit = {},
    onPerfilClick: () -> Unit = {},
    onVerBandeja: () -> Unit = {},
    onEstadoCuentaClick: () -> Unit = {},
    onMisReportesClick: () -> Unit = {}
) {
    var disponible by remember { mutableStateOf(true) }
    var menuAbierto by remember { mutableStateOf(false) }

    // --- Inicio con datos reales del backend ---
    // Dos bloques independientes: el rating no debe romperse si falla la bandeja.
    val authHeaderInicio = remember(token) {
        if (token.startsWith("Bearer ")) token else "Bearer $token"
    }
    val scopeInicio = rememberCoroutineScope()

    var cargandoCalif by remember { mutableStateOf(true) }
    var errorCalif by remember { mutableStateOf<String?>(null) }
    var ratingPromedio by remember { mutableStateOf<Double?>(null) }
    var ratingTotal by remember { mutableStateOf(0) }

    var cargandoBandeja by remember { mutableStateOf(true) }
    var errorBandeja by remember { mutableStateOf<String?>(null) }
    var pendientesInicio by remember { mutableStateOf<List<SolicitudPaseoResDto>>(emptyList()) }
    var paseosHoy by remember { mutableStateOf(0) }
    var gananciaHoy by remember { mutableStateOf(0.0) }

    var versionInicio by remember { mutableStateOf(0) }

    fun cargarInicio() {
        cargandoCalif = true
        errorCalif = null
        cargandoBandeja = true
        errorBandeja = null
        scopeInicio.launch(Dispatchers.IO) {
            // 1) Rating real del paseador autenticado.
            try {
                val res = RetrofitClient.apiService.obtenerMisCalificaciones(
                    token = authHeaderInicio,
                    page = 0,
                    size = 1
                )
                val data = res.body()?.response
                withContext(Dispatchers.Main) {
                    if (res.isSuccessful && data != null) {
                        ratingPromedio = data.calificacionPromedio
                        ratingTotal = data.totalCalificaciones ?: 0
                        cargandoCalif = false
                    } else {
                        errorCalif = "No pudimos cargar tu rating (${res.code()})."
                        cargandoCalif = false
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    errorCalif = "Sin conexión al servidor."
                    cargandoCalif = false
                }
            }

            // 2) Bandeja: pendientes por atender + paseos y ganancia de hoy (Lima).
            try {
                val hoy = LocalDate.now(ZONA_INICIO)
                val respuestas = coroutineScope {
                    val a = async {
                        RetrofitClient.apiService.obtenerBandejaPaseador(
                            authHeaderInicio, "INMEDIATAS", 0, 5
                        )
                    }
                    val b = async {
                        RetrofitClient.apiService.obtenerBandejaPaseador(
                            authHeaderInicio, "MIS_PASEOS", 0, 50
                        )
                    }
                    val c = async {
                        RetrofitClient.apiService.obtenerBandejaPaseador(
                            authHeaderInicio, "EN_CURSO", 0, 50
                        )
                    }
                    val d = async {
                        RetrofitClient.apiService.obtenerBandejaPaseador(
                            authHeaderInicio, "HISTORIAL", 0, 50
                        )
                    }
                    listOf(a.await(), b.await(), c.await(), d.await())
                }
                val inmediatas = respuestas[0]
                val misPaseos = respuestas[1]
                val enCurso = respuestas[2]
                val historial = respuestas[3]
                val ok = inmediatas.isSuccessful && misPaseos.isSuccessful &&
                    enCurso.isSuccessful && historial.isSuccessful
                if (!ok) {
                    withContext(Dispatchers.Main) {
                        errorBandeja = "No pudimos cargar tus paseos."
                        cargandoBandeja = false
                    }
                    return@launch
                }

                val itemsInm = inmediatas.body()?.response?.items.orEmpty()
                val itemsMis = misPaseos.body()?.response?.items.orEmpty()
                val itemsEnCurso = enCurso.body()?.response?.items.orEmpty()
                val itemsHist = historial.body()?.response?.items.orEmpty()

                // Pendientes por atender: inmediatas por tomar + programadas por aceptar.
                val pendientes = (itemsInm + itemsMis.filter {
                    it.estadoId == BandejaPaseadorViewModel.ESTADO_PENDIENTE
                })

                // Paseos de hoy: en curso + programados/aceptados para hoy + finalizados hoy.
                val programadosHoy = itemsMis.filter {
                    (it.estadoId == BandejaPaseadorViewModel.ESTADO_PENDIENTE ||
                        it.estadoId == BandejaPaseadorViewModel.ESTADO_ACEPTADA) &&
                        it.fechaProgramada?.take(10) == hoy.toString()
                }
                val finalizadosHoy = itemsHist.filter {
                    it.estadoId == BandejaPaseadorViewModel.ESTADO_FINALIZADA &&
                        fechaHoraLocal(it.fechaHoraFinReal)?.toLocalDate() == hoy
                }

                val hoySet = (itemsEnCurso + programadosHoy + finalizadosHoy)
                    .mapNotNull { it.uuid }
                    .toSet()

                withContext(Dispatchers.Main) {
                    pendientesInicio = pendientes
                    paseosHoy = hoySet.size
                    gananciaHoy = finalizadosHoy.mapNotNull { it.montoTotal }.sum()
                    cargandoBandeja = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    errorBandeja = "Sin conexión al servidor."
                    cargandoBandeja = false
                }
            }
        }
    }

    LaunchedEffect(authHeaderInicio, versionInicio) {
        if (authHeaderInicio.isBlank()) {
            cargandoCalif = false
            errorCalif = "Tu sesión expiró. Inicia sesión nuevamente."
            cargandoBandeja = false
            errorBandeja = "Tu sesión expiró. Inicia sesión nuevamente."
        } else {
            cargarInicio()
        }
    }

    val nombrePaseador = when (uiState) {
        is WalkerProfileUiState.Success -> uiState.detalle.nombres ?: "Paseador"
        else -> "Paseador"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    Box {
                        IconButton(onClick = { menuAbierto = true }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menú",
                                tint = PrimaryDark
                            )
                        }
                        DropdownMenu(
                            expanded = menuAbierto,
                            onDismissRequest = { menuAbierto = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Mi perfil") },
                                onClick = {
                                    menuAbierto = false
                                    onPerfilClick()
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = PrimaryDark
                                    )
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Estado de mi cuenta") },
                                onClick = {
                                    menuAbierto = false
                                    onEstadoCuentaClick()
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = PrimaryDark
                                    )
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Mis Reportes") },
                                onClick = {
                                    menuAbierto = false
                                    onMisReportesClick()
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Flag,
                                        contentDescription = null,
                                        tint = PrimaryDark
                                    )
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Cerrar sesión",
                                        color = Color(0xFFD32F2F)
                                    )
                                },
                                onClick = {
                                    menuAbierto = false
                                    onLogoutClick()
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                        contentDescription = null,
                                        tint = Color(0xFFD32F2F)
                                    )
                                }
                            )
                        }
                    }
                },
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Hola, $nombrePaseador 👋",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (disponible) "Disponible para paseos" else "Modo No Disponible",
                            fontSize = 11.sp,
                            maxLines = 1,
                            color = if (disponible) Color(0xFF2E7D32) else Color(0xFF64748B)
                        )
                    }
                },
                actions = {
                    Switch(
                        checked = disponible,
                        onCheckedChange = { disponible = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = PrimaryDark
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    // BOTÓN DE NOTIFICACIONES CON INSIGNIA NUMÉRICA
                    IconButton(onClick = onNotificacionesClick) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(
                                        containerColor = Color(0xFFFF6B00),
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notificaciones",
                                tint = PrimaryDark
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundOffWhite)
            )
        },
        containerColor = BackgroundOffWhite
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Métricas Rápidas
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = when {
                                    cargandoBandeja -> "…"
                                    errorBandeja != null -> "—"
                                    else -> paseosHoy.toString()
                                },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                            Text(text = "Paseos hoy", fontSize = 11.sp, color = Color(0xFF64748B))
                        }
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .width(1.dp)
                                .background(Color(0xFFE2E8F0))
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = when {
                                    cargandoBandeja -> "…"
                                    errorBandeja != null -> "—"
                                    else -> String.format(Locale.US, "S/ %.2f", gananciaHoy)
                                },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                            Text(text = "Ganancia hoy", fontSize = 11.sp, color = Color(0xFF64748B))
                        }
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .width(1.dp)
                                .background(Color(0xFFE2E8F0))
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = when {
                                    cargandoCalif -> "…"
                                    errorCalif != null -> "—"
                                    ratingPromedio == null -> "Nuevo"
                                    else -> String.format(
                                        Locale.US,
                                        "⭐ %.1f",
                                        ratingPromedio ?: 0.0
                                    )
                                },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                            Text(
                                text = if (ratingTotal > 0) {
                                    "$ratingTotal reseñas"
                                } else {
                                    "Rating"
                                },
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
            }

            // Banner Informativo
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PrimaryDark.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = PrimaryDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Panel de Paseador Activo",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Mantén tu disponibilidad activada y tu distrito de cobertura al día para recibir solicitudes de paseo de clientes cercanos.",
                                fontSize = 12.sp,
                                color = Color(0xFF334155),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Solicitudes pendientes reales (inmediatas por tomar + programadas por aceptar)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Solicitudes de Paseo Pendientes",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDark
                    )
                    if (!cargandoBandeja && errorBandeja == null && pendientesInicio.isNotEmpty()) {
                        Text(
                            text = "Ver bandeja ›",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryOrange,
                            modifier = Modifier.clickable(onClick = onVerBandeja)
                        )
                    }
                }
            }

            when {
                cargandoBandeja -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PrimaryDark)
                    }
                }

                errorBandeja != null -> item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = errorBandeja.orEmpty(),
                                fontSize = 13.sp,
                                color = Color(0xFFDC2626),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { versionInicio++ },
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

                pendientesInicio.isEmpty() -> item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF1F5F9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Pets,
                                    contentDescription = null,
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No tienes solicitudes pendientes en este momento.",
                                color = Color(0xFF64748B),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                else -> items(pendientesInicio.take(3)) { sol ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onVerBandeja),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryOrange.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Pets,
                                    contentDescription = null,
                                    tint = PrimaryOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sol.codigoReserva
                                        ?.takeIf { it.isNotBlank() }
                                        ?: "Solicitud de paseo",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryDark
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = buildList {
                                        sol.fechaProgramada?.take(10)?.let { add(it) }
                                        sol.bloqueHorarioCodigo?.let {
                                            formatearBloqueHorario(it)?.let { h -> add(h) }
                                        }
                                        sol.distritoDescripcion?.let { add(it) }
                                    }.joinToString(" • "),
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = sol.montoTotal?.let {
                                    String.format(Locale.US, "S/ %.2f", it)
                                } ?: "—",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
