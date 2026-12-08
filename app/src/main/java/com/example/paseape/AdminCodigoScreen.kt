package com.example.paseape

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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange

/** Longitud mínima del código verificador (igual que `Constant.MIN_LONGITUD_CODIGO_ADMIN`). */
private const val MIN_LONGITUD_CODIGO = 6

/** Longitud máxima del código verificador (igual que `Constant.MAX_LONGITUD_CODIGO_ADMIN`). */
private const val MAX_LONGITUD_CODIGO = 100

/**
 * SCR_S4_07_Admin_CodigoVerificador:
 * Pantalla "Código Verificador" del menú lateral. Muestra el código actual
 * (`GET /admin/codigo`) y permite actualizarlo (`PATCH /admin/codigo`).
 */
@Composable
fun AdminCodigoScreen(
    uiState: AdminUiState,
    onBackClick: () -> Unit,
    onMenuClick: () -> Unit,
    onReintentar: () -> Unit,
    onActualizarCodigo: (nuevoCodigo: String, onExito: () -> Unit) -> Unit
) {
    var modalAbierto by remember { mutableStateOf(false) }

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
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = PrimaryDark
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Código Verificador",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        Text(
                            text = "Código general de administrador",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                    IconButton(onClick = onMenuClick) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menú",
                            tint = PrimaryDark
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when {
                        uiState.codigoCargando -> CircularProgressIndicator(color = PrimaryOrange)

                        uiState.codigoError != null -> Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = uiState.codigoError.orEmpty(),
                                fontSize = 13.sp,
                                color = Color(0xFFDC2626)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = onReintentar,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Reintentar",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryDark
                                )
                            }
                        }

                        else -> {
                            Text(
                                text = "Código actual",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFFFF7ED)
                            ) {
                                Text(
                                    text = uiState.codigoAdmin?.codigo?.takeIf { it.isNotBlank() }
                                        ?: "Sin código registrado",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace,
                                    color = PrimaryDark,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                                )
                            }
                            uiState.codigoAdmin?.actualizadoEl?.takeIf { it.isNotBlank() }?.let { fecha ->
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Actualizado: ${formatearFechaLima(fecha)} (Lima)",
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                            uiState.codigoAdmin?.actualizadoPor?.takeIf { it.isNotBlank() }?.let { autor ->
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Por: $autor",
                                    fontSize = 12.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { modalAbierto = true },
                enabled = !uiState.codigoCargando && uiState.codigoError == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
            ) {
                Text(
                    text = "Actualizar código",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }

    if (modalAbierto) {
        ActualizarCodigoModal(
            codigoActual = uiState.codigoAdmin?.codigo.orEmpty(),
            isEnviando = uiState.actualizandoCodigo,
            onDismiss = { if (!uiState.actualizandoCodigo) modalAbierto = false },
            onConfirmar = { nuevoCodigo ->
                onActualizarCodigo(nuevoCodigo) { modalAbierto = false }
            }
        )
    }
}

/**
 * MODAL_S4_ActualizarCodigo.
 * Valida como `AdminCodigoValidator`: 6–100 caracteres.
 */
@Composable
private fun ActualizarCodigoModal(
    codigoActual: String,
    isEnviando: Boolean = false,
    onDismiss: () -> Unit,
    onConfirmar: (nuevoCodigo: String) -> Unit
) {
    var codigo by remember(codigoActual) { mutableStateOf(codigoActual) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = { if (!isEnviando) onDismiss() }) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Actualizar Código Verificador",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Se usará en el registro de nuevos administradores.",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = codigo,
                    onValueChange = {
                        codigo = it
                        errorMsg = null
                    },
                    label = { Text("Nuevo código *", fontSize = 12.sp) },
                    placeholder = { Text("Mínimo $MIN_LONGITUD_CODIGO caracteres", fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Entre $MIN_LONGITUD_CODIGO y $MAX_LONGITUD_CODIGO caracteres.",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )

                errorMsg?.let { msg ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = msg, fontSize = 12.sp, color = Color(0xFFDC2626))
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { if (!isEnviando) onDismiss() },
                        enabled = !isEnviando,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Cancelar", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryDark)
                    }
                    Button(
                        onClick = {
                            val limpio = codigo.trim()
                            when {
                                limpio.length < MIN_LONGITUD_CODIGO ->
                                    errorMsg = "El código debe tener al menos $MIN_LONGITUD_CODIGO caracteres."

                                limpio.length > MAX_LONGITUD_CODIGO ->
                                    errorMsg = "El código no debe superar los $MAX_LONGITUD_CODIGO caracteres."

                                else -> onConfirmar(limpio)
                            }
                        },
                        enabled = !isEnviando,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                    ) {
                        if (isEnviando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guardando…", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        } else {
                            Text("Guardar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
