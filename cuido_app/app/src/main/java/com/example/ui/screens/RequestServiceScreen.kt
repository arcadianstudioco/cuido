package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.material3.SelectableDates
import com.example.model.Caregiver
import com.example.model.CopFormatter
import com.example.model.FeeCalculator
import com.example.model.PaymentChannelMode
import com.example.model.PaymentMethod
import com.example.model.PaymentSettings
import com.example.model.Pet
import com.example.model.PetType
import com.example.ui.components.CuidoCleanFooter
import com.example.ui.components.CuidoLogo
import com.example.ui.components.CuidoPaymentQrBox
import com.example.util.ImageCompressionPreset
import java.io.File
import java.util.Calendar
import com.example.ui.theme.CuidoBorder
import com.example.ui.theme.CuidoCoral
import com.example.ui.theme.CuidoCoralSoft
import com.example.ui.theme.CuidoCream
import com.example.ui.theme.CuidoInk
import com.example.ui.theme.CuidoInkMuted
import com.example.ui.theme.CuidoTrustGreen
import com.example.ui.theme.CuidoTrustGreenSoft
import com.example.ui.theme.CuidoWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RequestServiceScreen(
    caregiver: Caregiver,
    preloadedPet: Pet?,
    paymentSettings: PaymentSettings = PaymentSettings(),
    initialServiceTitle: String? = null,
    isUserSignedIn: Boolean = true,
    onGoToLogin: () -> Unit = {},
    onGoToClientRegister: () -> Unit = {},
    onCompressReceiptPhoto: (Uri, ImageCompressionPreset, (String?) -> Unit) -> Unit = { u, _, cb -> cb(u.toString()) },
    onBack: () -> Unit,
    onSubmit: (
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
    ) -> Unit
) {
    BackHandler(onBack = onBack)

    if (!isUserSignedIn) {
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
                        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = CuidoInk)
                        }
                        Text(
                            text = "Cuenta requerida",
                            style = MaterialTheme.typography.titleLarge,
                            color = CuidoInk
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CuidoLogo(fontSizeSp = 26)
                        Text(
                            text = "Inicia sesión para hacer una cita",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = CuidoInk,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Para reservar con ${caregiver.nombre}, proteger tu pago y generar tu comprobante en Cuido, debes crear una cuenta de cliente o iniciar sesión.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CuidoInkMuted,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onGoToClientRegister,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("request_auth_register_button")
                        ) {
                            Text("Registrarme como cliente", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = onGoToLogin,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, CuidoTrustGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CuidoTrustGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("request_auth_login_button")
                        ) {
                            Text("Ya tengo cuenta · Iniciar sesión", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
        return
    }

    val serviceOptions = remember(caregiver) {
        if (caregiver.servicesList.isNotEmpty()) {
            caregiver.servicesList.map { "${it.tipo.label} (${it.unidad.label})" to it.precioCop }
        } else {
            caregiver.preciosCop.entries.map { it.key to it.value }
        }
    }
    var selectedService by remember(caregiver.id, initialServiceTitle) {
        mutableStateOf(
            initialServiceTitle?.takeIf { title -> serviceOptions.any { it.first == title } }
                ?: serviceOptions.firstOrNull()?.first
                ?: "Paseo (por hora)"
        )
    }
    val selectedBasePrice = serviceOptions.find { it.first == selectedService }?.second ?: caregiver.precioMinimoCop

    var petName by remember { mutableStateOf(preloadedPet?.nombre ?: "") }
    var petType by remember { mutableStateOf(preloadedPet?.tipo ?: PetType.PERRO) }
    var petBreed by remember { mutableStateOf(preloadedPet?.raza ?: "") }
    var petAge by remember { mutableStateOf(preloadedPet?.edad ?: "") }

    val defaultTodayDate = remember {
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("es-CO")).format(Date())
    }
    var selectedDate by remember { mutableStateOf(defaultTodayDate) }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedTime by remember { mutableStateOf("09:00 AM") }
    var message by remember { mutableStateOf("") }

    var certificadoSalud by remember { mutableStateOf(true) }
    var contratoLeyKiara by remember { mutableStateOf(true) }

    var stepPayment by remember { mutableStateOf(false) }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.NEQUI_QR) }
    var channelMode by remember { mutableStateOf(PaymentChannelMode.QR) }
    var comprobanteReferencia by remember { mutableStateOf("") }
    var comprobanteFotoUri by remember { mutableStateOf<String?>(null) }
    var paymentError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }

    val receiptLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onCompressReceiptPhoto(uri, ImageCompressionPreset.RECEIPT) { savedPath ->
                comprobanteFotoUri = savedPath
            }
        }
    }

    val clientFee = FeeCalculator.clientFee(selectedBasePrice)
    val caregiverCommission = FeeCalculator.caregiverCommission(selectedBasePrice)
    val totalToPay = FeeCalculator.totalClientPays(selectedBasePrice)
    val caregiverNet = FeeCalculator.caregiverNet(selectedBasePrice)

    val timeSlots = listOf("08:00 AM", "09:00 AM", "11:00 AM", "02:00 PM", "04:00 PM", "06:00 PM")

    Scaffold(
        containerColor = CuidoCream,
        topBar = {
            Surface(
                color = CuidoWhite,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (stepPayment) stepPayment = false else onBack()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = CuidoInk)
                    }
                    Column {
                        Text(
                            text = if (stepPayment) "Pago protegido" else "Solicitar servicio",
                            style = MaterialTheme.typography.titleLarge,
                            color = CuidoInk
                        )
                        Text(
                            text = "Con ${caregiver.nombre} · ${caregiver.zona}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInkMuted
                        )
                    }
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (!stepPayment) {
                // Step 1: Service Request Details
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "1. Elige el servicio",
                            style = MaterialTheme.typography.titleMedium,
                            color = CuidoInk
                        )
                        serviceOptions.forEach { (serviceName, price) ->
                            val isSelected = selectedService == serviceName
                            Surface(
                                onClick = { selectedService = serviceName },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) CuidoCoralSoft else CuidoCream,
                                border = BorderStroke(1.dp, if (isSelected) CuidoCoral else CuidoBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { selectedService = serviceName },
                                            colors = RadioButtonDefaults.colors(selectedColor = CuidoCoral)
                                        )
                                        Text(
                                            text = serviceName,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                            color = CuidoInk
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = CopFormatter.format(price),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CuidoCoral,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                // Step 2: Pet Info
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Pets, contentDescription = null, tint = CuidoCoral)
                            Text(
                                text = "2. Datos de tu mascota",
                                style = MaterialTheme.typography.titleMedium,
                                color = CuidoInk
                            )
                        }

                        OutlinedTextField(
                            value = petName,
                            onValueChange = { petName = it },
                            label = { Text("Nombre de tu mascota") },
                            placeholder = { Text("Ej. Bruno") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("request_pet_name"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CuidoCoral,
                                unfocusedBorderColor = CuidoBorder
                            )
                        )

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PetType.entries.forEach { t ->
                                FilterChip(
                                    selected = petType == t,
                                    onClick = { petType = t },
                                    label = { Text(t.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CuidoCoralSoft,
                                        selectedLabelColor = CuidoCoral
                                    )
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = petBreed,
                                onValueChange = { petBreed = it },
                                label = { Text("Raza") },
                                placeholder = { Text("Criollo, Poodle...") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("request_pet_breed"),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CuidoCoral,
                                    unfocusedBorderColor = CuidoBorder
                                )
                            )
                            OutlinedTextField(
                                value = petAge,
                                onValueChange = { petAge = it },
                                label = { Text("Edad") },
                                placeholder = { Text("3 años") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(0.8f)
                                    .testTag("request_pet_age"),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CuidoCoral,
                                    unfocusedBorderColor = CuidoBorder
                                )
                            )
                        }
                    }
                }

                // Step 3: Date, Time & Message
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "3. Fecha, hora y mensaje",
                            style = MaterialTheme.typography.titleMedium,
                            color = CuidoInk
                        )

                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CuidoBorder)
                        ) {
                            Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = CuidoCoral)
                            Spacer(Modifier.width(8.dp))
                            Text("Fecha seleccionada: $selectedDate", color = CuidoInk)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(18.dp))
                            Text("Hora de inicio", style = MaterialTheme.typography.titleSmall, color = CuidoInk)
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            timeSlots.forEach { slot ->
                                FilterChip(
                                    selected = selectedTime == slot,
                                    onClick = { selectedTime = slot },
                                    label = { Text(slot) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CuidoCoralSoft,
                                        selectedLabelColor = CuidoCoral
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it },
                            label = { Text("Mensaje o cuidados especiales") },
                            placeholder = { Text("Ej. Horarios de comida, alergias o rutina de paseo...") },
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("request_message_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CuidoCoral,
                                unfocusedBorderColor = CuidoBorder
                            )
                        )
                    }
                }

                // Commission Transparency + Ley Kiara 2480
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Resumen transparente en COP",
                            style = MaterialTheme.typography.titleMedium,
                            color = CuidoInk
                        )
                        PriceLine("Valor del servicio ($selectedService)", CopFormatter.format(selectedBasePrice))
                        HorizontalDivider(color = CuidoBorder)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total a pagar a Cuido",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CuidoInk,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = CopFormatter.format(totalToPay),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CuidoCoral,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Surface(
                            color = CuidoCream,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Pago 100% protegido dentro de Cuido. Tu dinero queda resguardado en nuestra plataforma hasta que confirmes que el servicio fue realizado. Si acuerdas o pagas por fuera pierdes garantía, reseña y respaldo de Cuido.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInkMuted,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Mandatory Ley Kiara checkboxes
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoTrustGreenSoft),
                    border = BorderStroke(1.dp, CuidoTrustGreen.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = CuidoTrustGreen)
                            Text(
                                text = "Requisitos Ley Kiara 2480 de 2025",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CuidoTrustGreen
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { certificadoSalud = !certificadoSalud },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = certificadoSalud,
                                onCheckedChange = { certificadoSalud = it },
                                colors = CheckboxDefaults.colors(checkedColor = CuidoTrustGreen)
                            )
                            Text(
                                text = "Confirmo que mi mascota tiene certificado de salud y vacunas al día.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInk
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { contratoLeyKiara = !contratoLeyKiara },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = contratoLeyKiara,
                                onCheckedChange = { contratoLeyKiara = it },
                                colors = CheckboxDefaults.colors(checkedColor = CuidoTrustGreen)
                            )
                            Text(
                                text = "Acepto el contrato obligatorio de cuidado (máximo 8 perros por cuidador).",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInk
                            )
                        }
                    }
                }

                if (formError != null) {
                    Text(
                        text = formError!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        when {
                            petName.isBlank() -> formError = "Por favor escribe el nombre de tu mascota."
                            petBreed.isBlank() -> formError = "Por favor indica la raza o mezcla de tu mascota."
                            petAge.isBlank() -> formError = "Por favor indica la edad aproximada."
                            !certificadoSalud || !contratoLeyKiara ->
                                formError = "Debes aceptar el certificado de salud y el contrato de la Ley Kiara 2480."
                            else -> {
                                formError = null
                                stepPayment = true
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("request_continue_payment_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral)
                ) {
                    Text(
                        text = "Continuar al pago protegido (${CopFormatter.format(totalToPay)})",
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // Step 2: Protected Nequi QR / Nu / Bancolombia + In-App Receipt
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoTrustGreenSoft),
                    border = BorderStroke(1.dp, CuidoTrustGreen.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = CuidoTrustGreen,
                            modifier = Modifier.size(30.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Pago protegido dentro de Cuido",
                                style = MaterialTheme.typography.titleMedium,
                                color = CuidoTrustGreen
                            )
                            Text(
                                text = "Paga por Nequi con QR, Nu o Bancolombia y guarda tu comprobante en la app. El dinero solo se libera a ${caregiver.nombre} al finalizar el servicio. Si pagas por fuera pierdes la protección, garantía y respaldo de Cuido.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInk
                            )
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "1. Elige tu medio de pago",
                            style = MaterialTheme.typography.titleMedium,
                            color = CuidoInk
                        )

                        PaymentMethod.entries.forEach { method ->
                            val selected = paymentMethod == method
                            val configured = paymentSettings.isConfigured(method)
                            Surface(
                                onClick = {
                                    paymentMethod = method
                                    paymentError = null
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) CuidoCoralSoft else CuidoCream,
                                border = BorderStroke(1.5.dp, if (selected) CuidoCoral else CuidoBorder),
                                modifier = Modifier.testTag("payment_method_${method.name}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { paymentMethod = method },
                                        colors = RadioButtonDefaults.colors(selectedColor = CuidoCoral)
                                    )
                                    Icon(
                                        imageVector = if (method == PaymentMethod.NEQUI_QR) {
                                            Icons.Rounded.QrCode2
                                        } else {
                                            Icons.Rounded.AccountBalance
                                        },
                                        contentDescription = null,
                                        tint = if (selected) CuidoCoral else CuidoInkMuted
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = method.label,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CuidoInk
                                        )
                                        Text(
                                            text = if (configured) method.subtitle else "Cuenta Bancolombia pendiente de configurar en Administración",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CuidoInkMuted
                                        )
                                    }
                                }
                            }
                        }

                        val destAccount = paymentSettings.destinationFor(paymentMethod)
                        val qrImg = paymentSettings.qrUrlFor(paymentMethod)

                        CuidoPaymentQrBox(
                            method = paymentMethod,
                            payload = "CUIDO|${paymentMethod.dbValue.uppercase()}|$destAccount|$totalToPay",
                            destinationAccount = destAccount,
                            qrImageUrl = qrImg,
                            amountCop = totalToPay,
                            modifier = Modifier.testTag("nequi_qr_box")
                        )
                    }
                }

                // In-app Receipt Registration Card
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = CuidoTrustGreen)
                            Text(
                                text = "2. Comprobante dentro de Cuido",
                                style = MaterialTheme.typography.titleMedium,
                                color = CuidoInk
                            )
                        }

                        OutlinedTextField(
                            value = comprobanteReferencia,
                            onValueChange = {
                                comprobanteReferencia = it
                                paymentError = null
                            },
                            label = { Text("Número de referencia / aprobación") },
                            placeholder = { Text("Ej. NEQ-849201, NU-390452 o BCO-715890") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payment_receipt_reference_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CuidoTrustGreen,
                                unfocusedBorderColor = CuidoBorder
                            )
                        )

                        OutlinedButton(
                            onClick = {
                                receiptLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("payment_receipt_attach_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CuidoTrustGreen)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                tint = CuidoTrustGreen
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (comprobanteFotoUri == null) {
                                    "Adjuntar comprobante (opcional)"
                                } else {
                                    "Cambiar captura del comprobante"
                                },
                                color = CuidoTrustGreen,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        if (comprobanteFotoUri != null) {
                            val previewModel: Any = if (comprobanteFotoUri!!.startsWith("/")) {
                                File(comprobanteFotoUri!!)
                            } else {
                                comprobanteFotoUri!!
                            }
                            AsyncImage(
                                model = previewModel,
                                contentDescription = "Vista previa del comprobante",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }

                        if (paymentError != null) {
                            Text(
                                text = paymentError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Detalle final", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                        PriceLine("Cuidador", caregiver.nombre)
                        PriceLine("Servicio", selectedService)
                        PriceLine("Mascota", "$petName (${petType.label})")
                        PriceLine("Fecha y hora", "$selectedDate · $selectedTime")
                        HorizontalDivider(color = CuidoBorder)
                        PriceLine("Valor pagado a Cuido", CopFormatter.format(selectedBasePrice))
                        PriceLine("Total (${paymentMethod.label} · ${channelMode.label})", CopFormatter.format(totalToPay), bold = true)
                    }
                }

                Button(
                    onClick = {
                        when {
                            !paymentSettings.isConfigured(paymentMethod) -> {
                                paymentError = "Este canal de pago aún está pendiente de configurar en Administración. Elige Nequi o Nu."
                            }
                            comprobanteReferencia.trim().length < 4 && comprobanteFotoUri == null -> {
                                paymentError = "Ingresa el número de referencia o adjunta la captura de tu comprobante."
                            }
                            else -> {
                                paymentError = null
                                onSubmit(
                                    selectedService,
                                    selectedBasePrice,
                                    petName.trim(),
                                    petType.label,
                                    petBreed.trim(),
                                    petAge.trim(),
                                    selectedDate,
                                    selectedTime,
                                    message.trim().ifBlank { "Solicitud enviada desde Cuido." },
                                    paymentMethod,
                                    channelMode,
                                    comprobanteReferencia.trim(),
                                    comprobanteFotoUri,
                                    certificadoSalud,
                                    contratoLeyKiara
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("confirm_protected_payment_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Confirmar pago y generar comprobante",
                        fontWeight = FontWeight.Bold
                    )
                }

                CuidoCleanFooter()
            }
        }
    }

    if (showDatePicker) {
        val startOfTodayMillis = remember {
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= startOfTodayMillis
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val fmt = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("es-CO"))
                            selectedDate = fmt.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Confirmar", color = CuidoCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun PriceLine(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodyMedium,
            color = if (bold) CuidoInk else CuidoInkMuted
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodyMedium,
            color = if (bold) CuidoCoral else CuidoInk
        )
    }
}
