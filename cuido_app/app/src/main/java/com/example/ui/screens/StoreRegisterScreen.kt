package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.CopFormatter
import com.example.model.PasswordStrengthEvaluator
import com.example.model.StoreCategory
import com.example.model.StorePlan
import com.example.model.StoreProduct
import com.example.model.UserRole
import com.example.model.VALLE_DE_ABURRA_ZONES
import com.example.ui.components.CaregiverPhoto
import com.example.ui.components.CuidoCleanFooter
import com.example.ui.components.CuidoContractModalDialog
import com.example.ui.theme.CuidoBorder
import com.example.ui.theme.CuidoCoral
import com.example.ui.theme.CuidoCoralSoft
import com.example.ui.theme.CuidoCream
import com.example.ui.theme.CuidoDanger
import com.example.ui.theme.CuidoDangerSoft
import com.example.ui.theme.CuidoInk
import com.example.ui.theme.CuidoInkMuted
import com.example.ui.theme.CuidoTrustGreen
import com.example.ui.theme.CuidoTrustGreenSoft
import com.example.ui.theme.CuidoWhite
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreRegisterScreen(
    croppedLogoUri: String?,
    croppedProductUri: String?,
    onBack: () -> Unit,
    onGoToLogin: () -> Unit,
    onOpenLogoCropper: (Uri) -> Unit,
    onOpenProductCropper: (Uri) -> Unit,
    onClearProductPhoto: () -> Unit,
    onSubmit: (
        nombre: String,
        correo: String,
        password: String,
        telefono: String,
        zona: String,
        sector: String,
        direccion: String,
        categoria: StoreCategory,
        descripcion: String,
        horario: String,
        vende: List<String>,
        noVende: List<String>,
        haceDomicilios: Boolean,
        soloRecogida: Boolean,
        plan: StorePlan,
        fotoLocalUri: String?,
        initialProducts: List<StoreProduct>,
        contractAccepted: Boolean,
        dataAuthAccepted: Boolean,
        onError: (String, Boolean) -> Unit
    ) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var confirmCorreo by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var telefono by rememberSaveable { mutableStateOf("") }

    var selectedZone by rememberSaveable { mutableStateOf("Laureles") }
    var sector by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(StoreCategory.ALIMENTOS) }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var horario by rememberSaveable { mutableStateOf("Lun - Sáb 8:30 a.m. - 7:00 p.m.") }
    var vendeRaw by rememberSaveable { mutableStateOf("Concentrado, snacks naturales, juguetes") }
    var noVendeRaw by rememberSaveable { mutableStateOf("No vendemos mascotas ni medicamentos controlados") }

    // Elección explícita y obligatoria: Hace domicilios vs Solo recogida en tienda
    var deliveryChoice by rememberSaveable { mutableStateOf<String?>(null) } // "DOMICILIOS" | "RECOGIDA" | "AMBOS"
    var selectedPlan by rememberSaveable { mutableStateOf(StorePlan.BASICO) }

    val draftProducts = remember { mutableStateListOf<StoreProduct>() }
    var prodName by remember { mutableStateOf("") }
    var prodPresentation by remember { mutableStateOf("") }
    var prodPrice by remember { mutableStateOf("") }
    var prodDesc by remember { mutableStateOf("") }

    var contractAccepted by rememberSaveable { mutableStateOf(false) }
    var dataAuthAccepted by rememberSaveable { mutableStateOf(false) }
    var showContractModal by remember { mutableStateOf(false) }
    var showDataPolicyModal by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }
    var duplicateEmailError by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onOpenLogoCropper(uri)
    }
    val productPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onOpenProductCropper(uri)
    }

    Scaffold(containerColor = CuidoCream) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("store_register_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = CuidoInk)
                }
                Column {
                    Text("Registrar mi tienda aliada", style = MaterialTheme.typography.headlineSmall, color = CuidoInk)
                    Text("Catálogo con fotos, precios en COP y Chat Cuido", style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted)
                }
            }

            // Imagen y datos de acceso
            Surface(
                color = CuidoWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Imagen principal y acceso de tienda", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CaregiverPhoto(
                            localUri = croppedLogoUri,
                            fallbackRes = null,
                            contentDescription = "Foto de tienda",
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CuidoCoralSoft)
                        )
                        OutlinedButton(
                            onClick = {
                                logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (croppedLogoUri == null) "Subir foto de tienda" else "Cambiar foto")
                        }
                    }

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it; formError = null },
                        label = { Text("Nombre de la tienda *") },
                        singleLine = true,
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("store_reg_name")
                    )
                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it; formError = null; duplicateEmailError = false },
                        label = { Text("Correo electrónico de tienda *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("store_reg_email")
                    )
                    OutlinedTextField(
                        value = confirmCorreo,
                        onValueChange = { confirmCorreo = it; formError = null },
                        label = { Text("Confirmar correo electrónico *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; formError = null },
                        label = { Text("Contraseña de acceso (mín. 8 + 1 símbolo) *") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Ver contraseña"
                                )
                            }
                        },
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    PasswordStrengthMeter(password = password)

                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it; formError = null },
                        label = { Text("Teléfono privado de contacto *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Ubicación exacta y modalidad de entrega obligatoria
            Surface(
                color = CuidoWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Ubicación exacta y modalidad", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StoreCategory.entries.filter { it != StoreCategory.TODAS }.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label) }
                            )
                        }
                    }
                    Text("Zona en Medellín / Valle de Aburrá *", style = MaterialTheme.typography.labelLarge, color = CuidoInk)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VALLE_DE_ABURRA_ZONES.filter { it != "Todas" }.forEach { zone ->
                            FilterChip(
                                selected = selectedZone == zone,
                                onClick = { selectedZone = zone },
                                label = { Text(zone) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = sector,
                        onValueChange = { sector = it; formError = null },
                        label = { Text("Sector / referencia exacta *") },
                        placeholder = { Text("Ej. Laureles Primer Parque, Envigado centro") },
                        singleLine = true,
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = direccion,
                        onValueChange = { direccion = it; formError = null },
                        label = { Text("Dirección exacta *") },
                        placeholder = { Text("Ej. Circular 73B # 39-14") },
                        singleLine = true,
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = horario,
                        onValueChange = { horario = it },
                        label = { Text("Horario de atención *") },
                        singleLine = true,
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it; formError = null },
                        label = { Text("Descripción de la tienda *") },
                        minLines = 2,
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = vendeRaw,
                        onValueChange = { vendeRaw = it },
                        label = { Text("Qué vende (separado por comas)") },
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noVendeRaw,
                        onValueChange = { noVendeRaw = it },
                        label = { Text("Qué NO vende (separado por comas)") },
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Modalidad de entrega (elección obligatoria) *",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CuidoInk
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "DOMICILIOS" to "Hace domicilios",
                            "RECOGIDA" to "Solo recogida en tienda",
                            "AMBOS" to "Hace domicilios y recogida"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = deliveryChoice == key,
                                onClick = { deliveryChoice = key; formError = null },
                                leadingIcon = {
                                    Icon(
                                        if (key == "RECOGIDA") Icons.Rounded.Storefront else Icons.Rounded.LocalShipping,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CuidoTrustGreenSoft,
                                    selectedLabelColor = CuidoTrustGreen
                                )
                            )
                        }
                    }
                }
            }

            // Catálogo inicial con foto y descripción por producto
            Surface(
                color = CuidoWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = CuidoCoral)
                        Text("Productos de tu tienda (con foto y descripción)", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                    }

                    draftProducts.forEach { p ->
                        Surface(
                            color = CuidoCream,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CuidoBorder)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (!p.fotoUrl.isNullOrBlank()) {
                                    CaregiverPhoto(
                                        localUri = p.fotoUrl,
                                        fallbackRes = null,
                                        contentDescription = p.nombre,
                                        modifier = Modifier.size(54.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(CuidoCoralSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("Sin foto", style = MaterialTheme.typography.labelSmall, color = CuidoCoral)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.nombre, style = MaterialTheme.typography.titleSmall, color = CuidoInk)
                                    Text("${p.presentacion} · ${CopFormatter.format(p.precioCop)}", style = MaterialTheme.typography.labelMedium, color = CuidoTrustGreen)
                                    if (p.descripcion.isNotBlank()) {
                                        Text(p.descripcion, style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted, maxLines = 2)
                                    }
                                }
                                IconButton(onClick = { draftProducts.remove(p) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Quitar producto", tint = CuidoDanger)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = prodName,
                        onValueChange = { prodName = it },
                        label = { Text("Nombre del producto *") },
                        singleLine = true,
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = prodPresentation,
                            onValueChange = { prodPresentation = it },
                            label = { Text("Presentación (ej. 2 kg) *") },
                            singleLine = true,
                            colors = cuidoFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = prodPrice,
                            onValueChange = { prodPrice = it.filter { c -> c.isDigit() } },
                            label = { Text("Precio COP *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = cuidoFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = prodDesc,
                        onValueChange = { prodDesc = it },
                        label = { Text("Descripción del producto *") },
                        minLines = 2,
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                productPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (croppedProductUri == null) "Subir foto (recortar)" else "Foto lista ✓")
                        }
                        if (croppedProductUri != null) {
                            CaregiverPhoto(
                                localUri = croppedProductUri,
                                fallbackRes = null,
                                contentDescription = "Vista producto",
                                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val priceInt = prodPrice.toIntOrNull()
                            if (prodName.isNotBlank() && priceInt != null && priceInt > 0) {
                                draftProducts.add(
                                    StoreProduct(
                                        id = "draft-prod-${UUID.randomUUID().toString().take(6)}",
                                        storeId = "",
                                        nombre = prodName.trim(),
                                        presentacion = prodPresentation.trim().ifBlank { "Unidad" },
                                        precioCop = priceInt,
                                        fotoUrl = croppedProductUri,
                                        descripcion = prodDesc.trim().ifBlank { prodName.trim() }
                                    )
                                )
                                prodName = ""
                                prodPresentation = ""
                                prodPrice = ""
                                prodDesc = ""
                                onClearProductPhoto()
                            } else {
                                formError = "Para agregar un producto escribe su nombre y precio en pesos colombianos."
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CuidoTrustGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = CuidoTrustGreen)
                        Spacer(Modifier.width(6.dp))
                        Text("Agregar producto al catálogo", color = CuidoTrustGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Plan
            Surface(
                color = CuidoWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Plan de tienda", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                    StorePlan.entries.forEach { plan ->
                        val selected = selectedPlan == plan
                        Surface(
                            color = if (selected) CuidoTrustGreenSoft else CuidoCream,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (selected) CuidoTrustGreen else CuidoBorder),
                            modifier = Modifier.fillMaxWidth().clickable { selectedPlan = plan }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(plan.label, style = MaterialTheme.typography.titleSmall, color = CuidoInk)
                                    Text(plan.summary, style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted)
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CuidoTrustGreen)
                                }
                            }
                        }
                    }
                }
            }

            ContractConsentCard(
                role = UserRole.TIENDA,
                accepted = contractAccepted,
                onToggle = { contractAccepted = it },
                onReadFullContract = { showContractModal = true }
            )

            DataAuthorizationCard(
                accepted = dataAuthAccepted,
                onToggle = { dataAuthAccepted = it; formError = null },
                onReadFullPolicy = { showDataPolicyModal = true }
            )

            if (formError != null) {
                Surface(color = CuidoDangerSoft, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(formError ?: "", style = MaterialTheme.typography.bodySmall, color = CuidoDanger)
                        if (duplicateEmailError) {
                            OutlinedButton(
                                onClick = onGoToLogin,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CuidoTrustGreen)
                            ) {
                                Text("Ir a Iniciar sesión", color = CuidoTrustGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val eval = PasswordStrengthEvaluator.evaluate(password)
                    when {
                        nombre.isBlank() || correo.isBlank() || telefono.isBlank() || sector.isBlank() || direccion.isBlank() || descripcion.isBlank() -> {
                            formError = "Completa nombre, correo, teléfono, sector, dirección exacta y descripción de tu tienda."
                        }
                        !correo.trim().equals(confirmCorreo.trim(), ignoreCase = true) -> {
                            formError = "Los dos correos electrónicos no coinciden."
                        }
                        !eval.isValid -> {
                            formError = "La contraseña debe tener mínimo 8 caracteres y al menos un símbolo."
                        }
                        deliveryChoice == null -> {
                            formError = "Selecciona si tu tienda «Hace domicilios» o es «Solo recogida en tienda»."
                        }
                        !contractAccepted -> {
                            formError = "Debes leer y aceptar el contrato de Tienda Aliada Cuido."
                        }
                        !dataAuthAccepted -> {
                            formError = "Para crear tu cuenta debes autorizar el tratamiento de tus datos personales."
                        }
                        else -> {
                            if (isSubmitting) return@Button
                            isSubmitting = true
                            formError = null
                            val haceDomicilios = deliveryChoice == "DOMICILIOS" || deliveryChoice == "AMBOS"
                            val soloRecogida = deliveryChoice == "RECOGIDA" || deliveryChoice == "AMBOS"
                            val vendeList = vendeRaw.split(",").map { it.trim() }.filter { it.isNotBlank() }
                            val noVendeList = noVendeRaw.split(",").map { it.trim() }.filter { it.isNotBlank() }
                            onSubmit(
                                nombre.trim(),
                                correo.trim(),
                                password,
                                telefono.trim(),
                                selectedZone,
                                sector.trim(),
                                direccion.trim(),
                                selectedCategory,
                                descripcion.trim(),
                                horario.trim(),
                                vendeList,
                                noVendeList,
                                haceDomicilios,
                                soloRecogida,
                                selectedPlan,
                                croppedLogoUri,
                                draftProducts.toList(),
                                true,
                                true
                            ) { err, isDuplicate ->
                                isSubmitting = false
                                formError = err
                                duplicateEmailError = isDuplicate
                            }
                        }
                    }
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("store_register_submit")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CuidoWhite, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Creando cuenta...", fontWeight = FontWeight.Bold)
                } else {
                    Text("Enviar registro de tienda", fontWeight = FontWeight.Bold)
                }
            }

            CuidoCleanFooter()
        }
    }

    if (showContractModal) {
        CuidoContractModalDialog(
            role = UserRole.TIENDA,
            onAcceptAndClose = {
                contractAccepted = true
                showContractModal = false
            },
            onDismiss = { showContractModal = false }
        )
    }
    if (showDataPolicyModal) {
        CuidoDataPolicyModalDialog(
            onAcceptAndClose = {
                dataAuthAccepted = true
                showDataPolicyModal = false
            },
            onDismiss = { showDataPolicyModal = false }
        )
    }
}
