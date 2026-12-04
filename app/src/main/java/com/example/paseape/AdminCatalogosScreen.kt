package com.example.paseape

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.paseape.data.model.CatalogoItemDto
import com.example.paseape.data.model.CatalogoReqDto
import com.example.paseape.data.model.CatalogoTipo
import com.example.paseape.data.model.FormularioCatalogo
import com.example.paseape.ui.theme.BackgroundOffWhite
import com.example.paseape.ui.theme.PrimaryDark
import com.example.paseape.ui.theme.PrimaryOrange

private enum class FiltroCatalogo(val etiqueta: String) {
    TODOS("Todos"),
    ACTIVOS("Activos"),
    INACTIVOS("Inactivos")
}

/** Formatea una fecha ISO (ya en hora Lima desde el backend) para mostrarla. */
private fun formatearFechaCatalogo(iso: String?): String {
    if (iso.isNullOrBlank()) return "—"
    val fecha = iso.substringBefore("T").replace('-', '/')
    val hora = iso.substringAfter("T", "").take(5)
    return if (hora.isEmpty()) fecha else "$fecha $hora"
}

/**
 * Mantenedor administrativo de catálogos maestros (HU41–HU44),
 * Usa `GET/POST/PUT/DELETE/PATCH
 * /catalogos/{recurso}`.
 */
@Composable
fun AdminCatalogosScreen(
    uiState: AdminUiState,
    navSeleccion: AdminSeccionNav,
    onNavSelect: (AdminSeccionNav) -> Unit,
    onMenuClick: () -> Unit,
    onSeleccionarCatalogo: (CatalogoTipo) -> Unit,
    onRecargar: () -> Unit,
    onGuardar: (uuid: String?, request: CatalogoReqDto, onExito: () -> Unit) -> Unit,
    onDesactivar: (uuid: String, onExito: () -> Unit) -> Unit,
    onReactivar: (uuid: String, onExito: () -> Unit) -> Unit,
    onCargarTiposMascota: () -> Unit
) {
    var busqueda by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf(FiltroCatalogo.TODOS) }
    var modalAbierto by remember { mutableStateOf(false) }
    var itemEditando by remember { mutableStateOf<CatalogoItemDto?>(null) }
    var itemDesactivar by remember { mutableStateOf<CatalogoItemDto?>(null) }

    val tipo = uiState.catalogoTipo

    // Al cambiar de chip se limpian búsqueda, filtros y modales.
    LaunchedEffect(tipo) {
        busqueda = ""
        filtro = FiltroCatalogo.TODOS
        modalAbierto = false
        itemEditando = null
        itemDesactivar = null
    }

    val items = uiState.catalogoItems
    val activosCount = remember(items) { items.count { it.activo } }
    val inactivosCount = items.size - activosCount

    val filtrados = remember(items, busqueda, filtro) {
        val texto = busqueda.trim()
        items.filter { item ->
            val coincideTexto = texto.isEmpty() ||
                item.descripcion.contains(texto, ignoreCase = true) ||
                item.codigoUbigeo?.contains(texto, ignoreCase = true) == true
            val coincideFiltro = when (filtro) {
                FiltroCatalogo.TODOS -> true
                FiltroCatalogo.ACTIVOS -> item.activo
                FiltroCatalogo.INACTIVOS -> !item.activo
            }
            coincideTexto && coincideFiltro
        }
    }

    Scaffold(
        containerColor = BackgroundOffWhite,
        topBar = {
            Surface(color = Color.White, shadowElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Catálogos Maestros",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDark
                    )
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
        bottomBar = {
            AdminBottomNav(selected = navSeleccion, onSelect = onNavSelect)
        },
        floatingActionButton = {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = PrimaryOrange,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .clickable(enabled = !uiState.catalogoGuardando) {
                        itemEditando = null
                        modalAbierto = true
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "+ Nuevo ${tipo.nombreEntidad}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            // CHIPS DE CATÁLOGO
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CatalogoTipo.entries.forEach { catalogo ->
                        ChipCatalogo(
                            texto = catalogo.etiqueta,
                            selected = catalogo == tipo,
                            onClick = { onSeleccionarCatalogo(catalogo) }
                        )
                    }
                }
            }

            // BUSCADOR
            item {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    placeholder = {
                        Text("Buscar por nombre...", fontSize = 13.sp)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8)
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            // FILTROS
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipCatalogo(
                        texto = "${FiltroCatalogo.TODOS.etiqueta} (${items.size})",
                        selected = filtro == FiltroCatalogo.TODOS,
                        onClick = { filtro = FiltroCatalogo.TODOS }
                    )
                    ChipCatalogo(
                        texto = "${FiltroCatalogo.ACTIVOS.etiqueta} ($activosCount)",
                        selected = filtro == FiltroCatalogo.ACTIVOS,
                        onClick = { filtro = FiltroCatalogo.ACTIVOS }
                    )
                    ChipCatalogo(
                        texto = "${FiltroCatalogo.INACTIVOS.etiqueta} ($inactivosCount)",
                        selected = filtro == FiltroCatalogo.INACTIVOS,
                        onClick = { filtro = FiltroCatalogo.INACTIVOS }
                    )
                }
            }

            // CONTENIDO
            when {
                uiState.catalogoCargando && items.isEmpty() -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PrimaryDark)
                    }
                }

                uiState.catalogoError != null && items.isEmpty() -> item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.catalogoError.orEmpty(),
                            fontSize = 13.sp,
                            color = Color(0xFFDC2626)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onRecargar,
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
                }

                filtrados.isEmpty() -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sin registros para mostrar.",
                            fontSize = 13.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                else -> items(filtrados, key = { it.uuid }) { item ->
                    CardCatalogo(
                        item = item,
                        onEditar = {
                            itemEditando = item
                            modalAbierto = true
                        },
                        onDesactivar = { itemDesactivar = item },
                        onReactivar = { onReactivar(item.uuid) { } }
                    )
                }
            }
        }
    }

    // MODAL DE CREAR / EDITAR
    if (modalAbierto) {
        CatalogoEditorModal(
            tipo = tipo,
            item = itemEditando,
            tiposMascota = uiState.catalogoTiposMascota,
            isGuardando = uiState.catalogoGuardando,
            onCargarTiposMascota = onCargarTiposMascota,
            onDismiss = { if (!uiState.catalogoGuardando) modalAbierto = false },
            onGuardar = { request ->
                onGuardar(itemEditando?.uuid, request) {
                    modalAbierto = false
                }
            }
        )
    }

    // CONFIRMACIÓN DE DESACTIVACIÓN
    itemDesactivar?.let { item ->
        ConfirmarDesactivarModal(
            tipo = tipo,
            item = item,
            isGuardando = uiState.catalogoGuardando,
            onDismiss = { if (!uiState.catalogoGuardando) itemDesactivar = null },
            onConfirmar = {
                onDesactivar(item.uuid) { itemDesactivar = null }
            }
        )
    }
}

