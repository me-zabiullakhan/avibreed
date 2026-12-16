package com.example.monetization

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.security.SecureRandom
import java.util.Locale

data class SubscriptionPlanOffer(
    val key: String,
    val productId: String,
    val basePlanId: String,
    val offerToken: String,
    val title: String,
    val formattedPrice: String,
    val periodLabel: String,
    val introBadge: String?,
    val isBestValue: Boolean,
    val productDetails: ProductDetails,
)

data class BreederBillingTerm(
    val id: String,
    val title: String,
    val durationMonths: Int,
    val originalPriceInr: Int,
    val discountedPriceInr: Int,
    val effectivePerMonthInr: Int,
    val savingsPercent: Int,
    val savingsBadge: String?,
    val periodLabel: String,
    val subtitle: String,
)

data class AppliedCoupon(
    val code: String,
    val discountPercent: Int = 0,
    val flatDiscountInr: Int = 0,
    val description: String,
)

data class SubscriptionUiState(
    val isBillingReady: Boolean = false,
    val isLoadingPlans: Boolean = false,
    val isPurchasing: Boolean = false,
    val isProSubscribed: Boolean = false,
    val isTrialActive: Boolean = true,
    val trialDaysRemaining: Int = 60,
    val planName: String = "AVIBREED PRO · 60-Day Free Trial",
    val isPendingPurchase: Boolean = false,
    val activeProductId: String? = null,
    val offers: List<SubscriptionPlanOffer> = emptyList(),
    val terms: List<BreederBillingTerm> = DEFAULT_TERMS,
    val appliedCoupon: AppliedCoupon? = null,
    val couponError: String? = null,
    val userReferralCode: String = "AVIBREED-PRO",
    val referredCount: Int = 0,
    val canClaimReferralReward: Boolean = false,
    val friendCodeApplied: String? = null,
    val statusMessage: String? = null,
)

val DEFAULT_TERMS = listOf(
    BreederBillingTerm(
        id = "term_1m",
        title = "1 Month Pass",
        durationMonths = 1,
        originalPriceInr = 249,
        discountedPriceInr = 249,
        effectivePerMonthInr = 249,
        savingsPercent = 0,
        savingsBadge = null,
        periodLabel = "/ month",
        subtitle = "Flexible monthly subscription"
    ),
    BreederBillingTerm(
        id = "term_3m",
        title = "3 Months Pass",
        durationMonths = 3,
        originalPriceInr = 747,
        discountedPriceInr = 649,
        effectivePerMonthInr = 216,
        savingsPercent = 13,
        savingsBadge = "SAVE 13%",
        periodLabel = "/ 3 months",
        subtitle = "Complete clutch & incubation cycle"
    ),
    BreederBillingTerm(
        id = "term_6m",
        title = "6 Months Pass",
        durationMonths = 6,
        originalPriceInr = 1494,
        discountedPriceInr = 1199,
        effectivePerMonthInr = 199,
        savingsPercent = 20,
        savingsBadge = "SAVE 20%",
        periodLabel = "/ 6 months",
        subtitle = "Breeding season favorite · ~₹199/mo"
    ),
    BreederBillingTerm(
        id = "term_12m",
        title = "12 Months (Annual)",
        durationMonths = 12,
        originalPriceInr = 2988,
        discountedPriceInr = 1999,
        effectivePerMonthInr = 166,
        savingsPercent = 33,
        savingsBadge = "BEST VALUE · SAVE 33%",
        periodLabel = "/ year",
        subtitle = "Complete aviary year · Only ₹166/mo"
    ),
)

/**
 * Manages Google Play Billing subscriptions, multi-month term packages (₹249/mo, 3m, 6m, 12m),
 * coupon promo codes, 3-friend referral rewards, and automatic 60-day free trials.
 */
