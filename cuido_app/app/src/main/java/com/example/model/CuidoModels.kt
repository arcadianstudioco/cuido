package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bathtub
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

const val CUIDO_ADMIN_EMAIL = "agencyarcadian@gmail.com"
const val CUIDO_CONTRACT_VERSION = "2026-12-16"
const val CUIDO_DATA_AUTH_VERSION = "autorizacion-datos-v1-2026-12-17"
const val CUIDO_DATA_AUTH_CHECKBOX_TEXT =
    "Autorizo a Cuido el tratamiento de mis datos personales según la Política de tratamiento de la información, para crear mi cuenta, conectarme con cuidadores, clientes y tiendas aliadas, gestionar reservas y pago protegido, verificar mi identidad y prevenir estafas."
const val CUIDO_DATA_AUTH_NOTICE =
    "Cuido, Medellín e Itagüí, Colombia. Contacto de datos: somoscuidoco@gmail.com. Puedes conocer, actualizar, rectificar y suprimir tus datos y revocar esta autorización escribiendo a ese correo. Responder preguntas sobre datos sensibles (por ejemplo, documento de identidad para verificación) es facultativo; si no los entregas, simplemente no podrás obtener la insignia de verificado."
const val CUIDO_ANTI_BYPASS_WARNING =
    "Advertencia de Cuido: si acuerdan o pagan este servicio por fuera, pierden el pago protegido, la garantía, la reseña y el respaldo de Cuido. Mantén la conversación y el pago dentro de Cuido."
const val CUIDO_FOOTER_COPYRIGHT = "© 2026 Arcadian · Medellín, Colombia"
const val CUIDO_FOOTER_RIGHTS = "Todos los derechos reservados"

enum class UserRole(val dbValue: String, val label: String, val panelTitle: String) {
    CLIENTE("cliente", "Cliente", "Panel de cliente"),
    CUIDADOR("cuidador", "Cuidador", "Panel de cuidador"),
    TIENDA("tienda", "Tienda", "Panel de tienda"),
    ADMIN("admin", "Administrador", "Panel de administración");

    companion object {
        fun fromDb(value: String?): UserRole =
            entries.find { it.dbValue.equals(value, ignoreCase = true) } ?: CLIENTE
    }
}

enum class ServiceCategory(
    val dbValue: String,
    val label: String,
    val icon: ImageVector
) {
    TODOS("todos", "Todos", Icons.Rounded.GridView),
    PASEOS("paseos", "Paseos", Icons.AutoMirrored.Rounded.DirectionsWalk),
    GUARDERIA("guarderia", "Guardería", Icons.Rounded.Pets),
    ALOJAMIENTO("alojamiento", "Alojamiento", Icons.Rounded.Home),
    CUIDADO_MASCOTA("cuidado_mascota", "Cuidado de mascota", Icons.Rounded.Favorite),
    VISITAS_GATOS("visitas_gatos", "Visitas a gatos", Icons.Rounded.AutoAwesome),
    BANO("bano", "Baño", Icons.Rounded.Bathtub),
    ADIESTRAMIENTO("adiestramiento", "Adiestramiento", Icons.Rounded.School),
    VETERINARIO("veterinario", "Veterinario a domicilio", Icons.Rounded.MedicalServices);

    companion object {
        fun fromDb(value: String): ServiceCategory {
            val clean = value.trim().lowercase()
            return when (clean) {
                "paseo", "paseos" -> PASEOS
                "guarderia", "guardería", "cuidado integral de mascotas" -> GUARDERIA
                "alojamiento", "hospedaje" -> ALOJAMIENTO
                "cuidado_mascota", "cuidado de mascota", "visitas", "visitas a domicilio", "transporte" -> CUIDADO_MASCOTA
                "visitas_gatos", "visitas a gatos", "gatos", "cuidado de gatos" -> VISITAS_GATOS
                "bano", "baño", "baño y peluquería" -> BANO
                "adiestramiento", "entrenamiento" -> ADIESTRAMIENTO
                "veterinario", "veterinario a domicilio" -> VETERINARIO
                else -> entries.find {
                    it.dbValue.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true)
                } ?: PASEOS
            }
        }
    }
}

