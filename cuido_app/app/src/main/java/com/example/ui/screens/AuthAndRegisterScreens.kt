package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EmailNotConfirmedException
import com.example.model.CaregiverServiceItem
import com.example.model.CopFormatter
import com.example.model.PasswordStrengthEvaluator
import com.example.model.PasswordStrengthLevel
import com.example.model.PetType
import com.example.model.Profile
import com.example.model.ServiceCategory
import com.example.model.ServiceUnit
import com.example.model.UserRole
import com.example.model.VALLE_DE_ABURRA_ZONES
import com.example.ui.components.AvatarCircle
import com.example.ui.components.CaregiverPhoto
import com.example.ui.components.CuidoCleanFooter
import com.example.ui.components.CuidoContractModalDialog
import com.example.ui.components.CuidoLogo
import com.example.ui.theme.CuidoAmber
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
import java.util.UUID

@Composable
fun AccountGuestScreen(
    isSupabaseConnected: Boolean,
    initialEmail: String = "",
    pendingConfirmationMessage: String? = null,
    onDismissConfirmationMessage: () -> Unit = {},
    onResendConfirmation: (email: String, (Result<String>) -> Unit) -> Unit = { _, cb ->
        cb(Result.failure(IllegalStateException("No disponible")))
    },
    onSignIn: (email: String, password: String, keepSignedIn: Boolean, (Result<Profile>) -> Unit) -> Unit,
    onSendRecovery: (email: String, (Result<String>) -> Unit) -> Unit,
    onResetPassword: (email: String, code: String, newPass: String, (Result<Unit>) -> Unit) -> Unit,
    onGoCaregiverRegister: () -> Unit,
    onGoClientRegister: () -> Unit,
    onGoStoreRegister: () -> Unit,
    onOpenLegal: (LegalDocumentType) -> Unit,
    onLoginSuccess: (Profile) -> Unit
) {
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var keepSignedIn by rememberSaveable { mutableStateOf(true) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var needsEmailConfirmation by remember { mutableStateOf(false) }
    var resendStatusMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initialEmail) {
        if (initialEmail.isNotBlank()) {
            email = initialEmail
        }
    }

    var showRecoveryDialog by remember { mutableStateOf(false) }
    var recEmail by remember { mutableStateOf("") }
    var recCodeSentHint by remember { mutableStateOf<String?>(null) }
    var recCode by remember { mutableStateOf("") }
    var recNewPass by remember { mutableStateOf("") }
    var recShowNewPass by remember { mutableStateOf(false) }
    var recError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CuidoCream)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CuidoLogo(fontSizeSp = 28)
        Text(
            text = "Tu cuenta en Cuido",
            style = MaterialTheme.typography.headlineMedium,
            color = CuidoInk
        )
        Text(
            text = "Inicia sesión o regístrate como Cuidador, Cliente o Tienda en Cuido.",
            style = MaterialTheme.typography.bodyMedium,
            color = CuidoInkMuted
        )

        Spacer(Modifier.height(2.dp))
        Text(
            text = "Crear cuenta nueva · Elige tu rol",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
            color = CuidoInk
        )

        RoleSelectCard(
            title = "Cuidador",
            subtitle = "Ofrece paseos, guardería y alojamiento y gana cuidando mascotas.",
            icon = Icons.Rounded.Badge,
            accentColor = CuidoCoral,
            softBg = CuidoCoralSoft,
            borderColor = CuidoCoral.copy(alpha = 0.28f),
            modifier = Modifier.testTag("go_caregiver_register_card"),
            onClick = onGoCaregiverRegister
        )

        RoleSelectCard(
            title = "Cliente",
            subtitle = "Encuentra cuidadores verificados para tu mascota cerca de ti.",
            icon = Icons.Rounded.Pets,
            accentColor = CuidoTrustGreen,
            softBg = CuidoTrustGreenSoft,
            borderColor = CuidoTrustGreen.copy(alpha = 0.30f),
            modifier = Modifier.testTag("go_client_register_card"),
            onClick = onGoClientRegister
        )

        RoleSelectCard(
            title = "Tienda",
            subtitle = "Anuncia tu tienda de alimentos y productos para mascotas en Cuido.",
            icon = Icons.Rounded.Storefront,
            accentColor = CuidoInk,
            softBg = Color(0xFFFFF5EA),
            borderColor = CuidoBorder,
            modifier = Modifier.testTag("go_store_register_card"),
            onClick = onGoStoreRegister
        )

        Spacer(Modifier.height(4.dp))

        Surface(
            color = CuidoWhite,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, CuidoBorder),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Iniciar sesión",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.Medium),
                    color = CuidoInk
                )

                if (!pendingConfirmationMessage.isNullOrBlank()) {
                    Surface(
                        color = CuidoTrustGreenSoft,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CuidoTrustGreen.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = pendingConfirmationMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoTrustGreen
                            )
                            if (email.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        onResendConfirmation(email) { res ->
                                            res.onSuccess { msg -> resendStatusMessage = msg }
                                                .onFailure { err -> resendStatusMessage = err.message }
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, CuidoTrustGreen)
                                ) {
                                    Text("Reenviar correo de confirmación", color = CuidoTrustGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                if (!resendStatusMessage.isNullOrBlank()) {
                    Surface(
                        color = CuidoTrustGreenSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = resendStatusMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoTrustGreen,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        authError = null
                        needsEmailConfirmation = false
                    },
                    label = { Text("Correo electrónico") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = cuidoFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("login_email_field")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; authError = null },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPassword) "Ocultar contraseña" else "Ver contraseña",
                                tint = CuidoInkMuted
                            )
                        }
                    },
                    colors = cuidoFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("login_password_field")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { keepSignedIn = !keepSignedIn }
                    ) {
                        Checkbox(
                            checked = keepSignedIn,
                            onCheckedChange = { keepSignedIn = it },
                            colors = CheckboxDefaults.colors(checkedColor = CuidoCoral)
                        )
                        Text(
                            text = "Mantener sesión",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInk
                        )
                    }
                    TextButton(onClick = {
                        recEmail = email
                        recCodeSentHint = null
                        recError = null
                        showRecoveryDialog = true
                    }) {
                        Text(
                            text = "¿Olvidaste tu contraseña?",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = CuidoTrustGreen
                        )
                    }
                }

                if (authError != null) {
                    Surface(
                        color = CuidoDangerSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = authError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoDanger
                            )
                            if (needsEmailConfirmation && email.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        onResendConfirmation(email) { res ->
                                            res.onSuccess { msg ->
                                                resendStatusMessage = msg
                                                authError = null
                                                needsEmailConfirmation = false
                                            }.onFailure { err ->
                                                authError = err.message
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, CuidoTrustGreen)
                                ) {
                                    Text("Reenviar enlace de confirmación", color = CuidoTrustGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (isSigningIn) return@Button
                        isSigningIn = true
                        authError = null
                        resendStatusMessage = null
                        onSignIn(email, password, keepSignedIn) { result ->
                            isSigningIn = false
                            result.onSuccess { profile ->
                                authError = null
                                needsEmailConfirmation = false
                                onDismissConfirmationMessage()
                                onLoginSuccess(profile)
                            }.onFailure { err ->
                                needsEmailConfirmation = err is EmailNotConfirmedException
                                authError = err.message ?: "No se pudo iniciar sesión."
                            }
                        }
                    },
                    enabled = !isSigningIn,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("login_submit_button")
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = CuidoWhite,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Entrando...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Entrar a mi cuenta", fontWeight = FontWeight.Bold)
                    }
                }

                if (!isSupabaseConnected) {
                    Text(
                        text = "Cuentas demo rápidas: mariana@cuido.co · sofia@cuido.co · tienda@cuido.co (Cuido*2026)",
                        style = MaterialTheme.typography.labelSmall,
                        color = CuidoInkMuted
                    )
                }
            }
        }

        Surface(
            color = CuidoWhite,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CuidoBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Legal, privacidad y seguridad",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = CuidoInk
                )
                Text(
                    text = "Consulta nuestras políticas antes de registrarte o conoce cómo eliminar tus datos en cualquier momento.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CuidoInkMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onOpenLegal(LegalDocumentType.TERMINOS) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CuidoBorder),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Icon(Icons.Rounded.Gavel, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Términos", color = CuidoInk, fontWeight = FontWeight.Medium)
                    }
                    OutlinedButton(
                        onClick = { onOpenLegal(LegalDocumentType.PRIVACIDAD) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CuidoBorder),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Privacidad", color = CuidoInk, fontWeight = FontWeight.Medium)
                    }
                }
                OutlinedButton(
                    onClick = { onOpenLegal(LegalDocumentType.POLITICA_TRATAMIENTO) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CuidoBorder),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Política de tratamiento de la información", color = CuidoInk, fontWeight = FontWeight.Medium)
                }
                OutlinedButton(
                    onClick = { onOpenLegal(LegalDocumentType.SEGURIDAD_PLAY) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CuidoBorder),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = CuidoInk, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Eliminación de datos y Soporte", color = CuidoInk, fontWeight = FontWeight.Medium)
                }
            }
        }

        CuidoCleanFooter()
    }

    if (showRecoveryDialog) {
        AlertDialog(
            onDismissRequest = { showRecoveryDialog = false },
            containerColor = CuidoWhite,
            icon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = CuidoTrustGreen) },
            title = { Text("Recuperar contraseña", color = CuidoInk, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Ingresa tu correo para recibir un código de recuperación y definir una nueva contraseña.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CuidoInkMuted
                    )
                    OutlinedTextField(
                        value = recEmail,
                        onValueChange = { recEmail = it; recError = null },
                        label = { Text("Correo electrónico") },
                        singleLine = true,
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            onSendRecovery(recEmail) { res ->
                                res.onSuccess { msg ->
                                    recCodeSentHint = msg
                                    recError = null
                                }.onFailure { err ->
                                    recError = err.message
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CuidoTrustGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Enviar código al correo", color = CuidoTrustGreen)
                    }
                    if (!recCodeSentHint.isNullOrBlank()) {
                        Surface(color = CuidoTrustGreenSoft, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = recCodeSentHint ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = CuidoTrustGreen,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        OutlinedTextField(
                            value = recCode,
                            onValueChange = { recCode = it; recError = null },
                            label = { Text("Código de verificación") },
                            singleLine = true,
                            colors = cuidoFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = recNewPass,
                            onValueChange = { recNewPass = it; recError = null },
                            label = { Text("Nueva contraseña (mín. 8 + 1 símbolo)") },
                            singleLine = true,
                            visualTransformation = if (recShowNewPass) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { recShowNewPass = !recShowNewPass }) {
                                    Icon(
                                        if (recShowNewPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null
                                    )
                                }
                            },
                            colors = cuidoFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (recNewPass.isNotEmpty()) {
                            PasswordStrengthMeter(password = recNewPass)
                        }
                    }
                    if (!recError.isNullOrBlank()) {
                        Text(recError ?: "", style = MaterialTheme.typography.bodySmall, color = CuidoDanger)
                    }
                }
            },
            confirmButton = {
                if (!recCodeSentHint.isNullOrBlank()) {
                    Button(
                        onClick = {
                            onResetPassword(recEmail, recCode, recNewPass) { res ->
                                res.onSuccess {
                                    showRecoveryDialog = false
                                }.onFailure { err ->
                                    recError = err.message
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen)
                    ) {
                        Text("Cambiar contraseña")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showRecoveryDialog = false }) {
                    Text("Cerrar", color = CuidoInkMuted)
                }
            }
        )
    }
}

@Composable
private fun RoleSelectCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    softBg: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = CuidoWhite,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(softBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Medium),
                    color = CuidoInk
                )
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CaregiverRegisterScreen(
    croppedAvatarUri: String?,
    bannerUris: List<String>,
    onBack: () -> Unit,
    onGoToLogin: () -> Unit,
    onOpenAvatarCropper: (android.net.Uri) -> Unit,
    onOpenBannerCropper: (android.net.Uri) -> Unit,
    onRemoveBanner: (String) -> Unit,
    onSubmit: (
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
        dataAuthAccepted: Boolean,
        onError: (String, Boolean) -> Unit
    ) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var confirmCorreo by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var telefono by rememberSaveable { mutableStateOf("") }
    var experiencia by rememberSaveable { mutableStateOf("") }
    var anosExp by rememberSaveable { mutableStateOf("2") }
    var selectedZone by rememberSaveable { mutableStateOf("Laureles") }

    val draftServices = remember {
        mutableStateListOf(
            CaregiverServiceItem(
                id = "draft-1",
                caregiverId = "",
                tipo = ServiceCategory.PASEOS,
                zona = "Laureles",
                precioCop = 20000,
                unidad = ServiceUnit.HORA,
                experiencia = "Paseos seguros con ruta en parques"
            )
        )
    }

    var newTipo by remember { mutableStateOf(ServiceCategory.GUARDERIA) }
    var newZona by remember { mutableStateOf("Laureles") }
    var newPrecio by remember { mutableStateOf("40000") }
    var newUnidad by remember { mutableStateOf(ServiceUnit.DIA) }
    var newExp by remember { mutableStateOf("") }

    var contractAccepted by rememberSaveable { mutableStateOf(false) }
    var dataAuthAccepted by rememberSaveable { mutableStateOf(false) }
    var showContractModal by remember { mutableStateOf(false) }
    var showDataPolicyModal by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }
    var duplicateEmailError by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onOpenAvatarCropper(uri)
    }
    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onOpenBannerCropper(uri)
    }

    Scaffold(containerColor = CuidoCream) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("caregiver_register_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = CuidoInk)
                }
                Column {
                    Text("Registro de cuidador", style = MaterialTheme.typography.headlineSmall, color = CuidoInk)
                    Text("Crea tu cuenta, configura tus servicios y fotos", style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted)
                }
            }

            // Sección 1: Foto de perfil (circular cara) y Banners separados (1-3 fotos)
            Surface(
                color = CuidoWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Foto de perfil (tu rostro)", style = MaterialTheme.typography.titleSmall, color = CuidoInk)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AvatarCircle(
                            localUri = croppedAvatarUri,
                            fallbackRes = null,
                            nameForInitial = nombre.ifBlank { "C" },
                            size = 68.dp,
                            contentDescription = "Foto de perfil cuidador"
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Se muestra circular junto a tu nombre y saludo. Si no subes foto se muestra tu inicial.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInkMuted
                            )
                            OutlinedButton(
                                onClick = {
                                    avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (croppedAvatarUri == null) "Subir foto de perfil" else "Cambiar foto de perfil")
                            }
                        }
                    }

                    Text("Banner / fotos de portada (hasta 3)", style = MaterialTheme.typography.titleSmall, color = CuidoInk)
                    Text(
                        text = "Estas fotos grandes se deslizan en tu tarjeta y en tu perfil. Nunca usamos tu foto de perfil como banner.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CuidoInkMuted
                    )
                    if (bannerUris.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            bannerUris.forEachIndexed { idx, uri ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(84.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                ) {
                                    CaregiverPhoto(
                                        localUri = uri,
                                        fallbackRes = null,
                                        contentDescription = "Banner ${idx + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        color = CuidoInk.copy(alpha = 0.7f),
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(22.dp)
                                            .clickable { onRemoveBanner(uri) }
                                    ) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Quitar banner",
                                            tint = CuidoWhite,
                                            modifier = Modifier.padding(4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (bannerUris.size < 3) {
                        OutlinedButton(
                            onClick = {
                                bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CuidoTrustGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Agregar foto de banner (${bannerUris.size}/3)",
                                color = CuidoTrustGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Sección 2: Datos personales y acceso
            Surface(
                color = CuidoWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Datos de cuenta", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it; formError = null },
                        label = { Text("Nombre completo *") },
                        singleLine = true,
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("cg_reg_name")
                    )
                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it; formError = null; duplicateEmailError = false },
                        label = { Text("Correo electrónico *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("cg_reg_email")
                    )
                    OutlinedTextField(
                        value = confirmCorreo,
                        onValueChange = { confirmCorreo = it; formError = null },
                        label = { Text("Confirmar correo electrónico *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("cg_reg_email_confirm")
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; formError = null },
                        label = { Text("Contraseña (mín. 8 caracteres y 1 símbolo) *") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Ver contraseña"
                                )
                            }
                        },
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("cg_reg_password")
                    )
                    PasswordStrengthMeter(password = password)

                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it; formError = null },
                        label = { Text("Teléfono de contacto (privado) *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Zona / sector principal en Medellín y Valle de Aburrá *", style = MaterialTheme.typography.titleSmall, color = CuidoInk)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        VALLE_DE_ABURRA_ZONES.filter { it != "Todas" }.forEach { zone ->
                            FilterChip(
                                selected = selectedZone == zone,
                                onClick = { selectedZone = zone; newZona = zone },
                                label = { Text(zone) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CuidoCoralSoft,
                                    selectedLabelColor = CuidoCoral
                                )
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = anosExp,
                            onValueChange = { anosExp = it.filter { c -> c.isDigit() } },
                            label = { Text("Años de exp.") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = cuidoFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.width(120.dp)
                        )
                        OutlinedTextField(
                            value = experiencia,
                            onValueChange = { experiencia = it; formError = null },
                            label = { Text("Sobre ti y tu experiencia *") },
                            minLines = 2,
                            colors = cuidoFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Sección 3: Múltiples servicios por cuidador
            Surface(
                color = CuidoWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tus servicios y precios (COP)", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                    Text(
                        text = "Puedes ofrecer varios servicios (paseos, guardería, alojamiento, cuidado de mascota, visitas a gatos). El cliente elegirá cuál solicitar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CuidoInkMuted
                    )

                    draftServices.forEach { item ->
                        Surface(
                            color = CuidoCream,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CuidoBorder)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.tipo.label} · ${CopFormatter.format(item.precioCop)} ${item.unidad.label}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CuidoInk
                                    )
                                    Text(
                                        text = "Zona/sector: ${item.zona}" + if (item.experiencia.isNotBlank()) " · ${item.experiencia}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CuidoInkMuted
                                    )
                                }
                                if (draftServices.size > 1) {
                                    IconButton(onClick = { draftServices.remove(item) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Quitar servicio", tint = CuidoDanger)
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        color = CuidoCream,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CuidoBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Agregar servicio", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = CuidoTrustGreen)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    ServiceCategory.PASEOS,
                                    ServiceCategory.GUARDERIA,
                                    ServiceCategory.ALOJAMIENTO,
                                    ServiceCategory.CUIDADO_MASCOTA,
                                    ServiceCategory.VISITAS_GATOS
                                ).forEach { cat ->
                                    FilterChip(
                                        selected = newTipo == cat,
                                        onClick = { newTipo = cat },
                                        label = { Text(cat.label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newZona,
                                    onValueChange = { newZona = it },
                                    label = { Text("Zona / sector") },
                                    singleLine = true,
                                    colors = cuidoFieldColors(),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = newPrecio,
                                    onValueChange = { newPrecio = it.filter { c -> c.isDigit() } },
                                    label = { Text("Precio COP") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = cuidoFieldColors(),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ServiceUnit.entries.forEach { u ->
                                    FilterChip(
                                        selected = newUnidad == u,
                                        onClick = { newUnidad = u },
                                        label = { Text(u.label) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = newExp,
                                onValueChange = { newExp = it },
                                label = { Text("Experiencia en este servicio (opcional)") },
                                singleLine = true,
                                colors = cuidoFieldColors(),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedButton(
                                onClick = {
                                    val priceInt = newPrecio.toIntOrNull()?.coerceAtLeast(10000) ?: 25000
                                    draftServices.add(
                                        CaregiverServiceItem(
                                            id = "draft-${UUID.randomUUID().toString().take(6)}",
                                            caregiverId = "",
                                            tipo = newTipo,
                                            zona = newZona.ifBlank { selectedZone },
                                            precioCop = priceInt,
                                            unidad = newUnidad,
                                            experiencia = newExp.trim()
                                        )
                                    )
                                    newExp = ""
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CuidoTrustGreen),
                                modifier = Modifier.fillMaxWidth().testTag("add_another_service_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Agregar otro servicio", color = CuidoTrustGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Sección 4: Contrato obligatorio de Cuido
            ContractConsentCard(
                role = UserRole.CUIDADOR,
                accepted = contractAccepted,
                onToggle = { contractAccepted = it },
                onReadFullContract = { showContractModal = true }
            )

            // Sección 5: Autorización Ley 1581 de 2012 (casilla separada, desmarcada por defecto)
            DataAuthorizationCard(
                accepted = dataAuthAccepted,
                onToggle = { dataAuthAccepted = it; formError = null },
                onReadFullPolicy = { showDataPolicyModal = true }
            )

            if (formError != null) {
                Surface(color = CuidoDangerSoft, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(formError ?: "", style = MaterialTheme.typography.bodySmall, color = CuidoDanger)
                        if (duplicateEmailError) {
                            OutlinedButton(
                                onClick = onGoToLogin,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CuidoTrustGreen)
                            ) {
                                Text("Ir a Iniciar sesión", color = CuidoTrustGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val eval = PasswordStrengthEvaluator.evaluate(password)
                    when {
                        nombre.isBlank() || correo.isBlank() || telefono.isBlank() || experiencia.isBlank() -> {
                            formError = "Completa nombre, correo, teléfono y experiencia para crear tu perfil."
                        }
                        !correo.trim().equals(confirmCorreo.trim(), ignoreCase = true) -> {
                            formError = "Los dos correos electrónicos no coinciden."
                        }
                        !eval.isValid -> {
                            formError = "La contraseña debe tener mínimo 8 caracteres y al menos un símbolo (ej. Cuido*2026)."
                        }
                        !contractAccepted -> {
                            formError = "Debes leer y aceptar el contrato y normas de cuidador Cuido antes de registrarte."
                        }
                        !dataAuthAccepted -> {
                            formError = "Para crear tu cuenta debes autorizar el tratamiento de tus datos personales."
                        }
                        else -> {
                            if (isSubmitting) return@Button
                            isSubmitting = true
                            formError = null
                            onSubmit(
                                nombre.trim(),
                                correo.trim(),
                                password,
                                telefono.trim(),
                                draftServices.firstOrNull()?.tipo ?: ServiceCategory.PASEOS,
                                anosExp.toIntOrNull() ?: 2,
                                experiencia.trim(),
                                selectedZone,
                                draftServices.toList(),
                                croppedAvatarUri,
                                bannerUris,
                                true,
                                true
                            ) { err, isDuplicate ->
                                isSubmitting = false
                                formError = err
                                duplicateEmailError = isDuplicate
                            }
                        }
                    }
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("caregiver_register_submit")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CuidoWhite, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Creando cuenta...", fontWeight = FontWeight.Bold)
                } else {
                    Text("Crear cuenta de cuidador", fontWeight = FontWeight.Bold)
                }
            }

            CuidoCleanFooter()
        }
    }

    if (showContractModal) {
        CuidoContractModalDialog(
            role = UserRole.CUIDADOR,
            onAcceptAndClose = {
                contractAccepted = true
                showContractModal = false
            },
            onDismiss = { showContractModal = false }
        )
    }
    if (showDataPolicyModal) {
        CuidoDataPolicyModalDialog(
            onAcceptAndClose = {
                dataAuthAccepted = true
                showDataPolicyModal = false
            },
            onDismiss = { showDataPolicyModal = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClientRegisterScreen(
    croppedClientAvatarUri: String?,
    croppedPetPhotoUri: String?,
    onBack: () -> Unit,
    onGoToLogin: () -> Unit,
    onOpenClientAvatarCropper: (android.net.Uri) -> Unit,
    onOpenPetCropper: (android.net.Uri) -> Unit,
    onSubmit: (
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
        dataAuthAccepted: Boolean,
        onError: (String, Boolean) -> Unit
    ) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var confirmCorreo by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var telefono by rememberSaveable { mutableStateOf("") }

    var petNombre by rememberSaveable { mutableStateOf("") }
    var petTipo by rememberSaveable { mutableStateOf(PetType.PERRO) }
    var petRaza by rememberSaveable { mutableStateOf("") }
    var petEdad by rememberSaveable { mutableStateOf("") }

    var contractAccepted by rememberSaveable { mutableStateOf(false) }
    var dataAuthAccepted by rememberSaveable { mutableStateOf(false) }
    var showContractModal by remember { mutableStateOf(false) }
    var showDataPolicyModal by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }
    var duplicateEmailError by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    val clientAvatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onOpenClientAvatarCropper(uri)
    }
    val petPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onOpenPetCropper(uri)
    }

    Scaffold(containerColor = CuidoCream) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("client_register_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = CuidoInk)
                }
                Column {
                    Text("Registro de cliente", style = MaterialTheme.typography.headlineSmall, color = CuidoInk)
                    Text("Crea tu cuenta y registra a tu mascota", style = MaterialTheme.typography.bodySmall, color = CuidoInkMuted)
                }
            }

            Surface(
                color = CuidoWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AvatarCircle(
                            localUri = croppedClientAvatarUri,
                            fallbackRes = null,
                            nameForInitial = nombre.ifBlank { "C" },
                            size = 62.dp,
                            contentDescription = "Foto cliente"
                        )
                        OutlinedButton(
                            onClick = {
                                clientAvatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (croppedClientAvatarUri == null) "Foto de perfil (opcional)" else "Cambiar foto")
                        }
                    }

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it; formError = null },
                        label = { Text("Nombre completo *") },
                        singleLine = true,
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("client_reg_name")
                    )
                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it; formError = null; duplicateEmailError = false },
                        label = { Text("Correo electrónico *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("client_reg_email")
                    )
                    OutlinedTextField(
                        value = confirmCorreo,
                        onValueChange = { confirmCorreo = it; formError = null },
                        label = { Text("Confirmar correo electrónico *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("client_reg_email_confirm")
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; formError = null },
                        label = { Text("Contraseña (mín. 8 caracteres y 1 símbolo) *") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Ver contraseña"
                                )
                            }
                        },
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("client_reg_password")
                    )
                    PasswordStrengthMeter(password = password)

                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it; formError = null },
                        label = { Text("Teléfono de contacto *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Surface(
                color = CuidoWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tu mascota", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PetType.entries.forEach { tipo ->
                            FilterChip(
                                selected = petTipo == tipo,
                                onClick = { petTipo = tipo },
                                label = { Text(tipo.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CuidoTrustGreenSoft,
                                    selectedLabelColor = CuidoTrustGreen
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = petNombre,
                        onValueChange = { petNombre = it; formError = null },
                        label = { Text("Nombre de tu mascota *") },
                        singleLine = true,
                        colors = cuidoFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("client_reg_pet_name")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = petRaza,
                            onValueChange = { petRaza = it },
                            label = { Text("Raza / tamaño") },
                            singleLine = true,
                            colors = cuidoFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = petEdad,
                            onValueChange = { petEdad = it },
                            label = { Text("Edad") },
                            singleLine = true,
                            colors = cuidoFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.width(110.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            petPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (croppedPetPhotoUri == null) "Subir foto de tu mascota" else "Foto lista ✓")
                    }
                }
            }

            ContractConsentCard(
                role = UserRole.CLIENTE,
                accepted = contractAccepted,
                onToggle = { contractAccepted = it },
                onReadFullContract = { showContractModal = true }
            )

            DataAuthorizationCard(
                accepted = dataAuthAccepted,
                onToggle = { dataAuthAccepted = it; formError = null },
                onReadFullPolicy = { showDataPolicyModal = true }
            )

            if (formError != null) {
                Surface(color = CuidoDangerSoft, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(formError ?: "", style = MaterialTheme.typography.bodySmall, color = CuidoDanger)
                        if (duplicateEmailError) {
                            OutlinedButton(
                                onClick = onGoToLogin,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CuidoTrustGreen)
                            ) {
                                Text("Ir a Iniciar sesión", color = CuidoTrustGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val eval = PasswordStrengthEvaluator.evaluate(password)
                    when {
                        nombre.isBlank() || correo.isBlank() || telefono.isBlank() || petNombre.isBlank() -> {
                            formError = "Completa tus datos y el nombre de tu mascota."
                        }
                        !correo.trim().equals(confirmCorreo.trim(), ignoreCase = true) -> {
                            formError = "Los dos correos electrónicos no coinciden."
                        }
                        !eval.isValid -> {
                            formError = "La contraseña debe tener mínimo 8 caracteres y al menos un símbolo (ej. Cuido*2026)."
                        }
                        !contractAccepted -> {
                            formError = "Debes leer y aceptar el contrato de cliente Cuido antes de registrarte."
                        }
                        !dataAuthAccepted -> {
                            formError = "Para crear tu cuenta debes autorizar el tratamiento de tus datos personales."
                        }
                        else -> {
                            if (isSubmitting) return@Button
                            isSubmitting = true
                            formError = null
                            onSubmit(
                                nombre.trim(),
                                correo.trim(),
                                password,
                                telefono.trim(),
                                croppedClientAvatarUri,
                                petNombre.trim(),
                                petTipo,
                                petRaza.trim(),
                                petEdad.trim(),
                                croppedPetPhotoUri,
                                true,
                                true
                            ) { err, isDuplicate ->
                                isSubmitting = false
                                formError = err
                                duplicateEmailError = isDuplicate
                            }
                        }
                    }
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("client_register_submit")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CuidoWhite, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Creando cuenta...", fontWeight = FontWeight.Bold)
                } else {
                    Text("Registrarme como cliente", fontWeight = FontWeight.Bold)
                }
            }

            CuidoCleanFooter()
        }
    }

    if (showContractModal) {
        CuidoContractModalDialog(
            role = UserRole.CLIENTE,
            onAcceptAndClose = {
                contractAccepted = true
                showContractModal = false
            },
            onDismiss = { showContractModal = false }
        )
    }
    if (showDataPolicyModal) {
        CuidoDataPolicyModalDialog(
            onAcceptAndClose = {
                dataAuthAccepted = true
                showDataPolicyModal = false
            },
            onDismiss = { showDataPolicyModal = false }
        )
    }
}

@Composable
fun DataAuthorizationCard(
    accepted: Boolean,
    onToggle: (Boolean) -> Unit,
    onReadFullPolicy: () -> Unit
) {
    Surface(
        color = if (accepted) CuidoTrustGreenSoft else CuidoWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (accepted) CuidoTrustGreen else CuidoBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(!accepted) }
            ) {
                Checkbox(
                    checked = accepted,
                    onCheckedChange = onToggle,
                    colors = CheckboxDefaults.colors(checkedColor = CuidoTrustGreen),
                    modifier = Modifier.testTag("data_auth_accept_checkbox")
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = com.example.model.CUIDO_DATA_AUTH_CHECKBOX_TEXT,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = CuidoInk
                    )
                    Text(
                        text = "Política de tratamiento de la información",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline
                        ),
                        color = CuidoTrustGreen,
                        modifier = Modifier.clickable(onClick = onReadFullPolicy)
                    )
                    Text(
                        text = com.example.model.CUIDO_DATA_AUTH_NOTICE,
                        style = MaterialTheme.typography.labelSmall,
                        color = CuidoInkMuted
                    )
                }
            }
        }
    }
}

@Composable
fun CuidoDataPolicyModalDialog(
    onAcceptAndClose: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CuidoWhite,
        title = {
            Text(
                text = "Política de tratamiento de la información",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CuidoInk
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DataPolicyContent()
            }
        },
        confirmButton = {
            Button(
                onClick = onAcceptAndClose,
                colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Aceptar y volver")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar", color = CuidoInkMuted) }
        }
    )
}

@Composable
fun PasswordStrengthMeter(password: String) {
    val result = remember(password) { PasswordStrengthEvaluator.evaluate(password) }
    val barColor = when (result.level) {
        PasswordStrengthLevel.DEBIL -> CuidoDanger
        PasswordStrengthLevel.MEDIA -> CuidoAmber
        PasswordStrengthLevel.FUERTE -> CuidoTrustGreen
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Seguridad: ${result.level.label}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = barColor
            )
            Text(
                text = buildString {
                    append(if (result.hasMinLength) "✓ 8+ car." else "8+ car.")
                    append(" · ")
                    append(if (result.hasSymbol) "✓ 1 símbolo" else "1 símbolo")
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (result.isValid) CuidoTrustGreen else CuidoInkMuted
            )
        }
        LinearProgressIndicator(
            progress = { if (password.isEmpty()) 0f else result.level.progress },
            color = barColor,
            trackColor = CuidoBorder,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}

@Composable
fun ContractConsentCard(
    role: UserRole,
    accepted: Boolean,
    onToggle: (Boolean) -> Unit,
    onReadFullContract: () -> Unit
) {
    Surface(
        color = if (accepted) CuidoTrustGreenSoft else CuidoWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (accepted) CuidoTrustGreen else CuidoBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(!accepted) }
            ) {
                Checkbox(
                    checked = accepted,
                    onCheckedChange = onToggle,
                    colors = CheckboxDefaults.colors(checkedColor = CuidoTrustGreen),
                    modifier = Modifier.testTag("contract_accept_checkbox")
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Acepto el ${CuidoContractsLabel(role)} y la comisión del 12% dentro de Cuido.",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = CuidoInk
                    )
                    Text(
                        text = "Leer contrato completo sin perder mis datos",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline
                        ),
                        color = CuidoTrustGreen,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clickable(onClick = onReadFullContract)
                    )
                }
                if (accepted) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

private fun CuidoContractsLabel(role: UserRole): String = when (role) {
    UserRole.CUIDADOR -> "Contrato de Cuidador Cuido"
    UserRole.CLIENTE -> "Contrato de Cliente Cuido"
    UserRole.TIENDA -> "Contrato de Tienda Aliada Cuido"
    UserRole.ADMIN -> "Contrato Cuido"
}

@Composable
fun cuidoFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CuidoCoral,
    unfocusedBorderColor = CuidoBorder,
    focusedContainerColor = CuidoWhite,
    unfocusedContainerColor = CuidoWhite,
    focusedLabelColor = CuidoCoral,
    unfocusedLabelColor = CuidoInkMuted,
    focusedTextColor = CuidoInk,
    unfocusedTextColor = CuidoInk
)
