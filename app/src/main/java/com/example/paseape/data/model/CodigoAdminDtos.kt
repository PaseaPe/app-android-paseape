package com.example.paseape.data.model

import com.google.gson.annotations.SerializedName

/**
 * Código verificador de administrador
 * (`GET /admin/codigo`). La fecha llega ya convertida a hora de Lima.
 */
data class CodigoAdminDto(
    @SerializedName("uuid") val uuid: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("codigo") val codigo: String? = null,
    @SerializedName("actualizado_por") val actualizadoPor: String? = null,
    @SerializedName("actualizado_el") val actualizadoEl: String? = null
)

/** Cuerpo de `PATCH /admin/codigo`: 6–100 caracteres (valida el backend). */
data class CodigoAdminReqDto(
    @SerializedName("codigo") val codigo: String
)
