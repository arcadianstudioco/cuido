package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.BookingFlowStatus
import com.example.model.CUIDO_FOOTER_COPYRIGHT
import com.example.model.CUIDO_FOOTER_RIGHTS
import com.example.model.CaregiverSortOrder
import com.example.model.CopFormatter
import com.example.model.CuidoContracts
import com.example.model.PaymentMethod
import com.example.model.PetPreference
import com.example.model.RequestStatus
import com.example.model.ServiceCategory
import com.example.model.ServiceRequest
import com.example.model.UserRole
import com.example.model.VALLE_DE_ABURRA_ZONES
import com.example.ui.theme.CuidoAmber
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
import com.example.util.QrMatrixBuilder
import com.example.viewmodel.ExploreFilterState
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CuidoLogo(
    modifier: Modifier = Modifier,
    fontSizeSp: Int = 26
) {
    Image(
        painter = painterResource(id = R.drawable.img_cuido_logo_oficial),
        contentDescription = "Cuido",
        contentScale = ContentScale.Fit,
        modifier = modifier.height((fontSizeSp + 14).dp)
    )
}

@Composable
fun CuidoBrandEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Image(
        painter = painterResource(id = R.drawable.img_cuido_icon),
        contentDescription = "Cuido",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
    )
}

@Composable
fun CaregiverPhoto(
    localUri: String?,
    @DrawableRes fallbackRes: Int?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val validModel: Any? = remember(localUri) {
        when {
            localUri.isNullOrBlank() -> null
            localUri.startsWith("/") -> File(localUri).takeIf { it.exists() && it.length() > 0L }
            else -> localUri
        }
    }
    if (validModel != null) {
        val fallbackPainter = fallbackRes?.let { painterResource(id = it) }
        AsyncImage(
            model = validModel,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            placeholder = fallbackPainter,
            error = fallbackPainter
        )
    } else if (fallbackRes != null) {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Box(
            modifier = modifier.background(CuidoCoralSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Pets,
                contentDescription = contentDescription,
                tint = CuidoCoral,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
fun AvatarCircle(
    localUri: String?,
    @DrawableRes fallbackRes: Int?,
    size: Dp = 64.dp,
    contentDescription: String,
    modifier: Modifier = Modifier,
    nameForInitial: String? = null,
    borderWidth: Dp = 0.dp,
    borderColor: Color = CuidoWhite,
    shadowElevation: Dp = 0.dp
) {
    val hasLocalFile = remember(localUri) {
        when {
            localUri.isNullOrBlank() -> false
            localUri.startsWith("/") -> File(localUri).let { it.exists() && it.length() > 0L }
            else -> true
        }
    }
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = CuidoCoralSoft,
        border = if (borderWidth > 0.dp) BorderStroke(borderWidth, borderColor) else null,
        shadowElevation = shadowElevation
    ) {
        if (!hasLocalFile && fallbackRes == null && !nameForInitial.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CuidoTrustGreen),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = nameForInitial.trim().first().uppercase(),
                    color = CuidoWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.42f).sp
                )
            }
        } else {
            CaregiverPhoto(
                localUri = localUri,
                fallbackRes = fallbackRes,
                contentDescription = contentDescription,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

/**
 * Insignia profesional de verificado estilo sello festoneado (como Instagram)
 * con la huellita de Cuido en el centro. Solo aparece cuando el administrador aprueba.
 */
@Composable
fun CuidoVerifiedPawBadge(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    showLabel: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val outerR = this.size.minDimension * 0.48f
            val innerR = this.size.minDimension * 0.38f
            val lobes = 10
            val sealPath = Path()
            val totalPts = lobes * 2
            for (i in 0 until totalPts) {
                val angle = (i.toDouble() / totalPts) * 2.0 * PI - PI / 2.0
                val r = if (i % 2 == 0) outerR else innerR
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) sealPath.moveTo(x, y) else sealPath.lineTo(x, y)
            }
            sealPath.close()
            drawPath(path = sealPath, color = CuidoTrustGreen)

            // Huellita de Cuido blanca al centro
            val toeR = this.size.minDimension * 0.068f
            drawCircle(Color.White, radius = toeR, center = Offset(cx - this.size.width * 0.14f, cy - this.size.height * 0.08f))
            drawCircle(Color.White, radius = toeR, center = Offset(cx - this.size.width * 0.05f, cy - this.size.height * 0.17f))
            drawCircle(Color.White, radius = toeR, center = Offset(cx + this.size.width * 0.05f, cy - this.size.height * 0.17f))
            drawCircle(Color.White, radius = toeR, center = Offset(cx + this.size.width * 0.14f, cy - this.size.height * 0.08f))
            drawOval(
                color = Color.White,
                topLeft = Offset(cx - this.size.width * 0.14f, cy - this.size.height * 0.02f),
                size = Size(this.size.width * 0.28f, this.size.height * 0.22f)
            )
        }
        if (showLabel) {
            Text(
                text = "Verificado",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CuidoTrustGreen,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun CuidoCleanFooter(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        HorizontalDivider(color = CuidoBorder, modifier = Modifier.padding(bottom = 10.dp))
        Text(
            text = CUIDO_FOOTER_COPYRIGHT,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = CuidoInkMuted,
            textAlign = TextAlign.Center
        )
        Text(
            text = CUIDO_FOOTER_RIGHTS,
            style = MaterialTheme.typography.labelSmall,
            color = CuidoInkMuted,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuidoAuthRequiredBottomSheet(
    title: String = "Inicia sesión para reservar",
    message: String,
    onRegisterClient: () -> Unit,
    onSignIn: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CuidoWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CuidoLogo(fontSizeSp = 28)
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = CuidoInk,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = CuidoInkMuted,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = {
                    onDismiss()
                    onRegisterClient()
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("auth_gate_register_button")
            ) {
                Text("Registrarme como cliente", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
            OutlinedButton(
                onClick = {
                    onDismiss()
                    onSignIn()
                },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, CuidoTrustGreen),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CuidoWhite,
                    contentColor = CuidoTrustGreen
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("auth_gate_login_button")
            ) {
                Text("Ya tengo una cuenta · Iniciar sesión", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("auth_gate_cancel_button")
                ) {
                    Text("Cancelar", color = CuidoInkMuted, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun CuidoContractModalDialog(
    role: UserRole,
    onAcceptAndClose: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CuidoWhite,
        icon = {
            Icon(Icons.Rounded.Gavel, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(30.dp))
        },
        title = {
            Text(
                text = CuidoContracts.titleFor(role),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = CuidoInk
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CuidoContracts.sectionsFor(role).forEach { (heading, body) ->
                    Surface(
                        color = CuidoCream,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CuidoBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = heading,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CuidoTrustGreen
                            )
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInk
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAcceptAndClose,
                colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Aceptar contrato", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = CuidoInkMuted)
            }
        }
    )
}

@Composable
fun QrMatrixPreview(
    payload: String,
    modifier: Modifier = Modifier,
    size: Dp = 156.dp,
    foreground: Color = CuidoInk
) {
    val matrix = remember(payload) { QrMatrixBuilder.buildMatrix(payload) }
    Surface(
        color = CuidoWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CuidoBorder),
        shadowElevation = 2.dp,
        modifier = modifier.size(size)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            val n = matrix.size
            val cell = this.size.minDimension / n.toFloat()
            for (r in 0 until n) {
                for (c in 0 until n) {
                    if (matrix[r][c]) {
                        drawRect(
                            color = foreground,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell * 0.94f, cell * 0.94f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusPill(status: RequestStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        RequestStatus.PENDIENTE -> CuidoAmberSoft to Color(0xFF8C5B00)
        RequestStatus.ACEPTADA -> CuidoTrustGreenSoft to CuidoTrustGreen
        RequestStatus.RECHAZADA, RequestStatus.CANCELADA -> CuidoDangerSoft to CuidoDanger
        RequestStatus.COMPLETADA -> CuidoTrustGreenSoft to CuidoTrustGreen
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (status == RequestStatus.COMPLETADA || status == RequestStatus.ACEPTADA) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = fg,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun FlowStatusPill(flow: BookingFlowStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (flow) {
        BookingFlowStatus.SOLICITADO,
        BookingFlowStatus.PAGADO_POR_VERIFICAR -> CuidoAmberSoft to Color(0xFF8C5B00)
        BookingFlowStatus.PAGO_VERIFICADO,
        BookingFlowStatus.SERVICIO_EN_CURSO -> CuidoCoralSoft to CuidoCoral
        BookingFlowStatus.SERVICIO_HECHO_CONFIRMADO,
        BookingFlowStatus.PAGO_LIBERADO -> CuidoTrustGreenSoft to CuidoTrustGreen
        BookingFlowStatus.RECHAZADA,
        BookingFlowStatus.CANCELADA -> CuidoDangerSoft to CuidoDanger
    }
    Surface(color = bg, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(
            text = flow.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun StarRatingBadge(
    rating: Double,
    reviewCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = "Calificación",
            tint = CuidoAmber,
            modifier = Modifier.size(17.dp)
        )
        Text(
            text = String.format(java.util.Locale.US, "%.1f", rating),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = CuidoInk,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = "($reviewCount)",
            style = MaterialTheme.typography.bodySmall,
            color = CuidoInkMuted,
            maxLines = 1,
            softWrap = false
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchFilterSheet(
    initialFilterState: ExploreFilterState,
    onDismiss: () -> Unit,
    onApply: (ExploreFilterState) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var zone by remember { mutableStateOf(initialFilterState.selectedZone) }
    var category by remember { mutableStateOf(initialFilterState.selectedCategory) }
    var date by remember { mutableStateOf(initialFilterState.selectedDate) }
    var query by remember { mutableStateOf(initialFilterState.searchQuery) }
    var priceRange by remember {
        mutableStateOf(
            initialFilterState.minPriceCop.toFloat()..initialFilterState.maxPriceCop.toFloat()
        )
    }
    var minRating by remember { mutableStateOf(initialFilterState.minRating) }
    var minExpYears by remember { mutableStateOf(initialFilterState.minExperienceYears) }
    var petPref by remember { mutableStateOf(initialFilterState.petPreference) }
    var onlyFavorites by remember { mutableStateOf(initialFilterState.onlyFavorites) }
    var sortOrder by remember { mutableStateOf(initialFilterState.sortOrder) }

    val quickDates = listOf("Cualquier fecha", "Hoy", "Mañana", "Este fin de semana", "Próxima semana")
    val ratingOptions = listOf(0.0 to "Todas", 4.5 to "4.5+", 4.8 to "4.8+", 5.0 to "5.0 ★")
    val expOptions = listOf(0 to "Cualquiera", 3 to "3+ años", 5 to "5+ años", 7 to "7+ años")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CuidoWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Búsqueda y filtro avanzado",
                        style = MaterialTheme.typography.headlineSmall,
                        color = CuidoInk
                    )
                    Text(
                        text = "Encuentra el cuidador ideal en Medellín y Valle de Aburrá",
                        style = MaterialTheme.typography.bodySmall,
                        color = CuidoInkMuted
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = CuidoInk)
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_sheet_query_input"),
                label = { Text("Nombre, sector o palabra clave") },
                placeholder = { Text("Ej. Laureles, gatos, Sofía, jardín...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CuidoCoral,
                    unfocusedBorderColor = CuidoBorder
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(18.dp))
                    Text("¿Dónde?", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    VALLE_DE_ABURRA_ZONES.forEach { z ->
                        FilterChip(
                            selected = zone == z,
                            onClick = { zone = z },
                            label = { Text(z) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CuidoCoralSoft, selectedLabelColor = CuidoCoral)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Pets, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(18.dp))
                    Text("¿Qué servicio?", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ServiceCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            leadingIcon = { Icon(cat.icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CuidoCoralSoft,
                                selectedLabelColor = CuidoCoral,
                                selectedLeadingIconColor = CuidoCoral
                            )
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(18.dp))
                    Text("¿Cuándo?", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    quickDates.forEach { d ->
                        FilterChip(
                            selected = date == d,
                            onClick = { date = d },
                            label = { Text(d) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CuidoTrustGreenSoft, selectedLabelColor = CuidoTrustGreen)
                        )
                    }
                }
            }

            HorizontalDivider(color = CuidoBorder)

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(20.dp))
                Text("Filtros avanzados", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
            }

            Surface(shape = RoundedCornerShape(18.dp), color = CuidoCream, border = BorderStroke(1.dp, CuidoBorder)) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val minCop = (priceRange.start / 5000f).roundToInt() * 5000
                    val maxCop = (priceRange.endInclusive / 5000f).roundToInt() * 5000
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Tarifa desde (COP)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = CuidoInk, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${CopFormatter.formatCompact(minCop)} – ${CopFormatter.formatCompact(maxCop)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = CuidoCoral,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    RangeSlider(
                        value = priceRange,
                        onValueChange = { priceRange = it },
                        valueRange = 10000f..70000f,
                        steps = 11,
                        colors = SliderDefaults.colors(thumbColor = CuidoCoral, activeTrackColor = CuidoCoral, inactiveTrackColor = CuidoBorder),
                        modifier = Modifier.testTag("advanced_filter_price_slider")
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("$10.000", style = MaterialTheme.typography.labelSmall, color = CuidoInkMuted)
                        Text("$40.000", style = MaterialTheme.typography.labelSmall, color = CuidoInkMuted)
                        Text("$70.000+", style = MaterialTheme.typography.labelSmall, color = CuidoInkMuted)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = CuidoAmber, modifier = Modifier.size(18.dp))
                    Text("Calificación mínima", style = MaterialTheme.typography.titleSmall, color = CuidoInk)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ratingOptions.forEach { (value, label) ->
                        FilterChip(
                            selected = minRating == value,
                            onClick = { minRating = value },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CuidoAmberSoft, selectedLabelColor = Color(0xFF8C5B00)),
                            modifier = Modifier.testTag("filter_rating_$value")
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(18.dp))
                    Text("Experiencia mínima", style = MaterialTheme.typography.titleSmall, color = CuidoInk)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    expOptions.forEach { (years, label) ->
                        FilterChip(
                            selected = minExpYears == years,
                            onClick = { minExpYears = years },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CuidoTrustGreenSoft, selectedLabelColor = CuidoTrustGreen),
                            modifier = Modifier.testTag("filter_exp_$years")
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tipo de mascota", style = MaterialTheme.typography.titleSmall, color = CuidoInk)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PetPreference.entries.forEach { pref ->
                        FilterChip(
                            selected = petPref == pref,
                            onClick = { petPref = pref },
                            label = { Text(pref.label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CuidoCoralSoft, selectedLabelColor = CuidoCoral),
                            modifier = Modifier.testTag("filter_pet_${pref.name}")
                        )
                    }
                }
            }

            Surface(
                onClick = { onlyFavorites = !onlyFavorites },
                shape = RoundedCornerShape(16.dp),
                color = if (onlyFavorites) CuidoCoralSoft else CuidoCream,
                border = BorderStroke(1.dp, if (onlyFavorites) CuidoCoral else CuidoBorder),
                modifier = Modifier.testTag("filter_only_favorites")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(20.dp))
                        Column {
                            Text("Solo mis cuidadores favoritos", style = MaterialTheme.typography.titleSmall, color = CuidoInk)
                            Text("Filtra por los perfiles que marcaste con corazón", style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted)
                        }
                    }
                    Switch(
                        checked = onlyFavorites,
                        onCheckedChange = { onlyFavorites = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = CuidoWhite, checkedTrackColor = CuidoCoral)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = null, tint = CuidoInk, modifier = Modifier.size(18.dp))
                    Text("Ordenar resultados", style = MaterialTheme.typography.titleSmall, color = CuidoInk)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CaregiverSortOrder.entries.forEach { order ->
                        FilterChip(
                            selected = sortOrder == order,
                            onClick = { sortOrder = order },
                            label = { Text(order.label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CuidoInk, selectedLabelColor = CuidoWhite),
                            modifier = Modifier.testTag("filter_sort_${order.name}")
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        zone = "Todas"
                        category = ServiceCategory.TODOS
                        date = "Cualquier fecha"
                        query = ""
                        priceRange = 10000f..70000f
                        minRating = 0.0
                        minExpYears = 0
                        petPref = PetPreference.TODOS
                        onlyFavorites = false
                        sortOrder = CaregiverSortOrder.RECOMENDADOS
                    },
                    modifier = Modifier.height(52.dp)
                ) {
                    Text("Limpiar todo", color = CuidoInkMuted)
                }
                Button(
                    onClick = {
                        val minCop = (priceRange.start / 5000f).roundToInt() * 5000
                        val maxCop = (priceRange.endInclusive / 5000f).roundToInt() * 5000
                        onApply(
                            ExploreFilterState(
                                selectedCategory = category,
                                selectedZone = zone,
                                selectedDate = date,
                                searchQuery = query,
                                minPriceCop = minCop,
                                maxPriceCop = maxCop,
                                minRating = minRating,
                                minExperienceYears = minExpYears,
                                petPreference = petPref,
                                onlyFavorites = onlyFavorites,
                                sortOrder = sortOrder
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("search_sheet_apply_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Aplicar filtros", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CuidoPaymentQrBox(
    method: PaymentMethod,
    payload: String,
    destinationAccount: String,
    qrImageUrl: String?,
    amountCop: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CuidoCream,
        border = BorderStroke(1.dp, CuidoBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(20.dp))
                Text(
                    text = "${method.label} · Cuido",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CuidoInk
                )
            }

            Surface(
                color = CuidoWhite,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CuidoBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Llave / cuenta",
                        style = MaterialTheme.typography.labelSmall,
                        color = CuidoInkMuted
                    )
                    Text(
                        text = destinationAccount,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CuidoTrustGreen,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (!qrImageUrl.isNullOrBlank()) {
                CaregiverPhoto(
                    localUri = qrImageUrl,
                    fallbackRes = null,
                    contentDescription = "QR oficial ${method.label}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CuidoWhite)
                        .padding(8.dp)
                )
            } else {
                QrMatrixPreview(
                    payload = payload,
                    size = 210.dp,
                    foreground = CuidoInk
                )
            }

            Surface(color = CuidoTrustGreenSoft, shape = RoundedCornerShape(50)) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(14.dp))
                    Text(
                        text = "Valor exacto: ${CopFormatter.format(amountCop)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = CuidoTrustGreen
                    )
                }
            }
        }
    }
}

@Composable
fun PaymentReceiptDialog(
    request: ServiceRequest,
    isCaregiverView: Boolean,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CuidoWhite,
        icon = { CuidoLogo(fontSizeSp = 24) },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Comprobante de pago Cuido", style = MaterialTheme.typography.titleLarge, color = CuidoInk)
                Text(
                    text = "Folio #${request.comprobanteCodigo}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = CuidoTrustGreen
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = CuidoTrustGreenSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CuidoTrustGreen.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Estado: ${request.flujoEstado.label}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CuidoTrustGreen
                        )
                    }
                }

                ReceiptDetailRow("Medio de pago", "${request.metodoPago.label} (${request.canalPago.label})")
                if (request.comprobanteReferencia.isNotBlank()) {
                    ReceiptDetailRow("Referencia", request.comprobanteReferencia)
                }
                ReceiptDetailRow("Servicio", request.servicio)
                ReceiptDetailRow("Mascota", request.mascotaResumen)
                ReceiptDetailRow("Fecha y hora", "${request.fecha} · ${request.hora}")
                ReceiptDetailRow("Cliente", request.clienteNombre)
                ReceiptDetailRow("Cuidador", request.cuidadorNombre)

                HorizontalDivider(color = CuidoBorder)

                ReceiptDetailRow("Total pagado a Cuido", CopFormatter.format(request.totalPagadoCop), highlight = !isCaregiverView)
                if (isCaregiverView) {
                    ReceiptDetailRow("Comisión Cuido (12%)", CopFormatter.format(request.comisionCuidadorCop))
                    ReceiptDetailRow("Pago neto al cuidador (88%)", CopFormatter.format(request.netoCuidadorCop), highlight = true)
                }

                HorizontalDivider(color = CuidoBorder)
                ReceiptDetailRow(
                    "Confirmación cuidador",
                    request.caregiverFinishedAt ?: "Pendiente por terminar"
                )
                ReceiptDetailRow(
                    "Confirmación cliente",
                    request.clientConfirmedAt ?: "Pendiente por confirmar"
                )

                if (!request.comprobanteFotoUri.isNullOrBlank()) {
                    Text(
                        text = "Captura adjunta del comprobante",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = CuidoInk
                    )
                    val model: Any = if (request.comprobanteFotoUri.startsWith("/")) {
                        File(request.comprobanteFotoUri)
                    } else {
                        request.comprobanteFotoUri
                    }
                    AsyncImage(
                        model = model,
                        contentDescription = "Comprobante #${request.comprobanteCodigo}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("receipt_dialog_close")
            ) {
                Text("Cerrar comprobante")
            }
        }
    )
}

@Composable
private fun ReceiptDetailRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = if (highlight) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodySmall,
            color = if (highlight) CuidoInk else CuidoInkMuted,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = if (highlight) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = if (highlight) CuidoTrustGreen else CuidoInk,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.55f)
        )
    }
}
