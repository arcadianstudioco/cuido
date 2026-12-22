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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DemoData
import com.example.model.AlliedStore
import com.example.model.BookingFlowStatus
import com.example.model.Caregiver
import com.example.model.CaregiverVerification
import com.example.model.ChatMessage
import com.example.model.CommunityPost
import com.example.model.CopFormatter
import com.example.model.PaymentSettings
import com.example.model.Profile
import com.example.model.ServiceRequest
import com.example.model.StoreCategory
import com.example.model.StorePlan
import com.example.model.StoreProduct
import com.example.model.StoreStatus
import com.example.model.UserRole
import com.example.model.VALLE_DE_ABURRA_ZONES
import com.example.model.VerificationStatus
import com.example.ui.components.CaregiverPhoto
import com.example.ui.components.CuidoCleanFooter
import com.example.ui.components.CuidoLogo
import com.example.ui.components.FlowStatusPill
import com.example.ui.theme.CuidoAmberSoft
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
import com.example.util.ImageCompressionPreset

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreDashboard(
    user: Profile,
    store: AlliedStore,
    chatMessages: List<ChatMessage>,
    croppedStoreLogoPath: String?,
    croppedStoreProductPath: String?,
    onSwitchRole: (UserRole) -> Unit,
    onOpenStoreLogoCropper: (Uri) -> Unit,
    onOpenStoreProductCropper: (Uri) -> Unit,
    onClearStoreProductPhoto: () -> Unit,
    onUpdateStoreProfile: (
        storeId: String,
        nombre: String,
        descripcion: String,
        zona: String,
        sector: String,
        direccion: String,
        horario: String,
        categoria: StoreCategory,
        haceDomicilios: Boolean,
        soloRecogida: Boolean,
        fotoUrl: String?
    ) -> Unit,
    onAddOrUpdateProduct: (
        storeId: String,
        productId: String?,
        nombre: String,
        presentacion: String,
        precioCop: Int,
        descripcion: String,
        fotoUrl: String?,
        removePhoto: Boolean
    ) -> Unit,
    onDeleteProduct: (storeId: String, productId: String) -> Unit,
    onOpenStoreChat: (storeId: String, clientId: String) -> Unit,
    onOpenLegalDoc: (LegalDocumentType) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditStoreDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<StoreProduct?>(null) }
    var showProductDialog by remember { mutableStateOf(false) }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onOpenStoreLogoCropper(uri)
    }

    val storeThreads = remember(chatMessages, store.id) {
        chatMessages
            .filter { it.threadKey.startsWith("store__") && it.threadKey.endsWith("__${store.id}") }
            .groupBy { it.threadKey }
            .entries
            .map { (key, msgs) ->
                val parts = key.split("__")
                val clientId = parts.getOrNull(1) ?: DemoData.demoClientProfile.id
                val clientMsgName = msgs.firstOrNull { it.senderId == clientId }?.senderName
                    ?: DemoData.demoClientProfile.nombre
                Triple(clientId, clientMsgName, msgs.lastOrNull())
            }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CuidoCream),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            RolePanelHeader(
                user = user,
                activeRole = UserRole.TIENDA,
                avatarUri = croppedStoreLogoPath ?: store.fotoUrl,
                fallbackAvatarRes = store.fotoRes,
                onAvatarClick = {
                    logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onSwitchRole = onSwitchRole
            )
        }

        // Tarjeta de resumen de la tienda + Editar datos
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CaregiverPhoto(
                            localUri = croppedStoreLogoPath ?: store.fotoUrl,
                            fallbackRes = store.fotoRes,
                            contentDescription = store.nombre,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            StorePlanBadge(plan = store.plan)
                            Text(store.nombre, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                            Text("${store.categoria.label} · ${store.sector}, ${store.zona}", style = MaterialTheme.typography.bodySmall, color = CuidoTrustGreen)
                            Text(store.entregaSummary, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CuidoCoral)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showEditStoreDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Editar tienda", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Foto portada")
                        }
                    }
                }
            }
        }

        // Chat Cuido con clientes de la tienda ARRIBA
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, tint = CuidoTrustGreen)
                        Text("Mensajes en Chat Cuido (${storeThreads.size})", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                    }
                    if (storeThreads.isEmpty()) {
                        Text(
                            text = "Cuando un cliente te escriba desde tu tienda o producto, responderás desde aquí.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInkMuted
                        )
                    } else {
                        storeThreads.forEach { (clientId, clientName, lastMsg) ->
                            Surface(
                                color = CuidoCream,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().clickable { onOpenStoreChat(store.id, clientId) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(clientName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                                        Text(lastMsg?.text ?: "", style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text("Responder", color = CuidoTrustGreen, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Editar mis productos (con foto visible, cambiar/quitar foto, distintivo Sin foto)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = CuidoCoral)
                            Text("Editar mis productos (${store.products.size})", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                        }
                        Button(
                            onClick = {
                                editingProduct = null
                                onClearStoreProductPhoto()
                                showProductDialog = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Nuevo")
                        }
                    }

                    store.products.forEach { prod ->
                        val missingPhoto = prod.fotoUrl.isNullOrBlank() && prod.fallbackRes == null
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
                                Box(modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp))) {
                                    CaregiverPhoto(
                                        localUri = prod.fotoUrl,
                                        fallbackRes = prod.fallbackRes,
                                        contentDescription = prod.nombre,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (missingPhoto) {
                                        Surface(color = CuidoDangerSoft, shape = RoundedCornerShape(4.dp), modifier = Modifier.align(Alignment.BottomCenter)) {
                                            Text("Sin foto", style = MaterialTheme.typography.labelSmall, color = CuidoDanger, modifier = Modifier.padding(horizontal = 4.dp))
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.nombre, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                                    Text("${prod.presentacion} · ${CopFormatter.format(prod.precioCop)}", style = MaterialTheme.typography.labelMedium, color = CuidoTrustGreen)
                                    if (missingPhoto) {
                                        Text("Sin foto · Agrega una imagen", style = MaterialTheme.typography.labelSmall, color = CuidoDanger)
                                    }
                                }
                                IconButton(onClick = {
                                    editingProduct = prod
                                    onClearStoreProductPhoto()
                                    showProductDialog = true
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Editar producto", tint = CuidoTrustGreen)
                                }
                                IconButton(onClick = { onDeleteProduct(store.id, prod.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar producto", tint = CuidoDanger)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            LegalAndAccountActionsSection(
                userEmail = user.correo,
                isCaregiver = false,
                onOpenLegalDoc = onOpenLegalDoc,
                onSignOut = onSignOut,
                onDeleteAccount = onDeleteAccount
            )
        }

        item {
            CuidoCleanFooter()
        }
    }

    if (showEditStoreDialog) {
        EditStoreProfileDialog(
            store = store,
            croppedLogo = croppedStoreLogoPath,
            onDismiss = { showEditStoreDialog = false },
            onSave = { nom, desc, zona, sector, dir, hor, cat, dom, rec ->
                onUpdateStoreProfile(store.id, nom, desc, zona, sector, dir, hor, cat, dom, rec, croppedStoreLogoPath ?: store.fotoUrl)
                showEditStoreDialog = false
            }
        )
    }

    if (showProductDialog) {
        EditStoreProductDialog(
            initial = editingProduct,
            croppedPhoto = croppedStoreProductPath,
            onOpenPhotoCropper = onOpenStoreProductCropper,
            onDismiss = { showProductDialog = false },
            onSave = { nom, pres, price, desc, removePhoto ->
                val finalFoto = if (removePhoto) null else croppedStoreProductPath ?: editingProduct?.fotoUrl
                onAddOrUpdateProduct(store.id, editingProduct?.id, nom, pres, price, desc, finalFoto, removePhoto)
                showProductDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditStoreProfileDialog(
    store: AlliedStore,
    croppedLogo: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, StoreCategory, Boolean, Boolean) -> Unit
) {
    var nombre by remember { mutableStateOf(store.nombre) }
    var descripcion by remember { mutableStateOf(store.descripcion) }
    var zona by remember { mutableStateOf(store.zona) }
    var sector by remember { mutableStateOf(store.sector) }
    var direccion by remember { mutableStateOf(store.direccion) }
    var horario by remember { mutableStateOf(store.horario) }
    var categoria by remember { mutableStateOf(store.categoria) }
    var haceDomicilios by remember { mutableStateOf(store.haceDomicilios) }
    var soloRecogida by remember { mutableStateOf(store.soloRecogida) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CuidoWhite,
        title = { Text("Editar información de tienda", fontWeight = FontWeight.Bold, color = CuidoInk) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(value = sector, onValueChange = { sector = it }, label = { Text("Sector") }, singleLine = true)
                OutlinedTextField(value = direccion, onValueChange = { direccion = it }, label = { Text("Dirección exacta") }, singleLine = true)
                OutlinedTextField(value = horario, onValueChange = { horario = it }, label = { Text("Horario") }, singleLine = true)
                OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripción") }, minLines = 2)
                Text("Zona", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VALLE_DE_ABURRA_ZONES.filter { it != "Todas" }.forEach { z ->
                        FilterChip(selected = zona == z, onClick = { zona = z }, label = { Text(z) })
                    }
                }
                Text("Entrega", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = haceDomicilios,
                        onClick = { haceDomicilios = !haceDomicilios },
                        label = { Text("Hace domicilios") }
                    )
                    FilterChip(
                        selected = soloRecogida && !haceDomicilios,
                        onClick = { haceDomicilios = false; soloRecogida = true },
                        label = { Text("Solo recogida en tienda") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(nombre.trim(), descripcion.trim(), zona, sector.trim(), direccion.trim(), horario.trim(), categoria, haceDomicilios, soloRecogida) },
                colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen)
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun EditStoreProductDialog(
    initial: StoreProduct?,
    croppedPhoto: String?,
    onOpenPhotoCropper: (Uri) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, String, Boolean) -> Unit
) {
    var nombre by remember { mutableStateOf(initial?.nombre ?: "") }
    var presentacion by remember { mutableStateOf(initial?.presentacion ?: "") }
    var precio by remember { mutableStateOf(initial?.precioCop?.toString() ?: "") }
    var descripcion by remember { mutableStateOf(initial?.descripcion ?: "") }
    var removePhoto by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            removePhoto = false
            onOpenPhotoCropper(uri)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CuidoWhite,
        title = { Text(if (initial == null) "Nuevo producto" else "Editar producto", fontWeight = FontWeight.Bold, color = CuidoInk) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val displayUri = if (removePhoto) null else (croppedPhoto ?: initial?.fotoUrl)
                CaregiverPhoto(
                    localUri = displayUri,
                    fallbackRes = if (removePhoto) null else initial?.fallbackRes,
                    contentDescription = nombre,
                    modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp))
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cambiar foto")
                    }
                    OutlinedButton(onClick = { removePhoto = true }) {
                        Text("Quitar foto", color = CuidoDanger)
                    }
                }
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre del producto *") }, singleLine = true)
                OutlinedTextField(value = presentacion, onValueChange = { presentacion = it }, label = { Text("Presentación (ej. 2 kg)") }, singleLine = true)
                OutlinedTextField(
                    value = precio,
                    onValueChange = { precio = it.filter { c -> c.isDigit() } },
                    label = { Text("Precio COP *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripción") }, minLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = precio.toIntOrNull() ?: 10000
                    if (nombre.isNotBlank()) {
                        onSave(nombre.trim(), presentacion.trim(), p, descripcion.trim(), removePhoto)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen)
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboard(
    user: Profile,
    allClients: List<Profile>,
    allCaregivers: List<Caregiver>,
    allStores: List<AlliedStore>,
    requests: List<ServiceRequest>,
    verifications: List<CaregiverVerification>,
    paymentSettings: PaymentSettings,
    communityPosts: List<CommunityPost>,
    antiBypassAlerts: List<com.example.model.AntiBypassAlert> = emptyList(),
    onCompressQrImage: (Uri, ImageCompressionPreset, (String?) -> Unit) -> Unit,
    onAdminVerifyPayment: (requestId: String) -> Unit,
    onAdminReleasePayment: (requestId: String) -> Unit,
    onAdminReviewVerification: (verificationId: String, caregiverId: String, approve: Boolean) -> Unit,
    onAdminSavePaymentSettings: (PaymentSettings) -> Unit,
    onAdminModeratePost: (postId: String, hide: Boolean) -> Unit,
    onApproveStore: (storeId: String, plan: StorePlan, status: StoreStatus) -> Unit,
    onOpenLegalDoc: (LegalDocumentType) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Seguridad adicional de vista: nadie fuera de agencyarcadian@gmail.com puede ver este panel
    if (!user.isAdmin) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Acceso restringido a administración de Cuido.", color = CuidoDanger)
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Pagos y citas",
        "Verificaciones",
        "Cuentas Cuido",
        "Tiendas",
        "Cuidadores y clientes",
        "Comunidad",
        "Alertas (${antiBypassAlerts.size})"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CuidoCream),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CuidoLogo(fontSizeSp = 24)
                    Surface(color = CuidoTrustGreen, shape = RoundedCornerShape(50)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = CuidoWhite, modifier = Modifier.size(16.dp))
                            Text(UserRole.ADMIN.panelTitle, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = CuidoWhite)
                        }
                    }
                }
                Text("Hola, ${user.nombre}", style = MaterialTheme.typography.headlineSmall, color = CuidoInk)
                Text("Control centralizado de Cuido · ${user.correo}", style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted)
            }
        }

        // Resumen rápido
        item {
            val totalComisionCuido = requests.sumOf { it.comisionCuidadorCop }
            val pendingVerifs = verifications.count { it.estado == VerificationStatus.EN_REVISION }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminStatPill("Comisión 12%", CopFormatter.formatCompact(totalComisionCuido), Modifier.weight(1f))
                AdminStatPill("Solicitudes", "${requests.size}", Modifier.weight(1f))
                AdminStatPill("Verif. pend.", "$pendingVerifs", Modifier.weight(1f))
            }
        }

        // Selector de sección administrativa
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                tabs.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CuidoTrustGreenSoft,
                            selectedLabelColor = CuidoTrustGreen
                        )
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> { // Pagos y solicitudes (12% + verificación comprobante + liberación doble confirmación)
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                        border = BorderStroke(1.dp, CuidoBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Payments, contentDescription = null, tint = CuidoTrustGreen)
                                Text("Pagos protegidos (12% Cuido / 88% Cuidador)", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                            }
                            requests.forEachIndexed { idx, req ->
                                if (idx > 0) HorizontalDivider(color = CuidoBorder)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("#${req.comprobanteCodigo} · ${req.servicio}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                                        FlowStatusPill(flow = req.flujoEstado)
                                    }
                                    Text("${req.clienteNombre} → ${req.cuidadorNombre} · ${req.metodoPago.label} (${req.canalPago.label})", style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted)
                                    Text(
                                        text = "Total: ${CopFormatter.format(req.totalPagadoCop)} · Comisión Cuido (12%): ${CopFormatter.format(req.comisionCuidadorCop)} · Cuidador (88%): ${CopFormatter.format(req.netoCuidadorCop)}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = CuidoTrustGreen
                                    )
                                    Text(
                                        text = "Doble confirmación → Cuidador: ${req.caregiverFinishedAt ?: "Pendiente"} | Cliente: ${req.clientConfirmedAt ?: "Pendiente"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (req.hasDoubleConfirmation) CuidoTrustGreen else CuidoInkMuted
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (req.flujoEstado == BookingFlowStatus.PAGADO_POR_VERIFICAR || req.flujoEstado == BookingFlowStatus.SOLICITADO) {
                                            OutlinedButton(onClick = { onAdminVerifyPayment(req.id) }, shape = RoundedCornerShape(10.dp)) {
                                                Text("Verificar comprobante")
                                            }
                                        }
                                        if (!req.pagoProtegidoLiberado) {
                                            Button(
                                                onClick = { onAdminReleasePayment(req.id) },
                                                enabled = req.hasDoubleConfirmation,
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen)
                                            ) {
                                                Text(if (req.hasDoubleConfirmation) "Liberar 88% al cuidador" else "Requiere doble confirmación")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> { // Verificaciones pendientes y revisadas
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                        border = BorderStroke(1.dp, CuidoBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = CuidoTrustGreen)
                                Text("Verificaciones de identidad (${verifications.size})", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                            }
                            verifications.forEachIndexed { idx, v ->
                                if (idx > 0) HorizontalDivider(color = CuidoBorder)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("${v.caregiverName} · ${v.documentoTipo.label} (${v.metodo.label})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                                    Text("Estado: ${v.estado.label} · Enviado: ${v.creadoEn}", style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (!v.frenteUrl.isNullOrBlank()) {
                                            CaregiverPhoto(localUri = v.frenteUrl, fallbackRes = null, contentDescription = "Frente", modifier = Modifier.size(72.dp, 46.dp).clip(RoundedCornerShape(8.dp)))
                                        }
                                        if (!v.reversoUrl.isNullOrBlank()) {
                                            CaregiverPhoto(localUri = v.reversoUrl, fallbackRes = null, contentDescription = "Reverso", modifier = Modifier.size(72.dp, 46.dp).clip(RoundedCornerShape(8.dp)))
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onAdminReviewVerification(v.id, v.caregiverId, true) },
                                            colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Aprobar + insignia")
                                        }
                                        OutlinedButton(
                                            onClick = { onAdminReviewVerification(v.id, v.caregiverId, false) },
                                            border = BorderStroke(1.dp, CuidoDanger),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Rechazar", color = CuidoDanger)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> { // Cuentas de pago de Cuido (Nequi, Nu, Bancolombia QR y Llaves)
                item {
                    AdminPaymentAccountsCard(
                        paymentSettings = paymentSettings,
                        onCompressQrImage = onCompressQrImage,
                        onSave = onAdminSavePaymentSettings
                    )
                }
            }
            3 -> { // Tiendas aliadas
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                        border = BorderStroke(1.dp, CuidoBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = CuidoCoral)
                                Text("Tiendas aliadas (${allStores.size})", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                            }
                            allStores.forEachIndexed { idx, st ->
                                if (idx > 0) HorizontalDivider(color = CuidoBorder)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("${st.nombre} · ${st.estado.label} · Plan ${st.plan.label}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                                    Text("${st.sector}, ${st.zona} · Contrato: ${st.contractAcceptedAt ?: "Pendiente"}", style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onApproveStore(st.id, st.plan, StoreStatus.ACTIVA) },
                                            colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Activar")
                                        }
                                        OutlinedButton(
                                            onClick = { onApproveStore(st.id, st.plan, StoreStatus.PAUSADA) },
                                            border = BorderStroke(1.dp, CuidoDanger),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Pausar", color = CuidoDanger)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            4 -> { // Cuidadores y clientes + contratos firmados
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                        border = BorderStroke(1.dp, CuidoBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Pets, contentDescription = null, tint = CuidoCoral)
                                Text("Cuidadores (${allCaregivers.size}) y Clientes (${allClients.size})", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                            }
                            allCaregivers.forEach { cg ->
                                Text(
                                    text = "• Cuidador: ${cg.nombre} · ${cg.zona} · ${if (cg.verified) "Verificado" else "Sin verificar"} · ${cg.servicesList.size} servicios",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CuidoInk
                                )
                            }
                            HorizontalDivider(color = CuidoBorder)
                            allClients.forEach { cl ->
                                Text(
                                    text = "• ${cl.rol.label}: ${cl.nombre} (${cl.correo}) · Contrato: ${cl.contractAcceptedAt ?: "Aceptado"} · Autorización datos: ${cl.dataAuthAcceptedAt ?: "Pendiente"} (${cl.dataAuthVersion ?: "v1"} · ${cl.dataAuthRole ?: cl.rol.dbValue} · ${cl.dataAuthPlatform ?: "app"})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CuidoInkMuted
                                )
                            }
                        }
                    }
                }
            }
            5 -> { // Moderación de Comunidad
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                        border = BorderStroke(1.dp, CuidoBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Forum, contentDescription = null, tint = CuidoCoral)
                                Text("Moderación de Comunidad (${communityPosts.size})", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                            }
                            communityPosts.forEachIndexed { idx, post ->
                                if (idx > 0) HorizontalDivider(color = CuidoBorder)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("${post.authorName} · ${post.zone}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                                    Text(post.caption, style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted, maxLines = 2)
                                    Text(
                                        text = if (post.oculto) "OCULTA por moderación" else "Visible · ${post.reportReasons.size} reporte(s)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (post.oculto) CuidoDanger else CuidoTrustGreen
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onAdminModeratePost(post.id, true) }) {
                                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = CuidoDanger)
                                            Spacer(Modifier.width(4.dp))
                                            Text("Ocultar", color = CuidoDanger)
                                        }
                                        OutlinedButton(onClick = { onAdminModeratePost(post.id, false) }) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = CuidoTrustGreen)
                                            Spacer(Modifier.width(4.dp))
                                            Text("Aprobar / Restaurar", color = CuidoTrustGreen)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            6 -> { // Alertas anti-fuga (solo revisión del admin)
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                        border = BorderStroke(1.dp, CuidoBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Alertas anti-fuga (${antiBypassAlerts.size})", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                            Text(
                                text = "Mensajes en Chat Cuido con posibles teléfonos, WhatsApp, Nequi o acuerdos por fuera. No se borra el chat ni se bloquea la cuenta automáticamente.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInkMuted
                            )
                            if (antiBypassAlerts.isEmpty()) {
                                Text("Sin alertas registradas.", style = MaterialTheme.typography.bodySmall, color = CuidoTrustGreen)
                            } else {
                                antiBypassAlerts.forEachIndexed { idx, al ->
                                    if (idx > 0) HorizontalDivider(color = CuidoBorder)
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "${al.userName} (${al.userRole}) · ${al.detectedReason}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CuidoDanger
                                        )
                                        Text(
                                            text = "${al.userEmail} · ${al.conversationType} (${al.conversationId}) · ${al.platform} · ${al.createdAt}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CuidoInkMuted
                                        )
                                        Text(
                                            text = "«${al.messageText}»",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CuidoInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            LegalAndAccountActionsSection(
                userEmail = user.correo,
                isCaregiver = false,
                onOpenLegalDoc = onOpenLegalDoc,
                onSignOut = onSignOut,
                onDeleteAccount = onDeleteAccount
            )
        }

        item {
            CuidoCleanFooter()
        }
    }
}

@Composable
private fun AdminStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = CuidoWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CuidoBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CuidoTrustGreen, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = CuidoInkMuted, maxLines = 1)
        }
    }
}

@Composable
private fun AdminPaymentAccountsCard(
    paymentSettings: PaymentSettings,
    onCompressQrImage: (Uri, ImageCompressionPreset, (String?) -> Unit) -> Unit,
    onSave: (PaymentSettings) -> Unit
) {
    var nequiLlave by remember(paymentSettings) { mutableStateOf(paymentSettings.nequiLlave) }
    var nequiQr by remember(paymentSettings) { mutableStateOf(paymentSettings.nequiQrUrl) }
    var nuLlave by remember(paymentSettings) { mutableStateOf(paymentSettings.nuLlave) }
    var nuQr by remember(paymentSettings) { mutableStateOf(paymentSettings.nuQrUrl) }
    var bancolombiaLlave by remember(paymentSettings) { mutableStateOf(paymentSettings.bancolombiaLlave) }
    var bancolombiaQr by remember(paymentSettings) { mutableStateOf(paymentSettings.bancolombiaQrUrl) }

    val nequiQrPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onCompressQrImage(uri, ImageCompressionPreset.RECEIPT) { path -> if (path != null) nequiQr = path }
    }
    val nuQrPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onCompressQrImage(uri, ImageCompressionPreset.RECEIPT) { path -> if (path != null) nuQr = path }
    }
    val bcoQrPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onCompressQrImage(uri, ImageCompressionPreset.RECEIPT) { path -> if (path != null) bancolombiaQr = path }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
        border = BorderStroke(1.dp, CuidoBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = CuidoTrustGreen)
                Text("Cuentas de recaudo Cuido (Nequi, Nu, Bancolombia)", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
            }
            Text(
                text = "Configura aquí los QR y llaves oficiales de Cuido. Al guardar nunca se cierra tu sesión.",
                style = MaterialTheme.typography.bodySmall,
                color = CuidoInkMuted
            )

            OutlinedTextField(
                value = nequiLlave,
                onValueChange = { nequiLlave = it },
                label = { Text("Nequi (celular / llave Cuido)") },
                singleLine = true,
                colors = cuidoFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(onClick = { nequiQrPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                Text(if (nequiQr.isNullOrBlank()) "Subir imagen QR Nequi" else "QR Nequi cargado ✓ (Cambiar)")
            }

            OutlinedTextField(
                value = nuLlave,
                onValueChange = { nuLlave = it },
                label = { Text("Nu Colombia (llave / cuenta)") },
                singleLine = true,
                colors = cuidoFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(onClick = { nuQrPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                Text(if (nuQr.isNullOrBlank()) "Subir imagen QR Nu" else "QR Nu cargado ✓ (Cambiar)")
            }

            OutlinedTextField(
                value = bancolombiaLlave,
                onValueChange = { bancolombiaLlave = it },
                label = { Text("Bancolombia (llave / ahorros cuando el banco entregue cuenta)") },
                singleLine = true,
                colors = cuidoFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(onClick = { bcoQrPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                Text(if (bancolombiaQr.isNullOrBlank()) "Subir imagen QR Bancolombia" else "QR Bancolombia cargado ✓ (Cambiar)")
            }

            Button(
                onClick = {
                    onSave(
                        paymentSettings.copy(
                            nequiLlave = nequiLlave.trim(),
                            nequiQrUrl = nequiQr,
                            nuLlave = nuLlave.trim(),
                            nuQrUrl = nuQr,
                            bancolombiaLlave = bancolombiaLlave.trim(),
                            bancolombiaQrUrl = bancolombiaQr
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_save_payment_settings_btn")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Guardar cuentas de pago", fontWeight = FontWeight.Bold)
            }
        }
    }
}
