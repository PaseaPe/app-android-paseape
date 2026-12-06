package com.example.paseape.data.model

import com.google.gson.annotations.SerializedName

data class EstadoSancionesCuentaResDto(
    @SerializedName("usuario_uuid") val usuarioUuid: String? = null,
    @SerializedName("estado_cuenta") val estadoCuenta: String? = null,
    @SerializedName("puntos_vigentes") val puntosVigentes: Int? = 0,
    @SerializedName("umbral_suspension24h") val umbralSuspension24h: Int? = 4,
    @SerializedName("umbral_suspension7d") val umbralSuspension7d: Int? = 7,
    @SerializedName("umbral_suspension30d") val umbralSuspension30d: Int? = 10,
    @SerializedName("tiene_sancion_activa") val tieneSancionActiva: Boolean? = false,
    @SerializedName("sancion_activa") val sancionActiva: UsuarioSancionResDto? = null,
    @SerializedName("penalidades_vigentes") val penalidadesVigentes: List<UsuarioPenalidadResDto>? = emptyList(),
    @SerializedName("paseo_en_curso_uuid") val paseoEnCursoUuid: String? = null,
    @SerializedName("paseos_en_curso_uuids") val paseosEnCursoUuids: List<String>? = emptyList(),
    @SerializedName("mensaje_estado") val mensajeEstado: String? = null
)

data class UsuarioSancionResDto(
    @SerializedName("uuid") val uuid: String? = null,
    @SerializedName("usuario_uuid") val usuarioUuid: String? = null,
    @SerializedName("usuario_nombre_completo") val usuarioNombreCompleto: String? = null,
    @SerializedName("tipo_sancion") val tipoSancion: String? = null,
    @SerializedName("origen_sancion") val origenSancion: String? = null,
    @SerializedName("motivo") val motivo: String? = null,
    @SerializedName("fecha_inicio") val fechaInicio: String? = null,
    @SerializedName("fecha_fin") val fechaFin: String? = null,
    @SerializedName("activa") val activa: Boolean? = false,
    @SerializedName("levantada_el") val levantadaEl: String? = null,
    @SerializedName("motivo_levantamiento") val motivoLevantamiento: String? = null,
    @SerializedName("creado_el") val creadoEl: String? = null
)

data class UsuarioPenalidadResDto(
    @SerializedName("uuid") val uuid: String? = null,
    @SerializedName("codigo_penalidad") val codigoPenalidad: String? = null,
    @SerializedName("descripcion_penalidad") val descripcionPenalidad: String? = null,
    @SerializedName("gravedad") val gravedad: String? = null,
    @SerializedName("puntos_aplicados") val puntosAplicados: Int? = 0,
    @SerializedName("fecha_expiracion_puntos") val fechaExpiracionPuntos: String? = null,
    @SerializedName("origen_deteccion") val origenDeteccion: String? = null,
    @SerializedName("detalle_evidencia") val detalleEvidencia: String? = null,
    @SerializedName("solicitud_paseo_uuid") val solicitudPaseoUuid: String? = null,
    @SerializedName("codigo_reserva") val codigoReserva: String? = null,
    @SerializedName("creado_el") val creadoEl: String? = null
)
