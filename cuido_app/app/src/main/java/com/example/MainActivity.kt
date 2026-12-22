package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.DemoData
import com.example.data.OnboardingPreferences
import com.example.model.RequestStatus
import com.example.model.UserRole
import com.example.model.buildChatThreadKey
import com.example.model.buildStoreChatThreadKey
import com.example.ui.components.CuidoLogo
import com.example.ui.screens.AccountDashboardScreen
import com.example.ui.screens.AccountGuestScreen
import com.example.ui.screens.CaregiverProfileScreen
import com.example.ui.screens.CaregiverRegisterScreen
import com.example.ui.screens.ChatInboxScreen
import com.example.ui.screens.ClientRegisterScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.InAppChatScreen
import com.example.ui.screens.LegalAndPolicyScreen
import com.example.ui.screens.LegalDocumentType
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PhotoCropperScreen
import com.example.ui.screens.RequestServiceScreen
import com.example.ui.screens.RequestsScreen
import com.example.ui.screens.StoreDetailScreen
import com.example.ui.screens.StoreRegisterScreen
import com.example.ui.screens.StoresDirectoryScreen
import com.example.ui.theme.CuidoBorder
import com.example.ui.theme.CuidoBrandTeal
import com.example.ui.theme.CuidoCoral
import com.example.ui.theme.CuidoCream
import com.example.ui.theme.CuidoInk
import com.example.ui.theme.CuidoTheme
import com.example.ui.theme.CuidoWhite
import com.example.viewmodel.CuidoViewModel
import kotlinx.coroutines.launch

object CuidoRoutes {
    const val EXPLORE = "cuido_explore"
    const val REQUESTS = "cuido_requests"
    const val STORES = "cuido_stores"
    const val COMMUNITY = "cuido_community"
    const val CHAT_INBOX = "cuido_chat_inbox"
    const val ACCOUNT = "cuido_account"
    const val CAREGIVER_PROFILE = "cuido_caregiver/{caregiverId}"
    const val REQUEST_SERVICE = "cuido_request_service/{caregiverId}?serviceTitle={serviceTitle}"
    const val STORE_DETAIL = "cuido_store/{storeId}"
    const val REGISTER_CAREGIVER = "cuido_register_caregiver"
    const val REGISTER_CLIENT = "cuido_register_client"
    const val REGISTER_STORE = "cuido_register_store"
    const val PHOTO_CROPPER = "cuido_photo_cropper"
    const val IN_APP_CHAT = "cuido_chat/{caregiverId}/{requestId}"
    const val STORE_CHAT = "cuido_store_chat/{storeId}/{clientId}"
    const val LEGAL_DOCS = "cuido_legal/{docType}"

    fun caregiverProfile(id: String) = "cuido_caregiver/$id"
    fun requestService(id: String, serviceTitle: String? = null): String {
        val encoded = java.net.URLEncoder.encode(serviceTitle.orEmpty(), "UTF-8")
        return "cuido_request_service/$id?serviceTitle=$encoded"
    }
    fun storeDetail(id: String) = "cuido_store/$id"
    fun inAppChat(caregiverId: String, requestId: String = "none") = "cuido_chat/$caregiverId/$requestId"
    fun storeChat(storeId: String, clientId: String) = "cuido_store_chat/$storeId/$clientId"
    fun legalDocs(type: LegalDocumentType) = "cuido_legal/${type.routeArg}"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.WHITE,
                AndroidColor.WHITE
            )
        )
        setContent {
            CuidoApp()
        }
    }
}

@Composable
fun CuidoApp(viewModel: CuidoViewModel = viewModel()) {
    val context = LocalContext.current
    val onboardingPrefs = remember(context) { OnboardingPreferences(context) }
    val hasCompletedOnboarding by onboardingPrefs.hasCompletedOnboarding.collectAsStateWithLifecycle(initialValue = null)
    val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()
    val savedAppearanceDb by onboardingPrefs.activeAppearanceDb.collectAsStateWithLifecycle(initialValue = "light")
    val savedFontScaleDb by onboardingPrefs.activeFontScaleDb.collectAsStateWithLifecycle(initialValue = "normal")
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val effectiveAppearance = if (currentUser != null) {
        userSettings.appearanceMode
    } else {
        com.example.model.CuidoAppearanceMode.fromDb(savedAppearanceDb)
    }
    val effectiveFontScale = if (currentUser != null) {
        userSettings.fontScale
    } else {
        com.example.model.CuidoFontScale.fromDb(savedFontScaleDb)
    }
    val onboardingScope = rememberCoroutineScope()

    CuidoTheme(
        appearanceMode = effectiveAppearance,
        fontScaleMode = effectiveFontScale
    ) {

    AnimatedContent(
        targetState = hasCompletedOnboarding,
        transitionSpec = {
            fadeIn(animationSpec = tween(320)) togetherWith fadeOut(animationSpec = tween(240))
        },
        label = "onboardingGate"
    ) { completed ->
        when (completed) {
            null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CuidoCream),
                    contentAlignment = Alignment.Center
                ) {
                    CuidoLogo(fontSizeSp = 30)
                }
            }
            false -> {
                OnboardingScreen(
                    onComplete = {
                        onboardingScope.launch {
                            onboardingPrefs.markOnboardingCompleted()
                        }
                    }
                )
            }
            true -> {
                CuidoMainShell(viewModel = viewModel)
            }
        }
    }
    }
}

