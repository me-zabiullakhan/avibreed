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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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

data class SubscriptionUiState(
    val isBillingReady: Boolean = false,
    val isLoadingPlans: Boolean = false,
    val isPurchasing: Boolean = false,
    val isProSubscribed: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val activeProductId: String? = null,
    val offers: List<SubscriptionPlanOffer> = emptyList(),
    val statusMessage: String? = null,
)

/**
 * Manages Google Play Billing subscriptions for AVIBREED Pro (ad-free & pro tools).
 *
 * Expected Play Console subscription IDs (create one or more in Play Console -> Subscriptions):
 * - "avibreed_pro" (recommended: add base plans such as "monthly" and "annual")
 * - "avibreed_pro_monthly"
 * - "avibreed_pro_yearly"
 */
class BillingSubscriptionManager private constructor(context: Context) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(
        SubscriptionUiState(
            isProSubscribed = prefs.getBoolean(KEY_IS_PRO, false),
            activeProductId = prefs.getString(KEY_ACTIVE_PRODUCT, null)
        )
    )
    val state: StateFlow<SubscriptionUiState> = _state.asStateFlow()

    private var isConnecting = false

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .build()

    init {
        connectIfNeeded()
    }

    fun connectIfNeeded() {
        if (billingClient.isReady || isConnecting) {
            if (billingClient.isReady) {
                refreshPurchasesAndProducts()
            }
            return
        }
        isConnecting = true
        _state.update { it.copy(isLoadingPlans = true) }
        billingClient.startConnection(object : BillingClientStateListener {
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
    }

    fun refreshPurchasesAndProducts() {
        if (!billingClient.isReady) {
            connectIfNeeded()
            return
        }
        queryActiveSubscriptions(userTriggered = false)
        querySubscriptionOffers()
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            _state.update { it.copy(statusMessage = "Connecting to Google Play Billing...") }
            connectIfNeeded()
            return
        }
        queryActiveSubscriptions(userTriggered = true)
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    private fun querySubscriptionOffers() {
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

        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
                _state.update {
                    it.copy(
                        isLoadingPlans = false,
                        statusMessage = "Unable to load Play Store plans (${billingResult.debugMessage.ifBlank { "error ${billingResult.responseCode}" }})"
                    )
                }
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
    }

    private fun buildOfferList(detailsList: List<ProductDetails>): List<SubscriptionPlanOffer> {
        val offers = mutableListOf<SubscriptionPlanOffer>()
        detailsList.forEach { product ->
            val subOffers = product.subscriptionOfferDetails.orEmpty()
            // Deduplicate by basePlanId, preferring introductory/trial offers when eligible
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
                    recurringPhase.billingPeriod.contains("M", ignoreCase = true) -> "AVIBREED Pro · Monthly"
                    recurringPhase.billingPeriod.contains("W", ignoreCase = true) -> "AVIBREED Pro · Weekly"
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
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchases(purchases, userTriggered = userTriggered)
            } else if (userTriggered) {
                _state.update {
                    it.copy(statusMessage = "Could not check Play Store purchases (${billingResult.responseCode}).")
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
                billingClient.acknowledgePurchase(ackParams) { ackResult ->
                    if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                        Log.w(TAG, "Acknowledge failed: ${ackResult.debugMessage}")
                    }
                }
            }
            val activeId = purchasedSub.products.firstOrNull()
            prefs.edit()
                .putBoolean(KEY_IS_PRO, true)
                .putString(KEY_ACTIVE_PRODUCT, activeId)
                .apply()
            _state.update {
                it.copy(
                    isProSubscribed = true,
                    isPendingPurchase = false,
                    activeProductId = activeId,
                    statusMessage = if (userTriggered) "AVIBREED Pro is active — ads removed!" else it.statusMessage
                )
            }
        } else {
            prefs.edit()
                .putBoolean(KEY_IS_PRO, false)
                .remove(KEY_ACTIVE_PRODUCT)
                .apply()
            _state.update {
                it.copy(
                    isProSubscribed = false,
                    isPendingPurchase = pendingSub != null,
                    activeProductId = null,
                    statusMessage = when {
                        pendingSub != null -> "Payment is pending confirmation from Google Play."
                        userTriggered -> "No active subscription found on this Google Play account."
                        else -> it.statusMessage
                    }
                )
            }
        }
    }

    fun launchPurchase(activity: Activity, offer: SubscriptionPlanOffer) {
        if (!billingClient.isReady) {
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
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(
                    isPurchasing = false,
                    statusMessage = result.debugMessage.ifBlank { "Unable to open Google Play checkout." }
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
        else -> "Intro"
    }

    companion object {
        private const val TAG = "BillingSubManager"
        private const val PREFS_NAME = "avibreed_billing_prefs"
        private const val KEY_IS_PRO = "is_pro_subscribed"
        private const val KEY_ACTIVE_PRODUCT = "active_sub_product"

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