enum class ServiceUnit(val dbValue: String, val label: String) {
    HORA("hora", "por hora"),
    DIA("dia", "por día"),
    NOCHE("noche", "por noche");

    companion object {
        fun fromDb(value: String?): ServiceUnit =
            entries.find { it.dbValue.equals(value, ignoreCase = true) } ?: DIA
    }
}

data class CaregiverServiceItem(
    val id: String,
    val caregiverId: String,
    val tipo: ServiceCategory,
    val zona: String,
    val precioCop: Int,
    val unidad: ServiceUnit = ServiceUnit.DIA,
    val experiencia: String = ""
) {
    val displayTitle: String
        get() = "${tipo.label} (${unidad.label})"
}

enum class VerificationDocType(val dbValue: String, val label: String) {
    CEDULA_CIUDADANIA("cedula_ciudadania", "Cédula de ciudadanía"),
    CEDULA_EXTRANJERIA("cedula_extranjeria", "Cédula de extranjería"),
    PASAPORTE("pasaporte", "Pasaporte");

    companion object {
        fun fromDb(value: String?): VerificationDocType =
            entries.find { it.dbValue.equals(value, ignoreCase = true) } ?: CEDULA_CIUDADANIA
    }
}

enum class VerificationMethod(val dbValue: String, val label: String) {
    MANUAL("manual", "Verificar manual"),
    QR("qr", "Verificar con código QR");

    companion object {
        fun fromDb(value: String?): VerificationMethod =
            entries.find { it.dbValue.equals(value, ignoreCase = true) } ?: MANUAL
    }
}

enum class VerificationStatus(val dbValue: String, val label: String) {
    NO_ENVIADA("no_enviada", "Sin verificar"),
    EN_REVISION("en_revision", "En revisión"),
    APROBADA("aprobada", "Verificado"),
    RECHAZADA("rechazada", "Rechazada");

    companion object {
        fun fromDb(value: String?): VerificationStatus =
            entries.find { it.dbValue.equals(value, ignoreCase = true) } ?: EN_REVISION
    }
}

data class CaregiverVerification(
    val id: String,
    val caregiverId: String,
    val caregiverName: String = "",
    val documentoTipo: VerificationDocType = VerificationDocType.CEDULA_CIUDADANIA,
    val frenteUrl: String? = null,
    val reversoUrl: String? = null,
    val metodo: VerificationMethod = VerificationMethod.MANUAL,
    val qrToken: String? = null,
    val qrExpiraEnMillis: Long = 0L,
    val estado: VerificationStatus = VerificationStatus.EN_REVISION,
    val creadoEn: String = "Hoy"
)

enum class RequestStatus(val dbValue: String, val label: String) {
    PENDIENTE("pendiente", "Pendiente"),
    ACEPTADA("aceptada", "Aceptada"),
    RECHAZADA("rechazada", "Rechazada"),
    COMPLETADA("completada", "Completada"),
    CANCELADA("cancelada", "Cancelada");

    companion object {
        fun fromDb(value: String): RequestStatus =
            entries.find { it.dbValue.equals(value, ignoreCase = true) } ?: PENDIENTE
    }
}

enum class BookingFlowStatus(val dbValue: String, val label: String) {
    SOLICITADO("solicitado", "Solicitado"),
    PAGADO_POR_VERIFICAR("pagado_por_verificar", "Pagado por verificar"),
    PAGO_VERIFICADO("pago_verificado", "Pago verificado"),
    SERVICIO_EN_CURSO("servicio_en_curso", "Servicio en curso"),
    SERVICIO_HECHO_CONFIRMADO("servicio_hecho_confirmado", "Servicio hecho confirmado"),
    PAGO_LIBERADO("pago_liberado", "Pago liberado"),
    RECHAZADA("rechazada", "Rechazada"),
    CANCELADA("cancelada", "Cancelada");

    companion object {
        fun fromDb(value: String?): BookingFlowStatus =
            entries.find { it.dbValue.equals(value, ignoreCase = true) } ?: PAGADO_POR_VERIFICAR
    }
}

