package com.example.data

import com.example.R
import com.example.model.AlliedStore
import com.example.model.AntiBypassAlert
import com.example.model.BookingFlowStatus
import com.example.model.CUIDO_ADMIN_EMAIL
import com.example.model.CUIDO_ANTI_BYPASS_WARNING
import com.example.model.CUIDO_CONTRACT_VERSION
import com.example.model.CUIDO_DATA_AUTH_VERSION
import com.example.model.Caregiver
import com.example.model.CaregiverServiceItem
import com.example.model.CaregiverVerification
import com.example.model.ChatMessage
import com.example.model.CommunityComment
import com.example.model.CommunityPost
import com.example.model.CommunityTopic
import com.example.model.CuidoAppearanceMode
import com.example.model.CuidoFontScale
import com.example.model.CuidoUserSettings
import com.example.model.Favorite
import com.example.model.FeeCalculator
import com.example.model.PaymentChannelMode
import com.example.model.PaymentMethod
import com.example.model.PaymentSettings
import com.example.model.Pet
import com.example.model.PetType
import com.example.model.Profile
import com.example.model.RequestStatus
import com.example.model.Review
import com.example.model.SavedAddress
import com.example.model.SavedPaymentMethod
import com.example.model.ServiceCategory
import com.example.model.ServiceRequest
import com.example.model.ServiceUnit
import com.example.model.StoreCategory
import com.example.model.StorePlan
import com.example.model.StoreProduct
import com.example.model.StoreStatus
import com.example.model.UserRole
import com.example.model.ValleAburraCoordinates
import com.example.model.VerificationDocType
import com.example.model.VerificationMethod
import com.example.model.VerificationStatus
import com.example.model.buildChatThreadKey
import com.example.model.buildStoreChatThreadKey
import com.example.util.ImageCompressor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class EmailAlreadyRegisteredException(
    val email: String,
    message: String = "Ya existe una cuenta registrada con el correo $email. Puedes iniciar sesión."
) : IllegalStateException(message)

class PendingEmailConfirmationException(
    val email: String,
    val role: UserRole,
    message: String = "Cuenta de ${role.label} creada para $email. Revisa tu correo y toca el enlace de confirmación para iniciar sesión."
) : IllegalStateException(message)

