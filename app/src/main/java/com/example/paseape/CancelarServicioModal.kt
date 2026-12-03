package com.example.paseape

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paseape.data.model.TipoMotivoCancelacionParamDto
import com.example.paseape.data.network.RetrofitClient
import com.example.paseape.ui.components.CatalogDropdownField
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** El backend exige un comentario de cancelación de al menos 10 caracteres. */
private const val MIN_COMENTARIO_CANCELACION = 10

/** Longitud máxima del comentario de cancelación. */
private const val MAX_COMENTARIO_CANCELACION = 500

private val RojoConfirmar = Color(0xFFD32F2F)
private val FondoAvisoNaranja = Color(0xFFFFF3E0)
private val TextoAvisoNaranja = Color(0xFFE65100)
private val TextoGrisModal = Color(0xFF64748B)

/**
 * Modal de cancelación parametrizado (`MODAL_S4_CancelarServicio`, Sprint 4).
 *
 * Reemplaza al viejo diálogo de motivo libre: el paseador elige un motivo del
 * catálogo `GET /application-parameters` → `motivos_cancelacion` (filtrado por
 * rol PASEADOR/AMBOS), escribe un comentario obligatorio de
 * [MIN_COMENTARIO_CANCELACION] a [MAX_COMENTARIO_CANCELACION] caracteres y
 * confirma. `onConfirmar` entrega el `motivo_cancelacion_id` y el comentario
 * para que el caller los envíe en `PATCH /paseador/solicitudes/{uuid}/cancelar`.
 *
 * El catálogo se carga al abrir el modal (endpoint público, sin token) y no
 * recalcula nada: la app solo lee la lista que devuelve el backend.
 *
 * Reutilizable para el rol CLIENTE pasando el mismo componente filtrando por
 * rol; por ahora se usa solo del lado del paseador.
 */
@Composable
fun CancelarServicioModal(
    onDismiss: () -> Unit,
    onConfirmar: (motivoCancelacionId: Int, comentario: String) -> Unit
) {
    var motivos by remember { mutableStateOf<List<TipoMotivoCancelacionParamDto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var errorCarga by remember { mutableStateOf<String?>(null) }
    var seleccionado by remember { mutableStateOf<TipoMotivoCancelacionParamDto?>(null) }
    var comentario by remember { mutableStateOf("") }
    var intentoCarga by remember { mutableStateOf(0) }

    LaunchedEffect(intentoCarga) {
        cargando = true
        errorCarga = null
        try {
            val respuesta = withContext(Dispatchers.IO) {
                RetrofitClient.apiService.getApplicationParameters()
            }
            val catalogo = if (respuesta.isSuccessful) {
                respuesta.body()?.response?.motivosCancelacion.orEmpty()
            } else {
                emptyList()
            }
            motivos = catalogo.filter {
                it.rolAplicable == ROL_PASEADOR || it.rolAplicable == ROL_AMBOS
            }
            if (motivos.isEmpty()) {
                errorCarga = "No se pudieron cargar los motivos de cancelación."
            }
        } catch (e: Exception) {
            errorCarga = "No se pudieron cargar los motivos de cancelación."
        } finally {
            cargando = false
        }
    }

    val comentarioLimpio = comentario.trim()
    val comentarioValido = comentarioLimpio.length in
        MIN_COMENTARIO_CANCELACION..MAX_COMENTARIO_CANCELACION
    val puedeConfirmar = seleccionado != null && comentarioValido && !cargando

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Cancelar Servicio",
                fontWeight = FontWeight.Bold,
                color = PrimaryDark
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                when {
                    cargando -> Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = PrimaryOrange,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = "Cargando motivos...",
                            fontSize = 13.sp,
                            color = TextoGrisModal
                        )
                    }

                    errorCarga != null -> Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = errorCarga.orEmpty(),
                            fontSize = 13.sp,
                            color = RojoConfirmar
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = { intentoCarga++ }) {
                            Text("Reintentar", color = PrimaryOrange, fontWeight = FontWeight.Bold)
                        }
                    }

                    else -> {
                        CatalogDropdownField(
                            label = "Motivo de cancelación *",
                            items = motivos,
                            selectedItem = seleccionado,
                            itemLabel = { it.descripcion },
                            placeholder = "Selecciona un motivo",
                            enabled = true,
                            onItemSelected = { seleccionado = it }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(FondoAvisoNaranja, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Aviso sobre cancelación",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextoAvisoNaranja
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Cancelar un paseo aceptado fuera de tiempo puede " +
                                    "generar una penalidad en tu cuenta. El cliente será " +
                                    "notificado con el motivo que indiques.",
                                fontSize = 12.sp,
                                color = TextoAvisoNaranja
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = comentario,
                            onValueChange = { nuevo ->
                                if (nuevo.length <= MAX_COMENTARIO_CANCELACION) {
                                    comentario = nuevo
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text(
                                    "Comentario adicional ($MIN_COMENTARIO_CANCELACION–" +
                                        "$MAX_COMENTARIO_CANCELACION caracteres) *"
                                )
                            },
                            minLines = 3,
                            maxLines = 5,
                            supportingText = {
                                Text(
                                    text = "${comentario.length} / $MAX_COMENTARIO_CANCELACION caracteres",
                                    fontSize = 11.sp,
                                    color = if (comentarioValido) Color(0xFF2E7D32)
                                    else TextoGrisModal
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryOrange,
                                focusedLabelColor = PrimaryOrange,
                                cursorColor = PrimaryOrange
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val motivoId = seleccionado?.id ?: return@TextButton
                    onConfirmar(motivoId, comentarioLimpio)
                },
                enabled = puedeConfirmar,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = RojoConfirmar,
                    disabledContentColor = RojoConfirmar.copy(alpha = 0.4f)
                )
            ) {
                Text("Confirmar Cancelación", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Volver", color = PrimaryDark)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp)
    )
}

private const val ROL_PASEADOR = "PASEADOR"
private const val ROL_AMBOS = "AMBOS"