data class ChatMessage(
    val id: String,
    val threadKey: String,
    val senderId: String,
    val senderName: String,
    val senderRole: UserRole,
    val text: String,
    val timestamp: String,
    val isRead: Boolean = true,
    val isSystemNotice: Boolean = false
)

fun buildChatThreadKey(clientId: String, caregiverId: String): String =
    "${clientId}__${caregiverId}"

fun buildStoreChatThreadKey(clientId: String, storeId: String): String =
    "store__${clientId}__${storeId}"

enum class PaymentMethod(
    val dbValue: String,
    val label: String,
    val subtitle: String,
    val accountLabel: String,
    val accountDestination: String
) {
    NEQUI_QR(
        dbValue = "nequi",
        label = "Nequi",
        subtitle = "Paga a Cuido por QR oficial o llave/celular Nequi",
        accountLabel = "Nequi Cuido",
        accountDestination = "300 845 2025 · Cuido Medellín"
    ),
    NU(
        dbValue = "nu",
        label = "Nu Colombia",
        subtitle = "Transferencia instantánea con QR o llave Nu a Cuido",
        accountLabel = "Llave Nu Cuido",
        accountDestination = "@cuido.pagos · Cuenta Nu 4820-9104"
    ),
    BANCOLOMBIA(
        dbValue = "bancolombia",
        label = "Bancolombia",
        subtitle = "Transferencia o QR Bancolombia a Cuido (verificado por administración)",
        accountLabel = "Bancolombia Cuido",
        accountDestination = "Pendiente de asignar cuenta Bancolombia"
    );

    companion object {
        fun fromDb(value: String?): PaymentMethod =
            entries.find {
                it.dbValue.equals(value, ignoreCase = true) ||
                    it.label.equals(value, ignoreCase = true)
            } ?: NEQUI_QR
    }
}

enum class PaymentChannelMode(val label: String) {
    QR("Código QR"),
    LLAVE("Llave / número de cuenta")
}

data class PaymentSettings(
    val nequiQrUrl: String? = null,
    val nequiLlave: String = "300 845 2025 · Cuido Medellín",
    val nuQrUrl: String? = null,
    val nuLlave: String = "@cuido.pagos · Cuenta Nu 4820-9104",
    val bancolombiaQrUrl: String? = null,
    val bancolombiaLlave: String = "",
    val commissionPercent: Int = 12,
    val titular: String = "Cuido · Arcadian Medellín",
    val instrucciones: String = "Paga exactamente el valor del servicio a Cuido. El dinero permanece protegido hasta que cuidador y cliente confirmen que el servicio fue realizado."
) {
    fun destinationFor(method: PaymentMethod): String = when (method) {
        PaymentMethod.NEQUI_QR -> nequiLlave.ifBlank { method.accountDestination }
        PaymentMethod.NU -> nuLlave.ifBlank { method.accountDestination }
        PaymentMethod.BANCOLOMBIA -> bancolombiaLlave.ifBlank { "Cuenta Bancolombia pendiente de configurar por administración" }
    }

    fun qrUrlFor(method: PaymentMethod): String? = when (method) {
        PaymentMethod.NEQUI_QR -> nequiQrUrl
        PaymentMethod.NU -> nuQrUrl
        PaymentMethod.BANCOLOMBIA -> bancolombiaQrUrl
    }

    fun isConfigured(method: PaymentMethod): Boolean = when (method) {
        PaymentMethod.NEQUI_QR -> nequiLlave.isNotBlank() || !nequiQrUrl.isNullOrBlank()
        PaymentMethod.NU -> nuLlave.isNotBlank() || !nuQrUrl.isNullOrBlank()
        PaymentMethod.BANCOLOMBIA -> bancolombiaLlave.isNotBlank() || !bancolombiaQrUrl.isNullOrBlank()
    }
}

enum class PetType(val label: String) {
    PERRO("Perro"),
    GATO("Gato"),
    OTRO("Otro")
}

enum class PetPreference(val label: String) {
    TODOS("Todas las mascotas"),
    PERROS("Perros"),
    GATOS("Gatos")
}

enum class CaregiverSortOrder(val label: String) {
    RECOMENDADOS("Recomendados"),
    MENOR_PRECIO("Menor precio"),
    MEJOR_CALIFICACION("Mejor calificación"),
    MAS_EXPERIENCIA("Más experiencia")
}

