package com.example.paseape

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.paseape.data.model.ActualizarPerfilReqDto
import com.example.paseape.data.model.ArchivoPendiente
import com.example.paseape.data.model.CrearMascotaRequest
import com.example.paseape.data.model.DistritoParamDto
import com.example.paseape.data.model.EstadoSancionesCuentaResDto
import com.example.paseape.data.model.MascotaData
import com.example.paseape.data.model.UsuarioClienteData
import com.example.paseape.data.network.ApiErrorContext
import com.example.paseape.data.network.ApiErrorMapper
import com.example.paseape.data.network.FotoUpload
import com.example.paseape.data.network.RetrofitClient
import com.example.paseape.ui.theme.PaseaPETheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Success(val data: UsuarioClienteData) : ProfileUiState
    data class Error(val message: String) : ProfileUiState
}

class AccountActivity : ComponentActivity() {

    private var uiState by mutableStateOf<ProfileUiState>(ProfileUiState.Loading)
    private var distritosDisponibles by mutableStateOf<List<DistritoParamDto>>(emptyList())
    private var isFotoLoading by mutableStateOf(false)
    private var fotoProgress by mutableStateOf<Int?>(null)
    private var fotoError by mutableStateOf<String?>(null)
    private var recargarAlVolver by mutableStateOf(false)
    private var mostrarEstadoCuenta by mutableStateOf(false)
    private var estadoSancionesUiState by mutableStateOf<EstadoSancionesUiState>(EstadoSancionesUiState.Loading)
    private var vistaSuspendidaData by mutableStateOf<EstadoSancionesCuentaResDto?>(null)
    private var mostrarVistaSuspendida by mutableStateOf(false)
    private var bloqueoPorError403Mensaje by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        cargarDistritosCatalogo()
        cargarPerfilCliente()

