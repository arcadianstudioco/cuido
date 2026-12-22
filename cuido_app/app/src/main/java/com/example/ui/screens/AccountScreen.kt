package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.UploadFile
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
import androidx.compose.runtime.mutableStateListOf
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
import com.example.model.AlliedStore
import com.example.model.BookingFlowStatus
import com.example.model.Caregiver
import com.example.model.CaregiverServiceItem
import com.example.model.CaregiverVerification
import com.example.model.ChatMessage
import com.example.model.CommunityPost
import com.example.model.CopFormatter
import com.example.model.Favorite
import com.example.model.PaymentChannelMode
import com.example.model.PaymentMethod
import com.example.model.PaymentSettings
import com.example.model.Pet
import com.example.model.PetType
import com.example.model.Profile
import com.example.model.RequestStatus
import com.example.model.Review
import com.example.model.ServiceCategory
import com.example.model.ServiceRequest
import com.example.model.ServiceUnit
import com.example.model.StoreCategory
import com.example.model.StorePlan
import com.example.model.StoreStatus
import com.example.model.UserRole
import com.example.model.VALLE_DE_ABURRA_ZONES
import com.example.model.VerificationDocType
import com.example.model.VerificationMethod
import com.example.model.VerificationStatus
import com.example.ui.components.AvatarCircle
import com.example.ui.components.CaregiverPhoto
import com.example.ui.components.CuidoCleanFooter
import com.example.ui.components.CuidoLogo
import com.example.ui.components.CuidoVerifiedPawBadge
import com.example.ui.components.FlowStatusPill
import com.example.ui.components.PaymentReceiptDialog
import com.example.ui.components.QrMatrixPreview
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
import com.example.util.ImageCompressionPreset
import java.util.UUID

