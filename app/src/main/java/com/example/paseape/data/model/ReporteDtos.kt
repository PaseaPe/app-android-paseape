package com.example.paseape.data.model

import com.google.gson.annotations.SerializedName

data class RegistrarReporteReqDto(
    @SerializedName("solicitud_paseo_uuid") val solicitudPaseoUuid: String? = null,
    @SerializedName("usuario_reportado_uuid") val usuarioReportadoUuid: String? = null,
    @SerializedName("categoria_reporte_id") val categoriaReporteId: Int,
    @SerializedName("titulo") val titulo: String,
    @SerializedName("descripcion") val descripcion: String
)

/** Body de `PATCH admin/reportes/{uuid}/gestionar` (HU37). */
data class GestionarReporteReqDto(
    @SerializedName("estado_nuevo_id") val estadoNuevoId: Int,
    @SerializedName("comentario_interno") val comentarioInterno: String,
    @SerializedName("resolucion_resumen") val resolucionResumen: String? = null,
    @SerializedName("visible_usuario") val visibleUsuario: Boolean? = true,
    @SerializedName("aplicar_penalidad_grave") val aplicarPenalidadGrave: Boolean? = false
)

data class SolicitudReportableResDto(
    @SerializedName("uuid") val uuid: String,
    @SerializedName("codigo_reserva") val codigoReserva: String? = null,
    @SerializedName("fecha") val fecha: String? = null,
    @SerializedName("estado_id") val estadoId: Int? = null,
    @SerializedName("estado_descripcion") val estadoDescripcion: String? = null,
    @SerializedName("contraparte_uuid") val contraparteUuid: String? = null,
    @SerializedName("contraparte_nombre") val contraparteNombre: String? = null,
    @SerializedName("etiqueta_combo") val etiquetaCombo: String? = null
)

data class ReporteResumenResDto(
    @SerializedName("uuid") val uuid: String,
    @SerializedName("codigo_reporte") val codigoReporte: String? = null,
    @SerializedName("titulo") val titulo: String? = null,
    @SerializedName("categoria_id") val categoriaId: Int? = null,
    @SerializedName("categoria_descripcion") val categoriaDescripcion: String? = null,
    @SerializedName("prioridad_sugerida") val prioridadSugerida: Int? = null,
    @SerializedName("estado_id") val estadoId: Int? = null,
    @SerializedName("estado_descripcion") val estadoDescripcion: String? = null,
    @SerializedName("reportante_nombre") val reportanteNombre: String? = null,
    @SerializedName("reportado_nombre") val reportadoNombre: String? = null,
    @SerializedName("codigo_reserva") val codigoReserva: String? = null,
    @SerializedName("creado_el") val creadoEl: String? = null
)

data class ReporteSeguimientoResDto(
    @SerializedName("uuid") val uuid: String? = null,
    @SerializedName("administrador_nombre") val administradorNombre: String? = null,
    @SerializedName("estado_anterior") val estadoAnterior: String? = null,
    @SerializedName("estado_nuevo") val estadoNuevo: String? = null,
    @SerializedName("comentario_interno") val comentarioInterno: String? = null,
    @SerializedName("visible_usuario") val visibleUsuario: Boolean? = null,
    @SerializedName("creado_el") val creadoEl: String? = null
)

data class ReporteDetalleResDto(
    @SerializedName("uuid") val uuid: String? = null,
    @SerializedName("codigo_reporte") val codigoReporte: String? = null,
    @SerializedName("titulo") val titulo: String? = null,
    @SerializedName("descripcion") val descripcion: String? = null,
    @SerializedName("categoria_id") val categoriaId: Int? = null,
    @SerializedName("categoria_descripcion") val categoriaDescripcion: String? = null,
    @SerializedName("prioridad_sugerida") val prioridadSugerida: Int? = null,
    @SerializedName("estado_id") val estadoId: Int? = null,
    @SerializedName("estado_descripcion") val estadoDescripcion: String? = null,
    @SerializedName("resolucion_resumen") val resolucionResumen: String? = null,
    @SerializedName("fecha_resolucion") val fechaResolucion: String? = null,
    @SerializedName("solicitud_paseo_uuid") val solicitudPaseoUuid: String? = null,
    @SerializedName("codigo_reserva") val codigoReserva: String? = null,
    @SerializedName("reportante_uuid") val reportanteUuid: String? = null,
    @SerializedName("reportante_nombre") val reportanteNombre: String? = null,
    @SerializedName("reportante_correo") val reportanteCorreo: String? = null,
    @SerializedName("reportado_uuid") val reportadoUuid: String? = null,
    @SerializedName("reportado_nombre") val reportadoNombre: String? = null,
    @SerializedName("reportado_correo") val reportadoCorreo: String? = null,
    @SerializedName("administrador_asignado_nombre") val administradorAsignadoNombre: String? = null,
    @SerializedName("creado_el") val creadoEl: String? = null,
    @SerializedName("evidencias") val evidencias: List<DocumentUrlDto>? = null,
    @SerializedName("seguimientos") val seguimientos: List<ReporteSeguimientoResDto>? = null
)
