package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CommunityPost
import com.example.model.CommunityTopic
import com.example.model.Pet
import com.example.model.Profile
import com.example.model.UserRole
import com.example.model.VALLE_DE_ABURRA_ZONES
import com.example.ui.components.AvatarCircle
import com.example.ui.components.CaregiverPhoto
import com.example.ui.components.CuidoAuthRequiredBottomSheet
import com.example.ui.components.CuidoBrandEmblem
import com.example.ui.components.CuidoCleanFooter
import com.example.ui.components.CuidoLogo
import com.example.ui.theme.CuidoAmber
import com.example.ui.theme.CuidoAmberSoft
import com.example.ui.theme.CuidoBorder
import com.example.ui.theme.CuidoBrandTeal
import com.example.ui.theme.CuidoCoral
import com.example.ui.theme.CuidoCoralSoft
import com.example.ui.theme.CuidoCream
import com.example.ui.theme.CuidoInk
import com.example.ui.theme.CuidoInkMuted
import com.example.ui.theme.CuidoSurfaceSubtle
import com.example.ui.theme.CuidoTrustGreen
import com.example.ui.theme.CuidoTrustGreenSoft
import com.example.ui.theme.CuidoWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    posts: List<CommunityPost>,
    selectedTopic: CommunityTopic,
    currentUser: Profile?,
    currentPet: Pet?,
    isComposing: Boolean,
    croppedPhotoPath: String?,
    onSelectTopic: (CommunityTopic) -> Unit,
    onSetComposing: (Boolean) -> Unit,
    onOpenPhotoCropper: (Uri) -> Unit,
    onCreatePost: (
        topic: CommunityTopic,
        petName: String,
        zone: String,
        caption: String,
        photoLocalUri: String?
    ) -> Unit,
    onToggleLike: (String) -> Unit,
    onAddComment: (postId: String, text: String) -> Unit,
    onReportPost: (postId: String, reason: String) -> Unit,
    onOpenCaregiverProfile: (String) -> Unit,
    onRequireAuthLogin: () -> Unit = {},
    onRequireAuthRegister: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeCommentsPostId by remember { mutableStateOf<String?>(null) }
    var reportingPostId by remember { mutableStateOf<String?>(null) }
    var composerSuggestedTopic by remember { mutableStateOf<CommunityTopic?>(null) }
    var showAuthSheet by remember { mutableStateOf(false) }
    val activeCommentsPost = posts.find { it.id == activeCommentsPostId }

    fun openComposer(topic: CommunityTopic? = null) {
        if (currentUser == null) {
            showAuthSheet = true
            return
        }
        composerSuggestedTopic = topic
        onSetComposing(true)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CuidoCream),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Quick Composer + Topic Filter Pills
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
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
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pets,
                                contentDescription = null,
                                tint = CuidoTrustGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Valle de Aburrá",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = CuidoTrustGreen,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Comunidad",
                            style = MaterialTheme.typography.displaySmall,
                            color = CuidoInk
                        )
                        Text(
                            text = "Mascotas, paseos y momentos reales en Medellín",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CuidoInkMuted
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Button(
                        onClick = { openComposer() },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("community_new_post_button")
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Publicar",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Quick share prompt card
                CommunityQuickComposerBanner(
                    currentUser = currentUser,
                    currentPet = currentPet,
                    onOpenComposer = { topic -> openComposer(topic) }
                )

                // Topic filter row with icons
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(CommunityTopic.entries) { topic ->
                        val selected = selectedTopic == topic
                        val chipBg by animateColorAsState(
                            targetValue = if (selected) CuidoBrandTeal else CuidoWhite,
                            label = "topicChipBg"
                        )
                        val chipFg by animateColorAsState(
                            targetValue = if (selected) CuidoWhite else CuidoInk,
                            label = "topicChipFg"
                        )
                        Surface(
                            onClick = { onSelectTopic(topic) },
                            shape = RoundedCornerShape(50),
                            color = chipBg,
                            border = BorderStroke(1.dp, if (selected) CuidoBrandTeal else CuidoBorder),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("community_topic_${topic.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = topicIcon(topic),
                                    contentDescription = null,
                                    tint = if (selected) CuidoWhite else CuidoCoral,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = topic.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = chipFg,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        if (posts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CuidoWhite),
                    border = BorderStroke(1.dp, CuidoBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = CuidoCoralSoft,
                            shape = CircleShape,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.Forum,
                                    contentDescription = null,
                                    tint = CuidoCoral,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Text(
                            text = "Aún no hay publicaciones aquí",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CuidoInk,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Sé el primero en compartir un paseo, una foto de tu mascota o una recomendación para la comunidad.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CuidoInkMuted,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = {
                                openComposer(
                                    selectedTopic.takeIf { it != CommunityTopic.TODOS }
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Crear publicación", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        } else {
            items(posts, key = { it.id }) { post ->
                CommunityPostCard(
                    post = post,
                    onLike = {
                        if (currentUser == null) showAuthSheet = true else onToggleLike(post.id)
                    },
                    onOpenComments = {
                        if (currentUser == null) showAuthSheet = true else activeCommentsPostId = post.id
                    },
                    onReport = {
                        if (currentUser == null) showAuthSheet = true else reportingPostId = post.id
                    },
                    onOpenCaregiverProfile = post.caregiverId?.let { cgId ->
                        { onOpenCaregiverProfile(cgId) }
                    },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        item {
            CuidoCleanFooter()
        }
    }

    if (isComposing) {
        CreateCommunityPostSheet(
            currentUser = currentUser,
            currentPet = currentPet,
            initialTopic = composerSuggestedTopic,
            croppedPhotoPath = croppedPhotoPath,
            onDismiss = {
                composerSuggestedTopic = null
                onSetComposing(false)
            },
            onOpenPhotoCropper = onOpenPhotoCropper,
            onPublish = { topic, petName, zone, caption, photoLocalUri ->
                composerSuggestedTopic = null
                onCreatePost(topic, petName, zone, caption, photoLocalUri)
            }
        )
    }

    if (activeCommentsPost != null) {
        CommentsSheet(
            post = activeCommentsPost,
            onDismiss = { activeCommentsPostId = null },
            onAddComment = { text -> onAddComment(activeCommentsPost.id, text) }
        )
    }

    if (reportingPostId != null) {
        val targetId = reportingPostId!!
        val reasons = listOf(
            "Contenido inapropiado o maltrato",
            "Spam o publicidad no autorizada",
            "Información falsa o suplantación"
        )
        AlertDialog(
            onDismissRequest = { reportingPostId = null },
            containerColor = CuidoWhite,
            title = { Text("Reportar publicación", style = MaterialTheme.typography.titleLarge, color = CuidoInk) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Selecciona el motivo del reporte. La publicación se ocultará de inmediato de tu muro.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CuidoInkMuted
                    )
                    reasons.forEach { reason ->
                        OutlinedButton(
                            onClick = {
                                onReportPost(targetId, reason)
                                reportingPostId = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CuidoBorder)
                        ) {
                            Text(reason, color = CuidoInk)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { reportingPostId = null }) { Text("Cancelar", color = CuidoInk) }
            }
        )
    }

    if (showAuthSheet) {
        CuidoAuthRequiredBottomSheet(
            title = "Inicia sesión para participar",
            message = "La Comunidad Cuido es un espacio seguro para clientes, cuidadores y tiendas con cuenta verificada.",
            onRegisterClient = onRequireAuthRegister,
            onSignIn = onRequireAuthLogin,
            onDismiss = { showAuthSheet = false }
        )
    }
}

@Composable
private fun CommunityQuickComposerBanner(
    currentUser: Profile?,
    currentPet: Pet?,
    onOpenComposer: (CommunityTopic?) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CuidoWhite,
        border = BorderStroke(1.dp, CuidoBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            CuidoWhite,
                            CuidoCoralSoft.copy(alpha = 0.45f)
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CuidoCream)
                    .clickable { onOpenComposer(null) }
                    .defaultMinSize(minHeight = 48.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (currentUser != null) {
                    AvatarCircle(
                        localUri = currentUser.fotoUrl,
                        fallbackRes = currentUser.avatarRes,
                        size = 36.dp,
                        contentDescription = "Tu foto de perfil",
                        borderWidth = 1.5.dp,
                        borderColor = CuidoCoral
                    )
                } else {
                    CuidoBrandEmblem(size = 36.dp)
                }
                Text(
                    text = if (currentPet != null) {
                        "¿Cómo va el día con ${currentPet.nombre}?"
                    } else {
                        "Comparte un paseo, foto o consejo..."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = CuidoInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { onOpenComposer(CommunityTopic.MOMENTOS_CUIDADO) },
                    shape = RoundedCornerShape(12.dp),
                    color = CuidoCoralSoft,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            tint = CuidoCoral,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Subir momento",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CuidoCoral,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Surface(
                    onClick = { onOpenComposer(CommunityTopic.RECOMENDACIONES) },
                    shape = RoundedCornerShape(12.dp),
                    color = CuidoTrustGreenSoft,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = CuidoTrustGreen,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Dar consejo",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CuidoTrustGreen,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CommunityPostCard(
    post: CommunityPost,
    onLike: () -> Unit,
    onOpenComments: () -> Unit,
    onReport: () -> Unit,
    onOpenCaregiverProfile: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val isCaregiver = post.authorRole == UserRole.CUIDADOR
    val isStore = post.authorRole == UserRole.TIENDA
    val roleBg = when (post.authorRole) {
        UserRole.CUIDADOR -> CuidoCoralSoft
        UserRole.TIENDA -> CuidoAmberSoft
        else -> CuidoTrustGreenSoft
    }
    val roleFg = when (post.authorRole) {
        UserRole.CUIDADOR -> CuidoCoral
        UserRole.TIENDA -> Color(0xFF8C5B00)
        else -> CuidoTrustGreen
    }
    val roleIcon = when (post.authorRole) {
        UserRole.CUIDADOR -> Icons.Rounded.VolunteerActivism
        UserRole.TIENDA -> Icons.Rounded.Storefront
        else -> Icons.Rounded.Pets
    }

    val likeScale by animateFloatAsState(
        targetValue = if (post.likedByMe) 1.15f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "likeHeartScale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("community_post_${post.id}"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = CuidoWhite),
        border = BorderStroke(1.dp, CuidoBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // 1. Clean 2-line Author Header (Avatar + Name/Location + Report Button)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 14.dp, end = 6.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarCircle(
                    localUri = post.authorAvatarUri,
                    fallbackRes = post.authorAvatarRes,
                    size = 46.dp,
                    contentDescription = "Foto de ${post.authorName}",
                    borderWidth = 2.dp,
                    borderColor = roleFg
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CuidoInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isCaregiver || isStore) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Perfil verificado",
                                tint = if (isCaregiver) CuidoTrustGreen else CuidoAmber,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = CuidoInkMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${post.zone} · ${post.createdAt}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CuidoInkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onReport,
                    modifier = Modifier.testTag("community_report_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = "Reportar publicación",
                        tint = CuidoInkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 2. Full-width horizontal badges strip (Role + Topic + Example) — impossible to squeeze vertically
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = roleBg,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.CenterVertically)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = roleIcon,
                            contentDescription = null,
                            tint = roleFg,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = post.authorRole.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = roleFg,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Surface(
                    color = CuidoSurfaceSubtle,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.CenterVertically)
                ) {
                    Text(
                        text = post.topic.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = CuidoInk,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                if (post.isExample) {
                    Surface(
                        color = CuidoCream,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, CuidoBorder),
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Text(
                            text = "Ejemplo",
                            style = MaterialTheme.typography.labelSmall,
                            color = CuidoInkMuted,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // 3. Framed Photo with soft gradient scrim & pet badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .height(235.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                CaregiverPhoto(
                    localUri = post.photoLocalUri,
                    fallbackRes = post.fallbackRes,
                    contentDescription = "Foto de ${post.petName}",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(76.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.52f))
                            )
                        )
                )
                if (post.petName.isNotBlank()) {
                    Surface(
                        color = CuidoWhite.copy(alpha = 0.95f),
                        shape = RoundedCornerShape(50),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Pets,
                                contentDescription = null,
                                tint = CuidoCoral,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = post.petName,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CuidoInk,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // 4. Caption, latest comment preview & tactile action bar
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = post.caption,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CuidoInk
                )

                val latestComment = post.comments.lastOrNull()
                if (latestComment != null) {
                    Surface(
                        onClick = onOpenComments,
                        color = CuidoCream,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CuidoBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = CuidoInk)) {
                                        append("${latestComment.authorName}: ")
                                    }
                                    withStyle(SpanStyle(color = CuidoInkMuted)) {
                                        append(latestComment.text)
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (post.comments.size > 1) {
                                Text(
                                    text = "Ver los ${post.comments.size} comentarios",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = CuidoTrustGreen
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = CuidoBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onLike,
                            shape = RoundedCornerShape(50),
                            color = if (post.likedByMe) CuidoCoralSoft else CuidoCream,
                            border = BorderStroke(
                                1.dp,
                                if (post.likedByMe) CuidoCoral.copy(alpha = 0.45f) else CuidoBorder
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("community_like_${post.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (post.likedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Me gusta",
                                    tint = if (post.likedByMe) CuidoCoral else CuidoInkMuted,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .scale(likeScale)
                                )
                                Text(
                                    text = post.likesCount.toString(),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (post.likedByMe) CuidoCoral else CuidoInk,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenComments,
                            shape = RoundedCornerShape(50),
                            color = CuidoCream,
                            border = BorderStroke(1.dp, CuidoBorder),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("community_comment_${post.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = "Comentarios",
                                    tint = CuidoInkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = post.comments.size.toString(),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = CuidoInk,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    if (onOpenCaregiverProfile != null) {
                        OutlinedButton(
                            onClick = onOpenCaregiverProfile,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, CuidoCoral),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                text = "Ver perfil",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = CuidoCoral,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun topicIcon(topic: CommunityTopic): ImageVector = when (topic) {
    CommunityTopic.TODOS -> Icons.Rounded.GridView
    CommunityTopic.MOMENTOS_CUIDADO -> Icons.Rounded.VolunteerActivism
    CommunityTopic.MASCOTAS -> Icons.Rounded.Pets
    CommunityTopic.RECOMENDACIONES -> Icons.Rounded.Lightbulb
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CreateCommunityPostSheet(
    currentUser: Profile?,
    currentPet: Pet?,
    initialTopic: CommunityTopic?,
    croppedPhotoPath: String?,
    onDismiss: () -> Unit,
    onOpenPhotoCropper: (Uri) -> Unit,
    onPublish: (
        topic: CommunityTopic,
        petName: String,
        zone: String,
        caption: String,
        photoLocalUri: String?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var topic by rememberSaveable(initialTopic) {
        mutableStateOf(
            initialTopic ?: if (currentUser?.rol == UserRole.CUIDADOR) {
                CommunityTopic.MOMENTOS_CUIDADO
            } else {
                CommunityTopic.MASCOTAS
            }
        )
    }
    var petName by rememberSaveable { mutableStateOf(currentPet?.nombre ?: "") }
    var zone by rememberSaveable { mutableStateOf("Laureles") }
    var caption by rememberSaveable { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onOpenPhotoCropper(uri)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CuidoWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Compartir en Comunidad",
                    style = MaterialTheme.typography.headlineSmall,
                    color = CuidoInk,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = CuidoInk)
                }
            }

            // Photo preview + picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(CuidoCoralSoft),
                    contentAlignment = Alignment.Center
                ) {
                    if (croppedPhotoPath != null) {
                        CaregiverPhoto(
                            localUri = croppedPhotoPath,
                            fallbackRes = R.drawable.img_slide_paseo,
                            contentDescription = "Foto seleccionada",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Rounded.Pets, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(34.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (croppedPhotoPath == null) "Agrega una foto (opcional)" else "Foto recortada 1:1 lista",
                        style = MaterialTheme.typography.titleSmall,
                        color = CuidoInk
                    )
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CuidoCoral),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("community_pick_photo_button")
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = CuidoCoral, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (croppedPhotoPath == null) "Subir y recortar" else "Cambiar foto",
                            color = CuidoCoral,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tema de la publicación", style = MaterialTheme.typography.labelLarge, color = CuidoInk)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CommunityTopic.entries.filter { it != CommunityTopic.TODOS }.forEach { t ->
                        FilterChip(
                            selected = topic == t,
                            onClick = { topic = t },
                            label = { Text(t.label, maxLines = 1, softWrap = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CuidoCoralSoft,
                                selectedLabelColor = CuidoCoral
                            )
                        )
                    }
                }
            }

            OutlinedTextField(
                value = petName,
                onValueChange = { petName = it },
                label = { Text("Nombre de la mascota") },
                placeholder = { Text("Ej. Bruno, Milo y Luna") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("community_pet_name_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CuidoCoral, unfocusedBorderColor = CuidoBorder)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Zona", style = MaterialTheme.typography.labelLarge, color = CuidoInk)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VALLE_DE_ABURRA_ZONES.filter { it != "Todas" }.forEach { z ->
                        FilterChip(
                            selected = zone == z,
                            onClick = { zone = z },
                            label = { Text(z, maxLines = 1, softWrap = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CuidoTrustGreenSoft,
                                selectedLabelColor = CuidoTrustGreen
                            )
                        )
                    }
                }
            }

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("¿Cómo les fue o qué recomiendas?") },
                placeholder = { Text("Cuenta una historia del paseo, cómo se adaptó la mascota o un consejo útil...") },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("community_caption_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CuidoCoral, unfocusedBorderColor = CuidoBorder)
            )

            if (errorMsg != null) {
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    if (caption.trim().length < 6) {
                        errorMsg = "Escribe un mensaje corto antes de publicar."
                    } else {
                        errorMsg = null
                        onPublish(topic, petName, zone, caption, croppedPhotoPath)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(bottom = 8.dp)
                    .testTag("community_publish_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CuidoCoral)
            ) {
                Text("Publicar en Comunidad", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentsSheet(
    post: CommunityPost,
    onDismiss: () -> Unit,
    onAddComment: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var commentText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CuidoWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Comentarios (${post.comments.size})",
                style = MaterialTheme.typography.titleLarge,
                color = CuidoInk
            )

            if (post.comments.isEmpty()) {
                Text(
                    text = "Sé el primero en comentar sobre ${post.petName}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CuidoInkMuted
                )
            } else {
                post.comments.forEach { comment ->
                    Surface(
                        color = CuidoCream,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${comment.authorName} · ${comment.authorRole.label}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CuidoInk,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = comment.createdAt,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CuidoInkMuted,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Text(comment.text, style = MaterialTheme.typography.bodyMedium, color = CuidoInk)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("Escribe un comentario amable...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CuidoCoral, unfocusedBorderColor = CuidoBorder)
                )
                IconButton(
                    onClick = {
                        if (commentText.isNotBlank()) {
                            onAddComment(commentText)
                            commentText = ""
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CuidoCoral)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar comentario", tint = CuidoWhite)
                }
            }
        }
    }
}
