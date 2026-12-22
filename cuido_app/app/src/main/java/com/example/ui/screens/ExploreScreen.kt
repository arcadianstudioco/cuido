package com.example.ui.screens

import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DemoData
import com.example.model.Caregiver
import com.example.model.CaregiverSortOrder
import com.example.model.CopFormatter
import com.example.model.Favorite
import com.example.model.PetPreference
import com.example.model.Review
import com.example.model.ServiceCategory
import com.example.model.VALLE_DE_ABURRA_ZONES
import com.example.ui.components.AvatarCircle
import com.example.ui.components.CaregiverPhoto
import com.example.ui.components.CuidoCleanFooter
import com.example.ui.components.CuidoLogo
import com.example.ui.components.CuidoVerifiedPawBadge
import com.example.ui.components.SearchFilterSheet
import com.example.ui.components.StarRatingBadge
import com.example.ui.components.ValleAburraInteractiveMap
import com.example.ui.theme.CuidoBorder
import com.example.ui.theme.CuidoCoral
import com.example.ui.theme.CuidoCoralSoft
import com.example.ui.theme.CuidoCream
import com.example.ui.theme.CuidoInk
import com.example.ui.theme.CuidoInkMuted
import com.example.ui.theme.CuidoTrustGreen
import com.example.ui.theme.CuidoTrustGreenSoft
import com.example.ui.theme.CuidoWhite
import com.example.viewmodel.ExploreFilterState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ExploreScreen(
    caregivers: List<Caregiver>,
    reviews: List<Review>,
    favorites: List<Favorite>,
    currentUserId: String?,
    filterState: ExploreFilterState,
    isSupabaseConnected: Boolean,
    onCategorySelected: (ServiceCategory) -> Unit,
    onApplySearchFilters: (zone: String, category: ServiceCategory, date: String, query: String) -> Unit,
    onApplyAdvancedFilters: (ExploreFilterState) -> Unit,
    onClearFilters: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCaregiverClick: (Caregiver) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSearchSheet by remember { mutableStateOf(false) }
    var showMapView by rememberSaveable { mutableStateOf(false) }

    val activeFilterCount = filterState.activeFilterCount

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(CuidoCream)
    ) {
        val isWide = maxWidth >= 680.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top bar: Cuido logo + Valle de Aburrá + backend badge
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CuidoLogo(fontSizeSp = 27)
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = if (isSupabaseConnected) CuidoTrustGreenSoft else CuidoWhite,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(
                                1.dp,
                                if (isSupabaseConnected) CuidoTrustGreen.copy(alpha = 0.3f) else CuidoBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = if (isSupabaseConnected) CuidoTrustGreen else CuidoCoral,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isSupabaseConnected) "Valle de Aburrá · Nube" else "Valle de Aburrá · Demo",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = CuidoInk,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // Airbnb Pill Search Bar
                    PillSearchBar(
                        filterState = filterState,
                        activeFilterCount = activeFilterCount,
                        onClick = { showSearchSheet = true }
                    )
                }
            }

            // 6-photo auto-sliding carousel (shown in List mode so Map stays front-and-center when toggled)
            if (!showMapView) {
                item {
                    ExploreHeroCarousel(
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            // Category icon filter row + Zone filter pills
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(ServiceCategory.entries) { category ->
                            val selected = filterState.selectedCategory == category
                            CategoryChipCard(
                                category = category,
                                selected = selected,
                                onClick = { onCategorySelected(category) }
                            )
                        }
                    }

                    // Zone filter pills (when in List mode; Map mode includes quick zone focus chips)
                    if (!showMapView) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(VALLE_DE_ABURRA_ZONES) { zone ->
                                val selected = filterState.selectedZone == zone
                                Surface(
                                    onClick = {
                                        onApplySearchFilters(
                                            zone,
                                            filterState.selectedCategory,
                                            filterState.selectedDate,
                                            filterState.searchQuery
                                        )
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) CuidoInk else CuidoWhite,
                                    border = BorderStroke(1.dp, if (selected) CuidoInk else CuidoBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("zone_chip_$zone")
                                ) {
                                    Text(
                                        text = if (zone == "Todas") "Todas las zonas" else zone,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) CuidoWhite else CuidoInk,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // View Mode Toggle (Lista / Mapa) + Advanced Filter Bar
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Segmented Lista / Mapa pill toggle
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CuidoWhite,
                            border = BorderStroke(1.dp, CuidoBorder),
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = { showMapView = false },
                                    shape = RoundedCornerShape(50),
                                    color = if (!showMapView) CuidoCoral else Color.Transparent,
                                    modifier = Modifier
                                        .height(40.dp)
                                        .testTag("explore_view_toggle_list")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ViewList,
                                            contentDescription = "Vista de lista",
                                            tint = if (!showMapView) CuidoWhite else CuidoInk,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Text(
                                            text = "Lista",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (!showMapView) CuidoWhite else CuidoInk,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                Surface(
                                    onClick = { showMapView = true },
                                    shape = RoundedCornerShape(50),
                                    color = if (showMapView) CuidoTrustGreen else Color.Transparent,
                                    modifier = Modifier
                                        .height(40.dp)
                                        .testTag("explore_view_toggle_map")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Map,
                                            contentDescription = "Vista de mapa",
                                            tint = if (showMapView) CuidoWhite else CuidoInk,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Text(
                                            text = "Mapa",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (showMapView) CuidoWhite else CuidoInk,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        // Advanced Filter Trigger Button
                        Surface(
                            onClick = { showSearchSheet = true },
                            shape = RoundedCornerShape(50),
                            color = if (activeFilterCount > 0) CuidoCoralSoft else CuidoWhite,
                            border = BorderStroke(
                                1.dp,
                                if (activeFilterCount > 0) CuidoCoral else CuidoBorder
                            ),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("explore_advanced_filter_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Filtro avanzado",
                                    tint = if (activeFilterCount > 0) CuidoCoral else CuidoInk,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (activeFilterCount > 0) {
                                        "Filtros ($activeFilterCount)"
                                    } else {
                                        "Filtro avanzado"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (activeFilterCount > 0) CuidoCoral else CuidoInk,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // Active Advanced Filter Summary Strip
                    val activeChips = buildList {
                        if (filterState.minPriceCop > 10000 || filterState.maxPriceCop < 70000) {
                            add("${CopFormatter.formatCompact(filterState.minPriceCop)}–${CopFormatter.formatCompact(filterState.maxPriceCop)}")
                        }
                        if (filterState.minRating > 0.0) {
                            add("${filterState.minRating}+ ★")
                        }
                        if (filterState.minExperienceYears > 0) {
                            add("${filterState.minExperienceYears}+ años exp.")
                        }
                        if (filterState.petPreference != PetPreference.TODOS) {
                            add(filterState.petPreference.label)
                        }
                        if (filterState.onlyFavorites) {
                            add("Solo favoritos")
                        }
                        if (filterState.sortOrder != CaregiverSortOrder.RECOMENDADOS) {
                            add(filterState.sortOrder.label)
                        }
                    }
                    if (activeChips.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(activeChips) { label ->
                                Surface(
                                    onClick = { showSearchSheet = true },
                                    shape = RoundedCornerShape(50),
                                    color = CuidoTrustGreenSoft,
                                    border = BorderStroke(1.dp, CuidoTrustGreen.copy(alpha = 0.25f))
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = CuidoTrustGreen,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            item {
                                Surface(
                                    onClick = onClearFilters,
                                    shape = RoundedCornerShape(50),
                                    color = CuidoCoralSoft
                                ) {
                                    Text(
                                        text = "Restablecer",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CuidoCoral,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (showMapView) "Mapa de cuidadores" else "Cuidadores cerca de ti",
                            style = MaterialTheme.typography.headlineSmall,
                            color = CuidoInk
                        )
                        Text(
                            text = if (showMapView) {
                                "${caregivers.size} ubicaciones exactas · Medellín y Valle de Aburrá"
                            } else {
                                "${caregivers.size} disponibles · Precios en pesos colombianos"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInkMuted
                        )
                    }
                    if (activeFilterCount > 0) {
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            onClick = onClearFilters,
                            shape = RoundedCornerShape(50),
                            color = CuidoCoralSoft
                        ) {
                            Text(
                                text = "Limpiar ($activeFilterCount)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = CuidoCoral,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Interactive Map View OR Caregiver List / Empty state
            if (showMapView) {
                item {
                    ValleAburraInteractiveMap(
                        caregivers = caregivers,
                        reviews = reviews,
                        favorites = favorites,
                        currentUserId = currentUserId,
                        selectedZone = filterState.selectedZone,
                        onSelectZone = { zone ->
                            onApplySearchFilters(
                                zone,
                                filterState.selectedCategory,
                                filterState.selectedDate,
                                filterState.searchQuery
                            )
                        },
                        onToggleFavorite = onToggleFavorite,
                        onCaregiverClick = onCaregiverClick
                    )
                }
            } else if (caregivers.isEmpty()) {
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
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = CuidoCoralSoft,
                                shape = CircleShape,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.Pets,
                                        contentDescription = null,
                                        tint = CuidoCoral,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Text(
                                text = "No encontramos cuidadores con esos filtros",
                                style = MaterialTheme.typography.titleMedium,
                                color = CuidoInk
                            )
                            Text(
                                text = "Prueba cambiando de zona, ampliando el precio máximo o mostrando todas las categorías.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CuidoInkMuted
                            )
                            Button(
                                onClick = onClearFilters,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral)
                            ) {
                                Text("Ver todos los cuidadores")
                            }
                        }
                    }
                }
            } else if (isWide) {
                val rows = caregivers.chunked(2)
                items(rows) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        pair.forEach { caregiver ->
                            val cgReviews = reviews.filter { it.cuidadorId == caregiver.id }
                            val isFav = favorites.any {
                                it.cuidadorId == caregiver.id &&
                                    it.clienteId == (currentUserId ?: DemoData.demoClientProfile.id)
                            }
                            CaregiverExploreCard(
                                caregiver = caregiver,
                                reviewCount = cgReviews.size,
                                isFavorite = isFav,
                                onToggleFavorite = { onToggleFavorite(caregiver.id) },
                                onClick = { onCaregiverClick(caregiver) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(caregivers, key = { it.id }) { caregiver ->
                    val cgReviews = reviews.filter { it.cuidadorId == caregiver.id }
                    val isFav = favorites.any {
                        it.cuidadorId == caregiver.id &&
                            it.clienteId == (currentUserId ?: DemoData.demoClientProfile.id)
                    }
                    CaregiverExploreCard(
                        caregiver = caregiver,
                        reviewCount = cgReviews.size,
                        isFavorite = isFav,
                        onToggleFavorite = { onToggleFavorite(caregiver.id) },
                        onClick = { onCaregiverClick(caregiver) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            // Ley Kiara footer card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = CuidoTrustGreenSoft,
                    border = BorderStroke(1.dp, CuidoTrustGreen.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = CuidoTrustGreen,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Cuidado seguro · Ley Kiara 2480 de 2025",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CuidoTrustGreen
                            )
                            Text(
                                text = "Máximo 8 perros por cuidador, contrato obligatorio, certificado de salud y pago protegido por Nequi QR, Nu y Bancolombia.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInk
                            )
                        }
                    }
                }
            }

            item {
                CuidoCleanFooter()
            }
        }
    }

    if (showSearchSheet) {
        SearchFilterSheet(
            initialFilterState = filterState,
            onDismiss = { showSearchSheet = false },
            onApply = { newState ->
                onApplyAdvancedFilters(newState)
                showSearchSheet = false
            }
        )
    }
}

@Composable
private fun PillSearchBar(
    filterState: ExploreFilterState,
    activeFilterCount: Int,
    onClick: () -> Unit
) {
    val summary = buildString {
        append(if (filterState.selectedZone == "Todas") "¿Dónde?" else filterState.selectedZone)
        append(" · ")
        append(if (filterState.selectedCategory == ServiceCategory.TODOS) "¿Qué servicio?" else filterState.selectedCategory.label)
        append(" · ")
        append(if (filterState.selectedDate == "Cualquier fecha") "¿Cuándo?" else filterState.selectedDate)
    }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("explore_pill_search"),
        shape = RoundedCornerShape(50),
        color = CuidoWhite,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, CuidoBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = CuidoCoral,
                shape = CircleShape,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Buscar",
                        tint = CuidoWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = CuidoInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (filterState.searchQuery.isNotBlank()) {
                        "Búsqueda: \"${filterState.searchQuery}\""
                    } else {
                        "Medellín, Itagüí, Envigado, Sabaneta y Laureles"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = CuidoInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                color = if (activeFilterCount > 0) CuidoCoralSoft else CuidoCream,
                shape = CircleShape,
                border = BorderStroke(1.dp, CuidoBorder),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Filtros",
                        tint = if (activeFilterCount > 0) CuidoCoral else CuidoInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExploreHeroCarousel(modifier: Modifier = Modifier) {
    val slides = DemoData.exploreSlides
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    // Key on Unit so page transitions never cancel mid-animation and leave the slide stuck halfway
    LaunchedEffect(Unit) {
        while (true) {
            delay(4200)
            if (!pagerState.isScrollInProgress) {
                val next = (pagerState.currentPage + 1) % slides.size
                pagerState.animateScrollToPage(
                    page = next,
                    animationSpec = tween(durationMillis = 520)
                )
            }
        }
    }

    // Ensure manual swipes or lifecycle resumes always snap cleanly onto a full slide
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.isScrollInProgress to pagerState.currentPageOffsetFraction }
            .collect { (scrolling, offsetFraction) ->
                if (!scrolling && kotlin.math.abs(offsetFraction) > 0.01f) {
                    pagerState.animateScrollToPage(
                        page = pagerState.currentPage,
                        animationSpec = tween(durationMillis = 260)
                    )
                }
            }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(214.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapPositionalThreshold = 0.25f
                ),
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val slide = slides[page]
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = slide.drawableRes),
                        contentDescription = slide.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.68f)
                                    ),
                                    startY = 120f
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = CuidoWhite.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = slide.zone,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CuidoCoral,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = CuidoWhite
                        )
                        Text(
                            text = slide.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoWhite.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Left arrow
            IconButton(
                onClick = {
                    scope.launch {
                        val prev = if (pagerState.currentPage == 0) slides.size - 1 else pagerState.currentPage - 1
                        pagerState.animateScrollToPage(prev)
                    }
                },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 6.dp)
                    .size(48.dp)
                    .testTag("carousel_prev_button")
            ) {
                Surface(
                    color = CuidoWhite.copy(alpha = 0.85f),
                    shape = CircleShape,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Foto anterior",
                            tint = CuidoInk
                        )
                    }
                }
            }

            // Right arrow
            IconButton(
                onClick = {
                    scope.launch {
                        val next = (pagerState.currentPage + 1) % slides.size
                        pagerState.animateScrollToPage(next)
                    }
                },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 6.dp)
                    .size(48.dp)
                    .testTag("carousel_next_button")
            ) {
                Surface(
                    color = CuidoWhite.copy(alpha = 0.85f),
                    shape = CircleShape,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Foto siguiente",
                            tint = CuidoInk
                        )
                    }
                }
            }

            // Dot indicators
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(slides.size) { idx ->
                    val active = idx == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .size(width = if (active) 16.dp else 6.dp, height = 6.dp)
                            .clip(CircleShape)
                            .background(if (active) CuidoCoral else CuidoWhite.copy(alpha = 0.7f))
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChipCard(
    category: ServiceCategory,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) CuidoCoral else CuidoWhite,
        border = BorderStroke(1.dp, if (selected) CuidoCoral else CuidoBorder),
        shadowElevation = if (selected) 4.dp else 1.dp,
        modifier = Modifier.testTag("category_${category.dbValue}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = category.label,
                tint = if (selected) CuidoWhite else CuidoInk,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = category.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) CuidoWhite else CuidoInk
            )
        }
    }
}

@Composable
fun CaregiverExploreCard(
    caregiver: Caregiver,
    reviewCount: Int,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bannerSlides: List<Pair<String?, Int?>> = remember(caregiver.id, caregiver.bannerUris, caregiver.galeriaRes, caregiver.fotoPrincipalRes) {
        when {
            caregiver.bannerUris.isNotEmpty() -> caregiver.bannerUris.map { it to null }
            caregiver.galeriaRes.isNotEmpty() -> caregiver.galeriaRes.map { null to it }
            else -> listOf(null to caregiver.fotoPrincipalRes)
        }
    }
    val bannerPagerState = rememberPagerState(pageCount = { bannerSlides.size })

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("caregiver_card_${caregiver.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, CuidoBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                HorizontalPager(
                    state = bannerPagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val (uri, resId) = bannerSlides[page]
                    CaregiverPhoto(
                        localUri = uri,
                        fallbackRes = resId,
                        contentDescription = "Foto ${page + 1} de mascotas con ${caregiver.nombre}",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Top badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (caregiver.esEjemplo) {
                            Surface(
                                color = CuidoWhite.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(50),
                                shadowElevation = 2.dp
                            ) {
                                Text(
                                    text = "Ejemplo",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CuidoInk,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        if (caregiver.verified) {
                            Surface(
                                color = CuidoWhite.copy(alpha = 0.95f),
                                shape = RoundedCornerShape(50),
                                shadowElevation = 2.dp
                            ) {
                                CuidoVerifiedPawBadge(
                                    size = 18.dp,
                                    showLabel = true,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("favorite_btn_${caregiver.id}")
                    ) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.35f),
                            shape = CircleShape,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = if (isFavorite) "Quitar de favoritos" else "Guardar favorito",
                                    tint = if (isFavorite) CuidoCoral else CuidoWhite,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom category pill
                Surface(
                    color = CuidoWhite.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = caregiver.categoria.icon,
                            contentDescription = null,
                            tint = CuidoCoral,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = caregiver.categoria.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CuidoInk,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                if (bannerSlides.size > 1) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "${bannerPagerState.currentPage + 1}/${bannerSlides.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CuidoWhite,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // White body with caregiver circular profile photo centered
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CuidoWhite)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AvatarCircle(
                    localUri = caregiver.fotoLocalUri,
                    fallbackRes = if (caregiver.fotoLocalUri.isNullOrBlank() && !caregiver.esEjemplo) null else caregiver.avatarRes,
                    nameForInitial = caregiver.nombre,
                    size = 66.dp,
                    contentDescription = "Foto de perfil de ${caregiver.nombre}",
                    borderWidth = 2.5.dp,
                    borderColor = CuidoCoralSoft,
                    shadowElevation = 3.dp
                )

                Text(
                    text = caregiver.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    color = CuidoInk,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = caregiver.especialidad,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CuidoInkMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StarRatingBadge(
                        rating = caregiver.calificacionPromedio,
                        reviewCount = reviewCount,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    Row(
                        modifier = Modifier.align(Alignment.CenterVertically),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = CuidoCoral,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (caregiver.ubicacionExacta.isNotBlank()) {
                                "${caregiver.ubicacionExacta} · ${caregiver.anosExperiencia} años"
                            } else {
                                "${caregiver.zona} · ${caregiver.anosExperiencia} años"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(
                    color = CuidoBorder,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Desde ${CopFormatter.format(caregiver.precioMinimoCop)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CuidoInk,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Máx. ${caregiver.maxPerrosLeyKiara} perros",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = CuidoTrustGreen,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
