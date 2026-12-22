package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CuidoRepository
import com.example.data.DemoData
import com.example.data.EmailAlreadyRegisteredException
import com.example.data.EmailNotConfirmedException
import com.example.data.OnboardingPreferences
import com.example.data.PendingEmailConfirmationException
import com.example.data.SupabaseClient
import com.example.model.AlliedStore
import com.example.model.AntiBypassAlert
import com.example.model.Caregiver
import com.example.model.CaregiverServiceItem
import com.example.model.CaregiverSortOrder
import com.example.model.CaregiverVerification
import com.example.model.ChatMessage
import com.example.model.CommunityPost
import com.example.model.CommunityTopic
import com.example.model.Favorite
import com.example.model.PaymentChannelMode
import com.example.model.PaymentMethod
import com.example.model.PaymentSettings
import com.example.model.Pet
import com.example.model.PetPreference
import com.example.model.PetType
import com.example.model.Profile
import com.example.model.Review
import com.example.model.ServiceCategory
import com.example.model.ServiceRequest
import com.example.model.StoreCategory
import com.example.model.StorePlan
import com.example.model.StoreProduct
import com.example.model.StoreStatus
import com.example.model.UserRole
import com.example.model.VerificationDocType
import com.example.model.VerificationMethod
import com.example.util.ImageCompressionPreset
import com.example.util.ImageCompressor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ExploreFilterState(
    val selectedCategory: ServiceCategory = ServiceCategory.TODOS,
    val selectedZone: String = "Todas",
    val selectedDate: String = "Cualquier fecha",
    val searchQuery: String = "",
    val minPriceCop: Int = 10000,
    val maxPriceCop: Int = 70000,
    val minRating: Double = 0.0,
    val minExperienceYears: Int = 0,
    val petPreference: PetPreference = PetPreference.TODOS,
    val onlyFavorites: Boolean = false,
    val sortOrder: CaregiverSortOrder = CaregiverSortOrder.RECOMENDADOS
) {
    val activeFilterCount: Int
        get() = listOf(
            selectedCategory != ServiceCategory.TODOS,
            selectedZone != "Todas",
            selectedDate != "Cualquier fecha",
            searchQuery.isNotBlank(),
            minPriceCop > 10000 || maxPriceCop < 70000,
            minRating > 0.0,
            minExperienceYears > 0,
            petPreference != PetPreference.TODOS,
            onlyFavorites,
            sortOrder != CaregiverSortOrder.RECOMENDADOS
        ).count { it }
}

class CuidoViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = OnboardingPreferences(application.applicationContext)
    private val repository = CuidoRepository(
        supabaseClient = SupabaseClient(),
        preferences = preferences
    )

    val isSupabaseConnected: Boolean = repository.isSupabaseConnected

    private val _profileCompletionCollapsed = MutableStateFlow(true)
    val profileCompletionCollapsed: StateFlow<Boolean> = _profileCompletionCollapsed.asStateFlow()

    init {
        viewModelScope.launch {
            _profileCompletionCollapsed.value = preferences.getProfileCompletionCollapsed()
            repository.initializeFromStorage()
            repository.startRealtimeSync {
                viewModelScope.launch {
                    repository.refreshPublicDataFromSupabase()
                }
            }
            // Respaldo periodico silencioso cada 12s para mantener Web y App sincronizados aunque el WebSocket cambie de red
            while (true) {
                kotlinx.coroutines.delay(12_000L)
                repository.refreshPublicDataFromSupabase()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.stopRealtimeSync()
    }

    val currentUser: StateFlow<Profile?> = repository.currentUser
    val currentPet: StateFlow<Pet?> = repository.currentPet
    val allCaregivers: StateFlow<List<Caregiver>> = repository.caregivers
    val reviews: StateFlow<List<Review>> = repository.reviews
    val requests: StateFlow<List<ServiceRequest>> = repository.requests
    val favorites: StateFlow<List<Favorite>> = repository.favorites
    val antiBypassAlerts: StateFlow<List<AntiBypassAlert>> = repository.antiBypassAlerts
    val chatAntiBypassWarning: StateFlow<String?> = repository.chatAntiBypassWarning

    fun clearChatAntiBypassWarning() {
        repository.clearChatAntiBypassWarning()
    }
    val communityPosts: StateFlow<List<CommunityPost>> = repository.communityPosts
    val chatMessages: StateFlow<List<ChatMessage>> = repository.chatMessages
    val allStores: StateFlow<List<AlliedStore>> = repository.stores
    val verifications: StateFlow<List<CaregiverVerification>> = repository.verifications
    val paymentSettings: StateFlow<PaymentSettings> = repository.paymentSettings
    val userSettings: StateFlow<com.example.model.CuidoUserSettings> = repository.userSettings
    val allClients: StateFlow<List<Profile>> = repository.allClients

    private val _storeSearchQuery = MutableStateFlow("")
    val storeSearchQuery: StateFlow<String> = _storeSearchQuery.asStateFlow()

    private val _selectedStoreZone = MutableStateFlow("Todas")
    val selectedStoreZone: StateFlow<String> = _selectedStoreZone.asStateFlow()

    private val _selectedStoreCategory = MutableStateFlow(StoreCategory.TODAS)
    val selectedStoreCategory: StateFlow<StoreCategory> = _selectedStoreCategory.asStateFlow()

    val filteredActiveStores: StateFlow<List<AlliedStore>> =
        combine(
            repository.stores,
            _storeSearchQuery,
            _selectedStoreZone,
            _selectedStoreCategory
        ) { stores, query, zone, category ->
            val q = query.trim()
            stores.filter { st ->
                if (st.estado != StoreStatus.ACTIVA) return@filter false
                val matchesCat = category == StoreCategory.TODAS || st.categoria == category
                val matchesZone = zone == "Todas" ||
                    st.zona.equals(zone, ignoreCase = true) ||
                    st.sector.equals(zone, ignoreCase = true)
                val matchesQuery = q.isBlank() ||
                    st.nombre.contains(q, ignoreCase = true) ||
                    st.zona.contains(q, ignoreCase = true) ||
                    st.sector.contains(q, ignoreCase = true) ||
                    st.direccion.contains(q, ignoreCase = true) ||
                    st.descripcion.contains(q, ignoreCase = true) ||
                    st.products.any { it.nombre.contains(q, ignoreCase = true) }
                matchesCat && matchesZone && matchesQuery
            }.sortedWith(
                compareBy<AlliedStore> { it.plan.priorityRank }
                    .thenBy { it.esEjemplo }
                    .thenBy { it.nombre }
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    private val _selectedCommunityTopic = MutableStateFlow(CommunityTopic.TODOS)
    val selectedCommunityTopic: StateFlow<CommunityTopic> = _selectedCommunityTopic.asStateFlow()

    val filteredCommunityPosts: StateFlow<List<CommunityPost>> =
        combine(repository.communityPosts, _selectedCommunityTopic) { posts, topic ->
            val visible = posts.filter { !it.oculto }
            if (topic == CommunityTopic.TODOS) visible else visible.filter { it.topic == topic }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isComposingCommunityPost = MutableStateFlow(false)
    val isComposingCommunityPost: StateFlow<Boolean> = _isComposingCommunityPost.asStateFlow()

    private val _filterState = MutableStateFlow(ExploreFilterState())
    val filterState: StateFlow<ExploreFilterState> = _filterState.asStateFlow()

    val filteredCaregivers: StateFlow<List<Caregiver>> =
        combine(
            repository.caregivers,
            repository.favorites,
            repository.currentUser,
            _filterState
        ) { list, favs, user, filter ->
            val activeUserId = user?.id ?: DemoData.demoClientProfile.id
            val filtered = list.filter { cg ->
                if (!cg.activo) return@filter false
                val matchesCat = filter.selectedCategory == ServiceCategory.TODOS ||
                    cg.categoria == filter.selectedCategory ||
                    cg.servicesList.any { it.tipo == filter.selectedCategory } ||
                    cg.servicios.any { s ->
                        s.contains(filter.selectedCategory.label.take(5), ignoreCase = true)
                    }
                val matchesZone = filter.selectedZone == "Todas" ||
                    (filter.selectedZone == "Medellín" && cg.zona in listOf("Laureles", "El Poblado", "Belén", "Medellín")) ||
                    cg.zona.equals(filter.selectedZone, ignoreCase = true) ||
                    cg.servicesList.any { it.zona.contains(filter.selectedZone, ignoreCase = true) }
                val q = filter.searchQuery.trim()
                val matchesQuery = q.isBlank() ||
                    cg.nombre.contains(q, ignoreCase = true) ||
                    cg.zona.contains(q, ignoreCase = true) ||
                    cg.ubicacionExacta.contains(q, ignoreCase = true) ||
                    cg.especialidad.contains(q, ignoreCase = true) ||
                    cg.servicios.any { it.contains(q, ignoreCase = true) } ||
                    cg.servicesList.any { it.tipo.label.contains(q, true) || it.zona.contains(q, true) }
                val isDefaultPriceRange = filter.minPriceCop == 10000 && filter.maxPriceCop == 70000
                val matchesPrice = isDefaultPriceRange ||
                    cg.precioMinimoCop in filter.minPriceCop..filter.maxPriceCop ||
                    cg.preciosCop.values.any { it in filter.minPriceCop..filter.maxPriceCop } ||
                    cg.servicesList.any { it.precioCop in filter.minPriceCop..filter.maxPriceCop }
                val matchesRating = cg.calificacionPromedio >= filter.minRating
                val matchesExp = cg.anosExperiencia >= filter.minExperienceYears
                val matchesPet = when (filter.petPreference) {
                    PetPreference.TODOS -> true
                    PetPreference.GATOS -> {
                        "Gatos" in cg.tiposMascota ||
                            cg.categoria in listOf(
                                ServiceCategory.VISITAS_GATOS,
                                ServiceCategory.ALOJAMIENTO,
                                ServiceCategory.BANO,
                                ServiceCategory.VETERINARIO
                            ) || cg.especialidad.contains("gato", ignoreCase = true) ||
                            cg.experiencia.contains("gato", ignoreCase = true)
                    }
                    PetPreference.PERROS -> {
                        "Perros" in cg.tiposMascota ||
                            cg.categoria != ServiceCategory.VISITAS_GATOS ||
                            cg.experiencia.contains("perro", ignoreCase = true)
                    }
                }
                val matchesFav = !filter.onlyFavorites ||
                    favs.any { it.cuidadorId == cg.id && it.clienteId == activeUserId }

                matchesCat && matchesZone && matchesQuery && matchesPrice &&
                    matchesRating && matchesExp && matchesPet && matchesFav
            }
            when (filter.sortOrder) {
                CaregiverSortOrder.RECOMENDADOS -> filtered
                CaregiverSortOrder.MENOR_PRECIO -> filtered.sortedBy { it.precioMinimoCop }
                CaregiverSortOrder.MEJOR_CALIFICACION -> filtered.sortedByDescending { it.calificacionPromedio }
                CaregiverSortOrder.MAS_EXPERIENCIA -> filtered.sortedByDescending { it.anosExperiencia }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    enum class CropTarget {
        GENERIC,
        CAREGIVER_AVATAR,
        CAREGIVER_BANNER,
        CLIENT_AVATAR,
        PET_PHOTO,
        STORE_LOGO,
        STORE_PRODUCT,
        COMMUNITY_POST
    }

    private val _pendingCropSourceUri = MutableStateFlow<Uri?>(null)
    val pendingCropSourceUri: StateFlow<Uri?> = _pendingCropSourceUri.asStateFlow()

    private val _pendingCropTarget = MutableStateFlow(CropTarget.GENERIC)
    val pendingCropTarget: StateFlow<CropTarget> = _pendingCropTarget.asStateFlow()

    private val _lastCroppedPhotoUri = MutableStateFlow<String?>(null)

    private val _pendingLoginEmail = MutableStateFlow("")
    val pendingLoginEmail: StateFlow<String> = _pendingLoginEmail.asStateFlow()

    private val _pendingConfirmationNotice = MutableStateFlow<String?>(null)
    val pendingConfirmationNotice: StateFlow<String?> = _pendingConfirmationNotice.asStateFlow()
    val lastCroppedPhotoUri: StateFlow<String?> = _lastCroppedPhotoUri.asStateFlow()

    private val _croppedCaregiverAvatarUri = MutableStateFlow<String?>(null)
    val croppedCaregiverAvatarUri: StateFlow<String?> = _croppedCaregiverAvatarUri.asStateFlow()

    private val _croppedCaregiverBanners = MutableStateFlow<List<String>>(emptyList())
    val croppedCaregiverBanners: StateFlow<List<String>> = _croppedCaregiverBanners.asStateFlow()

    private val _croppedClientAvatarUri = MutableStateFlow<String?>(null)
    val croppedClientAvatarUri: StateFlow<String?> = _croppedClientAvatarUri.asStateFlow()

    private val _croppedPetPhotoUri = MutableStateFlow<String?>(null)
    val croppedPetPhotoUri: StateFlow<String?> = _croppedPetPhotoUri.asStateFlow()

    private val _croppedStoreLogoUri = MutableStateFlow<String?>(null)
    val croppedStoreLogoUri: StateFlow<String?> = _croppedStoreLogoUri.asStateFlow()

    private val _croppedStoreProductUri = MutableStateFlow<String?>(null)
    val croppedStoreProductUri: StateFlow<String?> = _croppedStoreProductUri.asStateFlow()

    private val _prefilledStoreChatDraft = MutableStateFlow<String?>(null)
    val prefilledStoreChatDraft: StateFlow<String?> = _prefilledStoreChatDraft.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun setProfileCompletionCollapsed(collapsed: Boolean) {
        _profileCompletionCollapsed.value = collapsed
        viewModelScope.launch {
            preferences.setProfileCompletionCollapsed(collapsed)
        }
    }

    fun setCategoryFilter(category: ServiceCategory) {
        _filterState.value = _filterState.value.copy(selectedCategory = category)
    }

    fun setSearchFilters(zone: String, category: ServiceCategory, date: String, query: String) {
        _filterState.value = _filterState.value.copy(
            selectedCategory = category,
            selectedZone = zone,
            selectedDate = date,
            searchQuery = query
        )
    }

    fun applyAdvancedFilters(newState: ExploreFilterState) {
        _filterState.value = newState
    }

    fun clearFilters() {
        _filterState.value = ExploreFilterState()
    }

    fun setPendingCropSource(uri: Uri?, target: CropTarget = CropTarget.GENERIC) {
        _pendingCropTarget.value = target
        _pendingCropSourceUri.value = uri
    }

    fun setLastCroppedPhoto(path: String?) {
        when (_pendingCropTarget.value) {
            CropTarget.CAREGIVER_AVATAR -> {
                _croppedCaregiverAvatarUri.value = path
                if (path != null && currentUser.value?.rol == UserRole.CUIDADOR) {
                    viewModelScope.launch {
                        repository.updateCaregiverPhoto(path)
                        _feedbackMessage.value = "Foto de perfil actualizada y comprimida."
                    }
                }
            }
            CropTarget.CAREGIVER_BANNER -> {
                if (path != null) {
                    _croppedCaregiverBanners.value = (_croppedCaregiverBanners.value + path).take(3)
                }
            }
            CropTarget.CLIENT_AVATAR -> {
                _croppedClientAvatarUri.value = path
                if (path != null && currentUser.value?.rol == UserRole.CLIENTE) {
                    viewModelScope.launch {
                        repository.updateClientProfilePhoto(path)
                        _feedbackMessage.value = "Foto de perfil actualizada y comprimida."
                    }
                }
            }
            CropTarget.PET_PHOTO -> {
                _croppedPetPhotoUri.value = path
                val pet = currentPet.value
                if (path != null && pet != null) {
                    viewModelScope.launch {
                        repository.updateClientPet(pet.nombre, pet.tipo, pet.raza, pet.edad, path)
                        _feedbackMessage.value = "Foto de tu mascota actualizada."
                    }
                }
            }
            CropTarget.STORE_LOGO -> {
                _croppedStoreLogoUri.value = path
                if (path != null && currentUser.value?.rol == UserRole.TIENDA) {
                    viewModelScope.launch {
                        repository.updateStoreLogoPhoto(path)
                        _feedbackMessage.value = "Foto de tienda actualizada."
                    }
                }
            }
            CropTarget.STORE_PRODUCT -> {
                _croppedStoreProductUri.value = path
            }
            CropTarget.COMMUNITY_POST,
            CropTarget.GENERIC -> {
                _lastCroppedPhotoUri.value = path
            }
        }
    }

    fun removeCroppedCaregiverBanner(path: String) {
        _croppedCaregiverBanners.value = _croppedCaregiverBanners.value.filterNot { it == path }
    }

    fun setCaregiverBannersDraft(existing: List<String>) {
        _croppedCaregiverBanners.value = existing
    }

    fun clearStoreProductPhoto() {
        _croppedStoreProductUri.value = null
    }

    fun clearRegisterPhotos() {
        _lastCroppedPhotoUri.value = null
        _croppedCaregiverAvatarUri.value = null
        _croppedCaregiverBanners.value = emptyList()
        _croppedClientAvatarUri.value = null
        _croppedPetPhotoUri.value = null
        _croppedStoreLogoUri.value = null
        _croppedStoreProductUri.value = null
    }

    fun setPrefilledStoreChatDraft(draft: String?) {
        _prefilledStoreChatDraft.value = draft
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun compressDocumentOrReceiptImage(uri: Uri, preset: ImageCompressionPreset, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) {
                ImageCompressor.compressUriToWebpFile(getApplication(), uri, preset, "cuido_doc")
            }
            if (saved == null) {
                _feedbackMessage.value = "No se pudo procesar la imagen."
            }
            onResult(saved)
        }
    }

    fun isFavorite(caregiverId: String): Boolean {
        val uid = currentUser.value?.id ?: DemoData.demoClientProfile.id
        return favorites.value.any { it.cuidadorId == caregiverId && it.clienteId == uid }
    }

    fun toggleFavorite(caregiverId: String) {
        if (currentUser.value == null) {
            _feedbackMessage.value = "Inicia sesión para guardar cuidadores favoritos."
            return
        }
        viewModelScope.launch { repository.toggleFavorite(caregiverId) }
    }

    fun hasUnlockedCaregiverChat(caregiverId: String): Boolean =
        repository.hasUnlockedCaregiverChat(caregiverId)

    fun clearPendingConfirmation() {
        _pendingConfirmationNotice.value = null
    }

    fun resendConfirmationEmail(email: String, onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val clean = email.trim().lowercase()
            val res = repository.resendConfirmationEmail(clean)
            if (res.isSuccess) {
                val msg = "Te reenviamos el enlace de confirmación a $clean. Revisa tu bandeja de entrada o Spam."
                _pendingConfirmationNotice.value = msg
                _feedbackMessage.value = msg
                onResult(Result.success(msg))
            } else {
                onResult(Result.failure(res.exceptionOrNull() ?: IllegalStateException("No se pudo reenviar el correo.")))
            }
        }
    }

    fun signIn(email: String, password: String, keepSignedIn: Boolean, onResult: (Result<Profile>) -> Unit) {
        viewModelScope.launch {
            val res = repository.signIn(email, password, keepSignedIn)
            if (res.isSuccess) {
                _pendingConfirmationNotice.value = null
                _feedbackMessage.value = "Hola ${res.getOrNull()?.nombre?.substringBefore(" ")}"
            } else if (res.exceptionOrNull() is EmailNotConfirmedException) {
                _pendingLoginEmail.value = email.trim().lowercase()
            }
            onResult(res)
        }
    }

    fun switchActiveRole(role: UserRole) {
        viewModelScope.launch {
            repository.switchActiveRole(role)
            _feedbackMessage.value = "Cambiaste a ${role.panelTitle}."
        }
    }

    fun sendPasswordRecovery(email: String, onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val res = repository.sendPasswordRecovery(email)
            onResult(res)
        }
    }

    fun resetPasswordWithCode(email: String, code: String, newPassword: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = repository.resetPasswordWithCode(email, code, newPassword)
            if (res.isSuccess) {
                _feedbackMessage.value = "Contraseña actualizada. Ya puedes iniciar sesión."
            }
            onResult(res)
        }
    }

    fun registerCaregiver(
        nombre: String,
        correo: String,
        password: String,
        telefono: String,
        categoria: ServiceCategory,
        anosExperiencia: Int,
        experiencia: String,
        zona: String,
        servicesInput: List<CaregiverServiceItem>,
        fotoPerfilUri: String?,
        bannerUris: List<String>,
        contractAccepted: Boolean,
        dataAuthAccepted: Boolean = false,
        onError: (String, Boolean) -> Unit,
        onPendingConfirmation: (email: String, message: String) -> Unit = { _, _ -> },
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.registerCaregiver(
                nombre = nombre,
                correo = correo,
                password = password,
                telefono = telefono,
                categoria = categoria,
                anosExperiencia = anosExperiencia,
                experiencia = experiencia,
                zona = zona,
                servicesInput = servicesInput,
                fotoPerfilUri = fotoPerfilUri,
                bannerUris = bannerUris,
                contractAccepted = contractAccepted,
                dataAuthAccepted = dataAuthAccepted
            ).onSuccess {
                clearRegisterPhotos()
                _pendingConfirmationNotice.value = null
                _feedbackMessage.value = if (repository.isSupabaseConnected && !repository.hasSupabaseSession) {
                    "¡Perfil de cuidador creado en $zona! Revisa tu correo si falta confirmar tu cuenta en la nube."
                } else {
                    "¡Perfil de cuidador creado en $zona!"
                }
                onSuccess()
            }.onFailure { err ->
                if (err is PendingEmailConfirmationException) {
                    clearRegisterPhotos()
                    val msg = err.message ?: "Cuenta creada. Confirma tu correo e inicia sesión."
                    _pendingLoginEmail.value = err.email
                    _pendingConfirmationNotice.value = msg
                    _feedbackMessage.value = msg
                    onPendingConfirmation(err.email, msg)
                    return@onFailure
                }
                val isDuplicate = err is EmailAlreadyRegisteredException
                val msg = err.message ?: "No fue posible crear la cuenta."
                onError(msg, isDuplicate)
            }
        }
    }

    fun registerClient(
        nombre: String,
        correo: String,
        password: String,
        telefono: String,
        clientFotoUri: String?,
        petNombre: String,
        petTipo: PetType,
        petRaza: String,
        petEdad: String,
        petFotoUri: String?,
        contractAccepted: Boolean,
        dataAuthAccepted: Boolean = false,
        onError: (String, Boolean) -> Unit,
        onPendingConfirmation: (email: String, message: String) -> Unit = { _, _ -> },
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.registerClient(
                nombre = nombre,
                correo = correo,
                password = password,
                telefono = telefono,
                clientFotoUri = clientFotoUri,
                petNombre = petNombre,
                petTipo = petTipo,
                petRaza = petRaza,
                petEdad = petEdad,
                petFotoUri = petFotoUri,
                contractAccepted = contractAccepted,
                dataAuthAccepted = dataAuthAccepted
            ).onSuccess {
                clearRegisterPhotos()
                _pendingConfirmationNotice.value = null
                _feedbackMessage.value = if (repository.isSupabaseConnected && !repository.hasSupabaseSession) {
                    "¡Cuenta creada para $petNombre! Revisa tu correo si falta confirmar tu cuenta en la nube."
                } else {
                    "¡Cuenta creada! Ya puedes solicitar cuidadores para $petNombre."
                }
                onSuccess()
            }.onFailure { err ->
                if (err is PendingEmailConfirmationException) {
                    clearRegisterPhotos()
                    val msg = err.message ?: "Cuenta creada. Confirma tu correo e inicia sesión."
                    _pendingLoginEmail.value = err.email
                    _pendingConfirmationNotice.value = msg
                    _feedbackMessage.value = msg
                    onPendingConfirmation(err.email, msg)
                    return@onFailure
                }
                val isDuplicate = err is EmailAlreadyRegisteredException
                onError(err.message ?: "No fue posible crear la cuenta.", isDuplicate)
            }
        }
    }

    fun registerStore(
        nombre: String,
        correo: String,
        password: String,
        telefono: String,
        zona: String,
        sector: String,
        direccion: String,
        categoria: StoreCategory,
        descripcion: String,
        horario: String,
        vende: List<String>,
        noVende: List<String>,
        haceDomicilios: Boolean,
        soloRecogida: Boolean,
        plan: StorePlan,
        fotoLocalUri: String?,
        initialProducts: List<StoreProduct>,
        contractAccepted: Boolean,
        dataAuthAccepted: Boolean = false,
        onError: (String, Boolean) -> Unit,
        onPendingConfirmation: (email: String, message: String) -> Unit = { _, _ -> },
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.registerStore(
                nombre = nombre,
                correo = correo,
                password = password,
                telefono = telefono,
                zona = zona,
                sector = sector,
                direccion = direccion,
                categoria = categoria,
                descripcion = descripcion,
                horario = horario,
                vende = vende,
                noVende = noVende,
                haceDomicilios = haceDomicilios,
                soloRecogida = soloRecogida,
                plan = plan,
                fotoLocalUri = fotoLocalUri,
                initialProducts = initialProducts,
                contractAccepted = contractAccepted,
                dataAuthAccepted = dataAuthAccepted
            ).onSuccess {
                clearRegisterPhotos()
                _pendingConfirmationNotice.value = null
                _feedbackMessage.value = if (repository.isSupabaseConnected && !repository.hasSupabaseSession) {
                    "Tienda registrada en Administración. Revisa tu correo si falta confirmar tu cuenta en la nube."
                } else {
                    "Tienda registrada y pendiente de aprobación en Administración."
                }
                onSuccess()
            }.onFailure { err ->
                if (err is PendingEmailConfirmationException) {
                    clearRegisterPhotos()
                    val msg = err.message ?: "Cuenta creada. Confirma tu correo e inicia sesión."
                    _pendingLoginEmail.value = err.email
                    _pendingConfirmationNotice.value = msg
                    _feedbackMessage.value = msg
                    onPendingConfirmation(err.email, msg)
                    return@onFailure
                }
                val isDuplicate = err is EmailAlreadyRegisteredException
                onError(err.message ?: "No fue posible registrar la tienda.", isDuplicate)
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _feedbackMessage.value = "Cerraste sesión correctamente."
        }
    }

    fun deleteAccount(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteCurrentAccount()
                .onSuccess {
                    clearRegisterPhotos()
                    _feedbackMessage.value = "Tu cuenta y tus datos fueron eliminados permanentemente."
                    onComplete()
                }
                .onFailure { err ->
                    _feedbackMessage.value = err.message ?: "No fue posible eliminar la cuenta."
                }
        }
    }

    fun deleteCaregiverProfile(caregiverId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteCaregiverProfileById(caregiverId)
                .onSuccess {
                    _feedbackMessage.value = "Perfil de cuidador eliminado."
                    onDone()
                }
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun submitServiceRequest(
        caregiver: Caregiver,
        servicio: String,
        precioBaseCop: Int,
        mascotaNombre: String,
        mascotaTipo: String,
        mascotaRaza: String,
        mascotaEdad: String,
        fecha: String,
        hora: String,
        mensaje: String,
        metodoPago: PaymentMethod,
        canalPago: PaymentChannelMode,
        comprobanteReferencia: String,
        comprobanteFotoUri: String?,
        certificadoSalud: Boolean,
        contratoLeyKiara: Boolean,
        onComplete: (ServiceRequest) -> Unit
    ) {
        if (currentUser.value == null) {
            _feedbackMessage.value = "Debes iniciar sesión para solicitar una cita."
            return
        }
        viewModelScope.launch {
            repository.createServiceRequest(
                caregiver = caregiver,
                servicio = servicio,
                precioBaseCop = precioBaseCop,
                mascotaNombre = mascotaNombre,
                mascotaTipo = mascotaTipo,
                mascotaRaza = mascotaRaza,
                mascotaEdad = mascotaEdad,
                fecha = fecha,
                hora = hora,
                mensaje = mensaje,
                metodoPago = metodoPago,
                canalPago = canalPago,
                comprobanteReferencia = comprobanteReferencia,
                comprobanteFotoUri = comprobanteFotoUri,
                certificadoSalud = certificadoSalud,
                contratoLeyKiara = contratoLeyKiara
            ).onSuccess { created ->
                _feedbackMessage.value = "Folio #${created.comprobanteCodigo} registrado (${metodoPago.label})."
                onComplete(created)
            }.onFailure {
                _feedbackMessage.value = it.message ?: "No se pudo crear la solicitud."
            }
        }
    }

    fun updateRequestStatus(requestId: String, status: com.example.model.RequestStatus) {
        viewModelScope.launch {
            repository.updateRequestStatus(requestId, status)
            _feedbackMessage.value = when (status) {
                com.example.model.RequestStatus.ACEPTADA -> "Cita confirmada. Pueden coordinar en Chat Cuido."
                com.example.model.RequestStatus.RECHAZADA -> "Solicitud rechazada."
                com.example.model.RequestStatus.COMPLETADA -> "Servicio finalizado."
                com.example.model.RequestStatus.CANCELADA -> "Solicitud cancelada."
                com.example.model.RequestStatus.PENDIENTE -> "Estado actualizado."
            }
        }
    }

    fun caregiverMarkServiceFinished(requestId: String) {
        viewModelScope.launch {
            repository.caregiverMarkServiceFinished(requestId)
                .onSuccess { _feedbackMessage.value = "Marcaste «Servicio terminado». Falta confirmación del cliente." }
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun clientConfirmServiceDone(requestId: String) {
        viewModelScope.launch {
            repository.clientConfirmServiceDone(requestId)
                .onSuccess { _feedbackMessage.value = "Confirmaste «Ya el servicio fue hecho»." }
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun adminVerifyPayment(requestId: String) {
        viewModelScope.launch {
            repository.adminVerifyPayment(requestId)
                .onSuccess { _feedbackMessage.value = "Pago verificado correctamente." }
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun adminReleasePayment(requestId: String) {
        viewModelScope.launch {
            repository.adminReleasePayment(requestId)
                .onSuccess { _feedbackMessage.value = "Pago liberado al cuidador (88% neto / 12% Cuido)." }
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun sendChatMessage(
        clientId: String,
        caregiverId: String,
        text: String,
        onSent: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.sendChatMessage(clientId, caregiverId, text)
                .onSuccess { onSent() }
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun sendStoreChatMessage(
        clientId: String,
        storeId: String,
        text: String,
        productoId: String? = null,
        onSent: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.sendStoreChatMessage(clientId, storeId, text, productoId)
                .onSuccess { onSent() }
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun submitReview(
        requestId: String,
        caregiverId: String,
        stars: Int,
        comment: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repository.submitReview(requestId, caregiverId, stars, comment)
                .onSuccess {
                    _feedbackMessage.value = "¡Gracias! Tu reseña ya aparece en el perfil del cuidador."
                    onDone()
                }
                .onFailure {
                    _feedbackMessage.value = it.message ?: "No se pudo guardar la reseña."
                }
        }
    }

    fun updateCaregiverProfile(
        caregiverId: String,
        categoria: ServiceCategory,
        especialidad: String,
        zona: String,
        experiencia: String,
        servicesList: List<CaregiverServiceItem>,
        fotoPerfilUri: String?,
        bannerUris: List<String>?
    ) {
        viewModelScope.launch {
            repository.updateCaregiverProfile(
                caregiverId = caregiverId,
                categoria = categoria,
                especialidad = especialidad,
                zona = zona,
                experiencia = experiencia,
                servicesList = servicesList,
                fotoPerfilUri = fotoPerfilUri,
                bannerUris = bannerUris
            )
            _croppedCaregiverAvatarUri.value = null
            _feedbackMessage.value = "Perfil de cuidador guardado."
        }
    }

    fun toggleCaregiverActive(caregiverId: String, active: Boolean) {
        viewModelScope.launch {
            repository.toggleCaregiverActive(caregiverId, active)
            _feedbackMessage.value = if (active) {
                "Tu perfil está activo y visible en Explorar."
            } else {
                "Tu perfil está pausado temporalmente."
            }
        }
    }

    fun submitCaregiverVerification(
        caregiverId: String,
        caregiverName: String,
        docType: VerificationDocType,
        frenteUri: String?,
        reversoUri: String?,
        method: VerificationMethod,
        qrToken: String? = null,
        qrExpiraEnMillis: Long = 0L
    ) {
        viewModelScope.launch {
            repository.submitCaregiverVerification(
                caregiverId = caregiverId,
                caregiverName = caregiverName,
                docType = docType,
                frenteUri = frenteUri,
                reversoUri = reversoUri,
                method = method,
                qrToken = qrToken,
                qrExpiraEnMillis = qrExpiraEnMillis
            ).onSuccess {
                _feedbackMessage.value = "Documentos enviados. Tu verificación está «En revisión»."
            }.onFailure {
                _feedbackMessage.value = it.message ?: "No se pudo enviar la verificación."
            }
        }
    }

    fun generateQrVerificationSession(
        caregiverId: String,
        caregiverName: String,
        docType: VerificationDocType
    ): CaregiverVerification =
        repository.generateQrVerificationSession(caregiverId, caregiverName, docType)

    fun continueVerificationFromQrCode(
        caregiverId: String,
        caregiverName: String,
        rawToken: String,
        onLoaded: (CaregiverVerification) -> Unit
    ) {
        viewModelScope.launch {
            repository.continueVerificationFromQrCode(caregiverId, caregiverName, rawToken)
                .onSuccess {
                    _feedbackMessage.value = "Código QR validado. Continúa desde donde quedaste."
                    onLoaded(it)
                }
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun adminReviewVerification(verificationId: String, caregiverId: String, approve: Boolean) {
        viewModelScope.launch {
            repository.adminReviewVerification(verificationId, caregiverId, approve)
                .onSuccess {
                    _feedbackMessage.value = if (approve) {
                        "Cuidador aprobado con insignia Verificado Cuido."
                    } else {
                        "Verificación rechazada."
                    }
                }
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun adminSavePaymentSettings(settings: PaymentSettings) {
        viewModelScope.launch {
            repository.adminSavePaymentSettings(settings)
                .onSuccess { _feedbackMessage.value = "Cuentas de pago de Cuido guardadas." }
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun updateClientPet(
        nombre: String,
        tipo: PetType,
        raza: String,
        edad: String,
        fotoUri: String?,
        cuidadosEspeciales: String = ""
    ) {
        viewModelScope.launch {
            repository.updateClientPet(nombre, tipo, raza, edad, fotoUri, cuidadosEspeciales)
            _lastCroppedPhotoUri.value = null
            _feedbackMessage.value = "Datos de tu mascota guardados."
        }
    }

    fun updateClientProfile(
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
    ) {
        viewModelScope.launch {
            repository.updateClientProfile(
                nombre = nombre,
                telefono = telefono,
                zona = zona,
                fotoUri = fotoUri,
                petNombre = petNombre,
                petTipo = petTipo,
                petRaza = petRaza,
                petEdad = petEdad,
                petFotoUri = petFotoUri,
                cuidadosEspeciales = cuidadosEspeciales
            )
            _lastCroppedPhotoUri.value = null
            _feedbackMessage.value = "Tu perfil y los datos de tu mascota se guardaron."
        }
    }

    fun submitClientPaymentReceipt(
        requestId: String,
        metodoPago: PaymentMethod,
        canalPago: PaymentChannelMode,
        comprobanteReferencia: String,
        comprobanteFotoUri: String?,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.submitClientPaymentReceipt(
                requestId = requestId,
                metodoPago = metodoPago,
                canalPago = canalPago,
                comprobanteReferencia = comprobanteReferencia,
                comprobanteFotoUri = comprobanteFotoUri
            ).onSuccess {
                _feedbackMessage.value = "Comprobante enviado a Cuido para verificación (#${it.comprobanteCodigo})."
                onDone()
            }.onFailure {
                _feedbackMessage.value = it.message ?: "No se pudo enviar el comprobante."
            }
        }
    }

    fun setCommunityTopic(topic: CommunityTopic) {
        _selectedCommunityTopic.value = topic
    }

    fun setComposingCommunityPost(active: Boolean) {
        if (active && currentUser.value == null) {
            _feedbackMessage.value = "Inicia sesión o regístrate para publicar en Comunidad."
            return
        }
        _isComposingCommunityPost.value = active
    }

    fun toggleCommunityLike(postId: String) {
        viewModelScope.launch {
            repository.toggleCommunityLike(postId)
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun addCommunityComment(postId: String, text: String) {
        viewModelScope.launch {
            repository.addCommunityComment(postId, text)
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun createCommunityPost(
        topic: CommunityTopic,
        petName: String,
        zone: String,
        caption: String,
        photoLocalUri: String?
    ) {
        viewModelScope.launch {
            repository.createCommunityPost(topic, petName, zone, caption, photoLocalUri)
                .onSuccess {
                    _lastCroppedPhotoUri.value = null
                    _isComposingCommunityPost.value = false
                    _feedbackMessage.value = "¡Publicación compartida en Comunidad!"
                }
                .onFailure { _feedbackMessage.value = it.message }
        }
    }

    fun reportCommunityPost(postId: String, reason: String) {
        viewModelScope.launch {
            repository.reportCommunityPost(postId, reason)
            _feedbackMessage.value = "Publicación reportada y ocultada. Administración la revisará."
        }
    }

    fun adminModerateCommunityPost(postId: String, hide: Boolean) {
        viewModelScope.launch {
            repository.adminModerateCommunityPost(postId, hide)
            _feedbackMessage.value = if (hide) "Publicación ocultada en Comunidad." else "Publicación restaurada."
        }
    }

    fun setStoreSearchQuery(query: String) {
        _storeSearchQuery.value = query
    }

    fun setStoreZone(zone: String) {
        _selectedStoreZone.value = zone
    }

    fun setStoreCategory(category: StoreCategory) {
        _selectedStoreCategory.value = category
    }

    fun updateStoreProfile(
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
    ) {
        viewModelScope.launch {
            repository.updateStoreProfile(
                storeId = storeId,
                nombre = nombre,
                descripcion = descripcion,
                zona = zona,
                sector = sector,
                direccion = direccion,
                horario = horario,
                categoria = categoria,
                haceDomicilios = haceDomicilios,
                soloRecogida = soloRecogida,
                fotoUrl = fotoUrl
            )
            _croppedStoreLogoUri.value = null
            _feedbackMessage.value = "Perfil de tienda guardado."
        }
    }

    fun addOrUpdateStoreProduct(
        storeId: String,
        productId: String?,
        nombre: String,
        presentacion: String,
        precioCop: Int,
        descripcion: String,
        fotoUrl: String?,
        removePhoto: Boolean = false
    ) {
        viewModelScope.launch {
            repository.addOrUpdateStoreProduct(
                storeId = storeId,
                productId = productId,
                nombre = nombre,
                presentacion = presentacion,
                precioCop = precioCop,
                descripcion = descripcion,
                fotoUrl = fotoUrl,
                removePhoto = removePhoto
            )
            _croppedStoreProductUri.value = null
            _feedbackMessage.value = if (productId == null) "Producto agregado al catálogo." else "Producto actualizado."
        }
    }

    fun deleteStoreProduct(storeId: String, productId: String) {
        viewModelScope.launch {
            repository.deleteStoreProduct(storeId, productId)
            _feedbackMessage.value = "Producto eliminado."
        }
    }

    fun adminApproveStore(storeId: String, plan: StorePlan, status: StoreStatus) {
        viewModelScope.launch {
            repository.adminApproveStore(storeId, plan, status)
            _feedbackMessage.value = when (status) {
                StoreStatus.ACTIVA -> "Tienda aprobada y plan ${plan.label} activado."
                StoreStatus.PAUSADA -> "Tienda pausada por administración."
                StoreStatus.PENDIENTE -> "Tienda marcada como pendiente."
            }
        }
    }

    fun updateUserSettings(transform: (com.example.model.CuidoUserSettings) -> com.example.model.CuidoUserSettings) {
        viewModelScope.launch {
            repository.updateUserSettings(transform)
        }
    }

    fun updateUserZone(newZone: String) {
        viewModelScope.launch {
            repository.updateUserZone(newZone)
            _feedbackMessage.value = "Zona / sector actualizado."
        }
    }

    fun changeOwnPassword(
        newPassword: String,
        confirmPassword: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val clean = newPassword.trim()
            val strength = com.example.model.PasswordStrengthEvaluator.evaluate(clean)
            if (!strength.isValid) {
                onResult(Result.failure(IllegalArgumentException("La contraseña debe tener al menos 8 caracteres y un símbolo.")))
                return@launch
            }
            if (clean != confirmPassword.trim()) {
                onResult(Result.failure(IllegalArgumentException("Las contraseñas no coinciden.")))
                return@launch
            }
            val res = repository.changeOwnPassword(clean)
            if (res.isSuccess) {
                _feedbackMessage.value = "Contraseña actualizada correctamente."
            }
            onResult(res)
        }
    }

    fun submitServiceReview(
        request: ServiceRequest,
        rating: Double,
        comment: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.submitServiceReview(request, rating, comment)
            if (res.isSuccess) {
                _feedbackMessage.value = "Reseña publicada. ¡Gracias por compartir tu experiencia!"
            }
            onResult(res)
        }
    }
}
