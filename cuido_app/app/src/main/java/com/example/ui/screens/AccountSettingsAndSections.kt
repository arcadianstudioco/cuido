package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Support
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.model.BookingFlowStatus
import com.example.model.Caregiver
import com.example.model.CopFormatter
import com.example.model.CuidoAppNotification
import com.example.model.CuidoAppearanceMode
import com.example.model.CuidoFontScale
import com.example.model.CuidoUserSettings
import com.example.model.Favorite
import com.example.model.PasswordStrengthEvaluator
import com.example.model.PaymentMethod
import com.example.model.Pet
import com.example.model.Profile
import com.example.model.Review
import com.example.model.SavedAddress
import com.example.model.SavedPaymentMethod
import com.example.model.ServiceRequest
import com.example.model.UserRole
import com.example.model.VALLE_DE_ABURRA_ZONES
import com.example.ui.components.AvatarCircle
import com.example.ui.components.CuidoLogo
import com.example.ui.components.FlowStatusPill
import com.example.ui.theme.CuidoAmber
import com.example.ui.theme.CuidoBorder
import com.example.ui.theme.CuidoBrandTeal
import com.example.ui.theme.CuidoCoral
import com.example.ui.theme.CuidoCoralSoft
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
fun AccountMockupHeader(
    user: Profile,
    activeRole: UserRole,
    avatarUri: String?,
    fallbackAvatarRes: Int?,
    isVerified: Boolean,
    unreadNotificationsCount: Int,
    onSwitchRole: (UserRole) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditProfile: () -> Unit,
    onConfirmSignOut: () -> Unit,
    onAvatarClick: (() -> Unit)? = null
) {
    var showSignOutConfirm by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Acento curvo verde pegado al borde superior derecho (sin recortes laterales)
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(width = 210.dp, height = 76.dp)
            ) {
                val path = Path().apply {
                    moveTo(size.width * 0.14f, 0f)
                    cubicTo(
                        size.width * 0.30f, size.height * 0.58f,
                        size.width * 0.56f, size.height * 0.94f,
                        size.width, size.height * 0.92f
                    )
                    lineTo(size.width, 0f)
                    close()
                }
                drawPath(path = path, color = CuidoTrustGreen)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CuidoLogo(fontSizeSp = 25)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = CuidoBrandTeal.copy(alpha = 0.28f),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenNotifications)
                            .testTag("account_notifications_bell")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationsCount > 0) {
                                        Badge(containerColor = CuidoCoral, contentColor = CuidoWhite) {
                                            Text(
                                                unreadNotificationsCount.coerceAtMost(99).toString(),
                                                maxLines = 1,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Notificaciones",
                                    tint = CuidoWhite,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        color = CuidoBrandTeal.copy(alpha = 0.28f),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenSettings)
                            .testTag("account_settings_gear")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Configuración",
                                tint = CuidoWhite,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .then(if (onAvatarClick != null) Modifier.clickable(onClick = onAvatarClick) else Modifier)
            ) {
                AvatarCircle(
                    localUri = avatarUri,
                    fallbackRes = fallbackAvatarRes,
                    nameForInitial = user.nombre,
                    size = 74.dp,
                    contentDescription = "Foto de ${user.nombre}",
                    borderWidth = 2.dp,
                    borderColor = if (isVerified) CuidoTrustGreen else CuidoBorder
                )
                if (isVerified) {
                    Surface(
                        shape = CircleShape,
                        color = CuidoTrustGreen,
                        border = BorderStroke(2.dp, CuidoWhite),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Cuenta verificada",
                                tint = CuidoWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Hola, ${user.nombre.trim().substringBefore(" ").ifBlank { user.nombre }}",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = user.correo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Person,
                            contentDescription = null,
                            tint = CuidoTrustGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = activeRole.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        val availableRoles = if (user.isAdmin) user.roles else user.roles.filter { it != UserRole.ADMIN }
        if (availableRoles.size > 1) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(16.dp))
                        Text("Cambiar panel de rol", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        availableRoles.forEach { role ->
                            FilterChip(
                                selected = activeRole == role,
                                onClick = { if (activeRole != role) onSwitchRole(role) },
                                label = { Text(role.panelTitle) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CuidoCoralSoft,
                                    selectedLabelColor = CuidoCoral
                                )
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onEditProfile,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                modifier = Modifier.weight(1f).testTag("account_edit_profile_btn")
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("Editar perfil", fontWeight = FontWeight.Bold, maxLines = 1)
            }
            OutlinedButton(
                onClick = { showSignOutConfirm = true },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                modifier = Modifier.weight(1f).testTag("account_sign_out_top_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("Cerrar sesión", fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
        }
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            icon = { Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CuidoCoral) },
            title = { Text("¿Cerrar sesión?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Podrás volver a entrar cuando quieras con tu correo ${user.correo}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutConfirm = false
                        onConfirmSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral)
                ) {
                    Text("Cerrar sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun ProfileCompletenessMockupCard(
    percent: Int,
    missingItems: List<String>,
    onViewPublicProfile: () -> Unit,
    onCompleteMissing: () -> Unit
) {
    val isReady = percent >= 100 && missingItems.isEmpty()
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isReady, onClick = onCompleteMissing)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isReady) CuidoTrustGreenSoft else CuidoCoralSoft,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (isReady) CuidoTrustGreen else CuidoCoral,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Perfil completo · $percent%",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isReady) {
                            "¡Tu perfil está listo para usar!"
                        } else {
                            "Te falta: ${missingItems.joinToString(", ")}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isReady) CuidoTrustGreen else CuidoCoral,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onViewPublicProfile)
                        .testTag("view_public_profile_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ver mi perfil",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            LinearProgressIndicator(
                progress = { (percent / 100f).coerceIn(0f, 1f) },
                color = CuidoTrustGreen,
                trackColor = CuidoTrustGreenSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

@Composable
fun AccountAccessGrid(
    unreadNotificationsCount: Int,
    showMyPetTile: Boolean,
    onOpenFavorites: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPaymentMethods: () -> Unit,
    onOpenAddresses: () -> Unit,
    onOpenMyPet: () -> Unit,
    onOpenReviews: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AccountGridTile(
                icon = Icons.Rounded.Favorite,
                iconTint = CuidoDanger,
                label = "Favoritos",
                badgeCount = 0,
                onClick = onOpenFavorites,
                modifier = Modifier.weight(1f).testTag("tile_favorites")
            )
            AccountGridTile(
                icon = Icons.Rounded.Notifications,
                iconTint = CuidoCoral,
                label = "Notificaciones",
                badgeCount = unreadNotificationsCount,
                onClick = onOpenNotifications,
                modifier = Modifier.weight(1f).testTag("tile_notifications")
            )
            AccountGridTile(
                icon = Icons.Rounded.CreditCard,
                iconTint = CuidoCoral,
                label = "Métodos\nde pago",
                badgeCount = 0,
                onClick = onOpenPaymentMethods,
                modifier = Modifier.weight(1f).testTag("tile_payment_methods")
            )
            AccountGridTile(
                icon = Icons.Rounded.LocationOn,
                iconTint = CuidoDanger,
                label = "Mis\ndirecciones",
                badgeCount = 0,
                onClick = onOpenAddresses,
                modifier = Modifier.weight(1f).testTag("tile_addresses")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showMyPetTile) {
                AccountGridTile(
                    icon = Icons.Rounded.Pets,
                    iconTint = CuidoTrustGreen,
                    label = "Mi\nmascota",
                    badgeCount = 0,
                    onClick = onOpenMyPet,
                    modifier = Modifier.weight(1f).testTag("tile_my_pet")
                )
            }
            AccountGridTile(
                icon = Icons.Rounded.Star,
                iconTint = CuidoAmber,
                label = "Mis reseñas",
                badgeCount = 0,
                onClick = onOpenReviews,
                modifier = Modifier.weight(1f).testTag("tile_reviews")
            )
            AccountGridTile(
                icon = Icons.Rounded.Support,
                iconTint = CuidoCoral,
                label = "Centro de\nayuda",
                badgeCount = 0,
                onClick = onOpenHelp,
                modifier = Modifier.weight(1f).testTag("tile_help")
            )
            AccountGridTile(
                icon = Icons.Rounded.Settings,
                iconTint = CuidoCoral,
                label = "Configuración",
                badgeCount = 0,
                onClick = onOpenSettings,
                modifier = Modifier.weight(1f).testTag("tile_settings")
            )
        }
    }
}

@Composable
private fun AccountGridTile(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BadgedBox(
                badge = {
                    if (badgeCount > 0) {
                        Badge(containerColor = CuidoCoral, contentColor = CuidoWhite) {
                            Text(badgeCount.coerceAtMost(99).toString(), maxLines = 1, fontSize = 10.sp)
                        }
                    }
                }
            ) {
                Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 14.sp,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AccountReceiptsProtectedBannerCard(
    receiptsCount: Int,
    onOpenReceipts: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenReceipts)
            .testTag("receipts_protected_card")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = CuidoTrustGreenSoft,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = CuidoTrustGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Recibos y pago protegido",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (receiptsCount > 0) {
                        "Tus pagos están seguros con Cuido · $receiptsCount comprobante(s)"
                    } else {
                        "Tus pagos están seguros con Cuido"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = CuidoTrustGreenSoft
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ver historial",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CuidoTrustGreen
                    )
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = CuidoTrustGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

fun buildRealNotificationsForUser(
    user: Profile,
    requests: List<ServiceRequest>,
    chatMessages: List<com.example.model.ChatMessage>,
    settings: CuidoUserSettings
): List<CuidoAppNotification> {
    val list = mutableListOf<CuidoAppNotification>()
    val readIds = settings.readNotificationIds

    chatMessages
        .filter { it.senderId != user.id && !it.isRead }
        .take(10)
        .forEach { msg ->
            val id = "chat-${msg.id}"
            list += CuidoAppNotification(
                id = id,
                title = "Mensaje de ${msg.senderName}",
                body = msg.text,
                timestamp = msg.timestamp,
                category = "Chat Cuido",
                isUnread = id !in readIds
            )
        }

    requests.forEach { req ->
        val relevant = req.clienteId == user.id || req.cuidadorId == user.id ||
            req.cuidadorNombre.equals(user.nombre, ignoreCase = true) || user.isAdmin
        if (relevant) {
            val id = "req-${req.id}-${req.flujoEstado.dbValue}"
            list += CuidoAppNotification(
                id = id,
                title = "${req.servicio} · ${req.flujoEstado.label}",
                body = "${req.cuidadorNombre} · ${req.fecha} (${CopFormatter.format(req.totalPagadoCop)})",
                timestamp = req.fecha,
                category = "Solicitudes y pagos",
                isUnread = id !in readIds
            )
        }
    }
    return list
}

@Composable
fun AccountNotificationsDialog(
    notifications: List<CuidoAppNotification>,
    onMarkAllRead: (List<String>) -> Unit,
    onMarkSingleRead: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Notificaciones", fontWeight = FontWeight.Bold)
                if (notifications.any { it.isUnread }) {
                    TextButton(onClick = { onMarkAllRead(notifications.map { it.id }) }) {
                        Text("Marcar leídas", color = CuidoTrustGreen)
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (notifications.isEmpty()) {
                    Text(
                        "No tienes notificaciones nuevas por ahora.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    notifications.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (item.isUnread) CuidoCoralSoft.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onMarkSingleRead(item.id) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        item.category,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CuidoTrustGreen
                                    )
                                    if (item.isUnread) {
                                        Text(
                                            "Nueva",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CuidoCoral
                                        )
                                    }
                                }
                                Text(item.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                Text(item.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

@Composable
fun AccountFavoritesDialog(
    favorites: List<Favorite>,
    caregivers: List<Caregiver>,
    onOpenCaregiver: (Caregiver) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Mis favoritos (${favorites.size})", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val matched = favorites.mapNotNull { fav -> caregivers.find { it.id == fav.cuidadorId } }
                if (matched.isEmpty()) {
                    Text(
                        "Aún no has guardado cuidadores en favoritos. Toca el corazón en cualquier perfil de Explorar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    matched.forEach { cg ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onOpenCaregiver(cg)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AvatarCircle(
                                    localUri = cg.fotoLocalUri,
                                    fallbackRes = cg.fotoPrincipalRes,
                                    nameForInitial = cg.nombre,
                                    size = 42.dp,
                                    contentDescription = cg.nombre
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cg.nombre, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text("${cg.zona} · ${cg.categoria.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(CopFormatter.formatCompact(cg.precioMinimoCop), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = CuidoCoral)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountSavedAddressesDialog(
    addresses: List<SavedAddress>,
    onSaveAddresses: (List<SavedAddress>) -> Unit,
    onDismiss: () -> Unit
) {
    var label by remember { mutableStateOf("Casa") }
    var zona by remember { mutableStateOf(VALLE_DE_ABURRA_ZONES.first()) }
    var direccion by remember { mutableStateOf("") }
    var referencia by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Mis direcciones", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (addresses.isEmpty()) {
                    Text(
                        "Agrega tus direcciones frecuentes (por zona o sector) para solicitar más rápido.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    addresses.forEach { addr ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${addr.label} · ${addr.zona}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Text(addr.direccion, style = MaterialTheme.typography.bodySmall)
                                    if (addr.referencia.isNotBlank()) {
                                        Text(addr.referencia, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { onSaveAddresses(addresses.filterNot { it.id == addr.id }) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar dirección", tint = CuidoDanger)
                                }
                            }
                        }
                    }
                }
                HorizontalDivider()
                Text("Agregar nueva dirección", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Etiqueta (ej. Casa, Oficina)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Zona o sector", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VALLE_DE_ABURRA_ZONES.forEach { z ->
                        FilterChip(
                            selected = zona == z,
                            onClick = { zona = z },
                            label = { Text(z) }
                        )
                    }
                }
                OutlinedTextField(
                    value = direccion,
                    onValueChange = { direccion = it; errorMsg = null },
                    label = { Text("Dirección exacta") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = referencia,
                    onValueChange = { referencia = it },
                    label = { Text("Indicaciones (portería, torre, apto)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                errorMsg?.let { Text(it, color = CuidoDanger, style = MaterialTheme.typography.bodySmall) }
                Button(
                    onClick = {
                        if (direccion.trim().length < 5) {
                            errorMsg = "Ingresa una dirección válida."
                            return@Button
                        }
                        val next = SavedAddress(
                            id = "addr-${UUID.randomUUID().toString().take(8)}",
                            label = label.trim().ifBlank { "Casa" },
                            zona = zona,
                            direccion = direccion.trim(),
                            referencia = referencia.trim(),
                            isDefault = addresses.isEmpty()
                        )
                        onSaveAddresses(addresses + next)
                        direccion = ""
                        referencia = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Guardar dirección")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Listo") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountSavedPaymentMethodsDialog(
    methods: List<SavedPaymentMethod>,
    onSaveMethods: (List<SavedPaymentMethod>) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedType by remember { mutableStateOf(PaymentMethod.NEQUI_QR) }
    var alias by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Métodos de pago", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Guarda tus cuentas preferidas para pagar protegido dentro de Cuido (Nequi, Nu o Bancolombia).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                methods.forEach { m ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${m.method.label} · ${m.alias}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text(m.accountHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onSaveMethods(methods.filterNot { it.id == m.id }) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar método", tint = CuidoDanger)
                            }
                        }
                    }
                }
                HorizontalDivider()
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaymentMethod.entries.forEach { m ->
                        FilterChip(
                            selected = selectedType == m,
                            onClick = { selectedType = m },
                            label = { Text(m.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = alias,
                    onValueChange = { alias = it; errorMsg = null },
                    label = { Text("Nombre o alias (ej. Mi Nequi)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hint,
                    onValueChange = { hint = it; errorMsg = null },
                    label = { Text("Últimos 4 dígitos o referencia") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                errorMsg?.let { Text(it, color = CuidoDanger, style = MaterialTheme.typography.bodySmall) }
                Button(
                    onClick = {
                        if (alias.trim().isBlank() || hint.trim().isBlank()) {
                            errorMsg = "Completa el alias y la referencia."
                            return@Button
                        }
                        val next = SavedPaymentMethod(
                            id = "pm-${UUID.randomUUID().toString().take(8)}",
                            method = selectedType,
                            alias = alias.trim(),
                            accountHint = hint.trim(),
                            isDefault = methods.isEmpty()
                        )
                        onSaveMethods(methods + next)
                        alias = ""
                        hint = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Guardar método")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Listo") } }
    )
}

@Composable
fun AccountReviewsDialog(
    user: Profile,
    activeRole: UserRole,
    reviews: List<Review>,
    completedRequests: List<ServiceRequest>,
    onSubmitReview: (ServiceRequest, Double, String, (Result<Unit>) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val myReviews = if (activeRole == UserRole.CUIDADOR) {
        reviews.filter { it.cuidadorId == user.id || it.clienteId == user.id }
    } else {
        reviews.filter { it.clienteId == user.id }
    }
    var selectedRequest by remember { mutableStateOf<ServiceRequest?>(null) }
    var rating by remember { mutableDoubleStateOf(5.0) }
    var comment by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val reviewable = completedRequests.filter { req ->
        req.clienteId == user.id &&
            (req.flujoEstado == BookingFlowStatus.SERVICIO_HECHO_CONFIRMADO || req.flujoEstado == BookingFlowStatus.PAGO_LIBERADO) &&
            myReviews.none { it.solicitudId == req.id }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Mis reseñas (${myReviews.size})", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (activeRole == UserRole.CLIENTE && reviewable.isNotEmpty()) {
                    Text(
                        "Servicios completados pendientes por calificar:",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = CuidoTrustGreen
                    )
                    reviewable.forEach { req ->
                        OutlinedButton(
                            onClick = { selectedRequest = req; errorMsg = null },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Calificar a ${req.cuidadorNombre} (${req.fecha})")
                        }
                    }
                }
                selectedRequest?.let { req ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CuidoTrustGreenSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Reseña para ${req.cuidadorNombre}", fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (1..5).forEach { star ->
                                    IconButton(onClick = { rating = star.toDouble() }, modifier = Modifier.size(32.dp)) {
                                        Icon(
                                            Icons.Rounded.Star,
                                            contentDescription = "$star estrellas",
                                            tint = if (star <= rating.toInt()) CuidoAmber else CuidoInkMuted
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = comment,
                                onValueChange = { comment = it; errorMsg = null },
                                label = { Text("¿Cómo fue el cuidado?") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            errorMsg?.let { Text(it, color = CuidoDanger, style = MaterialTheme.typography.bodySmall) }
                            Button(
                                onClick = {
                                    onSubmitReview(req, rating, comment) { res ->
                                        if (res.isSuccess) {
                                            selectedRequest = null
                                            comment = ""
                                        } else {
                                            errorMsg = res.exceptionOrNull()?.message
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Publicar reseña")
                            }
                        }
                    }
                }
                if (myReviews.isEmpty()) {
                    Text(
                        "Solo puedes publicar reseñas tras completar un servicio real en Cuido.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    myReviews.forEach { rev ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(rev.clienteNombre, fontWeight = FontWeight.Bold)
                                    Text("★ ${rev.estrellas}", color = CuidoAmber, fontWeight = FontWeight.Bold)
                                }
                                Text(rev.comentario, style = MaterialTheme.typography.bodySmall)
                                Text(rev.creadoEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}

@Composable
fun AccountReceiptsHistoryDialog(
    paidRequests: List<ServiceRequest>,
    onSelectReceipt: (ServiceRequest) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Recibos y pago protegido", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(color = CuidoTrustGreenSoft, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        "Tus pagos van únicamente a las cuentas oficiales de Cuido (Nequi, Nu o Bancolombia) y se liberan solo al confirmar que el servicio fue hecho.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CuidoTrustGreen,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                if (paidRequests.isEmpty()) {
                    Text("Aún no tienes recibos ni comprobantes registrados.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    paidRequests.forEach { req ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onSelectReceipt(req)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${req.servicio} · #${req.comprobanteCodigo}", fontWeight = FontWeight.Bold)
                                    Text("${req.fecha} · ${req.metodoPago.label}", style = MaterialTheme.typography.bodySmall)
                                    FlowStatusPill(flow = req.flujoEstado)
                                }
                                Text(
                                    CopFormatter.format(req.totalPagadoCop),
                                    fontWeight = FontWeight.Bold,
                                    color = CuidoTrustGreen
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}

@Composable
fun AccountHelpCenterDialog(
    onOpenLegalDoc: (LegalDocumentType) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Centro de ayuda Cuido", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "¿Necesitas ayuda con una reserva, pago protegido o verificación?",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(shape = RoundedCornerShape(12.dp), color = CuidoTrustGreenSoft) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Canales oficiales de soporte", fontWeight = FontWeight.Bold, color = CuidoTrustGreen)
                        Text("Correo de soporte: soporte@cuido.co", style = MaterialTheme.typography.bodySmall)
                        Text("Protección de datos: somoscuidoco@gmail.com", style = MaterialTheme.typography.bodySmall)
                        Text("Atención: Medellín, Itagüí y Valle de Aburrá", style = MaterialTheme.typography.bodySmall)
                    }
                }
                OutlinedButton(
                    onClick = { onDismiss(); onOpenLegalDoc(LegalDocumentType.TERMINOS) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ver Términos y Pago Protegido")
                }
                OutlinedButton(
                    onClick = { onDismiss(); onOpenLegalDoc(LegalDocumentType.SEGURIDAD_PLAY) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Eliminación de datos y Soporte")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}

@Composable
fun AccountPublicClientPreviewDialog(
    user: Profile,
    pet: Pet?,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Tu perfil público", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AvatarCircle(
                        localUri = user.fotoUrl,
                        fallbackRes = user.avatarRes,
                        nameForInitial = user.nombre,
                        size = 56.dp,
                        contentDescription = user.nombre
                    )
                    Column {
                        Text(user.nombre, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("Cliente en ${user.zona}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                HorizontalDivider()
                if (pet != null) {
                    Text("Mascota registrada", fontWeight = FontWeight.Bold, color = CuidoTrustGreen)
                    Text("${pet.nombre} · ${pet.tipo.label} · ${pet.raza.ifBlank { "Raza sin especificar" }} (${pet.edad.ifBlank { "Edad sin especificar" }})")
                    if (pet.cuidadosEspeciales.isNotBlank()) {
                        Text("Cuidados: ${pet.cuidadosEspeciales}", style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    Text("Aún no registras una mascota.", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountSettingsDialog(
    user: Profile,
    settings: CuidoUserSettings,
    onUpdateSettings: ((CuidoUserSettings) -> CuidoUserSettings) -> Unit,
    onUpdateZone: (String) -> Unit,
    onChangePassword: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onOpenLegalDoc: (LegalDocumentType) -> Unit,
    onOpenHelp: () -> Unit,
    onDeleteAccount: () -> Unit,
    onClose: () -> Unit
) {
    var emergencyName by remember(settings.emergencyContactName) { mutableStateOf(settings.emergencyContactName) }
    var emergencyPhone by remember(settings.emergencyContactPhone) { mutableStateOf(settings.emergencyContactPhone) }
    var selectedZone by remember(user.zona) { mutableStateOf(user.zona) }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPasswords by remember { mutableStateOf(false) }
    var passwordMsg by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onClose, modifier = Modifier.testTag("settings_back_btn")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                        }
                        Text(
                            text = "Configuración",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Notificaciones push por tipo
                item {
                    SettingsSectionCard(title = "Notificaciones push") {
                        SettingsSwitchRow(
                            title = "Mensajes de Chat Cuido",
                            checked = settings.pushChatMessages,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(pushChatMessages = v) } }
                        )
                        SettingsSwitchRow(
                            title = "Solicitudes nuevas",
                            checked = settings.pushNewRequests,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(pushNewRequests = v) } }
                        )
                        SettingsSwitchRow(
                            title = "Cambios de estado",
                            checked = settings.pushStatusChanges,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(pushStatusChanges = v) } }
                        )
                        SettingsSwitchRow(
                            title = "Pagos y recibos",
                            checked = settings.pushPaymentsReceipts,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(pushPaymentsReceipts = v) } }
                        )
                        SettingsSwitchRow(
                            title = "Recordatorios de servicios",
                            checked = settings.pushServiceReminders,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(pushServiceReminders = v) } }
                        )
                        SettingsSwitchRow(
                            title = "Novedades de Cuido",
                            checked = settings.pushCuidoNews,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(pushCuidoNews = v) } }
                        )
                        HorizontalDivider()
                        SettingsSwitchRow(
                            title = "Sonido de notificaciones",
                            checked = settings.notificationSound,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(notificationSound = v) } }
                        )
                        SettingsSwitchRow(
                            title = "Vibración",
                            checked = settings.notificationVibration,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(notificationVibration = v) } }
                        )
                    }
                }

                // 2. Apariencia y tamaño de letra
                item {
                    SettingsSectionCard(title = "Apariencia y lectura") {
                        Text("Tema de la aplicación", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CuidoAppearanceMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.appearanceMode == mode,
                                    onClick = { onUpdateSettings { it.copy(appearanceMode = mode) } },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Tamaño de letra", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CuidoFontScale.entries.forEach { fs ->
                                FilterChip(
                                    selected = settings.fontScale == fs,
                                    onClick = { onUpdateSettings { it.copy(fontScale = fs) } },
                                    label = { Text(fs.label) }
                                )
                            }
                        }
                    }
                }

                // 3. País, idioma y zona/sector
                item {
                    SettingsSectionCard(title = "Ubicación, país e idioma") {
                        Text("País", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Colombia").forEach { c ->
                                FilterChip(
                                    selected = settings.country == c,
                                    onClick = { onUpdateSettings { it.copy(country = c) } },
                                    label = { Text(c) }
                                )
                            }
                        }
                        Text("Idioma", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Español", "English").forEach { lang ->
                                FilterChip(
                                    selected = settings.language == lang,
                                    onClick = { onUpdateSettings { it.copy(language = lang) } },
                                    label = { Text(lang) }
                                )
                            }
                        }
                        Text("Zona o sector donde vives o prestas el servicio", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            VALLE_DE_ABURRA_ZONES.forEach { z ->
                                FilterChip(
                                    selected = selectedZone.equals(z, ignoreCase = true),
                                    onClick = {
                                        selectedZone = z
                                        onUpdateZone(z)
                                    },
                                    label = { Text(z) }
                                )
                            }
                        }
                    }
                }

                // 4. Contacto de emergencia
                item {
                    SettingsSectionCard(title = "Contacto de emergencia") {
                        OutlinedTextField(
                            value = emergencyName,
                            onValueChange = { emergencyName = it },
                            label = { Text("Nombre del contacto") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = emergencyPhone,
                            onValueChange = { emergencyPhone = it },
                            label = { Text("Teléfono de emergencia") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onUpdateSettings {
                                    it.copy(
                                        emergencyContactName = emergencyName.trim(),
                                        emergencyContactPhone = emergencyPhone.trim()
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Guardar contacto de emergencia")
                        }
                    }
                }

                // 5. Cambiar contraseña
                item {
                    SettingsSectionCard(title = "Cambiar contraseña") {
                        val strength = PasswordStrengthEvaluator.evaluate(newPassword)
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it; passwordMsg = null },
                            label = { Text("Nueva contraseña (mín. 8 caracteres y 1 símbolo)") },
                            singleLine = true,
                            visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPasswords = !showPasswords }) {
                                    Icon(
                                        imageVector = if (showPasswords) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Ver contraseña"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (newPassword.isNotEmpty()) {
                            Text(
                                "Seguridad: ${strength.level.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (strength.isValid) CuidoTrustGreen else CuidoCoral
                            )
                        }
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it; passwordMsg = null },
                            label = { Text("Confirmar nueva contraseña") },
                            singleLine = true,
                            visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        passwordMsg?.let { (ok, msg) ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (ok) CuidoTrustGreen else CuidoDanger
                            )
                        }
                        Button(
                            onClick = {
                                onChangePassword(newPassword, confirmPassword) { res ->
                                    passwordMsg = if (res.isSuccess) {
                                        newPassword = ""
                                        confirmPassword = ""
                                        true to "Contraseña actualizada correctamente."
                                    } else {
                                        false to (res.exceptionOrNull()?.message ?: "No se pudo cambiar la contraseña.")
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Actualizar contraseña")
                        }
                    }
                }

                // 6. Legal, privacidad y seguridad (reutilizando documentos existentes)
                item {
                    SettingsSectionCard(title = "Legal, privacidad y seguridad") {
                        LegalLinkRowInline(
                            icon = Icons.Rounded.Gavel,
                            title = "Términos y Condiciones",
                            subtitle = "Tarifas COP, pagos protegidos y Ley Kiara 2480",
                            onClick = { onClose(); onOpenLegalDoc(LegalDocumentType.TERMINOS) }
                        )
                        HorizontalDivider()
                        LegalLinkRowInline(
                            icon = Icons.Rounded.PrivacyTip,
                            title = "Política de Privacidad",
                            subtitle = "Tratamiento de datos Ley 1581 de 2012",
                            onClick = { onClose(); onOpenLegalDoc(LegalDocumentType.PRIVACIDAD) }
                        )
                        HorizontalDivider()
                        LegalLinkRowInline(
                            icon = Icons.Rounded.PrivacyTip,
                            title = "Política de tratamiento de la información",
                            subtitle = "Autorización Ley 1581 · somoscuidoco@gmail.com",
                            onClick = { onClose(); onOpenLegalDoc(LegalDocumentType.POLITICA_TRATAMIENTO) }
                        )
                        HorizontalDivider()
                        LegalLinkRowInline(
                            icon = Icons.Rounded.Security,
                            title = "Eliminación de datos y Soporte",
                            subtitle = "Control de datos y atención: soporte@cuido.co",
                            onClick = { onClose(); onOpenLegalDoc(LegalDocumentType.SEGURIDAD_PLAY) }
                        )
                    }
                }

                // 7. Ayuda y versión
                item {
                    SettingsSectionCard(title = "Ayuda y versión") {
                        OutlinedButton(
                            onClick = onOpenHelp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Support, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Abrir Centro de ayuda")
                        }
                        Text(
                            text = "Cuido · Versión ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 8. Eliminar cuenta al final en rojo
                item {
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("settings_delete_account_btn"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CuidoDanger.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CuidoDanger)
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Eliminar mi cuenta", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            icon = { Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = CuidoDanger) },
            title = { Text("Eliminar cuenta en Cuido", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Se eliminarán permanentemente los datos de ${user.correo}. Esta acción no se puede deshacer.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onClose()
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CuidoDanger)
                ) {
                    Text("Eliminar definitivamente")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = CuidoWhite, checkedTrackColor = CuidoTrustGreen)
        )
    }
}

@Composable
private fun LegalLinkRowInline(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
