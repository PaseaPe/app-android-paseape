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
