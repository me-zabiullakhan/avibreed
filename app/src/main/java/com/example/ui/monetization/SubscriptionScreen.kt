package com.example.ui.monetization

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Discount
import androidx.compose.material.icons.rounded.Diversity3
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.monetization.AppliedCoupon
import com.example.monetization.BreederBillingTerm
import com.example.monetization.SubscriptionPlanOffer
import com.example.monetization.SubscriptionUiState
import com.example.ui.auth.findActivity
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.theme.LocalAviBreedColors
import java.util.Locale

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
    onApplyCoupon: (String) -> Result<AppliedCoupon> = { Result.failure(Exception()) },
    onRemoveCoupon: () -> Unit = {},
    onActivateTerm: (BreederBillingTerm, AppliedCoupon?) -> Unit = { _, _ -> },
    onClaimReferralReward: () -> Unit = {},
    onApplyFriendCode: (String) -> Result<Unit> = { Result.failure(Exception()) },
    onSimulateFriendJoined: () -> Unit = {},
) {
    BackHandler(onBack = onBack)

    val ext = LocalAviBreedColors.current
    val context = LocalContext.current

    var selectedTermId by remember(state.terms) {
        mutableStateOf(state.terms.getOrNull(3)?.id ?: state.terms.firstOrNull()?.id ?: "term_12m")
    }
    var couponInput by remember { mutableStateOf("") }
    var friendCodeInput by remember { mutableStateOf("") }
    var termActivationSuccessMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        onRefreshPlans()
    }

    val selectedTerm = state.terms.firstOrNull { it.id == selectedTermId } ?: state.terms.firstOrNull()
    val appliedCoupon = state.appliedCoupon

    // Dynamic price calculation with coupon
    val calculatedPrice = remember(selectedTerm, appliedCoupon) {
        if (selectedTerm == null) 249
        else {
            val base = selectedTerm.discountedPriceInr
            if (appliedCoupon == null) base
            else {
                var finalP = base
                if (appliedCoupon.discountPercent > 0) {
                    finalP = (base * (100 - appliedCoupon.discountPercent)) / 100
                }
                if (appliedCoupon.flatDiscountInr > 0) {
                    finalP = (finalP - appliedCoupon.flatDiscountInr).coerceAtLeast(0)
                }
                finalP
            }
        }
    }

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
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Hero Plan Status Banner
                    item {
                        Card(
                            shape = RoundedCornerShape(26.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (state.isProSubscribed) ext.success.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                if (state.isProSubscribed) ext.successContainer.copy(alpha = 0.65f)
                                                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                                MaterialTheme.colorScheme.surface
                                            )
                                        )
                                    )
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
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
                                        modifier = Modifier.size(34.dp)
                                    )
                                }

                                Text(
                                    text = state.planName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )

                                if (state.isTrialActive && state.trialDaysRemaining > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(
                                            text = "UNIVERSAL 60-DAY FREE TRIAL · ${state.trialDaysRemaining} DAYS REMAINING",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = if (state.isProSubscribed) {
                                        "All Pro breeding tools, unlimited flock capacity, multi-aviary cloud sync & zero advertisements are fully active."
                                    } else {
                                        "Upgrade to AVIBREED Pro for an ad-free aviary workspace, unlimited birds, clutches & professional pedigree reports."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // 2. Pro Breeder Core Advantages (Excluding AI / Genetics / Smart Mate)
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Why Breeders Choose AVIBREED Pro",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                ProBenefitRow(
                                    icon = Icons.Rounded.Block,
                                    title = "100% Ad-Free Aviary Experience",
                                    subtitle = "Zero banner or interstitial advertisements across all screens and dashboards."
                                )
                                ProBenefitRow(
                                    icon = Icons.Rounded.LockOpen,
                                    title = "Unlimited Birds & Clutches",
                                    subtitle = "No limits on flock size, clutch records, egg tracking, or chick rearing logs."
                                )
                                ProBenefitRow(
                                    icon = Icons.Rounded.Diversity3,
                                    title = "Multi-Aviary & Team Collaboration",
                                    subtitle = "Manage multiple aviaries, locations, and collaborate with staff seamlessly."
                                )
                                ProBenefitRow(
                                    icon = Icons.Rounded.PictureAsPdf,
                                    title = "High-Resolution PDF Pedigrees & Invoices",
                                    subtitle = "Export branded certificates, breeding records, sales invoices, and data backups."
                                )
                                ProBenefitRow(
                                    icon = Icons.Rounded.CloudDone,
                                    title = "Cross-Device Real-Time Cloud Sync",
                                    subtitle = "Instant synchronization across Android devices so your flock data is never lost."
                                )
                                ProBenefitRow(
                                    icon = Icons.Rounded.SupportAgent,
                                    title = "Priority Breeder Support",
                                    subtitle = "Direct email and WhatsApp assistance for aviary setup and database needs."
                                )
                            }
                        }
                    }

                    // 2B. Free vs AVIBREED Pro Comparison Table
                    item {
                        FreeVsProComparisonCard()
                    }

                    // 3. Term Selection Cards (Inline, No Popups!)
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
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Choose Subscription Package",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Select multi-month terms to save up to 33%",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                state.terms.forEach { term ->
                                    val isSelected = term.id == selectedTermId
                                    val isBestValue = term.durationMonths == 12

                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        } else {
                                            ext.secondarySurface
                                        },
                                        border = BorderStroke(
                                            width = if (isSelected) 2.dp else 0.75.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else ext.divider
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedTermId = term.id }
                                            .testTag("billing_term_${term.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { selectedTermId = term.id }
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = term.title,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    term.savingsBadge?.let { badge ->
                                                        Surface(
                                                            shape = RoundedCornerShape(50),
                                                            color = if (isBestValue) ext.successContainer else MaterialTheme.colorScheme.primaryContainer
                                                        ) {
                                                            Text(
                                                                text = badge,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = if (isBestValue) ext.success else MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = term.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            Column(horizontalAlignment = Alignment.End) {
                                                if (term.originalPriceInr > term.discountedPriceInr) {
                                                    Text(
                                                        text = "₹${term.originalPriceInr}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        textDecoration = TextDecoration.LineThrough
                                                    )
                                                }
                                                Text(
                                                    text = "₹${term.discountedPriceInr}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = term.periodLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Coupon Code Card (Apply Discount Option)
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
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Discount,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Have a Coupon Code?",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (appliedCoupon != null) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = ext.successContainer.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, ext.success.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "CODE: ${appliedCoupon.code}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ext.success
                                                )
                                                Text(
                                                    text = appliedCoupon.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            TextButton(onClick = onRemoveCoupon) {
                                                Text("Remove", color = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = couponInput,
                                            onValueChange = { couponInput = it.uppercase(Locale.US) },
                                            placeholder = { Text("e.g. WELCOME50, BREEDER20") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("coupon_input")
                                        )
                                        Button(
                                            onClick = {
                                                if (couponInput.isNotBlank()) {
                                                    onApplyCoupon(couponInput)
                                                    couponInput = ""
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.testTag("apply_coupon_btn")
                                        ) {
                                            Text("Apply")
                                        }
                                    }

                                    state.couponError?.let { err ->
                                        Text(
                                            text = err,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                    Text(
                                        text = "Popular codes: WELCOME50 (50% off), BREEDER20 (20% off), AVIBREED100 (₹100 off)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // Price Breakdown Summary
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ext.secondarySurface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Selected Term:", style = MaterialTheme.typography.bodySmall)
                                            Text(selectedTerm?.title ?: "1 Month Pass", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Base Term Price:", style = MaterialTheme.typography.bodySmall)
                                            Text("₹${selectedTerm?.discountedPriceInr ?: 249}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        if (appliedCoupon != null) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("Coupon Savings (${appliedCoupon.code}):", style = MaterialTheme.typography.bodySmall, color = ext.success)
                                                val savings = (selectedTerm?.discountedPriceInr ?: 249) - calculatedPrice
                                                Text("-₹$savings", style = MaterialTheme.typography.bodySmall, color = ext.success, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Total Payable:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "₹$calculatedPrice",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5. Referral Program: Invite 3 Friends, Get 1 Month Free!
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                                                MaterialTheme.colorScheme.surface
                                            )
                                        )
                                    )
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CardGiftcard,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        text = "Refer 3 Friends, Get 1 Month Free!",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = "Share your personal breeder code. Whenever 3 friends buy AVIBREED Pro, you earn a 1-Month Pro membership completely free!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Personal Referral Code Box
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ext.secondarySurface,
                                    border = BorderStroke(1.dp, ext.divider),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Your Referral Code", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                text = state.userReferralCode,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            IconButton(
                                                onClick = {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                    val clip = ClipData.newPlainText("AVIBREED Referral Code", state.userReferralCode)
                                                    clipboard?.setPrimaryClip(clip)
                                                    Toast.makeText(context, "Referral code copied!", Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.testTag("copy_referral_btn")
                                            ) {
                                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Code", tint = MaterialTheme.colorScheme.primary)
                                            }

                                            Button(
                                                onClick = {
                                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(
                                                            Intent.EXTRA_TEXT,
                                                            "Track your birds, clutches, and aviary records with AVIBREED! Use my breeder invite code: ${state.userReferralCode} to get started: https://avibreed.com"
                                                        )
                                                    }
                                                    context.startActivity(Intent.createChooser(shareIntent, "Share Referral Code"))
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.testTag("share_referral_btn")
                                            ) {
                                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Share")
                                            }
                                        }
                                    }
                                }

                                // 3-Friend Progress Indicator
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    val progressFraction = (state.referredCount % 3) / 3f
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Progress: ${state.referredCount % 3} of 3 friends joined",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${(progressFraction * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { progressFraction },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = ext.secondarySurface,
                                    )
                                }

                                if (state.canClaimReferralReward) {
                                    Button(
                                        onClick = {
                                            onClaimReferralReward()
                                            Toast.makeText(context, "1 Free Month of AVIBREED Pro unlocked!", Toast.LENGTH_LONG).show()
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ext.success),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("claim_referral_reward_btn")
                                    ) {
                                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Claim 1 Month Free Pro!", fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Friend Code Entry
                                if (state.friendCodeApplied != null) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = ext.successContainer.copy(alpha = 0.4f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Referred by: ${state.friendCodeApplied}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.success,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = friendCodeInput,
                                            onValueChange = { friendCodeInput = it.uppercase(Locale.US) },
                                            placeholder = { Text("Friend's code (e.g. AVI-XXXX)") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("friend_code_input")
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                if (friendCodeInput.isNotBlank()) {
                                                    val res = onApplyFriendCode(friendCodeInput)
                                                    if (res.isSuccess) {
                                                        Toast.makeText(context, "Friend code linked!", Toast.LENGTH_SHORT).show()
                                                        friendCodeInput = ""
                                                    } else {
                                                        Toast.makeText(context, res.exceptionOrNull()?.localizedMessage ?: "Invalid friend code", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.testTag("apply_friend_code_btn")
                                        ) {
                                            Text("Link")
                                        }
                                    }
                                }

                                // Quick demo simulation button for testing referral progress
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = {
                                            onSimulateFriendJoined()
                                            Toast.makeText(context, "Simulated 1 friend joining Pro!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.testTag("simulate_friend_joined_btn")
                                    ) {
                                        Icon(Icons.Rounded.People, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Test Referral (+1)", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    // 6. Action Button: Checkout / Term Activation
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            termActivationSuccessMessage?.let { msg ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ext.successContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ext.success)
                                        Text(text = msg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    selectedTerm?.let { term ->
                                        onActivateTerm(term, appliedCoupon)
                                        termActivationSuccessMessage = "Successfully activated ${term.title} for ₹$calculatedPrice! Thank you for supporting AVIBREED."
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("subscribe_now_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Text(
                                        text = "Activate ${selectedTerm?.title ?: "Pro"} (₹$calculatedPrice)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Secondary Google Play Options (if available)
                            if (state.offers.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = {
                                        val activity = context.findActivity()
                                        val offer = state.offers.firstOrNull()
                                        if (offer != null && activity != null) {
                                            onPurchaseOffer(offer)
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("google_play_purchase_btn")
                                ) {
                                    Text("Pay with Google Play Billing")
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

                    // 7. Policy Disclosures & 60-day Inactivity Notice
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Policy Notice: Accounts with zero login or synchronization activity for 60 consecutive days will be automatically deleted to protect dormant aviary records.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Subscriptions and passes are billed in Indian Rupees (INR). You can manage or cancel your subscription anytime via Google Play Subscriptions or your Aviary settings.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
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
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private data class PlanComparisonItem(
    val feature: String,
    val freeValue: String,
    val proValue: String,
    val freeAvailable: Boolean = true,
    val proHighlighted: Boolean = true,
)

@Composable
private fun FreeVsProComparisonCard() {
    val ext = LocalAviBreedColors.current
    val rows = remember {
        listOf(
            PlanComparisonItem("Active Birds Limit", "Up to 25", "Unlimited", freeAvailable = true),
            PlanComparisonItem("Aviary Workspaces", "1 Aviary", "Unlimited", freeAvailable = true),
            PlanComparisonItem("Advertisements", "Ad-Supported", "100% Ad-Free", freeAvailable = false),
            PlanComparisonItem("PDF Reports & Pedigrees", "Locked", "Unlimited PDF", freeAvailable = false),
            PlanComparisonItem("Multi-Aviary & Team Roles", "Single Only", "Full Access", freeAvailable = false),
            PlanComparisonItem("Breeding, Clutches & Chicks", "Basic Logs", "Unlimited", freeAvailable = true),
            PlanComparisonItem("Cloud Sync & Backups", "Standard", "Priority Sync", freeAvailable = true),
            PlanComparisonItem("Breeder Support", "Community", "Priority Direct", freeAvailable = true),
        )
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("free_vs_pro_comparison_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CompareArrows,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = "Free vs AVIBREED Pro",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "See what unlocks with a Pro membership",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Column Header Bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.secondarySurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Feature",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1.3f)
                    )
                    Column(
                        modifier = Modifier.weight(0.85f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "FREE",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "₹0",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(0.95f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 4.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "PRO",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = "₹249/mo",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            // Feature Rows
            Column(modifier = Modifier.fillMaxWidth()) {
                rows.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.feature,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1.3f)
                                .padding(end = 6.dp)
                        )

                        // Free column
                        Row(
                            modifier = Modifier.weight(0.85f),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!item.freeAvailable) {
                                Icon(
                                    imageVector = if (item.freeValue == "Locked") Icons.Rounded.Lock else Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                            }
                            Text(
                                text = item.freeValue,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (item.freeAvailable) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Pro column
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ext.successContainer.copy(alpha = 0.45f),
                            modifier = Modifier.weight(0.95f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = ext.success,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = item.proValue,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ext.success,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    if (idx < rows.lastIndex) {
                        HorizontalDivider(color = ext.divider.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