data class Profile(
    val id: String,
    val nombre: String,
    val correo: String,
    val telefono: String,
    val rol: UserRole,
    val roles: Set<UserRole> = setOf(rol),
    val fotoUrl: String? = null,
    @DrawableRes val avatarRes: Int = R.drawable.img_avatar_cuidadora,
    val zona: String = "Medellín",
    val contractAcceptedAt: String? = null,
    val contractVersion: String = CUIDO_CONTRACT_VERSION,
    val dataAuthAcceptedAt: String? = null,
    val dataAuthVersion: String? = null,
    val dataAuthRole: String? = null,
    val dataAuthPlatform: String? = null,
    val creadoEn: String = "2026-12-16"
) {
    val isAdmin: Boolean
        get() = rol == UserRole.ADMIN || UserRole.ADMIN in roles || correo.equals(CUIDO_ADMIN_EMAIL, ignoreCase = true)
}

data class AntiBypassAlert(
    val id: String,
    val userId: String,
    val userName: String,
    val userEmail: String,
    val userRole: String,
    val conversationId: String,
    val conversationType: String,
    val messageText: String,
    val detectedReason: String,
    val platform: String,
    val createdAt: String
)

data class Pet(
    val id: String,
    val profileId: String,
    val nombre: String,
    val tipo: PetType,
    val raza: String,
    val edad: String,
    val cuidadosEspeciales: String = "",
    val fotoUrl: String? = null,
    @DrawableRes val fotoRes: Int = R.drawable.img_slide_perro_dorado
)

data class Caregiver(
    val id: String,
    val profileId: String,
    val nombre: String,
    val telefono: String,
    val categoria: ServiceCategory,
    val especialidad: String,
    val anosExperiencia: Int,
    val experiencia: String,
    val zona: String,
    val servicios: List<String>,
    val preciosCop: Map<String, Int>,
    val servicesList: List<CaregiverServiceItem> = emptyList(),
    val activo: Boolean = true,
    val verified: Boolean = false,
    val calificacionPromedio: Double = 5.0,
    @DrawableRes val fotoPrincipalRes: Int,
    @DrawableRes val avatarRes: Int = R.drawable.img_avatar_cuidadora,
    val galeriaRes: List<Int> = emptyList(),
    val bannerUris: List<String> = emptyList(),
    val fotoLocalUri: String? = null,
    val esEjemplo: Boolean = false,
    val maxPerrosLeyKiara: Int = 8,
    val latitud: Double = 6.2442,
    val longitud: Double = -75.5812,
    val ubicacionExacta: String = "",
    val tiposMascota: List<String> = listOf("Perros", "Gatos")
) {
    val precioMinimoCop: Int
        get() = servicesList.minOfOrNull { it.precioCop }
            ?: preciosCop.values.minOrNull()
            ?: 15000

    val effectiveBannersCount: Int
        get() = if (bannerUris.isNotEmpty()) bannerUris.size else galeriaRes.size.coerceAtLeast(1)
}

data class ServiceRequest(
    val id: String,
    val clienteId: String,
    val clienteNombre: String,
    val clienteTelefono: String,
    val cuidadorId: String,
    val cuidadorNombre: String,
    val cuidadorTelefono: String,
    val cuidadorZona: String,
    val servicio: String,
    val mascotaResumen: String,
    val mascotaNombre: String,
    val mascotaTipo: String,
    val mascotaRaza: String,
    val mascotaEdad: String,
    val fecha: String,
    val hora: String,
    val mensaje: String,
    val estado: RequestStatus,
    val flujoEstado: BookingFlowStatus = BookingFlowStatus.PAGADO_POR_VERIFICAR,
    val precioBaseCop: Int,
    val tarifaClienteCop: Int,
    val comisionCuidadorCop: Int,
    val totalPagadoCop: Int,
    val metodoPago: PaymentMethod,
    val canalPago: PaymentChannelMode = PaymentChannelMode.QR,
    val comprobanteCodigo: String = "CUIDO-202601",
    val comprobanteReferencia: String = "",
    val comprobanteFotoUri: String? = null,
    val pagoProtegidoLiberado: Boolean = false,
    val caregiverFinishedAt: String? = null,
    val clientConfirmedAt: String? = null,
    val certificadoSaludAceptado: Boolean = true,
    val contratoLeyKiaraAceptado: Boolean = true,
    val creadoEn: String = "Hoy"
) {
    val netoCuidadorCop: Int
        get() = precioBaseCop - comisionCuidadorCop

    val hasDoubleConfirmation: Boolean
        get() = !caregiverFinishedAt.isNullOrBlank() && !clientConfirmedAt.isNullOrBlank()

    val isCompletedForReview: Boolean
        get() = estado == RequestStatus.COMPLETADA ||
            flujoEstado == BookingFlowStatus.SERVICIO_HECHO_CONFIRMADO ||
            flujoEstado == BookingFlowStatus.PAGO_LIBERADO
}

