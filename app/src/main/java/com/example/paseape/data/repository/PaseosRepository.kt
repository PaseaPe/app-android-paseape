package com.example.paseape.data.repository

import android.content.Context
import com.example.paseape.data.model.CalificacionResDto
import com.example.paseape.data.model.CancelarSolicitudReqDto
import com.example.paseape.data.model.CrearSolicitudInmediataReqDto
import com.example.paseape.data.model.CrearSolicitudProgramadaReqDto
import com.example.paseape.data.model.PageResponseDto
import com.example.paseape.data.model.PaseoResDto
import com.example.paseape.data.model.RegistrarCalificacionReqDto
import com.example.paseape.data.model.ResumenCalificacionesPaseadorResDto
import com.example.paseape.data.model.SolicitudPaseoRecorridoResDto
import com.example.paseape.data.model.SolicitudPaseoResDto
import com.example.paseape.data.model.UbicacionEnVivoResDto
import com.example.paseape.data.network.ApiErrorContext
import com.example.paseape.data.network.ApiErrorMapper
import com.example.paseape.data.network.RetrofitClient
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PaseosRepository {
    private val apiService = RetrofitClient.apiService

    companion object {
        private const val PREFS_SOLICITUDES = "paseape_solicitudes_cache"
        private const val KEY_LISTA_SOLICITUDES = "solicitudes_creadas_json"
        private val gson = Gson()
        private var appContext: Context? = null

        private val _solicitudesCreadasSesion = MutableStateFlow<List<SolicitudPaseoResDto>>(emptyList())
        val solicitudesCreadasSesion: StateFlow<List<SolicitudPaseoResDto>> = _solicitudesCreadasSesion.asStateFlow()

        fun inicializarCache(context: Context) {
            val appCtx = context.applicationContext
            appContext = appCtx
            if (_solicitudesCreadasSesion.value.isEmpty()) {
                val guardadas = leerDePreferencias(appCtx)
                if (guardadas.isNotEmpty()) {
                    _solicitudesCreadasSesion.value = guardadas
                }
            }
        }

        fun registrarSolicitudCreada(solicitud: SolicitudPaseoResDto) {
            val actual = _solicitudesCreadasSesion.value
            val sinDuplicados = actual.filterNot {
                (!it.uuid.isNullOrBlank() && it.uuid == solicitud.uuid) ||
                    (!it.codigoReserva.isNullOrBlank() && it.codigoReserva == solicitud.codigoReserva)
            }
            val nuevaLista = listOf(solicitud) + sinDuplicados
            _solicitudesCreadasSesion.value = nuevaLista
            appContext?.let { guardarEnPreferencias(it, nuevaLista) }
        }

        private fun guardarEnPreferencias(context: Context, lista: List<SolicitudPaseoResDto>) {
            runCatching {
                val prefs = context.getSharedPreferences(PREFS_SOLICITUDES, Context.MODE_PRIVATE)
                prefs.edit().putString(KEY_LISTA_SOLICITUDES, gson.toJson(lista)).apply()
            }
        }

        private fun leerDePreferencias(context: Context): List<SolicitudPaseoResDto> {
            return runCatching {
                val prefs = context.getSharedPreferences(PREFS_SOLICITUDES, Context.MODE_PRIVATE)
                val json = prefs.getString(KEY_LISTA_SOLICITUDES, null) ?: return emptyList()
                val type = object : TypeToken<List<SolicitudPaseoResDto>>() {}.type
                gson.fromJson<List<SolicitudPaseoResDto>>(json, type).orEmpty()
            }.getOrDefault(emptyList())
        }
    }

    suspend fun obtenerPaseos(token: String, clienteId: Long): Result<List<PaseoResDto>> {
        return try {
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.obtenerPaseosPorCliente(authHeader, clienteId)
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(
                    Exception(ApiErrorMapper.fromResponse(response, ApiErrorContext.WALK))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorMapper.fromThrowable(e, ApiErrorContext.WALK)))
        }
    }

    suspend fun crearSolicitudInmediata(
        token: String,
        request: CrearSolicitudInmediataReqDto
    ): Result<SolicitudPaseoResDto> {
        return try {
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.crearSolicitudInmediata(authHeader, request)
            val body = response.body()

            if (response.isSuccessful && body?.response != null) {
                registrarSolicitudCreada(body.response)
                Result.success(body.response)
            } else if (body != null && !body.message.isNullOrBlank()) {
                Result.failure(Exception(body.message))
            } else {
                Result.failure(
                    Exception(ApiErrorMapper.fromResponse(response, ApiErrorContext.WALK))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorMapper.fromThrowable(e, ApiErrorContext.WALK)))
        }
    }

    suspend fun crearSolicitudProgramada(
        token: String,
        request: CrearSolicitudProgramadaReqDto
    ): Result<SolicitudPaseoResDto> {
        return try {
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.crearSolicitudProgramada(authHeader, request)
            val body = response.body()

            if (response.isSuccessful && body?.response != null) {
                registrarSolicitudCreada(body.response)
                Result.success(body.response)
            } else if (body != null && !body.message.isNullOrBlank()) {
                Result.failure(Exception(body.message))
            } else {
                Result.failure(
                    Exception(ApiErrorMapper.fromResponse(response, ApiErrorContext.WALK))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorMapper.fromThrowable(e, ApiErrorContext.WALK)))
        }
    }

    suspend fun obtenerBandejaCliente(
        token: String,
        tab: String,
        page: Int = 0,
        size: Int = 20
    ): Result<PageResponseDto<SolicitudPaseoResDto>> {
        return try {
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.obtenerBandejaCliente(authHeader, tab, page, size)
            val body = response.body()

            if (response.isSuccessful && body?.response != null) {
                Result.success(body.response)
            } else if (body != null && !body.message.isNullOrBlank()) {
                Result.failure(Exception(body.message))
            } else {
                Result.failure(
                    Exception(ApiErrorMapper.fromResponse(response, ApiErrorContext.WALK))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorMapper.fromThrowable(e, ApiErrorContext.WALK)))
        }
    }

    suspend fun cancelarSolicitudCliente(
        token: String,
        solicitudUuid: String,
        motivo: String? = null,
        motivoCancelacionId: Int? = null
    ): Result<SolicitudPaseoResDto> {
        return try {
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val req = CancelarSolicitudReqDto(
                motivoCancelacionId = motivoCancelacionId,
                motivo = motivo?.trim()?.ifBlank { null }
            )
            val response = apiService.cancelarSolicitudCliente(authHeader, solicitudUuid, req)
            val body = response.body()

            if (response.isSuccessful && body?.response != null) {
                Result.success(body.response)
            } else if (body != null && !body.message.isNullOrBlank()) {
                Result.failure(Exception(body.message))
            } else {
                Result.failure(
                    Exception(ApiErrorMapper.fromResponse(response, ApiErrorContext.WALK))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorMapper.fromThrowable(e, ApiErrorContext.WALK)))
        }
    }

    /**
     * Consulta el detalle completo de una solicitud de paseo:
     * `GET /solicitudes/{uuid}` (estado actual, paseador con foto/teléfono/calificación, mascotas con foto/precauciones, horarios).
     */
    suspend fun obtenerDetalleSolicitud(
        token: String,
        solicitudUuid: String
    ): Result<SolicitudPaseoResDto> {
        return try {
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.getSolicitudDetalle(authHeader, solicitudUuid)
            val body = response.body()
            if (response.isSuccessful && body?.response != null) {
                Result.success(body.response)
            } else if (body != null && !body.message.isNullOrBlank()) {
                Result.failure(Exception(body.message))
            } else {
                Result.failure(
                    Exception(ApiErrorMapper.fromResponse(response, ApiErrorContext.WALK))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorMapper.fromThrowable(e, ApiErrorContext.WALK)))
        }
    }

    /**
     * Consulta la posición GPS actual del paseador en un paseo activo (Sprint 3 - HU24).
     */
    suspend fun obtenerUbicacionActualPaseo(
        token: String,
        solicitudUuid: String
    ): Result<UbicacionEnVivoResDto?> {
        return try {
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.obtenerUbicacionActualPaseo(authHeader, solicitudUuid)
            val body = response.body()
            if (response.isSuccessful) {
                Result.success(body?.response)
            } else {
                Result.failure(Exception(body?.message ?: "Endpoint de ubicación en vivo aún no disponible"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Consulta el recorrido consolidado post-paseo (Sprint 3 - HU24).
     */
    suspend fun obtenerRecorridoPaseo(
        token: String,
        solicitudUuid: String
    ): Result<SolicitudPaseoRecorridoResDto?> {
        return try {
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.obtenerRecorridoPaseo(authHeader, solicitudUuid)
            val body = response.body()
            if (response.isSuccessful) {
                Result.success(body?.response)
            } else {
                Result.failure(Exception(body?.message ?: "Endpoint de recorrido aún no disponible"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Registra calificación (1..5) y opinión opcional de un paseo finalizado (Sprint 4 - HU32/HU33).
     */
    suspend fun registrarCalificacion(
        token: String,
        solicitudUuid: String,
        puntuacion: Int,
        comentario: String?
    ): Result<CalificacionResDto> {
        return try {
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val comentarioLimpio = comentario?.trim()?.takeIf { it.isNotBlank() }
            val response = apiService.registrarCalificacion(
                token = authHeader,
                solicitudUuid = solicitudUuid,
                body = RegistrarCalificacionReqDto(
                    puntuacion = puntuacion,
                    comentario = comentarioLimpio
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.response != null) {
                Result.success(body.response)
            } else {
                Result.failure(
                    Exception(ApiErrorMapper.fromResponse(response, ApiErrorContext.WALK))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorMapper.fromThrowable(e, ApiErrorContext.WALK)))
        }
    }

    /**
     * Consulta promedio y opiniones públicas de un paseador (Sprint 4 - HU34).
     */
    suspend fun obtenerCalificacionesPaseadorPublico(
        token: String,
        paseadorUuid: String,
        page: Int = 0,
        size: Int = 10
    ): Result<ResumenCalificacionesPaseadorResDto> {
        return try {
            val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.obtenerCalificacionesPaseadorPublico(
                token = authHeader,
                paseadorUuid = paseadorUuid,
                page = page,
                size = size
            )
            val body = response.body()
            if (response.isSuccessful && body?.response != null) {
                Result.success(body.response)
            } else {
                Result.failure(
                    Exception(ApiErrorMapper.fromResponse(response, ApiErrorContext.WALKER))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorMapper.fromThrowable(e, ApiErrorContext.WALKER)))
        }
    }
}
