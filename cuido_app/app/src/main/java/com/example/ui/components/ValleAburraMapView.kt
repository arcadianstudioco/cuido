package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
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
import com.example.data.DemoData
import com.example.model.Caregiver
import com.example.model.CopFormatter
import com.example.model.Favorite
import com.example.model.Review
import com.example.model.ValleAburraCoordinates
import com.example.ui.theme.CuidoBorder
import com.example.ui.theme.CuidoCoral
import com.example.ui.theme.CuidoCoralSoft
import com.example.ui.theme.CuidoInk
import com.example.ui.theme.CuidoInkMuted
import com.example.ui.theme.CuidoTrustGreen
import com.example.ui.theme.CuidoTrustGreenSoft
import com.example.ui.theme.CuidoWhite
import kotlin.math.roundToInt

@Composable
fun ValleAburraInteractiveMap(
    caregivers: List<Caregiver>,
    reviews: List<Review>,
    favorites: List<Favorite>,
    currentUserId: String?,
    selectedZone: String,
    onSelectZone: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCaregiverClick: (Caregiver) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCaregiverId by remember { mutableStateOf(caregivers.firstOrNull()?.id) }
    var zoomScale by remember { mutableFloatStateOf(1.15f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(caregivers) {
        if (caregivers.none { it.id == selectedCaregiverId }) {
            selectedCaregiverId = caregivers.firstOrNull()?.id
        }
    }

    val selectedCaregiver = caregivers.find { it.id == selectedCaregiverId } ?: caregivers.firstOrNull()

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

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick focus chips for Medellín & Valle de Aburrá sectors
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                val allSelected = selectedZone == "Todas"
                Surface(
                    onClick = {
                        onSelectZone("Todas")
                        zoomScale = 1.05f
                        panOffset = Offset.Zero
                    },
                    shape = RoundedCornerShape(50),
                    color = if (allSelected) CuidoTrustGreen else CuidoWhite,
                    border = BorderStroke(1.dp, if (allSelected) CuidoTrustGreen else CuidoBorder),
                    modifier = Modifier.testTag("map_zone_Todas")
                ) {
                    Text(
                        text = "Todo el Valle",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (allSelected) CuidoWhite else CuidoInk,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                    )
                }
            }
            items(ValleAburraCoordinates.zoneAnchors) { anchor ->
                val isSelected = selectedZone.equals(anchor.name, ignoreCase = true)
                Surface(
                    onClick = {
                        onSelectZone(anchor.name)
                        zoomScale = 1.45f
                        panOffset = Offset.Zero
                    },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) CuidoCoral else CuidoWhite,
                    border = BorderStroke(1.dp, if (isSelected) CuidoCoral else CuidoBorder),
                    modifier = Modifier.testTag("map_zone_${anchor.name}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = if (isSelected) CuidoWhite else CuidoCoral,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = anchor.name,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isSelected) CuidoWhite else CuidoInk
                        )
                    }
                }
            }
        }

        // Interactive Canvas Map Container
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(440.dp)
                .testTag("interactive_map_card"),
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.dp, CuidoBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EEE6))
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(26.dp))
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            zoomScale = (zoomScale * zoom).coerceIn(0.95f, 2.8f)
                            val maxPanX = size.width * 0.55f
                            val maxPanY = size.height * 0.55f
                            panOffset = Offset(
                                x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                            )
                        }
                    }
            ) {
                val density = LocalDensity.current
                val widthPx = with(density) { maxWidth.toPx() }
                val heightPx = with(density) { maxHeight.toPx() }

                // Base geographic vector layer: Valle de Aburrá terrain, parks, roads, Río Medellín & Metro
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = Color(0xFFF5EFE6))

                    // Subtle urban block grid
                    val gridStep = 44.dp.toPx() * zoomScale.coerceAtMost(1.8f)
                    val offsetGridX = ((panOffset.x % gridStep) + gridStep) % gridStep
                    val offsetGridY = ((panOffset.y % gridStep) + gridStep) % gridStep
                    var gx = offsetGridX - gridStep
                    while (gx < size.width + gridStep) {
                        drawLine(
                            color = Color(0xFFE7DFD3),
                            start = Offset(gx, 0f),
                            end = Offset(gx, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                        gx += gridStep
                    }
                    var gy = offsetGridY - gridStep
                    while (gy < size.height + gridStep) {
                        drawLine(
                            color = Color(0xFFE7DFD3),
                            start = Offset(0f, gy),
                            end = Offset(size.width, gy),
                            strokeWidth = 1.dp.toPx()
                        )
                        gy += gridStep
                    }

                    // Parks & green hills (Cerro El Volador, Cerro Nutibara, Parque Envigado, Laderas)
                    val parks = listOf(
                        Triple(6.2575, -75.5815, 28.dp.toPx()), // Cerro El Volador
                        Triple(6.2360, -75.5795, 22.dp.toPx()), // Cerro Nutibara
                        Triple(6.2458, -75.5955, 16.dp.toPx()), // Primer Parque Laureles
                        Triple(6.2040, -75.5630, 32.dp.toPx()), // Parque Poblado / Laderas
                        Triple(6.1680, -75.5835, 24.dp.toPx()), // Parque Envigado / Esmeraldal
                        Triple(6.1485, -75.6130, 22.dp.toPx())  // Zona verde Sabaneta
                    )
                    parks.forEach { (pLat, pLng, radius) ->
                        val p = projectLatLng(pLat, pLng, size.width, size.height)
                        drawCircle(
                            color = Color(0xFFD9EBCD),
                            radius = radius * zoomScale,
                            center = p
                        )
                        drawCircle(
                            color = Color(0xFFC2DCB1),
                            radius = radius * zoomScale,
                            center = p,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }

                    // Major east-west avenues (San Juan, La 33, Calle 10, Envigado Cll 37 Sur)
                    val horizontalRoads = listOf(
                        Pair(6.2470 to -75.6250, 6.2465 to -75.5550),
                        Pair(6.2365 to -75.6220, 6.2355 to -75.5580),
                        Pair(6.2100 to -75.6180, 6.2085 to -75.5540),
                        Pair(6.1720 to -75.6250, 6.1710 to -75.5680),
                        Pair(6.1520 to -75.6250, 6.1510 to -75.5820)
                    )
                    horizontalRoads.forEach { (startGeo, endGeo) ->
                        val p1 = projectLatLng(startGeo.first, startGeo.second, size.width, size.height)
                        val p2 = projectLatLng(endGeo.first, endGeo.second, size.width, size.height)
                        drawLine(
                            color = Color(0xFFFFFFFF),
                            start = p1,
                            end = p2,
                            strokeWidth = 5.dp.toPx() * zoomScale.coerceAtMost(1.6f),
                            cap = StrokeCap.Round
                        )
                    }

                    // Major north-south corridors (Av. 80 & Av. El Poblado / Las Vegas)
                    val av80Points = listOf(
                        6.2620 to -75.5960,
                        6.2450 to -75.5985,
                        6.2280 to -75.6035,
                        6.1980 to -75.6060
                    ).map { projectLatLng(it.first, it.second, size.width, size.height) }

                    val avPobladoPoints = listOf(
                        6.2480 to -75.5715,
                        6.2180 to -75.5705,
                        6.1960 to -75.5765,
                        6.1700 to -75.5875,
                        6.1510 to -75.6110
                    ).map { projectLatLng(it.first, it.second, size.width, size.height) }

                    listOf(av80Points, avPobladoPoints).forEach { pts ->
                        val roadPath = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                        }
                        drawPath(
                            path = roadPath,
                            color = Color(0xFFFFFFFF),
                            style = Stroke(
                                width = 6.dp.toPx() * zoomScale.coerceAtMost(1.6f),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // Río Medellín running from Sabaneta northwards
                    val riverGeo = listOf(
                        6.1380 to -75.6220,
                        6.1560 to -75.6120,
                        6.1740 to -75.5990,
                        6.1950 to -75.5860,
                        6.2160 to -75.5790,
                        6.2380 to -75.5760,
                        6.2640 to -75.5720
                    ).map { projectLatLng(it.first, it.second, size.width, size.height) }

                    val riverPath = Path().apply {
                        moveTo(riverGeo.first().x, riverGeo.first().y)
                        for (i in 1 until riverGeo.size) {
                            val prev = riverGeo[i - 1]
                            val curr = riverGeo[i]
                            val mid = Offset((prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
                            quadraticTo(prev.x, prev.y, mid.x, mid.y)
                        }
                        lineTo(riverGeo.last().x, riverGeo.last().y)
                    }
                    drawPath(
                        path = riverPath,
                        color = Color(0xFFB3DDF2),
                        style = Stroke(
                            width = 11.dp.toPx() * zoomScale.coerceAtMost(1.6f),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Subtle Metro Línea A dashed line parallel to river
                    val metroPath = Path().apply {
                        val offsetX = 7.dp.toPx() * zoomScale
                        moveTo(riverGeo.first().x + offsetX, riverGeo.first().y)
                        for (i in 1 until riverGeo.size) {
                            lineTo(riverGeo[i].x + offsetX, riverGeo[i].y)
                        }
                    }
                    drawPath(
                        path = metroPath,
                        color = CuidoTrustGreen.copy(alpha = 0.45f),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        )
                    )
                }

                // Neighborhood & city zone labels
                ValleAburraCoordinates.zoneAnchors.forEach { anchor ->
                    val pos = projectLatLng(anchor.lat, anchor.lng, widthPx, heightPx)
                    Text(
                        text = anchor.name.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = CuidoInkMuted.copy(alpha = 0.72f),
                        modifier = Modifier.offset {
                            IntOffset(
                                x = (pos.x - 38.dp.toPx()).roundToInt(),
                                y = (pos.y + 16.dp.toPx()).roundToInt()
                            )
                        }
                    )
                }

                // Caregiver exact-location pins
                caregivers.forEach { cg ->
                    val isSelected = cg.id == selectedCaregiver?.id
                    val pos = projectLatLng(cg.latitud, cg.longitud, widthPx, heightPx)
                    val pinScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.12f else 1f,
                        animationSpec = spring(dampingRatio = 0.65f),
                        label = "pinScale"
                    )

                    Box(
                        modifier = Modifier
                            .zIndex(if (isSelected) 10f else 1f)
                            .offset {
                                IntOffset(
                                    x = (pos.x - 46.dp.toPx()).roundToInt(),
                                    y = (pos.y - 24.dp.toPx()).roundToInt()
                                )
                            }
                            .scale(pinScale)
                    ) {
                        CaregiverMapPin(
                            caregiver = cg,
                            selected = isSelected,
                            onClick = { selectedCaregiverId = cg.id }
                        )
                    }
                }

                // Top status pill ("X cuidadores en el mapa")
                Surface(
                    color = CuidoWhite.copy(alpha = 0.95f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, CuidoBorder),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = CuidoCoral,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${caregivers.size} ubicaciones en Valle de Aburrá",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = CuidoInk
                        )
                    }
                }

                // Map zoom & recenter controls (48dp touch targets)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MapControlButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Acercar mapa",
                        testTag = "map_zoom_in",
                        onClick = { zoomScale = (zoomScale + 0.3f).coerceAtMost(2.8f) }
                    )
                    MapControlButton(
                        icon = Icons.Rounded.Remove,
                        contentDescription = "Alejar mapa",
                        testTag = "map_zoom_out",
                        onClick = { zoomScale = (zoomScale - 0.3f).coerceAtLeast(0.95f) }
                    )
                    MapControlButton(
                        icon = Icons.Rounded.MyLocation,
                        contentDescription = "Centrar Valle de Aburrá",
                        testTag = "map_recenter",
                        onClick = {
                            zoomScale = 1.15f
                            panOffset = Offset.Zero
                        }
                    )
                }

                // Empty state inside map when filters return 0 caregivers
                if (caregivers.isEmpty()) {
                    Surface(
                        color = CuidoWhite.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, CuidoBorder),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pets,
                                contentDescription = null,
                                tint = CuidoCoral,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = "Sin ubicaciones para estos filtros",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CuidoInk
                            )
                            Text(
                                text = "Amplía el rango de precio o cambia de zona para ver cuidadores en el mapa.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInkMuted
                            )
                        }
                    }
                }
            }
        }

        // Selected Caregiver Detailed Map Preview Card
        AnimatedVisibility(
            visible = selectedCaregiver != null,
            enter = fadeIn() + slideInVertically { it / 3 }
        ) {
            selectedCaregiver?.let { cg ->
                val cgReviews = reviews.filter { it.cuidadorId == cg.id }
                val isFav = favorites.any {
                    it.cuidadorId == cg.id &&
                        it.clienteId == (currentUserId ?: DemoData.demoClientProfile.id)
                }
                MapSelectedCaregiverCard(
                    caregiver = cg,
                    reviewCount = cgReviews.size,
                    isFavorite = isFav,
                    onToggleFavorite = { onToggleFavorite(cg.id) },
                    onOpenProfile = { onCaregiverClick(cg) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun CaregiverMapPin(
    caregiver: Caregiver,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag("map_pin_${caregiver.id}")
    ) {
        Surface(
            color = if (selected) CuidoCoral else CuidoWhite,
            shape = RoundedCornerShape(50),
            border = BorderStroke(
                1.5.dp,
                if (selected) CuidoWhite else CuidoInk.copy(alpha = 0.16f)
            ),
            shadowElevation = if (selected) 8.dp else 4.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                AvatarCircle(
                    localUri = caregiver.fotoLocalUri,
                    fallbackRes = if (caregiver.fotoLocalUri.isNullOrBlank() && !caregiver.esEjemplo) null else caregiver.avatarRes,
                    nameForInitial = caregiver.nombre,
                    size = 20.dp,
                    contentDescription = caregiver.nombre
                )
                Text(
                    text = CopFormatter.formatCompact(caregiver.precioMinimoCop),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) CuidoWhite else CuidoInk
                )
            }
        }
        // Small pointer stem
        Box(
            modifier = Modifier
                .size(width = 8.dp, height = 5.dp)
                .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                .background(if (selected) CuidoCoral else CuidoWhite)
        )
    }
}

@Composable
private fun MapControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = CuidoWhite.copy(alpha = 0.96f),
        shape = CircleShape,
        border = BorderStroke(1.dp, CuidoBorder),
        shadowElevation = 3.dp,
        modifier = Modifier.size(48.dp)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .fillMaxSize()
                .testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = CuidoInk,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun MapSelectedCaregiverCard(
    caregiver: Caregiver,
    reviewCount: Int,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenProfile)
            .testTag("map_preview_card_${caregiver.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
        border = BorderStroke(1.dp, CuidoBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(86.dp)) {
                    CaregiverPhoto(
                        localUri = caregiver.bannerUris.firstOrNull(),
                        fallbackRes = caregiver.fotoPrincipalRes,
                        contentDescription = caregiver.nombre,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp))
                    )
                    AvatarCircle(
                        localUri = caregiver.fotoLocalUri,
                        fallbackRes = if (caregiver.fotoLocalUri.isNullOrBlank() && !caregiver.esEjemplo) null else caregiver.avatarRes,
                        nameForInitial = caregiver.nombre,
                        size = 34.dp,
                        contentDescription = "Foto de ${caregiver.nombre}",
                        borderWidth = 2.dp,
                        borderColor = CuidoWhite,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 4.dp, y = 4.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = caregiver.nombre,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CuidoInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (caregiver.esEjemplo) {
                            Surface(color = CuidoCoralSoft, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "Ejemplo",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CuidoCoral,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "${caregiver.categoria.label} · ${caregiver.especialidad}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CuidoInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = CuidoTrustGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = caregiver.ubicacionExacta.ifBlank { caregiver.zona },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = CuidoTrustGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StarRatingBadge(
                            rating = caregiver.calificacionPromedio,
                            reviewCount = reviewCount
                        )
                        Text(
                            text = ValleAburraCoordinates.formatLatLng(caregiver.latitud, caregiver.longitud),
                            style = MaterialTheme.typography.labelSmall,
                            color = CuidoInkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Guardar favorito",
                        tint = if (isFavorite) CuidoCoral else CuidoInkMuted
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Desde ${CopFormatter.format(caregiver.precioMinimoCop)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CuidoInk
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = CuidoTrustGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${caregiver.anosExperiencia} años exp. · Máx. ${caregiver.maxPerrosLeyKiara} perros",
                            style = MaterialTheme.typography.labelSmall,
                            color = CuidoTrustGreen
                        )
                    }
                }

                Button(
                    onClick = onOpenProfile,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("map_open_profile_${caregiver.id}")
                ) {
                    Text("Ver perfil", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
