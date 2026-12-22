package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class OnboardingPageData(
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val badgeIcon: ImageVector,
    val badgeAccent: Color,
    val badgeSoftBg: Color,
    @DrawableRes val imageRes: Int,
    val imageDescription: String
)

private val onboardingPages = listOf(
    OnboardingPageData(
        title = "Tu mascota, en buenas manos",
        subtitle = "Paseos, guardería y alojamiento con cuidadores verificados en Medellín e Itagüí.",
        badgeText = "Cuidadores verificados",
        badgeIcon = Icons.Rounded.VerifiedUser,
        badgeAccent = CuidoTrustGreen,
        badgeSoftBg = CuidoTrustGreenSoft,
        imageRes = R.drawable.img_guarderia,
        imageDescription = "Dos perros felices jugando al aire libre en zona verde"
    ),
    OnboardingPageData(
        title = "Reserva fácil y segura",
        subtitle = "Elige cuidador cerca de ti, habla por Chat Cuido y paga dentro de la plataforma con comprobante.",
        badgeText = "Chat Cuido y pago protegido",
        badgeIcon = Icons.Rounded.Shield,
        badgeAccent = CuidoCoral,
        badgeSoftBg = CuidoCoralSoft,
        imageRes = R.drawable.img_slide_gato,
        imageDescription = "Cuidadora jugando con un gato en casa en el Valle de Aburrá"
    ),
    OnboardingPageData(
        title = "También para cuidadores y tiendas",
        subtitle = "Ofrece tus servicios o anuncia tu tienda de mascotas y llega a clientes de tu zona.",
        badgeText = "Cuidadores y tiendas aliadas",
        badgeIcon = Icons.Rounded.Storefront,
        badgeAccent = CuidoTrustGreen,
        badgeSoftBg = CuidoTrustGreenSoft,
        imageRes = R.drawable.img_tienda_alimentos,
        imageDescription = "Mascotas en tienda aliada de alimentos y accesorios en tu zona"
    )
)

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    val ctaContainerColor by animateColorAsState(
        targetValue = if (isLastPage) CuidoTrustGreen else CuidoCoral,
        animationSpec = tween(320),
        label = "onboardingCtaColor"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CuidoCream)
            .testTag("onboarding_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Swipeable full-bleed pages with bottom fade ("efecto sangrado")
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapPositionalThreshold = 0.25f
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("onboarding_pager")
            ) { pageIndex ->
                val page = onboardingPages[pageIndex]
                val pageOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction).absoluteValue

                OnboardingPageContent(
                    page = page,
                    pageOffset = pageOffset
                )
            }

            // Bottom controls: Dots indicator + large Airbnb-style primary CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CuidoCream)
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    onboardingPages.indices.forEach { index ->
                        val selected = pagerState.currentPage == index
                        val dotWidth by animateDpAsState(
                            targetValue = if (selected) 28.dp else 8.dp,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "onboardingDotWidth"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (selected) CuidoCoral else CuidoBorder,
                            animationSpec = tween(250),
                            label = "onboardingDotColor"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor)
                                .testTag("onboarding_dot_$index")
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isLastPage) {
                            onComplete()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = pagerState.currentPage + 1,
                                    animationSpec = tween(durationMillis = 420)
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ctaContainerColor,
                        contentColor = CuidoWhite
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("onboarding_next_button")
                ) {
                    AnimatedContent(
                        targetState = isLastPage,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                        },
                        label = "onboardingCtaLabel"
                    ) { last ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (last) "Empezar" else "Siguiente",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                ),
                                maxLines = 1,
                                softWrap = false
                            )
                            Icon(
                                imageVector = if (last) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Floating top bar over full-bleed photo: Official Cuido Logo + "Saltar"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = CuidoWhite.copy(alpha = 0.92f),
                shape = RoundedCornerShape(50),
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, CuidoBorder)
            ) {
                CuidoLogo(
                    fontSizeSp = 20,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Surface(
                onClick = onComplete,
                color = CuidoWhite.copy(alpha = 0.92f),
                shape = RoundedCornerShape(50),
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, CuidoBorder),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("onboarding_skip_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Saltar",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = CuidoInk,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPageData,
    pageOffset: Float
) {
    val contentAlpha = 1f - (pageOffset.coerceIn(0f, 1f) * 0.35f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .graphicsLayer { alpha = contentAlpha }
    ) {
        // Full-bleed top pet image keeping complete framing (4:3 natural aspect) + lush bottom bleed ("sangrado")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.12f)
        ) {
            Image(
                painter = painterResource(id = page.imageRes),
                contentDescription = page.imageDescription,
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle top scrim so status icons & top pills are crisp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                CuidoCream.copy(alpha = 0.72f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Bottom "sangrado" (bleed) gradient into CuidoCream #FFF9F2 so text blends seamlessly
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.38f to CuidoCream.copy(alpha = 0.45f),
                            0.74f to CuidoCream.copy(alpha = 0.90f),
                            1.0f to CuidoCream
                        )
                    )
            )

            // Floating highlight pill positioned above the bleed fade
            Surface(
                color = CuidoWhite.copy(alpha = 0.96f),
                shape = RoundedCornerShape(50),
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, CuidoBorder),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = page.badgeSoftBg,
                        shape = CircleShape,
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = page.badgeIcon,
                                contentDescription = null,
                                tint = page.badgeAccent,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    Text(
                        text = page.badgeText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CuidoInk,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Large editorial title + concise subtitle cleanly resting inside the cream bleed
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CuidoCream)
                .padding(horizontal = 24.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Pets,
                    contentDescription = null,
                    tint = CuidoCoral,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Cuido · Medellín y Valle de Aburrá",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = CuidoTrustGreen,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Text(
                text = page.title,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 27.sp,
                    lineHeight = 33.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = CuidoInk
            )

            Text(
                text = page.subtitle,
                style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 23.sp
                ),
                color = CuidoInkMuted
            )

            Spacer(Modifier.height(6.dp))
        }
    }
}