data class Review(
    val id: String,
    val clienteId: String,
    val clienteNombre: String,
    @DrawableRes val clienteAvatarRes: Int = R.drawable.img_avatar_clienta,
    val clienteAvatarUri: String? = null,
    val cuidadorId: String,
    val solicitudId: String,
    val estrellas: Int,
    val comentario: String,
    val creadoEn: String
)

data class Favorite(
    val id: String,
    val clienteId: String,
    val clienteNombre: String,
    @DrawableRes val clienteAvatarRes: Int = R.drawable.img_avatar_clienta,
    val cuidadorId: String
)

data class ExploreSlide(
    val title: String,
    val subtitle: String,
    val zone: String,
    @DrawableRes val drawableRes: Int
)

enum class CommunityTopic(val label: String) {
    TODOS("Todo"),
    MOMENTOS_CUIDADO("Cómo nos va cuidando"),
    MASCOTAS("Nuestras mascotas"),
    RECOMENDACIONES("Recomendaciones")
}

data class CommunityComment(
    val id: String,
    val authorName: String,
    val authorRole: UserRole,
    val text: String,
    val createdAt: String
)

data class CommunityPost(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorRole: UserRole,
    @DrawableRes val authorAvatarRes: Int = R.drawable.img_avatar_cuidadora,
    val authorAvatarUri: String? = null,
    val zone: String,
    val petName: String,
    val topic: CommunityTopic,
    val caption: String,
    val photoLocalUri: String? = null,
    @DrawableRes val fallbackRes: Int,
    val likesCount: Int = 0,
    val likedByMe: Boolean = false,
    val comments: List<CommunityComment> = emptyList(),
    val caregiverId: String? = null,
    val oculto: Boolean = false,
    val reportReasons: List<String> = emptyList(),
    val createdAt: String = "Hoy",
    val isExample: Boolean = false
)

object CopFormatter {
    private val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CO"))

    fun format(amount: Int): String = "$${formatter.format(amount)} COP"

    fun formatCompact(amount: Int): String = "$${formatter.format(amount)}"
}

/**
 * Regla oficial aprobada 2026-12-16:
 * El cliente paga el valor del servicio a Cuido (Nequi, Nu o Bancolombia).
 * Comisión total de Cuido: 12% guardado en cada pago.
 * Ejemplo: servicio $40.000 -> Cuido $4.800 (12%) y al cuidador se le pagan $35.200 (88%).
 */
object FeeCalculator {
    const val CLIENT_FEE_RATE = 0.0
    const val CAREGIVER_COMMISSION_RATE = 0.12

    fun clientFee(basePriceCop: Int): Int = 0

    fun caregiverCommission(basePriceCop: Int): Int = (basePriceCop * CAREGIVER_COMMISSION_RATE).roundToInt()

    fun totalClientPays(basePriceCop: Int): Int = basePriceCop

    fun caregiverNet(basePriceCop: Int): Int = basePriceCop - caregiverCommission(basePriceCop)
}

val VALLE_DE_ABURRA_ZONES = listOf(
    "Todas",
    "Medellín",
    "Laureles",
    "El Poblado",
    "Belén",
    "Envigado",
    "Itagüí",
    "Sabaneta"
)

object ValleAburraCoordinates {
    const val MIN_LAT = 6.1360
    const val MAX_LAT = 6.2680
    const val MIN_LNG = -75.6350
    const val MAX_LNG = -75.5480

