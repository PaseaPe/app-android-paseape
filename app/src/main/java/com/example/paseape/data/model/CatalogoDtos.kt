package com.example.paseape.data.model

import com.google.gson.annotations.SerializedName

/**
 * Item genérico de cualquier catálogo maestro. Unifica
 * `CatalogoAdminResDto`, `DistritoLimaAdminResDto`, `TipoRazaAdminResDto` y
 * `TipoTamanoMascotaAdminResDto`: Gson descarta los campos que no apliquen
 * al recurso concreto.
 *
 * Las fechas llegan ya convertidas a hora de Lima desde el backend.
 */
data class CatalogoItemDto(
    @SerializedName("uuid") val uuid: String,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("codigo_ubigeo") val codigoUbigeo: String? = null,
    @SerializedName("tipo_mascota_uuid") val tipoMascotaUuid: String? = null,
    @SerializedName("tipo_mascota_descripcion") val tipoMascotaDescripcion: String? = null,
    @SerializedName("rango_peso_ref") val rangoPesoRef: String? = null,
    @SerializedName("estado") val estado: Int? = null,
    @SerializedName("creado_el") val creadoEl: String? = null,
    @SerializedName("actualizado_el") val actualizadoEl: String? = null
) {
    /** `estado` del backend: 1 = activo, 0 = inactivo. */
    val activo: Boolean
        get() = estado == 1
}

/**
 * Cuerpo único para crear/editar catálogos. El backend recibe solo los
 * campos del recurso concreto; Gson omite los nulos al serializar.
 */
data class CatalogoReqDto(
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("codigo_ubigeo") val codigoUbigeo: String? = null,
    @SerializedName("tipo_mascota_uuid") val tipoMascotaUuid: String? = null,
    @SerializedName("rango_peso_ref") val rangoPesoRef: String? = null
)

/** Formulario de mantenimiento que corresponde a cada catálogo. */
enum class FormularioCatalogo { BASE, DISTRITO, RAZA, TAMANO }

/**
 * Catálogos soportados por `CatalogoController` (HU41–HU44).
 *
 * - `recurso`: segmento de `GET/POST/PUT/DELETE/PATCH /catalogos/{recurso}`.
 * - `maxDescripcion`: replica los límites de `CatalogoValidator`.
 */
enum class CatalogoTipo(
    val etiqueta: String,
    val nombreEntidad: String,
    val recurso: String,
    val formulario: FormularioCatalogo,
    val maxDescripcion: Int
) {
    DISTRITOS("Distritos", "Distrito", "distritos", FormularioCatalogo.DISTRITO, 100),
    TIPOS_MASCOTA("Tipos Mascota", "Tipo de Mascota", "tipos-mascota", FormularioCatalogo.BASE, 50),
    RAZAS("Razas", "Raza", "razas", FormularioCatalogo.RAZA, 80),
    TAMANOS("Tamaños", "Tamaño de Mascota", "tamanos-mascota", FormularioCatalogo.TAMANO, 50),
    NIVELES_ENERGIA("Niveles Energía", "Nivel de Energía", "niveles-energia", FormularioCatalogo.BASE, 50),
    GENEROS("Géneros", "Género de Mascota", "generos-mascota", FormularioCatalogo.BASE, 30)
}