@Composable
private fun ChipCatalogo(
    texto: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) PrimaryOrange else Color.White,
        border = if (selected) null else BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = texto,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else Color(0xFF475569),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun CardCatalogo(
    item: CatalogoItemDto,
    onEditar: () -> Unit,
    onDesactivar: () -> Unit,
    onReactivar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.descripcion,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                val activo = item.activo
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (activo) Color(0xFFECFDF5) else Color(0xFFF1F5F9)
                ) {
                    Text(
                        text = if (activo) "ACTIVO" else "INACTIVO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (activo) Color(0xFF15803D) else Color(0xFF64748B),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            val detalle = when {
                item.codigoUbigeo != null -> "UBIGEO: ${item.codigoUbigeo}"
                item.tipoMascotaDescripcion != null ->
                    "Tipo de mascota: ${item.tipoMascotaDescripcion}"
                item.rangoPesoRef != null -> "Rango de peso: ${item.rangoPesoRef}"
                else -> null
            }
            detalle?.let {
                Text(text = it, fontSize = 12.sp, color = Color(0xFF64748B))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Creado: ${formatearFechaCatalogo(item.creadoEl)}",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
                Text(
                    text = "Act: ${formatearFechaCatalogo(item.actualizadoEl)}",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onEditar,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Editar",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDark
                    )
                }
                if (item.activo) {
                    OutlinedButton(
                        onClick = onDesactivar,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFDC2626))
                    ) {
                        Text(
                            text = "Desactivar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFDC2626)
                        )
                    }
                } else {
                    Button(
                        onClick = onReactivar,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF16A34A)
                        )
                    ) {
                        Text(
                            text = "Reactivar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * Modal de alta/edición. Replica las reglas de `CatalogoValidator`:
 * descripción obligatoria con el máximo por catálogo, UBIGEO de 10 dígitos,
 * tipo de mascota obligatorio para razas y rango de peso de 50 caracteres.
 */
@Composable
private fun CatalogoEditorModal(
    tipo: CatalogoTipo,
    item: CatalogoItemDto?,
    tiposMascota: List<CatalogoItemDto>,
    isGuardando: Boolean,
    onCargarTiposMascota: () -> Unit,
    onDismiss: () -> Unit,
    onGuardar: (CatalogoReqDto) -> Unit
) {
    var descripcion by remember(item, tipo) { mutableStateOf(item?.descripcion ?: "") }
    var codigoUbigeo by remember(item, tipo) { mutableStateOf(item?.codigoUbigeo ?: "") }
    var rangoPeso by remember(item, tipo) { mutableStateOf(item?.rangoPesoRef ?: "") }
    var tipoMascotaUuid by remember(item, tipo) { mutableStateOf(item?.tipoMascotaUuid ?: "") }
    var tipoMascotaNombre by remember(item, tipo) {
        mutableStateOf(item?.tipoMascotaDescripcion ?: "")
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var dropdownAbierto by remember { mutableStateOf(false) }

    if (tipo.formulario == FormularioCatalogo.RAZA) {
        LaunchedEffect(Unit) { onCargarTiposMascota() }
    }

    Dialog(onDismissRequest = { if (!isGuardando) onDismiss() }) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = (if (item == null) "Nuevo " else "Editar ") + tipo.nombreEntidad,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Descripción *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = {
                        descripcion = it
                        errorMsg = null
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                when (tipo.formulario) {
                    FormularioCatalogo.DISTRITO -> {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Código UBIGEO (opcional)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = codigoUbigeo,
                            onValueChange = {
                                codigoUbigeo = it.filter { c -> c.isDigit() }
                                errorMsg = null
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    FormularioCatalogo.RAZA -> {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Tipo de mascota *",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { dropdownAbierto = true }
                            ) {
                                Text(
                                    text = tipoMascotaNombre.ifBlank {
                                        "Selecciona un tipo de mascota"
                                    },
                                    fontSize = 13.sp,
                                    color = if (tipoMascotaNombre.isBlank()) {
                                        Color(0xFF94A3B8)
                                    } else {
                                        Color(0xFF334155)
                                    },
                                    modifier = Modifier.padding(
                                        horizontal = 14.dp,
                                        vertical = 15.dp
                                    )
                                )
                            }
                            DropdownMenu(
                                expanded = dropdownAbierto,
                                onDismissRequest = { dropdownAbierto = false }
                            ) {
                                if (tiposMascota.isEmpty()) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "Cargando tipos de mascota…",
                                                fontSize = 13.sp,
                                                color = Color(0xFF64748B)
                                            )
                                        },
                                        onClick = {}
                                    )
                                }
                                tiposMascota.forEach { tipoMascota ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = tipoMascota.descripcion,
                                                fontSize = 13.sp
                                            )
                                        },
                                        onClick = {
                                            tipoMascotaUuid = tipoMascota.uuid
                                            tipoMascotaNombre = tipoMascota.descripcion
                                            errorMsg = null
                                            dropdownAbierto = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    FormularioCatalogo.TAMANO -> {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Rango de peso de referencia (opcional)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = rangoPeso,
                            onValueChange = {
                                rangoPeso = it
                                errorMsg = null
                            },
                            placeholder = { Text("Ej. 5–10 kg", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    FormularioCatalogo.BASE -> Unit
                }

                errorMsg?.let { msg ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = msg, fontSize = 12.sp, color = Color(0xFFDC2626))
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { if (!isGuardando) onDismiss() },
                        enabled = !isGuardando,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Cancelar",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                    }
                    Button(
                        onClick = {
                            val descripcionLimpia = descripcion.trim()
                            val ubigeoLimpio = codigoUbigeo.trim()
                            val rangoLimpio = rangoPeso.trim()
                            when {
                                descripcionLimpia.isEmpty() ->
                                    errorMsg = "La descripción es obligatoria."

                                descripcionLimpia.length > tipo.maxDescripcion ->
                                    errorMsg = "La descripción no debe superar los " +
                                        "${tipo.maxDescripcion} caracteres."

                                tipo.formulario == FormularioCatalogo.DISTRITO &&
                                    ubigeoLimpio.length > 10 ->
                                    errorMsg = "El UBIGEO no debe superar los 10 caracteres."

                                tipo.formulario == FormularioCatalogo.RAZA &&
                                    tipoMascotaUuid.isBlank() ->
                                    errorMsg = "Selecciona el tipo de mascota."

                                tipo.formulario == FormularioCatalogo.TAMANO &&
                                    rangoLimpio.length > 50 ->
                                    errorMsg = "El rango de peso no debe superar los 50 caracteres."

                                else -> onGuardar(
                                    CatalogoReqDto(
                                        descripcion = descripcionLimpia,
                                        codigoUbigeo = if (
                                            tipo.formulario == FormularioCatalogo.DISTRITO &&
                                            ubigeoLimpio.isNotEmpty()
                                        ) ubigeoLimpio else null,
                                        tipoMascotaUuid = if (
                                            tipo.formulario == FormularioCatalogo.RAZA
                                        ) tipoMascotaUuid else null,
                                        rangoPesoRef = if (
                                            tipo.formulario == FormularioCatalogo.TAMANO &&
                                            rangoLimpio.isNotEmpty()
                                        ) rangoLimpio else null
                                    )
                                )
                            }
                        },
                        enabled = !isGuardando,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                    ) {
                        if (isGuardando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Guardando…",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = "Guardar",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfirmarDesactivarModal(
    tipo: CatalogoTipo,
    item: CatalogoItemDto,
    isGuardando: Boolean,
    onDismiss: () -> Unit,
    onConfirmar: () -> Unit
) {
    Dialog(onDismissRequest = { if (!isGuardando) onDismiss() }) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Desactivar ${tipo.nombreEntidad}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Se desactivará «${item.descripcion}». Podrás reactivarlo " +
                        "más tarde desde el filtro Inactivos.",
                    fontSize = 13.sp,
                    color = Color(0xFF64748B)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        10.dp,
                        Alignment.End
                    )
                ) {
                    OutlinedButton(
                        onClick = { if (!isGuardando) onDismiss() },
                        enabled = !isGuardando,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Cancelar",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )
                    }
                    Button(
                        onClick = { if (!isGuardando) onConfirmar() },
                        enabled = !isGuardando,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626)
                        )
                    ) {
                        if (isGuardando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Desactivar",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