    data class ZoneAnchor(
        val name: String,
        val lat: Double,
        val lng: Double
    )

    val zoneAnchors = listOf(
        ZoneAnchor("Laureles", 6.2468, -75.5956),
        ZoneAnchor("Medellín", 6.2442, -75.5812),
        ZoneAnchor("Belén", 6.2308, -75.6050),
        ZoneAnchor("El Poblado", 6.2088, -75.5681),
        ZoneAnchor("Envigado", 6.1712, -75.5872),
        ZoneAnchor("Itagüí", 6.1726, -75.6114),
        ZoneAnchor("Sabaneta", 6.1516, -75.6166)
    )

    fun forZone(zone: String): Pair<Double, Double> {
        val anchor = zoneAnchors.find { it.name.equals(zone, ignoreCase = true) }
        return if (anchor != null) anchor.lat to anchor.lng else 6.2442 to -75.5812
    }

    fun formatLatLng(lat: Double, lng: Double): String =
        String.format(Locale.US, "%.4f° N, %.4f° W", lat, kotlin.math.abs(lng))
}

enum class StoreCategory(
    val dbValue: String,
    val label: String,
    val icon: ImageVector
) {
    TODAS("todas", "Todas", Icons.Rounded.Storefront),
    ALIMENTOS("alimentos", "Alimentos", Icons.Rounded.Inventory2),
    ACCESORIOS("accesorios", "Accesorios", Icons.Rounded.ShoppingBag),
    VETERINARIA("veterinaria", "Veterinaria", Icons.Rounded.MedicalServices),
    PELUQUERIA("peluqueria", "Peluquería", Icons.Rounded.ContentCut),
    OTRO("otro", "Otro", Icons.Rounded.Category);

    companion object {
        fun fromDb(value: String): StoreCategory =
            entries.find {
                it.dbValue.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true)
            } ?: ALIMENTOS
    }
}

enum class StorePlan(
    val dbValue: String,
    val label: String,
    val priceCop: Int,
    val badgeText: String,
    val summary: String,
    val priorityRank: Int
) {
    BASICO(
        dbValue = "basico",
        label = "Básico",
        priceCop = 0,
        badgeText = "Básico",
        summary = "Gratis · Aparece en el directorio de tiendas.",
        priorityRank = 2
    ),
    DESTACADO(
        dbValue = "destacado",
        label = "Destacado",
        priceCop = 39900,
        badgeText = "Destacado",
        summary = "$39.900/mes · Aparece primero en su zona con insignia Destacado.",
        priorityRank = 1
    ),
    PREMIUM(
        dbValue = "premium",
        label = "Premium",
        priceCop = 79900,
        badgeText = "Premium",
        summary = "$79.900/mes · Primero en toda la ciudad, insignia Premium y publicación en Comunidad.",
        priorityRank = 0
    );

    companion object {
        fun fromDb(value: String): StorePlan =
            entries.find { it.dbValue.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true) }
                ?: BASICO
    }
}

enum class StoreStatus(val dbValue: String, val label: String) {
    PENDIENTE("pendiente", "Pendiente de aprobación"),
    ACTIVA("activa", "Activa"),
    PAUSADA("pausada", "Pausada");

    companion object {
        fun fromDb(value: String): StoreStatus =
            entries.find { it.dbValue.equals(value, ignoreCase = true) } ?: PENDIENTE
    }
}

data class StoreProduct(
    val id: String,
    val storeId: String,
    val nombre: String,
    val presentacion: String = "",
    val precioCop: Int,
    val fotoUrl: String? = null,
    @DrawableRes val fallbackRes: Int? = null,
    val descripcion: String = "",
    val activo: Boolean = true,
    val orden: Int = 0
)

