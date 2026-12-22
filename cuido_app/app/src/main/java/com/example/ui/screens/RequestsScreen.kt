package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.BookingFlowStatus
import com.example.model.Caregiver
import com.example.model.CopFormatter
import com.example.model.Profile
import com.example.model.RequestStatus
import com.example.model.Review
import com.example.model.ServiceRequest
import com.example.model.UserRole
import com.example.ui.components.AvatarCircle
import com.example.ui.components.CuidoCleanFooter
import com.example.ui.components.CuidoLogo
import com.example.ui.components.FlowStatusPill
import com.example.ui.components.PaymentReceiptDialog
import com.example.ui.components.StatusPill
import com.example.ui.theme.CuidoAmber
import com.example.ui.theme.CuidoBorder
import com.example.ui.theme.CuidoCoral
import com.example.ui.theme.CuidoCoralSoft
import com.example.ui.theme.CuidoCream
import com.example.ui.theme.CuidoDanger
import com.example.ui.theme.CuidoInk
import com.example.ui.theme.CuidoInkMuted
import com.example.ui.theme.CuidoTrustGreen
import com.example.ui.theme.CuidoTrustGreenSoft
import com.example.ui.theme.CuidoWhite

@Composable
fun RequestsScreen(
    currentUser: Profile?,
    requests: List<ServiceRequest>,
    reviews: List<Review>,
    caregivers: List<Caregiver> = emptyList(),
    onUpdateStatus: (requestId: String, status: RequestStatus) -> Unit,
    onCaregiverFinishService: (requestId: String) -> Unit = {},
    onClientConfirmDone: (requestId: String) -> Unit = {},
    onOpenChat: (ServiceRequest) -> Unit,
    onSubmitReview: (requestId: String, caregiverId: String, stars: Int, comment: String) -> Unit,
    onGoToAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCaregiver = currentUser?.rol == UserRole.CUIDADOR
    var reviewTarget by remember { mutableStateOf<ServiceRequest?>(null) }
    var receiptTarget by remember { mutableStateOf<ServiceRequest?>(null) }

    val visibleRequests = remember(currentUser, requests) {
        when (currentUser?.rol) {
            UserRole.CUIDADOR -> {
                requests.filter {
                    it.cuidadorNombre.equals(currentUser.nombre, ignoreCase = true) ||
                        it.cuidadorId == currentUser.id
                }
            }
            UserRole.CLIENTE -> {
                requests.filter { it.clienteId == currentUser.id }
            }
            UserRole.TIENDA -> emptyList()
            UserRole.ADMIN -> requests
            null -> emptyList()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CuidoCream),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CuidoLogo(fontSizeSp = 24)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Solicitudes",
                    style = MaterialTheme.typography.displaySmall,
                    color = CuidoInk
                )
                Text(
                    text = if (isCaregiver) {
                        "Gestiona tus citas, revisa los comprobantes y chatea dentro de Cuido."
                    } else {
                        "Sigue tus citas, consulta tu comprobante y chatea dentro de Cuido."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = CuidoInkMuted
                )

                if (currentUser == null) {
                    Surface(
                        onClick = onGoToAccount,
                        shape = RoundedCornerShape(16.dp),
                        color = CuidoCoralSoft,
                        border = BorderStroke(1.dp, CuidoCoral.copy(alpha = 0.25f)),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Inicia sesión o crea tu cuenta en Mi cuenta para ver tus solicitudes",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = CuidoCoral,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Ir",
                                style = MaterialTheme.typography.labelLarge,
                                color = CuidoCoral
                            )
                        }
                    }
                }
            }
        }

        if (visibleRequests.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = CuidoCoralSoft,
                            shape = CircleShape,
                            modifier = Modifier.size(60.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.EventNote,
                                    contentDescription = null,
                                    tint = CuidoCoral,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Text(
                            text = "Aún no tienes solicitudes",
                            style = MaterialTheme.typography.titleMedium,
                            color = CuidoInk
                        )
                        Text(
                            text = "Explora cuidadores en Medellín y el Valle de Aburrá para enviar tu primera solicitud.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CuidoInkMuted
                        )
                    }
                }
            }
        } else {
            items(visibleRequests, key = { it.id }) { req ->
                val alreadyReviewed = reviews.any { it.solicitudId == req.id }
                val caregiver = caregivers.find { it.id == req.cuidadorId }
                RequestItemCard(
                    request = req,
                    caregiver = caregiver,
                    isCaregiverView = isCaregiver,
                    alreadyReviewed = alreadyReviewed,
                    onOpenChat = { onOpenChat(req) },
                    onViewReceipt = { receiptTarget = req },
                    onAccept = { onUpdateStatus(req.id, RequestStatus.ACEPTADA) },
                    onReject = { onUpdateStatus(req.id, RequestStatus.RECHAZADA) },
                    onComplete = { onCaregiverFinishService(req.id) },
                    onClientConfirmDone = { onClientConfirmDone(req.id) },
                    onReviewClick = { reviewTarget = req }
                )
            }
        }

        item {
            CuidoCleanFooter()
        }
    }

    receiptTarget?.let { req ->
        PaymentReceiptDialog(
            request = req,
            isCaregiverView = isCaregiver,
            onDismiss = { receiptTarget = null }
        )
    }

    reviewTarget?.let { req ->
        LeaveReviewDialog(
            caregiverName = req.cuidadorNombre,
            serviceName = req.servicio,
            onDismiss = { reviewTarget = null },
            onSubmit = { stars, comment ->
                onSubmitReview(req.id, req.cuidadorId, stars, comment)
                reviewTarget = null
            }
        )
    }
}

