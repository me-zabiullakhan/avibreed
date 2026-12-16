package com.example.ui.monetization

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.BuildConfig
import com.example.ui.theme.LocalAviBreedColors
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

private object AdMobLazyInitializer {
    private val initStarted = AtomicBoolean(false)
    @Volatile
    var initializedSuccessfully: Boolean = false
        private set

    suspend fun ensureInitialized(context: android.content.Context): Boolean {
        if (initStarted.compareAndSet(false, true)) {
            initializedSuccessfully = withContext(Dispatchers.IO) {
                runCatching {
                    MobileAds.initialize(context.applicationContext) {}
                    true
                }.getOrDefault(false)
            }
        }
        return initializedSuccessfully
    }
}

/**
 * Renders an adaptive AdMob banner inside a clean card for free-tier users.
 * Automatically hides itself for active AVIBREED Pro subscribers and collapses
 * cleanly if an ad fails to fill.
 */
@Composable
fun AdMobBannerCard(
    isProSubscribed: Boolean,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isProSubscribed) return
    val adUnitId = BuildConfig.ADMOB_BANNER_AD_UNIT_ID
    if (adUnitId.isBlank()) return

    val context = LocalContext.current
    val ext = LocalAviBreedColors.current
    var adsReady by remember { mutableStateOf(AdMobLazyInitializer.initializedSuccessfully) }
    var adLoadFailed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val ok = AdMobLazyInitializer.ensureInitialized(context)
        if (ok) {
            adsReady = true
        } else {
            adLoadFailed = true
        }
    }

    if (adLoadFailed && !BuildConfig.DEBUG) return

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admob_banner_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (BuildConfig.DEBUG) "Sponsored · AdMob Test Mode" else "Sponsored",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier
                        .clickable(onClick = onUpgradeClick)
                        .testTag("ad_banner_remove_ads_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Remove Ads",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (adLoadFailed) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ext.secondarySurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "AdMob Banner Preview (connect Play Services/network to load test ad)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (adsReady) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val adWidthDp = maxWidth.value.toInt().coerceIn(300, 728)
                    val adView = remember(adUnitId, adWidthDp) {
                        runCatching {
                            AdView(context).apply {
                                this.adUnitId = adUnitId
                                val adaptiveSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                                    context,
                                    adWidthDp
                                )
                                setAdSize(adaptiveSize)
                                adListener = object : AdListener() {
                                    override fun onAdFailedToLoad(error: LoadAdError) {
                                        adLoadFailed = true
                                    }
                                }
                                loadAd(AdRequest.Builder().build())
                            }
                        }.onFailure {
                            adLoadFailed = true
                        }.getOrNull()
                    }

                    if (adView != null) {
                        DisposableEffect(adView) {
                            onDispose { runCatching { adView.destroy() } }
                        }

                        AndroidView(
                            factory = { adView },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProSubscriptionSummaryCard(
    isProSubscribed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    planName: String = "AVIBREED PRO · 60-Day Free Trial",
    trialDaysRemaining: Int = 60,
    isTrialActive: Boolean = true,
) {
    val ext = LocalAviBreedColors.current
    val gradient = if (isProSubscribed) {
        Brush.horizontalGradient(
            listOf(
                ext.successContainer.copy(alpha = 0.85f),
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
            )
        )
    } else {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                ext.warningContainer.copy(alpha = 0.75f)
            )
        )
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (isProSubscribed) ext.success.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("pro_subscription_entry_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isProSubscribed) Icons.Rounded.Verified else Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = if (isProSubscribed) ext.success else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = planName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (isTrialActive && trialDaysRemaining > 0) {
                    Spacer(Modifier.height(3.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "TRIAL ACTIVE · $trialDaysRemaining DAYS LEFT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (isProSubscribed) {
                        "Unlimited birds, aviaries, PDF records & 100% ad-free experience · Tap to view plans"
                    } else {
                        "Upgrade to unlock unlimited flock size, team sync, PDF pedigree exports & remove all ads"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
