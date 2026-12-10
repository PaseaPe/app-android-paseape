package com.example.paseape

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paseape.data.model.OpinionPaseadorResDto
import com.example.paseape.data.model.ResumenCalificacionesPaseadorResDto
import com.example.paseape.data.network.ApiErrorContext
import com.example.paseape.data.network.ApiErrorMapper
import com.example.paseape.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Estado de la vista "Mi Reputación" del paseador (HU34).
 *
 * El promedio y los totales llegan ya calculados desde el backend; aquí solo se
 * guardan y se listan las opiniones paginadas. No se recalcula nada en la app.
 */
sealed interface ReputacionUiState {
    data object Loading : ReputacionUiState
    data class Error(val message: String) : ReputacionUiState
    data class Success(
        val resumen: ResumenCalificacionesPaseadorResDto,
        val opiniones: List<OpinionPaseadorResDto>,
        val page: Int,
        val hasNext: Boolean,
        val cargandoMas: Boolean = false
    ) : ReputacionUiState
}

class MiReputacionPaseadorViewModel : ViewModel() {

    private val apiService = RetrofitClient.apiService

    private val _uiState = MutableStateFlow<ReputacionUiState>(ReputacionUiState.Loading)
    val uiState: StateFlow<ReputacionUiState> = _uiState.asStateFlow()

    private val _errorMessage = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val errorMessage: SharedFlow<String> = _errorMessage.asSharedFlow()

    private var tokenCargado: String? = null

    /** Página siguiente a solicitar en "Cargar más". */
    private var nextPage = 0

    private val pageSize = 10

    /**
     * Carga la página 0 del panel de reputación. Si ya se cargó con el mismo
     * token no se vuelve a consultar, salvo que se pida forzar (reintento).
     */
    fun cargar(token: String, force: Boolean = false) {
        val header = construirAuthHeader(token)
        if (header.isBlank()) {
            _uiState.value = ReputacionUiState.Error("No se encontró una sesión activa.")
            return
        }

        if (!force && header == tokenCargado && _uiState.value is ReputacionUiState.Success) {
            return
        }

        tokenCargado = header
        nextPage = 0
        _uiState.value = ReputacionUiState.Loading

        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    apiService.obtenerMisCalificaciones(header, page = 0, size = pageSize)
                }
                val body = response.body()

                if (response.isSuccessful && body != null && body.response != null) {
                    val resumen = body.response
                    val opiniones = resumen.opiniones
                    _uiState.value = ReputacionUiState.Success(
                        resumen = resumen,
                        opiniones = opiniones?.items.orEmpty(),
                        page = opiniones?.page ?: 0,
                        hasNext = opiniones?.hasNext ?: false
                    )
                    nextPage = (opiniones?.page ?: 0) + 1
                } else {
                    val mensaje = body?.message?.takeIf { it.isNotBlank() }
                        ?: ApiErrorMapper.fromResponse(response, ApiErrorContext.WALKER)
                    _uiState.value = ReputacionUiState.Error(mensaje)
                }
            } catch (e: Exception) {
                _uiState.value = ReputacionUiState.Error(
                    ApiErrorMapper.fromThrowable(e, ApiErrorContext.WALKER)
                )
            }
        }
    }

    /** Agrega la siguiente página de opiniones al final de la lista. */
    fun cargarMas() {
        val actual = _uiState.value as? ReputacionUiState.Success ?: return
        if (actual.cargandoMas || !actual.hasNext) return

        val header = tokenCargado ?: return
        _uiState.value = actual.copy(cargandoMas = true)

        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    apiService.obtenerMisCalificaciones(header, page = nextPage, size = pageSize)
                }
                val body = response.body()

                if (response.isSuccessful && body != null && body.response != null) {
                    val opinionesPagina = body.response.opiniones
                    val nuevas = opinionesPagina?.items.orEmpty()
                    _uiState.value = actual.copy(
                        opiniones = actual.opiniones + nuevas,
                        page = opinionesPagina?.page ?: actual.page,
                        hasNext = opinionesPagina?.hasNext ?: false,
                        cargandoMas = false
                    )
                    nextPage = (opinionesPagina?.page ?: nextPage) + 1
                } else {
                    val mensaje = body?.message?.takeIf { it.isNotBlank() }
                        ?: ApiErrorMapper.fromResponse(response, ApiErrorContext.WALKER)
                    _uiState.value = actual.copy(cargandoMas = false)
                    _errorMessage.tryEmit(mensaje)
                }
            } catch (e: Exception) {
                _uiState.value = actual.copy(cargandoMas = false)
                _errorMessage.tryEmit(ApiErrorMapper.fromThrowable(e, ApiErrorContext.WALKER))
            }
        }
    }

    private fun construirAuthHeader(token: String): String {
        val limpio = token.trim()
        return when {
            limpio.isBlank() -> ""
            limpio.startsWith("Bearer ") -> limpio
            else -> "Bearer $limpio"
        }
    }
}