data class AlliedStore(
    val id: String,
    val ownerId: String,
    val nombre: String,
    val correo: String,
    val telefono: String,
    val zona: String,
    val sector: String,
    val direccion: String,
    val categoria: StoreCategory,
    val descripcion: String,
    val fotoUrl: String? = null,
    @DrawableRes val fotoRes: Int = R.drawable.img_tienda_alimentos,
    val horario: String,
    val vende: List<String> = emptyList(),
    val noVende: List<String> = emptyList(),
    val haceDomicilios: Boolean = false,
    val soloRecogida: Boolean = true,
    val plan: StorePlan = StorePlan.BASICO,
    val estado: StoreStatus = StoreStatus.PENDIENTE,
    val contractAcceptedAt: String? = null,
    val createdAt: String = "2026-12-16",
    val esEjemplo: Boolean = false,
    val latitud: Double = 6.2442,
    val longitud: Double = -75.5812,
    val products: List<StoreProduct> = emptyList()
) {
    val entregaSummary: String
        get() = when {
            haceDomicilios && !soloRecogida -> "Hace domicilios"
            haceDomicilios && soloRecogida -> "Hace domicilios y recogida en tienda"
            else -> "Solo recogida en tienda"
        }
}

enum class PasswordStrengthLevel(val label: String, val progress: Float) {
    DEBIL("Débil", 0.33f),
    MEDIA("Media", 0.66f),
    FUERTE("Fuerte", 1.0f)
}

data class PasswordStrengthResult(
    val level: PasswordStrengthLevel,
    val hasMinLength: Boolean,
    val hasSymbol: Boolean,
    val isValid: Boolean
)

object PasswordStrengthEvaluator {
    private val symbolRegex = Regex("[^A-Za-z0-9\\s]")

    fun evaluate(password: String): PasswordStrengthResult {
        val hasMinLength = password.length >= 8
        val hasSymbol = symbolRegex.containsMatchIn(password)
        val hasUpper = password.any { it.isUpperCase() }
        val hasDigit = password.any { it.isDigit() }

        val level = when {
            !hasMinLength || !hasSymbol -> PasswordStrengthLevel.DEBIL
            password.length >= 10 && (hasUpper || hasDigit) -> PasswordStrengthLevel.FUERTE
            else -> PasswordStrengthLevel.MEDIA
        }
        return PasswordStrengthResult(
            level = level,
            hasMinLength = hasMinLength,
            hasSymbol = hasSymbol,
            isValid = hasMinLength && hasSymbol
        )
    }
}

object CuidoContracts {
    fun titleFor(role: UserRole): String = when (role) {
        UserRole.CUIDADOR -> "Contrato y Normas de Cuidador Cuido"
        UserRole.CLIENTE -> "Contrato y Normas de Cliente Cuido"
        UserRole.TIENDA -> "Contrato y Normas de Tienda Aliada Cuido"
        UserRole.ADMIN -> "Normativa Cuido"
    }

