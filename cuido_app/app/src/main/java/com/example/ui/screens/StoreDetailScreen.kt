package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AlliedStore
import com.example.model.CopFormatter
import com.example.model.StoreProduct
import com.example.ui.components.CaregiverPhoto
import com.example.ui.components.CuidoAuthRequiredBottomSheet
import com.example.ui.components.CuidoCleanFooter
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreDetailScreen(
    store: AlliedStore,
    isUserSignedIn: Boolean,
    isStoreOwner: Boolean,
    onBack: () -> Unit,
    onOpenStoreChat: (draftMessage: String?) -> Unit,
    onRequireAuthLogin: () -> Unit,
    onRequireAuthRegister: () -> Unit,
    onGoToEditProducts: () -> Unit
) {
    val context = LocalContext.current
    var selectedProduct by remember { mutableStateOf<StoreProduct?>(null) }
    var showAuthSheet by remember { mutableStateOf(false) }
    var pendingDraftMessage by remember { mutableStateOf<String?>(null) }

    BackHandler {
        if (selectedProduct != null) {
            selectedProduct = null
        } else {
            onBack()
        }
    }

    fun triggerStoreChat(draft: String?) {
        if (!isUserSignedIn) {
            pendingDraftMessage = draft
            showAuthSheet = true
        } else {
            onOpenStoreChat(draft)
        }
    }

    fun openMaps() {
        val query = Uri.encode("${store.nombre}, ${store.direccion}, ${store.sector}, ${store.zona}")
        val geoUri = Uri.parse("geo:${store.latitud},${store.longitud}?q=$query")
        val intent = Intent(Intent.ACTION_VIEW, geoUri)
        runCatching { context.startActivity(intent) }.onFailure {
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
        }
    }

    val productPage = selectedProduct
    if (productPage != null) {
        StoreProductFullPage(
            store = store,
            product = productPage,
            onBack = { selectedProduct = null },
            onAskAboutProduct = {
                val msg = "Hola ${store.nombre}, ¿tienen ${productPage.nombre} (${productPage.presentacion}) a ${CopFormatter.format(productPage.precioCop)}? Guárdeme uno, que voy de camino."
                triggerStoreChat(msg)
            },
            onDirections = ::openMaps
        )
    } else {
        Scaffold(
            containerColor = CuidoCream,
            topBar = {
                Surface(color = CuidoWhite, shadowElevation = 2.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(44.dp).testTag("store_detail_back")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = CuidoInk)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = store.nombre,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CuidoInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${store.sector}, ${store.zona}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoTrustGreen,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        StorePlanBadge(plan = store.plan)
                    }
                }
            },
            bottomBar = {
                Surface(
                    color = CuidoWhite,
                    shadowElevation = 12.dp,
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isStoreOwner) {
                            Button(
                                onClick = onGoToEditProducts,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                                modifier = Modifier.fillMaxWidth().height(54.dp)
                            ) {
                                Text("Editar mis productos y tienda", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { triggerStoreChat(null) },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("store_chat_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Escribir a la tienda por Chat Cuido", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            val visibleProducts = remember(store.products) { store.products.filter { it.activo } }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero grande de la tienda
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(235.dp)
                    ) {
                        CaregiverPhoto(
                            localUri = store.fotoUrl,
                            fallbackRes = store.fotoRes,
                            contentDescription = "Foto de ${store.nombre}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Tarjeta principal amplia estilo e-commerce
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                        border = BorderStroke(1.dp, CuidoBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(color = CuidoCoralSoft, shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = store.categoria.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CuidoCoral,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(color = CuidoTrustGreenSoft, shape = RoundedCornerShape(50)) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            if (store.haceDomicilios) Icons.Rounded.LocalShipping else Icons.Rounded.Storefront,
                                            contentDescription = null,
                                            tint = CuidoTrustGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = store.entregaSummary,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = CuidoTrustGreen
                                        )
                                    }
                                }
                            }

                            Text(store.nombre, style = MaterialTheme.typography.displaySmall, color = CuidoInk)
                            Text(store.descripcion, style = MaterialTheme.typography.bodyLarge, color = CuidoInkMuted)

                            HorizontalDivider(color = CuidoBorder)

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "${store.direccion} · ${store.sector}, ${store.zona}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CuidoInk
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(18.dp))
                                Text(store.horario, style = MaterialTheme.typography.bodyMedium, color = CuidoInkMuted)
                            }

                            OutlinedButton(
                                onClick = ::openMaps,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CuidoCoral),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Directions, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Cómo llegar", color = CuidoCoral, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                // Qué vende y qué NO vende
                if (store.vende.isNotEmpty() || store.noVende.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                            border = BorderStroke(1.dp, CuidoBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (store.vende.isNotEmpty()) {
                                    Text("Qué vendemos", style = MaterialTheme.typography.titleMedium, color = CuidoTrustGreen)
                                    store.vende.forEach { itemText ->
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(16.dp))
                                            Text(itemText, style = MaterialTheme.typography.bodyMedium, color = CuidoInk)
                                        }
                                    }
                                }
                                if (store.noVende.isNotEmpty()) {
                                    HorizontalDivider(color = CuidoBorder)
                                    Text("Qué NO vende esta tienda", style = MaterialTheme.typography.titleMedium, color = CuidoDanger)
                                    store.noVende.forEach { itemText ->
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.Block, contentDescription = null, tint = CuidoDanger, modifier = Modifier.size(16.dp))
                                            Text(itemText, style = MaterialTheme.typography.bodyMedium, color = CuidoInkMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Cuadrícula de productos con foto visible y precio COP
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = CuidoCoral)
                            Text(
                                text = "Todo lo que vendemos (${visibleProducts.size})",
                                style = MaterialTheme.typography.headlineSmall,
                                color = CuidoInk
                            )
                        }
                        Text(
                            text = "Toca un producto para ver su ficha completa, fotos y preguntar por Chat Cuido.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInkMuted
                        )

                        if (visibleProducts.isEmpty()) {
                            Surface(
                                color = CuidoWhite,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, CuidoBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Esta tienda aún no ha agregado productos al catálogo. Escríbele por Chat Cuido para consultar.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CuidoInkMuted,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        } else {
                            visibleProducts.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    pair.forEach { product ->
                                        StoreProductGridCard(
                                            product = product,
                                            entregaSummary = store.entregaSummary,
                                            onClick = { selectedProduct = product },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    CuidoCleanFooter()
                }
            }
        }
    }

    if (showAuthSheet) {
        CuidoAuthRequiredBottomSheet(
            title = "Inicia sesión para escribir",
            message = "Para escribir a ${store.nombre} por Chat Cuido y apartar o consultar productos, debes registrarte como cliente o iniciar sesión.",
            onRegisterClient = onRequireAuthRegister,
            onSignIn = onRequireAuthLogin,
            onDismiss = { showAuthSheet = false }
        )
    }
}

@Composable
private fun StoreProductGridCard(
    product: StoreProduct,
    entregaSummary: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasPhoto = !product.fotoUrl.isNullOrBlank() || product.fallbackRes != null
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("store_product_card_${product.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
        border = BorderStroke(1.dp, CuidoBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                CaregiverPhoto(
                    localUri = product.fotoUrl,
                    fallbackRes = product.fallbackRes,
                    contentDescription = product.nombre,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (!hasPhoto) {
                    Surface(
                        color = CuidoDangerSoft,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                    ) {
                        Text(
                            text = "Sin foto",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CuidoDanger,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.nombre,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CuidoInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (product.presentacion.isNotBlank()) {
                    Text(
                        text = product.presentacion,
                        style = MaterialTheme.typography.labelSmall,
                        color = CuidoInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = CopFormatter.format(product.precioCop),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CuidoCoral
                )
                Surface(color = CuidoTrustGreenSoft, shape = RoundedCornerShape(50)) {
                    Text(
                        text = entregaSummary,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = CuidoTrustGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreProductFullPage(
    store: AlliedStore,
    product: StoreProduct,
    onBack: () -> Unit,
    onAskAboutProduct: () -> Unit,
    onDirections: () -> Unit
) {
    val hasPhoto = !product.fotoUrl.isNullOrBlank() || product.fallbackRes != null
    Scaffold(
        containerColor = CuidoCream,
        topBar = {
            Surface(color = CuidoWhite, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver a la tienda", tint = CuidoInk)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.nombre,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CuidoInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${store.nombre} · ${CopFormatter.format(product.precioCop)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoCoral,
                            maxLines = 1
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = CuidoWhite,
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Button(
                    onClick = onAskAboutProduct,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(54.dp)
                        .testTag("ask_product_chat_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Preguntar por este producto", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                ) {
                    CaregiverPhoto(
                        localUri = product.fotoUrl,
                        fallbackRes = product.fallbackRes,
                        contentDescription = product.nombre,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (!hasPhoto) {
                        Surface(
                            color = CuidoDangerSoft,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp)
                        ) {
                            Text(
                                text = "Sin foto",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = CuidoDanger,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(color = CuidoTrustGreenSoft, shape = RoundedCornerShape(50)) {
                            Text(
                                text = "${store.nombre} · ${store.entregaSummary}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = CuidoTrustGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Text(product.nombre, style = MaterialTheme.typography.headlineMedium, color = CuidoInk)
                        if (product.presentacion.isNotBlank()) {
                            Text(
                                text = "Presentación: ${product.presentacion}",
                                style = MaterialTheme.typography.titleSmall,
                                color = CuidoInkMuted
                            )
                        }
                        Text(
                            text = CopFormatter.format(product.precioCop),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = CuidoCoral
                        )
                        HorizontalDivider(color = CuidoBorder)
                        Text("Descripción del producto", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                        Text(
                            text = product.descripcion.ifBlank { "Disponible en ${store.nombre}. Escríbenos por Chat Cuido para confirmar existencias." },
                            style = MaterialTheme.typography.bodyLarge,
                            color = CuidoInkMuted
                        )
                        HorizontalDivider(color = CuidoBorder)
                        Text("Horario y ubicación", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                        Text("${store.horario}", style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted)
                        Text("${store.direccion} · ${store.sector}, ${store.zona}", style = MaterialTheme.typography.bodySmall, color = CuidoInk)
                        OutlinedButton(onClick = onDirections, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cómo llegar", maxLines = 1)
                        }
                    }
                }
            }

            item {
                CuidoCleanFooter()
            }
        }
    }
}