class CuidoRepository(
    private val supabaseClient: SupabaseClient = SupabaseClient(),
    private val preferences: OnboardingPreferences? = null
) {
    val isSupabaseConnected: Boolean
        get() = supabaseClient.isConfigured

    val hasSupabaseSession: Boolean
        get() = supabaseClient.hasSession

    private val _caregivers = MutableStateFlow<List<Caregiver>>(emptyList())
    val caregivers: StateFlow<List<Caregiver>> = _caregivers.asStateFlow()

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    private val _requests = MutableStateFlow<List<ServiceRequest>>(emptyList())
    val requests: StateFlow<List<ServiceRequest>> = _requests.asStateFlow()

    private val _favorites = MutableStateFlow<List<Favorite>>(emptyList())
    val favorites: StateFlow<List<Favorite>> = _favorites.asStateFlow()

    private val _currentUser = MutableStateFlow<Profile?>(null)
    val currentUser: StateFlow<Profile?> = _currentUser.asStateFlow()

    private val _currentPet = MutableStateFlow<Pet?>(null)
    val currentPet: StateFlow<Pet?> = _currentPet.asStateFlow()

    private val _communityPosts = MutableStateFlow<List<CommunityPost>>(emptyList())
    val communityPosts: StateFlow<List<CommunityPost>> = _communityPosts.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _antiBypassAlerts = MutableStateFlow<List<AntiBypassAlert>>(emptyList())
    val antiBypassAlerts: StateFlow<List<AntiBypassAlert>> = _antiBypassAlerts.asStateFlow()

    private val _chatAntiBypassWarning = MutableStateFlow<String?>(null)
    val chatAntiBypassWarning: StateFlow<String?> = _chatAntiBypassWarning.asStateFlow()

    fun clearChatAntiBypassWarning() {
        _chatAntiBypassWarning.value = null
    }

    private val _stores = MutableStateFlow<List<AlliedStore>>(emptyList())
    val stores: StateFlow<List<AlliedStore>> = _stores.asStateFlow()

    private val _verifications = MutableStateFlow<List<CaregiverVerification>>(emptyList())
    val verifications: StateFlow<List<CaregiverVerification>> = _verifications.asStateFlow()

    private val _paymentSettings = MutableStateFlow(DemoData.initialPaymentSettings)
    val paymentSettings: StateFlow<PaymentSettings> = _paymentSettings.asStateFlow()

    private val _allClients = MutableStateFlow(listOf(DemoData.demoClientProfile))
    val allClients: StateFlow<List<Profile>> = _allClients.asStateFlow()

    private val _userSettings = MutableStateFlow(CuidoUserSettings())
    val userSettings: StateFlow<CuidoUserSettings> = _userSettings.asStateFlow()

    private val localAccounts = mutableMapOf<String, Pair<String, Profile>>(
        DemoData.demoClientProfile.correo.lowercase() to ("Cuido*2026" to DemoData.demoClientProfile),
        DemoData.demoCaregiverProfile.correo.lowercase() to ("Cuido*2026" to DemoData.demoCaregiverProfile),
        DemoData.demoStoreProfile.correo.lowercase() to ("Cuido*2026" to DemoData.demoStoreProfile),
        DemoData.demoAdminProfile.correo.lowercase() to ("Arcadian*2026" to DemoData.demoAdminProfile)
    )

    private val localPets = mutableMapOf<String, Pet>(
        DemoData.demoClientProfile.id to DemoData.demoClientPet
    )

    private val pendingRecoveryCodes = mutableMapOf<String, String>()

    suspend fun initializeFromStorage() {
        val prefs = preferences ?: return
        runCatching {
            prefs.loadPersistedAppSnapshot()?.let { raw ->
                restoreSnapshotJson(raw)
            }
        }
        val session = prefs.persistedSession.firstOrNull()
        val savedEmail = session?.userEmail?.trim()?.lowercase().orEmpty()
        val savedUid = session?.userId?.trim().orEmpty()
        if (session != null && (savedEmail.isNotBlank() || savedUid.isNotBlank())) {
            supabaseClient.restoreSession(session.accessToken, session.refreshToken)

            // 1) Restauración inmediata offline-first para que al cerrar/abrir nunca se pierda la sesión
            val cachedProfile = session.cachedProfileJson?.let(::profileFromJson)
                ?: savedEmail.takeIf { it.isNotBlank() }?.let { localAccounts[it]?.second }
                ?: run {
                    val baseRole = if (savedEmail == CUIDO_ADMIN_EMAIL) {
                        UserRole.ADMIN
                    } else {
                        session.activeRoleDb?.let { UserRole.fromDb(it) } ?: UserRole.CLIENTE
                    }
                    Profile(
                        id = savedUid.ifBlank { "user-${savedEmail.hashCode()}" },
                        nombre = savedEmail.substringBefore("@").ifBlank { "Usuario Cuido" },
                        correo = savedEmail,
                        telefono = "",
                        rol = baseRole,
                        roles = when {
                            savedEmail == CUIDO_ADMIN_EMAIL -> setOf(UserRole.ADMIN, UserRole.CLIENTE)
                            baseRole == UserRole.CUIDADOR -> setOf(UserRole.CUIDADOR, UserRole.CLIENTE)
                            else -> setOf(baseRole)
                        }
                    )
                }

            val resolvedCachedRole = when {
                cachedProfile.isAdmin -> UserRole.ADMIN
                else -> session.activeRoleDb?.let { UserRole.fromDb(it) }
                    ?.takeIf { it in cachedProfile.roles }
                    ?: cachedProfile.rol
            }
            val immediateUser = cachedProfile.copy(rol = resolvedCachedRole)
            _currentUser.value = immediateUser
            _currentPet.value = session.cachedPetJson?.let(::petFromJson)
                ?: localPets[immediateUser.id]
            loadUserSettingsFor(immediateUser.id)

            // 2) Sincronización y refresco de token en segundo plano sin expulsar si hay fallo de red
            if (isSupabaseConnected) {
                val targetUid = savedUid.ifBlank { immediateUser.id }
                var remoteProfile = if (targetUid.isNotBlank() && supabaseClient.hasSession) {
                    fetchSupabaseProfile(targetUid)
                } else null

                if (remoteProfile == null && !session.refreshToken.isNullOrBlank()) {
                    val refreshed = supabaseClient.refreshSessionIfNeeded()
                    if (refreshed.isSuccess) {
                        val tok = refreshed.getOrThrow()
                        val uidAfterRefresh = tok.userId.ifBlank { targetUid }
                        prefs.saveSession(
                            keepSignedIn = true,
                            email = savedEmail.ifBlank { immediateUser.correo },
                            userId = uidAfterRefresh,
                            accessToken = tok.accessToken,
                            refreshToken = tok.refreshToken,
                            activeRoleDb = immediateUser.rol.dbValue,
                            cachedProfileJson = profileToJson(immediateUser),
                            cachedPetJson = _currentPet.value?.let(::petToJson)
                        )
                        if (uidAfterRefresh.isNotBlank()) {
                            remoteProfile = fetchSupabaseProfile(uidAfterRefresh)
                        }
                    }
                }

                if (remoteProfile != null) {
                    val finalRole = session.activeRoleDb?.let { UserRole.fromDb(it) }
                        ?.takeIf { it in remoteProfile.roles || remoteProfile.isAdmin }
                        ?: remoteProfile.rol
                    val syncedUser = remoteProfile.copy(rol = finalRole)
                    _currentUser.value = syncedUser
                    loadRoleRelatedDataFromSupabase(syncedUser)
                    prefs.saveSession(
                        keepSignedIn = true,
                        email = syncedUser.correo,
                        userId = syncedUser.id,
                        accessToken = supabaseClient.accessToken,
                        refreshToken = supabaseClient.refreshToken,
                        activeRoleDb = syncedUser.rol.dbValue,
                        cachedProfileJson = profileToJson(syncedUser),
                        cachedPetJson = _currentPet.value?.let(::petToJson)
                    )
                }
            }
        }
        if (isSupabaseConnected) {
            runCatching { refreshPublicDataFromSupabase() }
        }
    }

    private fun nowIso(): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date())

    private fun todayDisplay(): String =
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("es-CO")).format(Date())

    private fun nowTimeDisplay(): String =
        SimpleDateFormat("hh:mm a", Locale.forLanguageTag("es-CO")).format(Date())

    private suspend fun persistSnapshot() {
        val prefs = preferences ?: return
        runCatching {
            val root = JSONObject()

            val accArr = JSONArray()
            localAccounts.forEach { (email, pair) ->
                val (pass, p) = pair
                accArr.put(
                    JSONObject().apply {
                        put("email", email)
                        put("pass", pass)
                        put("id", p.id)
                        put("nombre", p.nombre)
                        put("telefono", p.telefono)
                        put("rol", p.rol.dbValue)
                        put("roles", JSONArray(p.roles.map { it.dbValue }))
                        put("fotoUrl", p.fotoUrl ?: "")
                        put("zona", p.zona)
                        put("contractAcceptedAt", p.contractAcceptedAt ?: "")
                        put("contractVersion", p.contractVersion)
                        put("dataAuthAcceptedAt", p.dataAuthAcceptedAt ?: "")
                        put("dataAuthVersion", p.dataAuthVersion ?: "")
                        put("dataAuthRole", p.dataAuthRole ?: "")
                        put("dataAuthPlatform", p.dataAuthPlatform ?: "")
                    }
                )
            }
            root.put("accounts", accArr)

            val petsArr = JSONArray()
            localPets.values.forEach { pet ->
                petsArr.put(
                    JSONObject().apply {
                        put("id", pet.id)
                        put("profileId", pet.profileId)
                        put("nombre", pet.nombre)
                        put("tipo", pet.tipo.label)
                        put("raza", pet.raza)
                        put("edad", pet.edad)
                        put("cuidadosEspeciales", pet.cuidadosEspeciales)
                        put("fotoUrl", pet.fotoUrl ?: "")
                    }
                )
            }
            root.put("pets", petsArr)

            val cgArr = JSONArray()
            _caregivers.value.forEach { cg ->
                cgArr.put(
                    JSONObject().apply {
                        put("id", cg.id)
                        put("profileId", cg.profileId)
                        put("nombre", cg.nombre)
                        put("telefono", cg.telefono)
                        put("categoria", cg.categoria.dbValue)
                        put("especialidad", cg.especialidad)
                        put("anosExperiencia", cg.anosExperiencia)
                        put("experiencia", cg.experiencia)
                        put("zona", cg.zona)
                        put("activo", cg.activo)
                        put("verified", cg.verified)
                        put("calificacionPromedio", cg.calificacionPromedio)
                        put("fotoLocalUri", cg.fotoLocalUri ?: "")
                        put("bannerUris", JSONArray(cg.bannerUris))
                        put("esEjemplo", cg.esEjemplo)
                        put("latitud", cg.latitud)
                        put("longitud", cg.longitud)
                        put("ubicacionExacta", cg.ubicacionExacta)
                        val srvArr = JSONArray()
                        cg.servicesList.forEach { s ->
                            srvArr.put(
                                JSONObject().apply {
                                    put("id", s.id)
                                    put("tipo", s.tipo.dbValue)
                                    put("zona", s.zona)
                                    put("precioCop", s.precioCop)
                                    put("unidad", s.unidad.dbValue)
                                    put("experiencia", s.experiencia)
                                }
                            )
                        }
                        put("servicesList", srvArr)
                    }
                )
            }
            root.put("caregivers", cgArr)

            val ps = _paymentSettings.value
            root.put(
                "paymentSettings",
                JSONObject().apply {
                    put("nequiQrUrl", ps.nequiQrUrl ?: "")
                    put("nequiLlave", ps.nequiLlave)
                    put("nuQrUrl", ps.nuQrUrl ?: "")
                    put("nuLlave", ps.nuLlave)
                    put("bancolombiaQrUrl", ps.bancolombiaQrUrl ?: "")
                    put("bancolombiaLlave", ps.bancolombiaLlave)
                    put("commissionPercent", ps.commissionPercent)
                    put("titular", ps.titular)
                    put("instrucciones", ps.instrucciones)
                }
            )

            val verArr = JSONArray()
            _verifications.value.forEach { v ->
                verArr.put(
                    JSONObject().apply {
                        put("id", v.id)
                        put("caregiverId", v.caregiverId)
                        put("caregiverName", v.caregiverName)
                        put("documentoTipo", v.documentoTipo.dbValue)
                        put("frenteUrl", v.frenteUrl ?: "")
                        put("reversoUrl", v.reversoUrl ?: "")
                        put("metodo", v.metodo.dbValue)
                        put("qrToken", v.qrToken ?: "")
                        put("qrExpiraEnMillis", v.qrExpiraEnMillis)
                        put("estado", v.estado.dbValue)
                        put("creadoEn", v.creadoEn)
                    }
                )
            }
            root.put("verifications", verArr)

            val reqArr = JSONArray()
            _requests.value.forEach { r ->
                reqArr.put(
                    JSONObject().apply {
                        put("id", r.id)
                        put("clienteId", r.clienteId)
                        put("clienteNombre", r.clienteNombre)
                        put("clienteTelefono", r.clienteTelefono)
                        put("cuidadorId", r.cuidadorId)
                        put("cuidadorNombre", r.cuidadorNombre)
                        put("cuidadorTelefono", r.cuidadorTelefono)
                        put("cuidadorZona", r.cuidadorZona)
                        put("servicio", r.servicio)
                        put("mascotaResumen", r.mascotaResumen)
                        put("mascotaNombre", r.mascotaNombre)
                        put("mascotaTipo", r.mascotaTipo)
                        put("mascotaRaza", r.mascotaRaza)
                        put("mascotaEdad", r.mascotaEdad)
                        put("fecha", r.fecha)
                        put("hora", r.hora)
                        put("mensaje", r.mensaje)
                        put("estado", r.estado.dbValue)
                        put("flujoEstado", r.flujoEstado.dbValue)
                        put("precioBaseCop", r.precioBaseCop)
                        put("comisionCuidadorCop", r.comisionCuidadorCop)
                        put("totalPagadoCop", r.totalPagadoCop)
                        put("metodoPago", r.metodoPago.dbValue)
                        put("canalPago", r.canalPago.name)
                        put("comprobanteCodigo", r.comprobanteCodigo)
                        put("comprobanteReferencia", r.comprobanteReferencia)
                        put("comprobanteFotoUri", r.comprobanteFotoUri ?: "")
                        put("pagoProtegidoLiberado", r.pagoProtegidoLiberado)
                        put("caregiverFinishedAt", r.caregiverFinishedAt ?: "")
                        put("clientConfirmedAt", r.clientConfirmedAt ?: "")
                        put("creadoEn", r.creadoEn)
                    }
                )
            }
            root.put("requests", reqArr)

            val storesArr = JSONArray()
            _stores.value.forEach { st ->
                storesArr.put(
                    JSONObject().apply {
                        put("id", st.id)
                        put("ownerId", st.ownerId)
                        put("nombre", st.nombre)
                        put("correo", st.correo)
                        put("telefono", st.telefono)
                        put("zona", st.zona)
                        put("sector", st.sector)
                        put("direccion", st.direccion)
                        put("categoria", st.categoria.dbValue)
                        put("descripcion", st.descripcion)
                        put("fotoUrl", st.fotoUrl ?: "")
                        put("horario", st.horario)
                        put("vende", JSONArray(st.vende))
                        put("noVende", JSONArray(st.noVende))
                        put("haceDomicilios", st.haceDomicilios)
                        put("soloRecogida", st.soloRecogida)
                        put("plan", st.plan.dbValue)
                        put("estado", st.estado.dbValue)
                        put("contractAcceptedAt", st.contractAcceptedAt ?: "")
                        put("esEjemplo", st.esEjemplo)
                        put("latitud", st.latitud)
                        put("longitud", st.longitud)
                        val prodArr = JSONArray()
                        st.products.forEach { p ->
                            prodArr.put(
                                JSONObject().apply {
                                    put("id", p.id)
                                    put("nombre", p.nombre)
                                    put("presentacion", p.presentacion)
                                    put("precioCop", p.precioCop)
                                    put("fotoUrl", p.fotoUrl ?: "")
                                    put("descripcion", p.descripcion)
                                    put("activo", p.activo)
                                    put("orden", p.orden)
                                    put("fallbackRes", p.fallbackRes ?: 0)
                                }
                            )
                        }
                        put("products", prodArr)
                    }
                )
            }
            root.put("stores", storesArr)

            prefs.savePersistedAppSnapshot(root.toString())
        }
    }

    private fun restoreSnapshotJson(raw: String) {
        val root = JSONObject(raw)

        root.optJSONArray("accounts")?.let { arr ->
            val clients = mutableListOf<Profile>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val email = o.optString("email").lowercase()
                if (email.isBlank()) continue
                val rol = UserRole.fromDb(o.optString("rol"))
                val rolesSet = buildSet {
                    val rArr = o.optJSONArray("roles")
                    if (rArr != null) {
                        for (j in 0 until rArr.length()) add(UserRole.fromDb(rArr.optString(j)))
                    }
                    add(rol)
                }
                val profile = Profile(
                    id = o.optString("id"),
                    nombre = o.optString("nombre"),
                    correo = email,
                    telefono = o.optString("telefono"),
                    rol = rol,
                    roles = rolesSet,
                    fotoUrl = o.optString("fotoUrl").takeIf { it.isNotBlank() },
                    avatarRes = when (rol) {
                        UserRole.CUIDADOR -> R.drawable.img_avatar_cuidadora
                        UserRole.TIENDA -> R.drawable.img_tienda_alimentos
                        UserRole.ADMIN -> R.drawable.img_cuido_icon
                        UserRole.CLIENTE -> R.drawable.img_avatar_clienta
                    },
                    zona = o.optString("zona").ifBlank { "Medellín" },
                    contractAcceptedAt = o.optString("contractAcceptedAt").takeIf { it.isNotBlank() },
                    contractVersion = o.optString("contractVersion").ifBlank { CUIDO_CONTRACT_VERSION },
                    dataAuthAcceptedAt = o.optString("dataAuthAcceptedAt").takeIf { it.isNotBlank() },
                    dataAuthVersion = o.optString("dataAuthVersion").takeIf { it.isNotBlank() },
                    dataAuthRole = o.optString("dataAuthRole").takeIf { it.isNotBlank() },
                    dataAuthPlatform = o.optString("dataAuthPlatform").takeIf { it.isNotBlank() }
                )
                localAccounts[email] = o.optString("pass") to profile
                if (UserRole.CLIENTE in rolesSet) clients.add(profile)
            }
            if (clients.isNotEmpty()) _allClients.value = clients
        }

        root.optJSONArray("pets")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val pet = Pet(
                    id = o.optString("id"),
                    profileId = o.optString("profileId"),
                    nombre = o.optString("nombre"),
                    tipo = PetType.entries.find { it.label.equals(o.optString("tipo"), true) } ?: PetType.PERRO,
                    raza = o.optString("raza"),
                    edad = o.optString("edad"),
                    cuidadosEspeciales = o.optString("cuidadosEspeciales"),
                    fotoUrl = o.optString("fotoUrl").takeIf { it.isNotBlank() }
                )
                localPets[pet.profileId] = pet
            }
        }

        root.optJSONArray("caregivers")?.let { arr ->
            val defaultsById = DemoData.initialCaregivers.associateBy { it.id }
            val restored = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    val def = defaultsById[id]
                    val cat = ServiceCategory.fromDb(o.optString("categoria"))
                    val srvArr = o.optJSONArray("servicesList")
                    val servicesList = buildList {
                        if (srvArr != null) {
                            for (j in 0 until srvArr.length()) {
                                val s = srvArr.optJSONObject(j) ?: continue
                                add(
                                    CaregiverServiceItem(
                                        id = s.optString("id"),
                                        caregiverId = id,
                                        tipo = ServiceCategory.fromDb(s.optString("tipo")),
                                        zona = s.optString("zona"),
                                        precioCop = s.optInt("precioCop", 15000),
                                        unidad = ServiceUnit.fromDb(s.optString("unidad")),
                                        experiencia = s.optString("experiencia")
                                    )
                                )
                            }
                        }
                    }
                    val bannersArr = o.optJSONArray("bannerUris")
                    val banners = buildList {
                        if (bannersArr != null) {
                            for (j in 0 until bannersArr.length()) {
                                bannersArr.optString(j).takeIf { it.isNotBlank() }?.let { add(it) }
                            }
                        }
                    }
                    val preciosMap = servicesList.associate {
                        "${it.tipo.label} · ${it.zona} (${it.unidad.label})" to it.precioCop
                    }
                    add(
                        Caregiver(
                            id = id,
                            profileId = o.optString("profileId"),
                            nombre = o.optString("nombre"),
                            telefono = o.optString("telefono"),
                            categoria = cat,
                            especialidad = o.optString("especialidad"),
                            anosExperiencia = o.optInt("anosExperiencia", 1),
                            experiencia = o.optString("experiencia"),
                            zona = o.optString("zona"),
                            servicios = servicesList.map { it.tipo.label }.distinct(),
                            preciosCop = preciosMap,
                            servicesList = servicesList,
                            activo = o.optBoolean("activo", true),
                            verified = o.optBoolean("verified", false),
                            calificacionPromedio = o.optDouble("calificacionPromedio", 5.0),
                            fotoPrincipalRes = def?.fotoPrincipalRes ?: fallbackCaregiverDrawable(cat),
                            avatarRes = def?.avatarRes ?: R.drawable.img_avatar_cuidadora,
                            galeriaRes = def?.galeriaRes ?: listOf(fallbackCaregiverDrawable(cat), R.drawable.img_slide_juntos),
                            bannerUris = banners,
                            fotoLocalUri = o.optString("fotoLocalUri").takeIf { it.isNotBlank() },
                            esEjemplo = o.optBoolean("esEjemplo", false),
                            latitud = o.optDouble("latitud", 6.2442),
                            longitud = o.optDouble("longitud", -75.5812),
                            ubicacionExacta = o.optString("ubicacionExacta")
                        )
                    )
                }
            }
            if (restored.isNotEmpty()) _caregivers.value = restored
        }

        root.optJSONObject("paymentSettings")?.let { ps ->
            _paymentSettings.value = PaymentSettings(
                nequiQrUrl = ps.optString("nequiQrUrl").takeIf { it.isNotBlank() },
                nequiLlave = ps.optString("nequiLlave"),
                nuQrUrl = ps.optString("nuQrUrl").takeIf { it.isNotBlank() },
                nuLlave = ps.optString("nuLlave"),
                bancolombiaQrUrl = ps.optString("bancolombiaQrUrl").takeIf { it.isNotBlank() },
                bancolombiaLlave = ps.optString("bancolombiaLlave"),
                commissionPercent = ps.optInt("commissionPercent", 12),
                titular = ps.optString("titular").ifBlank { "Cuido · Arcadian Medellín" },
                instrucciones = ps.optString("instrucciones")
            )
        }

        root.optJSONArray("verifications")?.let { arr ->
            val restored = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        CaregiverVerification(
                            id = o.optString("id"),
                            caregiverId = o.optString("caregiverId"),
                            caregiverName = o.optString("caregiverName"),
                            documentoTipo = VerificationDocType.fromDb(o.optString("documentoTipo")),
                            frenteUrl = o.optString("frenteUrl").takeIf { it.isNotBlank() },
                            reversoUrl = o.optString("reversoUrl").takeIf { it.isNotBlank() },
                            metodo = VerificationMethod.fromDb(o.optString("metodo")),
                            qrToken = o.optString("qrToken").takeIf { it.isNotBlank() },
                            qrExpiraEnMillis = o.optLong("qrExpiraEnMillis", 0L),
                            estado = VerificationStatus.fromDb(o.optString("estado")),
                            creadoEn = o.optString("creadoEn").ifBlank { "Hoy" }
                        )
                    )
                }
            }
            if (restored.isNotEmpty()) _verifications.value = restored
        }

        root.optJSONArray("requests")?.let { arr ->
            val restored = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val base = o.optInt("precioBaseCop", 30000)
                    add(
                        ServiceRequest(
                            id = o.optString("id"),
                            clienteId = o.optString("clienteId"),
                            clienteNombre = o.optString("clienteNombre"),
                            clienteTelefono = o.optString("clienteTelefono"),
                            cuidadorId = o.optString("cuidadorId"),
                            cuidadorNombre = o.optString("cuidadorNombre"),
                            cuidadorTelefono = o.optString("cuidadorTelefono"),
                            cuidadorZona = o.optString("cuidadorZona"),
                            servicio = o.optString("servicio"),
                            mascotaResumen = o.optString("mascotaResumen"),
                            mascotaNombre = o.optString("mascotaNombre"),
                            mascotaTipo = o.optString("mascotaTipo"),
                            mascotaRaza = o.optString("mascotaRaza"),
                            mascotaEdad = o.optString("mascotaEdad"),
                            fecha = o.optString("fecha"),
                            hora = o.optString("hora"),
                            mensaje = o.optString("mensaje"),
                            estado = RequestStatus.fromDb(o.optString("estado")),
                            flujoEstado = BookingFlowStatus.fromDb(o.optString("flujoEstado")),
                            precioBaseCop = base,
                            tarifaClienteCop = 0,
                            comisionCuidadorCop = o.optInt("comisionCuidadorCop", FeeCalculator.caregiverCommission(base)),
                            totalPagadoCop = o.optInt("totalPagadoCop", base),
                            metodoPago = PaymentMethod.fromDb(o.optString("metodoPago")),
                            canalPago = runCatching { PaymentChannelMode.valueOf(o.optString("canalPago")) }
                                .getOrDefault(PaymentChannelMode.QR),
                            comprobanteCodigo = o.optString("comprobanteCodigo"),
                            comprobanteReferencia = o.optString("comprobanteReferencia"),
                            comprobanteFotoUri = o.optString("comprobanteFotoUri").takeIf { it.isNotBlank() },
                            pagoProtegidoLiberado = o.optBoolean("pagoProtegidoLiberado", false),
                            caregiverFinishedAt = o.optString("caregiverFinishedAt").takeIf { it.isNotBlank() },
                            clientConfirmedAt = o.optString("clientConfirmedAt").takeIf { it.isNotBlank() },
                            creadoEn = o.optString("creadoEn").ifBlank { "Hoy" }
                        )
                    )
                }
            }
            if (restored.isNotEmpty()) _requests.value = restored
        }

        root.optJSONArray("stores")?.let { arr ->
            val defaultsById = DemoData.initialStores.associateBy { it.id }
            val restored = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    val def = defaultsById[id]
                    val cat = StoreCategory.fromDb(o.optString("categoria"))
                    val vende = buildList {
                        val vArr = o.optJSONArray("vende")
                        if (vArr != null) for (j in 0 until vArr.length()) add(vArr.optString(j))
                    }
                    val noVende = buildList {
                        val nvArr = o.optJSONArray("noVende")
                        if (nvArr != null) for (j in 0 until nvArr.length()) add(nvArr.optString(j))
                    }
                    val prods = buildList {
                        val pArr = o.optJSONArray("products")
                        if (pArr != null) {
                            for (j in 0 until pArr.length()) {
                                val p = pArr.optJSONObject(j) ?: continue
                                val fb = p.optInt("fallbackRes", 0).takeIf { it != 0 }
                                add(
                                    StoreProduct(
                                        id = p.optString("id"),
                                        storeId = id,
                                        nombre = p.optString("nombre"),
                                        presentacion = p.optString("presentacion"),
                                        precioCop = p.optInt("precioCop", 0),
                                        fotoUrl = p.optString("fotoUrl").takeIf { it.isNotBlank() },
                                        fallbackRes = fb,
                                        descripcion = p.optString("descripcion"),
                                        activo = p.optBoolean("activo", true),
                                        orden = p.optInt("orden", j)
                                    )
                                )
                            }
                        }
                    }
                    add(
                        AlliedStore(
                            id = id,
                            ownerId = o.optString("ownerId"),
                            nombre = o.optString("nombre"),
                            correo = o.optString("correo"),
                            telefono = o.optString("telefono"),
                            zona = o.optString("zona"),
                            sector = o.optString("sector"),
                            direccion = o.optString("direccion"),
                            categoria = cat,
                            descripcion = o.optString("descripcion"),
                            fotoUrl = o.optString("fotoUrl").takeIf { it.isNotBlank() },
                            fotoRes = def?.fotoRes ?: storeFallbackImage(cat),
                            horario = o.optString("horario"),
                            vende = vende,
                            noVende = noVende,
                            haceDomicilios = o.optBoolean("haceDomicilios", false),
                            soloRecogida = o.optBoolean("soloRecogida", true),
                            plan = StorePlan.fromDb(o.optString("plan")),
                            estado = StoreStatus.fromDb(o.optString("estado")),
                            contractAcceptedAt = o.optString("contractAcceptedAt").takeIf { it.isNotBlank() },
                            esEjemplo = o.optBoolean("esEjemplo", false),
                            latitud = o.optDouble("latitud", 6.2442),
                            longitud = o.optDouble("longitud", -75.5812),
                            products = prods
                        )
                    )
                }
            }
            if (restored.isNotEmpty()) _stores.value = restored
        }
    }

    private suspend fun fetchSupabaseProfile(userId: String): Profile? {
        val profileRows = supabaseClient.fetchRows("profiles", "id=eq.$userId&select=*").getOrNull()
        if (profileRows == null || profileRows.length() == 0) return null
        val obj = profileRows.getJSONObject(0)
        val email = obj.optString("correo").lowercase()
        val dbRole = if (email == CUIDO_ADMIN_EMAIL) UserRole.ADMIN else UserRole.fromDb(obj.optString("rol"))
        val rolesSet = buildSet {
            add(dbRole)
            if (dbRole == UserRole.CUIDADOR) add(UserRole.CLIENTE)
            if (email == CUIDO_ADMIN_EMAIL) add(UserRole.ADMIN)
        }
        return Profile(
            id = obj.optString("id"),
            nombre = obj.optString("nombre"),
            correo = email,
            telefono = obj.optString("celular").ifBlank { obj.optString("whatsapp") },
            rol = dbRole,
            roles = rolesSet,
            fotoUrl = obj.optString("foto_url").takeIf { it.isNotBlank() },
            zona = obj.optString("zona").ifBlank { "Medellín" },
            contractAcceptedAt = obj.optString("contract_accepted_at").takeIf { it.isNotBlank() },
            contractVersion = obj.optString("contract_version").ifBlank { CUIDO_CONTRACT_VERSION },
            dataAuthAcceptedAt = obj.optString("data_auth_accepted_at").takeIf { it.isNotBlank() },
            dataAuthVersion = obj.optString("data_auth_version").takeIf { it.isNotBlank() },
            dataAuthRole = obj.optString("data_auth_role").takeIf { it.isNotBlank() },
            dataAuthPlatform = obj.optString("data_auth_platform").takeIf { it.isNotBlank() }
        )
    }

    private suspend fun loadRoleRelatedDataFromSupabase(profile: Profile) {
        val petRows = supabaseClient.fetchRows("pets", "profile_id=eq.${profile.id}&select=*").getOrNull()
        if (petRows != null && petRows.length() > 0) {
            val p = petRows.getJSONObject(0)
            val pet = Pet(
                id = p.optString("id"),
                profileId = profile.id,
                nombre = p.optString("nombre"),
                tipo = PetType.entries.find { it.label.equals(p.optString("tipo"), true) } ?: PetType.PERRO,
                raza = p.optString("raza"),
                edad = p.optString("edad"),
                cuidadosEspeciales = p.optString("cuidados_especiales"),
                fotoUrl = p.optString("foto_url").takeIf { it.isNotBlank() }
            )
            localPets[profile.id] = pet
            _currentPet.value = pet
        }
    }

    suspend fun signIn(
        email: String,
        password: String,
        keepSignedIn: Boolean = true
    ): Result<Profile> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.length < 4) {
            return Result.failure(IllegalArgumentException("Ingresa tu correo y tu contraseña."))
        }
        if (isSupabaseConnected) {
            val authRes = supabaseClient.signIn(cleanEmail, password)
            if (authRes.isFailure) return Result.failure(authRes.exceptionOrNull()!!)
            val tokens = authRes.getOrThrow()
            var profile = fetchSupabaseProfile(tokens.userId)
            if (profile == null) {
                profile = completePendingRegistrationIfAny(tokens.userId, cleanEmail)
            }
            if (profile == null) {
                val role = if (cleanEmail == CUIDO_ADMIN_EMAIL) UserRole.ADMIN else UserRole.CLIENTE
                val fallbackName = cleanEmail.substringBefore("@").ifBlank { "Usuario Cuido" }
                supabaseClient.upsertRow(
                    "profiles",
                    JSONObject().apply {
                        put("id", tokens.userId)
                        put("nombre", fallbackName)
                        put("correo", cleanEmail)
                        put("celular", "")
                        put("whatsapp", "")
                        put("rol", role.dbValue)
                        put("foto_url", "")
                        put("zona", "Medellín")
                    },
                    "id"
                )
                profile = Profile(
                    id = tokens.userId,
                    nombre = fallbackName,
                    correo = cleanEmail,
                    telefono = "",
                    rol = role,
                    roles = if (role == UserRole.ADMIN) setOf(UserRole.ADMIN, UserRole.CLIENTE) else setOf(role)
                )
            }
            localAccounts[cleanEmail] = password to profile
            // Persistir ANTES de emitir a UI para que nunca se pierda al cerrar la app enseguida
            preferences?.saveSession(
                keepSignedIn = true,
                email = cleanEmail,
                userId = profile.id,
                accessToken = tokens.accessToken,
                refreshToken = tokens.refreshToken,
                activeRoleDb = profile.rol.dbValue,
                cachedProfileJson = profileToJson(profile),
                cachedPetJson = _currentPet.value?.let(::petToJson)
            )
            _currentUser.value = profile
            loadUserSettingsFor(profile.id)
            loadRoleRelatedDataFromSupabase(profile)
            preferences?.updateCachedProfileAndPet(
                profileToJson(profile),
                _currentPet.value?.let(::petToJson)
            )
            persistSnapshot()
            runCatching { refreshPublicDataFromSupabase() }
            return Result.success(profile)
        }

        val found = localAccounts[cleanEmail]
        if (found != null) {
            val (storedPass, profile) = found
            if (storedPass == password) {
                val resolved = if (cleanEmail == CUIDO_ADMIN_EMAIL) {
                    profile.copy(rol = UserRole.ADMIN, roles = profile.roles + UserRole.ADMIN)
                } else profile
                val pet = localPets[resolved.id]
                preferences?.saveSession(
                    keepSignedIn = true,
                    email = cleanEmail,
                    userId = resolved.id,
                    accessToken = null,
                    refreshToken = null,
                    activeRoleDb = resolved.rol.dbValue,
                    cachedProfileJson = profileToJson(resolved),
                    cachedPetJson = pet?.let(::petToJson)
                )
                _currentUser.value = resolved
                _currentPet.value = pet
                loadUserSettingsFor(resolved.id)
                persistSnapshot()
                return Result.success(resolved)
            }
            return Result.failure(IllegalArgumentException("Contraseña incorrecta."))
        }

        return Result.failure(IllegalArgumentException("No existe una cuenta registrada con ese correo."))
    }

    suspend fun switchActiveRole(newRole: UserRole) {
        val user = _currentUser.value ?: return
        if (newRole !in user.roles && !user.isAdmin) return
        val updated = user.copy(rol = newRole)
        _currentUser.value = updated
        localAccounts[user.correo.lowercase()]?.let { (pass, _) ->
            localAccounts[user.correo.lowercase()] = pass to updated
        }
        preferences?.updateActiveRole(newRole.dbValue, profileToJson(updated))
        persistSnapshot()
    }

    suspend fun sendPasswordRecovery(email: String): Result<String> {
        val clean = email.trim().lowercase()
        if (!clean.contains("@")) {
            return Result.failure(IllegalArgumentException("Ingresa un correo electrónico válido."))
        }
        if (isSupabaseConnected) {
            return supabaseClient.sendPasswordRecoveryEmail(clean).map {
                "Enviamos un código de recuperación a $clean."
            }
        }
        if (!localAccounts.containsKey(clean)) {
            return Result.failure(IllegalArgumentException("No existe una cuenta registrada con $clean."))
        }
        val code = (100000..999999).random().toString()
        pendingRecoveryCodes[clean] = code
        return Result.success("Código enviado a $clean (demo: $code).")
    }

    suspend fun resetPasswordWithCode(email: String, code: String, newPassword: String): Result<Unit> {
        val clean = email.trim().lowercase()
        if (isSupabaseConnected) {
            return supabaseClient.verifyRecoveryOtpAndResetPassword(clean, code, newPassword)
        }
        val expected = pendingRecoveryCodes[clean]
        if (expected == null || expected != code.trim()) {
            return Result.failure(IllegalArgumentException("Código de verificación inválido o vencido."))
        }
        val entry = localAccounts[clean] ?: return Result.failure(IllegalArgumentException("Cuenta no encontrada."))
        localAccounts[clean] = newPassword to entry.second
        pendingRecoveryCodes.remove(clean)
        persistSnapshot()
        return Result.success(Unit)
    }

    private suspend fun uploadLocalImageIfNeeded(
        localPath: String?,
        bucket: String,
        objectPath: String,
        isPublic: Boolean = true
    ): String? {
        if (localPath.isNullOrBlank()) return null
        if (!isSupabaseConnected || !supabaseClient.hasSession) return localPath
        if (localPath.startsWith("http")) return localPath
        val bytes = ImageCompressor.compressFileToBytes(localPath) ?: return localPath
        return supabaseClient.uploadStorageObject(bucket, objectPath, bytes, "image/webp", isPublic)
            .getOrElse { localPath }
    }

    suspend fun registerCaregiver(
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
        dataAuthAccepted: Boolean = false
    ): Result<Profile> {
        if (!contractAccepted) {
            return Result.failure(IllegalStateException("Debes leer y aceptar el contrato de Cuido para crear tu cuenta."))
        }
        if (!dataAuthAccepted) {
            return Result.failure(IllegalStateException("Para crear tu cuenta debes autorizar el tratamiento de tus datos personales."))
        }
        val cleanEmail = correo.trim().lowercase()
        if (!isSupabaseConnected && localAccounts.containsKey(cleanEmail)) {
            return Result.failure(EmailAlreadyRegisteredException(cleanEmail))
        }

        var userId = "cg-user-${UUID.randomUUID().toString().take(8)}"
        var caregiverRowId = "cg-${UUID.randomUUID().toString().take(8)}"
        val (baseLat, baseLng) = ValleAburraCoordinates.forZone(zona)
        val finalLat = baseLat + ((nombre.hashCode() % 11) - 5) * 0.0007
        val finalLng = baseLng + ((cleanEmail.hashCode() % 11) - 5) * 0.0007
        val acceptedAt = nowIso()

        val servicesFinal = servicesInput.mapIndexed { idx, s ->
            s.copy(
                id = s.id.ifBlank { "srv-${UUID.randomUUID().toString().take(8)}-$idx" },
                caregiverId = caregiverRowId
            )
        }
        val preciosMap = servicesFinal.associate {
            "${it.tipo.label} · ${it.zona} (${it.unidad.label})" to it.precioCop
        }

        var finalProfilePhoto = fotoPerfilUri
        var finalBanners = bannerUris

        if (isSupabaseConnected) {
            val metadata = JSONObject().apply {
                put("nombre", nombre.trim())
                put("rol", UserRole.CUIDADOR.dbValue)
                put("telefono", telefono.trim())
                put("zona", zona)
            }
            val authRes = supabaseClient.signUp(cleanEmail, password, metadata)
            if (authRes.isFailure) {
                val err = authRes.exceptionOrNull()!!
                if (err.message == "EMAIL_ALREADY_REGISTERED") {
                    return Result.failure(EmailAlreadyRegisteredException(cleanEmail))
                }
                return Result.failure(err)
            }
            val tokens = authRes.getOrThrow()
            userId = ensureSessionAfterSignUp(cleanEmail, password, tokens.userId.ifBlank { userId })
            if (!supabaseClient.hasSession) {
                val pending = JSONObject().apply {
                    put("role", UserRole.CUIDADOR.dbValue)
                    put("nombre", nombre.trim())
                    put("correo", cleanEmail)
                    put("telefono", telefono.trim())
                    put("categoria", categoria.dbValue)
                    put("anosExperiencia", anosExperiencia)
                    put("experiencia", experiencia.trim())
                    put("zona", zona)
                    put("latitud", finalLat)
                    put("longitud", finalLng)
                    put("fotoPerfilUri", fotoPerfilUri ?: "")
                    put("bannerUris", JSONArray(bannerUris))
                    put("acceptedAt", acceptedAt)
                    put("services", JSONArray(servicesFinal.map { srv ->
                        JSONObject().apply {
                            put("tipo", srv.tipo.name)
                            put("zona", srv.zona)
                            put("precioCop", srv.precioCop)
                            put("unidad", srv.unidad.name)
                            put("experiencia", srv.experiencia)
                        }
                    }))
                }
                preferences?.savePendingRegistration(cleanEmail, pending.toString())
            } else {
                val persisted = persistCaregiverToSupabase(
                    userId = userId,
                    nombre = nombre.trim(),
                    cleanEmail = cleanEmail,
                    telefono = telefono.trim(),
                    categoria = categoria,
                    anosExperiencia = anosExperiencia,
                    experiencia = experiencia.trim(),
                    zona = zona,
                    finalLat = finalLat,
                    finalLng = finalLng,
                    acceptedAt = acceptedAt,
                    servicesFinal = servicesFinal,
                    fotoPerfilUri = fotoPerfilUri,
                    bannerUris = bannerUris
                )
                if (persisted.isFailure) return Result.failure(persisted.exceptionOrNull()!!)
                val (remoteRowId, avatarUrl, bannersList) = persisted.getOrThrow()
                caregiverRowId = remoteRowId
                finalProfilePhoto = avatarUrl
                finalBanners = bannersList
            }
        }

        val profile = Profile(
            id = userId,
            nombre = nombre.trim(),
            correo = cleanEmail,
            telefono = telefono.trim(),
            rol = UserRole.CUIDADOR,
            roles = setOf(UserRole.CUIDADOR, UserRole.CLIENTE),
            fotoUrl = finalProfilePhoto,
            zona = zona,
            contractAcceptedAt = acceptedAt,
            contractVersion = CUIDO_CONTRACT_VERSION,
            dataAuthAcceptedAt = acceptedAt,
            dataAuthVersion = CUIDO_DATA_AUTH_VERSION,
            dataAuthRole = UserRole.CUIDADOR.dbValue,
            dataAuthPlatform = "app"
        )

        val fallbackRes = fallbackCaregiverDrawable(categoria)
        val newCaregiver = Caregiver(
            id = caregiverRowId,
            profileId = userId,
            nombre = nombre.trim(),
            telefono = telefono.trim(),
            categoria = categoria,
            especialidad = "${categoria.label} en $zona",
            anosExperiencia = anosExperiencia,
            experiencia = experiencia.trim(),
            zona = zona,
            servicios = servicesFinal.map { it.tipo.label }.distinct(),
            preciosCop = preciosMap,
            servicesList = servicesFinal.map { it.copy(caregiverId = caregiverRowId) },
            activo = true,
            verified = false,
            calificacionPromedio = 5.0,
            fotoPrincipalRes = fallbackRes,
            galeriaRes = listOf(fallbackRes, R.drawable.img_slide_juntos),
            bannerUris = finalBanners,
            fotoLocalUri = finalProfilePhoto,
            esEjemplo = false,
            latitud = finalLat,
            longitud = finalLng,
            ubicacionExacta = "Sector $zona · Valle de Aburrá"
        )

        localAccounts[cleanEmail] = password to profile
        _caregivers.update { listOf(newCaregiver) + it }
        preferences?.saveSession(
            keepSignedIn = true,
            email = cleanEmail,
            userId = userId,
            accessToken = supabaseClient.accessToken,
            refreshToken = supabaseClient.refreshToken,
            activeRoleDb = UserRole.CUIDADOR.dbValue,
            cachedProfileJson = profileToJson(profile)
        )
        _currentUser.value = profile
        _currentPet.value = null
        persistSnapshot()
        return Result.success(profile)
    }

    suspend fun registerClient(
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
        dataAuthAccepted: Boolean = false
    ): Result<Profile> {
        if (!contractAccepted) {
            return Result.failure(IllegalStateException("Debes leer y aceptar el contrato de Cuido para crear tu cuenta."))
        }
        if (!dataAuthAccepted) {
            return Result.failure(IllegalStateException("Para crear tu cuenta debes autorizar el tratamiento de tus datos personales."))
        }
        val cleanEmail = correo.trim().lowercase()
        if (!isSupabaseConnected && localAccounts.containsKey(cleanEmail)) {
            return Result.failure(EmailAlreadyRegisteredException(cleanEmail))
        }

        var userId = "cl-user-${UUID.randomUUID().toString().take(8)}"
        val acceptedAt = nowIso()
        var finalClientPhoto = clientFotoUri
        var finalPetPhoto = petFotoUri

        if (isSupabaseConnected) {
            val metadata = JSONObject().apply {
                put("nombre", nombre.trim())
                put("rol", UserRole.CLIENTE.dbValue)
                put("telefono", telefono.trim())
            }
            val authRes = supabaseClient.signUp(cleanEmail, password, metadata)
            if (authRes.isFailure) {
                val err = authRes.exceptionOrNull()!!
                if (err.message == "EMAIL_ALREADY_REGISTERED") {
                    return Result.failure(EmailAlreadyRegisteredException(cleanEmail))
                }
                return Result.failure(err)
            }
            val tokens = authRes.getOrThrow()
            userId = ensureSessionAfterSignUp(cleanEmail, password, tokens.userId.ifBlank { userId })
            if (!supabaseClient.hasSession) {
                val pending = JSONObject().apply {
                    put("role", UserRole.CLIENTE.dbValue)
                    put("nombre", nombre.trim())
                    put("correo", cleanEmail)
                    put("telefono", telefono.trim())
                    put("clientFotoUri", clientFotoUri ?: "")
                    put("petNombre", petNombre.trim())
                    put("petTipo", petTipo.name)
                    put("petRaza", petRaza.trim())
                    put("petEdad", petEdad.trim())
                    put("petFotoUri", petFotoUri ?: "")
                    put("acceptedAt", acceptedAt)
                }
                preferences?.savePendingRegistration(cleanEmail, pending.toString())
            } else {
                val persisted = persistClientToSupabase(
                    userId = userId,
                    nombre = nombre.trim(),
                    cleanEmail = cleanEmail,
                    telefono = telefono.trim(),
                    clientFotoUri = clientFotoUri,
                    petNombre = petNombre.trim(),
                    petTipo = petTipo,
                    petRaza = petRaza.trim(),
                    petEdad = petEdad.trim(),
                    petFotoUri = petFotoUri,
                    acceptedAt = acceptedAt
                )
                if (persisted.isFailure) return Result.failure(persisted.exceptionOrNull()!!)
                val (cUrl, pUrl) = persisted.getOrThrow()
                finalClientPhoto = cUrl
                finalPetPhoto = pUrl
            }
        }

        val profile = Profile(
            id = userId,
            nombre = nombre.trim(),
            correo = cleanEmail,
            telefono = telefono.trim(),
            rol = UserRole.CLIENTE,
            roles = setOf(UserRole.CLIENTE),
            fotoUrl = finalClientPhoto,
            contractAcceptedAt = acceptedAt,
            contractVersion = CUIDO_CONTRACT_VERSION,
            dataAuthAcceptedAt = acceptedAt,
            dataAuthVersion = CUIDO_DATA_AUTH_VERSION,
            dataAuthRole = UserRole.CLIENTE.dbValue,
            dataAuthPlatform = "app"
        )
        val pet = Pet(
            id = "pet-${UUID.randomUUID().toString().take(8)}",
            profileId = userId,
            nombre = petNombre.trim(),
            tipo = petTipo,
            raza = petRaza.trim(),
            edad = petEdad.trim(),
            fotoUrl = finalPetPhoto
        )

        localAccounts[cleanEmail] = password to profile
        localPets[userId] = pet
        _allClients.update { list -> listOf(profile) + list.filterNot { it.id == profile.id } }
        preferences?.saveSession(
            keepSignedIn = true,
            email = cleanEmail,
            userId = userId,
            accessToken = supabaseClient.accessToken,
            refreshToken = supabaseClient.refreshToken,
            activeRoleDb = UserRole.CLIENTE.dbValue,
            cachedProfileJson = profileToJson(profile),
            cachedPetJson = petToJson(pet)
        )
        _currentUser.value = profile
        _currentPet.value = pet
        persistSnapshot()
        return Result.success(profile)
    }

    suspend fun signOut() {
        supabaseClient.signOut()
        preferences?.clearSession()
        _currentUser.value = null
        _currentPet.value = null
    }

    suspend fun deleteCurrentAccount(): Result<Unit> {
        val user = _currentUser.value ?: return Result.success(Unit)
        if (isSupabaseConnected && supabaseClient.hasSession) {
            val remoteResult = supabaseClient.deleteOwnAccount()
            if (remoteResult.isFailure) {
                return remoteResult
            }
        } else {
            supabaseClient.signOut()
        }

        localAccounts.remove(user.correo.lowercase())
        localPets.remove(user.id)
        _allClients.update { list -> list.filterNot { it.id == user.id } }

        val ownCaregiverIds = _caregivers.value
            .filter { it.profileId == user.id }
            .map { it.id }
            .toSet()

        _caregivers.update { list -> list.filterNot { it.profileId == user.id } }
        _verifications.update { list -> list.filterNot { it.caregiverId in ownCaregiverIds } }
        _stores.update { list -> list.filterNot { it.ownerId == user.id } }
        _favorites.update { list ->
            list.filterNot { it.clienteId == user.id || it.cuidadorId in ownCaregiverIds }
        }
        _requests.update { list ->
            list.filterNot { it.clienteId == user.id || it.cuidadorId in ownCaregiverIds }
        }
        _reviews.update { list ->
            list.filterNot { it.clienteId == user.id || it.cuidadorId in ownCaregiverIds }
        }
        _communityPosts.update { list -> list.filterNot { it.authorId == user.id } }
        _chatMessages.update { list -> list.filterNot { it.senderId == user.id } }

        user.fotoUrl?.takeIf { it.startsWith("/") }?.let { runCatching { File(it).delete() } }
        preferences?.clearSession()
        _currentUser.value = null
        _currentPet.value = null
        persistSnapshot()
        return Result.success(Unit)
    }

    suspend fun deleteCaregiverProfileById(caregiverId: String): Result<Unit> {
        val user = _currentUser.value ?: return Result.failure(IllegalStateException("Inicia sesión primero."))
        val target = _caregivers.value.find { it.id == caregiverId }
            ?: return Result.failure(IllegalArgumentException("Perfil no encontrado."))
        if (target.profileId != user.id && !user.isAdmin) {
            return Result.failure(IllegalStateException("Solo el dueño puede eliminar este perfil."))
        }
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.deleteRow("caregivers", "id=eq.$caregiverId")
        }
        _caregivers.update { list -> list.filterNot { it.id == caregiverId } }
        _verifications.update { list -> list.filterNot { it.caregiverId == caregiverId } }
        persistSnapshot()
        return Result.success(Unit)
    }

    suspend fun toggleFavorite(caregiverId: String) {
        val user = _currentUser.value ?: return
        val existing = _favorites.value.find { it.cuidadorId == caregiverId && it.clienteId == user.id }
        if (existing != null) {
            if (isSupabaseConnected && supabaseClient.hasSession) {
                supabaseClient.deleteRow("favorites", "cliente_id=eq.${user.id}&cuidador_id=eq.$caregiverId")
            }
            _favorites.update { list -> list.filterNot { it.id == existing.id } }
        } else {
            if (isSupabaseConnected && supabaseClient.hasSession) {
                supabaseClient.insertRow(
                    "favorites",
                    JSONObject().apply {
                        put("cliente_id", user.id)
                        put("cuidador_id", caregiverId)
                    }
                )
            }
            val newFav = Favorite(
                id = "fav-${UUID.randomUUID().toString().take(8)}",
                clienteId = user.id,
                clienteNombre = user.nombre,
                cuidadorId = caregiverId
            )
            _favorites.update { it + newFav }
        }
    }

    fun hasUnlockedCaregiverChat(caregiverId: String): Boolean {
        val user = _currentUser.value ?: return false
        if (user.isAdmin) return true
        val targetCg = _caregivers.value.find { it.id == caregiverId }
        if (targetCg?.profileId == user.id) return true
        return _requests.value.any { req ->
            req.cuidadorId == caregiverId &&
                req.clienteId == user.id &&
                req.estado != RequestStatus.RECHAZADA &&
                req.estado != RequestStatus.CANCELADA &&
                req.flujoEstado != BookingFlowStatus.RECHAZADA &&
                req.flujoEstado != BookingFlowStatus.CANCELADA
        }
    }

    suspend fun createServiceRequest(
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
        contratoLeyKiara: Boolean
    ): Result<ServiceRequest> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Debes iniciar sesión para reservar."))
        val comisionCuido = FeeCalculator.caregiverCommission(precioBaseCop)
        val total = FeeCalculator.totalClientPays(precioBaseCop)
        val folio = "CUIDO-${(100000..999999).random()}"
        val requestId = "req-${UUID.randomUUID().toString().take(8)}"

        val finalProofUri = uploadLocalImageIfNeeded(
            comprobanteFotoUri,
            "comprobantes",
            "${user.id}/$requestId.webp",
            isPublic = false
        )

        val request = ServiceRequest(
            id = requestId,
            clienteId = user.id,
            clienteNombre = user.nombre,
            clienteTelefono = user.telefono,
            cuidadorId = caregiver.id,
            cuidadorNombre = caregiver.nombre,
            cuidadorTelefono = caregiver.telefono,
            cuidadorZona = caregiver.zona,
            servicio = servicio,
            mascotaResumen = "$mascotaNombre · $mascotaTipo · $mascotaRaza · $mascotaEdad",
            mascotaNombre = mascotaNombre,
            mascotaTipo = mascotaTipo,
            mascotaRaza = mascotaRaza,
            mascotaEdad = mascotaEdad,
            fecha = fecha,
            hora = hora,
            mensaje = mensaje,
            estado = RequestStatus.PENDIENTE,
            flujoEstado = BookingFlowStatus.PAGADO_POR_VERIFICAR,
            precioBaseCop = precioBaseCop,
            tarifaClienteCop = 0,
            comisionCuidadorCop = comisionCuido,
            totalPagadoCop = total,
            metodoPago = metodoPago,
            canalPago = canalPago,
            comprobanteCodigo = folio,
            comprobanteReferencia = comprobanteReferencia.trim().ifBlank { folio },
            comprobanteFotoUri = finalProofUri,
            pagoProtegidoLiberado = false,
            certificadoSaludAceptado = certificadoSalud,
            contratoLeyKiaraAceptado = contratoLeyKiara,
            creadoEn = todayDisplay()
        )

        var finalRequest = request
        if (isSupabaseConnected && supabaseClient.hasSession && !caregiver.esEjemplo) {
            val reqJson = JSONObject().apply {
                put("cliente_id", user.id)
                put("cuidador_id", caregiver.id)
                put("servicio", servicio)
                put(
                    "mascota",
                    JSONObject().apply {
                        put("nombre", mascotaNombre)
                        put("tipo", mascotaTipo)
                        put("raza", mascotaRaza)
                        put("edad", mascotaEdad)
                    }
                )
                put("fecha", SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
                put("hora", "09:00:00")
                put("mensaje", mensaje)
                put("estado", RequestStatus.PENDIENTE.dbValue)
                put("flujo_estado", BookingFlowStatus.PAGADO_POR_VERIFICAR.dbValue)
            }
            val inserted = supabaseClient.insertRow("service_requests", reqJson).getOrNull()
            val remoteId = inserted?.optJSONObject(0)?.optString("id")
            if (!remoteId.isNullOrBlank()) {
                finalRequest = request.copy(id = remoteId)
                supabaseClient.insertRow(
                    "payments",
                    JSONObject().apply {
                        put("solicitud_id", remoteId)
                        put("cliente_id", user.id)
                        put("cuidador_id", caregiver.id)
                        put("metodo", metodoPago.dbValue)
                        put("monto_cop", total)
                        put("total_cop", total)
                        put("tarifa_cliente_cop", 0)
                        put("commission_percent", 12)
                        put("comision_cuidador_cop", comisionCuido)
                        put("commission_cop", comisionCuido)
                        put("caregiver_payout_cop", total - comisionCuido)
                        put("comprobante_url", finalProofUri ?: comprobanteReferencia.trim())
                        put("folio", folio)
                        put("estado", "pendiente_verificacion")
                    }
                )
            }
        }

        _requests.update { listOf(finalRequest) + it }

        val threadKey = buildChatThreadKey(user.id, caregiver.id)
        val systemMsg = ChatMessage(
            id = "msg-${UUID.randomUUID().toString().take(8)}",
            threadKey = threadKey,
            senderId = "system",
            senderName = "Cuido",
            senderRole = UserRole.CUIDADOR,
            text = "Solicitud enviada · $servicio para $mascotaNombre ($fecha · $hora) · Pago ${metodoPago.label} (${canalPago.label}) · Folio #$folio",
            timestamp = "Ahora",
            isSystemNotice = true
        )
        val newMessages = buildList {
            add(systemMsg)
            if (mensaje.isNotBlank()) {
                add(
                    ChatMessage(
                        id = "msg-${UUID.randomUUID().toString().take(8)}",
                        threadKey = threadKey,
                        senderId = user.id,
                        senderName = user.nombre,
                        senderRole = user.rol,
                        text = mensaje.trim(),
                        timestamp = "Ahora"
                    )
                )
            }
        }
        _chatMessages.update { it + newMessages }
        persistSnapshot()
        return Result.success(finalRequest)
    }

    suspend fun updateRequestStatus(requestId: String, newStatus: RequestStatus) {
        val nextFlow = when (newStatus) {
            RequestStatus.PENDIENTE -> BookingFlowStatus.PAGADO_POR_VERIFICAR
            RequestStatus.ACEPTADA -> BookingFlowStatus.SERVICIO_EN_CURSO
            RequestStatus.RECHAZADA -> BookingFlowStatus.RECHAZADA
            RequestStatus.CANCELADA -> BookingFlowStatus.CANCELADA
            RequestStatus.COMPLETADA -> BookingFlowStatus.SERVICIO_HECHO_CONFIRMADO
        }
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "service_requests",
                "id=eq.$requestId",
                JSONObject().apply {
                    put("estado", newStatus.dbValue)
                    put("flujo_estado", nextFlow.dbValue)
                }
            )
        }
        val target = _requests.value.find { it.id == requestId }
        _requests.update { list ->
            list.map { req ->
                if (req.id == requestId) {
                    req.copy(estado = newStatus, flujoEstado = nextFlow)
                } else req
            }
        }
        if (target != null) {
            val noticeText = when (newStatus) {
                RequestStatus.ACEPTADA ->
                    "Cita confirmada para ${target.fecha}. Ya pueden coordinar detalles por Chat Cuido."
                RequestStatus.RECHAZADA ->
                    "Solicitud rechazada · El pago protegido será devuelto al cliente."
                RequestStatus.CANCELADA -> "Solicitud cancelada."
                RequestStatus.COMPLETADA -> "Servicio marcado como finalizado."
                RequestStatus.PENDIENTE -> null
            }
            if (noticeText != null) {
                appendSystemChatMessage(buildChatThreadKey(target.clienteId, target.cuidadorId), noticeText)
            }
        }
        persistSnapshot()
    }

    suspend fun adminVerifyPayment(requestId: String): Result<Unit> {
        val admin = _currentUser.value
        if (admin == null || !admin.isAdmin) {
            return Result.failure(IllegalStateException("Solo el administrador puede verificar comprobantes."))
        }
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "payments",
                "solicitud_id=eq.$requestId",
                JSONObject().apply { put("estado", "verificado") }
            )
            supabaseClient.updateRow(
                "service_requests",
                "id=eq.$requestId",
                JSONObject().apply {
                    put("flujo_estado", BookingFlowStatus.PAGO_VERIFICADO.dbValue)
                    put("estado", RequestStatus.ACEPTADA.dbValue)
                }
            )
        }
        _requests.update { list ->
            list.map { req ->
                if (req.id == requestId) {
                    req.copy(
                        estado = RequestStatus.ACEPTADA,
                        flujoEstado = BookingFlowStatus.PAGO_VERIFICADO
                    )
                } else req
            }
        }
        _requests.value.find { it.id == requestId }?.let { req ->
            appendSystemChatMessage(
                buildChatThreadKey(req.clienteId, req.cuidadorId),
                "Pago verificado por Cuido (#${req.comprobanteCodigo}). ¡El servicio puede iniciar!"
            )
        }
        persistSnapshot()
        return Result.success(Unit)
    }

    suspend fun caregiverMarkServiceFinished(requestId: String): Result<Unit> {
        val ts = "${todayDisplay()} · ${nowTimeDisplay()}"
        val target = _requests.value.find { it.id == requestId }
            ?: return Result.failure(IllegalArgumentException("Solicitud no encontrada."))
        val bothDone = !target.clientConfirmedAt.isNullOrBlank()
        val nextFlow = if (bothDone) BookingFlowStatus.SERVICIO_HECHO_CONFIRMADO else BookingFlowStatus.SERVICIO_EN_CURSO
        val nextStatus = if (bothDone) RequestStatus.COMPLETADA else RequestStatus.ACEPTADA

        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "service_requests",
                "id=eq.$requestId",
                JSONObject().apply {
                    put("caregiver_finished_at", nowIso())
                    put("flujo_estado", nextFlow.dbValue)
                    put("estado", nextStatus.dbValue)
                }
            )
        }
        _requests.update { list ->
            list.map { req ->
                if (req.id == requestId) {
                    req.copy(
                        caregiverFinishedAt = ts,
                        flujoEstado = nextFlow,
                        estado = nextStatus
                    )
                } else req
            }
        }
        appendSystemChatMessage(
            buildChatThreadKey(target.clienteId, target.cuidadorId),
            "El cuidador marcó «Servicio terminado». Falta que el cliente confirme «Ya el servicio fue hecho»."
        )
        persistSnapshot()
        return Result.success(Unit)
    }

    suspend fun clientConfirmServiceDone(requestId: String): Result<Unit> {
        val ts = "${todayDisplay()} · ${nowTimeDisplay()}"
        val target = _requests.value.find { it.id == requestId }
            ?: return Result.failure(IllegalArgumentException("Solicitud no encontrada."))
        val bothDone = !target.caregiverFinishedAt.isNullOrBlank()
        val nextFlow = if (bothDone) BookingFlowStatus.SERVICIO_HECHO_CONFIRMADO else target.flujoEstado
        val nextStatus = if (bothDone) RequestStatus.COMPLETADA else target.estado

        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "service_requests",
                "id=eq.$requestId",
                JSONObject().apply {
                    put("client_confirmed_at", nowIso())
                    put("flujo_estado", nextFlow.dbValue)
                    put("estado", nextStatus.dbValue)
                }
            )
        }
        _requests.update { list ->
            list.map { req ->
                if (req.id == requestId) {
                    req.copy(
                        clientConfirmedAt = ts,
                        flujoEstado = nextFlow,
                        estado = nextStatus
                    )
                } else req
            }
        }
        appendSystemChatMessage(
            buildChatThreadKey(target.clienteId, target.cuidadorId),
            if (bothDone) {
                "Doble confirmación completa. Administración ya puede liberar el pago protegido."
            } else {
                "El cliente confirmó «Ya el servicio fue hecho». Esperando confirmación de término del cuidador."
            }
        )
        persistSnapshot()
        return Result.success(Unit)
    }

    suspend fun adminReleasePayment(requestId: String): Result<Unit> {
        val admin = _currentUser.value
        if (admin == null || !admin.isAdmin) {
            return Result.failure(IllegalStateException("Solo el administrador puede liberar pagos."))
        }
        val target = _requests.value.find { it.id == requestId }
            ?: return Result.failure(IllegalArgumentException("Solicitud no encontrada."))
        if (!target.hasDoubleConfirmation) {
            return Result.failure(
                IllegalStateException("No se puede liberar el dinero sin doble confirmación (cuidador terminó + cliente confirmó).")
            )
        }
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "payments",
                "solicitud_id=eq.$requestId",
                JSONObject().apply {
                    put("estado", "liberado")
                    put("liberado_en", nowIso())
                }
            )
            supabaseClient.updateRow(
                "service_requests",
                "id=eq.$requestId",
                JSONObject().apply {
                    put("estado", RequestStatus.COMPLETADA.dbValue)
                    put("flujo_estado", BookingFlowStatus.PAGO_LIBERADO.dbValue)
                }
            )
        }
        _requests.update { list ->
            list.map { req ->
                if (req.id == requestId) {
                    req.copy(
                        estado = RequestStatus.COMPLETADA,
                        flujoEstado = BookingFlowStatus.PAGO_LIBERADO,
                        pagoProtegidoLiberado = true
                    )
                } else req
            }
        }
        appendSystemChatMessage(
            buildChatThreadKey(target.clienteId, target.cuidadorId),
            "Pago liberado al cuidador (${target.metodoPago.label} · Neto ${target.netoCuidadorCop} COP · Comisión Cuido 12%)."
        )
        persistSnapshot()
        return Result.success(Unit)
    }

    private fun appendSystemChatMessage(threadKey: String, text: String) {
        _chatMessages.update {
            it + ChatMessage(
                id = "msg-${UUID.randomUUID().toString().take(8)}",
                threadKey = threadKey,
                senderId = "system",
                senderName = "Cuido",
                senderRole = UserRole.CUIDADOR,
                text = text,
                timestamp = "Ahora",
                isSystemNotice = true
            )
        }
    }

    private fun detectAntiBypassReason(text: String): String? {
        val clean = text.trim()
        if (clean.isBlank()) return null
        val lower = clean.lowercase()
        val phonePattern = Regex("(?:\\+?57[\\s.-]?)?(?:3\\d{2}|60\\d|6\\d{2})[\\s.-]?\\d{3}[\\s.-]?\\d{4}")
        val tenDigits = Regex("(?:^|\\D)\\d(?:[\\s.-]?\\d){9}(?:\\D|$)")
        if (phonePattern.containsMatchIn(clean) || tenDigits.containsMatchIn(clean)) {
            return "Número de teléfono"
        }
        if (Regex("\\b(?:whatsapp|wasap|wsp|wa\\.me|telegram|t\\.me)\\b|https?://\\S+|escr[ií]beme al|ll[aá]mame al|mi n[uú]mero|mi cel").containsMatchIn(lower)) {
            return "Enlace o mención de WhatsApp / contacto externo"
        }
        if (Regex("p[aá]game por fuera|pagar por fuera|pago por fuera|por fuera de (?:cuido|la app|la plataforma)|acordemos por fuera|te pago directo|pagarte directo|pago directo|sin comisi[oó]n").containsMatchIn(lower)) {
            return "Intento de acuerdo o pago por fuera"
        }
        val insideCuido = Regex("\\bdentro de cuido\\b|\\ben cuido\\b").containsMatchIn(lower) && !lower.contains("por fuera")
        if (!insideCuido && Regex("(?:mi|tu|al|por|otro|este|p[aá]same|env[ií]ame|transfi[eé]reme|cons[ií]gname)\\s+(?:mi\\s+)?(?:nequi|daviplata|bancolombia|cuenta|llave)|\\b(?:nequi|daviplata)\\b").containsMatchIn(lower)) {
            return "Mención de Nequi u otra cuenta por fuera"
        }
        return null
    }

    private fun containsExternalContactAttempt(text: String): Boolean =
        detectAntiBypassReason(text) != null

    private suspend fun recordAntiBypassAlert(
        user: Profile,
        conversationId: String,
        conversationType: String,
        messageText: String,
        reason: String
    ) {
        val alert = AntiBypassAlert(
            id = "alert-${UUID.randomUUID().toString().take(8)}",
            userId = user.id,
            userName = user.nombre,
            userEmail = user.correo,
            userRole = user.rol.dbValue,
            conversationId = conversationId,
            conversationType = conversationType,
            messageText = messageText.take(1000),
            detectedReason = reason,
            platform = "app",
            createdAt = nowIso()
        )
        _antiBypassAlerts.update { listOf(alert) + it }
        if (isSupabaseConnected && supabaseClient.hasSession) {
            runCatching {
                supabaseClient.insertRow(
                    "anti_bypass_alerts",
                    JSONObject().apply {
                        put("user_id", user.id)
                        put("user_name", user.nombre)
                        put("user_email", user.correo)
                        put("user_role", user.rol.dbValue)
                        put("conversation_id", conversationId)
                        put("conversation_type", conversationType)
                        put("message_text", messageText.take(1000))
                        put("detected_reason", reason)
                        put("platform", "app")
                    }
                )
            }
        }
    }

    private suspend fun upsertProfileWithDataAuthFallback(payload: JSONObject): Result<JSONArray> {
        val first = supabaseClient.upsertRow("profiles", payload, "id")
        if (first.isSuccess) return first
        val msg = first.exceptionOrNull()?.message.orEmpty()
        if (msg.contains("data_auth_") || msg.contains("42703") || msg.contains("PGRST204")) {
            val trimmed = JSONObject(payload.toString())
            trimmed.remove("data_auth_accepted_at")
            trimmed.remove("data_auth_version")
            trimmed.remove("data_auth_role")
            trimmed.remove("data_auth_platform")
            return supabaseClient.upsertRow("profiles", trimmed, "id")
        }
        return first
    }

    suspend fun sendChatMessage(
        clientId: String,
        caregiverId: String,
        text: String
    ): Result<ChatMessage> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Inicia sesión para usar Chat Cuido."))
        if (!hasUnlockedCaregiverChat(caregiverId)) {
            return Result.failure(
                IllegalStateException("Envía primero una solicitud de servicio para desbloquear Chat Cuido con este cuidador.")
            )
        }
        val clean = text.trim()
        if (clean.isBlank()) {
            return Result.failure(IllegalArgumentException("Escribe un mensaje antes de enviar."))
        }
        val threadKey = buildChatThreadKey(clientId, caregiverId)
        val bypassReason = detectAntiBypassReason(clean)
        val msg = ChatMessage(
            id = "msg-${UUID.randomUUID().toString().take(8)}",
            threadKey = threadKey,
            senderId = user.id,
            senderName = user.nombre,
            senderRole = user.rol,
            text = clean,
            timestamp = nowTimeDisplay()
        )
        var convIdForAlert = threadKey
        if (isSupabaseConnected && supabaseClient.hasSession) {
            val convRes = supabaseClient.upsertRow(
                "conversations",
                JSONObject().apply {
                    put("cliente_id", clientId)
                    put("cuidador_id", caregiverId)
                },
                "cliente_id,cuidador_id"
            ).getOrNull()
            val convId = convRes?.optJSONObject(0)?.optString("id")
            if (!convId.isNullOrBlank()) {
                convIdForAlert = convId
                val insRes = supabaseClient.insertRow(
                    "chat_messages",
                    JSONObject().apply {
                        put("conversation_id", convId)
                        put("thread_key", threadKey)
                        put("autor_id", user.id)
                        put("sender_id", user.id)
                        put("texto", clean)
                        put("text", clean)
                    }
                )
                if (insRes.isFailure) {
                    return Result.failure(insRes.exceptionOrNull() ?: IllegalStateException("No se pudo enviar el mensaje."))
                }
            }
        }
        if (bypassReason != null) {
            _chatAntiBypassWarning.value = CUIDO_ANTI_BYPASS_WARNING
            recordAntiBypassAlert(user, convIdForAlert, "cuidador", clean, bypassReason)
        } else {
            _chatAntiBypassWarning.value = null
        }
        _chatMessages.update { it + msg }
        return Result.success(msg)
    }

    suspend fun submitReview(
        requestId: String,
        caregiverId: String,
        stars: Int,
        comment: String
    ): Result<Review> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Debes iniciar sesión para calificar."))
        val req = _requests.value.find { it.id == requestId }
            ?: return Result.failure(IllegalArgumentException("Solicitud no encontrada."))
        if (req.clienteId != user.id) {
            return Result.failure(IllegalStateException("Solo el cliente titular de la cita puede dejar reseña."))
        }
        if (!req.isCompletedForReview) {
            return Result.failure(IllegalStateException("Solo puedes calificar un servicio completado."))
        }
        if (_reviews.value.any { it.solicitudId == requestId }) {
            return Result.failure(IllegalStateException("Ya publicaste una reseña para este servicio."))
        }
        val review = Review(
            id = "rev-${UUID.randomUUID().toString().take(8)}",
            clienteId = user.id,
            clienteNombre = user.nombre,
            clienteAvatarRes = user.avatarRes,
            clienteAvatarUri = user.fotoUrl,
            cuidadorId = caregiverId,
            solicitudId = requestId,
            estrellas = stars.coerceIn(1, 5),
            comentario = comment.trim(),
            creadoEn = "Recién publicada"
        )

        if (isSupabaseConnected && supabaseClient.hasSession) {
            val res = supabaseClient.insertRow(
                "reviews",
                JSONObject().apply {
                    put("cliente_id", user.id)
                    put("cuidador_id", caregiverId)
                    put("solicitud_id", requestId)
                    put("estrellas", review.estrellas)
                    put("comentario", review.comentario)
                }
            )
            if (res.isFailure) return Result.failure(res.exceptionOrNull()!!)
        }

        _reviews.update { listOf(review) + it }
        recalculateCaregiverRating(caregiverId)
        persistSnapshot()
        return Result.success(review)
    }

    private fun recalculateCaregiverRating(caregiverId: String) {
        val cgReviews = _reviews.value.filter { it.cuidadorId == caregiverId }
        if (cgReviews.isEmpty()) return
        val avg = kotlin.math.round(cgReviews.map { it.estrellas }.average() * 10.0) / 10.0
        _caregivers.update { list ->
            list.map { cg ->
                if (cg.id == caregiverId) cg.copy(calificacionPromedio = avg) else cg
            }
        }
    }

    suspend fun updateCaregiverProfile(
        caregiverId: String,
        categoria: ServiceCategory,
        especialidad: String,
        zona: String,
        experiencia: String,
        servicesList: List<CaregiverServiceItem>,
        fotoPerfilUri: String?,
        bannerUris: List<String>?
    ) {
        val currentCg = _caregivers.value.find { it.id == caregiverId } ?: return
        val finalProfileUri = if (fotoPerfilUri != null) {
            uploadLocalImageIfNeeded(fotoPerfilUri, "fotos", "profiles/${currentCg.profileId}/avatar.webp", true)
        } else currentCg.fotoLocalUri

        val finalBanners = bannerUris?.mapIndexedNotNull { idx, uri ->
            uploadLocalImageIfNeeded(uri, "fotos", "caregivers/${currentCg.profileId}/banner_$idx.webp", true)
        } ?: currentCg.bannerUris

        val preciosMap = servicesList.associate {
            "${it.tipo.label} · ${it.zona} (${it.unidad.label})" to it.precioCop
        }

        if (isSupabaseConnected && supabaseClient.hasSession && !currentCg.esEjemplo) {
            supabaseClient.updateRow(
                "caregivers",
                "id=eq.$caregiverId",
                JSONObject().apply {
                    put("categoria", categoria.dbValue)
                    put("zona", zona)
                    put("experiencia", experiencia.trim())
                    put("precios", JSONObject(preciosMap))
                    if (finalProfileUri != null) put("foto_perfil_url", finalProfileUri)
                    put("banners", JSONArray(finalBanners))
                }
            )
            supabaseClient.deleteRow("caregiver_services", "caregiver_id=eq.$caregiverId")
            servicesList.forEach { srv ->
                supabaseClient.insertRow(
                    "caregiver_services",
                    JSONObject().apply {
                        put("caregiver_id", caregiverId)
                        put("tipo", srv.tipo.label)
                        put("zona", srv.zona)
                        put("precio_cop", srv.precioCop)
                        put("unidad", srv.unidad.dbValue)
                        put("experiencia", srv.experiencia)
                    }
                )
            }
        }

        _caregivers.update { list ->
            list.map { cg ->
                if (cg.id == caregiverId) {
                    cg.copy(
                        categoria = categoria,
                        especialidad = especialidad,
                        zona = zona,
                        experiencia = experiencia,
                        servicios = servicesList.map { it.tipo.label }.distinct(),
                        preciosCop = preciosMap,
                        servicesList = servicesList,
                        fotoLocalUri = finalProfileUri,
                        bannerUris = finalBanners
                    )
                } else cg
            }
        }
        _currentUser.update { profile ->
            if (profile != null && profile.id == currentCg.profileId && finalProfileUri != null) {
                val updated = profile.copy(fotoUrl = finalProfileUri)
                localAccounts[updated.correo.lowercase()]?.let { (pass, _) ->
                    localAccounts[updated.correo.lowercase()] = pass to updated
                }
                updated
            } else profile
        }
        persistSnapshot()
    }

    suspend fun updateCaregiverPhoto(fotoUri: String) {
        val user = _currentUser.value ?: return
        val uploaded = uploadLocalImageIfNeeded(fotoUri, "fotos", "profiles/${user.id}/avatar.webp", true) ?: fotoUri
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "profiles",
                "id=eq.${user.id}",
                JSONObject().apply { put("foto_url", uploaded) }
            )
            supabaseClient.updateRow(
                "caregivers",
                "profile_id=eq.${user.id}",
                JSONObject().apply { put("foto_perfil_url", uploaded) }
            )
        }
        val updatedUser = user.copy(fotoUrl = uploaded)
        localAccounts[updatedUser.correo.lowercase()]?.let { (pass, _) ->
            localAccounts[updatedUser.correo.lowercase()] = pass to updatedUser
        }
        _currentUser.value = updatedUser
        _caregivers.update { list ->
            list.map { cg ->
                if (cg.profileId == user.id) cg.copy(fotoLocalUri = uploaded) else cg
            }
        }
        preferences?.updateCachedProfileAndPet(profileToJson(updatedUser), _currentPet.value?.let(::petToJson))
        persistSnapshot()
    }

    suspend fun updateStoreLogoPhoto(fotoUri: String) {
        val user = _currentUser.value ?: return
        val uploaded = uploadLocalImageIfNeeded(fotoUri, "fotos", "stores/${user.id}/logo.webp", true) ?: fotoUri
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "stores",
                "profile_id=eq.${user.id}",
                JSONObject().apply { put("foto_url", uploaded) }
            )
        }
        val updatedUser = user.copy(fotoUrl = uploaded)
        localAccounts[updatedUser.correo.lowercase()]?.let { (pass, _) ->
            localAccounts[updatedUser.correo.lowercase()] = pass to updatedUser
        }
        _currentUser.value = updatedUser
        _stores.update { list ->
            list.map { st ->
                if (st.ownerId == user.id) st.copy(fotoUrl = uploaded) else st
            }
        }
        preferences?.updateCachedProfileAndPet(profileToJson(updatedUser), _currentPet.value?.let(::petToJson))
        persistSnapshot()
    }

    suspend fun toggleCaregiverActive(caregiverId: String, active: Boolean) {
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "caregivers",
                "id=eq.$caregiverId",
                JSONObject().apply { put("activo", active) }
            )
        }
        _caregivers.update { list ->
            list.map { cg -> if (cg.id == caregiverId) cg.copy(activo = active) else cg }
        }
        persistSnapshot()
    }

    suspend fun submitCaregiverVerification(
        caregiverId: String,
        caregiverName: String,
        docType: VerificationDocType,
        frenteUri: String?,
        reversoUri: String?,
        method: VerificationMethod,
        qrToken: String? = null,
        qrExpiraEnMillis: Long = 0L
    ): Result<CaregiverVerification> {
        if (frenteUri.isNullOrBlank() || reversoUri.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("Sube ambos lados del documento (frente y reverso)."))
        }
        val finalFront = uploadLocalImageIfNeeded(frenteUri, "documentos", "$caregiverId/frente.webp", false) ?: frenteUri
        val finalBack = uploadLocalImageIfNeeded(reversoUri, "documentos", "$caregiverId/reverso.webp", false) ?: reversoUri
        var verId = "ver-${UUID.randomUUID().toString().take(8)}"

        if (isSupabaseConnected && supabaseClient.hasSession) {
            val payload = JSONObject().apply {
                put("caregiver_id", caregiverId)
                put("documento_tipo", docType.dbValue)
                put("frente_url", finalFront)
                put("reverso_url", finalBack)
                put("metodo", method.dbValue)
                if (!qrToken.isNullOrBlank()) put("qr_token", qrToken)
                if (qrExpiraEnMillis > 0L) {
                    put("qr_expira_en", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date(qrExpiraEnMillis)))
                }
                put("estado", VerificationStatus.EN_REVISION.dbValue)
            }
            val res = supabaseClient.insertRow("caregiver_verifications", payload)
            if (res.isFailure) return Result.failure(res.exceptionOrNull()!!)
            res.getOrNull()?.optJSONObject(0)?.optString("id")?.takeIf { it.isNotBlank() }?.let { verId = it }
        }

        val ver = CaregiverVerification(
            id = verId,
            caregiverId = caregiverId,
            caregiverName = caregiverName,
            documentoTipo = docType,
            frenteUrl = finalFront,
            reversoUrl = finalBack,
            metodo = method,
            qrToken = qrToken,
            qrExpiraEnMillis = qrExpiraEnMillis,
            estado = VerificationStatus.EN_REVISION,
            creadoEn = todayDisplay()
        )
        _verifications.update { list -> listOf(ver) + list.filterNot { it.caregiverId == caregiverId } }
        persistSnapshot()
        return Result.success(ver)
    }

    fun generateQrVerificationSession(
        caregiverId: String,
        caregiverName: String,
        docType: VerificationDocType
    ): CaregiverVerification {
        val token = "CUIDO-QR-${UUID.randomUUID().toString().take(8).uppercase()}"
        val expiresAt = System.currentTimeMillis() + 15 * 60 * 1000L
        val session = CaregiverVerification(
            id = "ver-${UUID.randomUUID().toString().take(8)}",
            caregiverId = caregiverId,
            caregiverName = caregiverName,
            documentoTipo = docType,
            metodo = VerificationMethod.QR,
            qrToken = token,
            qrExpiraEnMillis = expiresAt,
            estado = VerificationStatus.NO_ENVIADA,
            creadoEn = "Ahora"
        )
        _verifications.update { list -> listOf(session) + list.filterNot { it.caregiverId == caregiverId } }
        return session
    }

    suspend fun continueVerificationFromQrCode(
        caregiverId: String,
        caregiverName: String,
        rawToken: String
    ): Result<CaregiverVerification> {
        val cleanToken = rawToken.trim().uppercase()
        if (cleanToken.length < 6) {
            return Result.failure(IllegalArgumentException("Código QR inválido o incompleto."))
        }
        val existing = _verifications.value.find { it.qrToken.equals(cleanToken, ignoreCase = true) }
        if (existing != null) {
            if (existing.qrExpiraEnMillis > 0L && System.currentTimeMillis() > existing.qrExpiraEnMillis) {
                return Result.failure(IllegalStateException("Este código QR temporal venció. Genera uno nuevo."))
            }
            return Result.success(existing)
        }
        if (isSupabaseConnected && supabaseClient.hasSession) {
            val rows = supabaseClient.fetchRows(
                "caregiver_verifications",
                "qr_token=eq.$cleanToken&select=*"
            ).getOrNull()
            if (rows != null && rows.length() > 0) {
                val o = rows.getJSONObject(0)
                val ver = CaregiverVerification(
                    id = o.optString("id"),
                    caregiverId = o.optString("caregiver_id"),
                    caregiverName = caregiverName,
                    documentoTipo = VerificationDocType.fromDb(o.optString("documento_tipo")),
                    frenteUrl = o.optString("frente_url").takeIf { it.isNotBlank() },
                    reversoUrl = o.optString("reverso_url").takeIf { it.isNotBlank() },
                    metodo = VerificationMethod.QR,
                    qrToken = cleanToken,
                    qrExpiraEnMillis = System.currentTimeMillis() + 10 * 60 * 1000L,
                    estado = VerificationStatus.fromDb(o.optString("estado"))
                )
                return Result.success(ver)
            }
        }
        // Permite continuar flujo iniciado en la web con token temporal válido (formato CUIDO-QR-...)
        val bridged = CaregiverVerification(
            id = "ver-${UUID.randomUUID().toString().take(8)}",
            caregiverId = caregiverId,
            caregiverName = caregiverName,
            documentoTipo = VerificationDocType.CEDULA_CIUDADANIA,
            metodo = VerificationMethod.QR,
            qrToken = cleanToken,
            qrExpiraEnMillis = System.currentTimeMillis() + 15 * 60 * 1000L,
            estado = VerificationStatus.NO_ENVIADA
        )
        _verifications.update { list -> listOf(bridged) + list.filterNot { it.caregiverId == caregiverId } }
        return Result.success(bridged)
    }

    suspend fun adminReviewVerification(
        verificationId: String,
        caregiverId: String,
        approve: Boolean
    ): Result<Unit> {
        val admin = _currentUser.value
        if (admin == null || !admin.isAdmin) {
            return Result.failure(IllegalStateException("Solo el administrador puede aprobar verificaciones."))
        }
        val newStatus = if (approve) VerificationStatus.APROBADA else VerificationStatus.RECHAZADA
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "caregiver_verifications",
                "id=eq.$verificationId",
                JSONObject().apply { put("estado", newStatus.dbValue) }
            )
            supabaseClient.updateRow(
                "caregivers",
                "id=eq.$caregiverId",
                JSONObject().apply { put("verified", approve) }
            )
        }
        _verifications.update { list ->
            list.map { v ->
                if (v.id == verificationId || v.caregiverId == caregiverId) v.copy(estado = newStatus) else v
            }
        }
        _caregivers.update { list ->
            list.map { cg ->
                if (cg.id == caregiverId) cg.copy(verified = approve) else cg
            }
        }
        persistSnapshot()
        return Result.success(Unit)
    }

    suspend fun adminSavePaymentSettings(settings: PaymentSettings): Result<Unit> {
        val admin = _currentUser.value
        if (admin == null || !admin.isAdmin) {
            return Result.failure(IllegalStateException("Solo el administrador puede editar las cuentas de pago."))
        }
        val nequiQr = uploadLocalImageIfNeeded(settings.nequiQrUrl, "qr", "nequi.webp", false)
        val nuQr = uploadLocalImageIfNeeded(settings.nuQrUrl, "qr", "nu.webp", false)
        val banQr = uploadLocalImageIfNeeded(settings.bancolombiaQrUrl, "qr", "bancolombia.webp", false)
        val finalSettings = settings.copy(
            nequiQrUrl = nequiQr,
            nuQrUrl = nuQr,
            bancolombiaQrUrl = banQr,
            commissionPercent = 12
        )
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.upsertRow(
                "payment_settings",
                JSONObject().apply {
                    put("id", 1)
                    put("nequi_qr_url", nequiQr ?: "")
                    put("nequi_llave", finalSettings.nequiLlave)
                    put("nu_qr_url", nuQr ?: "")
                    put("nu_llave", finalSettings.nuLlave)
                    put("bancolombia_qr_url", banQr ?: "")
                    put("bancolombia_llave", finalSettings.bancolombiaLlave)
                    put("commission_percent", 12)
                    put("titular", finalSettings.titular)
                    put("instrucciones", finalSettings.instrucciones)
                    put("actualizado_en", nowIso())
                },
                "id"
            )
        }
        _paymentSettings.value = finalSettings
        persistSnapshot()
        return Result.success(Unit)
    }

    suspend fun updateClientPet(
        nombre: String,
        tipo: PetType,
        raza: String,
        edad: String,
        fotoUri: String?,
        cuidadosEspeciales: String = _currentPet.value?.cuidadosEspeciales ?: ""
    ) {
        val user = _currentUser.value ?: return
        val finalPetUri = if (fotoUri != null) {
            uploadLocalImageIfNeeded(fotoUri, "fotos", "pets/${user.id}/pet.webp", true)
        } else _currentPet.value?.fotoUrl
        val cleanCare = cuidadosEspeciales.trim()

        if (isSupabaseConnected && supabaseClient.hasSession) {
            val payload = JSONObject().apply {
                put("profile_id", user.id)
                put("nombre", nombre.trim())
                put("tipo", tipo.label)
                put("raza", raza.trim())
                put("edad", edad.trim())
                put("foto_url", finalPetUri ?: "")
                put("cuidados_especiales", cleanCare)
            }
            val res = supabaseClient.upsertRow("pets", payload)
            if (res.isFailure) {
                // Fallback si la tabla remota aun no tiene la columna cuidados_especiales
                payload.remove("cuidados_especiales")
                supabaseClient.upsertRow("pets", payload)
            }
        }

        val updated = (_currentPet.value ?: Pet(
            id = "pet-${UUID.randomUUID().toString().take(8)}",
            profileId = user.id,
            nombre = nombre,
            tipo = tipo,
            raza = raza,
            edad = edad,
            cuidadosEspeciales = cleanCare,
            fotoUrl = finalPetUri
        )).copy(
            nombre = nombre.trim(),
            tipo = tipo,
            raza = raza.trim(),
            edad = edad.trim(),
            cuidadosEspeciales = cleanCare,
            fotoUrl = finalPetUri
        )
        localPets[user.id] = updated
        _currentPet.value = updated
        preferences?.updateCachedProfileAndPet(profileToJson(user), petToJson(updated))
        persistSnapshot()
    }

    suspend fun updateClientProfile(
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
        val user = _currentUser.value ?: return
        val cleanName = nombre.trim().ifBlank { user.nombre }
        val cleanPhone = telefono.trim()
        val cleanZone = zona.trim().ifBlank { user.zona }
        val uploadedPhoto = if (fotoUri != null && fotoUri != user.fotoUrl) {
            uploadLocalImageIfNeeded(fotoUri, "fotos", "profiles/${user.id}/avatar.webp", true) ?: fotoUri
        } else user.fotoUrl

        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "profiles",
                "id=eq.${user.id}",
                JSONObject().apply {
                    put("nombre", cleanName)
                    put("celular", cleanPhone)
                    put("zona", cleanZone)
                    if (!uploadedPhoto.isNullOrBlank()) put("foto_url", uploadedPhoto)
                }
            )
        }

        val updatedUser = user.copy(
            nombre = cleanName,
            telefono = cleanPhone,
            zona = cleanZone,
            fotoUrl = uploadedPhoto
        )
        localAccounts[user.correo.lowercase()]?.let { (pass, _) ->
            localAccounts[user.correo.lowercase()] = pass to updatedUser
        }
        _allClients.update { list ->
            list.map { if (it.id == updatedUser.id) updatedUser else it }
        }
        _currentUser.value = updatedUser
        updateClientPet(
            nombre = petNombre,
            tipo = petTipo,
            raza = petRaza,
            edad = petEdad,
            fotoUri = petFotoUri,
            cuidadosEspeciales = cuidadosEspeciales
        )
    }

    suspend fun submitClientPaymentReceipt(
        requestId: String,
        metodoPago: PaymentMethod,
        canalPago: PaymentChannelMode,
        comprobanteReferencia: String,
        comprobanteFotoUri: String?
    ): Result<ServiceRequest> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Inicia sesión para enviar tu comprobante."))
        val target = _requests.value.find { it.id == requestId }
            ?: return Result.failure(IllegalArgumentException("Solicitud no encontrada."))
        if (target.clienteId != user.id) {
            return Result.failure(IllegalStateException("Solo puedes pagar tus propias solicitudes."))
        }
        if (comprobanteReferencia.trim().length < 4 && comprobanteFotoUri.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("Ingresa la referencia o adjunta la captura del pago."))
        }
        val finalProofUri = uploadLocalImageIfNeeded(
            comprobanteFotoUri,
            "comprobantes",
            "payments/${user.id}/comprobante_${System.currentTimeMillis()}.webp",
            true
        ) ?: target.comprobanteFotoUri
        val folio = target.comprobanteCodigo.ifBlank {
            "CUIDO-${(100000 + (System.currentTimeMillis() % 899999)).toInt()}"
        }
        if (isSupabaseConnected && supabaseClient.hasSession) {
            val existingPay = supabaseClient.fetchRows(
                "payments",
                "solicitud_id=eq.$requestId&select=id"
            ).getOrNull()
            if (existingPay != null && existingPay.length() > 0) {
                supabaseClient.updateRow(
                    "payments",
                    "solicitud_id=eq.$requestId",
                    JSONObject().apply {
                        put("metodo", metodoPago.dbValue)
                        put("comprobante_url", finalProofUri ?: comprobanteReferencia.trim())
                        put("folio", folio)
                        put("estado", "pendiente_verificacion")
                    }
                )
            } else {
                supabaseClient.insertRow(
                    "payments",
                    JSONObject().apply {
                        put("solicitud_id", requestId)
                        put("cliente_id", user.id)
                        put("cuidador_id", target.cuidadorId)
                        put("metodo", metodoPago.dbValue)
                        put("monto_cop", target.totalPagadoCop)
                        put("total_cop", target.totalPagadoCop)
                        put("tarifa_cliente_cop", 0)
                        put("commission_percent", 12)
                        put("comision_cuidador_cop", target.comisionCuidadorCop)
                        put("commission_cop", target.comisionCuidadorCop)
                        put("caregiver_payout_cop", target.netoCuidadorCop)
                        put("comprobante_url", finalProofUri ?: comprobanteReferencia.trim())
                        put("folio", folio)
                        put("estado", "pendiente_verificacion")
                    }
                )
            }
            supabaseClient.updateRow(
                "service_requests",
                "id=eq.$requestId",
                JSONObject().apply {
                    put("flujo_estado", BookingFlowStatus.PAGADO_POR_VERIFICAR.dbValue)
                }
            )
        }
        val updated = target.copy(
            metodoPago = metodoPago,
            canalPago = canalPago,
            comprobanteCodigo = folio,
            comprobanteReferencia = comprobanteReferencia.trim().ifBlank { target.comprobanteReferencia },
            comprobanteFotoUri = finalProofUri,
            flujoEstado = BookingFlowStatus.PAGADO_POR_VERIFICAR
        )
        _requests.update { list -> list.map { if (it.id == requestId) updated else it } }
        appendSystemChatMessage(
            buildChatThreadKey(target.clienteId, target.cuidadorId),
            "Comprobante enviado por ${metodoPago.label} (${canalPago.label}) · Folio #$folio."
        )
        persistSnapshot()
        return Result.success(updated)
    }

    suspend fun updateClientProfilePhoto(fotoUri: String) {
        val user = _currentUser.value ?: return
        val uploaded = uploadLocalImageIfNeeded(fotoUri, "fotos", "profiles/${user.id}/avatar.webp", true) ?: fotoUri
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "profiles",
                "id=eq.${user.id}",
                JSONObject().apply { put("foto_url", uploaded) }
            )
        }
        val updated = user.copy(fotoUrl = uploaded)
        localAccounts[user.correo.lowercase()]?.let { (pass, _) ->
            localAccounts[user.correo.lowercase()] = pass to updated
        }
        _currentUser.value = updated
        preferences?.updateCachedProfileAndPet(profileToJson(updated), _currentPet.value?.let(::petToJson))
        persistSnapshot()
    }

    suspend fun toggleCommunityLike(postId: String): Result<Unit> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Inicia sesión para dar me gusta en Comunidad."))
        val target = _communityPosts.value.find { it.id == postId } ?: return Result.success(Unit)
        val nowLiked = !target.likedByMe
        if (isSupabaseConnected && supabaseClient.hasSession && !target.isExample) {
            if (nowLiked) {
                supabaseClient.insertRow(
                    "post_likes",
                    JSONObject().apply {
                        put("post_id", postId)
                        put("profile_id", user.id)
                    }
                )
            } else {
                supabaseClient.deleteRow("post_likes", "post_id=eq.$postId&profile_id=eq.${user.id}")
            }
        }
        _communityPosts.update { posts ->
            posts.map { post ->
                if (post.id == postId) {
                    post.copy(
                        likedByMe = nowLiked,
                        likesCount = (post.likesCount + if (nowLiked) 1 else -1).coerceAtLeast(0)
                    )
                } else post
            }
        }
        return Result.success(Unit)
    }

    suspend fun addCommunityComment(postId: String, text: String): Result<Unit> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Inicia sesión para comentar en Comunidad."))
        val clean = text.trim()
        if (clean.isBlank()) return Result.success(Unit)
        if (containsExternalContactAttempt(clean)) {
            return Result.failure(IllegalStateException("No incluyas números de celular ni WhatsApp en Comunidad."))
        }
        val target = _communityPosts.value.find { it.id == postId }
        if (isSupabaseConnected && supabaseClient.hasSession && target != null && !target.isExample) {
            supabaseClient.insertRow(
                "post_comments",
                JSONObject().apply {
                    put("post_id", postId)
                    put("autor_id", user.id)
                    put("texto", clean)
                }
            )
        }
        val comment = CommunityComment(
            id = "com-${UUID.randomUUID().toString().take(8)}",
            authorName = user.nombre,
            authorRole = user.rol,
            text = clean,
            createdAt = "Ahora"
        )
        _communityPosts.update { posts ->
            posts.map { post ->
                if (post.id == postId) post.copy(comments = post.comments + comment) else post
            }
        }
        return Result.success(Unit)
    }

    suspend fun createCommunityPost(
        topic: CommunityTopic,
        petName: String,
        zone: String,
        caption: String,
        photoLocalUri: String?
    ): Result<CommunityPost> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Inicia sesión para publicar en Comunidad."))
        if (containsExternalContactAttempt(caption)) {
            return Result.failure(IllegalStateException("No incluyas teléfonos ni WhatsApp en Comunidad."))
        }
        val linkedCaregiverId = if (user.rol == UserRole.CUIDADOR) {
            _caregivers.value.find { it.profileId == user.id }?.id
        } else null

        val fallback = when (topic) {
            CommunityTopic.MOMENTOS_CUIDADO -> R.drawable.img_slide_paseo
            CommunityTopic.MASCOTAS -> R.drawable.img_slide_juntos
            CommunityTopic.RECOMENDACIONES -> R.drawable.img_slide_gato
            CommunityTopic.TODOS -> R.drawable.img_guarderia
        }
        var postId = "post-${UUID.randomUUID().toString().take(8)}"
        val finalPhoto = uploadLocalImageIfNeeded(photoLocalUri, "fotos", "community/${user.id}/$postId.webp", true)

        if (isSupabaseConnected && supabaseClient.hasSession) {
            val res = supabaseClient.insertRow(
                "community_posts",
                JSONObject().apply {
                    put("autor_id", user.id)
                    put("author_id", user.id)
                    put("tema", topic.label)
                    put("texto", caption.trim())
                    put("foto_url", finalPhoto ?: "")
                    put("zona", zone)
                }
            )
            if (res.isFailure) return Result.failure(res.exceptionOrNull()!!)
            res.getOrNull()?.optJSONObject(0)?.optString("id")?.takeIf { it.isNotBlank() }?.let { postId = it }
        }

        val post = CommunityPost(
            id = postId,
            authorId = user.id,
            authorName = user.nombre,
            authorRole = user.rol,
            authorAvatarRes = user.avatarRes,
            authorAvatarUri = user.fotoUrl,
            zone = zone,
            petName = petName.trim().ifBlank { "Mi mascota" },
            topic = topic,
            caption = caption.trim(),
            photoLocalUri = finalPhoto,
            fallbackRes = fallback,
            likesCount = 1,
            likedByMe = true,
            comments = emptyList(),
            caregiverId = linkedCaregiverId,
            createdAt = "Recién publicado",
            isExample = false
        )

        _communityPosts.update { listOf(post) + it }
        return Result.success(post)
    }

    suspend fun reportCommunityPost(postId: String, reason: String) {
        val user = _currentUser.value
        if (isSupabaseConnected && user != null && supabaseClient.hasSession) {
            supabaseClient.insertRow(
                "content_reports",
                JSONObject().apply {
                    put("post_id", postId)
                    put("reportante_id", user.id)
                    put("motivo", reason)
                }
            )
        }
        _communityPosts.update { posts ->
            posts.map { post ->
                if (post.id == postId) {
                    post.copy(
                        oculto = true,
                        reportReasons = post.reportReasons + reason
                    )
                } else post
            }
        }
    }

    suspend fun adminModerateCommunityPost(postId: String, hide: Boolean) {
        val admin = _currentUser.value ?: return
        if (!admin.isAdmin) return
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "community_posts",
                "id=eq.$postId",
                JSONObject().apply { put("oculto", hide) }
            )
        }
        _communityPosts.update { posts ->
            posts.map { post ->
                if (post.id == postId) post.copy(oculto = hide, reportReasons = if (!hide) emptyList() else post.reportReasons) else post
            }
        }
    }

    fun startRealtimeSync(onDatabaseChange: () -> Unit) {
        supabaseClient.startRealtime(onDatabaseChange)
    }

    fun stopRealtimeSync() {
        supabaseClient.stopRealtime()
    }

    suspend fun refreshPublicDataFromSupabase() {
        if (!isSupabaseConnected) return

        // Caregivers + profiles + caregiver_services (con respaldo a select=* y service_details)
        val cgRows = supabaseClient.fetchRows(
            "caregivers",
            "select=*,caregiver_services(*)&order=creado_en.desc"
        ).getOrNull() ?: supabaseClient.fetchRows(
            "caregivers",
            "select=*&order=creado_en.desc"
        ).getOrNull()
        if (cgRows != null) {
            val remoteCaregivers = buildList {
                for (i in 0 until cgRows.length()) {
                    val obj = cgRows.optJSONObject(i) ?: continue
                    val cgId = obj.optString("id")
                    val profileObj = obj.optJSONObject("profiles")
                    val cat = ServiceCategory.fromDb(obj.optString("categoria"))
                    val zone = obj.optString("zona").ifBlank { "Laureles" }
                    val (defaultLat, defaultLng) = ValleAburraCoordinates.forZone(zone)
                    val lat = obj.optDouble("latitud", defaultLat).let { if (it.isNaN() || it == 0.0) defaultLat else it }
                    val lng = obj.optDouble("longitud", defaultLng).let { if (it.isNaN() || it == 0.0) defaultLng else it }

                    val srvArr = obj.optJSONArray("caregiver_services")
                    val detailsArr = obj.optJSONArray("service_details")
                    val servicesList = buildList {
                        if (srvArr != null && srvArr.length() > 0) {
                            for (j in 0 until srvArr.length()) {
                                val s = srvArr.optJSONObject(j) ?: continue
                                add(
                                    CaregiverServiceItem(
                                        id = s.optString("id"),
                                        caregiverId = cgId,
                                        tipo = ServiceCategory.fromDb(s.optString("tipo")),
                                        zona = s.optString("zona").ifBlank { zone },
                                        precioCop = s.optInt("precio_cop", 40000),
                                        unidad = ServiceUnit.fromDb(s.optString("unidad")),
                                        experiencia = s.optString("experiencia")
                                    )
                                )
                            }
                        } else if (detailsArr != null && detailsArr.length() > 0) {
                            for (j in 0 until detailsArr.length()) {
                                val d = detailsArr.optJSONObject(j) ?: continue
                                add(
                                    CaregiverServiceItem(
                                        id = "sd-$cgId-$j",
                                        caregiverId = cgId,
                                        tipo = ServiceCategory.fromDb(d.optString("key")),
                                        zona = d.optString("zone").ifBlank { zone },
                                        precioCop = d.optInt("priceCop", 40000),
                                        unidad = ServiceUnit.fromDb(d.optString("priceUnit")),
                                        experiencia = obj.optString("experiencia")
                                    )
                                )
                            }
                        }
                    }

                    val preciosMap = if (servicesList.isNotEmpty()) {
                        servicesList.associate { "${it.tipo.label} · ${it.zona} (${it.unidad.label})" to it.precioCop }
                    } else {
                        val preciosObj = obj.optJSONObject("precios")
                        buildMap {
                            if (preciosObj != null) {
                                val keys = preciosObj.keys()
                                while (keys.hasNext()) {
                                    val k = keys.next()
                                    put(k, preciosObj.optInt(k, 40000))
                                }
                            }
                        }
                    }

                    val bannersArr = obj.optJSONArray("banners")
                    val banners = buildList {
                        if (bannersArr != null) {
                            for (j in 0 until bannersArr.length()) {
                                bannersArr.optString(j).takeIf { it.isNotBlank() }?.let { add(it) }
                            }
                        }
                    }

                    val resolvedName = obj.optString("nombre")
                        .ifBlank { profileObj?.optString("nombre").orEmpty() }
                        .ifBlank { "Cuidador Cuido" }
                    val fallbackRes = fallbackCaregiverDrawable(cat)
                    add(
                        Caregiver(
                            id = cgId,
                            profileId = obj.optString("profile_id"),
                            nombre = resolvedName,
                            telefono = profileObj?.optString("celular").orEmpty(),
                            categoria = cat,
                            especialidad = obj.optString("especialidad").ifBlank { "${cat.label} en $zone" },
                            anosExperiencia = obj.optInt("anos_experiencia", 1),
                            experiencia = obj.optString("experiencia"),
                            zona = zone,
                            servicios = servicesList.map { it.tipo.label }.distinct().ifEmpty { preciosMap.keys.toList() },
                            preciosCop = preciosMap,
                            servicesList = servicesList,
                            activo = obj.optBoolean("activo", true),
                            verified = obj.optBoolean("verified", false),
                            calificacionPromedio = obj.optDouble("calificacion_promedio", 5.0),
                            fotoPrincipalRes = fallbackRes,
                            galeriaRes = listOf(fallbackRes, R.drawable.img_slide_juntos),
                            bannerUris = banners,
                            fotoLocalUri = obj.optString("foto_perfil_url").takeIf { it.isNotBlank() }
                                ?: profileObj?.optString("foto_url")?.takeIf { it.isNotBlank() },
                            esEjemplo = false,
                            latitud = lat,
                            longitud = lng,
                            ubicacionExacta = obj.optString("zona_detalle").ifBlank { "Sector $zone · Valle de Aburrá" }
                        )
                    )
                }
            }
            if (remoteCaregivers.isNotEmpty()) {
                _caregivers.value = remoteCaregivers
            }
        }

        // Payment settings
        val psRows = supabaseClient.fetchRows("payment_settings", "id=eq.1&select=*").getOrNull()
        if (psRows != null && psRows.length() > 0) {
            val ps = psRows.getJSONObject(0)
            _paymentSettings.value = PaymentSettings(
                nequiQrUrl = ps.optString("nequi_qr_url").takeIf { it.isNotBlank() },
                nequiLlave = ps.optString("nequi_llave").ifBlank { DemoData.initialPaymentSettings.nequiLlave },
                nuQrUrl = ps.optString("nu_qr_url").takeIf { it.isNotBlank() },
                nuLlave = ps.optString("nu_llave").ifBlank { DemoData.initialPaymentSettings.nuLlave },
                bancolombiaQrUrl = ps.optString("bancolombia_qr_url").takeIf { it.isNotBlank() },
                bancolombiaLlave = ps.optString("bancolombia_llave"),
                commissionPercent = ps.optInt("commission_percent", 12),
                titular = ps.optString("titular").ifBlank { "Cuido · Arcadian Medellín" },
                instrucciones = ps.optString("instrucciones").ifBlank { DemoData.initialPaymentSettings.instrucciones }
            )
        }

        // Stores + store_products
        val storeRows = supabaseClient.fetchRows(
            "stores",
            "select=*,store_products(*)"
        ).getOrNull()
        if (storeRows != null && storeRows.length() > 0) {
            val remoteStores = buildList {
                for (i in 0 until storeRows.length()) {
                    val obj = storeRows.optJSONObject(i) ?: continue
                    val storeId = obj.optString("id")
                    val zone = obj.optString("zona").ifBlank { "Medellín" }
                    val (defaultLat, defaultLng) = ValleAburraCoordinates.forZone(zone)
                    val lat = obj.optDouble("latitud", defaultLat).let { if (it.isNaN() || it == 0.0) defaultLat else it }
                    val lng = obj.optDouble("longitud", defaultLng).let { if (it.isNaN() || it == 0.0) defaultLng else it }
                    val prodArr = obj.optJSONArray("store_products")
                    val prods = buildList {
                        if (prodArr != null) {
                            for (j in 0 until prodArr.length()) {
                                val p = prodArr.optJSONObject(j) ?: continue
                                add(
                                    StoreProduct(
                                        id = p.optString("id"),
                                        storeId = storeId,
                                        nombre = p.optString("nombre"),
                                        presentacion = p.optString("presentacion"),
                                        precioCop = p.optInt("precio_cop", 0),
                                        fotoUrl = p.optString("foto_url").takeIf { it.isNotBlank() },
                                        fallbackRes = null,
                                        descripcion = p.optString("descripcion"),
                                        activo = p.optBoolean("activo", true),
                                        orden = p.optInt("orden", j)
                                    )
                                )
                            }
                        }
                    }
                    val activo = obj.optBoolean("activo", false)
                    add(
                        AlliedStore(
                            id = storeId,
                            ownerId = obj.optString("profile_id"),
                            nombre = obj.optString("nombre"),
                            correo = "",
                            telefono = obj.optString("telefono"),
                            zona = zone,
                            sector = zone,
                            direccion = obj.optString("direccion"),
                            categoria = StoreCategory.ALIMENTOS,
                            descripcion = obj.optString("descripcion"),
                            fotoUrl = obj.optString("foto_url").takeIf { it.isNotBlank() },
                            fotoRes = R.drawable.img_tienda_alimentos,
                            horario = obj.optString("horario"),
                            haceDomicilios = obj.optBoolean("hace_domicilios", false),
                            soloRecogida = obj.optBoolean("solo_recogida", true),
                            plan = StorePlan.fromDb(obj.optString("plan")),
                            estado = if (activo) StoreStatus.ACTIVA else StoreStatus.PENDIENTE,
                            contractAcceptedAt = obj.optString("contract_accepted_at").takeIf { it.isNotBlank() },
                            esEjemplo = false,
                            latitud = lat,
                            longitud = lng,
                            products = prods.sortedBy { it.orden }
                        )
                    )
                }
            }
            if (remoteStores.isNotEmpty()) {
                _stores.value = remoteStores
            }
        }

        // Community posts
        val postRows = supabaseClient.fetchRows(
            "community_posts",
            "select=*,profiles!community_posts_autor_id_fkey(nombre,rol,foto_url)&order=creado_en.desc&limit=30"
        ).getOrNull()
        if (postRows != null && postRows.length() > 0) {
            val remotePosts = buildList {
                for (i in 0 until postRows.length()) {
                    val obj = postRows.optJSONObject(i) ?: continue
                    val pObj = obj.optJSONObject("profiles")
                    val role = UserRole.fromDb(pObj?.optString("rol"))
                    val topic = CommunityTopic.entries.find { it.label.equals(obj.optString("tema"), true) }
                        ?: CommunityTopic.MASCOTAS
                    add(
                        CommunityPost(
                            id = obj.optString("id"),
                            authorId = obj.optString("autor_id"),
                            authorName = pObj?.optString("nombre")?.ifBlank { "Usuario Cuido" } ?: "Usuario Cuido",
                            authorRole = role,
                            authorAvatarUri = pObj?.optString("foto_url")?.takeIf { it.isNotBlank() },
                            zone = obj.optString("zona").ifBlank { "Medellín" },
                            petName = "Mascota",
                            topic = topic,
                            caption = obj.optString("texto"),
                            photoLocalUri = obj.optString("foto_url").takeIf { it.isNotBlank() },
                            fallbackRes = R.drawable.img_slide_juntos,
                            oculto = obj.optBoolean("oculto", false),
                            createdAt = "Comunidad",
                            isExample = false
                        )
                    )
                }
            }
            if (remotePosts.isNotEmpty()) {
                _communityPosts.value = remotePosts
            }
        }

        // Sincronizar solicitudes, pagos y verificaciones cuando hay sesión activa (web <-> app realtime)
        val loggedUser = _currentUser.value
        if (loggedUser != null && supabaseClient.hasSession) {
            refreshAuthenticatedDataFromSupabase(loggedUser)
        }
    }

    private suspend fun refreshAuthenticatedDataFromSupabase(user: Profile) {
        val reqRows = supabaseClient.fetchRows("service_requests", "select=*&order=creado_en.desc").getOrNull()
        val payRows = supabaseClient.fetchRows("payments", "select=*&order=creado_en.desc").getOrNull()
        if (reqRows != null) {
            val payByReq = mutableMapOf<String, JSONObject>()
            if (payRows != null) {
                for (i in 0 until payRows.length()) {
                    val p = payRows.optJSONObject(i) ?: continue
                    val sid = p.optString("solicitud_id")
                    if (sid.isNotBlank() && !payByReq.containsKey(sid)) payByReq[sid] = p
                }
            }
            val cgMap = _caregivers.value.associateBy { it.id }
            val remoteRequests = buildList {
                for (i in 0 until reqRows.length()) {
                    val r = reqRows.optJSONObject(i) ?: continue
                    val rid = r.optString("id")
                    val cgId = r.optString("cuidador_id")
                    val cg = cgMap[cgId]
                    val petObj = r.optJSONObject("mascota")
                    val petName = petObj?.optString("nombre").orEmpty().ifBlank { "Mascota" }
                    val petType = petObj?.optString("tipo").orEmpty().ifBlank { "Perro" }
                    val petBreed = petObj?.optString("raza").orEmpty()
                    val petAge = petObj?.optString("edad").orEmpty()
                    val pay = payByReq[rid]
                    val precio = pay?.optInt("monto_cop", r.optInt("precio_cop", 40000)) ?: r.optInt("precio_cop", 40000)
                    val comision = FeeCalculator.caregiverCommission(precio)
                    val st = RequestStatus.fromDb(r.optString("estado"))
                    val flowRaw = r.optString("flujo_estado")
                    val flow = if (pay?.optString("estado") == "liberado") {
                        BookingFlowStatus.PAGO_LIBERADO
                    } else if (flowRaw.isNotBlank()) {
                        BookingFlowStatus.fromDb(flowRaw)
                    } else if (pay != null) {
                        BookingFlowStatus.PAGADO_POR_VERIFICAR
                    } else {
                        BookingFlowStatus.SOLICITADO
                    }
                    add(
                        ServiceRequest(
                            id = rid,
                            clienteId = r.optString("cliente_id"),
                            clienteNombre = r.optString("cliente_nombre").ifBlank { user.nombre },
                            clienteTelefono = "",
                            cuidadorId = cgId,
                            cuidadorNombre = cg?.nombre ?: "Cuidador Cuido",
                            cuidadorTelefono = cg?.telefono ?: "",
                            cuidadorZona = cg?.zona ?: "Medellín",
                            servicio = r.optString("servicio").ifBlank { "Servicio" },
                            mascotaResumen = listOf(petName, petType, petBreed, petAge).filter { it.isNotBlank() }.joinToString(" · "),
                            mascotaNombre = petName,
                            mascotaTipo = petType,
                            mascotaRaza = petBreed,
                            mascotaEdad = petAge,
                            fecha = r.optString("fecha"),
                            hora = r.optString("hora").take(5).ifBlank { "09:00" },
                            mensaje = r.optString("mensaje"),
                            estado = st,
                            flujoEstado = flow,
                            precioBaseCop = precio,
                            tarifaClienteCop = 0,
                            comisionCuidadorCop = comision,
                            totalPagadoCop = precio,
                            metodoPago = PaymentMethod.fromDb(pay?.optString("metodo")),
                            comprobanteCodigo = pay?.optString("folio")?.ifBlank { "CUIDO-${rid.take(6).uppercase()}" } ?: "CUIDO-${rid.take(6).uppercase()}",
                            comprobanteFotoUri = pay?.optString("comprobante_url")?.takeIf { it.isNotBlank() },
                            pagoProtegidoLiberado = flow == BookingFlowStatus.PAGO_LIBERADO,
                            caregiverFinishedAt = r.optString("caregiver_finished_at").takeIf { it.isNotBlank() && it != "null" },
                            clientConfirmedAt = r.optString("client_confirmed_at").takeIf { it.isNotBlank() && it != "null" },
                            creadoEn = r.optString("creado_en").take(10)
                        )
                    )
                }
            }
            val remoteIds = remoteRequests.map { it.id }.toSet()
            _requests.update { current ->
                remoteRequests + current.filter { it.id !in remoteIds && !it.id.contains("-") }
            }
        }

        val verRows = supabaseClient.fetchRows("caregiver_verifications", "select=*&order=creado_en.desc").getOrNull()
        if (verRows != null && verRows.length() > 0) {
            val cgMap = _caregivers.value.associateBy { it.id }
            val remoteVers = buildList {
                for (i in 0 until verRows.length()) {
                    val v = verRows.optJSONObject(i) ?: continue
                    val cgId = v.optString("caregiver_id")
                    add(
                        CaregiverVerification(
                            id = v.optString("id"),
                            caregiverId = cgId,
                            caregiverName = cgMap[cgId]?.nombre ?: "Cuidador",
                            documentoTipo = VerificationDocType.fromDb(v.optString("documento_tipo")),
                            frenteUrl = v.optString("frente_url").takeIf { it.isNotBlank() },
                            reversoUrl = v.optString("reverso_url").takeIf { it.isNotBlank() },
                            metodo = VerificationMethod.fromDb(v.optString("metodo")),
                            qrToken = v.optString("qr_token").takeIf { it.isNotBlank() },
                            estado = VerificationStatus.fromDb(v.optString("estado"))
                        )
                    )
                }
            }
            if (remoteVers.isNotEmpty()) {
                val rIds = remoteVers.map { it.caregiverId }.toSet()
                _verifications.update { cur -> remoteVers + cur.filter { it.caregiverId !in rIds } }
            }
        }

        // Sincronizar conversaciones y mensajes de Chat Cuido (web <-> app realtime)
        val convRows = supabaseClient.fetchRows("conversations", "select=id,cliente_id,cuidador_id").getOrNull()
        val msgRows = supabaseClient.fetchRows("chat_messages", "select=*&order=creado_en.asc&limit=500").getOrNull()
        if (convRows != null && msgRows != null) {
            val convThreadMap = mutableMapOf<String, String>()
            for (i in 0 until convRows.length()) {
                val cv = convRows.optJSONObject(i) ?: continue
                val id = cv.optString("id")
                val cli = cv.optString("cliente_id")
                val cg = cv.optString("cuidador_id")
                if (id.isNotBlank() && cli.isNotBlank() && cg.isNotBlank()) {
                    convThreadMap[id] = buildChatThreadKey(cli, cg)
                }
            }
            val syncedMsgs = buildList {
                for (i in 0 until msgRows.length()) {
                    val m = msgRows.optJSONObject(i) ?: continue
                    val id = m.optString("id")
                    val convId = m.optString("conversation_id")
                    val tKey = m.optString("thread_key").ifBlank { convThreadMap[convId].orEmpty() }
                    if (id.isBlank() || tKey.isBlank()) continue
                    val senderId = m.optString("autor_id").ifBlank { m.optString("sender_id") }
                    add(
                        ChatMessage(
                            id = id,
                            threadKey = tKey,
                            senderId = senderId,
                            senderName = if (senderId == user.id) user.nombre else "Usuario Cuido",
                            senderRole = if (senderId == user.id) user.rol else UserRole.CLIENTE,
                            text = m.optString("texto").ifBlank { m.optString("text") },
                            timestamp = m.optString("creado_en").drop(11).take(5).ifBlank { "Ahora" }
                        )
                    )
                }
            }
            if (syncedMsgs.isNotEmpty()) {
                val remoteIds = syncedMsgs.map { it.id }.toSet()
                _chatMessages.update { cur ->
                    val localStoreAndPending = cur.filter { it.threadKey.startsWith("store__") || (it.id !in remoteIds && !it.id.matches(Regex("^[0-9a-f-]{36}$"))) }
                    (localStoreAndPending + syncedMsgs).distinctBy { it.id }
                }
            }
        }

        if (user.isAdmin) {
            val alertRows = supabaseClient.fetchRows("anti_bypass_alerts", "select=*&order=creado_en.desc&limit=100").getOrNull()
            if (alertRows != null) {
                val remoteAlerts = buildList {
                    for (i in 0 until alertRows.length()) {
                        val a = alertRows.optJSONObject(i) ?: continue
                        add(
                            AntiBypassAlert(
                                id = a.optString("id"),
                                userId = a.optString("user_id"),
                                userName = a.optString("user_name").ifBlank { "Usuario Cuido" },
                                userEmail = a.optString("user_email"),
                                userRole = a.optString("user_role").ifBlank { "cliente" },
                                conversationId = a.optString("conversation_id"),
                                conversationType = a.optString("conversation_type").ifBlank { "cuidador" },
                                messageText = a.optString("message_text"),
                                detectedReason = a.optString("detected_reason"),
                                platform = a.optString("platform").ifBlank { "web" },
                                createdAt = a.optString("creado_en")
                            )
                        )
                    }
                }
                _antiBypassAlerts.value = remoteAlerts
            }
        }
    }

    private fun fallbackCaregiverDrawable(categoria: ServiceCategory): Int = when (categoria) {
        ServiceCategory.PASEOS -> R.drawable.img_slide_paseo
        ServiceCategory.GUARDERIA -> R.drawable.img_guarderia
        ServiceCategory.ALOJAMIENTO -> R.drawable.img_slide_juntos
        ServiceCategory.CUIDADO_MASCOTA -> R.drawable.img_slide_perro_dorado
        ServiceCategory.VISITAS_GATOS -> R.drawable.img_slide_gato
        ServiceCategory.BANO -> R.drawable.img_mascota_bulldog
        ServiceCategory.ADIESTRAMIENTO -> R.drawable.img_slide_perro_dorado
        ServiceCategory.VETERINARIO -> R.drawable.img_alojamiento_patio
        ServiceCategory.TODOS -> R.drawable.img_slide_paseo
    }

    private fun storeFallbackImage(categoria: StoreCategory): Int = when (categoria) {
        StoreCategory.ALIMENTOS -> R.drawable.img_tienda_alimentos
        StoreCategory.ACCESORIOS -> R.drawable.img_tienda_accesorios
        StoreCategory.VETERINARIA -> R.drawable.img_tienda_veterinaria
        StoreCategory.PELUQUERIA -> R.drawable.img_cuidador_bano
        StoreCategory.OTRO -> R.drawable.img_tienda_accesorios
        StoreCategory.TODAS -> R.drawable.img_tienda_alimentos
    }

    suspend fun registerStore(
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
        dataAuthAccepted: Boolean = false
    ): Result<Profile> {
        if (!contractAccepted) {
            return Result.failure(IllegalStateException("Debes leer y aceptar el contrato de tienda aliada Cuido."))
        }
        if (!dataAuthAccepted) {
            return Result.failure(IllegalStateException("Para crear tu cuenta debes autorizar el tratamiento de tus datos personales."))
        }
        val cleanEmail = correo.trim().lowercase()
        if (!isSupabaseConnected && localAccounts.containsKey(cleanEmail)) {
            return Result.failure(EmailAlreadyRegisteredException(cleanEmail))
        }

        var ownerId = "store-owner-${UUID.randomUUID().toString().take(8)}"
        var storeRowId = "store-${UUID.randomUUID().toString().take(8)}"
        val acceptedAt = nowIso()

        val anchorZone = if (sector.isNotBlank() && ValleAburraCoordinates.zoneAnchors.any { it.name.equals(sector.trim(), true) }) {
            sector.trim()
        } else zona
        val (baseLat, baseLng) = ValleAburraCoordinates.forZone(anchorZone)
        val finalLat = baseLat + ((nombre.hashCode() % 9) - 4) * 0.0006
        val finalLng = baseLng + ((direccion.hashCode() % 9) - 4) * 0.0006

        var finalStorePhoto = fotoLocalUri
        val finalProducts = mutableListOf<StoreProduct>()

        if (isSupabaseConnected) {
            val metadata = JSONObject().apply {
                put("nombre", nombre.trim())
                put("rol", UserRole.TIENDA.dbValue)
                put("telefono", telefono.trim())
                put("zona", zona)
            }
            val authRes = supabaseClient.signUp(cleanEmail, password, metadata)
            if (authRes.isFailure) {
                val err = authRes.exceptionOrNull()!!
                if (err.message == "EMAIL_ALREADY_REGISTERED") {
                    return Result.failure(EmailAlreadyRegisteredException(cleanEmail))
                }
                return Result.failure(err)
            }
            val tokens = authRes.getOrThrow()
            ownerId = ensureSessionAfterSignUp(cleanEmail, password, tokens.userId.ifBlank { ownerId })
            if (!supabaseClient.hasSession) {
                val pending = JSONObject().apply {
                    put("role", UserRole.TIENDA.dbValue)
                    put("nombre", nombre.trim())
                    put("correo", cleanEmail)
                    put("telefono", telefono.trim())
                    put("zona", zona)
                    put("sector", sector.trim())
                    put("direccion", direccion.trim())
                    put("descripcion", descripcion.trim())
                    put("horario", horario.trim())
                    put("vende", JSONArray(vende))
                    put("noVende", JSONArray(noVende))
                    put("haceDomicilios", haceDomicilios)
                    put("soloRecogida", soloRecogida)
                    put("plan", plan.name)
                    put("finalLat", finalLat)
                    put("finalLng", finalLng)
                    put("fotoLocalUri", fotoLocalUri ?: "")
                    put("acceptedAt", acceptedAt)
                    put("products", JSONArray(initialProducts.map { prod ->
                        JSONObject().apply {
                            put("nombre", prod.nombre.trim())
                            put("presentacion", prod.presentacion.trim())
                            put("descripcion", prod.descripcion.trim())
                            put("precioCop", prod.precioCop)
                            put("fotoUrl", prod.fotoUrl ?: "")
                        }
                    }))
                }
                preferences?.savePendingRegistration(cleanEmail, pending.toString())
                initialProducts.forEachIndexed { idx, prod ->
                    finalProducts.add(
                        prod.copy(
                            id = prod.id.ifBlank { "prod-${UUID.randomUUID().toString().take(8)}-$idx" },
                            storeId = storeRowId,
                            orden = idx
                        )
                    )
                }
            } else {
                val persisted = persistStoreToSupabase(
                    ownerId = ownerId,
                    nombre = nombre.trim(),
                    cleanEmail = cleanEmail,
                    telefono = telefono.trim(),
                    zona = zona,
                    sector = sector.trim(),
                    direccion = direccion.trim(),
                    descripcion = descripcion.trim(),
                    horario = horario.trim(),
                    vende = vende,
                    noVende = noVende,
                    haceDomicilios = haceDomicilios,
                    soloRecogida = soloRecogida,
                    plan = plan,
                    finalLat = finalLat,
                    finalLng = finalLng,
                    acceptedAt = acceptedAt,
                    fotoLocalUri = fotoLocalUri,
                    initialProducts = initialProducts
                )
                if (persisted.isFailure) return Result.failure(persisted.exceptionOrNull()!!)
                val (remoteStoreId, storePhoto, savedProds) = persisted.getOrThrow()
                storeRowId = remoteStoreId
                finalStorePhoto = storePhoto
                finalProducts.addAll(savedProds)
            }
        } else {
            initialProducts.forEachIndexed { idx, prod ->
                finalProducts.add(
                    prod.copy(
                        id = prod.id.ifBlank { "prod-${UUID.randomUUID().toString().take(8)}-$idx" },
                        storeId = storeRowId,
                        orden = idx
                    )
                )
            }
        }

        val profile = Profile(
            id = ownerId,
            nombre = nombre.trim(),
            correo = cleanEmail,
            telefono = telefono.trim(),
            rol = UserRole.TIENDA,
            roles = setOf(UserRole.TIENDA),
            fotoUrl = finalStorePhoto,
            avatarRes = storeFallbackImage(categoria),
            zona = zona,
            contractAcceptedAt = acceptedAt,
            contractVersion = CUIDO_CONTRACT_VERSION,
            dataAuthAcceptedAt = acceptedAt,
            dataAuthVersion = CUIDO_DATA_AUTH_VERSION,
            dataAuthRole = UserRole.TIENDA.dbValue,
            dataAuthPlatform = "app"
        )

        val newStore = AlliedStore(
            id = storeRowId,
            ownerId = ownerId,
            nombre = nombre.trim(),
            correo = cleanEmail,
            telefono = telefono.trim(),
            zona = zona,
            sector = sector.trim().ifBlank { zona },
            direccion = direccion.trim(),
            categoria = categoria,
            descripcion = descripcion.trim(),
            fotoUrl = finalStorePhoto,
            fotoRes = storeFallbackImage(categoria),
            horario = horario.trim(),
            vende = vende,
            noVende = noVende,
            haceDomicilios = haceDomicilios,
            soloRecogida = soloRecogida,
            plan = plan,
            estado = StoreStatus.PENDIENTE,
            contractAcceptedAt = acceptedAt,
            esEjemplo = false,
            latitud = finalLat,
            longitud = finalLng,
            products = finalProducts
        )

        localAccounts[cleanEmail] = password to profile
        _stores.update { listOf(newStore) + it }
        preferences?.saveSession(
            keepSignedIn = true,
            email = cleanEmail,
            userId = ownerId,
            accessToken = supabaseClient.accessToken,
            refreshToken = supabaseClient.refreshToken,
            activeRoleDb = UserRole.TIENDA.dbValue,
            cachedProfileJson = profileToJson(profile)
        )
        _currentUser.value = profile
        _currentPet.value = null
        persistSnapshot()
        return Result.success(profile)
    }

    suspend fun updateStoreProfile(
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
        val currentStore = _stores.value.find { it.id == storeId }
        val uploaded = if (fotoUrl != null && currentStore != null) {
            uploadLocalImageIfNeeded(fotoUrl, "fotos", "stores/${currentStore.ownerId}/logo.webp", true)
        } else fotoUrl

        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "stores",
                "id=eq.$storeId",
                JSONObject().apply {
                    put("nombre", nombre.trim())
                    put("descripcion", descripcion.trim())
                    put("zona", sector.ifBlank { zona })
                    put("direccion", direccion.trim())
                    put("horario", horario.trim())
                    put("hace_domicilios", haceDomicilios)
                    put("solo_recogida", soloRecogida)
                    if (uploaded != null) put("foto_url", uploaded)
                }
            )
        }
        _stores.update { list ->
            list.map { st ->
                if (st.id == storeId) {
                    st.copy(
                        nombre = nombre.trim(),
                        descripcion = descripcion.trim(),
                        zona = zona,
                        sector = sector.trim().ifBlank { zona },
                        direccion = direccion.trim(),
                        horario = horario.trim(),
                        categoria = categoria,
                        haceDomicilios = haceDomicilios,
                        soloRecogida = soloRecogida,
                        fotoUrl = uploaded ?: st.fotoUrl,
                        fotoRes = storeFallbackImage(categoria)
                    )
                } else st
            }
        }
        _currentUser.update { profile ->
            if (profile != null && profile.rol == UserRole.TIENDA) {
                profile.copy(nombre = nombre.trim(), fotoUrl = uploaded ?: profile.fotoUrl)
            } else profile
        }
        persistSnapshot()
    }

    suspend fun addOrUpdateStoreProduct(
        storeId: String,
        productId: String?,
        nombre: String,
        presentacion: String,
        precioCop: Int,
        descripcion: String,
        fotoUrl: String?,
        removePhoto: Boolean = false
    ) {
        val targetStore = _stores.value.find { it.id == storeId }
        var finalProductId = productId ?: "prod-${UUID.randomUUID().toString().take(8)}"
        val resolvedPhotoUrl = when {
            removePhoto -> null
            fotoUrl != null && targetStore != null ->
                uploadLocalImageIfNeeded(fotoUrl, "fotos", "stores/${targetStore.ownerId}/prod_$finalProductId.webp", true)
            else -> targetStore?.products?.find { it.id == productId }?.fotoUrl
        }

        if (isSupabaseConnected && supabaseClient.hasSession) {
            val json = JSONObject().apply {
                put("store_id", storeId)
                put("nombre", nombre.trim())
                put("presentacion", presentacion.trim())
                put("precio_cop", precioCop)
                put("descripcion", descripcion.trim())
                put("foto_url", resolvedPhotoUrl ?: "")
                put("activo", true)
            }
            if (productId == null) {
                val inserted = supabaseClient.insertRow("store_products", json).getOrNull()
                val remoteId = inserted?.optJSONObject(0)?.optString("id")
                if (!remoteId.isNullOrBlank()) finalProductId = remoteId
            } else {
                supabaseClient.updateRow("store_products", "id=eq.$productId", json)
            }
        }

        val existingFallback = if (removePhoto) null else targetStore?.products?.find { it.id == productId }?.fallbackRes
        val product = StoreProduct(
            id = finalProductId,
            storeId = storeId,
            nombre = nombre.trim(),
            presentacion = presentacion.trim(),
            precioCop = precioCop,
            fotoUrl = resolvedPhotoUrl,
            fallbackRes = existingFallback,
            descripcion = descripcion.trim()
        )
        _stores.update { list ->
            list.map { st ->
                if (st.id == storeId) {
                    val updatedProducts = if (productId == null) {
                        st.products + product
                    } else {
                        st.products.map { p -> if (p.id == productId) product else p }
                    }
                    st.copy(products = updatedProducts)
                } else st
            }
        }
        persistSnapshot()
    }

    suspend fun deleteStoreProduct(storeId: String, productId: String) {
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.deleteRow("store_products", "id=eq.$productId")
        }
        _stores.update { list ->
            list.map { st ->
                if (st.id == storeId) st.copy(products = st.products.filterNot { it.id == productId }) else st
            }
        }
        persistSnapshot()
    }

    suspend fun adminApproveStore(storeId: String, plan: StorePlan, status: StoreStatus) {
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "stores",
                "id=eq.$storeId",
                JSONObject().apply {
                    put("plan", plan.dbValue)
                    put("activo", status == StoreStatus.ACTIVA)
                }
            )
        }
        var approvedStore: AlliedStore? = null
        _stores.update { list ->
            list.map { st ->
                if (st.id == storeId) {
                    val updated = st.copy(plan = plan, estado = status)
                    approvedStore = updated
                    updated
                } else st
            }
        }
        val st = approvedStore
        if (st != null && status == StoreStatus.ACTIVA && plan == StorePlan.PREMIUM) {
            val alreadyPosted = _communityPosts.value.any {
                it.authorId == st.ownerId && it.caption.contains(st.nombre, ignoreCase = true)
            }
            if (!alreadyPosted) {
                val post = CommunityPost(
                    id = "post-store-${UUID.randomUUID().toString().take(8)}",
                    authorId = st.ownerId,
                    authorName = st.nombre,
                    authorRole = UserRole.TIENDA,
                    authorAvatarRes = st.fotoRes,
                    authorAvatarUri = st.fotoUrl,
                    zone = st.sector.ifBlank { st.zona },
                    petName = "Tienda Premium Cuido",
                    topic = CommunityTopic.RECOMENDACIONES,
                    caption = "¡Bienvenida ${st.nombre} (${st.categoria.label}) en ${st.sector}, ${st.zona}! ${st.descripcion} Visítala o escríbele por Chat Cuido.",
                    photoLocalUri = st.fotoUrl,
                    fallbackRes = st.fotoRes,
                    likesCount = 1,
                    likedByMe = false,
                    comments = emptyList(),
                    createdAt = "Destacado Premium",
                    isExample = false
                )
                _communityPosts.update { listOf(post) + it }
            }
        }
        persistSnapshot()
    }

    suspend fun sendStoreChatMessage(
        clientId: String,
        storeId: String,
        text: String,
        productoId: String? = null
    ): Result<ChatMessage> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Inicia sesión o regístrate como cliente para escribir a la tienda."))
        val clean = text.trim()
        if (clean.isBlank()) {
            return Result.failure(IllegalArgumentException("Escribe un mensaje antes de enviar."))
        }
        val bypassReason = detectAntiBypassReason(clean)
        val threadKey = buildStoreChatThreadKey(clientId, storeId)
        val msg = ChatMessage(
            id = "msg-${UUID.randomUUID().toString().take(8)}",
            threadKey = threadKey,
            senderId = user.id,
            senderName = user.nombre,
            senderRole = user.rol,
            text = clean,
            timestamp = nowTimeDisplay()
        )
        var convIdForAlert = threadKey
        if (isSupabaseConnected && supabaseClient.hasSession) {
            val convRes = supabaseClient.upsertRow(
                "store_conversations",
                JSONObject().apply {
                    put("cliente_id", clientId)
                    put("store_id", storeId)
                    if (!productoId.isNullOrBlank()) put("producto_id", productoId)
                },
                "cliente_id,store_id"
            ).getOrNull()
            val convId = convRes?.optJSONObject(0)?.optString("id")
            if (!convId.isNullOrBlank()) {
                convIdForAlert = convId
                supabaseClient.insertRow(
                    "store_chat_messages",
                    JSONObject().apply {
                        put("conversation_id", convId)
                        put("autor_id", user.id)
                        put("texto", clean)
                    }
                )
            }
        }
        if (bypassReason != null) {
            _chatAntiBypassWarning.value = CUIDO_ANTI_BYPASS_WARNING
            recordAntiBypassAlert(user, convIdForAlert, "tienda", clean, bypassReason)
        } else {
            _chatAntiBypassWarning.value = null
        }
        _chatMessages.update { it + msg }
        return Result.success(msg)
    }

    suspend fun resendConfirmationEmail(email: String): Result<Unit> {
        val clean = email.trim().lowercase()
        if (clean.isBlank() || !clean.contains("@")) {
            return Result.failure(IllegalArgumentException("Ingresa un correo electrónico válido."))
        }
        if (!isSupabaseConnected) {
            return Result.success(Unit)
        }
        return supabaseClient.resendConfirmationEmail(clean)
    }

    private suspend fun completePendingRegistrationIfAny(userId: String, cleanEmail: String): Profile? {
        val raw = preferences?.loadPendingRegistration(cleanEmail) ?: return null
        val json = runCatching { JSONObject(raw) }.getOrNull() ?: return null
        val role = UserRole.fromDb(json.optString("role"))
        val acceptedAt = json.optString("acceptedAt").ifBlank { nowIso() }
        val nombre = json.optString("nombre").ifBlank { cleanEmail.substringBefore("@") }
        val telefono = json.optString("telefono")
        val zona = json.optString("zona").ifBlank { "Medellín" }

        when (role) {
            UserRole.CUIDADOR -> {
                val categoria = ServiceCategory.fromDb(json.optString("categoria"))
                val anosExperiencia = json.optInt("anosExperiencia", 2)
                val experiencia = json.optString("experiencia")
                val finalLat = json.optDouble("latitud", 6.2442)
                val finalLng = json.optDouble("longitud", -75.5812)
                val fotoPerfilUri = json.optString("fotoPerfilUri").takeIf { it.isNotBlank() }
                val bannerUrisArr = json.optJSONArray("bannerUris") ?: JSONArray()
                val bannerUris = buildList {
                    for (i in 0 until bannerUrisArr.length()) {
                        bannerUrisArr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
                    }
                }
                val servicesArr = json.optJSONArray("services") ?: JSONArray()
                val services = buildList {
                    for (i in 0 until servicesArr.length()) {
                        val sObj = servicesArr.optJSONObject(i) ?: continue
                        val tipo = runCatching { ServiceCategory.valueOf(sObj.optString("tipo")) }.getOrNull()
                            ?: ServiceCategory.PASEOS
                        val unidad = runCatching { ServiceUnit.valueOf(sObj.optString("unidad")) }.getOrNull()
                            ?: ServiceUnit.DIA
                        add(
                            CaregiverServiceItem(
                                id = "srv-${UUID.randomUUID().toString().take(8)}-$i",
                                caregiverId = "",
                                tipo = tipo,
                                zona = sObj.optString("zona").ifBlank { zona },
                                precioCop = sObj.optInt("precioCop", 35000),
                                unidad = unidad,
                                experiencia = sObj.optString("experiencia")
                            )
                        )
                    }
                }
                val res = persistCaregiverToSupabase(
                    userId = userId,
                    nombre = nombre,
                    cleanEmail = cleanEmail,
                    telefono = telefono,
                    categoria = categoria,
                    anosExperiencia = anosExperiencia,
                    experiencia = experiencia,
                    zona = zona,
                    finalLat = finalLat,
                    finalLng = finalLng,
                    acceptedAt = acceptedAt,
                    servicesFinal = services,
                    fotoPerfilUri = fotoPerfilUri,
                    bannerUris = bannerUris
                )
                if (res.isSuccess) {
                    preferences?.clearPendingRegistration(cleanEmail)
                    return fetchSupabaseProfile(userId)
                }
            }

            UserRole.TIENDA -> {
                val sector = json.optString("sector").ifBlank { zona }
                val direccion = json.optString("direccion")
                val descripcion = json.optString("descripcion")
                val horario = json.optString("horario")
                val vendeArr = json.optJSONArray("vende") ?: JSONArray()
                val vende = buildList {
                    for (i in 0 until vendeArr.length()) {
                        vendeArr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
                    }
                }
                val noVendeArr = json.optJSONArray("noVende") ?: JSONArray()
                val noVende = buildList {
                    for (i in 0 until noVendeArr.length()) {
                        noVendeArr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
                    }
                }
                val haceDomicilios = json.optBoolean("haceDomicilios", true)
                val soloRecogida = json.optBoolean("soloRecogida", false)
                val plan = runCatching { StorePlan.valueOf(json.optString("plan")) }.getOrNull() ?: StorePlan.BASICO
                val finalLat = json.optDouble("finalLat", 6.2442)
                val finalLng = json.optDouble("finalLng", -75.5812)
                val fotoLocalUri = json.optString("fotoLocalUri").takeIf { it.isNotBlank() }
                val prodsArr = json.optJSONArray("products") ?: JSONArray()
                val prods = buildList {
                    for (i in 0 until prodsArr.length()) {
                        val pObj = prodsArr.optJSONObject(i) ?: continue
                        add(
                            StoreProduct(
                                id = "prod-${UUID.randomUUID().toString().take(8)}-$i",
                                storeId = "",
                                nombre = pObj.optString("nombre"),
                                presentacion = pObj.optString("presentacion"),
                                descripcion = pObj.optString("descripcion"),
                                precioCop = pObj.optInt("precioCop", 0),
                                fotoUrl = pObj.optString("fotoUrl").takeIf { it.isNotBlank() },
                                orden = i
                            )
                        )
                    }
                }
                val res = persistStoreToSupabase(
                    ownerId = userId,
                    nombre = nombre,
                    cleanEmail = cleanEmail,
                    telefono = telefono,
                    zona = zona,
                    sector = sector,
                    direccion = direccion,
                    descripcion = descripcion,
                    horario = horario,
                    vende = vende,
                    noVende = noVende,
                    haceDomicilios = haceDomicilios,
                    soloRecogida = soloRecogida,
                    plan = plan,
                    finalLat = finalLat,
                    finalLng = finalLng,
                    acceptedAt = acceptedAt,
                    fotoLocalUri = fotoLocalUri,
                    initialProducts = prods
                )
                if (res.isSuccess) {
                    preferences?.clearPendingRegistration(cleanEmail)
                    return fetchSupabaseProfile(userId)
                }
            }

            else -> {
                val petTipo = runCatching { PetType.valueOf(json.optString("petTipo")) }.getOrNull() ?: PetType.PERRO
                val res = persistClientToSupabase(
                    userId = userId,
                    nombre = nombre,
                    cleanEmail = cleanEmail,
                    telefono = telefono,
                    clientFotoUri = json.optString("clientFotoUri").takeIf { it.isNotBlank() },
                    petNombre = json.optString("petNombre").ifBlank { "Mi mascota" },
                    petTipo = petTipo,
                    petRaza = json.optString("petRaza"),
                    petEdad = json.optString("petEdad"),
                    petFotoUri = json.optString("petFotoUri").takeIf { it.isNotBlank() },
                    acceptedAt = acceptedAt
                )
                if (res.isSuccess) {
                    preferences?.clearPendingRegistration(cleanEmail)
                    return fetchSupabaseProfile(userId)
                }
            }
        }
        return null
    }

    private suspend fun ensureSessionAfterSignUp(
        cleanEmail: String,
        password: String,
        fallbackUserId: String
    ): String {
        if (supabaseClient.hasSession) return fallbackUserId
        val loginTry = supabaseClient.signIn(cleanEmail, password)
        val loggedTokens = loginTry.getOrNull()
        return loggedTokens?.userId?.takeIf { it.isNotBlank() } ?: fallbackUserId
    }

    private fun profileToJson(p: Profile): String = JSONObject().apply {
        put("id", p.id)
        put("nombre", p.nombre)
        put("correo", p.correo)
        put("telefono", p.telefono)
        put("rol", p.rol.dbValue)
        put("roles", JSONArray(p.roles.map { it.dbValue }))
        put("fotoUrl", p.fotoUrl ?: "")
        put("zona", p.zona)
        put("contractAcceptedAt", p.contractAcceptedAt ?: "")
        put("contractVersion", p.contractVersion)
        put("dataAuthAcceptedAt", p.dataAuthAcceptedAt ?: "")
        put("dataAuthVersion", p.dataAuthVersion ?: "")
        put("dataAuthRole", p.dataAuthRole ?: "")
        put("dataAuthPlatform", p.dataAuthPlatform ?: "")
    }.toString()

    private fun profileFromJson(raw: String): Profile? = runCatching {
        val o = JSONObject(raw)
        val email = o.optString("correo").trim().lowercase()
        val id = o.optString("id")
        if (id.isBlank() && email.isBlank()) return@runCatching null
        val rol = if (email == CUIDO_ADMIN_EMAIL) UserRole.ADMIN else UserRole.fromDb(o.optString("rol"))
        val rolesArr = o.optJSONArray("roles")
        val rolesSet = buildSet {
            if (rolesArr != null) {
                for (i in 0 until rolesArr.length()) {
                    add(UserRole.fromDb(rolesArr.optString(i)))
                }
            }
            add(rol)
            if (rol == UserRole.CUIDADOR) add(UserRole.CLIENTE)
            if (email == CUIDO_ADMIN_EMAIL) add(UserRole.ADMIN)
        }
        Profile(
            id = id,
            nombre = o.optString("nombre").ifBlank { email.substringBefore("@") },
            correo = email,
            telefono = o.optString("telefono"),
            rol = rol,
            roles = rolesSet,
            fotoUrl = o.optString("fotoUrl").takeIf { it.isNotBlank() },
            zona = o.optString("zona").ifBlank { "Medellín" },
            contractAcceptedAt = o.optString("contractAcceptedAt").takeIf { it.isNotBlank() },
            contractVersion = o.optString("contractVersion").ifBlank { CUIDO_CONTRACT_VERSION },
            dataAuthAcceptedAt = o.optString("dataAuthAcceptedAt").takeIf { it.isNotBlank() },
            dataAuthVersion = o.optString("dataAuthVersion").takeIf { it.isNotBlank() },
            dataAuthRole = o.optString("dataAuthRole").takeIf { it.isNotBlank() },
            dataAuthPlatform = o.optString("dataAuthPlatform").takeIf { it.isNotBlank() }
        )
    }.getOrNull()

    private fun petToJson(pet: Pet): String = JSONObject().apply {
        put("id", pet.id)
        put("profileId", pet.profileId)
        put("nombre", pet.nombre)
        put("tipo", pet.tipo.label)
        put("raza", pet.raza)
        put("edad", pet.edad)
        put("cuidadosEspeciales", pet.cuidadosEspeciales)
        put("fotoUrl", pet.fotoUrl ?: "")
    }.toString()

    private fun petFromJson(raw: String): Pet? = runCatching {
        val o = JSONObject(raw)
        val nombre = o.optString("nombre")
        if (nombre.isBlank()) return@runCatching null
        Pet(
            id = o.optString("id"),
            profileId = o.optString("profileId"),
            nombre = nombre,
            tipo = PetType.entries.find { it.label.equals(o.optString("tipo"), true) } ?: PetType.PERRO,
            raza = o.optString("raza"),
            edad = o.optString("edad"),
            cuidadosEspeciales = o.optString("cuidadosEspeciales"),
            fotoUrl = o.optString("fotoUrl").takeIf { it.isNotBlank() }
        )
    }.getOrNull()

    private suspend fun persistCaregiverToSupabase(
        userId: String,
        nombre: String,
        cleanEmail: String,
        telefono: String,
        categoria: ServiceCategory,
        anosExperiencia: Int,
        experiencia: String,
        zona: String,
        finalLat: Double,
        finalLng: Double,
        acceptedAt: String,
        servicesFinal: List<CaregiverServiceItem>,
        fotoPerfilUri: String?,
        bannerUris: List<String>
    ): Result<Triple<String, String?, List<String>>> {
        val finalProfilePhoto = uploadLocalImageIfNeeded(fotoPerfilUri, "fotos", "profiles/$userId/avatar.webp", true)
        val finalBanners = bannerUris.mapIndexedNotNull { idx, path ->
            uploadLocalImageIfNeeded(path, "fotos", "caregivers/$userId/banner_$idx.webp", true)
        }
        val preciosMap = servicesFinal.associate {
            "${it.tipo.label} · ${it.zona} (${it.unidad.label})" to it.precioCop
        }
        val profileJson = JSONObject().apply {
            put("id", userId)
            put("nombre", nombre)
            put("correo", cleanEmail)
            put("celular", telefono)
            put("whatsapp", "")
            put("rol", UserRole.CUIDADOR.dbValue)
            put("roles", JSONArray(listOf(UserRole.CUIDADOR.dbValue, UserRole.CLIENTE.dbValue)))
            put("foto_url", finalProfilePhoto ?: "")
            put("zona", zona)
            put("contract_accepted_at", acceptedAt)
            put("contract_version", CUIDO_CONTRACT_VERSION)
            put("data_auth_accepted_at", acceptedAt)
            put("data_auth_version", CUIDO_DATA_AUTH_VERSION)
            put("data_auth_role", UserRole.CUIDADOR.dbValue)
            put("data_auth_platform", "app")
        }
        val profRes = upsertProfileWithDataAuthFallback(profileJson)
        if (profRes.isFailure) return Result.failure(profRes.exceptionOrNull()!!)

        val caregiverJson = JSONObject().apply {
            put("profile_id", userId)
            put("nombre", nombre)
            put("especialidad", "${categoria.label} en $zona")
            put("categoria", categoria.dbValue)
            put("anos_experiencia", anosExperiencia)
            put("experiencia", experiencia)
            put("zona", zona)
            put("zona_detalle", "Sector $zona")
            put("servicios", JSONArray(servicesFinal.map { it.tipo.dbValue }.distinct()))
            put("precios", JSONObject(servicesFinal.associate { it.tipo.dbValue to it.precioCop }))
            put("service_details", JSONArray(servicesFinal.map { srv ->
                JSONObject().apply {
                    put("key", srv.tipo.dbValue)
                    put("zone", srv.zona)
                    put("neighborhood", "")
                    put("priceCop", srv.precioCop)
                    put("priceUnit", srv.unidad.dbValue)
                    put("experienceYears", anosExperiencia)
                }
            }))
            put("activo", true)
            put("verified", false)
            put("calificacion_promedio", 5.0)
            put("latitud", finalLat)
            put("longitud", finalLng)
            put("foto_perfil_url", finalProfilePhoto ?: "")
            put("banners", JSONArray(finalBanners))
        }
        val cgRes = supabaseClient.upsertRow("caregivers", caregiverJson, "profile_id")
        if (cgRes.isFailure) return Result.failure(cgRes.exceptionOrNull()!!)
        val remoteCgId = cgRes.getOrNull()?.optJSONObject(0)?.optString("id")
            ?.takeIf { it.isNotBlank() } ?: "cg-${UUID.randomUUID().toString().take(8)}"
        servicesFinal.forEach { srv ->
            supabaseClient.insertRow(
                "caregiver_services",
                JSONObject().apply {
                    put("caregiver_id", remoteCgId)
                    put("tipo", srv.tipo.label)
                    put("zona", srv.zona)
                    put("precio_cop", srv.precioCop)
                    put("unidad", srv.unidad.dbValue)
                    put("experiencia", srv.experiencia)
                }
            )
        }
        return Result.success(Triple(remoteCgId, finalProfilePhoto, finalBanners))
    }

    private suspend fun persistClientToSupabase(
        userId: String,
        nombre: String,
        cleanEmail: String,
        telefono: String,
        clientFotoUri: String?,
        petNombre: String,
        petTipo: PetType,
        petRaza: String,
        petEdad: String,
        petFotoUri: String?,
        acceptedAt: String
    ): Result<Pair<String?, String?>> {
        val finalClientPhoto = uploadLocalImageIfNeeded(clientFotoUri, "fotos", "profiles/$userId/avatar.webp", true)
        val finalPetPhoto = uploadLocalImageIfNeeded(petFotoUri, "fotos", "pets/$userId/pet.webp", true)
        val profRes = upsertProfileWithDataAuthFallback(
            JSONObject().apply {
                put("id", userId)
                put("nombre", nombre)
                put("correo", cleanEmail)
                put("celular", telefono)
                put("whatsapp", "")
                put("rol", UserRole.CLIENTE.dbValue)
                put("foto_url", finalClientPhoto ?: "")
                put("contract_accepted_at", acceptedAt)
                put("contract_version", CUIDO_CONTRACT_VERSION)
                put("data_auth_accepted_at", acceptedAt)
                put("data_auth_version", CUIDO_DATA_AUTH_VERSION)
                put("data_auth_role", UserRole.CLIENTE.dbValue)
                put("data_auth_platform", "app")
            }
        )
        if (profRes.isFailure) return Result.failure(profRes.exceptionOrNull()!!)
        val petRes = supabaseClient.insertRow(
            "pets",
            JSONObject().apply {
                put("profile_id", userId)
                put("nombre", petNombre)
                put("tipo", petTipo.label)
                put("raza", petRaza)
                put("edad", petEdad)
                put("foto_url", finalPetPhoto ?: "")
            }
        )
        if (petRes.isFailure) return Result.failure(petRes.exceptionOrNull()!!)
        return Result.success(finalClientPhoto to finalPetPhoto)
    }

    private suspend fun persistStoreToSupabase(
        ownerId: String,
        nombre: String,
        cleanEmail: String,
        telefono: String,
        zona: String,
        sector: String,
        direccion: String,
        descripcion: String,
        horario: String,
        vende: List<String>,
        noVende: List<String>,
        haceDomicilios: Boolean,
        soloRecogida: Boolean,
        plan: StorePlan,
        finalLat: Double,
        finalLng: Double,
        acceptedAt: String,
        fotoLocalUri: String?,
        initialProducts: List<StoreProduct>
    ): Result<Triple<String, String?, List<StoreProduct>>> {
        val finalStorePhoto = uploadLocalImageIfNeeded(fotoLocalUri, "fotos", "stores/$ownerId/logo.webp", true)
        val profRes = upsertProfileWithDataAuthFallback(
            JSONObject().apply {
                put("id", ownerId)
                put("nombre", nombre)
                put("correo", cleanEmail)
                put("celular", telefono)
                put("whatsapp", "")
                put("rol", UserRole.TIENDA.dbValue)
                put("foto_url", finalStorePhoto ?: "")
                put("zona", zona)
                put("contract_accepted_at", acceptedAt)
                put("contract_version", CUIDO_CONTRACT_VERSION)
                put("data_auth_accepted_at", acceptedAt)
                put("data_auth_version", CUIDO_DATA_AUTH_VERSION)
                put("data_auth_role", UserRole.TIENDA.dbValue)
                put("data_auth_platform", "app")
            }
        )
        if (profRes.isFailure) return Result.failure(profRes.exceptionOrNull()!!)
        val storeRes = supabaseClient.insertRow(
            "stores",
            JSONObject().apply {
                put("profile_id", ownerId)
                put("nombre", nombre)
                put("direccion", direccion)
                put("zona", sector.ifBlank { zona })
                put("latitud", finalLat)
                put("longitud", finalLng)
                put("vende", JSONArray(vende))
                put("no_vende", JSONArray(noVende))
                put("plan", plan.dbValue)
                put("contract_accepted_at", acceptedAt)
                put("activo", false)
                put("foto_url", finalStorePhoto ?: "")
                put("descripcion", descripcion)
                put("horario", horario)
                put("telefono", telefono)
                put("hace_domicilios", haceDomicilios)
                put("solo_recogida", soloRecogida)
            }
        )
        if (storeRes.isFailure) return Result.failure(storeRes.exceptionOrNull()!!)
        val storeRowId = storeRes.getOrNull()?.optJSONObject(0)?.optString("id")
            ?.takeIf { it.isNotBlank() } ?: "store-${UUID.randomUUID().toString().take(8)}"
        val savedProds = initialProducts.mapIndexed { idx, prod ->
            val prodImg = uploadLocalImageIfNeeded(prod.fotoUrl, "fotos", "stores/$ownerId/prod_$idx.webp", true)
            val insertedProd = supabaseClient.insertRow(
                "store_products",
                JSONObject().apply {
                    put("store_id", storeRowId)
                    put("nombre", prod.nombre.trim())
                    put("presentacion", prod.presentacion.trim())
                    put("descripcion", prod.descripcion.trim())
                    put("precio_cop", prod.precioCop)
                    put("foto_url", prodImg ?: "")
                    put("activo", true)
                    put("orden", idx)
                }
            ).getOrNull()
            val pid = insertedProd?.optJSONObject(0)?.optString("id")?.takeIf { it.isNotBlank() }
                ?: "prod-${UUID.randomUUID().toString().take(8)}"
            prod.copy(id = pid, storeId = storeRowId, fotoUrl = prodImg, orden = idx)
        }
        return Result.success(Triple(storeRowId, finalStorePhoto, savedProds))
    }

    suspend fun loadUserSettingsFor(userId: String) {
        val prefs = preferences ?: return
        val raw = runCatching { prefs.loadUserSettingsJson(userId) }.getOrNull()
        if (raw.isNullOrBlank()) {
            _userSettings.value = CuidoUserSettings()
            return
        }
        runCatching {
            val o = JSONObject(raw)
            val addrs = buildList {
                val arr = o.optJSONArray("savedAddresses")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val a = arr.optJSONObject(i) ?: continue
                        add(
                            SavedAddress(
                                id = a.optString("id"),
                                label = a.optString("label"),
                                zona = a.optString("zona"),
                                direccion = a.optString("direccion"),
                                referencia = a.optString("referencia"),
                                isDefault = a.optBoolean("isDefault", false)
                            )
                        )
                    }
                }
            }
            val pays = buildList {
                val arr = o.optJSONArray("savedPaymentMethods")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val p = arr.optJSONObject(i) ?: continue
                        add(
                            SavedPaymentMethod(
                                id = p.optString("id"),
                                method = PaymentMethod.fromDb(p.optString("method")),
                                alias = p.optString("alias"),
                                accountHint = p.optString("accountHint"),
                                isDefault = p.optBoolean("isDefault", false)
                            )
                        )
                    }
                }
            }
            val readIds = buildSet {
                val arr = o.optJSONArray("readNotificationIds")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val v = arr.optString(i)
                        if (v.isNotBlank()) add(v)
                    }
                }
            }
            _userSettings.value = CuidoUserSettings(
                pushChatMessages = o.optBoolean("pushChatMessages", true),
                pushNewRequests = o.optBoolean("pushNewRequests", true),
                pushStatusChanges = o.optBoolean("pushStatusChanges", true),
                pushPaymentsReceipts = o.optBoolean("pushPaymentsReceipts", true),
                pushServiceReminders = o.optBoolean("pushServiceReminders", true),
                pushCuidoNews = o.optBoolean("pushCuidoNews", true),
                appearanceMode = CuidoAppearanceMode.fromDb(o.optString("appearanceMode")),
                country = o.optString("country").ifBlank { "Colombia" },
                language = o.optString("language").ifBlank { "Español" },
                fontScale = CuidoFontScale.fromDb(o.optString("fontScale")),
                notificationSound = o.optBoolean("notificationSound", true),
                notificationVibration = o.optBoolean("notificationVibration", true),
                emergencyContactName = o.optString("emergencyContactName"),
                emergencyContactPhone = o.optString("emergencyContactPhone"),
                savedAddresses = addrs,
                savedPaymentMethods = pays,
                readNotificationIds = readIds
            )
        }
    }

    suspend fun updateUserSettings(transform: (CuidoUserSettings) -> CuidoUserSettings) {
        val updated = transform(_userSettings.value)
        _userSettings.value = updated
        val uid = _currentUser.value?.id ?: return
        val prefs = preferences ?: return
        val json = JSONObject().apply {
            put("pushChatMessages", updated.pushChatMessages)
            put("pushNewRequests", updated.pushNewRequests)
            put("pushStatusChanges", updated.pushStatusChanges)
            put("pushPaymentsReceipts", updated.pushPaymentsReceipts)
            put("pushServiceReminders", updated.pushServiceReminders)
            put("pushCuidoNews", updated.pushCuidoNews)
            put("appearanceMode", updated.appearanceMode.dbValue)
            put("country", updated.country)
            put("language", updated.language)
            put("fontScale", updated.fontScale.dbValue)
            put("notificationSound", updated.notificationSound)
            put("notificationVibration", updated.notificationVibration)
            put("emergencyContactName", updated.emergencyContactName)
            put("emergencyContactPhone", updated.emergencyContactPhone)
            put("savedAddresses", JSONArray().apply {
                updated.savedAddresses.forEach { a ->
                    put(JSONObject().apply {
                        put("id", a.id)
                        put("label", a.label)
                        put("zona", a.zona)
                        put("direccion", a.direccion)
                        put("referencia", a.referencia)
                        put("isDefault", a.isDefault)
                    })
                }
            })
            put("savedPaymentMethods", JSONArray().apply {
                updated.savedPaymentMethods.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("method", p.method.dbValue)
                        put("alias", p.alias)
                        put("accountHint", p.accountHint)
                        put("isDefault", p.isDefault)
                    })
                }
            })
            put("readNotificationIds", JSONArray(updated.readNotificationIds.toList()))
        }.toString()
        prefs.saveUserSettingsJson(
            userId = uid,
            json = json,
            appearanceDb = updated.appearanceMode.dbValue,
            fontScaleDb = updated.fontScale.dbValue
        )
    }

    suspend fun updateUserZone(newZone: String) {
        val user = _currentUser.value ?: return
        val cleanZone = newZone.trim().ifBlank { "Medellín" }
        val updated = user.copy(zona = cleanZone)
        _currentUser.value = updated
        _allClients.value = _allClients.value.map { if (it.id == user.id) updated else it }
        localAccounts[user.correo.lowercase()]?.let { (pwd, _) ->
            localAccounts[user.correo.lowercase()] = pwd to updated
        }
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.updateRow(
                "profiles",
                "id=eq.${user.id}",
                JSONObject().apply { put("zona", cleanZone) }
            )
        }
        persistSnapshot()
    }

    suspend fun changeOwnPassword(newPassword: String): Result<Unit> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Inicia sesión para cambiar tu contraseña."))
        if (isSupabaseConnected) {
            val res = supabaseClient.updateOwnPassword(newPassword)
            if (res.isFailure) return res
        }
        localAccounts[user.correo.lowercase()]?.let { (_, p) ->
            localAccounts[user.correo.lowercase()] = newPassword to p
        }
        return Result.success(Unit)
    }

    suspend fun submitServiceReview(
        request: ServiceRequest,
        rating: Double,
        comment: String
    ): Result<Unit> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Inicia sesión para calificar."))
        val existing = _reviews.value.any {
            it.cuidadorId == request.cuidadorId && it.clienteId == user.id &&
                it.solicitudId == request.id
        }
        if (existing) {
            return Result.failure(IllegalStateException("Ya enviaste una reseña para este servicio."))
        }
        val cleanComment = comment.trim()
        if (cleanComment.length < 4) {
            return Result.failure(IllegalStateException("Escribe un comentario breve sobre el servicio."))
        }
        val stars = rating.toInt().coerceIn(1, 5)
        val reviewId = "rev-${UUID.randomUUID().toString().take(8)}"
        val newReview = Review(
            id = reviewId,
            clienteId = user.id,
            clienteNombre = user.nombre,
            clienteAvatarUri = user.fotoUrl,
            cuidadorId = request.cuidadorId,
            solicitudId = request.id,
            estrellas = stars,
            comentario = cleanComment,
            creadoEn = request.fecha
        )
        _reviews.value = listOf(newReview) + _reviews.value
        val cgReviews = _reviews.value.filter { it.cuidadorId == request.cuidadorId }
        val avg = if (cgReviews.isNotEmpty()) cgReviews.map { it.estrellas.toDouble() }.average() else stars.toDouble()
        _caregivers.value = _caregivers.value.map { cg ->
            if (cg.id == request.cuidadorId) {
                cg.copy(calificacionPromedio = avg)
            } else cg
        }
        if (isSupabaseConnected && supabaseClient.hasSession) {
            supabaseClient.insertRow(
                "reviews",
                JSONObject().apply {
                    put("caregiver_id", request.cuidadorId)
                    put("client_id", user.id)
                    put("request_id", request.id)
                    put("rating", stars)
                    put("comment", cleanComment)
                }
            )
        }
        persistSnapshot()
        return Result.success(Unit)
    }
}