@Composable
private fun CuidoMainShell(viewModel: CuidoViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val currentPet by viewModel.currentPet.collectAsStateWithLifecycle()
    val allClients by viewModel.allClients.collectAsStateWithLifecycle()
    val allCaregivers by viewModel.allCaregivers.collectAsStateWithLifecycle()
    val filteredCaregivers by viewModel.filteredCaregivers.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val requests by viewModel.requests.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val communityPosts by viewModel.communityPosts.collectAsStateWithLifecycle()
    val filteredCommunityPosts by viewModel.filteredCommunityPosts.collectAsStateWithLifecycle()
    val selectedCommunityTopic by viewModel.selectedCommunityTopic.collectAsStateWithLifecycle()
    val isComposingCommunityPost by viewModel.isComposingCommunityPost.collectAsStateWithLifecycle()
    val pendingCropUri by viewModel.pendingCropSourceUri.collectAsStateWithLifecycle()
    val pendingCropTarget by viewModel.pendingCropTarget.collectAsStateWithLifecycle()
    val lastCroppedPath by viewModel.lastCroppedPhotoUri.collectAsStateWithLifecycle()
    val croppedCaregiverAvatarPath by viewModel.croppedCaregiverAvatarUri.collectAsStateWithLifecycle()
    val croppedCaregiverBanners by viewModel.croppedCaregiverBanners.collectAsStateWithLifecycle()
    val croppedClientPhotoPath by viewModel.croppedClientAvatarUri.collectAsStateWithLifecycle()
    val croppedPetPhotoPath by viewModel.croppedPetPhotoUri.collectAsStateWithLifecycle()
    val croppedStoreLogoPath by viewModel.croppedStoreLogoUri.collectAsStateWithLifecycle()
    val croppedStoreProductPath by viewModel.croppedStoreProductUri.collectAsStateWithLifecycle()
    val pendingLoginEmail by viewModel.pendingLoginEmail.collectAsStateWithLifecycle()
    val pendingConfirmationNotice by viewModel.pendingConfirmationNotice.collectAsStateWithLifecycle()
    val prefilledStoreChatDraft by viewModel.prefilledStoreChatDraft.collectAsStateWithLifecycle()
    val allStores by viewModel.allStores.collectAsStateWithLifecycle()
    val filteredActiveStores by viewModel.filteredActiveStores.collectAsStateWithLifecycle()
    val storeSearchQuery by viewModel.storeSearchQuery.collectAsStateWithLifecycle()
    val selectedStoreZone by viewModel.selectedStoreZone.collectAsStateWithLifecycle()
    val selectedStoreCategory by viewModel.selectedStoreCategory.collectAsStateWithLifecycle()
    val verifications by viewModel.verifications.collectAsStateWithLifecycle()
    val paymentSettings by viewModel.paymentSettings.collectAsStateWithLifecycle()
    val profileCompletionCollapsed by viewModel.profileCompletionCollapsed.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val antiBypassAlerts by viewModel.antiBypassAlerts.collectAsStateWithLifecycle()
    val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()
    val chatAntiBypassWarning by viewModel.chatAntiBypassWarning.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val topLevelRoutes = setOf(
        CuidoRoutes.EXPLORE,
        CuidoRoutes.REQUESTS,
        CuidoRoutes.STORES,
        CuidoRoutes.COMMUNITY,
        CuidoRoutes.CHAT_INBOX,
        CuidoRoutes.ACCOUNT
    )
    val showBottomBar = currentRoute in topLevelRoutes
    val pendingCount = when (currentUser?.rol) {
        UserRole.CLIENTE -> requests.count { it.clienteId == currentUser?.id && it.estado == RequestStatus.PENDIENTE }
        UserRole.CUIDADOR -> requests.count {
            (it.cuidadorId == currentUser?.id || it.cuidadorNombre.equals(currentUser?.nombre, true)) &&
                it.estado == RequestStatus.PENDIENTE
        }
        else -> 0
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CuidoCream,
        contentWindowInsets = WindowInsets.navigationBars,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CuidoInk,
                    contentColor = CuidoWhite
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                val navItemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CuidoWhite,
                    selectedTextColor = CuidoCoral,
                    indicatorColor = CuidoCoral,
                    unselectedIconColor = CuidoInk,
                    unselectedTextColor = CuidoInk
                )
                Surface(
                    color = CuidoWhite,
                    shadowElevation = 10.dp
                ) {
                    Column {
                        HorizontalDivider(thickness = 1.dp, color = CuidoBorder)
                        NavigationBar(
                            containerColor = CuidoWhite,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            NavigationBarItem(
                                selected = currentRoute == CuidoRoutes.EXPLORE,
                                onClick = {
                                    navController.navigate(CuidoRoutes.EXPLORE) {
                                        popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == CuidoRoutes.EXPLORE) Icons.Rounded.Search else Icons.Outlined.Search,
                                        contentDescription = "Explorar"
                                    )
                                },
                                label = { NavBarLabel("Explorar") },
                                colors = navItemColors,
                                modifier = Modifier.testTag("nav_explore")
                            )

                            NavigationBarItem(
                                selected = currentRoute == CuidoRoutes.REQUESTS,
                                onClick = {
                                    navController.navigate(CuidoRoutes.REQUESTS) {
                                        popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (pendingCount > 0) {
                                                Badge(
                                                    containerColor = if (currentRoute == CuidoRoutes.REQUESTS) CuidoBrandTeal else CuidoCoral,
                                                    contentColor = CuidoWhite
                                                ) {
                                                    Text(pendingCount.toString(), maxLines = 1, softWrap = false)
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (currentRoute == CuidoRoutes.REQUESTS) Icons.AutoMirrored.Rounded.EventNote else Icons.AutoMirrored.Outlined.EventNote,
                                            contentDescription = "Solicitudes"
                                        )
                                    }
                                },
                                label = { NavBarLabel("Solicitudes") },
                                colors = navItemColors,
                                modifier = Modifier.testTag("nav_requests")
                            )

                            NavigationBarItem(
                                selected = currentRoute == CuidoRoutes.STORES,
                                onClick = {
                                    navController.navigate(CuidoRoutes.STORES) {
                                        popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == CuidoRoutes.STORES) Icons.Rounded.Storefront else Icons.Outlined.Storefront,
                                        contentDescription = "Tiendas"
                                    )
                                },
                                label = { NavBarLabel("Tiendas") },
                                colors = navItemColors,
                                modifier = Modifier.testTag("nav_stores")
                            )

                            NavigationBarItem(
                                selected = currentRoute == CuidoRoutes.COMMUNITY,
                                onClick = {
                                    navController.navigate(CuidoRoutes.COMMUNITY) {
                                        popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == CuidoRoutes.COMMUNITY) Icons.Rounded.Forum else Icons.Outlined.Forum,
                                        contentDescription = "Comunidad"
                                    )
                                },
                                label = { NavBarLabel("Comunidad") },
                                colors = navItemColors,
                                modifier = Modifier.testTag("nav_community")
                            )

                            // Chat Cuido en barra inferior SOLO cuando hay sesión iniciada
                            if (currentUser != null) {
                                NavigationBarItem(
                                    selected = currentRoute == CuidoRoutes.CHAT_INBOX,
                                    onClick = {
                                        navController.navigate(CuidoRoutes.CHAT_INBOX) {
                                            popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentRoute == CuidoRoutes.CHAT_INBOX) Icons.AutoMirrored.Rounded.Chat else Icons.AutoMirrored.Outlined.Chat,
                                            contentDescription = "Chat Cuido"
                                        )
                                    },
                                    label = { NavBarLabel("Chat Cuido") },
                                    colors = navItemColors,
                                    modifier = Modifier.testTag("nav_chat_inbox")
                                )
                            }

                            NavigationBarItem(
                                selected = currentRoute == CuidoRoutes.ACCOUNT,
                                onClick = {
                                    navController.navigate(CuidoRoutes.ACCOUNT) {
                                        popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == CuidoRoutes.ACCOUNT) Icons.Rounded.Person else Icons.Outlined.Person,
                                        contentDescription = "Mi cuenta"
                                    )
                                },
                                label = { NavBarLabel(if (currentUser?.isAdmin == true) "Admin" else "Mi cuenta") },
                                colors = navItemColors,
                                modifier = Modifier.testTag("nav_account")
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            NavHost(
                navController = navController,
                startDestination = CuidoRoutes.EXPLORE
            ) {
                composable(CuidoRoutes.EXPLORE) {
                    ExploreScreen(
                        caregivers = filteredCaregivers,
                        reviews = reviews,
                        favorites = favorites,
                        currentUserId = currentUser?.id,
                        filterState = filterState,
                        isSupabaseConnected = viewModel.isSupabaseConnected,
                        onCategorySelected = viewModel::setCategoryFilter,
                        onApplySearchFilters = viewModel::setSearchFilters,
                        onApplyAdvancedFilters = viewModel::applyAdvancedFilters,
                        onClearFilters = viewModel::clearFilters,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onCaregiverClick = { caregiver ->
                            navController.navigate(CuidoRoutes.caregiverProfile(caregiver.id))
                        },
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                composable(CuidoRoutes.REQUESTS) {
                    RequestsScreen(
                        currentUser = currentUser,
                        requests = requests,
                        reviews = reviews,
                        caregivers = allCaregivers,
                        onUpdateStatus = viewModel::updateRequestStatus,
                        onCaregiverFinishService = viewModel::caregiverMarkServiceFinished,
                        onClientConfirmDone = viewModel::clientConfirmServiceDone,
                        onOpenChat = { req ->
                            navController.navigate(CuidoRoutes.inAppChat(req.cuidadorId, req.id))
                        },
                        onSubmitReview = { reqId, cgId, stars, comment ->
                            viewModel.submitReview(reqId, cgId, stars, comment) {}
                        },
                        onGoToAccount = {
                            navController.navigate(CuidoRoutes.ACCOUNT) {
                                launchSingleTop = true
                            }
                        },
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                composable(CuidoRoutes.STORES) {
                    StoresDirectoryScreen(
                        stores = filteredActiveStores,
                        searchQuery = storeSearchQuery,
                        selectedZone = selectedStoreZone,
                        selectedCategory = selectedStoreCategory,
                        onSearchQueryChange = viewModel::setStoreSearchQuery,
                        onSelectZone = viewModel::setStoreZone,
                        onSelectCategory = viewModel::setStoreCategory,
                        onOpenStore = { store ->
                            navController.navigate(CuidoRoutes.storeDetail(store.id))
                        },
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                composable(CuidoRoutes.COMMUNITY) {
                    CommunityScreen(
                        posts = filteredCommunityPosts,
                        selectedTopic = selectedCommunityTopic,
                        currentUser = currentUser,
                        currentPet = currentPet,
                        isComposing = isComposingCommunityPost,
                        croppedPhotoPath = lastCroppedPath,
                        onSelectTopic = viewModel::setCommunityTopic,
                        onSetComposing = { active ->
                            if (!active) viewModel.setLastCroppedPhoto(null)
                            viewModel.setComposingCommunityPost(active)
                        },
                        onOpenPhotoCropper = { uri ->
                            viewModel.setPendingCropSource(uri, CuidoViewModel.CropTarget.COMMUNITY_POST)
                            navController.navigate(CuidoRoutes.PHOTO_CROPPER)
                        },
                        onCreatePost = viewModel::createCommunityPost,
                        onToggleLike = viewModel::toggleCommunityLike,
                        onAddComment = viewModel::addCommunityComment,
                        onReportPost = viewModel::reportCommunityPost,
                        onOpenCaregiverProfile = { cgId ->
                            navController.navigate(CuidoRoutes.caregiverProfile(cgId))
                        },
                        onRequireAuthLogin = {
                            navController.navigate(CuidoRoutes.ACCOUNT) { launchSingleTop = true }
                        },
                        onRequireAuthRegister = {
                            viewModel.clearRegisterPhotos()
                            navController.navigate(CuidoRoutes.REGISTER_CLIENT)
                        },
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                composable(CuidoRoutes.CHAT_INBOX) {
                    ChatInboxScreen(
                        currentUser = currentUser,
                        caregivers = allCaregivers,
                        stores = allStores,
                        requests = requests,
                        chatMessages = chatMessages,
                        onOpenCaregiverChat = { cgId, reqId ->
                            navController.navigate(CuidoRoutes.inAppChat(cgId, reqId))
                        },
                        onOpenStoreChat = { storeId, clientId ->
                            navController.navigate(CuidoRoutes.storeChat(storeId, clientId))
                        },
                        onGoToExplore = {
                            navController.navigate(CuidoRoutes.EXPLORE) { launchSingleTop = true }
                        },
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                composable(CuidoRoutes.ACCOUNT) {
                    val user = currentUser
                    if (user == null) {
                        Box(modifier = Modifier.statusBarsPadding()) {
                            AccountGuestScreen(
                                isSupabaseConnected = viewModel.isSupabaseConnected,
                                initialEmail = pendingLoginEmail,
                                pendingConfirmationMessage = pendingConfirmationNotice,
                                onDismissConfirmationMessage = viewModel::clearPendingConfirmation,
                                onResendConfirmation = viewModel::resendConfirmationEmail,
                                onSignIn = viewModel::signIn,
                                onSendRecovery = viewModel::sendPasswordRecovery,
                                onResetPassword = viewModel::resetPasswordWithCode,
                                onGoCaregiverRegister = {
                                    viewModel.clearRegisterPhotos()
                                    navController.navigate(CuidoRoutes.REGISTER_CAREGIVER)
                                },
                                onGoClientRegister = {
                                    viewModel.clearRegisterPhotos()
                                    navController.navigate(CuidoRoutes.REGISTER_CLIENT)
                                },
                                onGoStoreRegister = {
                                    viewModel.clearRegisterPhotos()
                                    navController.navigate(CuidoRoutes.REGISTER_STORE)
                                },
                                onOpenLegal = { docType ->
                                    navController.navigate(CuidoRoutes.legalDocs(docType))
                                },
                                onLoginSuccess = { profile ->
                                    // Admin agencyarcadian@gmail.com permanece directo en Panel de administración (ACCOUNT)
                                    if (profile.isAdmin) {
                                        navController.navigate(CuidoRoutes.ACCOUNT) { launchSingleTop = true }
                                    }
                                }
                            )
                        }
                    } else {
                        AccountDashboardScreen(
                            user = user,
                            pet = currentPet,
                            allClients = allClients,
                            allCaregivers = allCaregivers,
                            allStores = allStores,
                            requests = requests,
                            reviews = reviews,
                            favorites = favorites,
                            chatMessages = chatMessages,
                            verifications = verifications,
                            paymentSettings = paymentSettings,
                            communityPosts = communityPosts,
                            antiBypassAlerts = antiBypassAlerts,
                            userSettings = userSettings,
                            profileCompletionCollapsed = profileCompletionCollapsed,
                            croppedPhotoPath = croppedCaregiverAvatarPath,
                            croppedCaregiverBanners = croppedCaregiverBanners,
                            croppedClientPhotoPath = croppedClientPhotoPath,
                            croppedPetPhotoPath = croppedPetPhotoPath,
                            croppedStoreLogoPath = croppedStoreLogoPath,
                            croppedStoreProductPath = croppedStoreProductPath,
                            onToggleCompletionCollapsed = viewModel::setProfileCompletionCollapsed,
                            onSwitchRole = viewModel::switchActiveRole,
                            onOpenPhotoCropper = { uri ->
                                viewModel.setPendingCropSource(uri, CuidoViewModel.CropTarget.CAREGIVER_AVATAR)
                                navController.navigate(CuidoRoutes.PHOTO_CROPPER)
                            },
                            onOpenBannerCropper = { uri ->
                                viewModel.setPendingCropSource(uri, CuidoViewModel.CropTarget.CAREGIVER_BANNER)
                                navController.navigate(CuidoRoutes.PHOTO_CROPPER)
                            },
                            onRemoveBanner = viewModel::removeCroppedCaregiverBanner,
                            onLoadBannersDraft = viewModel::setCaregiverBannersDraft,
                            onOpenClientPhotoCropper = { uri ->
                                viewModel.setPendingCropSource(uri, CuidoViewModel.CropTarget.CLIENT_AVATAR)
                                navController.navigate(CuidoRoutes.PHOTO_CROPPER)
                            },
                            onOpenPetPhotoCropper = { uri ->
                                viewModel.setPendingCropSource(uri, CuidoViewModel.CropTarget.PET_PHOTO)
                                navController.navigate(CuidoRoutes.PHOTO_CROPPER)
                            },
                            onOpenStoreLogoCropper = { uri ->
                                viewModel.setPendingCropSource(uri, CuidoViewModel.CropTarget.STORE_LOGO)
                                navController.navigate(CuidoRoutes.PHOTO_CROPPER)
                            },
                            onOpenStoreProductCropper = { uri ->
                                viewModel.setPendingCropSource(uri, CuidoViewModel.CropTarget.STORE_PRODUCT)
                                navController.navigate(CuidoRoutes.PHOTO_CROPPER)
                            },
                            onClearStoreProductPhoto = viewModel::clearStoreProductPhoto,
                            onCompressDocumentImage = viewModel::compressDocumentOrReceiptImage,
                            onToggleCaregiverActive = viewModel::toggleCaregiverActive,
                            onUpdateCaregiverProfile = viewModel::updateCaregiverProfile,
                            onSubmitVerification = viewModel::submitCaregiverVerification,
                            onGenerateQrVerificationSession = viewModel::generateQrVerificationSession,
                            onContinueQrVerification = viewModel::continueVerificationFromQrCode,
                            onUpdateClientPet = viewModel::updateClientPet,
                            onUpdateClientProfile = viewModel::updateClientProfile,
                            onSubmitClientPaymentReceipt = { reqId, method, channel, ref, photo ->
                                viewModel.submitClientPaymentReceipt(reqId, method, channel, ref, photo)
                            },
                            onCaregiverFinishService = viewModel::caregiverMarkServiceFinished,
                            onClientConfirmDone = viewModel::clientConfirmServiceDone,
                            onAdminVerifyPayment = viewModel::adminVerifyPayment,
                            onAdminReleasePayment = viewModel::adminReleasePayment,
                            onAdminReviewVerification = viewModel::adminReviewVerification,
                            onAdminSavePaymentSettings = viewModel::adminSavePaymentSettings,
                            onAdminModeratePost = viewModel::adminModerateCommunityPost,
                            onUpdateStoreProfile = viewModel::updateStoreProfile,
                            onAddOrUpdateStoreProduct = viewModel::addOrUpdateStoreProduct,
                            onDeleteStoreProduct = viewModel::deleteStoreProduct,
                            onApproveStore = viewModel::adminApproveStore,
                            onOpenStoreChat = { storeId, clientId ->
                                navController.navigate(CuidoRoutes.storeChat(storeId, clientId))
                            },
                            onOpenRequestChat = { req ->
                                navController.navigate(CuidoRoutes.inAppChat(req.cuidadorId, req.id))
                            },
                            onOpenCaregiver = { cg ->
                                navController.navigate(CuidoRoutes.caregiverProfile(cg.id))
                            },
                            onGoToExplore = {
                                navController.navigate(CuidoRoutes.EXPLORE) { launchSingleTop = true }
                            },
                            onGoToRequests = {
                                navController.navigate(CuidoRoutes.REQUESTS) { launchSingleTop = true }
                            },
                            onGoToChat = {
                                navController.navigate(CuidoRoutes.CHAT_INBOX) { launchSingleTop = true }
                            },
                            onGoToCommunity = {
                                navController.navigate(CuidoRoutes.COMMUNITY) { launchSingleTop = true }
                            },
                            onGoToStores = {
                                navController.navigate(CuidoRoutes.STORES) { launchSingleTop = true }
                            },
                            onOpenLegalDoc = { docType ->
                                navController.navigate(CuidoRoutes.legalDocs(docType))
                            },
                            onUpdateUserSettings = viewModel::updateUserSettings,
                            onUpdateUserZone = viewModel::updateUserZone,
                            onChangePassword = viewModel::changeOwnPassword,
                            onSubmitServiceReview = viewModel::submitServiceReview,
                            onSignOut = viewModel::signOut,
                            onDeleteAccount = { viewModel.deleteAccount() },
                            modifier = Modifier.statusBarsPadding()
                        )
                    }
                }

                composable(
                    route = CuidoRoutes.CAREGIVER_PROFILE,
                    arguments = listOf(navArgument("caregiverId") { type = NavType.StringType })
                ) { entry ->
                    val cgId = entry.arguments?.getString("caregiverId")
                    val caregiver = allCaregivers.find { it.id == cgId } ?: allCaregivers.first()
                    val isOwner = currentUser != null && currentUser?.id == caregiver.profileId
                    CaregiverProfileScreen(
                        caregiver = caregiver,
                        reviews = reviews.filter { it.cuidadorId == caregiver.id },
                        isFavorite = viewModel.isFavorite(caregiver.id),
                        isUserSignedIn = currentUser != null,
                        isOwner = isOwner,
                        hasUnlockedChat = viewModel.hasUnlockedCaregiverChat(caregiver.id),
                        onToggleFavorite = { viewModel.toggleFavorite(caregiver.id) },
                        onBack = { navController.popBackStack() },
                        onOpenChat = {
                            navController.navigate(CuidoRoutes.inAppChat(caregiver.id, "none"))
                        },
                        onRequestService = { chosenService ->
                            navController.navigate(CuidoRoutes.requestService(caregiver.id, chosenService?.displayTitle))
                        },
                        onOwnerEditProfile = {
                            navController.navigate(CuidoRoutes.ACCOUNT) { launchSingleTop = true }
                        },
                        onOwnerTogglePause = { active ->
                            viewModel.toggleCaregiverActive(caregiver.id, active)
                        },
                        onOwnerDeleteProfile = {
                            viewModel.deleteCaregiverProfile(caregiver.id) {
                                navController.popBackStack()
                            }
                        },
                        onRequireAuthLogin = {
                            navController.navigate(CuidoRoutes.ACCOUNT) { launchSingleTop = true }
                        },
                        onRequireAuthRegister = {
                            viewModel.clearRegisterPhotos()
                            navController.navigate(CuidoRoutes.REGISTER_CLIENT)
                        }
                    )
                }

                composable(
                    route = CuidoRoutes.REQUEST_SERVICE,
                    arguments = listOf(
                        navArgument("caregiverId") { type = NavType.StringType },
                        navArgument("serviceTitle") {
                            type = NavType.StringType
                            defaultValue = ""
                        }
                    )
                ) { entry ->
                    val cgId = entry.arguments?.getString("caregiverId")
                    val srvParam = entry.arguments?.getString("serviceTitle")
                        ?.takeIf { it.isNotBlank() }
                        ?.let { runCatching { java.net.URLDecoder.decode(it, "UTF-8") }.getOrNull() }
                    val caregiver = allCaregivers.find { it.id == cgId } ?: allCaregivers.first()
                    RequestServiceScreen(
                        caregiver = caregiver,
                        preloadedPet = currentPet,
                        paymentSettings = paymentSettings,
                        initialServiceTitle = srvParam,
                        isUserSignedIn = currentUser != null,
                        onGoToLogin = {
                            navController.navigate(CuidoRoutes.ACCOUNT) { launchSingleTop = true }
                        },
                        onGoToClientRegister = {
                            viewModel.clearRegisterPhotos()
                            navController.navigate(CuidoRoutes.REGISTER_CLIENT)
                        },
                        onCompressReceiptPhoto = viewModel::compressDocumentOrReceiptImage,
                        onBack = { navController.popBackStack() },
                        onSubmit = { servicio, precioBase, mNom, mTipo, mRaza, mEdad, fecha, hora, msg, pago, canal, compRef, compFoto, cert, cont ->
                            viewModel.submitServiceRequest(
                                caregiver = caregiver,
                                servicio = servicio,
                                precioBaseCop = precioBase,
                                mascotaNombre = mNom,
                                mascotaTipo = mTipo,
                                mascotaRaza = mRaza,
                                mascotaEdad = mEdad,
                                fecha = fecha,
                                hora = hora,
                                mensaje = msg,
                                metodoPago = pago,
                                canalPago = canal,
                                comprobanteReferencia = compRef,
                                comprobanteFotoUri = compFoto,
                                certificadoSalud = cert,
                                contratoLeyKiara = cont
                            ) {
                                navController.navigate(CuidoRoutes.REQUESTS) {
                                    popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }

                composable(CuidoRoutes.REGISTER_CAREGIVER) {
                    CaregiverRegisterScreen(
                        croppedAvatarUri = croppedCaregiverAvatarPath,
                        bannerUris = croppedCaregiverBanners,
                        onBack = { navController.popBackStack() },
                        onGoToLogin = {
                            navController.navigate(CuidoRoutes.ACCOUNT) {
                                popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onOpenAvatarCropper = { uri ->
                            viewModel.setPendingCropSource(uri, CuidoViewModel.CropTarget.CAREGIVER_AVATAR)
                            navController.navigate(CuidoRoutes.PHOTO_CROPPER)
                        },
                        onOpenBannerCropper = { uri ->
                            viewModel.setPendingCropSource(uri, CuidoViewModel.CropTarget.CAREGIVER_BANNER)
                            navController.navigate(CuidoRoutes.PHOTO_CROPPER)
                        },
                        onRemoveBanner = viewModel::removeCroppedCaregiverBanner,
                        onSubmit = { nom, mail, pass, tel, cat, anos, exp, zona, servicesInput, foto, banners, accepted, dataAccepted, onErr ->
                            viewModel.registerCaregiver(
                                nombre = nom,
                                correo = mail,
                                password = pass,
                                telefono = tel,
                                categoria = cat,
                                anosExperiencia = anos,
                                experiencia = exp,
                                zona = zona,
                                servicesInput = servicesInput,
                                fotoPerfilUri = foto,
                                bannerUris = banners,
                                contractAccepted = accepted,
                                dataAuthAccepted = dataAccepted,
                                onError = onErr,
                                onPendingConfirmation = { _, _ ->
                                    navController.navigate(CuidoRoutes.ACCOUNT) {
                                        popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            ) {
                                navController.navigate(CuidoRoutes.ACCOUNT) {
                                    popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }

                composable(CuidoRoutes.REGISTER_CLIENT) {
                    ClientRegisterScreen(
                        croppedClientAvatarUri = croppedClientPhotoPath,
                        croppedPetPhotoUri = croppedPetPhotoPath,
                        onBack = { navController.popBackStack() },
                        onGoToLogin = {
                            navController.navigate(CuidoRoutes.ACCOUNT) {
                                popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onOpenClientAvatarCropper = { uri ->
                            viewModel.setPendingCropSource(uri, CuidoViewModel.CropTarget.CLIENT_AVATAR)
                            navController.navigate(CuidoRoutes.PHOTO_CROPPER)
                        },
                        onOpenPetCropper = { uri ->
                            viewModel.setPendingCropSource(uri, CuidoViewModel.CropTarget.PET_PHOTO)
                            navController.navigate(CuidoRoutes.PHOTO_CROPPER)
                        },
                        onSubmit = { nom, mail, pass, tel, cFoto, pNom, pTipo, pRaza, pEdad, pFoto, accepted, dataAccepted, onErr ->
                            viewModel.registerClient(
                                nombre = nom,
                                correo = mail,
                                password = pass,
                                telefono = tel,
                                clientFotoUri = cFoto,
                                petNombre = pNom,
                                petTipo = pTipo,
                                petRaza = pRaza,
                                petEdad = pEdad,
                                petFotoUri = pFoto,
                                contractAccepted = accepted,
                                dataAuthAccepted = dataAccepted,
                                onError = onErr,
                                onPendingConfirmation = { _, _ ->
                                    viewModel.clearRegisterPhotos()
                                    navController.navigate(CuidoRoutes.ACCOUNT) {
                                        popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            ) {
                                viewModel.clearRegisterPhotos()
                                navController.navigate(CuidoRoutes.ACCOUNT) {
                                    popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }

                composable(CuidoRoutes.PHOTO_CROPPER) {
                    val uri = pendingCropUri
                    val isCircular = pendingCropTarget in setOf(
                        CuidoViewModel.CropTarget.CAREGIVER_AVATAR,
                        CuidoViewModel.CropTarget.CLIENT_AVATAR,
                        CuidoViewModel.CropTarget.PET_PHOTO,
                        CuidoViewModel.CropTarget.GENERIC
                    )
                    var isClosing by remember { mutableStateOf(false) }
                    if (uri != null) {
                        PhotoCropperScreen(
                            sourceUri = uri,
                            isCircular = isCircular,
                            title = if (isCircular) "Foto de perfil circular" else "Encuadra y comprime tu foto",
                            onCancel = {
                                if (!isClosing) {
                                    isClosing = true
                                    navController.popBackStack()
                                    viewModel.setPendingCropSource(null)
                                }
                            },
                            onCropped = { path ->
                                if (!isClosing) {
                                    isClosing = true
                                    viewModel.setLastCroppedPhoto(path)
                                    navController.popBackStack()
                                    viewModel.setPendingCropSource(null)
                                }
                            }
                        )
                    } else if (!isClosing) {
                        LaunchedEffect(Unit) {
                            isClosing = true
                            navController.popBackStack()
                        }
                    }
                }

                composable(
                    route = CuidoRoutes.IN_APP_CHAT,
                    arguments = listOf(
                        navArgument("caregiverId") { type = NavType.StringType },
                        navArgument("requestId") { type = NavType.StringType }
                    )
                ) { entry ->
                    val cgId = entry.arguments?.getString("caregiverId")
                    val reqId = entry.arguments?.getString("requestId")
                    val caregiver = allCaregivers.find { it.id == cgId } ?: allCaregivers.first()
                    val req = if (!reqId.isNullOrBlank() && reqId != "none") {
                        requests.find { it.id == reqId }
                    } else {
                        null
                    }
                    val activeUserId = currentUser?.id ?: DemoData.demoClientProfile.id
                    val isCaregiverViewer = currentUser?.rol == UserRole.CUIDADOR
                    val clientId = req?.clienteId ?: if (isCaregiverViewer) DemoData.demoClientProfile.id else activeUserId
                    val threadKey = buildChatThreadKey(clientId, caregiver.id)
                    val threadMessages = chatMessages.filter { it.threadKey == threadKey }

                    val peerName = if (isCaregiverViewer) {
                        req?.clienteNombre ?: DemoData.demoClientProfile.nombre
                    } else {
                        caregiver.nombre
                    }
                    val peerSubtitle = if (isCaregiverViewer) {
                        if (req != null) "${req.servicio} · ${req.mascotaNombre}" else "Cliente Cuido"
                    } else {
                        "${caregiver.categoria.label} · ${caregiver.zona}"
                    }
                    val peerAvatarRes = if (isCaregiverViewer) {
                        DemoData.demoClientProfile.avatarRes
                    } else {
                        caregiver.avatarRes
                    }
                    val peerAvatarUri = if (isCaregiverViewer) null else caregiver.fotoLocalUri

                    InAppChatScreen(
                        peerName = peerName,
                        peerSubtitle = peerSubtitle,
                        peerAvatarRes = peerAvatarRes,
                        peerAvatarUri = peerAvatarUri,
                        currentUserId = activeUserId,
                        isCaregiverViewer = isCaregiverViewer,
                        messages = threadMessages,
                        antiBypassWarning = chatAntiBypassWarning,
                        onBack = {
                            viewModel.clearChatAntiBypassWarning()
                            navController.popBackStack()
                        },
                        onSendMessage = { text ->
                            viewModel.sendChatMessage(clientId, caregiver.id, text)
                            true
                        },
                        onRequestService = if (!isCaregiverViewer) {
                            { navController.navigate(CuidoRoutes.requestService(caregiver.id)) }
                        } else null
                    )
                }

                composable(
                    route = CuidoRoutes.STORE_DETAIL,
                    arguments = listOf(navArgument("storeId") { type = NavType.StringType })
                ) { entry ->
                    val stId = entry.arguments?.getString("storeId")
                    val store = allStores.find { it.id == stId } ?: allStores.first()
                    val activeClientId = currentUser?.id ?: DemoData.demoClientProfile.id
                    val isStoreOwner = currentUser != null && currentUser?.id == store.ownerId
                    StoreDetailScreen(
                        store = store,
                        isUserSignedIn = currentUser != null,
                        isStoreOwner = isStoreOwner,
                        onBack = { navController.popBackStack() },
                        onOpenStoreChat = { draft ->
                            viewModel.setPrefilledStoreChatDraft(draft)
                            navController.navigate(CuidoRoutes.storeChat(store.id, activeClientId))
                        },
                        onRequireAuthLogin = {
                            navController.navigate(CuidoRoutes.ACCOUNT) { launchSingleTop = true }
                        },
                        onRequireAuthRegister = {
                            viewModel.clearRegisterPhotos()
                            navController.navigate(CuidoRoutes.REGISTER_CLIENT)
                        },
                        onGoToEditProducts = {
                            navController.navigate(CuidoRoutes.ACCOUNT) { launchSingleTop = true }
                        }
                    )
                }

                composable(CuidoRoutes.REGISTER_STORE) {
                    StoreRegisterScreen(
                        croppedLogoUri = croppedStoreLogoPath,
                        croppedProductUri = croppedStoreProductPath,
                        onBack = { navController.popBackStack() },
                        onGoToLogin = {
                            navController.navigate(CuidoRoutes.ACCOUNT) {
                                popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onOpenLogoCropper = { uri ->
                            viewModel.setPendingCropSource(uri, CuidoViewModel.CropTarget.STORE_LOGO)
                            navController.navigate(CuidoRoutes.PHOTO_CROPPER)
                        },
                        onOpenProductCropper = { uri ->
                            viewModel.setPendingCropSource(uri, CuidoViewModel.CropTarget.STORE_PRODUCT)
                            navController.navigate(CuidoRoutes.PHOTO_CROPPER)
                        },
                        onClearProductPhoto = viewModel::clearStoreProductPhoto,
                        onSubmit = { nom, mail, pass, tel, zona, sector, dir, cat, desc, hor, vende, noVende, dom, rec, plan, foto, prods, accepted, dataAccepted, onErr ->
                            viewModel.registerStore(
                                nombre = nom,
                                correo = mail,
                                password = pass,
                                telefono = tel,
                                zona = zona,
                                sector = sector,
                                direccion = dir,
                                categoria = cat,
                                descripcion = desc,
                                horario = hor,
                                vende = vende,
                                noVende = noVende,
                                haceDomicilios = dom,
                                soloRecogida = rec,
                                plan = plan,
                                fotoLocalUri = foto,
                                initialProducts = prods,
                                contractAccepted = accepted,
                                dataAuthAccepted = dataAccepted,
                                onError = onErr,
                                onPendingConfirmation = { _, _ ->
                                    viewModel.clearRegisterPhotos()
                                    navController.navigate(CuidoRoutes.ACCOUNT) {
                                        popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            ) {
                                viewModel.clearRegisterPhotos()
                                navController.navigate(CuidoRoutes.ACCOUNT) {
                                    popUpTo(CuidoRoutes.EXPLORE) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }

                composable(
                    route = CuidoRoutes.STORE_CHAT,
                    arguments = listOf(
                        navArgument("storeId") { type = NavType.StringType },
                        navArgument("clientId") { type = NavType.StringType }
                    )
                ) { entry ->
                    val stId = entry.arguments?.getString("storeId")
                    val cId = entry.arguments?.getString("clientId") ?: DemoData.demoClientProfile.id
                    val store = allStores.find { it.id == stId } ?: allStores.first()
                    val activeUserId = currentUser?.id ?: DemoData.demoClientProfile.id
                    val isStoreViewer = currentUser?.rol == UserRole.TIENDA
                    val threadKey = buildStoreChatThreadKey(cId, store.id)
                    val threadMessages = chatMessages.filter { it.threadKey == threadKey }

                    val peerName = if (isStoreViewer) {
                        threadMessages.firstOrNull { it.senderId == cId }?.senderName ?: DemoData.demoClientProfile.nombre
                    } else {
                        store.nombre
                    }
                    val peerSubtitle = if (isStoreViewer) {
                        "Cliente interesado en ${store.nombre}"
                    } else {
                        "${store.categoria.label} · ${store.sector}, ${store.zona}"
                    }
                    val peerAvatarRes = if (isStoreViewer) {
                        DemoData.demoClientProfile.avatarRes
                    } else {
                        store.fotoRes
                    }
                    val peerAvatarUri = if (isStoreViewer) null else store.fotoUrl

                    InAppChatScreen(
                        peerName = peerName,
                        peerSubtitle = peerSubtitle,
                        peerAvatarRes = peerAvatarRes,
                        peerAvatarUri = peerAvatarUri,
                        currentUserId = activeUserId,
                        isCaregiverViewer = isStoreViewer,
                        messages = threadMessages,
                        antiBypassWarning = chatAntiBypassWarning,
                        initialDraft = prefilledStoreChatDraft,
                        onConsumeDraft = { viewModel.setPrefilledStoreChatDraft(null) },
                        onBack = {
                            viewModel.clearChatAntiBypassWarning()
                            navController.popBackStack()
                        },
                        onSendMessage = { text ->
                            viewModel.sendStoreChatMessage(cId, store.id, text)
                            true
                        },
                        onRequestService = null
                    )
                }

                composable(
                    route = CuidoRoutes.LEGAL_DOCS,
                    arguments = listOf(navArgument("docType") { type = NavType.StringType })
                ) { entry ->
                    val type = LegalDocumentType.fromRouteArg(entry.arguments?.getString("docType"))
                    LegalAndPolicyScreen(
                        initialDocType = type,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

@Composable
private fun NavBarLabel(text: String) {
    Text(
        text = text,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        softWrap = false
    )
}
