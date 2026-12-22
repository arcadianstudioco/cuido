package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AlliedStore
import com.example.model.Caregiver
import com.example.model.ChatMessage
import com.example.model.Profile
import com.example.model.ServiceRequest
import com.example.model.UserRole
import com.example.model.buildChatThreadKey
import com.example.model.buildStoreChatThreadKey
import com.example.ui.components.AvatarCircle
import com.example.ui.components.CuidoBrandEmblem
import com.example.ui.components.CuidoCleanFooter
import com.example.ui.components.CuidoLogo
import com.example.ui.theme.CuidoBorder
import com.example.ui.theme.CuidoCoral
import com.example.ui.theme.CuidoCoralSoft
import com.example.ui.theme.CuidoCream
import com.example.ui.theme.CuidoInk
import com.example.ui.theme.CuidoInkMuted
import com.example.ui.theme.CuidoSurfaceSubtle
import com.example.ui.theme.CuidoTrustGreen
import com.example.ui.theme.CuidoTrustGreenSoft
import com.example.ui.theme.CuidoWhite
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults

@Composable
fun ChatInboxScreen(
    currentUser: Profile?,
    caregivers: List<Caregiver>,
    stores: List<AlliedStore>,
    requests: List<ServiceRequest>,
    chatMessages: List<ChatMessage>,
    onOpenCaregiverChat: (caregiverId: String, requestId: String) -> Unit,
    onOpenStoreChat: (storeId: String, clientId: String) -> Unit,
    onGoToExplore: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (currentUser == null) {
        Box(
            modifier = modifier.fillMaxSize().background(CuidoCream).padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Inicia sesión para usar Chat Cuido.", color = CuidoInkMuted)
        }
        return
    }

    val isCaregiverViewer = currentUser.rol == UserRole.CUIDADOR
    val unlockedCaregiverThreads = remember(currentUser, caregivers, requests, chatMessages) {
        if (isCaregiverViewer) {
            val myCg = caregivers.find { it.profileId == currentUser.id }
            val activeReqs = requests.filter {
                (it.cuidadorId == myCg?.id || it.cuidadorNombre.equals(currentUser.nombre, true)) &&
                    it.estado != com.example.model.RequestStatus.RECHAZADA &&
                    it.estado != com.example.model.RequestStatus.CANCELADA
            }
            activeReqs.mapNotNull { req ->
                val cgId = myCg?.id ?: req.cuidadorId
                val key = buildChatThreadKey(req.clienteId, cgId)
                val lastMsg = chatMessages.lastOrNull { it.threadKey == key }
                Triple(req, cgId, lastMsg)
            }
        } else {
            val activeReqs = requests.filter {
                it.clienteId == currentUser.id &&
                    it.estado != com.example.model.RequestStatus.RECHAZADA &&
                    it.estado != com.example.model.RequestStatus.CANCELADA
            }
            activeReqs.distinctBy { it.cuidadorId }.map { req ->
                val key = buildChatThreadKey(currentUser.id, req.cuidadorId)
                val lastMsg = chatMessages.lastOrNull { it.threadKey == key }
                Triple(req, req.cuidadorId, lastMsg)
            }
        }
    }

    val storeThreads = remember(currentUser, stores, chatMessages) {
        if (currentUser.rol == UserRole.TIENDA) {
            val myStore = stores.find { it.ownerId == currentUser.id }
            if (myStore == null) emptyList()
            else chatMessages
                .filter { it.threadKey.startsWith("store__") && it.threadKey.endsWith("__${myStore.id}") }
                .groupBy { it.threadKey }
                .entries
                .map { (key, msgs) ->
                    val clientId = key.split("__").getOrNull(1) ?: currentUser.id
                    val clientName = msgs.firstOrNull { it.senderId == clientId }?.senderName ?: "Cliente Cuido"
                    Triple(myStore, clientId, clientName to msgs.lastOrNull())
                }
        } else {
            chatMessages
                .filter { it.threadKey.startsWith("store__${currentUser.id}__") }
                .groupBy { it.threadKey }
                .entries
                .mapNotNull { (key, msgs) ->
                    val stId = key.substringAfterLast("__")
                    val st = stores.find { it.id == stId } ?: return@mapNotNull null
                    Triple(st, currentUser.id, st.nombre to msgs.lastOrNull())
                }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(CuidoCream),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CuidoLogo(fontSizeSp = 24)
                Text("Chat Cuido", style = MaterialTheme.typography.displaySmall, color = CuidoInk)
                Text(
                    text = "Conversaciones seguras dentro de Cuido. Tu historial con cuidadores y tiendas aparece aquí.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CuidoInkMuted
                )
            }
        }

        if (unlockedCaregiverThreads.isEmpty() && storeThreads.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = CuidoTrustGreen, modifier = Modifier.size(34.dp))
                        Text("Aún no tienes conversaciones", style = MaterialTheme.typography.titleMedium, color = CuidoInk)
                        Text(
                            text = "El chat con cuidadores se desbloquea cuando envías una solicitud de cita desde su perfil.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInkMuted
                        )
                        androidx.compose.material3.Button(
                            onClick = onGoToExplore,
                            shape = RoundedCornerShape(14.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = CuidoCoral)
                        ) {
                            Text("Explorar cuidadores", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(unlockedCaregiverThreads, key = { it.first.id }) { (req, cgId, lastMsg) ->
                val cg = caregivers.find { it.id == cgId }
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenCaregiverChat(cgId, req.id) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AvatarCircle(
                            localUri = if (isCaregiverViewer) null else cg?.fotoLocalUri,
                            fallbackRes = if (isCaregiverViewer) null else cg?.avatarRes,
                            nameForInitial = if (isCaregiverViewer) req.clienteNombre else req.cuidadorNombre,
                            size = 48.dp,
                            contentDescription = req.cuidadorNombre
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isCaregiverViewer) req.clienteNombre else req.cuidadorNombre,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CuidoInk
                            )
                            Text(
                                text = lastMsg?.text ?: "${req.servicio} · ${req.fecha}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            items(storeThreads, key = { "${it.first.id}_${it.second}" }) { (store, clientId, info) ->
                val (title, lastMsg) = info
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenStoreChat(store.id, clientId) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(color = CuidoCoralSoft, shape = CircleShape, modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = CuidoCoral)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CuidoInk)
                            Text(
                                text = lastMsg?.text ?: "Conversación con tienda",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            CuidoCleanFooter()
        }
    }
}

@Composable
fun InAppChatScreen(
    peerName: String,
    peerSubtitle: String,
    @DrawableRes peerAvatarRes: Int,
    peerAvatarUri: String?,
    currentUserId: String,
    isCaregiverViewer: Boolean,
    messages: List<ChatMessage>,
    antiBypassWarning: String? = null,
    initialDraft: String? = null,
    onConsumeDraft: () -> Unit = {},
    onBack: () -> Unit,
    onSendMessage: (String) -> Boolean,
    onRequestService: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)

    val listState = rememberLazyListState()
    var messageInput by remember { mutableStateOf(initialDraft.orEmpty()) }

    LaunchedEffect(initialDraft) {
        if (!initialDraft.isNullOrBlank()) {
            messageInput = initialDraft
            onConsumeDraft()
        }
    }

    val quickReplies = remember(isCaregiverViewer) {
        if (isCaregiverViewer) {
            listOf(
                "¡Hola! Sí tengo disponibilidad",
                "Cuéntame sobre tu mascota",
                "Acepto Nequi QR, Nu y Bancolombia en Cuido"
            )
        } else {
            listOf(
                "¿Tienes disponibilidad esta semana?",
                "¿Cómo manejas las salidas y reportes?",
                "¿Puedo reservar por Nequi QR, Nu o Bancolombia?"
            )
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        containerColor = Color(0xFFF3ECE2),
        topBar = {
            Column {
                // Encabezado Chat Cuido
                Surface(
                    color = CuidoTrustGreen,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Volver",
                                tint = CuidoWhite
                            )
                        }

                        AvatarCircle(
                            localUri = peerAvatarUri,
                            fallbackRes = peerAvatarRes,
                            size = 44.dp,
                            contentDescription = "Foto de $peerName",
                            borderWidth = 1.5.dp,
                            borderColor = CuidoWhite.copy(alpha = 0.85f)
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = peerName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CuidoWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = peerSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = CuidoWhite.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CuidoWhite.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, CuidoWhite.copy(alpha = 0.35f)),
                            modifier = Modifier.testTag("chat_internal_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CuidoBrandEmblem(size = 18.dp)
                                Text(
                                    text = "Chat Cuido",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CuidoWhite,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                // In-app communication protection status banner
                Surface(
                    color = CuidoTrustGreenSoft,
                    border = BorderStroke(1.dp, CuidoTrustGreen.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = CuidoTrustGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Chat protegido dentro de Cuido · Toda la coordinación y pagos se realizan aquí.",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = CuidoTrustGreen,
                            modifier = Modifier.weight(1f)
                        )
                        if (!isCaregiverViewer && onRequestService != null) {
                            TextButton(
                                onClick = onRequestService,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text(
                                    text = "Reservar",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CuidoCoral
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF3ECE2))
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                if (!antiBypassWarning.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFFFDECEC),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF9B1C1C).copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("chat_anti_bypass_warning")
                    ) {
                        Text(
                            text = antiBypassWarning,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF9B1C1C),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickReplies) { reply ->
                        Surface(
                            onClick = { messageInput = reply },
                            shape = RoundedCornerShape(50),
                            color = CuidoWhite,
                            border = BorderStroke(1.dp, CuidoBorder)
                        ) {
                            Text(
                                text = reply,
                                style = MaterialTheme.typography.labelSmall,
                                color = CuidoInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        placeholder = { Text("Escribe un mensaje en Cuido...") },
                        maxLines = 4,
                        shape = RoundedCornerShape(26.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CuidoWhite,
                            unfocusedContainerColor = CuidoWhite,
                            focusedBorderColor = CuidoTrustGreen,
                            unfocusedBorderColor = CuidoBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input")
                    )

                    IconButton(
                        onClick = {
                            if (onSendMessage(messageInput)) {
                                messageInput = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CuidoTrustGreen)
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Enviar mensaje",
                            tint = CuidoWhite
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        color = CuidoWhite.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, CuidoBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = CuidoTrustGreen,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Inicia tu conversación con $peerName",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CuidoInk
                            )
                            Text(
                                text = "Consulta horarios, cuidados especiales o tarifas desde aquí. Toda la coordinación y los pagos protegidos (Nequi QR, Nu y Bancolombia) permanecen dentro de Cuido.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CuidoInkMuted
                            )
                        }
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    if (msg.isSystemNotice) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = CuidoSurfaceSubtle,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CuidoBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = CuidoTrustGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CuidoInk
                                    )
                                }
                            }
                        }
                    } else {
                        val isMine = msg.senderId == currentUserId
                        ChatBubbleItem(
                            message = msg,
                            isMine = isMine
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    isMine: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isMine) Color(0xFFD9F3EA) else CuidoWhite,
            shape = if (isMine) {
                RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp)
            } else {
                RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp)
            },
            border = BorderStroke(
                1.dp,
                if (isMine) CuidoTrustGreen.copy(alpha = 0.18f) else CuidoBorder
            ),
            shadowElevation = 1.dp,
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CuidoInk
                )
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = message.timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = CuidoInkMuted
                    )
                    if (isMine) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = "Enviado",
                            tint = CuidoTrustGreen,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