    fun sectionsFor(role: UserRole): List<Pair<String, String>> = when (role) {
        UserRole.CUIDADOR -> listOf(
            "1. Cuidado responsable y Ley Kiara 2480 de 2025" to
                "Me comprometo a atender máximo 8 perros simultáneos, respetar sus rutinas de alimentación, agua fresca y descanso, y exigir certificado de salud y vacunas vigentes.",
            "2. Pagos exclusivamente dentro de Cuido (comisión 12%)" to
                "Todos los servicios se reservan y pagan únicamente dentro de Cuido (Nequi, Nu o Bancolombia). Acepto la comisión de plataforma del 12% sobre cada servicio y me comprometo a no realizar acuerdos ni cobros por fuera.",
            "3. Doble confirmación para liberar pago" to
                "Al concluir el servicio marcaré «Servicio terminado»; el cliente confirmará «Ya el servicio fue hecho» y la administración de Cuido liberará el pago neto (88%).",
            "4. Verificación de identidad y documentos privados" to
                "Aportaré mi documento real (cédula o pasaporte) para obtener la insignia de verificación. Mis documentos nunca serán públicos.",
            "5. Chat interno, Comunidad y cancelaciones" to
                "Toda la coordinación se hace en Chat Cuido. No compartiré teléfonos ni redes externas. Respetaré los horarios acordados y avisaré con anticipación cualquier cancelación."
        )
        UserRole.CLIENTE -> listOf(
            "1. Cuidado responsable de tu mascota" to
                "Declaro ser mayor de 18 años, entregar información real sobre la salud, vacunas y comportamiento de mi mascota y respetar las normas de convivencia de Cuido.",
            "2. Pagos protegidos dentro de Cuido (comisión 12% incluida)" to
                "Realizaré todos los pagos únicamente a las cuentas oficiales de Cuido (Nequi, Nu o Bancolombia) adjuntando comprobante real. No realizaré acuerdos ni pagos por fuera de la plataforma.",
            "3. Doble confirmación estilo Airbnb" to
                "Cuando el cuidador termine el servicio, confirmaré «Ya el servicio fue hecho» en la app para autorizar la liberación del pago protegido al cuidador.",
            "4. Comunicación y Comunidad segura" to
                "El Chat Cuido se habilita al enviar una solicitud de servicio y toda coordinación permanece dentro de Cuido. Publicaré contenido respetuoso en Comunidad y reseñas reales tras completar el servicio.",
            "5. Cancelaciones y seguridad" to
                "Si el cuidador rechaza o el servicio no se presta, el pago protegido se devuelve según las políticas de Cuido."
        )
        UserRole.TIENDA -> listOf(
            "1. Productos, precios en COP y veracidad" to
                "Publicaré únicamente productos legales y aptos para mascotas, con precios reales en pesos colombianos (COP), fotos claras y descripción fiel de presentación y disponibilidad.",
            "2. Domicilios o recogida en tienda" to
                "Mantendré actualizada la modalidad de entrega («Hace domicilios» o «Solo recogida en tienda»), horarios y ubicación exacta en Medellín o el Valle de Aburrá.",
            "3. Atención por Chat Cuido sin WhatsApp externo" to
                "Responderé a los clientes directamente desde el Panel de tienda en Chat Cuido sin desviar conversaciones a WhatsApp ni canales externos.",
            "4. Aprobación y seguridad" to
                "La activación de la tienda y del plan seleccionado está sujeta a revisión y aprobación del administrador de Cuido."
        )
        UserRole.ADMIN -> emptyList()
    }
}

enum class CuidoAppearanceMode(val dbValue: String, val label: String) {
    LIGHT("light", "Claro"),
    DARK("dark", "Oscuro"),
    SYSTEM("system", "Según el sistema");

    companion object {
        fun fromDb(value: String?): CuidoAppearanceMode =
            entries.find { it.dbValue.equals(value, ignoreCase = true) } ?: LIGHT
    }
}

enum class CuidoFontScale(val dbValue: String, val label: String, val multiplier: Float) {
    SMALL("small", "Pequeña", 0.90f),
    NORMAL("normal", "Normal", 1.00f),
    LARGE("large", "Grande", 1.12f);

    companion object {
        fun fromDb(value: String?): CuidoFontScale =
            entries.find { it.dbValue.equals(value, ignoreCase = true) } ?: NORMAL
    }
}

data class SavedAddress(
    val id: String,
    val label: String,
    val zona: String,
    val direccion: String,
    val referencia: String = "",
    val isDefault: Boolean = false
)

data class SavedPaymentMethod(
    val id: String,
    val method: PaymentMethod,
    val alias: String,
    val accountHint: String,
    val isDefault: Boolean = false
)

data class CuidoUserSettings(
    val pushChatMessages: Boolean = true,
    val pushNewRequests: Boolean = true,
    val pushStatusChanges: Boolean = true,
    val pushPaymentsReceipts: Boolean = true,
    val pushServiceReminders: Boolean = true,
    val pushCuidoNews: Boolean = true,
    val appearanceMode: CuidoAppearanceMode = CuidoAppearanceMode.LIGHT,
    val country: String = "Colombia",
    val language: String = "Español",
    val fontScale: CuidoFontScale = CuidoFontScale.NORMAL,
    val notificationSound: Boolean = true,
    val notificationVibration: Boolean = true,
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val savedAddresses: List<SavedAddress> = emptyList(),
    val savedPaymentMethods: List<SavedPaymentMethod> = emptyList(),
    val readNotificationIds: Set<String> = emptySet()
)

data class CuidoAppNotification(
    val id: String,
    val title: String,
    val body: String,
    val timestamp: String,
    val category: String,
    val isUnread: Boolean,
    val actionRouteHint: String? = null
)
