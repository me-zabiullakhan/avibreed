package com.example.ui.monetization

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.monetization.SubscriptionPlanOffer
import com.example.monetization.SubscriptionUiState
import com.example.ui.auth.findActivity
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.theme.LocalAviBreedColors

@Composable
fun SubscriptionScreen(
    state: SubscriptionUiState,
    onRefreshPlans: () -> Unit,
    onPurchaseOffer: (SubscriptionPlanOffer) -> Unit,
    onRestorePurchases: () -> Unit,
    onManageSubscriptions: () -> Unit,
    onOpenTermsOfService: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val ext = LocalAviBreedColors.current
    val context = LocalContext.current
    var selectedOfferKey by remember(state.offers) {
        mutableStateOf(state.offers.firstOrNull()?.key.orEmpty())
    }

    LaunchedEffect(Unit) {
        onRefreshPlans()
    }

    val selectedOffer = state.offers.firstOrNull { it.key == selectedOfferKey } ?: state.offers.firstOrNull()

    AviBreedGradientBackground(
        modifier = Modifier
            .fillMaxSize()
            .testTag("subscription_screen")
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
            ) {
                MinimalScreenHeader(title = "AVIBREED Pro", onBack = onBack)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Hero Plan Status Card
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (state.isProSubscribed) ext.success.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                if (state.isProSubscribed) ext.successContainer.copy(alpha = 0.5f)
                                                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                                MaterialTheme.colorScheme.surface
                                            )
                                        )
                                    )
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (state.isProSubscribed) ext.successContainer
                                            else MaterialTheme.colorScheme.primaryContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (state.isProSubscribed) Icons.Rounded.Verified else Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = if (state.isProSubscribed) ext.success else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Text(
                                    text = if (state.isProSubscribed) "AVIBREED Pro is Active" else "Go Ad-Free with AVIBREED Pro",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (state.isProSubscribed) {
                                        "Thank you for supporting AVIBREED. All ads are disabled and every pro breeding tool is unlocked."
                                    } else {
                                        "Enjoy an uninterrupted, ad-free aviary workspace with full AI breeding diagnostics and reports."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Benefits Card
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Included in AVIBREED Pro",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                ProBenefitRow(
                                    icon = Icons.Rounded.Block,
                                    title = "100% Ad-Free Workspace",
                                    subtitle = "Removes all banner ads across Dashboard and Operations Hub."
                                )
                                ProBenefitRow(
                                    icon = Icons.Rounded.AutoAwesome,
                                    title = "Priority AI Photo & Candling Analysis",
                                    subtitle = "Faster Gemini-powered bird health, species & fertility checks."
                                )
                                ProBenefitRow(
                                    icon = Icons.Rounded.CloudDone,
                                    title = "Multi-Aviary & Team Ready",
                                    subtitle = "Seamless cloud sync across devices and staff collaborations."
                                )
                                ProBenefitRow(
                                    icon = Icons.Rounded.PictureAsPdf,
                                    title = "Pedigree, Invoices & Sales Reports",
                                    subtitle = "Export crisp PDF pedigrees, sales invoices, and JSON backups."
                                )
                            }
                        }
                    }

                    // Active Plan Management OR Plan Selector
                    item {
                        if (state.isProSubscribed) {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(0.75.dp, ext.divider),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = ext.success
                                        )
                                        Text(
                                            text = "Active Subscription (${state.activeProductId ?: "avibreed_pro"})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Button(
                                        onClick = onManageSubscriptions,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("manage_play_subscription_btn")
                                    ) {
                                        Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Manage or Cancel on Google Play")
                                    }
                                }
                            }
                        } else {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(0.75.dp, ext.divider),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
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
                                        Text(
                                            text = "Choose a Google Play Plan",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        TextButton(onClick = onRefreshPlans) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Refresh")
                                        }
                                    }

                                    when {
                                        state.isLoadingPlans -> {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 12.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                                Spacer(Modifier.width(10.dp))
                                                Text(
                                                    text = "Loading plans from Google Play...",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        state.offers.isEmpty() -> {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = ext.secondarySurface,
                                                border = BorderStroke(0.75.dp, ext.divider),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = "Google Play plans are not yet available on this device/build.",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                    Text(
                                                        text = "Once your subscription product (ID: avibreed_pro) is active in Google Play Console and the app is installed via Play / Internal Testing, live prices and checkout appear here automatically.",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        else -> {
                                            state.offers.forEach { offer ->
                                                val selected = selectedOffer?.key == offer.key
                                                Surface(
                                                    shape = RoundedCornerShape(16.dp),
                                                    color = if (selected) {
                                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                                    } else {
                                                        ext.secondarySurface
                                                    },
                                                    border = BorderStroke(
                                                        width = if (selected) 1.5.dp else 0.75.dp,
                                                        color = if (selected) MaterialTheme.colorScheme.primary else ext.divider
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { selectedOfferKey = offer.key }
                                                        .testTag("sub_plan_${offer.basePlanId}")
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(14.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        RadioButton(
                                                            selected = selected,
                                                            onClick = { selectedOfferKey = offer.key }
                                                        )
                                                        Spacer(Modifier.width(8.dp))
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                Text(
                                                                    text = offer.title,
                                                                    style = MaterialTheme.typography.titleSmall,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                                if (offer.isBestValue) {
                                                                    Surface(
                                                                        shape = RoundedCornerShape(50),
                                                                        color = ext.successContainer
                                                                    ) {
                                                                        Text(
                                                                            text = "BEST VALUE",
                                                                            style = MaterialTheme.typography.labelSmall,
                                                                            fontWeight = FontWeight.Bold,
                                                                            color = ext.success,
                                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                            offer.introBadge?.let { badge ->
                                                                Text(
                                                                    text = badge,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.primary,
                                                                    fontWeight = FontWeight.SemiBold
                                                                )
                                                            }
                                                        }
                                                        Column(horizontalAlignment = Alignment.End) {
                                                            Text(
                                                                text = offer.formattedPrice,
                                                                style = MaterialTheme.typography.titleMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                            if (offer.periodLabel.isNotBlank()) {
                                                                Text(
                                                                    text = offer.periodLabel,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            Button(
                                                onClick = {
                                                    val activity = context.findActivity()
                                                    if (selectedOffer != null && activity != null) {
                                                        onPurchaseOffer(selectedOffer)
                                                    }
                                                },
                                                enabled = selectedOffer != null && !state.isPurchasing,
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(50.dp)
                                                    .testTag("subscribe_now_button")
                                            ) {
                                                Text(
                                                    text = if (state.isPurchasing) {
                                                        "Opening Google Play..."
                                                    } else {
                                                        "Subscribe with Google Play"
                                                    },
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    state.statusMessage?.let { msg ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = msg,
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = onRestorePurchases,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("restore_purchases_button")
                                        ) {
                                            Text("Restore Purchases")
                                        }
                                        OutlinedButton(
                                            onClick = onManageSubscriptions,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("manage_subs_button")
                                        ) {
                                            Text("Manage Plan")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Google Play Subscription Policy Disclosures
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Subscriptions are billed securely through your Google Play account and automatically renew unless canceled at least 24 hours before the end of the current period. You can manage or cancel anytime in Google Play Store -> Subscriptions.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                TextButton(onClick = onOpenTermsOfService) {
                                    Text("Terms of Service")
                                }
                                TextButton(onClick = onOpenPrivacyPolicy) {
                                    Text("Privacy Policy")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProBenefitRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
