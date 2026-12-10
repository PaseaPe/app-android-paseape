package com.example.paseape.data.model

import com.google.gson.annotations.SerializedName

data class CodigoAdminReqDto(
    @SerializedName("codigo") val codigo: String
)

data class ValidarCodigoAdminResDto(
    @SerializedName("valido") val valido: Boolean? = null
)

data class CodigoAdminResDto(
    @SerializedName("uuid") val uuid: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("codigo") val codigo: String? = null,
    @SerializedName("actualizado_por") val actualizadoPor: String? = null,
    @SerializedName("actualizado_el") val actualizadoEl: String? = null
)

data class CrearAdministradorReqDto(
    @SerializedName("nombres") val nombres: String,
    @SerializedName("apellidos") val apellidos: String,
    @SerializedName("correo") val correo: String,
    @SerializedName("contrasena") val contrasena: String,
    @SerializedName("telefono") val telefono: String? = null,
    @SerializedName("area_departamento") val areaDepartamento: String? = null,
    @SerializedName("superadmin") val superadmin: Int = 0,
    @SerializedName("codigo_admin") val codigoAdmin: String
)

data class AdministradorResDto(
    @SerializedName("uuid") val uuid: String? = null,
    @SerializedName("codigo_empleado") val codigoEmpleado: String? = null,
    @SerializedName("nombres") val nombres: String? = null,
    @SerializedName("apellidos") val apellidos: String? = null,
    @SerializedName("correo") val correo: String? = null
)