        setContent {
            PaseaPETheme {
                BackHandler(enabled = mostrarVistaSuspendida || mostrarEstadoCuenta) {
                    if (mostrarVistaSuspendida && bloqueoPorError403Mensaje == null) {
                        mostrarVistaSuspendida = false
                    } else if (mostrarEstadoCuenta) {
                        mostrarEstadoCuenta = false
                    }
                }

                when {
                    mostrarVistaSuspendida -> {
                        CuentaSuspendidaScreen(
                            data = vistaSuspendidaData,
                            mensajeFallback = bloqueoPorError403Mensaje,
                            onCerrarSesionClick = { cerrarSesionYRedirigir() },
                            onVolverClick = if (bloqueoPorError403Mensaje == null) {
                                { mostrarVistaSuspendida = false }
                            } else null
                        )
                    }

                    mostrarEstadoCuenta -> {
                        EstadoCuentaSancionesScreen(
                            uiState = estadoSancionesUiState,
                            onBackClick = { mostrarEstadoCuenta = false },
                            onRetry = { cargarEstadoSanciones() },
                            onVerVistaSuspendida = { data ->
                                vistaSuspendidaData = data
                                mostrarVistaSuspendida = true
                            }
                        )
                    }

                    else -> {
                        ProfileScreen(
                            uiState = uiState,
                            distritos = distritosDisponibles,
                            onRetry = {
                                cargarDistritosCatalogo()
                                cargarPerfilCliente()
                            },
                            onLogoutClick = { cerrarSesionYRedirigir() },
                            onLogout = { cerrarSesionYRedirigir() },
                            onBack = { finish() },
                            onGuardarPerfil = { req -> actualizarDatosPerfil(req) },
                            onCrearMascota = { req -> crearMascota(req) },
                            onCambiarFoto = { foto, onSuccess -> cambiarFotoPerfil(foto, onSuccess) },
                            isFotoLoading = isFotoLoading,
                            fotoProgress = fotoProgress,
                            fotoError = fotoError,
                            onMascotaClick = { mascota: MascotaData ->
                                val intent = Intent(this, MascotaDetalleActivity::class.java).apply {
                                    putExtra(MascotaDetalleActivity.EXTRA_MASCOTA_UUID, mascota.uuid)
                                }
                                // Solo refrescamos al volver del detalle, no al volver
                                // del selector de fotos (también dispara onResume).
                                recargarAlVolver = true
                                startActivity(intent)
                            },
                            onVerEstadoCuentaClick = {
                                cargarEstadoSanciones()
                                mostrarEstadoCuenta = true
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Al volver del detalle de una mascota, refresca la foto de la lista.
        if (recargarAlVolver) {
            recargarAlVolver = false
            if (uiState is ProfileUiState.Success) cargarPerfilCliente()
        }
    }

    private fun cargarDistritosCatalogo() {
        if (distritosDisponibles.isNotEmpty()) return
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val res = RetrofitClient.apiService.getApplicationParameters()
                if (res.isSuccessful) {
                    val lista = res.body()?.response?.distritos ?: emptyList()
                    withContext(Dispatchers.Main) {
                        distritosDisponibles = lista
                    }
                }
            } catch (e: Exception) {
                Log.w("ACCOUNT_DEBUG", "No se pudieron cargar distritos de catálogo", e)
            }
        }
    }

    private fun getStoredToken(): String? {
        val prefs = getSharedPreferences("paseape_prefs", Context.MODE_PRIVATE)
        val legacyPrefs = getSharedPreferences("PaseaPePrefs", Context.MODE_PRIVATE)
        return prefs.getString("auth_token", null)
            ?: prefs.getString("JWT_TOKEN", null)
            ?: legacyPrefs.getString("auth_token", null)
            ?: legacyPrefs.getString("JWT_TOKEN", null)
    }

    private fun getStoredUuid(): String? {
        val prefs = getSharedPreferences("paseape_prefs", Context.MODE_PRIVATE)
        val legacyPrefs = getSharedPreferences("PaseaPePrefs", Context.MODE_PRIVATE)
        return intent.getStringExtra("EXTRA_USER_UUID")
            ?: intent.getStringExtra("user_uuid")
            ?: intent.getStringExtra("USER_UUID")
            ?: prefs.getString("user_uuid", null)
            ?: legacyPrefs.getString("user_uuid", null)
    }

    fun cargarPerfil() {
        cargarPerfilCliente()
    }

    private fun cargarEstadoSanciones() {
        /*
         * TODO: Descomentar cuando se habilite y pruebe GET /mi-cuenta/estado-sanciones en Postman.
         * Por ahora se usa data mock local para visualizar SCR_S4_08_MiEstadoCuenta_SancionesPuntos.
         *
        val token = getStoredToken()
        if (token.isNullOrBlank()) {
            estadoSancionesUiState = EstadoSancionesUiState.Error("Tu sesión expiró. Inicia sesión nuevamente.")
            return
        }
        val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
        estadoSancionesUiState = EstadoSancionesUiState.Loading
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val res = RetrofitClient.apiService.obtenerMiEstadoSanciones(authHeader)
                val data = res.body()?.response
                withContext(Dispatchers.Main) {
                    if (res.isSuccessful && data != null) {
                        estadoSancionesUiState = EstadoSancionesUiState.Success(data)
                    } else {
                        estadoSancionesUiState = EstadoSancionesUiState.Error(
                            ApiErrorMapper.fromResponse(res, ApiErrorContext.PROFILE)
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    estadoSancionesUiState = EstadoSancionesUiState.Error(
                        ApiErrorMapper.fromThrowable(e, ApiErrorContext.PROFILE)
                    )
                }
            }
        }
        */
        estadoSancionesUiState = EstadoSancionesUiState.Success(
            EstadoSancionesCuentaResDto(
                usuarioUuid = getStoredUuid() ?: "mock-user-uuid",
                estadoCuenta = "ACTIVO",
                puntosVigentes = 0,
                umbralSuspension24h = 4,
                umbralSuspension7d = 7,
                umbralSuspension30d = 10,
                tieneSancionActiva = false,
                sancionActiva = null,
                penalidadesVigentes = emptyList(),
                mensajeEstado = "¡Todo en orden! No tienes puntos de penalidad ni sanciones activas."
            )
        )
    }

    private suspend fun verificarYSuspenderSiAplica(authHeader: String, fallbackError: String) {
        /*
         * TODO: Descomentar junto con cargarEstadoSanciones() cuando se conecte el backend.
         *
        val sancionesRes = withContext(Dispatchers.IO) {
            runCatching { RetrofitClient.apiService.obtenerMiEstadoSanciones(authHeader) }.getOrNull()
        }
        val data = sancionesRes?.body()?.response
        if (data != null && (data.tieneSancionActiva == true ||
                data.estadoCuenta.equals("SUSPENDIDO", ignoreCase = true) ||
                data.estadoCuenta.equals("BLOQUEADO", ignoreCase = true))
        ) {
            vistaSuspendidaData = data
            bloqueoPorError403Mensaje = data.mensajeEstado ?: fallbackError
            mostrarVistaSuspendida = true
            return
        }
        */
        uiState = ProfileUiState.Error(fallbackError)
    }

    fun cargarPerfilCliente() {
        val uuid = getStoredUuid()
        val token = getStoredToken()

        Log.d("ACCOUNT_DEBUG", "Intentando cargar perfil. UUID: [$uuid], Token presente: [${!token.isNullOrBlank()}]")

        if (uuid.isNullOrBlank()) {
            Log.e("ACCOUNT_DEBUG", "Error: user_uuid no encontrado en Intent ni SharedPreferences")
            uiState = ProfileUiState.Error("Tu sesión expiró. Inicia sesión nuevamente.")
            return
        }

        if (token.isNullOrBlank()) {
            Log.e("ACCOUNT_DEBUG", "Error: auth_token no encontrado en SharedPreferences")
            uiState = ProfileUiState.Error("Tu sesión expiró. Inicia sesión nuevamente.")
            return
        }

        val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"

        uiState = ProfileUiState.Loading
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                Log.d("ACCOUNT_DEBUG", "Ejecutando GET cliente/$uuid con cabecera Authorization")
                val response = RetrofitClient.apiService.getClientePorUuid(token = authHeader, uuid = uuid)
                Log.d("ACCOUNT_DEBUG", "Status Code recibido: ${response.code()}, Message: [${response.message()}]")

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val body = response.body()
                        val usuarioCliente = body?.extraerUsuarioCliente()
                        if (usuarioCliente != null) {
                            Log.d("ACCOUNT_DEBUG", "Perfil cargado con éxito para: ${usuarioCliente.nombres} ${usuarioCliente.apellidos}")
                            uiState = ProfileUiState.Success(usuarioCliente)
                        } else {
                            Log.w("ACCOUNT_DEBUG", "Respuesta 200 pero cuerpo o usuarioCliente nulo: $body")
                            uiState = ProfileUiState.Error("No se encontraron los datos del cliente en la respuesta.")
                        }
                    } else {
                        val errorMessage = ApiErrorMapper.fromResponse(response, ApiErrorContext.PROFILE)
                        Log.e("ACCOUNT_DEBUG", "Error del servidor HTTP ${response.code()}: $errorMessage")
                        if (response.code() == 403) {
                            verificarYSuspenderSiAplica(authHeader, errorMessage)
                        } else {
                            uiState = ProfileUiState.Error(errorMessage)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("ACCOUNT_DEBUG", "Error de red", e)
                withContext(Dispatchers.Main) {
                    uiState = ProfileUiState.Error(
                        ApiErrorMapper.fromThrowable(e, ApiErrorContext.PROFILE)
                    )
                }
            }
        }
    }

    fun actualizarDatosPerfil(req: ActualizarPerfilReqDto) {
        val token = getStoredToken()
        if (token.isNullOrBlank()) {
            Toast.makeText(this, "Tu sesión expiró. Inicia sesión nuevamente.", Toast.LENGTH_SHORT).show()
            return
        }
        val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.actualizarPerfil(authHeader, req)
                if (!response.isSuccessful) {
                    val errorMsg = ApiErrorMapper.fromResponse(response, ApiErrorContext.PROFILE)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@AccountActivity, errorMsg, Toast.LENGTH_LONG).show()
                    }
                    return@launch
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@AccountActivity,
                        "Perfil actualizado con éxito",
                        Toast.LENGTH_LONG
                    ).show()
                    cargarPerfilCliente()
                }
            } catch (e: Exception) {
                Log.e("ACCOUNT_DEBUG", "Error al actualizar perfil", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@AccountActivity,
                        ApiErrorMapper.fromThrowable(e, ApiErrorContext.PROFILE),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    fun crearMascota(req: CrearMascotaRequest) {
        val token = getStoredToken()
        if (token.isNullOrBlank()) {
            Toast.makeText(this, "Tu sesión expiró. Inicia sesión nuevamente.", Toast.LENGTH_SHORT).show()
            return
        }
        val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"

        // Aseguramos que usuarioUuid esté presente
        val finalReq = if (req.usuarioUuid.isBlank()) {
            val uuid = getStoredUuid() ?: ""
            req.copy(usuarioUuid = uuid)
        } else {
            req
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.crearMascota(authHeader, finalReq)
                if (!response.isSuccessful) {
                    val errorMsg = ApiErrorMapper.fromResponse(response, ApiErrorContext.PET)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@AccountActivity, errorMsg, Toast.LENGTH_LONG).show()
                    }
                    return@launch
                }

                // La foto de mascota se agrega después desde el detalle, ya que
                // el endpoint necesita el uuid de la mascota recién creada.
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@AccountActivity,
                        "Mascota agregada con éxito",
                        Toast.LENGTH_LONG
                    ).show()
                    cargarPerfilCliente()
                }
            } catch (e: Exception) {
                Log.e("ACCOUNT_DEBUG", "Error al crear mascota", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@AccountActivity,
                        ApiErrorMapper.fromThrowable(e, ApiErrorContext.PET),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    /**
     * Sube/reemplaza la foto de perfil del cliente desde el visor de foto.
     * [onSuccess] se ejecuta en el hilo principal cuando el backend confirma.
     */
    fun cambiarFotoPerfil(foto: ArchivoPendiente, onSuccess: () -> Unit = {}) {
        val token = getStoredToken()
        if (token.isNullOrBlank()) {
            Toast.makeText(this, "Tu sesión expiró. Inicia sesión nuevamente.", Toast.LENGTH_SHORT).show()
            return
        }
        if (isFotoLoading) return

        val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
        isFotoLoading = true
        fotoProgress = 0
        fotoError = null

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val parte = FotoUpload.crearParte(contentResolver, foto) { porcentaje ->
                    runOnUiThread { fotoProgress = porcentaje }
                }

                if (parte == null) {
                    withContext(Dispatchers.Main) {
                        isFotoLoading = false
                        fotoProgress = null
                        fotoError = "No se pudo leer la imagen seleccionada."
                    }
                    return@launch
                }

                val response = RetrofitClient.apiService.subirFotoCliente(authHeader, parte)
                withContext(Dispatchers.Main) {
                    isFotoLoading = false
                    fotoProgress = null
                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@AccountActivity,
                            "Foto de perfil actualizada",
                            Toast.LENGTH_SHORT
                        ).show()
                        cargarPerfilCliente()
                        onSuccess()
                    } else {
                        fotoError = ApiErrorMapper.fromResponse(response, ApiErrorContext.PROFILE)
                    }
                }
            } catch (e: Exception) {
                Log.e("ACCOUNT_DEBUG", "Error al subir foto de perfil", e)
                withContext(Dispatchers.Main) {
                    isFotoLoading = false
                    fotoProgress = null
                    fotoError = ApiErrorMapper.fromThrowable(e, ApiErrorContext.PROFILE)
                }
            }
        }
    }

    fun cerrarSesionYRedirigir() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val token = getStoredToken()
                if (!token.isNullOrEmpty()) {
                    val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
                    RetrofitClient.apiService.logout(authHeader)
                }
            } catch (e: Exception) {
                Log.e("ACCOUNT_LOGOUT", "Error al revocar sesión en servidor: ${e.message}")
            } finally {
                // Limpieza completa de SharedPreferences
                getSharedPreferences("paseape_prefs", Context.MODE_PRIVATE).edit().clear().commit()
                getSharedPreferences("PaseaPePrefs", Context.MODE_PRIVATE).edit().clear().commit()
                withContext(Dispatchers.Main) {
                    val intent = Intent(this@AccountActivity, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
            }
        }
    }
}