@Composable
fun RequestItemCard(
    request: ServiceRequest,
    caregiver: Caregiver? = null,
    isCaregiverView: Boolean,
    alreadyReviewed: Boolean,
    onOpenChat: () -> Unit,
    onViewReceipt: () -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onComplete: () -> Unit,
    onClientConfirmDone: () -> Unit = {},
    onReviewClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("request_card_${request.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
        border = BorderStroke(1.dp, CuidoBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isCaregiverView) {
                        AvatarCircle(
                            localUri = caregiver?.fotoLocalUri,
                            fallbackRes = caregiver?.fotoPrincipalRes,
                            nameForInitial = request.cuidadorNombre,
                            size = 44.dp,
                            contentDescription = "Foto de ${request.cuidadorNombre}"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = request.servicio,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CuidoInk
                        )
                        Text(
                            text = if (isCaregiverView) {
                                "Cliente: ${request.clienteNombre}"
                            } else {
                                "Cuidador: ${request.cuidadorNombre} · ${request.cuidadorZona}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = CuidoInkMuted
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                FlowStatusPill(flow = request.flujoEstado)
            }

            Surface(
                color = CuidoCream,
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Pets, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(16.dp))
                        Text(
                            text = request.mascotaResumen,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = CuidoInk
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(16.dp))
                        Text(
                            text = "${request.fecha} · ${request.hora}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInk
                        )
                    }
                    if (request.mensaje.isNotBlank()) {
                        Text(
                            text = "\"${request.mensaje}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInkMuted
                        )
                    }
                }
            }

            // Protected Payment Info
            Surface(
                color = CuidoTrustGreenSoft,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(15.dp))
                        Text(
                            text = if (request.pagoProtegidoLiberado) {
                                "${request.metodoPago.label} · #${request.comprobanteCodigo}"
                            } else {
                                "${request.metodoPago.label} protegido · #${request.comprobanteCodigo}"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = CuidoTrustGreen
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isCaregiverView) {
                            "Recibes ${CopFormatter.format(request.netoCuidadorCop)}"
                        } else {
                            CopFormatter.format(request.totalPagadoCop)
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = CuidoTrustGreen,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            HorizontalDivider(color = CuidoBorder)

            // Row 1: In-app Chat + In-app Payment Receipt
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenChat,
                    modifier = Modifier
                        .height(48.dp)
                        .weight(1f)
                        .testTag("req_chat_${request.id}"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CuidoTrustGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CuidoTrustGreen)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Chat Cuido", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                }

                OutlinedButton(
                    onClick = onViewReceipt,
                    modifier = Modifier
                        .height(48.dp)
                        .weight(1f)
                        .testTag("req_receipt_${request.id}"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CuidoCoral),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CuidoCoral)
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Comprobante", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                }
            }

            // Row 2: Doble confirmación estilo Airbnb + estado de pago (12% Cuido / 88% cuidador)
            Surface(
                color = CuidoCream,
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Cuidador: ${request.caregiverFinishedAt ?: "Pendiente marcar «Servicio terminado»"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (request.caregiverFinishedAt != null) CuidoTrustGreen else CuidoInkMuted
                    )
                    Text(
                        text = "Cliente: ${request.clientConfirmedAt ?: "Pendiente confirmar «Ya el servicio fue hecho»"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (request.clientConfirmedAt != null) CuidoTrustGreen else CuidoInkMuted
                    )
                }
            }

            if (isCaregiverView) {
                when {
                    request.estado == RequestStatus.PENDIENTE -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onReject,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("req_reject_${request.id}"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CuidoDanger),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CuidoDanger)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Rechazar", modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Rechazar", maxLines = 1, softWrap = false)
                            }
                            Button(
                                onClick = onAccept,
                                modifier = Modifier
                                    .height(48.dp)
                                    .weight(1f)
                                    .testTag("req_accept_${request.id}"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen)
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Confirmar cita", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                    request.caregiverFinishedAt == null &&
                        request.estado != RequestStatus.RECHAZADA &&
                        request.estado != RequestStatus.CANCELADA -> {
                        Button(
                            onClick = onComplete,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("req_complete_${request.id}"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral)
                        ) {
                            Text("Servicio terminado", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                if (request.clientConfirmedAt == null &&
                    request.estado != RequestStatus.RECHAZADA &&
                    request.estado != RequestStatus.CANCELADA &&
                    (request.caregiverFinishedAt != null || request.estado == RequestStatus.COMPLETADA)
                ) {
                    Button(
                        onClick = onClientConfirmDone,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("req_client_confirm_${request.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CuidoTrustGreen)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ya el servicio fue hecho", fontWeight = FontWeight.Bold)
                    }
                }
                if (request.isCompletedForReview && !alreadyReviewed) {
                    Button(
                        onClick = onReviewClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("req_review_${request.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Dejar reseña", fontWeight = FontWeight.Bold)
                    }
                } else if (request.isCompletedForReview && alreadyReviewed) {
                    Surface(
                        color = CuidoCream,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Reseña enviada",
                                style = MaterialTheme.typography.labelLarge,
                                color = CuidoTrustGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaveReviewDialog(
    caregiverName: String,
    serviceName: String,
    onDismiss: () -> Unit,
    onSubmit: (stars: Int, comment: String) -> Unit
) {
    var stars by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CuidoWhite,
        title = {
            Text(
                text = "Califica a $caregiverName",
                style = MaterialTheme.typography.titleLarge,
                color = CuidoInk
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Servicio completado: $serviceName",
                    style = MaterialTheme.typography.bodySmall,
                    color = CuidoInkMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    (1..5).forEach { value ->
                        IconButton(
                            onClick = { stars = value },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("review_star_$value")
                        ) {
                            Icon(
                                imageVector = if (value <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = "$value estrellas",
                                tint = CuidoAmber,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Tu experiencia") },
                    placeholder = { Text("Cuéntale a otros dueños cómo cuidó a tu mascota...") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_comment_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CuidoCoral,
                        unfocusedBorderColor = CuidoBorder
                    )
                )
            }
        },
        confirmButton = {
            Button(
                enabled = comment.trim().length >= 4,
                onClick = { onSubmit(stars, comment) },
                colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("review_submit_button")
            ) {
                Text("Publicar reseña")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = CuidoInkMuted)
            }
        }
    )
}
