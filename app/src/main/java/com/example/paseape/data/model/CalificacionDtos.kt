package com.example.paseape.data.model

import com.google.gson.annotations.SerializedName

data class RegistrarCalificacionReqDto(
    @SerializedName("puntuacion") val puntuacion: Int,
    @SerializedName("comentario") val comentario: String? = null
)

data class CalificacionResDto(
    @SerializedName("uuid") val uuid: String? = null,
    @SerializedName("solicitud_paseo_uuid") val solicitudPaseoUuid: String? = null,
    @SerializedName("puntuacion") val puntuacion: Int? = null,
    @SerializedName("comentario") val comentario: String? = null,
    @SerializedName("fecha_comentario") val fechaComentario: String? = null,
    @SerializedName("creado_el") val creadoEl: String? = null
)

data class OpinionPaseadorResDto(
    @SerializedName("uuid") val uuid: String? = null,
    @SerializedName("solicitud_paseo_uuid") val solicitudPaseoUuid: String? = null,
    @SerializedName("cliente_uuid") val clienteUuid: String? = null,
    @SerializedName("cliente_nombre_completo") val clienteNombreCompleto: String? = null,
    @SerializedName("puntuacion") val puntuacion: Int? = null,
    @SerializedName("comentario") val comentario: String? = null,
    @SerializedName("fecha_comentario") val fechaComentario: String? = null,
    @SerializedName("creado_el") val creadoEl: String? = null
)

data class ResumenCalificacionesPaseadorResDto(
    @SerializedName("paseador_uuid") val paseadorUuid: String? = null,
    @SerializedName("calificacion_promedio") val calificacionPromedio: Double? = null,
    @SerializedName("total_calificaciones") val totalCalificaciones: Int? = null,
    @SerializedName("tiene_calificaciones") val tieneCalificaciones: Boolean? = null,
    @SerializedName("mensaje_estado") val mensajeEstado: String? = null,
    @SerializedName("opiniones") val opiniones: PageResponseDto<OpinionPaseadorResDto>? = null
)
