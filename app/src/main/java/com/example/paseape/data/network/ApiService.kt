package com.example.paseape.data.network

import LogoutResponseDto
import com.example.paseape.data.model.ActualizarEstadoUsuarioRequest
import com.example.paseape.data.model.ClienteAdminDto
import com.example.paseape.data.model.ForgotPasswordRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Header
import com.example.paseape.data.model.PaseadoresResponse
import com.example.paseape.data.model.LoginRequest
import com.example.paseape.data.model.AuthResData
import com.example.paseape.data.model.LoginResponse
import com.example.paseape.data.model.MascotaData
import com.example.paseape.data.model.RegistroRequest
import com.example.paseape.data.model.GenericResponse
import com.example.paseape.data.model.GoogleAuthReq
import com.example.paseape.data.model.GoogleAuthResponse
import com.example.paseape.data.model.PaseadorAdminDto
import com.example.paseape.data.model.RegistroGoogleRequest
import com.example.paseape.data.model.ResetPasswordRequest
import com.example.paseape.data.model.ResponseDto
import com.example.paseape.data.model.UserProfileResponse
import com.example.paseape.data.model.ClienteProfileResponse
import com.example.paseape.data.model.ActualizarPerfilReqDto
import com.example.paseape.data.model.CrearMascotaRequest
import com.example.paseape.data.model.DetalleMascotaResponse
import com.example.paseape.data.model.ActualizarMascotaRequest
import com.example.paseape.data.model.PaseadoresListResponse
import com.example.paseape.data.model.DetallePaseadorResponse
import com.example.paseape.data.model.UpdateProfileRequestDto
import com.example.paseape.data.model.UpdateCoverageRequestDto
import com.example.paseape.data.model.ApplicationParametersResponse
import com.example.paseape.data.model.ActualizarBloqueDisponibilidadRequestDto
import com.example.paseape.data.model.ActualizarCapacidadBaseRequestDto
import com.example.paseape.data.model.DisponibilidadAccionResponseDto
import com.example.paseape.data.model.DisponibilidadPaseadorFechaResponseDto
import com.example.paseape.data.model.DisponibilidadResponseDto
import com.example.paseape.data.model.GuardarDisponibilidadRequestDto
import com.example.paseape.data.model.RazasResponse
import com.example.paseape.data.model.ActualizarVerificacionPaseadorRequest
import com.example.paseape.data.model.GenericApiResponse
import com.example.paseape.data.model.NotificacionDto
import com.example.paseape.data.model.PaseoResDto
import com.example.paseape.data.model.BatchIngestaResDto
import com.example.paseape.data.model.RegistrarUbicacionesBatchReqDto
import com.example.paseape.data.model.CrearSolicitudInmediataReqDto
import com.example.paseape.data.model.CrearSolicitudProgramadaReqDto
import com.example.paseape.data.model.CancelarSolicitudReqDto
import com.example.paseape.data.model.PageResponseDto
import com.example.paseape.data.model.ResumenCalificacionesPaseadorResDto
import com.example.paseape.data.model.RechazarSolicitudRequest
import com.example.paseape.data.model.SolicitudPaseoRecorridoResDto
import com.example.paseape.data.model.SolicitudPaseoResDto
import com.example.paseape.data.model.UbicacionEnVivoResDto
import com.example.paseape.data.model.CalificacionResDto
import com.example.paseape.data.model.UsuarioSancionDto
import com.example.paseape.data.model.ResumenSancionesUsuarioDto
import com.example.paseape.data.model.RegistrarSancionReqDto
import com.example.paseape.data.model.LevantarSancionReqDto
import com.example.paseape.data.model.CatalogoItemDto
import com.example.paseape.data.model.CatalogoReqDto
import com.example.paseape.data.model.DigitalDocumentDto
import com.example.paseape.data.model.DocumentUrlDto
import com.example.paseape.data.model.EstadoSancionesCuentaResDto
import com.example.paseape.data.model.RegistrarCalificacionReqDto
import com.example.paseape.data.model.ReporteDetalleResDto
import com.example.paseape.data.model.GestionarReporteReqDto
import com.example.paseape.data.model.ReporteResumenResDto
import com.example.paseape.data.model.SolicitudReportableResDto
import com.example.paseape.data.model.AdministradorResDto
import com.example.paseape.data.model.CodigoAdminReqDto
import com.example.paseape.data.model.CodigoAdminResDto
import com.example.paseape.data.model.CrearAdministradorReqDto
import com.example.paseape.data.model.ValidarCodigoAdminResDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET("cliente/{uuid}")
    suspend fun getClientePorUuid(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String
    ): Response<ClienteProfileResponse>

    @PUT("auth/profile")
    suspend fun actualizarPerfil(
        @Header("Authorization") token: String,
        @Body request: ActualizarPerfilReqDto
    ): Response<GenericResponse>

    @PUT("auth/profile")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: UpdateProfileRequestDto
    ): Response<GenericResponse>

    @POST("mascotas")
    suspend fun crearMascota(
        @Header("Authorization") token: String,
        @Body request: CrearMascotaRequest
    ): Response<ResponseDto<MascotaData>>

    @GET("mascotas/mascota/{uuid}")
    suspend fun getMascotaPorUuid(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String
    ): Response<DetalleMascotaResponse>

    @PUT("mascotas/{uuid}")
    suspend fun actualizarMascota(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String,
        @Body request: ActualizarMascotaRequest
    ): Response<GenericResponse>

    @GET("paseadores")
    suspend fun getPaseadores(
        @Header("Authorization") token: String,
        @Query("distrito_id") distritoId: Int? = null,
        @Query("distrito_ids") distritoIds: List<Int>? = null
    ): Response<PaseadoresListResponse>

    @GET("paseadores/{usuario_uuid}")
    suspend fun getPaseadorPorUsuarioUuid(
        @Header("Authorization") token: String,
        @Path("usuario_uuid") usuarioUuid: String,
        @Query("fecha") fecha: String? = null
    ): Response<DetallePaseadorResponse>

    @GET("paseadores/{paseador_uuid}/disponibilidad")
    suspend fun getDisponibilidadPaseadorPorFecha(
        @Header("Authorization") token: String,
        @Path("paseador_uuid") paseadorUuid: String,
        @Query("fecha") fecha: String? = null
    ): Response<DisponibilidadPaseadorFechaResponseDto>

    @GET("paseadores/{uuid}")
    suspend fun getWalkerDetail(
        @Header("Authorization") token: String,
        @Path("uuid") userUuid: String,
        @Query("fecha") fecha: String? = null
    ): Response<DetallePaseadorResponse>

    @PUT("paseadores/distrito-cobertura")
    suspend fun updateWalkerCoverage(
        @Header("Authorization") token: String,
        @Body request: UpdateCoverageRequestDto
    ): Response<GenericResponse>

    @GET("application-parameters")
    suspend fun getApplicationParameters(
        @Header("Authorization") token: String? = null
    ): Response<ApplicationParametersResponse>

    @GET("application-parameters/razas/{tipoMascotaId}")
    suspend fun getRazasPorTipo(
        @Header("Authorization") token: String? = null,
        @Path("tipoMascotaId") tipoMascotaId: Int
    ): Response<RazasResponse>

    /**
     * Catálogos de días y bloques horarios. El backend actual los expone en
     * /application-parameters/horario; se usa como respaldo de compatibilidad.
     */
    @GET("application-parameters/horario")
    suspend fun getHorarioParameters(
        @Header("Authorization") token: String? = null
    ): Response<ApplicationParametersResponse>

    // Disponibilidad semanal del paseador
    @GET("paseador/disponibilidad")
    suspend fun getMiDisponibilidad(
        @Header("Authorization") token: String
    ): Response<DisponibilidadResponseDto>

    @PUT("paseador/disponibilidad")
    suspend fun sincronizarDisponibilidad(
        @Header("Authorization") token: String,
        @Body request: GuardarDisponibilidadRequestDto
    ): Response<DisponibilidadResponseDto>

    @PATCH("paseador/disponibilidad/bloque")
    suspend fun actualizarBloqueDisponibilidad(
        @Header("Authorization") token: String,
        @Body request: ActualizarBloqueDisponibilidadRequestDto
    ): Response<DisponibilidadAccionResponseDto>

    @PATCH("paseador/disponibilidad/capacidad-base")
    suspend fun actualizarCapacidadBase(
        @Header("Authorization") token: String,
        @Body request: ActualizarCapacidadBaseRequestDto
    ): Response<DisponibilidadAccionResponseDto>

    @GET("paseadores")
    suspend fun obtenerPaseadores(): PaseadoresResponse

    @POST("auth/register/local")
    suspend fun registrarUsuario(
        @Body request: RegistroRequest
    ): Response<ResponseDto<AuthResData>>

    @POST("auth/login")
    suspend fun iniciarSesion(
        @Body request: LoginRequest
    ): LoginResponse

    @POST("auth/logout")
    suspend fun logout(
        @Header("Authorization") token: String
    ): Response<LogoutResponseDto>

    @POST("auth/google")
    suspend fun loginWithGoogle(
        @Body request: GoogleAuthReq
    ): GoogleAuthResponse

    @POST("auth/register/google")
    suspend fun registrarConGoogle(
        @Body request: RegistroGoogleRequest
    ): GoogleAuthResponse

    @Headers("Content-Type: application/json")
    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<Void>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<Void>

    @GET("admin/paseadores")
    suspend fun listarPaseadoresAdmin(
        @Header("Authorization") token: String
    ): Response<ResponseDto<List<PaseadorAdminDto>>>

    @GET("admin/usuarios")
    suspend fun listarClientesAdmin(
        @Header("Authorization") token: String,
        @Query("tipo_usuario_id") tipoUsuarioId: Int? = 1
    ): Response<ResponseDto<List<ClienteAdminDto>>>

    @PUT("admin/usuarios/{usuario_uuid}/estado")
    suspend fun actualizarEstadoUsuario(
        @Header("Authorization") token: String,
        @Path("usuario_uuid") usuarioUuid: String,
        @Body request: ActualizarEstadoUsuarioRequest
    ): Response<GenericApiResponse>

    @PUT("admin/paseadores/{paseador_uuid}/verificacion")
    suspend fun actualizarVerificacionPaseador(
        @Header("Authorization") token: String,
        @Path("paseador_uuid") paseadorUuid: String,
        @Body request: ActualizarVerificacionPaseadorRequest
    ): Response<GenericApiResponse>

    // --- Sanciones de usuarios (HU40) ---

    /** Historial paginado de sanciones de un usuario. */
    @GET("admin/usuarios/{usuario_uuid}/sanciones")
    suspend fun listarSancionesUsuario(
        @Header("Authorization") token: String,
        @Path("usuario_uuid") usuarioUuid: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50
    ): Response<ResponseDto<PageResponseDto<UsuarioSancionDto>>>

    /** Aplica una sanción manual (TEMPORAL o PERMANENTE). */
    @POST("admin/usuarios/{usuario_uuid}/sanciones")
    suspend fun aplicarSancionUsuario(
        @Header("Authorization") token: String,
        @Path("usuario_uuid") usuarioUuid: String,
        @Body request: RegistrarSancionReqDto
    ): Response<ResponseDto<UsuarioSancionDto>>

    /** Levanta (revisa) la sanción activa de un usuario. */
    @PATCH("admin/sanciones/{sancion_uuid}/levantar")
    suspend fun levantarSancionUsuario(
        @Header("Authorization") token: String,
        @Path("sancion_uuid") sancionUuid: String,
        @Body request: LevantarSancionReqDto
    ): Response<ResponseDto<UsuarioSancionDto>>

    /**
     * Puntos vigentes y penalidades de un usuario (HU40). Pendiente de que el
     * backend lo exponga: la app ya queda cableada para usarlo en cuanto exista.
     */
    @GET("admin/usuarios/{usuario_uuid}/sanciones/resumen")
    suspend fun resumenSancionesUsuario(
        @Header("Authorization") token: String,
        @Path("usuario_uuid") usuarioUuid: String
    ): Response<ResponseDto<ResumenSancionesUsuarioDto>>

    // --- Catálogos maestros (HU41–HU44) ---

    /** Lista un catálogo (`distritos`, `tipos-mascota`, `razas`, ...). */
    @GET("catalogos/{recurso}")
    suspend fun listarCatalogo(
        @Header("Authorization") token: String,
        @Path("recurso") recurso: String,
        @Query("estado") estado: Int? = null
    ): Response<ResponseDto<List<CatalogoItemDto>>>

    @POST("catalogos/{recurso}")
    suspend fun crearCatalogo(
        @Header("Authorization") token: String,
        @Path("recurso") recurso: String,
        @Body request: CatalogoReqDto
    ): Response<ResponseDto<CatalogoItemDto>>

    @PUT("catalogos/{recurso}/{uuid}")
    suspend fun actualizarCatalogo(
        @Header("Authorization") token: String,
        @Path("recurso") recurso: String,
        @Path("uuid") uuid: String,
        @Body request: CatalogoReqDto
    ): Response<ResponseDto<CatalogoItemDto>>

    /** Borrado lógico (estado = 0). El backend lo usa como "Desactivar". */
    @DELETE("catalogos/{recurso}/{uuid}")
    suspend fun eliminarCatalogo(
        @Header("Authorization") token: String,
        @Path("recurso") recurso: String,
        @Path("uuid") uuid: String
    ): Response<ResponseDto<CatalogoItemDto>>

    @PATCH("catalogos/{recurso}/{uuid}/activar")
    suspend fun activarCatalogo(
        @Header("Authorization") token: String,
        @Path("recurso") recurso: String,
        @Path("uuid") uuid: String
    ): Response<ResponseDto<CatalogoItemDto>>

    // Solicitud inmediata (HU15 - Modalidad Tipo Taxi / InDrive)
    @POST("cliente/solicitudes/inmediata")
    suspend fun crearSolicitudInmediata(
        @Header("Authorization") token: String,
        @Body request: CrearSolicitudInmediataReqDto
    ): Response<ResponseDto<SolicitudPaseoResDto>>

    // Solicitud programada (HU16 - Reserva con paseador, fecha y bloque horario)
    @POST("cliente/solicitudes/programada")
    suspend fun crearSolicitudProgramada(
        @Header("Authorization") token: String,
        @Body request: CrearSolicitudProgramadaReqDto
    ): Response<ResponseDto<SolicitudPaseoResDto>>

    // Bandeja de solicitudes del cliente (HU21)
    @GET("cliente/solicitudes")
    suspend fun obtenerBandejaCliente(
        @Header("Authorization") token: String,
        @Query("tab") tab: String = "PENDIENTES",
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<ResponseDto<PageResponseDto<SolicitudPaseoResDto>>>

    // Cancelación de solicitud por el cliente (HU21)
    @PATCH("cliente/solicitudes/{uuid}/cancelar")
    suspend fun cancelarSolicitudCliente(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String,
        @Body request: CancelarSolicitudReqDto = CancelarSolicitudReqDto()
    ): Response<ResponseDto<SolicitudPaseoResDto>>

    // Seguimiento en tiempo real del paseo activo por el cliente (Sprint 3 - HU24)
    @GET("cliente/solicitudes/{uuid}/ubicacion-actual")
    suspend fun obtenerUbicacionActualPaseo(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String
    ): Response<ResponseDto<UbicacionEnVivoResDto>>

    // Recorrido consolidado histórico post-paseo (Sprint 3 - HU24)
    @GET("solicitudes/{uuid}/recorrido")
    suspend fun obtenerRecorridoPaseo(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String
    ): Response<ResponseDto<SolicitudPaseoRecorridoResDto>>

    // Notificaciones internas activas (HU22 y HU23)
    @GET("notificaciones")
    suspend fun listarNotificaciones(
        @Header("Authorization") token: String
    ): Response<ResponseDto<List<NotificacionDto>>>

    @PATCH("notificaciones/marcar-todas-leidas")
    suspend fun marcarTodasNotificacionesLeidas(
        @Header("Authorization") token: String
    ): Response<ResponseDto<Unit>>

    // Métodos de paseos y notificaciones integrados directamente en ApiService
    @GET("paseos/cliente/{clienteId}")
    suspend fun obtenerPaseosPorCliente(
        @Header("Authorization") token: String,
        @Path("clienteId") clienteId: Long
    ): Response<List<PaseoResDto>>

    @GET("notificaciones/usuario/{usuarioId}")
    suspend fun obtenerNotificaciones(
        @Header("Authorization") token: String,
        @Path("usuarioId") usuarioId: Long
    ): Response<List<NotificacionDto>>

    // --- BANDEJA DEL PASEADOR (HU de gestion de solicitudes) ---

    /**
     * Detalle completo de una solicitud (cliente, mascotas con foto y
     * precauciones, horario y monto). Solo responde si el paseador ya está
     * asignado; para una solicitud inmediata en BUSCANDO el backend rechaza la
     * consulta y hay que usar [getSolicitudesDisponibles].
     */
    @GET("solicitudes/{uuid}")
    suspend fun getSolicitudDetalle(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String
    ): Response<ResponseDto<SolicitudPaseoResDto>>

    /**
     * Solicitudes inmediatas en BUSCANDO dentro del distrito de cobertura del
     * paseador. Es el respaldo para abrir el detalle de una solicitud que aún
     * no tiene paseador asignado.
     */
    @GET("paseador/solicitudes/disponibles")
    suspend fun getSolicitudesDisponibles(
        @Header("Authorization") token: String
    ): Response<ResponseDto<List<SolicitudPaseoResDto>>>

    // Bandeja de solicitudes/paseos del paseador
    @GET("paseador/solicitudes")
    suspend fun obtenerBandejaPaseador(
        @Header("Authorization") token: String,
        @Query("tab") tab: String,
        @Query("page") page: Int,
        @Query("size") size: Int
    ): Response<ResponseDto<PageResponseDto<SolicitudPaseoResDto>>>

    /** Inmediata en SOLICITADA_BUSCANDO -> ACEPTADA. */
    @PATCH("paseador/solicitudes/{uuid}/tomar")
    suspend fun tomarSolicitud(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String
    ): Response<ResponseDto<SolicitudPaseoResDto>>

    /** Oculta la solicitud solo para este paseador (no la cancela para los demás). */
    @PATCH("paseador/solicitudes/{uuid}/descartar")
    suspend fun descartarSolicitud(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String
    ): Response<ResponseDto<Any?>>

    /** Programada PENDIENTE -> ACEPTADA. */
    @PATCH("paseador/solicitudes/{uuid}/aceptar")
    suspend fun aceptarSolicitud(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String
    ): Response<ResponseDto<SolicitudPaseoResDto>>

    /** Programada PENDIENTE -> RECHAZADA. El motivo es opcional. */
    @PATCH("paseador/solicitudes/{uuid}/rechazar")
    suspend fun rechazarSolicitud(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String,
        @Body body: RechazarSolicitudRequest
    ): Response<ResponseDto<SolicitudPaseoResDto>>

    /** Paseo aceptado ACEPTADA -> EN_CURSO. */
    @PATCH("paseador/solicitudes/{uuid}/iniciar")
    suspend fun iniciarPaseo(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String
    ): Response<ResponseDto<SolicitudPaseoResDto>>

    /**
     * Registra un lote de 1 a 50 puntos GPS del paseo en curso (HU24).
     * El backend exige estado EN_CURSO y `fecha_hora_gps` en UTC.
     */
    @POST("paseador/solicitudes/{uuid}/ubicaciones")
    suspend fun registrarUbicaciones(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String,
        @Body body: RegistrarUbicacionesBatchReqDto
    ): Response<ResponseDto<BatchIngestaResDto>>

    /** Paseo en curso EN_CURSO -> FINALIZADA. */
    @PATCH("paseador/solicitudes/{uuid}/finalizar")
    suspend fun finalizarPaseo(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String
    ): Response<ResponseDto<SolicitudPaseoResDto>>

    /** Cancela un paseo aceptado y aún no iniciado (ACEPTADA -> CANCELADA). Motivo obligatorio. */
    @PATCH("paseador/solicitudes/{uuid}/cancelar")
    suspend fun cancelarPaseoPaseador(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String,
        @Body request: CancelarSolicitudReqDto = CancelarSolicitudReqDto()
    ): Response<ResponseDto<SolicitudPaseoResDto>>

    // --- REPUTACIÓN DEL PASEADOR (HU34) ---

    /**
     * Panel privado de reputación del paseador autenticado: promedio y totales
     * ya calculados por el backend (O(1)) más la paginación de opiniones visibles
     * ordenadas de la más reciente a la más antigua. Las fechas llegan en hora Lima.
     */
    @GET("calificaciones/paseador")
    suspend fun obtenerMisCalificaciones(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10
    ): Response<ResponseDto<ResumenCalificacionesPaseadorResDto>>

    // --- DOCUMENTOS DIGITALES (antecedentes policiales / penales) ---

    /**
     * Sube uno o más antecedentes. El campo multipart debe llamarse `files` y
     * repetirse una vez por archivo. El backend acumula documentos (no reemplaza).
     */
    @Multipart
    @POST("documento/usuario/{usuarioUuid}/antecedentes")
    suspend fun subirAntecedentes(
        @Header("Authorization") token: String,
        @Path("usuarioUuid") usuarioUuid: String,
        @Part files: List<MultipartBody.Part>
    ): Response<ResponseDto<List<DigitalDocumentDto>>>

    /** Devuelve una URL prefirmada (caduca ~30 min) para abrir/descargar el documento. */
    @GET("documento/{documentUuid}/descarga")
    suspend fun descargarDocumento(
        @Header("Authorization") token: String,
        @Path("documentUuid") documentUuid: String
    ): Response<ResponseDto<DocumentUrlDto>>

    /** Borrado lógico del documento. Un segundo intento sobre el mismo uuid da 400. */
    @DELETE("documento/{documentUuid}")
    suspend fun eliminarDocumento(
        @Header("Authorization") token: String,
        @Path("documentUuid") documentUuid: String
    ): Response<ResponseDto<Any?>>

    // --- FOTOS DE PERFIL / MASCOTA ---

    /**
     * Sube o reemplaza la foto de perfil del cliente autenticado.
     * El backend reemplaza la foto anterior y devuelve una URL prefirmada (~30 min).
     */
    @Multipart
    @POST("cliente/foto")
    suspend fun subirFotoCliente(
        @Header("Authorization") token: String,
        @Part file: MultipartBody.Part
    ): Response<ResponseDto<DocumentUrlDto>>

    /** Sube o reemplaza la foto de perfil del paseador autenticado. */
    @Multipart
    @POST("paseadores/foto")
    suspend fun subirFotoPaseador(
        @Header("Authorization") token: String,
        @Part file: MultipartBody.Part
    ): Response<ResponseDto<DocumentUrlDto>>

    /** Sube o reemplaza la foto de una mascota del cliente autenticado. */
    @Multipart
    @POST("mascotas/{mascotaUuid}/foto")
    suspend fun subirFotoMascota(
        @Header("Authorization") token: String,
        @Path("mascotaUuid") mascotaUuid: String,
        @Part file: MultipartBody.Part
    ): Response<ResponseDto<DocumentUrlDto>>

    // --- SPRINT 4: CALIFICACIONES Y OPINIONES ---

    @POST("calificaciones/solicitudes/{uuid}")
    suspend fun registrarCalificacion(
        @Header("Authorization") token: String,
        @Path("uuid") solicitudUuid: String,
        @Body body: RegistrarCalificacionReqDto
    ): Response<ResponseDto<CalificacionResDto>>

    @GET("calificaciones/paseadores/{uuid}")
    suspend fun obtenerCalificacionesPaseadorPublico(
        @Header("Authorization") token: String,
        @Path("uuid") paseadorUuid: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10
    ): Response<ResponseDto<ResumenCalificacionesPaseadorResDto>>

    // --- SPRINT 4: MI CUENTA / SANCIONES Y PUNTOS ---

    @GET("mi-cuenta/estado-sanciones")
    suspend fun obtenerMiEstadoSanciones(
        @Header("Authorization") token: String
    ): Response<ResponseDto<EstadoSancionesCuentaResDto>>

    // --- SPRINT 4: REPORTES DE INCIDENCIAS ---

    @GET("reportes")
    suspend fun listarMisReportes(
        @Header("Authorization") token: String,
        @Query("estado_id") estadoId: Int? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<ResponseDto<PageResponseDto<ReporteResumenResDto>>>

    @GET("reportes/{uuid}")
    suspend fun obtenerMiDetalleReporte(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String
    ): Response<ResponseDto<ReporteDetalleResDto>>

    @GET("reportes/solicitudes-disponibles")
    suspend fun listarSolicitudesReportables(
        @Header("Authorization") token: String
    ): Response<ResponseDto<List<SolicitudReportableResDto>>>

    @Multipart
    @POST("reportes")
    suspend fun crearReporte(
        @Header("Authorization") token: String,
        @Part("data") data: RequestBody,
        @Part evidencias: List<MultipartBody.Part> = emptyList()
    ): Response<ResponseDto<ReporteDetalleResDto>>

    // --- SPRINT 4: BANDEJA Y GESTIÓN DE REPORTES (ADMIN, HU37) ---

    @GET("admin/reportes")
    suspend fun listarReportesAdmin(
        @Header("Authorization") token: String,
        @Query("estado_id") estadoId: Int? = null,
        @Query("categoria_id") categoriaId: Int? = null,
        @Query("fecha_desde") fechaDesde: String? = null,
        @Query("fecha_hasta") fechaHasta: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50
    ): Response<ResponseDto<PageResponseDto<ReporteResumenResDto>>>

    @GET("admin/reportes/{uuid}")
    suspend fun obtenerDetalleReporteAdmin(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String
    ): Response<ResponseDto<ReporteDetalleResDto>>

    @PATCH("admin/reportes/{uuid}/gestionar")
    suspend fun gestionarReporteAdmin(
        @Header("Authorization") token: String,
        @Path("uuid") uuid: String,
        @Body request: GestionarReporteReqDto
    ): Response<ResponseDto<ReporteDetalleResDto>>

    // --- SPRINT 4: CÓDIGO DE ACCESO Y REGISTRO DE ADMINISTRADORES ---

    @POST("admin/codigo/validar")
    suspend fun validarCodigoAdmin(
        @Body request: CodigoAdminReqDto
    ): Response<ResponseDto<ValidarCodigoAdminResDto>>

    @GET("admin/codigo")
    suspend fun obtenerCodigoAdmin(
        @Header("Authorization") token: String
    ): Response<ResponseDto<CodigoAdminResDto>>

    @PATCH("admin/codigo")
    suspend fun actualizarCodigoAdmin(
        @Header("Authorization") token: String,
        @Body request: CodigoAdminReqDto
    ): Response<ResponseDto<CodigoAdminResDto>>

    @POST("admin/administradores")
    suspend fun crearAdministrador(
        @Body request: CrearAdministradorReqDto
    ): Response<ResponseDto<AdministradorResDto>>

}
