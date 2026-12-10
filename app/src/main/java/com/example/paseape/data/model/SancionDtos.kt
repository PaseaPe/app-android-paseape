package com.example.paseape.data.model

import com.google.gson.annotations.SerializedName

/**
 * Historial de sanciones de un usuario
 * (`GET /admin/usuarios/{uuid}/sanciones`). Las fechas llegan ya convertidas
 * a hora de Lima desde el backend, sin conversión adicional en la app.
 */
data class UsuarioSancionDto(
    @SerializedName("uuid") val uuid: String,
    @SerializedName("usuario_uuid") val usuarioUuid: String? = null,
    @SerializedName("usuario_nombre_completo") val usuarioNombreCompleto: String? = null,
    @SerializedName("tipo_sancion") val tipoSancion: String? = null,
    @SerializedName("origen_sancion") val origenSancion: String? = null,
    @SerializedName("motivo") val motivo: String? = null,
    @SerializedName("fecha_inicio") val fechaInicio: String? = null,
    @SerializedName("fecha_fin") val fechaFin: String? = null,
    @SerializedName("activa") val activa: Boolean? = null,
    @SerializedName("levantada_el") val levantadaEl: String? = null,
    @SerializedName("motivo_levantamiento") val motivoLevantamiento: String? = null,
    @SerializedName("creado_el") val creadoEl: String? = null
)

/**
 * Respuesta unificada de sanciones, puntos vigentes y penalidades vigentes de un usuario
 * (`GET /admin/usuarios/{uuid}/sanciones`). Las fechas llegan ya en hora de Lima.
 */
data class AdminUsuarioSancionesResDto(
    @SerializedName("usuario_uuid") val usuarioUuid: String? = null,
    @SerializedName("estado_cuenta") val estadoCuenta: String? = null,
    @SerializedName("puntos_vigentes") val puntosVigentes: Int? = 0,
    @SerializedName("umbral_suspension24h") val umbralSuspension24h: Int? = 4,
    @SerializedName("umbral_suspension7d") val umbralSuspension7d: Int? = 7,
    @SerializedName("umbral_suspension30d") val umbralSuspension30d: Int? = 10,
    @SerializedName("tiene_sancion_activa") val tieneSancionActiva: Boolean? = false,
    @SerializedName("sancion_activa") val sancionActiva: UsuarioSancionDto? = null,
    @SerializedName("penalidades_vigentes") val penalidadesVigentes: List<UsuarioPenalidadResDto>? = emptyList(),
    @SerializedName("mensaje_estado") val mensajeEstado: String? = null,
    @SerializedName("items") val items: List<UsuarioSancionDto>? = emptyList(),
    @SerializedName("page") val page: Int? = 0,
    @SerializedName("size") val size: Int? = 10,
    @SerializedName("total_elements") val totalElements: Long? = 0L,
    @SerializedName("total_pages") val totalPages: Int? = 0,
    @SerializedName("is_first") val isFirst: Boolean? = true,
    @SerializedName("is_last") val isLast: Boolean? = true,
    @SerializedName("has_next") val hasNext: Boolean? = false,
    @SerializedName("has_previous") val hasPrevious: Boolean? = false
)

/** Cuerpo de `POST /admin/usuarios/{uuid}/sanciones` (HU40). */
data class RegistrarSancionReqDto(
    @SerializedName("tipo_sancion") val tipoSancion: String,
    @SerializedName("duracion_horas") val duracionHoras: Int? = null,
    @SerializedName("motivo") val motivo: String
)

/** Cuerpo de `PATCH /admin/sanciones/{uuid}/levantar` (HU40). */
data class LevantarSancionReqDto(
    @SerializedName("motivo_levantamiento") val motivoLevantamiento: String
)