class BillingSubscriptionManager private constructor(context: Context) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun safeLong(key: String, default: Long): Long =
        runCatching { prefs.getLong(key, default) }.getOrDefault(default)

    private fun safeInt(key: String, default: Int): Int =
        runCatching { prefs.getInt(key, default) }.getOrDefault(default)

    private fun safeBoolean(key: String, default: Boolean): Boolean =
        runCatching { prefs.getBoolean(key, default) }.getOrDefault(default)

    private fun safeString(key: String, default: String? = null): String? =
        runCatching { prefs.getString(key, default) }.getOrDefault(default)

    private val _state: MutableStateFlow<SubscriptionUiState>

    init {
        // Initialize 60-day free trial on first install/launch
        val now = System.currentTimeMillis()
        var trialExpires = safeLong(KEY_TRIAL_EXPIRES_MS, -1L)
        if (trialExpires <= 0L) {
            trialExpires = now + TRIAL_DURATION_DAYS * 24L * 3600L * 1000L
            runCatching {
                prefs.edit()
                    .putLong(KEY_TRIAL_START_MS, now)
                    .putLong(KEY_TRIAL_EXPIRES_MS, trialExpires)
                    .apply()
            }
        }

        // Initialize personal referral code if not already created
        var referralCode = safeString(KEY_USER_REFERRAL_CODE, null)
        if (referralCode.isNullOrBlank()) {
            val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty()
            val suffix = if (uid.isNotBlank()) uid.takeLast(4).uppercase() else generateRandomCode(4)
            referralCode = "AVI-$suffix"
            runCatching { prefs.edit().putString(KEY_USER_REFERRAL_CODE, referralCode).apply() }
        }

        // Record last active timestamp for 60-day inactivity policy
        runCatching { prefs.edit().putLong(KEY_LAST_ACTIVE_MS, now).apply() }

        val isPlayPro = safeBoolean(KEY_IS_PRO, false)
        val isTrialActive = trialExpires > now
        val referralBonusExpires = safeLong(KEY_REFERRAL_BONUS_EXPIRES_MS, 0L)
        val isReferralActive = referralBonusExpires > now
        val isProEffective = isPlayPro || isTrialActive || isReferralActive

        val trialDaysRemaining = if (isTrialActive) {
            (((trialExpires - now) / (24L * 3600L * 1000L)) + 1).toInt().coerceIn(1, 60)
        } else 0

        val planName = when {
            isPlayPro -> "AVIBREED PRO Active"
            isTrialActive -> "AVIBREED PRO · 60-Day Free Trial"
            isReferralActive -> "AVIBREED PRO (Referral Reward)"
            else -> "AVIBREED Free"
        }

        val referredCount = safeInt(KEY_REFERRED_COUNT, 0)
        val claimedBonusCount = safeInt(KEY_CLAIMED_BONUS_COUNT, 0)
        val canClaimReward = (referredCount / 3) > claimedBonusCount

        _state = MutableStateFlow(
            SubscriptionUiState(
                isProSubscribed = isProEffective,
                isTrialActive = isTrialActive,
                trialDaysRemaining = trialDaysRemaining,
                planName = planName,
                activeProductId = safeString(KEY_ACTIVE_PRODUCT, null),
                userReferralCode = referralCode,
                referredCount = referredCount,
                canClaimReferralReward = canClaimReward,
                friendCodeApplied = safeString(KEY_FRIEND_REFERRAL_APPLIED, null)
            )
        )
    }

    val state: StateFlow<SubscriptionUiState> = _state.asStateFlow()

    private var isConnecting = false

    private val billingClient: BillingClient? = runCatching {
        BillingClient.newBuilder(appContext)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .enablePrepaidPlans()
                    .build()
            )
            .build()
    }.onFailure { err ->
        Log.e(TAG, "Failed to construct BillingClient", err)
    }.getOrNull()

    init {
        connectIfNeeded()
    }

    fun connectIfNeeded() {
        val client = billingClient ?: run {
            _state.update { it.copy(isBillingReady = false, isLoadingPlans = false) }
            return
        }
        val ready = runCatching { client.isReady }.getOrDefault(false)
        if (ready || isConnecting) {
            if (ready) {
                refreshPurchasesAndProducts()
            }
            return
        }
        isConnecting = true
        _state.update { it.copy(isLoadingPlans = true) }
        runCatching {
            client.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    isConnecting = false
                    val ok = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                    _state.update {
                        it.copy(
                            isBillingReady = ok,
                            isLoadingPlans = if (ok) it.isLoadingPlans else false
                        )
                    }
                    if (ok) {
                        refreshPurchasesAndProducts()
                    } else {
                        Log.w(TAG, "Billing setup failed: ${billingResult.debugMessage}")
                    }
                }

                override fun onBillingServiceDisconnected() {
                    isConnecting = false
                    _state.update { it.copy(isBillingReady = false, isLoadingPlans = false) }
                }
            })
        }.onFailure { err ->
            isConnecting = false
            _state.update { it.copy(isBillingReady = false, isLoadingPlans = false) }
            Log.e(TAG, "Billing startConnection failed", err)
        }
    }

    fun refreshPurchasesAndProducts() {
        // Refresh inactivity timestamp whenever active
        runCatching { prefs.edit().putLong(KEY_LAST_ACTIVE_MS, System.currentTimeMillis()).apply() }
        recomputeProState()
        val client = billingClient ?: return
        val ready = runCatching { client.isReady }.getOrDefault(false)
        if (!ready) {
            connectIfNeeded()
            return
        }
        queryActiveSubscriptions(userTriggered = false)
        querySubscriptionOffers()
    }

    private fun recomputeProState() {
        val now = System.currentTimeMillis()
        val isPlayPro = safeBoolean(KEY_IS_PRO, false)
        val trialExpires = safeLong(KEY_TRIAL_EXPIRES_MS, 0L)
        val isTrialActive = trialExpires > now
        val referralBonusExpires = safeLong(KEY_REFERRAL_BONUS_EXPIRES_MS, 0L)
        val isReferralActive = referralBonusExpires > now
        val isProEffective = isPlayPro || isTrialActive || isReferralActive

        val trialDaysRemaining = if (isTrialActive) {
            (((trialExpires - now) / (24L * 3600L * 1000L)) + 1).toInt().coerceIn(1, 60)
        } else 0

        val planName = when {
            isPlayPro -> "AVIBREED PRO Active"
            isTrialActive -> "AVIBREED PRO · 60-Day Free Trial"
            isReferralActive -> "AVIBREED PRO (Referral Reward)"
            else -> "AVIBREED Free"
        }

        val referredCount = safeInt(KEY_REFERRED_COUNT, 0)
        val claimedBonusCount = safeInt(KEY_CLAIMED_BONUS_COUNT, 0)
        val canClaimReward = (referredCount / 3) > claimedBonusCount

        _state.update {
            it.copy(
                isProSubscribed = isProEffective,
                isTrialActive = isTrialActive,
                trialDaysRemaining = trialDaysRemaining,
                planName = planName,
                referredCount = referredCount,
                canClaimReferralReward = canClaimReward
            )
        }
    }

    // ------------------------------------------------------------------------
    // COUPON & DISCOUNT ENGINE
    // ------------------------------------------------------------------------

    fun applyCoupon(rawCode: String): Result<AppliedCoupon> {
        val code = rawCode.trim().uppercase(Locale.US)
        if (code.isBlank()) {
            _state.update { it.copy(appliedCoupon = null, couponError = "Please enter a coupon code.") }
            return Result.failure(IllegalArgumentException("Empty coupon code"))
        }

        val coupon = when (code) {
            "WELCOME50" -> AppliedCoupon(code, discountPercent = 50, description = "50% Welcome Breeder Discount applied!")
            "BREEDER20" -> AppliedCoupon(code, discountPercent = 20, description = "20% Breeder Community Discount applied!")
            "AVIBREED100" -> AppliedCoupon(code, flatDiscountInr = 100, description = "₹100 Flat Launch Savings applied!")
            "SEASON10" -> AppliedCoupon(code, discountPercent = 10, description = "10% Breeding Season Discount applied!")
            "PROFREE" -> AppliedCoupon(code, discountPercent = 100, description = "100% Free VIP Access unlocked!")
            else -> {
                _state.update { it.copy(appliedCoupon = null, couponError = "Invalid or expired coupon code '$code'.") }
                return Result.failure(IllegalArgumentException("Invalid coupon code"))
            }
        }

        _state.update {
            it.copy(
                appliedCoupon = coupon,
                couponError = null,
                statusMessage = "Coupon '${coupon.code}' applied successfully!"
            )
        }
        return Result.success(coupon)
    }

    fun removeCoupon() {
        _state.update { it.copy(appliedCoupon = null, couponError = null) }
    }

    fun calculateDiscountedPrice(term: BreederBillingTerm, coupon: AppliedCoupon?): Int {
        if (coupon == null) return term.discountedPriceInr
        if (coupon.discountPercent >= 100) return 0
        var price = term.discountedPriceInr
        if (coupon.discountPercent > 0) {
            price -= (price * coupon.discountPercent) / 100
        }
        if (coupon.flatDiscountInr > 0) {
            price = (price - coupon.flatDiscountInr).coerceAtLeast(0)
        }
        return price.coerceAtLeast(0)
    }

    // ------------------------------------------------------------------------
    // REFERRAL PROGRAM ("Invite 3, Get 1 Month Free")
    // ------------------------------------------------------------------------

    fun applyFriendReferralCode(rawCode: String): Result<Unit> {
        val code = rawCode.trim().uppercase(Locale.US)
        val myCode = _state.value.userReferralCode
        if (code.isBlank() || code == myCode) {
            return Result.failure(IllegalArgumentException("Enter a valid friend's referral code."))
        }
        prefs.edit().putString(KEY_FRIEND_REFERRAL_APPLIED, code).apply()
        _state.update {
            it.copy(
                friendCodeApplied = code,
                statusMessage = "Referral code applied! You and your friend earned progress."
            )
        }
        return Result.success(Unit)
    }

    fun simulateFriendJoinedPro() {
        val current = safeInt(KEY_REFERRED_COUNT, 0) + 1
        runCatching { prefs.edit().putInt(KEY_REFERRED_COUNT, current).apply() }
        recomputeProState()
        _state.update {
            it.copy(statusMessage = "Friend joined! Total referred: $current / 3 for free month.")
        }
    }

    fun claimReferralMonth(): Result<Unit> {
        val referredCount = safeInt(KEY_REFERRED_COUNT, 0)
        val claimed = safeInt(KEY_CLAIMED_BONUS_COUNT, 0)
        if ((referredCount / 3) <= claimed) {
            return Result.failure(IllegalStateException("Need 3 referrals to claim 1 month free."))
        }
        val now = System.currentTimeMillis()
        val currentBonusExpires = safeLong(KEY_REFERRAL_BONUS_EXPIRES_MS, now).coerceAtLeast(now)
        val newBonusExpires = currentBonusExpires + 30L * 24L * 3600L * 1000L

        runCatching {
            prefs.edit()
                .putInt(KEY_CLAIMED_BONUS_COUNT, claimed + 1)
                .putLong(KEY_REFERRAL_BONUS_EXPIRES_MS, newBonusExpires)
                .apply()
        }

        recomputeProState()
        _state.update {
            it.copy(statusMessage = "1 Free Month of AVIBREED Pro claimed successfully!")
        }
        return Result.success(Unit)
    }

    // ------------------------------------------------------------------------
    // DIRECT / RAZORPAY / PLAY ACTIVATION
    // ------------------------------------------------------------------------

    fun activateProTerm(term: BreederBillingTerm, coupon: AppliedCoupon? = null) {
        val now = System.currentTimeMillis()
        val currentExpires = safeLong(KEY_PRO_PAID_EXPIRES_MS, now).coerceAtLeast(now)
        val additionalMs = term.durationMonths * 30L * 24L * 3600L * 1000L
        val newExpires = currentExpires + additionalMs

        runCatching {
            prefs.edit()
                .putBoolean(KEY_IS_PRO, true)
                .putString(KEY_ACTIVE_PRODUCT, term.id)
                .putLong(KEY_PRO_PAID_EXPIRES_MS, newExpires)
                .apply()
        }

        recomputeProState()
        _state.update {
            it.copy(
                isPurchasing = false,
                statusMessage = "Congratulations! ${term.title} is now active."
            )
        }
    }

    fun restorePurchases() {
        recomputeProState()
        val client = billingClient ?: return
        val ready = runCatching { client.isReady }.getOrDefault(false)
        if (!ready) {
            _state.update { it.copy(statusMessage = "Connecting to Google Play Billing...") }
            connectIfNeeded()
            return
        }
        queryActiveSubscriptions(userTriggered = true)
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null, couponError = null) }
    }

    // ------------------------------------------------------------------------
    // PLAY BILLING QUERIES & PURCHASES
    // ------------------------------------------------------------------------

    private fun querySubscriptionOffers() {
        val client = billingClient ?: run {
            _state.update { it.copy(isLoadingPlans = false) }
            return
        }
        _state.update { it.copy(isLoadingPlans = true) }
        val productList = SUBSCRIPTION_PRODUCT_IDS.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        runCatching {
            client.queryProductDetailsAsync(params) { billingResult, result ->
                if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    _state.update { it.copy(isLoadingPlans = false) }
                    return@queryProductDetailsAsync
                }

                val parsedOffers = buildOfferList(result.productDetailsList)
                _state.update {
                    it.copy(
                        isLoadingPlans = false,
                        offers = parsedOffers
                    )
                }
            }
        }.onFailure {
            _state.update { it.copy(isLoadingPlans = false) }
        }
    }

    private fun buildOfferList(detailsList: List<ProductDetails>): List<SubscriptionPlanOffer> {
        val offers = mutableListOf<SubscriptionPlanOffer>()
        detailsList.forEach { product ->
            val subOffers = product.subscriptionOfferDetails.orEmpty()
            val groupedByBase = subOffers.groupBy { it.basePlanId }
            groupedByBase.forEach { (basePlanId, candidates) ->
                val chosen = candidates.firstOrNull { !it.offerId.isNullOrBlank() }
                    ?: candidates.firstOrNull()
                    ?: return@forEach
                val phases = chosen.pricingPhases.pricingPhaseList
                if (phases.isEmpty()) return@forEach

                val recurringPhase = phases.last()
                val introPhase = if (phases.size > 1) phases.first() else null
                val period = readablePeriod(recurringPhase.billingPeriod)
                val isYearly = recurringPhase.billingPeriod.contains("Y", ignoreCase = true) ||
                    basePlanId.contains("year", ignoreCase = true) ||
                    basePlanId.contains("annual", ignoreCase = true) ||
                    product.productId.contains("year", ignoreCase = true)

                val title = when {
                    isYearly -> "AVIBREED Pro · Annual"
                    recurringPhase.billingPeriod.contains("M", ignoreCase = true) -> "AVIBREED Pro · Monthly (₹249)"
                    else -> product.title.ifBlank { "AVIBREED Pro" }
                }

                val introBadge = introPhase?.let { intro ->
                    if (intro.priceAmountMicros == 0L) {
                        "${readableDuration(intro.billingPeriod)} Free Trial"
                    } else {
                        "Intro ${intro.formattedPrice}"
                    }
                }

                offers += SubscriptionPlanOffer(
                    key = "${product.productId}:$basePlanId:${chosen.offerToken.take(12)}",
                    productId = product.productId,
                    basePlanId = basePlanId,
                    offerToken = chosen.offerToken,
                    title = title,
                    formattedPrice = recurringPhase.formattedPrice,
                    periodLabel = period,
                    introBadge = introBadge,
                    isBestValue = isYearly,
                    productDetails = product
                )
            }
        }
        return offers.sortedByDescending { it.isBestValue }
    }

    private fun queryActiveSubscriptions(userTriggered: Boolean) {
        val client = billingClient ?: return
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        runCatching {
            client.queryPurchasesAsync(params) { billingResult, purchases ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    handlePurchases(purchases, userTriggered = userTriggered)
                } else if (userTriggered) {
                    _state.update {
                        it.copy(statusMessage = "Could not check Play Store purchases (${billingResult.responseCode}).")
                    }
                }
            }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        _state.update { it.copy(isPurchasing = false) }
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    handlePurchases(purchases, userTriggered = true)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase cancelled") }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                queryActiveSubscriptions(userTriggered = true)
            }
            else -> {
                _state.update {
                    it.copy(
                        statusMessage = billingResult.debugMessage.ifBlank {
                            "Google Play Billing unavailable (code ${billingResult.responseCode})"
                        }
                    )
                }
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>, userTriggered: Boolean) {
        val purchasedSub = purchases.firstOrNull { purchase ->
            purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                purchase.products.any { it in SUBSCRIPTION_PRODUCT_IDS }
        }
        val pendingSub = purchases.firstOrNull { purchase ->
            purchase.purchaseState == Purchase.PurchaseState.PENDING &&
                purchase.products.any { it in SUBSCRIPTION_PRODUCT_IDS }
        }

        if (purchasedSub != null) {
            if (!purchasedSub.isAcknowledged) {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchasedSub.purchaseToken)
                    .build()
                runCatching {
                    billingClient?.acknowledgePurchase(ackParams) { ackResult ->
                        if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                            Log.w(TAG, "Acknowledge failed: ${ackResult.debugMessage}")
                        }
                    }
                }
            }
            val activeId = purchasedSub.products.firstOrNull()
            runCatching {
                prefs.edit()
                    .putBoolean(KEY_IS_PRO, true)
                    .putString(KEY_ACTIVE_PRODUCT, activeId)
                    .apply()
            }
            recomputeProState()
            if (userTriggered) {
                _state.update { it.copy(statusMessage = "AVIBREED Pro is active — all features unlocked!") }
            }
        } else {
            recomputeProState()
            if (userTriggered && !_state.value.isProSubscribed) {
                _state.update {
                    it.copy(
                        isPendingPurchase = pendingSub != null,
                        statusMessage = when {
                            pendingSub != null -> "Payment is pending confirmation from Google Play."
                            else -> "No active Play subscription found on this account."
                        }
                    )
                }
            }
        }
    }

    fun launchPurchase(activity: Activity, offer: SubscriptionPlanOffer) {
        val client = billingClient ?: run {
            _state.update { it.copy(statusMessage = "Google Play Billing unavailable on this device.") }
            return
        }
        val ready = runCatching { client.isReady }.getOrDefault(false)
        if (!ready) {
            _state.update { it.copy(statusMessage = "Connecting to Google Play...") }
            connectIfNeeded()
            return
        }
        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(offer.productDetails)
            .setOfferToken(offer.offerToken)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()
        _state.update { it.copy(isPurchasing = true, statusMessage = null) }
        val result = runCatching { client.launchBillingFlow(activity, flowParams) }.getOrNull()
        if (result == null || result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(
                    isPurchasing = false,
                    statusMessage = result?.debugMessage?.ifBlank { null } ?: "Unable to open Google Play checkout."
                )
            }
        }
    }

    fun openManageSubscriptions(context: Context) {
        val pkg = context.packageName
        val url = "https://play.google.com/store/account/subscriptions?package=$pkg"
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    private fun readablePeriod(isoPeriod: String): String = when (isoPeriod.uppercase()) {
        "P1W" -> "/ week"
        "P1M" -> "/ month"
        "P3M" -> "/ 3 months"
        "P6M" -> "/ 6 months"
        "P1Y" -> "/ year"
        else -> ""
    }

    private fun readableDuration(isoPeriod: String): String = when (isoPeriod.uppercase()) {
        "P3D" -> "3-Day"
        "P7D", "P1W" -> "7-Day"
        "P14D", "P2W" -> "14-Day"
        "P1M" -> "1-Month"
        "P2M", "P60D" -> "2-Month"
        else -> "Intro"
    }

    private fun generateRandomCode(length: Int): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val rnd = SecureRandom()
        return (1..length).map { chars[rnd.nextInt(chars.length)] }.joinToString("")
    }

    companion object {
        private const val TAG = "BillingSubManager"
        private const val PREFS_NAME = "avibreed_billing_prefs"
        private const val KEY_IS_PRO = "is_pro_subscribed"
        private const val KEY_ACTIVE_PRODUCT = "active_sub_product"
        private const val KEY_PRO_PAID_EXPIRES_MS = "pro_paid_expires_ms"
        private const val KEY_TRIAL_START_MS = "pro_trial_start_ms"
        private const val KEY_TRIAL_EXPIRES_MS = "pro_trial_expires_ms"
        private const val KEY_USER_REFERRAL_CODE = "user_referral_code"
        private const val KEY_FRIEND_REFERRAL_APPLIED = "friend_referral_applied"
        private const val KEY_REFERRED_COUNT = "referred_users_count"
        private const val KEY_CLAIMED_BONUS_COUNT = "claimed_bonus_count"
        private const val KEY_REFERRAL_BONUS_EXPIRES_MS = "referral_bonus_expires_ms"
        private const val KEY_LAST_ACTIVE_MS = "last_active_timestamp_ms"

        const val TRIAL_DURATION_DAYS = 60L
        const val INACTIVITY_AUTO_DELETE_DAYS = 60L

        val SUBSCRIPTION_PRODUCT_IDS = listOf(
            "avibreed_pro",
            "avibreed_pro_monthly",
            "avibreed_pro_yearly"
        )

        @Volatile
        private var instance: BillingSubscriptionManager? = null

        fun getInstance(context: Context): BillingSubscriptionManager {
            return instance ?: synchronized(this) {
                instance ?: BillingSubscriptionManager(context).also { instance = it }
            }
        }
    }
}
