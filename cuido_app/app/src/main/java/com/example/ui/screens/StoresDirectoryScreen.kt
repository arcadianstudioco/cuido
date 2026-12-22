package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.model.AlliedStore
import com.example.model.CopFormatter
import com.example.model.StoreCategory
import com.example.model.StorePlan
import com.example.model.ValleAburraCoordinates
import com.example.ui.components.CaregiverPhoto
import com.example.ui.components.CuidoCleanFooter
import com.example.ui.components.CuidoLogo
import com.example.ui.theme.CuidoAmber
import com.example.ui.theme.CuidoBorder
import com.example.ui.theme.CuidoCoral
import com.example.ui.theme.CuidoCoralSoft
import com.example.ui.theme.CuidoCream
import com.example.ui.theme.CuidoInk
import com.example.ui.theme.CuidoInkMuted
import com.example.ui.theme.CuidoTrustGreen
import com.example.ui.theme.CuidoTrustGreenSoft
import com.example.ui.theme.CuidoWhite
import kotlin.math.roundToInt

private val STORE_ZONES = listOf("Todas", "Medellín", "Itagüí", "Laureles", "El Poblado", "Belén")

@Composable
fun StoresDirectoryScreen(
    stores: List<AlliedStore>,
    searchQuery: String,
    selectedZone: String,
    selectedCategory: StoreCategory,
    onSearchQueryChange: (String) -> Unit,
    onSelectZone: (String) -> Unit,
    onSelectCategory: (StoreCategory) -> Unit,
    onOpenStore: (AlliedStore) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMap by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CuidoCream),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Search
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CuidoLogo(fontSizeSp = 24)
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = CuidoTrustGreenSoft,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(15.dp))
                            Text(
                                text = "Tiendas aliadas",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CuidoTrustGreen,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Tiendas en Medellín e Itagüí",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CuidoInk
                    )
                    Text(
                        text = "Alimentos, accesorios, veterinarias y peluquería con ubicación y contacto directo por Chat Cuido.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CuidoInkMuted
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Buscar tienda, alimento, sector o zona...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = CuidoCoral) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Limpiar búsqueda", tint = CuidoInkMuted)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CuidoWhite,
                        unfocusedContainerColor = CuidoWhite,
                        focusedBorderColor = CuidoCoral,
                        unfocusedBorderColor = CuidoBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stores_search_input")
                )
            }
        }

        // Zone Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(STORE_ZONES) { zone ->
                    val selected = selectedZone.equals(zone, ignoreCase = true)
                    Surface(
                        onClick = { onSelectZone(zone) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) CuidoTrustGreen else CuidoWhite,
                        border = BorderStroke(1.dp, if (selected) CuidoTrustGreen else CuidoBorder),
                        modifier = Modifier.testTag("store_zone_$zone")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (zone != "Todas") {
                                Icon(
                                    Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = if (selected) CuidoWhite else CuidoTrustGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = zone,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) CuidoWhite else CuidoInk
                            )
                        }
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(StoreCategory.entries) { cat ->
                    val selected = selectedCategory == cat
                    Surface(
                        onClick = { onSelectCategory(cat) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) CuidoCoralSoft else CuidoWhite,
                        border = BorderStroke(1.dp, if (selected) CuidoCoral else CuidoBorder),
                        modifier = Modifier.testTag("store_cat_${cat.dbValue}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = cat.label,
                                tint = if (selected) CuidoCoral else CuidoInkMuted,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) CuidoCoral else CuidoInk
                            )
                        }
                    }
                }
            }
        }

        // Header count + Lista / Mapa toggle
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${stores.size} tienda(s) disponible(s)",
                    style = MaterialTheme.typography.titleMedium,
                    color = CuidoInk,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CuidoWhite,
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        StoreViewToggleChip(
                            label = "Lista",
                            icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                            selected = !showMap,
                            onClick = { showMap = false },
                            testTag = "stores_toggle_list"
                        )
                        StoreViewToggleChip(
                            label = "Mapa",
                            icon = Icons.Rounded.Map,
                            selected = showMap,
                            onClick = { showMap = true },
                            testTag = "stores_toggle_map"
                        )
                    }
                }
            }
        }

        if (showMap) {
            item {
                StoresLocationMap(
                    stores = stores,
                    onOpenStore = onOpenStore,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        } else if (stores.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(36.dp))
                        Text("No hay tiendas con esos filtros", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                        Text(
                            text = "Prueba cambiando de zona o seleccionando todas las categorías.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInkMuted
                        )
                    }
                }
            }
        } else {
            items(stores, key = { it.id }) { store ->
                AlliedStoreCard(
                    store = store,
                    onOpenStore = { onOpenStore(store) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        item {
            CuidoCleanFooter()
        }
    }
}

@Composable
private fun StoreViewToggleChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) CuidoInk else Color.Transparent,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) CuidoWhite else CuidoInkMuted,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) CuidoWhite else CuidoInk,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun StorePlanBadge(plan: StorePlan, modifier: Modifier = Modifier) {
    val bg = when (plan) {
        StorePlan.PREMIUM -> CuidoCoral
        StorePlan.DESTACADO -> CuidoTrustGreen
        StorePlan.BASICO -> CuidoWhite.copy(alpha = 0.94f)
    }
    val fg = when (plan) {
        StorePlan.PREMIUM, StorePlan.DESTACADO -> CuidoWhite
        StorePlan.BASICO -> CuidoInk
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        border = if (plan == StorePlan.BASICO) BorderStroke(1.dp, CuidoBorder) else null,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (plan == StorePlan.PREMIUM) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CuidoAmber, modifier = Modifier.size(13.dp))
            } else if (plan == StorePlan.DESTACADO) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = CuidoWhite, modifier = Modifier.size(13.dp))
            }
            Text(
                text = plan.badgeText,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = fg,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun AlliedStoreCard(
    store: AlliedStore,
    onOpenStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenStore)
            .testTag("store_card_${store.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
        border = BorderStroke(
            width = if (store.plan == StorePlan.PREMIUM) 1.5.dp else 1.dp,
            color = if (store.plan == StorePlan.PREMIUM) CuidoCoral.copy(alpha = 0.5f) else CuidoBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                CaregiverPhoto(
                    localUri = store.fotoUrl,
                    fallbackRes = store.fotoRes,
                    contentDescription = "Foto de ${store.nombre}",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = store.nombre,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = CuidoInk
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(16.dp))
                        Text(
                            text = listOf(store.sector, store.zona, store.direccion).filter { it.isNotBlank() }.joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = CuidoTrustGreen,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onOpenStore,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("view_store_button_${store.id}")
                    ) {
                        Text("Ver tienda", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun StoresLocationMap(
    stores: List<AlliedStore>,
    onOpenStore: (AlliedStore) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedStoreId by remember { mutableStateOf(stores.firstOrNull()?.id) }
    var zoomScale by remember { mutableFloatStateOf(1.1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(stores) {
        if (stores.none { it.id == selectedStoreId }) {
            selectedStoreId = stores.firstOrNull()?.id
        }
    }
    val selectedStore = stores.find { it.id == selectedStoreId } ?: stores.firstOrNull()

    fun projectLatLng(lat: Double, lng: Double, widthPx: Float, heightPx: Float): Offset {
        val normX = ((lng - ValleAburraCoordinates.MIN_LNG) /
            (ValleAburraCoordinates.MAX_LNG - ValleAburraCoordinates.MIN_LNG)).toFloat()
        val normY = (1.0 - (lat - ValleAburraCoordinates.MIN_LAT) /
            (ValleAburraCoordinates.MAX_LAT - ValleAburraCoordinates.MIN_LAT)).toFloat()
        val padX = widthPx * 0.1f
        val padY = heightPx * 0.1f
        val baseX = padX + normX * (widthPx - padX * 2f)
        val baseY = padY + normY * (heightPx - padY * 2f)
        val cx = widthPx / 2f
        val cy = heightPx / 2f
        return Offset(
            x = cx + (baseX - cx) * zoomScale + panOffset.x,
            y = cy + (baseY - cy) * zoomScale + panOffset.y
        )
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .testTag("stores_map_card"),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, CuidoBorder),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EEE6))
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            zoomScale = (zoomScale * zoom).coerceIn(0.95f, 2.5f)
                            panOffset = Offset(
                                x = (panOffset.x + pan.x).coerceIn(-size.width * 0.5f, size.width * 0.5f),
                                y = (panOffset.y + pan.y).coerceIn(-size.height * 0.5f, size.height * 0.5f)
                            )
                        }
                    }
            ) {
                val density = LocalDensity.current
                val widthPx = with(density) { maxWidth.toPx() }
                val heightPx = with(density) { maxHeight.toPx() }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = Color(0xFFF5EFE6))
                    val riverGeo = listOf(
                        6.1380 to -75.6220,
                        6.1740 to -75.5990,
                        6.2160 to -75.5790,
                        6.2640 to -75.5720
                    ).map { projectLatLng(it.first, it.second, size.width, size.height) }
                    val riverPath = Path().apply {
                        moveTo(riverGeo.first().x, riverGeo.first().y)
                        for (i in 1 until riverGeo.size) lineTo(riverGeo[i].x, riverGeo[i].y)
                    }
                    drawPath(
                        path = riverPath,
                        color = Color(0xFFB3DDF2),
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                ValleAburraCoordinates.zoneAnchors.forEach { anchor ->
                    val pos = projectLatLng(anchor.lat, anchor.lng, widthPx, heightPx)
                    Text(
                        text = anchor.name.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CuidoInkMuted.copy(alpha = 0.72f),
                        modifier = Modifier.offset {
                            IntOffset((pos.x - 32.dp.toPx()).roundToInt(), (pos.y + 14.dp.toPx()).roundToInt())
                        }
                    )
                }

                stores.forEach { st ->
                    val isSelected = st.id == selectedStore?.id
                    val pos = projectLatLng(st.latitud, st.longitud, widthPx, heightPx)
                    Surface(
                        onClick = { selectedStoreId = st.id },
                        color = if (isSelected) CuidoCoral else CuidoWhite,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.5.dp, if (isSelected) CuidoWhite else CuidoTrustGreen),
                        shadowElevation = if (isSelected) 7.dp else 3.dp,
                        modifier = Modifier
                            .zIndex(if (isSelected) 10f else 1f)
                            .offset {
                                IntOffset((pos.x - 42.dp.toPx()).roundToInt(), (pos.y - 18.dp.toPx()).roundToInt())
                            }
                            .testTag("store_map_pin_${st.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Storefront,
                                contentDescription = st.nombre,
                                tint = if (isSelected) CuidoWhite else CuidoTrustGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = st.sector.ifBlank { st.zona },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) CuidoWhite else CuidoInk
                            )
                        }
                    }
                }

                Surface(
                    color = CuidoWhite.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, CuidoBorder),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${stores.size} ubicaciones en Medellín e Itagüí",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = CuidoInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        if (selectedStore != null) {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenStore(selectedStore) },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CaregiverPhoto(
                        localUri = selectedStore.fotoUrl,
                        fallbackRes = selectedStore.fotoRes,
                        contentDescription = selectedStore.nombre,
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        StorePlanBadge(plan = selectedStore.plan)
                        Text(selectedStore.nombre, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                        Text("${selectedStore.sector}, ${selectedStore.zona} · ${selectedStore.direccion}", style = MaterialTheme.typography.bodySmall, color = CuidoTrustGreen, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = { onOpenStore(selectedStore) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Ver", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
