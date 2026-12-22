package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.CuidoBrandEmblem
import com.example.ui.components.CuidoLogo
import com.example.ui.theme.CuidoBorder
import com.example.ui.theme.CuidoCoral
import com.example.ui.theme.CuidoCoralSoft
import com.example.ui.theme.CuidoCream
import com.example.ui.theme.CuidoInk
import com.example.ui.theme.CuidoInkMuted
import com.example.ui.theme.CuidoTrustGreen
import com.example.ui.theme.CuidoTrustGreenSoft
import com.example.ui.theme.CuidoWhite

enum class LegalDocumentType(
    val routeArg: String,
    val chipLabel: String,
    val title: String,
    val subtitle: String
) {
    TERMINOS(
        routeArg = "terminos",
        chipLabel = "Términos",
        title = "Términos y Condiciones",
        subtitle = "Reglas de servicio, pagos y Ley Kiara 2480 de 2025"
    ),
    PRIVACIDAD(
        routeArg = "privacidad",
        chipLabel = "Privacidad",
        title = "Política de Privacidad",
        subtitle = "Ley 1581 de 2012 (Habeas Data Colombia)"
    ),
    POLITICA_TRATAMIENTO(
        routeArg = "tratamiento-datos",
        chipLabel = "Tratamiento de datos",
        title = "Política de tratamiento de la información",
        subtitle = "Ley 1581 de 2012 · somoscuidoco@gmail.com"
    ),
    SEGURIDAD_PLAY(
        routeArg = "seguridad",
        chipLabel = "Datos y Cuenta",
        title = "Eliminación de Datos y Seguridad",
        subtitle = "Control de tu cuenta, reportes y soporte Cuido"
    );

    companion object {
        fun fromRouteArg(arg: String?): LegalDocumentType =
            entries.find { it.routeArg.equals(arg, ignoreCase = true) } ?: TERMINOS
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LegalAndPolicyScreen(
    initialDocType: LegalDocumentType,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedDoc by rememberSaveable { mutableStateOf(initialDocType) }

    Scaffold(
        containerColor = CuidoCream,
        topBar = {
            Surface(color = CuidoWhite, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("legal_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver",
                            tint = CuidoInk
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedDoc.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = CuidoInk
                        )
                        Text(
                            text = selectedDoc.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInkMuted
                        )
                    }
                    CuidoBrandEmblem(size = 34.dp)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CuidoLogo(fontSizeSp = 24)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LegalDocumentType.entries.forEach { doc ->
                    FilterChip(
                        selected = selectedDoc == doc,
                        onClick = { selectedDoc = doc },
                        label = { Text(doc.chipLabel, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CuidoCoralSoft,
                            selectedLabelColor = CuidoCoral
                        ),
                        modifier = Modifier.testTag("legal_tab_${doc.routeArg}")
                    )
                }
            }

            when (selectedDoc) {
                LegalDocumentType.TERMINOS -> TermsContent()
                LegalDocumentType.PRIVACIDAD -> PrivacyContent()
                LegalDocumentType.POLITICA_TRATAMIENTO -> DataPolicyContent()
                LegalDocumentType.SEGURIDAD_PLAY -> SecurityAndDeletionContent()
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CuidoTrustGreenSoft),
                border = BorderStroke(1.dp, CuidoTrustGreen.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SupportAgent,
                        contentDescription = null,
                        tint = CuidoTrustGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Soporte y atención Cuido",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = CuidoTrustGreen
                        )
                        Text(
                            text = "Escríbenos a soporte@cuido.co · Medellín y Valle de Aburrá · Última actualización: 2026.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInk
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TermsContent() {
    LegalSectionCard(
        icon = Icons.Rounded.Gavel,
        accent = CuidoCoral,
        title = "1. Naturaleza de Cuido",
        bullets = listOf(
            "Cuido es una plataforma tecnológica que conecta dueños de mascotas (clientes) con cuidadores independientes verificados en Medellín, Itagüí, Envigado, Sabaneta, Laureles, Belén y El Poblado.",
            "Cuido actúa como intermediario digital y facilita la reserva, mensajería interna y gestión del pago protegido en pesos colombianos (COP)."
        )
    )

    LegalSectionCard(
        icon = Icons.Rounded.Shield,
        accent = CuidoTrustGreen,
        title = "2. Cumplimiento Ley Kiara 2480 de 2025",
        bullets = listOf(
            "Todo cuidador registrado se compromete a atender un máximo de 8 perros de forma simultánea durante paseos, guardería o alojamiento.",
            "Es obligatorio aceptar el contrato de cuidado antes de confirmar cada servicio y verificar que la mascota cuente con su carné de vacunas y certificado de salud vigente.",
            "En caso de urgencia veterinaria, el cuidador debe notificar de inmediato por el chat interno de Cuido y acudir al centro veterinario autorizado por el cliente."
        )
    )

    LegalSectionCard(
        icon = Icons.Rounded.Lock,
        accent = CuidoCoral,
        title = "3. Pagos protegidos, tarifas y cancelaciones",
        bullets = listOf(
            "Todas las tarifas se expresan en pesos colombianos (COP). Al total del servicio se suma una tarifa de protección al cliente del 5% y al cuidador se le descuenta una comisión de plataforma del 12%.",
            "Los pagos se registran dentro de Cuido mediante Nequi QR, Nu Colombia o Bancolombia con su respectivo comprobante.",
            "El dinero permanece resguardado hasta que el servicio es marcado como completado. Si el cuidador rechaza la solicitud, el pago protegido se devuelve al cliente."
        )
    )

    LegalSectionCard(
        icon = Icons.Rounded.VerifiedUser,
        accent = CuidoTrustGreen,
        title = "4. Chat interno, reseñas y Comunidad",
        bullets = listOf(
            "Por seguridad, toda la coordinación previa y posterior a la cita se realiza exclusivamente dentro del chat interno de Cuido.",
            "Solo clientes con un servicio marcado como completado pueden publicar reseñas verificadas con estrellas de 1 a 5.",
            "En Comunidad está prohibido publicar spam, datos personales sensibles de terceros, maltrato o contenido comercial ajeno. Cuido puede ocultar publicaciones reportadas."
        )
    )
}

@Composable
private fun PrivacyContent() {
    LegalSectionCard(
        icon = Icons.Rounded.PrivacyTip,
        accent = CuidoTrustGreen,
        title = "1. Tratamiento de Datos (Ley 1581 de 2012)",
        bullets = listOf(
            "En cumplimiento de la Ley 1581 de 2012 y el Decreto 1377 de 2013 de la República de Colombia, Cuido protege los datos personales de sus usuarios.",
            "Al registrarte autorizas de forma libre e informada el tratamiento de tus datos únicamente para operar los servicios de Cuido."
        )
    )

    LegalSectionCard(
        icon = Icons.Rounded.Description,
        accent = CuidoCoral,
        title = "2. Datos que recopilamos y su uso",
        bullets = listOf(
            "Cuenta y contacto: nombre completo, correo electrónico y teléfono celular (este último nunca se muestra públicamente a otros usuarios).",
            "Mascotas y perfiles: nombre, especie, raza, edad, años de experiencia, descripción de servicios, tarifas en COP y fotos recortadas 1:1 que subas voluntariamente.",
            "Ubicación en el mapa: zona o sector y coordenadas aproximadas en el Valle de Aburrá para mostrar cuidadores cercanos.",
            "Transacciones y mensajes: solicitudes, comprobantes de Nequi/Nu/Bancolombia, reseñas y mensajes del chat interno."
        )
    )

    LegalSectionCard(
        icon = Icons.Rounded.Lock,
        accent = CuidoTrustGreen,
        title = "3. Almacenamiento y no venta de datos",
        bullets = listOf(
            "Cuido no vende ni alquila tus datos personales a terceros con fines publicitarios.",
            "La información se transmite cifrada mediante HTTPS/TLS hacia nuestra infraestructura en Supabase con control de acceso por filas (Row Level Security).",
            "Solo solicitamos el selector nativo de fotos cuando decides subir una imagen; no solicitamos acceso amplio a tus archivos ni permisos innecesarios."
        )
    )

    LegalSectionCard(
        icon = Icons.Rounded.VerifiedUser,
        accent = CuidoCoral,
        title = "4. Tus derechos (ARCO)",
        bullets = listOf(
            "Puedes conocer, actualizar y rectificar tu perfil, pausar tu visibilidad como cuidador o eliminar tu cuenta directamente desde la pestaña Mi cuenta.",
            "También puedes ejercer tus derechos de habeas data escribiendo a soporte@cuido.co."
        )
    )
}

@Composable
fun DataPolicyContent() {
    LegalSectionCard(
        icon = Icons.Rounded.PrivacyTip,
        accent = CuidoTrustGreen,
        title = "Política de tratamiento de la información · Cuido",
        bullets = listOf(
            "Responsable del tratamiento: Cuido, Medellín e Itagüí, Colombia. Contacto de datos: somoscuidoco@gmail.com.",
            "Finalidad: crear tu cuenta (Cliente, Cuidador o Tienda), conectarte con cuidadores, clientes y tiendas aliadas, gestionar reservas y pago protegido, verificar identidad y prevenir estafas.",
            "Derechos del titular (Ley 1581 de 2012): puedes conocer, actualizar, rectificar y suprimir tus datos y revocar esta autorización escribiendo a somoscuidoco@gmail.com.",
            "Datos sensibles (documento de identidad): responder o entregar documento de identidad para verificación es facultativo; si no los entregas, simplemente no podrás obtener la insignia de verificado.",
            "Documento oficial completo: pendiente de pegar texto íntegro del archivo 09-politica-tratamiento-informacion.pdf sin modificaciones."
        )
    )
}

@Composable
private fun SecurityAndDeletionContent() {
    LegalSectionCard(
        icon = Icons.Rounded.DeleteForever,
        accent = CuidoCoral,
        title = "1. Eliminación inmediata dentro de la app",
        bullets = listOf(
            "En cumplimiento de las políticas de Google Play Console, puedes eliminar tu cuenta en cualquier momento desde Mi cuenta -> Eliminar mi cuenta.",
            "Al confirmar la eliminación se borran de forma permanente tu perfil, tu ficha pública de cuidador (si aplica), tus mascotas registradas, favoritos y tus publicaciones en Comunidad."
        )
    )

    LegalSectionCard(
        icon = Icons.Rounded.SupportAgent,
        accent = CuidoTrustGreen,
        title = "2. Eliminación sin la app instalada y retención",
        bullets = listOf(
            "Si ya desinstalaste Cuido, puedes solicitar la eliminación total de tu cuenta enviando un correo desde tu dirección registrada a soporte@cuido.co con el asunto 'Eliminar cuenta Cuido'.",
            "Procesamos las solicitudes externas en un plazo máximo de 7 días hábiles.",
            "Los soportes mínimos de pagos ya completados pueden conservarse de forma disociada únicamente durante el término exigido por la normativa tributaria colombiana."
        )
    )

    LegalSectionCard(
        icon = Icons.Rounded.Shield,
        accent = CuidoCoral,
        title = "3. Reporte de contenido y seguridad",
        bullets = listOf(
            "Cada publicación en Comunidad cuenta con un botón 'Reportar' para alertar contenido inapropiado o riesgoso.",
            "Las citas con menores de edad están restringidas: el registro y contratación en Cuido es exclusivo para mayores de 18 años."
        )
    )
}

@Composable
private fun LegalSectionCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    bullets: List<String>
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
        border = BorderStroke(1.dp, CuidoBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = accent.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CuidoInk
                )
            }
            HorizontalDivider(color = CuidoBorder)
            bullets.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CuidoInkMuted
                )
            }
        }
    }
}

@Composable
fun DeleteAccountConfirmDialog(
    userEmail: String,
    isCaregiver: Boolean,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var understood by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CuidoWhite,
        icon = {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Eliminar cuenta permanentemente",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = CuidoInk
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Se eliminará tu cuenta ($userEmail) y todos tus datos asociados en Cuido:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CuidoInk
                )
                Text(
                    text = if (isCaregiver) {
                        "• Tu perfil público de cuidador desaparecerá de Explorar y del mapa.\n• Se borrarán tus tarifas, favoritos y publicaciones de Comunidad."
                    } else {
                        "• Se borrarán tus datos personales, el perfil de tu mascota, tus favoritos y tus publicaciones de Comunidad."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = CuidoInkMuted
                )
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { understood = !understood }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = understood,
                            onCheckedChange = { understood = it },
                            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.testTag("delete_account_confirm_checkbox")
                        )
                        Text(
                            text = "Entiendo que esta acción es irreversible y no podré recuperar mi cuenta.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = CuidoInk
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                enabled = understood,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_delete_account_button")
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Eliminar cuenta", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Cancelar", color = CuidoInk)
            }
        }
    )
}
