package com.example.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.OutfitDisplayFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaBodyFontFamily
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class OnboardingFeatureTag(
    val label: String,
    val icon: ImageVector,
)

private data class OnboardingPageSpec(
    val eyebrow: String,
    val titleLine: String,
    val titleAccent: String,
    val description: String,
    val accentColor: Color,
    val tintSurfaceColor: Color,
    val tags: List<OnboardingFeatureTag>,
)

@Composable
fun FeatureOnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAviBreedColors.current
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    val inkColor = if (ext.isDark) Color(0xFFEAE3F5) else Color(0xFF1D152B)
    val shadowColor = if (ext.isDark) Color(0xFF0A0612) else Color(0xFF1D152B)

    val pages = listOf(
        OnboardingPageSpec(
            eyebrow = stringResource(R.string.onboarding_p1_eyebrow),
            titleLine = stringResource(R.string.onboarding_p1_title),
            titleAccent = stringResource(R.string.onboarding_p1_accent),
            description = stringResource(R.string.onboarding_p1_desc),
            accentColor = cs.primary,
            tintSurfaceColor = if (ext.isDark) Color(0xFF281C3E) else Color(0xFFF3ECFE),
            tags = listOf(
                OnboardingFeatureTag("Species & Mutations", Icons.Rounded.Pets),
                OnboardingFeatureTag("DNA Sexing", Icons.Rounded.Biotech),
                OnboardingFeatureTag("Pedigree Tree", Icons.Rounded.AccountTree),
                OnboardingFeatureTag("Ring QR Tags", Icons.Rounded.QrCode2),
            )
        ),
        OnboardingPageSpec(
            eyebrow = stringResource(R.string.onboarding_p2_eyebrow),
            titleLine = stringResource(R.string.onboarding_p2_title),
            titleAccent = stringResource(R.string.onboarding_p2_accent),
            description = stringResource(R.string.onboarding_p2_desc),
            accentColor = Color(0xFFE17A08),
            tintSurfaceColor = if (ext.isDark) Color(0xFF2D2315) else Color(0xFFFFF5E2),
            tags = listOf(
                OnboardingFeatureTag("Pairs & Clutches", Icons.Rounded.Favorite),
                OnboardingFeatureTag("Egg Candling", Icons.Rounded.Egg),
                OnboardingFeatureTag("Incubator Logs", Icons.Rounded.Thermostat),
            )
        ),
        OnboardingPageSpec(
            eyebrow = stringResource(R.string.onboarding_p3_eyebrow),
            titleLine = stringResource(R.string.onboarding_p3_title),
            titleAccent = stringResource(R.string.onboarding_p3_accent),
            description = stringResource(R.string.onboarding_p3_desc),
            accentColor = ext.accent,
            tintSurfaceColor = if (ext.isDark) Color(0xFF142B2D) else Color(0xFFE6F8F8),
            tags = listOf(
                OnboardingFeatureTag("Vet & Quarantine", Icons.Rounded.MedicalServices),
                OnboardingFeatureTag("Feed Stock", Icons.Rounded.Inventory2),
                OnboardingFeatureTag("Care Alarms", Icons.Rounded.NotificationsActive),
                OnboardingFeatureTag("AI Checklist", Icons.Rounded.AutoAwesome),
            )
        ),
        OnboardingPageSpec(
            eyebrow = stringResource(R.string.onboarding_p4_eyebrow),
            titleLine = stringResource(R.string.onboarding_p4_title),
            titleAccent = stringResource(R.string.onboarding_p4_accent),
            description = stringResource(R.string.onboarding_p4_desc),
            accentColor = cs.secondary,
            tintSurfaceColor = if (ext.isDark) Color(0xFF331B1C) else Color(0xFFFFEFEA),
            tags = listOf(
                OnboardingFeatureTag("Sales & Ledger", Icons.Rounded.ReceiptLong),
                OnboardingFeatureTag("Staff Roles", Icons.Rounded.Groups),
                OnboardingFeatureTag("Bird Showcase", Icons.Rounded.Storefront),
            )
        ),
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val isLastPage = pagerState.currentPage == pages.lastIndex
    val activePage = pages[pagerState.currentPage]

    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch {
            pagerState.animateScrollToPage(
                page = (pagerState.currentPage - 1).coerceAtLeast(0),
                animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    AviBreedGradientBackground(modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val isWideLandscape = maxWidth >= 700.dp && maxWidth > maxHeight
            val isCompactHeight = maxHeight < 660.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (isWideLandscape) 960.dp else 560.dp)
                    .align(Alignment.Center)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar: Brand + Step Counter + 2D Skip Button
                OnboardingTopBar(
                    currentPage = pagerState.currentPage,
                    totalPages = pages.size,
                    accentColor = activePage.accentColor,
                    inkColor = inkColor,
                    shadowColor = shadowColor,
                    onSkip = onFinished,
                )

                Spacer(Modifier.height(10.dp))

                // Smooth HorizontalPager with parallax and 2D card transition
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { pageIndex ->
                    val pageSpec = pages[pageIndex]
                    val pageOffset = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                    val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
                    val pageScale = 1f - absOffset * 0.045f
                    val pageAlpha = 1f - absOffset * 0.25f

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = pageScale
                                scaleY = pageScale
                                alpha = pageAlpha
                            }
                    ) {
                        if (isWideLandscape) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Onboarding2DHeroIllustration(
                                    pageIndex = pageIndex,
                                    pageOffset = pageOffset,
                                    accentColor = pageSpec.accentColor,
                                    tintSurfaceColor = pageSpec.tintSurfaceColor,
                                    modifier = Modifier
                                        .weight(1.05f)
                                        .fillMaxHeight(0.86f)
                                )
                                OnboardingTypographySection(
                                    spec = pageSpec,
                                    inkColor = inkColor,
                                    shadowColor = shadowColor,
                                    pageOffset = pageOffset,
                                    compactIllustration = false,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Onboarding2DHeroIllustration(
                                    pageIndex = pageIndex,
                                    pageOffset = pageOffset,
                                    accentColor = pageSpec.accentColor,
                                    tintSurfaceColor = pageSpec.tintSurfaceColor,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1.05f)
                                        .padding(vertical = 4.dp)
                                )

                                Spacer(Modifier.height(14.dp))

                                OnboardingTypographySection(
                                    spec = pageSpec,
                                    inkColor = inkColor,
                                    shadowColor = shadowColor,
                                    pageOffset = pageOffset,
                                    compactIllustration = isCompactHeight,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Bottom Controls: 2D Indicator Pills + Back & Next/Get Started 2D Tactile Buttons
                OnboardingBottomControls(
                    pagerState = pagerState,
                    pageCount = pages.size,
                    isLastPage = isLastPage,
                    accentColor = activePage.accentColor,
                    inkColor = inkColor,
                    shadowColor = shadowColor,
                    onBack = {
                        scope.launch {
                            pagerState.animateScrollToPage(
                                page = (pagerState.currentPage - 1).coerceAtLeast(0),
                                animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                            )
                        }
                    },
                    onSelectPage = { target ->
                        scope.launch {
                            pagerState.animateScrollToPage(
                                page = target,
                                animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                            )
                        }
                    },
                    onNextOrFinish = {
                        if (isLastPage) {
                            onFinished()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = pagerState.currentPage + 1,
                                    animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun OnboardingTopBar(
    currentPage: Int,
    totalPages: Int,
    accentColor: Color,
    inkColor: Color,
    shadowColor: Color,
    onSkip: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 2D Brand + Step Counter Badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.8.dp, inkColor),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                            .border(1.dp, inkColor, CircleShape)
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        fontFamily = OutfitDisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        letterSpacing = 0.8.sp,
                        color = inkColor
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accentColor.copy(alpha = 0.14f),
                border = BorderStroke(1.5.dp, inkColor),
            ) {
                Text(
                    text = "0${currentPage + 1} / 0$totalPages",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = inkColor,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }

        // Tactile 2D Skip Button (minimum 48dp height touch target)
        Tactile2DOutlineButton(
            text = stringResource(R.string.onboarding_skip),
            inkColor = inkColor,
            shadowColor = shadowColor,
            onClick = onSkip,
            modifier = Modifier.testTag("onboarding_skip_button")
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingTypographySection(
    spec: OnboardingPageSpec,
    inkColor: Color,
    shadowColor: Color,
    pageOffset: Float,
    compactIllustration: Boolean,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAviBreedColors.current
    val textSlide = pageOffset * -28f

    Column(
        modifier = modifier.graphicsLayer { translationX = textSlide },
        verticalArrangement = Arrangement.spacedBy(if (compactIllustration) 6.dp else 10.dp)
    ) {
        // Eyebrow pill in JetBrains Mono
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = spec.accentColor.copy(alpha = 0.14f),
            border = BorderStroke(1.4.dp, inkColor)
        ) {
            Text(
                text = spec.eyebrow,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.1.sp,
                color = inkColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        // Paired Editorial Display Headline (Outfit ExtraBold + Playfair Display Italic)
        Column {
            Text(
                text = spec.titleLine,
                fontFamily = OutfitDisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (compactIllustration) 24.sp else 28.sp,
                lineHeight = if (compactIllustration) 29.sp else 33.sp,
                letterSpacing = (-0.5).sp,
                color = inkColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = spec.titleAccent,
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                fontSize = if (compactIllustration) 26.sp else 31.sp,
                lineHeight = if (compactIllustration) 31.sp else 36.sp,
                color = spec.accentColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Clean Body Copy in Plus Jakarta Sans
        Text(
            text = spec.description,
            fontFamily = PlusJakartaBodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = if (compactIllustration) 13.5.sp else 14.5.sp,
            lineHeight = if (compactIllustration) 19.sp else 21.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        // Related 2D Feature Chips with crisp borders & micro-shadows
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 2.dp)
        ) {
            spec.tags.forEach { tag ->
                Box {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(x = 2.dp, y = 2.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(shadowColor.copy(alpha = if (ext.isDark) 0.65f else 0.85f))
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.4.dp, inkColor),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = tag.icon,
                                contentDescription = null,
                                tint = spec.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = tag.label,
                                fontFamily = PlusJakartaBodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = inkColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingBottomControls(
    pagerState: PagerState,
    pageCount: Int,
    isLastPage: Boolean,
    accentColor: Color,
    inkColor: Color,
    shadowColor: Color,
    onBack: () -> Unit,
    onSelectPage: (Int) -> Unit,
    onNextOrFinish: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Spring-animated 2D pill page indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(pageCount) { index ->
                val selected = pagerState.currentPage == index
                val pillWidth by animateDpAsState(
                    targetValue = if (selected) 30.dp else 10.dp,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                    label = "indicator_width_$index"
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(10.dp)
                        .width(pillWidth)
                        .clip(CircleShape)
                        .background(if (selected) accentColor else MaterialTheme.colorScheme.surface)
                        .border(1.5.dp, inkColor, CircleShape)
                        .clickable { onSelectPage(index) }
                        .testTag("onboarding_dot_$index")
                )
            }
        }

        // Action Row: Animated 2D Back Circle + 2D Next / Get Started Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedVisibility(
                visible = pagerState.currentPage > 0,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.85f),
                exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.85f),
            ) {
                Tactile2DBackCircleButton(
                    inkColor = inkColor,
                    shadowColor = shadowColor,
                    contentDescription = stringResource(R.string.onboarding_back),
                    onClick = onBack,
                    modifier = Modifier.testTag("onboarding_back_button")
                )
            }

            Tactile2DPrimaryButton(
                label = if (isLastPage) stringResource(R.string.onboarding_get_started) else stringResource(R.string.onboarding_next),
                isLastPage = isLastPage,
                accentColor = accentColor,
                inkColor = inkColor,
                shadowColor = shadowColor,
                onClick = onNextOrFinish,
                modifier = Modifier
                    .weight(1f)
                    .testTag("onboarding_next_button")
            )
        }
    }
}

@Composable
private fun Tactile2DPrimaryButton(
    label: String,
    isLastPage: Boolean,
    accentColor: Color,
    inkColor: Color,
    shadowColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shiftX by animateDpAsState(
        targetValue = if (pressed) 3.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessHigh),
        label = "primary_2d_shift_x"
    )
    val shiftY by animateDpAsState(
        targetValue = if (pressed) 4.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessHigh),
        label = "primary_2d_shift_y"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium),
        label = "primary_2d_scale"
    )

    val depthX = 4.dp
    val depthY = 5.dp

    Box(
        modifier = modifier
            .height(56.dp + depthY)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        // Hard 2D solid shadow plate
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .offset(x = depthX, y = depthY)
                .clip(RoundedCornerShape(16.dp))
                .background(shadowColor)
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = accentColor,
            border = BorderStroke(2.dp, inkColor),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .offset(x = shiftX, y = shiftY)
                .clip(RoundedCornerShape(16.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick
                )
        ) {
            AnimatedContent(
                targetState = isLastPage,
                transitionSpec = {
                    (fadeIn(tween(200)) + slideInHorizontally { it / 6 }) togetherWith
                        (fadeOut(tween(150)) + slideOutHorizontally { -it / 6 })
                },
                label = "onboarding_next_btn_content"
            ) { last ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        fontFamily = OutfitDisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        letterSpacing = 0.3.sp,
                        color = Color.White
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .border(1.4.dp, Color.White.copy(alpha = 0.9f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (last) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Tactile2DOutlineButton(
    text: String,
    inkColor: Color,
    shadowColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shiftX by animateDpAsState(
        targetValue = if (pressed) 2.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessHigh),
        label = "skip_2d_x"
    )
    val shiftY by animateDpAsState(
        targetValue = if (pressed) 3.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessHigh),
        label = "skip_2d_y"
    )

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.padding(end = 3.dp, bottom = 3.dp)) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 2.5.dp, y = 3.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(shadowColor)
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.8.dp, inkColor),
                modifier = Modifier.offset(x = shiftX, y = shiftY)
            ) {
                Text(
                    text = text,
                    fontFamily = OutfitDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = inkColor,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
private fun Tactile2DBackCircleButton(
    inkColor: Color,
    shadowColor: Color,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shiftX by animateDpAsState(
        targetValue = if (pressed) 3.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessHigh),
        label = "back_2d_x"
    )
    val shiftY by animateDpAsState(
        targetValue = if (pressed) 4.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessHigh),
        label = "back_2d_y"
    )

    val sizeDp: Dp = 56.dp
    Box(
        modifier = modifier.size(width = sizeDp + 4.dp, height = sizeDp + 5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(sizeDp)
                .offset(x = 3.dp, y = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(shadowColor)
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, inkColor),
            modifier = Modifier
                .size(sizeDp)
                .offset(x = shiftX, y = shiftY)
                .clip(RoundedCornerShape(16.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick
                )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = contentDescription,
                    tint = inkColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
