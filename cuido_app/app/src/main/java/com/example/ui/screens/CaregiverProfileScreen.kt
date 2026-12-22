package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkHistory
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.Caregiver
import com.example.model.CaregiverServiceItem
import com.example.model.CopFormatter
import com.example.model.Review
import com.example.ui.components.AvatarCircle
import com.example.ui.components.CaregiverPhoto
import com.example.ui.components.CuidoAuthRequiredBottomSheet
import com.example.ui.components.CuidoCleanFooter
import com.example.ui.components.CuidoVerifiedPawBadge
import com.example.ui.components.StarRatingBadge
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CaregiverProfileScreen(
    caregiver: Caregiver,
    reviews: List<Review>,
    isFavorite: Boolean,
    isUserSignedIn: Boolean,
    isOwner: Boolean,
    hasUnlockedChat: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit,
    onOpenChat: () -> Unit,
    onRequestService: (CaregiverServiceItem?) -> Unit,
    onOwnerEditProfile: () -> Unit,
    onOwnerTogglePause: (Boolean) -> Unit,
    onOwnerDeleteProfile: () -> Unit,
    onRequireAuthLogin: () -> Unit,
    onRequireAuthRegister: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showAuthSheet by remember { mutableStateOf(false) }
    var showChatLockedDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    // Banners separados de la foto de perfil
    val gallery: List<Pair<String?, Int?>> = remember(
        caregiver.id,
        caregiver.bannerUris,
        caregiver.galeriaRes,
        caregiver.fotoPrincipalRes
    ) {
        when {
            caregiver.bannerUris.isNotEmpty() -> caregiver.bannerUris.map { it to null }
            caregiver.galeriaRes.isNotEmpty() -> caregiver.galeriaRes.map { null to it }
            else -> listOf(null to caregiver.fotoPrincipalRes)
        }
    }
    val pagerState = rememberPagerState(pageCount = { gallery.size })

    val effectiveServices = remember(caregiver) {
        if (caregiver.servicesList.isNotEmpty()) {
            caregiver.servicesList
        } else {
            caregiver.preciosCop.entries.mapIndexed { index, (title, price) ->
                CaregiverServiceItem(
                    id = "fallback-$index",
                    caregiverId = caregiver.id,
                    tipo = caregiver.categoria,
                    zona = caregiver.zona,
                    precioCop = price,
                    experiencia = title
                )
            }
        }
    }

    Scaffold(
        containerColor = CuidoCream,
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
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isOwner) {
                        Button(
                            onClick = onOwnerEditProfile,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("owner_edit_profile_bottom"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Editar perfil", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                when {
                                    !isUserSignedIn -> showAuthSheet = true
                                    !hasUnlockedChat -> showChatLockedDialog = true
                                    else -> onOpenChat()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("profile_chat_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.5.dp,
                                if (isUserSignedIn && hasUnlockedChat) CuidoTrustGreen else CuidoBorder
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (isUserSignedIn && hasUnlockedChat) CuidoTrustGreen else CuidoInkMuted
                            )
                        ) {
                            Icon(
                                imageVector = if (isUserSignedIn && hasUnlockedChat) {
                                    Icons.AutoMirrored.Rounded.Chat
                                } else {
                                    Icons.Rounded.Lock
                                },
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Chat Cuido", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }

                        Button(
                            onClick = {
                                if (isUserSignedIn) {
                                    onRequestService(effectiveServices.firstOrNull())
                                } else {
                                    showAuthSheet = true
                                }
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(54.dp)
                                .testTag("profile_request_service_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral)
                        ) {
                            Text("Enviar solicitud", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Banners grandes deslizables
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 1,
                        flingBehavior = PagerDefaults.flingBehavior(
                            state = pagerState,
                            snapPositionalThreshold = 0.25f
                        ),
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val (localUri, resId) = gallery[page]
                        CaregiverPhoto(
                            localUri = localUri,
                            fallbackRes = resId,
                            contentDescription = "Foto ${page + 1} de mascotas con ${caregiver.nombre}",
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("profile_back_button")
                        ) {
                            Surface(
                                color = CuidoWhite.copy(alpha = 0.92f),
                                shape = CircleShape,
                                shadowElevation = 4.dp,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Volver",
                                        tint = CuidoInk
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("profile_favorite_button")
                        ) {
                            Surface(
                                color = CuidoWhite.copy(alpha = 0.92f),
                                shape = CircleShape,
                                shadowElevation = 4.dp,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Favorito",
                                        tint = if (isFavorite) CuidoCoral else CuidoInk
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1}/${gallery.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CuidoWhite,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Controles de dueño SOLO cuando la sesión activa es dueña del perfil
            if (isOwner) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CuidoTrustGreenSoft),
                        border = BorderStroke(1.dp, CuidoTrustGreen.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CuidoTrustGreen)
                                Text(
                                    text = "Este es tu perfil",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CuidoTrustGreen
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onOwnerEditProfile,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CuidoTrustGreen)
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = CuidoTrustGreen)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Editar perfil", color = CuidoTrustGreen, fontWeight = FontWeight.SemiBold)
                                }
                                OutlinedButton(
                                    onClick = { onOwnerTogglePause(!caregiver.activo) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CuidoCoral)
                                ) {
                                    Icon(
                                        if (caregiver.activo) Icons.Rounded.PauseCircleOutline else Icons.Rounded.PlayCircleOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = CuidoCoral
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        if (caregiver.activo) "Pausar mi perfil" else "Reactivar mi perfil",
                                        color = CuidoCoral,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showDeleteConfirm = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CuidoDanger)
                                ) {
                                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp), tint = CuidoDanger)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Eliminar perfil", color = CuidoDanger, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            // Tarjeta principal de identidad con foto circular y sello verificado (solo si aprobado)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AvatarCircle(
                            localUri = caregiver.fotoLocalUri,
                            fallbackRes = if (caregiver.fotoLocalUri.isNullOrBlank() && !caregiver.esEjemplo) null else caregiver.avatarRes,
                            nameForInitial = caregiver.nombre,
                            size = 88.dp,
                            contentDescription = "Foto de perfil de ${caregiver.nombre}",
                            borderWidth = 3.dp,
                            borderColor = CuidoCoralSoft,
                            shadowElevation = 4.dp
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(color = CuidoCoralSoft, shape = RoundedCornerShape(50)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(caregiver.categoria.icon, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = caregiver.categoria.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CuidoCoral
                                    )
                                }
                            }

                            if (caregiver.verified) {
                                Surface(color = CuidoTrustGreenSoft, shape = RoundedCornerShape(50)) {
                                    CuidoVerifiedPawBadge(
                                        size = 18.dp,
                                        showLabel = true,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            if (caregiver.esEjemplo) {
                                Surface(
                                    color = CuidoCream,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, CuidoBorder)
                                ) {
                                    Text(
                                        text = "Ejemplo",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CuidoInkMuted,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = caregiver.nombre,
                                style = MaterialTheme.typography.displaySmall,
                                color = CuidoInk,
                                textAlign = TextAlign.Center
                            )
                            if (caregiver.verified) {
                                CuidoVerifiedPawBadge(size = 24.dp, showLabel = false)
                            }
                        }

                        Text(
                            text = caregiver.especialidad,
                            style = MaterialTheme.typography.titleMedium,
                            color = CuidoInkMuted,
                            textAlign = TextAlign.Center
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StarRatingBadge(
                                rating = caregiver.calificacionPromedio,
                                reviewCount = reviews.size
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(17.dp))
                                Text(caregiver.zona, style = MaterialTheme.typography.bodyMedium, color = CuidoInk)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.WorkHistory, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(17.dp))
                                Text("${caregiver.anosExperiencia} años", style = MaterialTheme.typography.bodyMedium, color = CuidoInk)
                            }
                        }
                    }
                }
            }

            // Bloque explicativo de Chat Cuido bloqueado hasta la cita (si no es dueño y chat bloqueado)
            if (!isOwner && (!isUserSignedIn || !hasUnlockedChat)) {
                item {
                    Surface(
                        color = CuidoAmberSoft,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, CuidoAmber.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFF8C5B00), modifier = Modifier.size(20.dp))
                            Text(
                                text = "El Chat Cuido con ${caregiver.nombre} está bloqueado con candado por seguridad. Se desbloquea automáticamente al enviar una solicitud de cita.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInk
                            )
                        }
                    }
                }
            }

            // Experiencia
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Experiencia cuidando mascotas", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                        Text(caregiver.experiencia, style = MaterialTheme.typography.bodyLarge, color = CuidoInkMuted)
                    }
                }
            }

            // Múltiples servicios del cuidador para elegir cuál solicitar
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Payments, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(20.dp))
                            Text("Servicios disponibles y tarifas en COP", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                        }

                        effectiveServices.forEachIndexed { index, srv ->
                            if (index > 0) HorizontalDivider(color = CuidoBorder)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (!isOwner) {
                                            if (isUserSignedIn) onRequestService(srv) else showAuthSheet = true
                                        }
                                    }
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${srv.tipo.label} · ${srv.unidad.label}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CuidoInk
                                    )
                                    Text(
                                        text = "Zona/sector: ${srv.zona}" + if (srv.experiencia.isNotBlank()) " · ${srv.experiencia}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CuidoInkMuted
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = CopFormatter.format(srv.precioCop),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CuidoCoral
                                    )
                                    if (!isOwner) {
                                        Text(
                                            text = "Elegir",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CuidoTrustGreen
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Garantía Ley Kiara + Pago protegido 12%
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoTrustGreenSoft),
                    border = BorderStroke(1.dp, CuidoTrustGreen.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = CuidoTrustGreen)
                            Text("Pago protegido Cuido · Ley Kiara 2480", style = MaterialTheme.typography.titleMedium, color = CuidoTrustGreen)
                        }
                        ComplianceBullet("Pagas a Cuido por Nequi, Nu o Bancolombia (comisión 12% incluida en la plataforma)")
                        ComplianceBullet("Doble confirmación: el dinero se libera solo cuando ambos confirman el servicio")
                        ComplianceBullet("Máximo ${caregiver.maxPerrosLeyKiara} perros simultáneos por cuidador")
                        ComplianceBullet("Certificado de salud y contrato obligatorio")
                    }
                }
            }

            // Reseñas reales
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Reseñas (${reviews.size})", style = MaterialTheme.typography.headlineSmall, color = CuidoInk)
                    Text(
                        text = "Solo clientes reales con servicio completado pueden calificar (una reseña por servicio).",
                        style = MaterialTheme.typography.bodySmall,
                        color = CuidoInkMuted
                    )
                }
            }

            if (reviews.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = CuidoWhite,
                        border = BorderStroke(1.dp, CuidoBorder)
                    ) {
                        Text(
                            text = "Aún no hay reseñas para este cuidador. ¡Sé el primero tras completar tu servicio!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CuidoInkMuted,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(reviews, key = { it.id }) { review ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                        border = BorderStroke(1.dp, CuidoBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    AvatarCircle(
                                        localUri = review.clienteAvatarUri,
                                        fallbackRes = review.clienteAvatarRes,
                                        nameForInitial = review.clienteNombre,
                                        size = 42.dp,
                                        contentDescription = "Foto de ${review.clienteNombre}",
                                        borderWidth = 1.5.dp,
                                        borderColor = CuidoBorder
                                    )
                                    Column {
                                        Text(review.clienteNombre, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                                        Text(review.creadoEn, style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(review.estrellas) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = CuidoAmber, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            Text(review.comentario, style = MaterialTheme.typography.bodyMedium, color = CuidoInk)
                        }
                    }
                }
            }

            item {
                CuidoCleanFooter()
            }
        }
    }

    if (showAuthSheet) {
        CuidoAuthRequiredBottomSheet(
            title = "Inicia sesión para reservar",
            message = "Para hacer una cita con ${caregiver.nombre}, proteger tu pago y generar tu comprobante en Cuido, debes registrarte o iniciar sesión.",
            onRegisterClient = onRequireAuthRegister,
            onSignIn = onRequireAuthLogin,
            onDismiss = { showAuthSheet = false }
        )
    }

    if (showChatLockedDialog) {
        AlertDialog(
            onDismissRequest = { showChatLockedDialog = false },
            containerColor = CuidoWhite,
            icon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(32.dp)) },
            title = { Text("Chat Cuido bloqueado", color = CuidoInk, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Por tu seguridad y para evitar acuerdos por fuera, el Chat Cuido con ${caregiver.nombre} se desbloquea únicamente cuando envías una solicitud de cita.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CuidoInkMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showChatLockedDialog = false
                        onRequestService(effectiveServices.firstOrNull())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral)
                ) {
                    Text("Enviar solicitud")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChatLockedDialog = false }) {
                    Text("Entendido", color = CuidoInkMuted)
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = CuidoWhite,
            icon = { Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = CuidoDanger) },
            title = { Text("Eliminar perfil de cuidador", color = CuidoInk, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Esta acción eliminará tu perfil público de cuidador de la lista de Cuido. ¿Deseas continuar?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CuidoInkMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onOwnerDeleteProfile()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CuidoDanger)
                ) {
                    Text("Sí, eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancelar", color = CuidoInkMuted)
                }
            }
        )
    }
}

@Composable
private fun ComplianceBullet(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(16.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = CuidoInk)
    }
}