@Composable
fun AccountDashboardScreen(
    user: Profile,
    pet: Pet?,
    allClients: List<Profile>,
    allCaregivers: List<Caregiver>,
    allStores: List<AlliedStore>,
    requests: List<ServiceRequest>,
    reviews: List<Review>,
    favorites: List<Favorite>,
    chatMessages: List<ChatMessage>,
    verifications: List<CaregiverVerification>,
    paymentSettings: PaymentSettings,
    communityPosts: List<CommunityPost>,
    antiBypassAlerts: List<com.example.model.AntiBypassAlert> = emptyList(),
    userSettings: com.example.model.CuidoUserSettings = com.example.model.CuidoUserSettings(),
    profileCompletionCollapsed: Boolean,
    croppedPhotoPath: String?,
    croppedCaregiverBanners: List<String>,
    croppedClientPhotoPath: String?,
    croppedPetPhotoPath: String?,
    croppedStoreLogoPath: String?,
    croppedStoreProductPath: String?,
    onToggleCompletionCollapsed: (Boolean) -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onOpenPhotoCropper: (Uri) -> Unit,
    onOpenBannerCropper: (Uri) -> Unit,
    onRemoveBanner: (String) -> Unit,
    onLoadBannersDraft: (List<String>) -> Unit,
    onOpenClientPhotoCropper: (Uri) -> Unit,
    onOpenPetPhotoCropper: (Uri) -> Unit,
    onOpenStoreLogoCropper: (Uri) -> Unit,
    onOpenStoreProductCropper: (Uri) -> Unit,
    onClearStoreProductPhoto: () -> Unit,
    onCompressDocumentImage: (Uri, ImageCompressionPreset, (String?) -> Unit) -> Unit,
    onToggleCaregiverActive: (caregiverId: String, active: Boolean) -> Unit,
    onUpdateCaregiverProfile: (
        caregiverId: String,
        categoria: ServiceCategory,
        especialidad: String,
        zona: String,
        experiencia: String,
        servicesList: List<CaregiverServiceItem>,
        fotoLocalUri: String?,
        bannerUris: List<String>?
    ) -> Unit,
    onSubmitVerification: (
        caregiverId: String,
        caregiverName: String,
        docType: VerificationDocType,
        frenteUri: String?,
        reversoUri: String?,
        method: VerificationMethod,
        qrToken: String?,
        qrExpiraEnMillis: Long
    ) -> Unit,
    onGenerateQrVerificationSession: (caregiverId: String, caregiverName: String, docType: VerificationDocType) -> CaregiverVerification,
    onContinueQrVerification: (caregiverId: String, caregiverName: String, token: String, (CaregiverVerification) -> Unit) -> Unit,
    onUpdateClientPet: (nombre: String, tipo: PetType, raza: String, edad: String, fotoUri: String?, cuidadosEspeciales: String) -> Unit,
    onUpdateClientProfile: (
        nombre: String,
        telefono: String,
        zona: String,
        fotoUri: String?,
        petNombre: String,
        petTipo: PetType,
        petRaza: String,
        petEdad: String,
        petFotoUri: String?,
        cuidadosEspeciales: String
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    onSubmitClientPaymentReceipt: (
        requestId: String,
        metodoPago: PaymentMethod,
        canalPago: PaymentChannelMode,
        referencia: String,
        fotoUri: String?
    ) -> Unit = { _, _, _, _, _ -> },
    onCaregiverFinishService: (requestId: String) -> Unit,
    onClientConfirmDone: (requestId: String) -> Unit,
    onAdminVerifyPayment: (requestId: String) -> Unit,
    onAdminReleasePayment: (requestId: String) -> Unit,
    onAdminReviewVerification: (verificationId: String, caregiverId: String, approve: Boolean) -> Unit,
    onAdminSavePaymentSettings: (PaymentSettings) -> Unit,
    onAdminModeratePost: (postId: String, hide: Boolean) -> Unit,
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
    onAddOrUpdateStoreProduct: (
        storeId: String,
        productId: String?,
        nombre: String,
        presentacion: String,
        precioCop: Int,
        descripcion: String,
        fotoUrl: String?,
        removePhoto: Boolean
    ) -> Unit,
    onDeleteStoreProduct: (storeId: String, productId: String) -> Unit,
    onApproveStore: (storeId: String, plan: StorePlan, status: StoreStatus) -> Unit,
    onOpenStoreChat: (storeId: String, clientId: String) -> Unit,
    onOpenRequestChat: (ServiceRequest) -> Unit = {},
    onOpenCaregiver: (Caregiver) -> Unit,
    onGoToExplore: () -> Unit = {},
    onGoToRequests: () -> Unit,
    onGoToChat: () -> Unit = {},
    onGoToCommunity: () -> Unit = {},
    onGoToStores: () -> Unit = {},
    onOpenLegalDoc: (LegalDocumentType) -> Unit,
    onUpdateUserSettings: ((com.example.model.CuidoUserSettings) -> com.example.model.CuidoUserSettings) -> Unit = {},
    onUpdateUserZone: (String) -> Unit = {},
    onChangePassword: (String, String, (Result<Unit>) -> Unit) -> Unit = { _, _, cb -> cb(Result.success(Unit)) },
    onSubmitServiceReview: (ServiceRequest, Double, String, (Result<Unit>) -> Unit) -> Unit = { _, _, _, cb -> cb(Result.success(Unit)) },
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Seguridad Admin: SOLO agencyarcadian@gmail.com puede ver Panel de administración
    val effectiveRole = if (user.rol == UserRole.ADMIN && !user.isAdmin) UserRole.CLIENTE else user.rol

    var showSettings by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showFavorites by remember { mutableStateOf(false) }
    var showPaymentMethods by remember { mutableStateOf(false) }
    var showAddresses by remember { mutableStateOf(false) }
    var showReviews by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var showReceiptsHistory by remember { mutableStateOf(false) }
    var showPublicClientPreview by remember { mutableStateOf(false) }
    var sharedReceiptTarget by remember { mutableStateOf<ServiceRequest?>(null) }

    val realNotifications = remember(user, requests, chatMessages, userSettings.readNotificationIds) {
        buildRealNotificationsForUser(user, requests, chatMessages, userSettings)
    }
    val unreadNotificationsCount = remember(realNotifications) {
        realNotifications.count { it.isUnread }
    }

    when (effectiveRole) {
        UserRole.CUIDADOR -> {
            val myCaregiver = allCaregivers.find { it.profileId == user.id }
                ?: allCaregivers.find { it.nombre.equals(user.nombre, ignoreCase = true) }
                ?: allCaregivers.first()
            val myVerification = verifications.find { it.caregiverId == myCaregiver.id }

            CaregiverDashboard(
                user = user,
                caregiver = myCaregiver,
                verification = myVerification,
                requests = requests.filter { it.cuidadorId == myCaregiver.id },
                reviews = reviews.filter { it.cuidadorId == myCaregiver.id },
                favoritesReceived = favorites.filter { it.cuidadorId == myCaregiver.id },
                unreadNotificationsCount = unreadNotificationsCount,
                croppedPhotoPath = croppedPhotoPath,
                croppedBanners = croppedCaregiverBanners,
                onSwitchRole = onSwitchRole,
                onOpenPhotoCropper = onOpenPhotoCropper,
                onOpenBannerCropper = onOpenBannerCropper,
                onRemoveBanner = onRemoveBanner,
                onLoadBannersDraft = onLoadBannersDraft,
                onCompressDocumentImage = onCompressDocumentImage,
                onToggleActive = { active -> onToggleCaregiverActive(myCaregiver.id, active) },
                onSaveEdit = { cat, esp, zona, exp, servicesList, photo, banners ->
                    onUpdateCaregiverProfile(myCaregiver.id, cat, esp, zona, exp, servicesList, photo, banners)
                },
                onSubmitVerification = { docType, frente, reverso, method, token, exp ->
                    onSubmitVerification(myCaregiver.id, myCaregiver.nombre, docType, frente, reverso, method, token, exp)
                },
                onGenerateQrSession = { docType ->
                    onGenerateQrVerificationSession(myCaregiver.id, myCaregiver.nombre, docType)
                },
                onContinueQr = { token, onLoaded ->
                    onContinueQrVerification(myCaregiver.id, myCaregiver.nombre, token, onLoaded)
                },
                onCaregiverFinishService = onCaregiverFinishService,
                onOpenCaregiverPreview = { onOpenCaregiver(myCaregiver) },
                onGoToRequests = onGoToRequests,
                onOpenNotifications = { showNotifications = true },
                onOpenSettings = { showSettings = true },
                onOpenLegalDoc = onOpenLegalDoc,
                onSignOut = onSignOut,
                onDeleteAccount = onDeleteAccount,
                modifier = modifier
            )
        }
        UserRole.TIENDA -> {
            val myStore = allStores.find { it.ownerId == user.id }
                ?: allStores.find { it.correo.equals(user.correo, ignoreCase = true) }
                ?: allStores.first()

            StoreDashboard(
                user = user,
                store = myStore,
                chatMessages = chatMessages,
                croppedStoreLogoPath = croppedStoreLogoPath,
                croppedStoreProductPath = croppedStoreProductPath,
                onSwitchRole = onSwitchRole,
                onOpenStoreLogoCropper = onOpenStoreLogoCropper,
                onOpenStoreProductCropper = onOpenStoreProductCropper,
                onClearStoreProductPhoto = onClearStoreProductPhoto,
                onUpdateStoreProfile = onUpdateStoreProfile,
                onAddOrUpdateProduct = onAddOrUpdateStoreProduct,
                onDeleteProduct = onDeleteStoreProduct,
                onOpenStoreChat = onOpenStoreChat,
                onOpenLegalDoc = onOpenLegalDoc,
                onSignOut = onSignOut,
                onDeleteAccount = onDeleteAccount,
                modifier = modifier
            )
        }
        UserRole.ADMIN -> {
            AdminDashboard(
                user = user,
                allClients = allClients,
                allCaregivers = allCaregivers,
                allStores = allStores,
                requests = requests,
                verifications = verifications,
                paymentSettings = paymentSettings,
                communityPosts = communityPosts,
                antiBypassAlerts = antiBypassAlerts,
                onCompressQrImage = onCompressDocumentImage,
                onAdminVerifyPayment = onAdminVerifyPayment,
                onAdminReleasePayment = onAdminReleasePayment,
                onAdminReviewVerification = onAdminReviewVerification,
                onAdminSavePaymentSettings = onAdminSavePaymentSettings,
                onAdminModeratePost = onAdminModeratePost,
                onApproveStore = onApproveStore,
                onOpenLegalDoc = onOpenLegalDoc,
                onSignOut = onSignOut,
                onDeleteAccount = onDeleteAccount,
                modifier = modifier
            )
        }
        UserRole.CLIENTE -> {
            ClientDashboard(
                user = user,
                pet = pet,
                allCaregivers = allCaregivers,
                paymentSettings = paymentSettings,
                myRequests = requests.filter { it.clienteId == user.id },
                myFavorites = favorites.filter { it.clienteId == user.id },
                unreadNotificationsCount = unreadNotificationsCount,
                croppedClientPhotoPath = croppedClientPhotoPath,
                croppedPetPhotoPath = croppedPetPhotoPath,
                onSwitchRole = onSwitchRole,
                onOpenClientPhotoCropper = onOpenClientPhotoCropper,
                onOpenPetPhotoCropper = onOpenPetPhotoCropper,
                onCompressReceiptImage = onCompressDocumentImage,
                onUpdatePet = onUpdateClientPet,
                onUpdateClientProfile = onUpdateClientProfile,
                onSubmitPaymentReceipt = onSubmitClientPaymentReceipt,
                onClientConfirmDone = onClientConfirmDone,
                onOpenRequestChat = onOpenRequestChat,
                onOpenCaregiver = onOpenCaregiver,
                onGoToExplore = onGoToExplore,
                onGoToRequests = onGoToRequests,
                onGoToChat = onGoToChat,
                onGoToCommunity = onGoToCommunity,
                onGoToStores = onGoToStores,
                onOpenNotifications = { showNotifications = true },
                onOpenSettings = { showSettings = true },
                onOpenFavorites = { showFavorites = true },
                onOpenPaymentMethods = { showPaymentMethods = true },
                onOpenAddresses = { showAddresses = true },
                onOpenReviews = { showReviews = true },
                onOpenHelp = { showHelp = true },
                onOpenReceiptsHistory = { showReceiptsHistory = true },
                onOpenPublicClientPreview = { showPublicClientPreview = true },
                onSignOut = onSignOut,
                modifier = modifier
            )
        }
    }

    if (showSettings) {
        AccountSettingsDialog(
            user = user,
            settings = userSettings,
            onUpdateSettings = onUpdateUserSettings,
            onUpdateZone = onUpdateUserZone,
            onChangePassword = onChangePassword,
            onOpenLegalDoc = onOpenLegalDoc,
            onOpenHelp = { showSettings = false; showHelp = true },
            onDeleteAccount = onDeleteAccount,
            onClose = { showSettings = false }
        )
    }

    if (showNotifications) {
        AccountNotificationsDialog(
            notifications = realNotifications,
            onMarkAllRead = { ids ->
                onUpdateUserSettings { it.copy(readNotificationIds = it.readNotificationIds + ids) }
            },
            onMarkSingleRead = { id ->
                onUpdateUserSettings { it.copy(readNotificationIds = it.readNotificationIds + id) }
            },
            onDismiss = { showNotifications = false }
        )
    }

    if (showFavorites) {
        AccountFavoritesDialog(
            favorites = favorites.filter { it.clienteId == user.id },
            caregivers = allCaregivers,
            onOpenCaregiver = onOpenCaregiver,
            onDismiss = { showFavorites = false }
        )
    }

    if (showPaymentMethods) {
        AccountSavedPaymentMethodsDialog(
            methods = userSettings.savedPaymentMethods,
            onSaveMethods = { list -> onUpdateUserSettings { it.copy(savedPaymentMethods = list) } },
            onDismiss = { showPaymentMethods = false }
        )
    }

    if (showAddresses) {
        AccountSavedAddressesDialog(
            addresses = userSettings.savedAddresses,
            onSaveAddresses = { list -> onUpdateUserSettings { it.copy(savedAddresses = list) } },
            onDismiss = { showAddresses = false }
        )
    }

    if (showReviews) {
        AccountReviewsDialog(
            user = user,
            activeRole = effectiveRole,
            reviews = reviews,
            completedRequests = requests,
            onSubmitReview = onSubmitServiceReview,
            onDismiss = { showReviews = false }
        )
    }

    if (showHelp) {
        AccountHelpCenterDialog(
            onOpenLegalDoc = onOpenLegalDoc,
            onDismiss = { showHelp = false }
        )
    }

    if (showReceiptsHistory) {
        val userPaid = requests.filter {
            (it.clienteId == user.id || it.cuidadorId == user.id || user.isAdmin) &&
                (it.flujoEstado != BookingFlowStatus.SOLICITADO || !it.comprobanteFotoUri.isNullOrBlank() || !it.comprobanteReferencia.isNullOrBlank())
        }
        AccountReceiptsHistoryDialog(
            paidRequests = userPaid,
            onSelectReceipt = { req -> sharedReceiptTarget = req },
            onDismiss = { showReceiptsHistory = false }
        )
    }

    if (showPublicClientPreview) {
        AccountPublicClientPreviewDialog(
            user = user,
            pet = pet,
            onDismiss = { showPublicClientPreview = false }
        )
    }

    sharedReceiptTarget?.let { req ->
        PaymentReceiptDialog(
            request = req,
            isCaregiverView = effectiveRole == UserRole.CUIDADOR,
            onDismiss = { sharedReceiptTarget = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RolePanelHeader(
    user: Profile,
    activeRole: UserRole,
    avatarUri: String?,
    fallbackAvatarRes: Int? = null,
    isVerified: Boolean = false,
    onAvatarClick: (() -> Unit)? = null,
    onSwitchRole: (UserRole) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CuidoLogo(fontSizeSp = 24)
            Surface(
                color = CuidoTrustGreenSoft,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, CuidoTrustGreen.copy(alpha = 0.25f))
            ) {
                Text(
                    text = activeRole.panelTitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = CuidoTrustGreen,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        val availableRoles = if (user.isAdmin) user.roles else user.roles.filter { it != UserRole.ADMIN }
        if (availableRoles.size > 1) {
            Surface(
                color = CuidoWhite,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CuidoBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(16.dp))
                        Text("Cambiar panel de rol", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = if (onAvatarClick != null) Modifier.clickable(onClick = onAvatarClick) else Modifier
            ) {
                AvatarCircle(
                    localUri = avatarUri,
                    fallbackRes = fallbackAvatarRes,
                    nameForInitial = user.nombre,
                    size = 68.dp,
                    contentDescription = "Foto de ${user.nombre}",
                    borderWidth = 2.dp,
                    borderColor = CuidoCoral
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Hola, ${user.nombre.substringBefore(" ")}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = CuidoInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isVerified) {
                        CuidoVerifiedPawBadge(size = 20.dp, showLabel = false)
                    }
                }
                Text(
                    text = user.correo,
                    style = MaterialTheme.typography.bodySmall,
                    color = CuidoInkMuted
                )
            }
        }
    }
}

@Composable
private fun CollapsibleProfileCompletionCard(
    percent: Int,
    steps: List<Pair<String, Boolean>>,
    collapsed: Boolean,
    onToggleCollapsed: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
        border = BorderStroke(1.dp, CuidoBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleCollapsed(!collapsed) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Completa tu perfil ($percent%)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CuidoInk
                    )
                }
                Surface(
                    color = CuidoTrustGreenSoft,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (collapsed) "Ver pasos" else "Ocultar",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CuidoTrustGreen
                        )
                        Icon(
                            imageVector = if (collapsed) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                            contentDescription = null,
                            tint = CuidoTrustGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { (percent / 100f).coerceIn(0f, 1f) },
                color = if (percent >= 100) CuidoTrustGreen else CuidoCoral,
                trackColor = CuidoBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )

            AnimatedVisibility(visible = !collapsed) {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    steps.forEach { (label, done) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (done) CuidoTrustGreen else CuidoBorder,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (done) CuidoInk else CuidoInkMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CaregiverDashboard(
    user: Profile,
    caregiver: Caregiver,
    verification: CaregiverVerification?,
    requests: List<ServiceRequest>,
    reviews: List<Review>,
    favoritesReceived: List<Favorite>,
    unreadNotificationsCount: Int = 0,
    croppedPhotoPath: String?,
    croppedBanners: List<String>,
    onSwitchRole: (UserRole) -> Unit,
    onOpenPhotoCropper: (Uri) -> Unit,
    onOpenBannerCropper: (Uri) -> Unit,
    onRemoveBanner: (String) -> Unit,
    onLoadBannersDraft: (List<String>) -> Unit,
    onCompressDocumentImage: (Uri, ImageCompressionPreset, (String?) -> Unit) -> Unit,
    onToggleActive: (Boolean) -> Unit,
    onSaveEdit: (
        categoria: ServiceCategory,
        especialidad: String,
        zona: String,
        experiencia: String,
        servicesList: List<CaregiverServiceItem>,
        fotoLocalUri: String?,
        bannerUris: List<String>?
    ) -> Unit,
    onSubmitVerification: (
        docType: VerificationDocType,
        frenteUri: String?,
        reversoUri: String?,
        method: VerificationMethod,
        qrToken: String?,
        qrExpiraEnMillis: Long
    ) -> Unit,
    onGenerateQrSession: (VerificationDocType) -> CaregiverVerification,
    onContinueQr: (String, (CaregiverVerification) -> Unit) -> Unit,
    onCaregiverFinishService: (requestId: String) -> Unit,
    onOpenCaregiverPreview: () -> Unit,
    onGoToRequests: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenLegalDoc: (LegalDocumentType) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditDialog by remember { mutableStateOf(false) }

    val steps = listOf(
        "Foto de perfil y banners cargados" to (!caregiver.fotoLocalUri.isNullOrBlank() || caregiver.bannerUris.isNotEmpty()),
        "Al menos 1 servicio y tarifa en COP" to caregiver.servicesList.isNotEmpty(),
        "Verificación de identidad aprobada" to caregiver.verified,
        "Contrato Cuido firmado" to !user.contractAcceptedAt.isNullOrBlank()
    )
    val completionPct = (steps.count { it.second } * 100) / steps.size
    val missingItems = steps.filter { !it.second }.map { it.first }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onOpenPhotoCropper(uri)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AccountMockupHeader(
                user = user,
                activeRole = UserRole.CUIDADOR,
                avatarUri = croppedPhotoPath ?: caregiver.fotoLocalUri,
                fallbackAvatarRes = if ((croppedPhotoPath ?: caregiver.fotoLocalUri).isNullOrBlank() && !caregiver.esEjemplo) null else caregiver.avatarRes,
                isVerified = caregiver.verified,
                unreadNotificationsCount = unreadNotificationsCount,
                onSwitchRole = onSwitchRole,
                onOpenNotifications = onOpenNotifications,
                onOpenSettings = onOpenSettings,
                onEditProfile = { showEditDialog = true },
                onConfirmSignOut = onSignOut,
                onAvatarClick = {
                    avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
        }

        item {
            ProfileCompletenessMockupCard(
                percent = completionPct,
                missingItems = missingItems,
                onViewPublicProfile = onOpenCaregiverPreview,
                onCompleteMissing = { showEditDialog = true }
            )
        }

        // SOLICITUDES ARRIBA como bloque principal
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                border = BorderStroke(1.5.dp, CuidoCoral.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Solicitudes recibidas (${requests.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CuidoInk
                        )
                        TextButton(onClick = onGoToRequests) {
                            Text("Ver todas", color = CuidoCoral, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (requests.isEmpty()) {
                        Text(
                            text = "Aún no tienes solicitudes nuevas. Completa tus servicios, fotos y verificación para destacar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInkMuted
                        )
                    } else {
                        requests.take(3).forEachIndexed { index, req ->
                            if (index > 0) HorizontalDivider(color = CuidoBorder)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${req.servicio} · ${req.clienteNombre}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                                        Text("${req.fecha} · ${req.hora} · Recibes ${CopFormatter.format(req.netoCuidadorCop)}", style = MaterialTheme.typography.bodySmall, color = CuidoTrustGreen)
                                    }
                                    FlowStatusPill(flow = req.flujoEstado)
                                }
                                if (req.caregiverFinishedAt == null && req.estado != RequestStatus.RECHAZADA && req.estado != RequestStatus.CANCELADA) {
                                    OutlinedButton(
                                        onClick = { onCaregiverFinishService(req.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, CuidoCoral)
                                    ) {
                                        Text("Marcar «Servicio terminado»", color = CuidoCoral, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Acciones de perfil + Editar perfil VISIBLE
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Estado en Explorar", style = MaterialTheme.typography.titleSmall, color = CuidoInk)
                            Text(
                                text = if (caregiver.activo) "Activo y visible para clientes" else "Perfil pausado",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (caregiver.activo) CuidoTrustGreen else CuidoInkMuted
                            )
                        }
                        Switch(
                            checked = caregiver.activo,
                            onCheckedChange = onToggleActive,
                            colors = SwitchDefaults.colors(checkedThumbColor = CuidoWhite, checkedTrackColor = CuidoTrustGreen)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onLoadBannersDraft(caregiver.bannerUris)
                                showEditDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                            modifier = Modifier.weight(1f).testTag("caregiver_edit_profile_btn")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Editar perfil", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenCaregiverPreview,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CuidoTrustGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Ver perfil público", color = CuidoTrustGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // VERIFICA TU CUENTA + QR + CAJAS TAMAÑO CÉDULA
        item {
            CaregiverVerificationCard(
                caregiver = caregiver,
                verification = verification,
                onCompressDoc = onCompressDocumentImage,
                onSubmitVerification = onSubmitVerification,
                onGenerateQrSession = onGenerateQrSession,
                onContinueQr = onContinueQr
            )
        }

        // Métricas + Servicios actuales
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Solicitudes", "${requests.size}", Modifier.weight(1f))
                StatCard("Reseñas", "${reviews.size}", Modifier.weight(1f))
                StatCard("Favoritos", "${favoritesReceived.size}", Modifier.weight(1f))
            }
        }

        item {
            Card(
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
                        Text("Mis servicios (${caregiver.servicesList.size})", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                        TextButton(onClick = {
                            onLoadBannersDraft(caregiver.bannerUris)
                            showEditDialog = true
                        }) {
                            Text("+ Agregar / editar", color = CuidoCoral, fontWeight = FontWeight.Bold)
                        }
                    }
                    caregiver.servicesList.forEach { srv ->
                        Text(
                            text = "• ${srv.tipo.label} (${srv.unidad.label}) · ${srv.zona} · ${CopFormatter.format(srv.precioCop)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInk
                        )
                    }
                }
            }
        }

        item {
            LegalAndAccountActionsSection(
                userEmail = user.correo,
                isCaregiver = true,
                onOpenLegalDoc = onOpenLegalDoc,
                onSignOut = onSignOut,
                onDeleteAccount = onDeleteAccount
            )
        }

        item {
            CuidoCleanFooter()
        }
    }

    if (showEditDialog) {
        CaregiverEditProfileModal(
            caregiver = caregiver,
            croppedAvatarPath = croppedPhotoPath,
            croppedBanners = croppedBanners,
            onOpenAvatarCropper = onOpenPhotoCropper,
            onOpenBannerCropper = onOpenBannerCropper,
            onRemoveBanner = onRemoveBanner,
            onDismiss = { showEditDialog = false },
            onSave = { cat, esp, zona, exp, srvList, avatar, banners ->
                onSaveEdit(cat, esp, zona, exp, srvList, avatar, banners)
                showEditDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CaregiverVerificationCard(
    caregiver: Caregiver,
    verification: CaregiverVerification?,
    onCompressDoc: (Uri, ImageCompressionPreset, (String?) -> Unit) -> Unit,
    onSubmitVerification: (
        docType: VerificationDocType,
        frenteUri: String?,
        reversoUri: String?,
        method: VerificationMethod,
        qrToken: String?,
        qrExpiraEnMillis: Long
    ) -> Unit,
    onGenerateQrSession: (VerificationDocType) -> CaregiverVerification,
    onContinueQr: (String, (CaregiverVerification) -> Unit) -> Unit
) {
    var selectedDocType by remember(verification) {
        mutableStateOf(verification?.documentoTipo ?: VerificationDocType.CEDULA_CIUDADANIA)
    }
    var method by remember(verification) {
        mutableStateOf(verification?.metodo ?: VerificationMethod.MANUAL)
    }
    var frenteUri by remember(verification) { mutableStateOf(verification?.frenteUrl) }
    var reversoUri by remember(verification) { mutableStateOf(verification?.reversoUrl) }
    var qrSession by remember(verification) { mutableStateOf(verification) }
    var manualQrCode by remember { mutableStateOf("") }
    var docError by remember { mutableStateOf<String?>(null) }

    val frentePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onCompressDoc(uri, ImageCompressionPreset.DOCUMENT) { path ->
                if (path != null) {
                    frenteUri = path
                    docError = null
                }
            }
        }
    }
    val reversoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onCompressDoc(uri, ImageCompressionPreset.DOCUMENT) { path ->
                if (path != null) {
                    reversoUri = path
                    docError = null
                }
            }
        }
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
        border = BorderStroke(1.dp, if (caregiver.verified) CuidoTrustGreen else CuidoBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = CuidoTrustGreen)
                    Text("Verifica tu cuenta", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                }
                val statusLabel = when {
                    caregiver.verified -> "Aprobado ✓"
                    verification?.estado == VerificationStatus.EN_REVISION -> "En revisión"
                    verification?.estado == VerificationStatus.RECHAZADA -> "Rechazada"
                    else -> "Sin verificar"
                }
                Surface(
                    color = when {
                        caregiver.verified -> CuidoTrustGreenSoft
                        verification?.estado == VerificationStatus.EN_REVISION -> CuidoAmberSoft
                        verification?.estado == VerificationStatus.RECHAZADA -> CuidoDangerSoft
                        else -> CuidoCream
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            caregiver.verified -> CuidoTrustGreen
                            verification?.estado == VerificationStatus.EN_REVISION -> Color(0xFF8C5B00)
                            verification?.estado == VerificationStatus.RECHAZADA -> CuidoDanger
                            else -> CuidoInkMuted
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (caregiver.verified) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CuidoVerifiedPawBadge(size = 24.dp, showLabel = true)
                    Text(
                        text = "Tu insignia Verificado ya es visible en Explorar y en tu perfil. Tus documentos son 100% privados.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CuidoTrustGreen
                    )
                }
            } else {
                Text(
                    text = "Elige tu documento y sube ambos lados en formato comprimido. Nunca serán públicos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CuidoInkMuted
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VerificationDocType.entries.forEach { doc ->
                        FilterChip(
                            selected = selectedDocType == doc,
                            onClick = { selectedDocType = doc },
                            label = { Text(doc.label) }
                        )
                    }
                }

                // Opciones Verificar manual / Verificar con código QR
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VerificationMethod.entries.forEach { m ->
                        FilterChip(
                            selected = method == m,
                            onClick = {
                                method = m
                                if (m == VerificationMethod.QR && qrSession?.qrToken.isNullOrBlank()) {
                                    qrSession = onGenerateQrSession(selectedDocType)
                                }
                            },
                            label = { Text(m.label) },
                            leadingIcon = {
                                Icon(
                                    if (m == VerificationMethod.QR) Icons.Rounded.QrCode2 else Icons.Rounded.UploadFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }

                if (method == VerificationMethod.QR) {
                    val activeToken = qrSession?.qrToken ?: "CUIDO-QR-DEMO"
                    Surface(
                        color = CuidoCream,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CuidoBorder)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QrMatrixPreview(payload = "CUIDO|VERIFY|$activeToken", size = 128.dp)
                            Text(
                                text = "Token temporal (vence en 15 min): $activeToken",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = CuidoTrustGreen
                            )
                            Text(
                                text = "Si empezaste en la web, escribe el código QR aquí para continuar exactamente donde quedaste:",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInkMuted
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = manualQrCode,
                                    onValueChange = { manualQrCode = it },
                                    label = { Text("Código QR web") },
                                    singleLine = true,
                                    colors = cuidoFieldColors(),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        onContinueQr(manualQrCode) { loaded ->
                                            qrSession = loaded
                                            selectedDocType = loaded.documentoTipo
                                            frenteUri = loaded.frenteUrl
                                            reversoUri = loaded.reversoUrl
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen)
                                ) {
                                    Text("Continuar")
                                }
                            }
                        }
                    }
                }

                // Cajas compactas tamaño cédula: Frente y Reverso
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactIdBox(
                        title = "Frente del documento",
                        imageUri = frenteUri,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            frentePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    )
                    CompactIdBox(
                        title = "Reverso del documento",
                        imageUri = reversoUri,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            reversoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    )
                }

                if (docError != null) {
                    Text(docError ?: "", style = MaterialTheme.typography.bodySmall, color = CuidoDanger)
                }

                Button(
                    onClick = {
                        if (frenteUri.isNullOrBlank() || reversoUri.isNullOrBlank()) {
                            docError = "Adjunta tanto el frente como el reverso del documento."
                        } else {
                            docError = null
                            onSubmitVerification(
                                selectedDocType,
                                frenteUri,
                                reversoUri,
                                method,
                                qrSession?.qrToken,
                                qrSession?.qrExpiraEnMillis ?: 0L
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Enviar verificación a revisión", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CompactIdBox(
    title: String,
    imageUri: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = CuidoCream,
        border = BorderStroke(1.dp, if (!imageUri.isNullOrBlank()) CuidoTrustGreen else CuidoBorder),
        modifier = modifier.height(92.dp)
    ) {
        if (!imageUri.isNullOrBlank()) {
            Box(modifier = Modifier.fillMaxSize()) {
                CaregiverPhoto(
                    localUri = imageUri,
                    fallbackRes = null,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = CuidoTrustGreen.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(6.dp)
                ) {
                    Text(
                        text = "$title ✓",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CuidoWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(20.dp))
                Spacer(Modifier.height(4.dp))
                Text(title, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = CuidoInk)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CaregiverEditProfileModal(
    caregiver: Caregiver,
    croppedAvatarPath: String?,
    croppedBanners: List<String>,
    onOpenAvatarCropper: (Uri) -> Unit,
    onOpenBannerCropper: (Uri) -> Unit,
    onRemoveBanner: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (
        categoria: ServiceCategory,
        especialidad: String,
        zona: String,
        experiencia: String,
        servicesList: List<CaregiverServiceItem>,
        fotoLocalUri: String?,
        bannerUris: List<String>?
    ) -> Unit
) {
    var especialidad by remember { mutableStateOf(caregiver.especialidad) }
    var zona by remember { mutableStateOf(caregiver.zona) }
    var experiencia by remember { mutableStateOf(caregiver.experiencia) }
    val editedServices = remember {
        mutableStateListOf<CaregiverServiceItem>().apply {
            addAll(caregiver.servicesList.ifEmpty {
                listOf(CaregiverServiceItem("srv-1", caregiver.id, caregiver.categoria, caregiver.zona, caregiver.precioMinimoCop))
            })
        }
    }
    var newTipo by remember { mutableStateOf(ServiceCategory.PASEOS) }
    var newZona by remember { mutableStateOf(caregiver.zona) }
    var newPrecio by remember { mutableStateOf("35000") }
    var newUnidad by remember { mutableStateOf(ServiceUnit.DIA) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onOpenAvatarCropper(uri)
    }
    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onOpenBannerCropper(uri)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CuidoWhite,
        title = { Text("Editar perfil de cuidador", fontWeight = FontWeight.Bold, color = CuidoInk) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Foto de perfil (rostro)", style = MaterialTheme.typography.labelLarge, color = CuidoInk)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AvatarCircle(
                        localUri = croppedAvatarPath ?: caregiver.fotoLocalUri,
                        fallbackRes = if ((croppedAvatarPath ?: caregiver.fotoLocalUri).isNullOrBlank() && !caregiver.esEjemplo) null else caregiver.avatarRes,
                        nameForInitial = caregiver.nombre,
                        size = 54.dp,
                        contentDescription = caregiver.nombre
                    )
                    OutlinedButton(onClick = {
                        avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Text("Cambiar foto")
                    }
                }

                Text("Banners / portada (${croppedBanners.size}/3)", style = MaterialTheme.typography.labelLarge, color = CuidoInk)
                if (croppedBanners.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        croppedBanners.forEach { uri ->
                            Box(modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp))) {
                                CaregiverPhoto(localUri = uri, fallbackRes = null, contentDescription = "Banner cuidador", modifier = Modifier.fillMaxSize())
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Quitar",
                                    tint = CuidoWhite,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .background(CuidoInk.copy(alpha = 0.7f), CircleShape)
                                        .size(18.dp)
                                        .clickable { onRemoveBanner(uri) }
                                )
                            }
                        }
                    }
                }
                if (croppedBanners.size < 3) {
                    OutlinedButton(onClick = {
                        bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Text("+ Agregar foto de banner")
                    }
                }

                OutlinedTextField(
                    value = especialidad,
                    onValueChange = { especialidad = it },
                    label = { Text("Titular / especialidad") },
                    singleLine = true,
                    colors = cuidoFieldColors()
                )
                OutlinedTextField(
                    value = zona,
                    onValueChange = { zona = it },
                    label = { Text("Zona / sector principal") },
                    singleLine = true,
                    colors = cuidoFieldColors()
                )
                OutlinedTextField(
                    value = experiencia,
                    onValueChange = { experiencia = it },
                    label = { Text("Experiencia cuidando mascotas") },
                    minLines = 2,
                    colors = cuidoFieldColors()
                )

                HorizontalDivider(color = CuidoBorder)
                Text("Servicios y tarifas (${editedServices.size})", style = MaterialTheme.typography.labelLarge, color = CuidoInk)
                editedServices.forEach { srv ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${srv.tipo.label} · ${CopFormatter.format(srv.precioCop)} ${srv.unidad.label}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        if (editedServices.size > 1) {
                            IconButton(onClick = { editedServices.remove(srv) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Quitar", tint = CuidoDanger)
                            }
                        }
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        ServiceCategory.PASEOS,
                        ServiceCategory.GUARDERIA,
                        ServiceCategory.ALOJAMIENTO,
                        ServiceCategory.CUIDADO_MASCOTA,
                        ServiceCategory.VISITAS_GATOS
                    ).forEach { cat ->
                        FilterChip(selected = newTipo == cat, onClick = { newTipo = cat }, label = { Text(cat.label) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = newZona,
                        onValueChange = { newZona = it },
                        label = { Text("Sector") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = newPrecio,
                        onValueChange = { newPrecio = it.filter { c -> c.isDigit() } },
                        label = { Text("COP") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ServiceUnit.entries.forEach { u ->
                        FilterChip(selected = newUnidad == u, onClick = { newUnidad = u }, label = { Text(u.label) })
                    }
                }
                OutlinedButton(onClick = {
                    editedServices.add(
                        CaregiverServiceItem(
                            id = "srv-${UUID.randomUUID().toString().take(6)}",
                            caregiverId = caregiver.id,
                            tipo = newTipo,
                            zona = newZona.ifBlank { zona },
                            precioCop = newPrecio.toIntOrNull()?.coerceAtLeast(10000) ?: 30000,
                            unidad = newUnidad
                        )
                    )
                }) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Text("Agregar otro servicio")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        editedServices.firstOrNull()?.tipo ?: caregiver.categoria,
                        especialidad.trim(),
                        zona.trim(),
                        experiencia.trim(),
                        editedServices.toList(),
                        croppedAvatarPath ?: caregiver.fotoLocalUri,
                        croppedBanners
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen)
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Guardar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = CuidoInkMuted) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClientDashboard(
    user: Profile,
    pet: Pet?,
    allCaregivers: List<Caregiver>,
    paymentSettings: PaymentSettings,
    myRequests: List<ServiceRequest>,
    myFavorites: List<Favorite>,
    unreadNotificationsCount: Int,
    croppedClientPhotoPath: String?,
    croppedPetPhotoPath: String?,
    onSwitchRole: (UserRole) -> Unit,
    onOpenClientPhotoCropper: (Uri) -> Unit,
    onOpenPetPhotoCropper: (Uri) -> Unit,
    onCompressReceiptImage: (Uri, ImageCompressionPreset, (String?) -> Unit) -> Unit,
    onUpdatePet: (nombre: String, tipo: PetType, raza: String, edad: String, fotoUri: String?, cuidadosEspeciales: String) -> Unit,
    onUpdateClientProfile: (
        nombre: String,
        telefono: String,
        zona: String,
        fotoUri: String?,
        petNombre: String,
        petTipo: PetType,
        petRaza: String,
        petEdad: String,
        petFotoUri: String?,
        cuidadosEspeciales: String
    ) -> Unit,
    onSubmitPaymentReceipt: (
        requestId: String,
        metodoPago: PaymentMethod,
        canalPago: PaymentChannelMode,
        referencia: String,
        fotoUri: String?
    ) -> Unit,
    onClientConfirmDone: (requestId: String) -> Unit,
    onOpenRequestChat: (ServiceRequest) -> Unit,
    onOpenCaregiver: (Caregiver) -> Unit,
    onGoToExplore: () -> Unit,
    onGoToRequests: () -> Unit,
    onGoToChat: () -> Unit,
    onGoToCommunity: () -> Unit,
    onGoToStores: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenPaymentMethods: () -> Unit,
    onOpenAddresses: () -> Unit,
    onOpenReviews: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenReceiptsHistory: () -> Unit,
    onOpenPublicClientPreview: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingClientProfile by remember { mutableStateOf(false) }
    var showMyPetDialog by remember { mutableStateOf(false) }
    var clientNombre by remember(user) { mutableStateOf(user.nombre) }
    var clientTelefono by remember(user) { mutableStateOf(user.telefono) }
    var clientZona by remember(user) { mutableStateOf(user.zona) }

    var petNombre by remember(pet) { mutableStateOf(pet?.nombre ?: "") }
    var petTipo by remember(pet) { mutableStateOf(pet?.tipo ?: PetType.PERRO) }
    var petRaza by remember(pet) { mutableStateOf(pet?.raza ?: "") }
    var petEdad by remember(pet) { mutableStateOf(pet?.edad ?: "") }
    var petCuidados by remember(pet) { mutableStateOf(pet?.cuidadosEspeciales ?: "") }

    var receiptTarget by remember { mutableStateOf<ServiceRequest?>(null) }
    var payDialogTarget by remember { mutableStateOf<ServiceRequest?>(null) }

    val clientAvatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onOpenClientPhotoCropper(uri)
    }
    val petPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onOpenPetPhotoCropper(uri)
    }

    val effectiveClientPhoto = croppedClientPhotoPath ?: user.fotoUrl
    val effectivePetPhoto = croppedPetPhotoPath ?: pet?.fotoUrl

    val paidRequests = remember(myRequests) {
        myRequests.filter { req ->
            req.flujoEstado != BookingFlowStatus.SOLICITADO ||
                !req.comprobanteFotoUri.isNullOrBlank() ||
                !req.comprobanteReferencia.isNullOrBlank() ||
                req.pagoProtegidoLiberado
        }
    }

    val steps = listOf(
        "Nombre y correo" to (user.nombre.isNotBlank() && user.correo.isNotBlank()),
        "Teléfono y zona" to (user.telefono.isNotBlank() && user.zona.isNotBlank()),
        "Foto de perfil" to !effectiveClientPhoto.isNullOrBlank(),
        "Datos de tu mascota" to !pet?.nombre.isNullOrBlank()
    )
    val completionPct = (steps.count { it.second } * 100) / steps.size
    val missingItems = steps.filter { !it.second }.map { it.first }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1 & 2. Encabezado del mockup: logo Cuido, campana + engranaje, foto circular, Hola [nombre], Editar perfil y Cerrar sesión
        item {
            AccountMockupHeader(
                user = user,
                activeRole = UserRole.CLIENTE,
                avatarUri = effectiveClientPhoto,
                fallbackAvatarRes = null,
                isVerified = false,
                unreadNotificationsCount = unreadNotificationsCount,
                onSwitchRole = onSwitchRole,
                onOpenNotifications = onOpenNotifications,
                onOpenSettings = onOpenSettings,
                onEditProfile = { editingClientProfile = !editingClientProfile },
                onConfirmSignOut = onSignOut,
                onAvatarClick = {
                    clientAvatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
        }

        // Edición de perfil cliente cuando se toca Editar perfil
        if (editingClientProfile) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, CuidoTrustGreen.copy(alpha = 0.45f)),
                    modifier = Modifier.padding(horizontal = 18.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Editar perfil de cliente",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AvatarCircle(
                                localUri = effectiveClientPhoto,
                                fallbackRes = null,
                                nameForInitial = clientNombre.ifBlank { user.nombre },
                                size = 54.dp,
                                contentDescription = "Foto de perfil cliente"
                            )
                            OutlinedButton(
                                onClick = {
                                    clientAvatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Cambiar foto")
                            }
                        }
                        OutlinedTextField(
                            value = clientNombre,
                            onValueChange = { clientNombre = it },
                            label = { Text("Nombre completo") },
                            singleLine = true,
                            colors = cuidoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = clientTelefono,
                                onValueChange = { clientTelefono = it },
                                label = { Text("Celular") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = cuidoFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = clientZona,
                                onValueChange = { clientZona = it },
                                label = { Text("Zona / sector") },
                                singleLine = true,
                                colors = cuidoFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Button(
                            onClick = {
                                onUpdateClientProfile(
                                    clientNombre.trim().ifBlank { user.nombre },
                                    clientTelefono.trim(),
                                    clientZona.trim().ifBlank { "Medellín" },
                                    effectiveClientPhoto,
                                    petNombre.trim().ifBlank { pet?.nombre ?: "Mi mascota" },
                                    petTipo,
                                    petRaza.trim(),
                                    petEdad.trim(),
                                    effectivePetPhoto,
                                    petCuidados.trim()
                                )
                                editingClientProfile = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Guardar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. Tarjeta «Perfil completo · [porcentaje real]%» + Ver mi perfil >
        item {
            Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                ProfileCompletenessMockupCard(
                    percent = completionPct,
                    missingItems = missingItems,
                    onViewPublicProfile = onOpenPublicClientPreview,
                    onCompleteMissing = {
                        if (pet?.nombre.isNullOrBlank()) showMyPetDialog = true
                        else editingClientProfile = true
                    }
                )
            }
        }

        // 4. MIS SOLICITUDES con estado vacío del mockup o solicitudes reales
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.padding(horizontal = 18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onGoToRequests),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mis solicitudes",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = CuidoCoral,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = myRequests.size.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CuidoWhite
                                    )
                                }
                            }
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Ver solicitudes",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (myRequests.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = CuidoTrustGreenSoft,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ReceiptLong,
                                        contentDescription = null,
                                        tint = CuidoTrustGreen,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Text(
                                text = "No tienes solicitudes por ahora",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Text(
                                text = "Explora cuidadores verificados y encuentra el apoyo que necesitas",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Button(
                                onClick = onGoToExplore,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Explorar cuidadores verificados", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        myRequests.take(5).forEachIndexed { idx, req ->
                            val caregiver = allCaregivers.find { it.id == req.cuidadorId }
                            val needsPayment = req.estado == RequestStatus.ACEPTADA &&
                                req.flujoEstado == BookingFlowStatus.SOLICITADO
                            val hasReceipt = req.flujoEstado != BookingFlowStatus.SOLICITADO ||
                                !req.comprobanteFotoUri.isNullOrBlank() ||
                                !req.comprobanteReferencia.isNullOrBlank()

                            if (idx > 0) HorizontalDivider(color = CuidoBorder)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AvatarCircle(
                                        localUri = caregiver?.fotoLocalUri,
                                        fallbackRes = caregiver?.fotoPrincipalRes,
                                        nameForInitial = req.cuidadorNombre,
                                        size = 46.dp,
                                        contentDescription = "Foto de ${req.cuidadorNombre}"
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "${req.cuidadorNombre} · ${req.servicio}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CuidoInk
                                        )
                                        Text(
                                            text = "${req.fecha} · ${req.hora} · ${req.cuidadorZona}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CuidoInkMuted
                                        )
                                        Text(
                                            text = CopFormatter.format(req.totalPagadoCop),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = CuidoTrustGreen
                                        )
                                    }
                                    FlowStatusPill(flow = req.flujoEstado)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onOpenRequestChat(req) },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, CuidoTrustGreen),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CuidoTrustGreen),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("Chat Cuido", fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    }
                                    if (needsPayment) {
                                        Button(
                                            onClick = { payDialogTarget = req },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("Pago protegido", fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                    } else if (hasReceipt) {
                                        OutlinedButton(
                                            onClick = { receiptTarget = req },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, CuidoCoral),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CuidoCoral),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("Recibo", fontWeight = FontWeight.SemiBold, maxLines = 1)
                                        }
                                    }
                                }

                                // Doble confirmación: botón visible SOLO cuando el cuidador marcó "Servicio terminado"
                                if (req.clientConfirmedAt == null && req.caregiverFinishedAt != null) {
                                    Button(
                                        onClick = { onClientConfirmDone(req.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(17.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Ya el servicio fue hecho", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Tarjeta Recibos y pago protegido (abre historial real)
        item {
            Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                AccountReceiptsProtectedBannerCard(
                    receiptsCount = paidRequests.size,
                    onOpenReceipts = onOpenReceiptsHistory
                )
            }
        }

        // 6. Cuadrícula de accesos del mockup (Favoritos, Notificaciones, Métodos de pago, Mis direcciones, Mi mascota, Mis reseñas, Centro de ayuda, Configuración)
        item {
            Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                AccountAccessGrid(
                    unreadNotificationsCount = unreadNotificationsCount,
                    showMyPetTile = true,
                    onOpenFavorites = onOpenFavorites,
                    onOpenNotifications = onOpenNotifications,
                    onOpenPaymentMethods = onOpenPaymentMethods,
                    onOpenAddresses = onOpenAddresses,
                    onOpenMyPet = { showMyPetDialog = true },
                    onOpenReviews = onOpenReviews,
                    onOpenHelp = onOpenHelp,
                    onOpenSettings = onOpenSettings
                )
            }
        }

        // 7. Explora en Cuido (conservado sin duplicar)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.padding(horizontal = 18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Explora en Cuido",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onGoToExplore,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CuidoTrustGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CuidoTrustGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Cuidadores verificados", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onGoToChat,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CuidoTrustGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CuidoTrustGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Chat Cuido", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onGoToCommunity,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CuidoCoral),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CuidoCoral),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Comunidad", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onGoToStores,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CuidoCoral),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CuidoCoral),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Tiendas aliadas", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        item {
            CuidoCleanFooter()
        }
    }

    if (showMyPetDialog) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showMyPetDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize().statusBarsPadding(),
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { showMyPetDialog = false }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                            }
                            Text(
                                text = "Mi mascota",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            ) { innerPad ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPad)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        AvatarCircle(
                            localUri = effectivePetPhoto,
                            fallbackRes = pet?.fotoRes,
                            nameForInitial = petNombre.ifBlank { "M" },
                            size = 76.dp,
                            contentDescription = "Foto mascota"
                        )
                        OutlinedButton(
                            onClick = {
                                petPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, CuidoCoral),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CuidoCoral)
                        ) {
                            Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Foto de mascota", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    OutlinedTextField(
                        value = petNombre,
                        onValueChange = { petNombre = it },
                        label = { Text("Nombre de mascota") },
                        singleLine = true,
                        colors = cuidoFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PetType.entries.forEach { t ->
                            FilterChip(
                                selected = petTipo == t,
                                onClick = { petTipo = t },
                                label = { Text(t.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CuidoCoralSoft,
                                    selectedLabelColor = CuidoCoral
                                )
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = petRaza,
                            onValueChange = { petRaza = it },
                            label = { Text("Raza") },
                            singleLine = true,
                            colors = cuidoFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = petEdad,
                            onValueChange = { petEdad = it },
                            label = { Text("Edad") },
                            singleLine = true,
                            colors = cuidoFieldColors(),
                            modifier = Modifier.width(116.dp)
                        )
                    }
                    OutlinedTextField(
                        value = petCuidados,
                        onValueChange = { petCuidados = it },
                        label = { Text("Cuidados especiales, alergias o rutina") },
                        minLines = 2,
                        maxLines = 4,
                        colors = cuidoFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onUpdatePet(
                                petNombre.trim().ifBlank { "Mi mascota" },
                                petTipo,
                                petRaza.trim(),
                                petEdad.trim(),
                                effectivePetPhoto,
                                petCuidados.trim()
                            )
                            showMyPetDialog = false
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("client_save_btn")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Guardar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    receiptTarget?.let { req ->
        PaymentReceiptDialog(
            request = req,
            isCaregiverView = false,
            onDismiss = { receiptTarget = null }
        )
    }

    payDialogTarget?.let { req ->
        ClientProtectedPaymentDialog(
            request = req,
            paymentSettings = paymentSettings,
            onCompressReceiptImage = onCompressReceiptImage,
            onDismiss = { payDialogTarget = null },
            onSubmit = { method, channel, ref, photoUri ->
                onSubmitPaymentReceipt(req.id, method, channel, ref, photoUri)
                payDialogTarget = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClientProtectedPaymentDialog(
    request: ServiceRequest,
    paymentSettings: PaymentSettings,
    onCompressReceiptImage: (Uri, ImageCompressionPreset, (String?) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (PaymentMethod, PaymentChannelMode, String, String?) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(request.metodoPago) }
    var selectedChannel by remember { mutableStateOf(PaymentChannelMode.QR) }
    var referencia by remember { mutableStateOf(request.comprobanteReferencia) }
    var proofUri by remember { mutableStateOf(request.comprobanteFotoUri) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val receiptPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onCompressReceiptImage(uri, ImageCompressionPreset.DOCUMENT) { compressed ->
                if (compressed != null) {
                    proofUri = compressed
                    errorMsg = null
                }
            }
        }
    }

    val channelKey = paymentSettings.destinationFor(selectedMethod)
    val channelQrUrl = paymentSettings.qrUrlFor(selectedMethod)
    val isConfigured = paymentSettings.isConfigured(selectedMethod)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CuidoWhite,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Pago protegido a Cuido", fontWeight = FontWeight.Bold, color = CuidoInk)
                Text(
                    text = "${request.servicio} · ${CopFormatter.format(request.totalPagadoCop)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CuidoTrustGreen
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Transfiere únicamente a las cuentas oficiales de Cuido (${paymentSettings.titular}). Tu dinero queda protegido hasta confirmar que el servicio fue hecho.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CuidoInkMuted
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaymentMethod.entries.forEach { method ->
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = { selectedMethod = method },
                            label = { Text(method.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CuidoTrustGreenSoft,
                                selectedLabelColor = CuidoTrustGreen
                            )
                        )
                    }
                }
                if (!isConfigured) {
                    Text(
                        text = "${selectedMethod.label} está pendiente de habilitar. Elige Nequi o Nu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CuidoDanger
                    )
                } else {
                    Surface(
                        color = CuidoCream,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CuidoBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = CuidoWhite,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CuidoBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${selectedMethod.label} · Llave / cuenta",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CuidoInkMuted
                                    )
                                    Text(
                                        text = channelKey,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CuidoTrustGreen,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                            if (!channelQrUrl.isNullOrBlank()) {
                                CaregiverPhoto(
                                    localUri = channelQrUrl,
                                    fallbackRes = null,
                                    contentDescription = "QR oficial ${selectedMethod.label} Cuido",
                                    contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CuidoWhite)
                                        .padding(6.dp)
                                )
                            } else {
                                QrMatrixPreview(payload = "cuido-${selectedMethod.dbValue}-$channelKey", size = 190.dp)
                            }
                            Text(
                                text = "Total a pagar: ${CopFormatter.format(request.totalPagadoCop)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = CuidoInk
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = referencia,
                    onValueChange = { referencia = it },
                    label = { Text("Referencia de pago") },
                    singleLine = true,
                    colors = cuidoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        receiptPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (proofUri.isNullOrBlank()) "Subir recibo / captura" else "Captura cargada (cambiar)")
                }
                if (errorMsg != null) {
                    Text(errorMsg.orEmpty(), style = MaterialTheme.typography.bodySmall, color = CuidoDanger)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!isConfigured) {
                        errorMsg = "Este medio no está configurado todavía. Elige Nequi o Nu."
                    } else if (referencia.trim().length < 4 && proofUri.isNullOrBlank()) {
                        errorMsg = "Ingresa la referencia o sube la captura del pago."
                    } else {
                        onSubmit(selectedMethod, selectedChannel, referencia.trim(), proofUri)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral)
            ) {
                Text("Enviar recibo", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
        border = BorderStroke(1.dp, CuidoBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = CuidoCoral, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = CuidoInkMuted, maxLines = 1)
        }
    }
}

@Composable
internal fun LegalAndAccountActionsSection(
    userEmail: String,
    isCaregiver: Boolean,
    onOpenLegalDoc: (LegalDocumentType) -> Unit,
    onUpdateUserSettings: ((com.example.model.CuidoUserSettings) -> com.example.model.CuidoUserSettings) -> Unit = {},
    onUpdateUserZone: (String) -> Unit = {},
    onChangePassword: (String, String, (Result<Unit>) -> Unit) -> Unit = { _, _, cb -> cb(Result.success(Unit)) },
    onSubmitServiceReview: (ServiceRequest, Double, String, (Result<Unit>) -> Unit) -> Unit = { _, _, _, cb -> cb(Result.success(Unit)) },
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CuidoWhite),
            border = BorderStroke(1.dp, CuidoBorder)
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Text(
                    text = "Legal, privacidad y seguridad",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CuidoInk,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
                HorizontalDivider(color = CuidoBorder)
                LegalLinkRow(
                    icon = Icons.Rounded.Gavel,
                    title = "Términos y Condiciones",
                    subtitle = "Tarifas COP, pagos protegidos y Ley Kiara 2480",
                    onClick = { onOpenLegalDoc(LegalDocumentType.TERMINOS) },
                    testTag = "account_terms_link"
                )
                HorizontalDivider(color = CuidoBorder, modifier = Modifier.padding(horizontal = 18.dp))
                LegalLinkRow(
                    icon = Icons.Rounded.PrivacyTip,
                    title = "Política de Privacidad",
                    subtitle = "Tratamiento de datos Ley 1581 de 2012",
                    onClick = { onOpenLegalDoc(LegalDocumentType.PRIVACIDAD) },
                    testTag = "account_privacy_link"
                )
                HorizontalDivider(color = CuidoBorder, modifier = Modifier.padding(horizontal = 18.dp))
                LegalLinkRow(
                    icon = Icons.Rounded.PrivacyTip,
                    title = "Política de tratamiento de la información",
                    subtitle = "Autorización Ley 1581 · somoscuidoco@gmail.com",
                    onClick = { onOpenLegalDoc(LegalDocumentType.POLITICA_TRATAMIENTO) },
                    testTag = "account_data_policy_link"
                )
                HorizontalDivider(color = CuidoBorder, modifier = Modifier.padding(horizontal = 18.dp))
                LegalLinkRow(
                    icon = Icons.Rounded.Security,
                    title = "Eliminación de datos y Soporte",
                    subtitle = "Control de datos y atención: soporte@cuido.co",
                    onClick = { onOpenLegalDoc(LegalDocumentType.SEGURIDAD_PLAY) },
                    testTag = "account_security_link"
                )
            }
        }

        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("sign_out_button"),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CuidoBorder)
        ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CuidoInk)
            Spacer(Modifier.width(8.dp))
            Text("Cerrar sesión", color = CuidoInk)
        }

        OutlinedButton(
            onClick = { showDeleteConfirm = true },
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("delete_account_button"),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.Rounded.DeleteForever, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Eliminar mi cuenta", fontWeight = FontWeight.SemiBold)
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = CuidoWhite,
            icon = { Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = CuidoDanger) },
            title = { Text("Eliminar cuenta en Cuido", fontWeight = FontWeight.Bold, color = CuidoInk) },
            text = {
                Text(
                    text = "Se eliminarán permanentemente los datos de $userEmail" +
                        if (isCaregiver) " y tu perfil público de cuidador." else ".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CuidoInkMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = { showDeleteConfirm = false; onDeleteAccount() },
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
private fun LegalLinkRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = CuidoInk)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = CuidoInkMuted)
    }
}
