package com.example.paseape

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paseape.data.model.CodigoAdminReqDto
import com.example.paseape.data.model.CrearAdministradorReqDto
import com.example.paseape.data.network.RetrofitClient
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

@Composable
fun AdminRegistroScreen(
    onBackClick: () -> Unit,
    onRegistroExitoso: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var codigoAdmin by remember { mutableStateOf("") }
    var codigoValidado by remember { mutableStateOf(false) }

    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var contrasenaVisible by remember { mutableStateOf(false) }
    var telefono by remember { mutableStateOf("") }

    var cargando by remember { mutableStateOf(false) }
    var errorMensaje by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            Surface(color = Color.White, shadowElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick, enabled = !cargando) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = PrimaryDark
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Registro de Administrador",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        Text(
                            text = if (codigoValidado) "Completa tus datos" else "Validación de código de acceso",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        },
        containerColor = BackgroundOffWhite
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!codigoValidado) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = PrimaryOrange,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Ingresa el código de administrador",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Solicita el código general activo en el panel de administrador para continuar.",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = codigoAdmin,
                            onValueChange = {
                                codigoAdmin = it
                                errorMensaje = null
                            },
                            enabled = !cargando,
                            singleLine = true,
                            label = { Text("Código de administrador *") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        errorMensaje?.let { err ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = err, fontSize = 12.sp, color = Color(0xFFDC2626))
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                val cod = codigoAdmin.trim()
                                if (cod.isBlank()) {
                                    errorMensaje = "Ingresa el código de administrador."
                                    return@Button
                                }
                                cargando = true
                                errorMensaje = null
                                coroutineScope.launch {
                                    try {
                                        val resp = withContext(Dispatchers.IO) {
                                            RetrofitClient.apiService.validarCodigoAdmin(
                                                CodigoAdminReqDto(codigo = cod)
                                            )
                                        }
                                        if (resp.isSuccessful && resp.body()?.response?.valido == true) {
                                            codigoValidado = true
                                        } else {
                                            val rawErr = resp.errorBody()?.string()
                                            val msgApi = runCatching {
                                                rawErr?.let { errJson -> JSONObject(errJson).optString("message") }
                                            }.getOrNull()?.takeIf { it.isNotBlank() }
                                            errorMensaje = msgApi ?: "El código de administrador es incorrecto."
                                        }
                                    } catch (e: Exception) {
                                        errorMensaje = "Error de conexión: ${e.localizedMessage ?: "inténtalo nuevamente"}"
                                    } finally {
                                        cargando = false
                                    }
                                }
                            },
                            enabled = !cargando,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                        ) {
                            if (cargando) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text("Validar código", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = nombres,
                            onValueChange = { nombres = it; errorMensaje = null },
                            enabled = !cargando,
                            singleLine = true,
                            label = { Text("Nombres *") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = apellidos,
                            onValueChange = { apellidos = it; errorMensaje = null },
                            enabled = !cargando,
                            singleLine = true,
                            label = { Text("Apellidos *") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = correo,
                            onValueChange = { correo = it; errorMensaje = null },
                            enabled = !cargando,
                            singleLine = true,
                            label = { Text("Correo electrónico *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = contrasena,
                            onValueChange = { contrasena = it; errorMensaje = null },
                            enabled = !cargando,
                            singleLine = true,
                            label = { Text("Contraseña *") },
                            visualTransformation = if (contrasenaVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { contrasenaVisible = !contrasenaVisible }) {
                                    Icon(
                                        imageVector = if (contrasenaVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Ver contraseña"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = telefono,
                            onValueChange = {
                                if (it.length <= 15) {
                                    telefono = it
                                    errorMensaje = null
                                }
                            },
                            enabled = !cargando,
                            singleLine = true,
                            label = { Text("Teléfono (opcional)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        errorMensaje?.let { err ->
                            Text(text = err, fontSize = 12.sp, color = Color(0xFFDC2626))
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                when {
                                    nombres.trim().isBlank() -> errorMensaje = "Ingresa tus nombres."
                                    apellidos.trim().isBlank() -> errorMensaje = "Ingresa tus apellidos."
                                    correo.trim().isBlank() || !correo.contains("@") -> errorMensaje = "Ingresa un correo válido."
                                    contrasena.length < 6 -> errorMensaje = "La contraseña debe tener al menos 6 caracteres."
                                    else -> {
                                        cargando = true
                                        errorMensaje = null
                                        coroutineScope.launch {
                                            try {
                                                val req = CrearAdministradorReqDto(
                                                    nombres = nombres.trim(),
                                                    apellidos = apellidos.trim(),
                                                    correo = correo.trim(),
                                                    contrasena = contrasena,
                                                    telefono = telefono.trim().ifBlank { null },
                                                    areaDepartamento = "OPERACIONES",
                                                    superadmin = 1,
                                                    codigoAdmin = codigoAdmin.trim()
                                                )
                                                val resp = withContext(Dispatchers.IO) {
                                                    RetrofitClient.apiService.crearAdministrador(req)
                                                }
                                                if (resp.isSuccessful) {
                                                    Toast.makeText(
                                                        context,
                                                        "Administrador registrado. Ya puedes iniciar sesión.",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                    onRegistroExitoso()
                                                } else {
                                                    val rawErr = resp.errorBody()?.string()
                                                    val msgApi = runCatching {
                                                        rawErr?.let { errJson -> JSONObject(errJson).optString("message") }
                                                    }.getOrNull()?.takeIf { it.isNotBlank() }
                                                    errorMensaje = msgApi ?: "No se pudo registrar el administrador (${resp.code()})."
                                                }
                                            } catch (e: Exception) {
                                                errorMensaje = "Error de conexión: ${e.localizedMessage ?: "inténtalo nuevamente"}"
                                            } finally {
                                                cargando = false
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = !cargando,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                        ) {
                            if (cargando) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text("Registrar Administrador", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
