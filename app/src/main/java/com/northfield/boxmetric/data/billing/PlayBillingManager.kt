package com.northfield.boxmetric.data.billing

import android.app.Activity
import android.content.Context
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

enum class ProPlanType(
    val productId: String,
    val productType: String,
    val fallbackPrice: String,
) {
    MONTHLY("boxmetric_pro_monthly", BillingClient.ProductType.SUBS, "$4.99 / mo"),
    YEARLY("boxmetric_pro_yearly", BillingClient.ProductType.SUBS, "$34.99 / yr"),
    LIFETIME("boxmetric_pro_lifetime", BillingClient.ProductType.INAPP, "$59.99"),
}

data class BillingUiState(
    val isPlayProActive: Boolean = false,
    val isBillingConnected: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val activePlanId: String? = null,
    val formattedPrices: Map<String, String> = mapOf(
        ProPlanType.MONTHLY.productId to ProPlanType.MONTHLY.fallbackPrice,
        ProPlanType.YEARLY.productId to ProPlanType.YEARLY.fallbackPrice,
        ProPlanType.LIFETIME.productId to ProPlanType.LIFETIME.fallbackPrice,
    ),
    val statusMessage: String? = null,
)

class PlayBillingManager(
    context: Context,
) {
    private val appContext = context.applicationContext

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val productDetailsCache = mutableMapOf<String, ProductDetails>()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchases(purchases.orEmpty())
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled") }
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = "Billing status: ${billingResult.debugMessage.ifBlank { "Retry later" }}")
                }
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enableAutoServiceReconnection()
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    fun connectAndRefresh() {
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(isBillingConnected = true, statusMessage = null) }
                            queryCatalogAndPurchases()
                        } else {
                            _state.update {
                                it.copy(
                                    isBillingConnected = false,
                                    statusMessage = "Google Play Billing unavailable offline",
                                )
                            }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isBillingConnected = false) }
                    }
                },
            )
        }.onFailure {
            _state.update {
                it.copy(
                    isBillingConnected = false,
                    statusMessage = "Play Store unavailable on this device",
                )
            }
        }
    }

    fun onResumeRefresh() {
        if (billingClient.isReady) {
            queryActivePurchases()
        } else {
            connectAndRefresh()
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            connectAndRefresh()
            return
        }
        queryActivePurchases()
        _state.update { it.copy(statusMessage = "Checked Google Play purchase history") }
    }

    fun launchPurchase(
        activity: Activity,
        plan: ProPlanType,
    ) {
        val details = productDetailsCache[plan.productId]
        if (!billingClient.isReady || details == null) {
            connectAndRefresh()
            _state.update {
                it.copy(statusMessage = "Play catalog not ready yet — connect to Google Play or use Test Pro Preview")
            }
            return
        }

        val itemParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (plan.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                itemParamsBuilder.setOfferToken(offerToken)
            }
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(itemParamsBuilder.build()))
            .build()

        billingClient.launchBillingFlow(activity, flowParams)
    }

    private fun queryCatalogAndPurchases() {
        queryProducts(
            BillingClient.ProductType.SUBS,
            listOf(ProPlanType.MONTHLY.productId, ProPlanType.YEARLY.productId),
        )
        queryProducts(BillingClient.ProductType.INAPP, listOf(ProPlanType.LIFETIME.productId))
        queryActivePurchases()
    }

    private fun queryProducts(
        productType: String,
        productIds: List<String>,
    ) {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                productIds.map { id ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(id)
                        .setProductType(productType)
                        .build()
                },
            )
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val fetched = productDetailsResult.productDetailsList
                val updatedPrices = _state.value.formattedPrices.toMutableMap()
                fetched.forEach { details ->
                    productDetailsCache[details.productId] = details
                    val price = if (productType == BillingClient.ProductType.SUBS) {
                        details.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.firstOrNull()
                            ?.formattedPrice
                    } else {
                        details.oneTimePurchaseOfferDetails?.formattedPrice
                    }
                    if (!price.isNullOrBlank()) {
                        updatedPrices[details.productId] = price
                    }
                }
                _state.update { it.copy(formattedPrices = updatedPrices) }
            }
        }
    }

    private fun queryActivePurchases() {
        val accumulated = mutableListOf<Purchase>()
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { subsRes, subsList ->
            if (subsRes.responseCode == BillingClient.BillingResponseCode.OK) {
                accumulated += subsList
            }
            val inappParams = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
            billingClient.queryPurchasesAsync(inappParams) { inappRes, inappList ->
                if (inappRes.responseCode == BillingClient.BillingResponseCode.OK) {
                    accumulated += inappList
                }
                handlePurchases(accumulated)
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        var proUnlocked = false
        var pendingFound = false
        var activeId: String? = null

        for (purchase in purchases) {
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    proUnlocked = true
                    activeId = purchase.products.firstOrNull() ?: activeId
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) { /* handled asynchronously */ }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pendingFound = true
                }
            }
        }

        _state.update {
            it.copy(
                isPlayProActive = proUnlocked,
                hasPendingPurchase = pendingFound,
                activePlanId = activeId,
            )
        }
    }

    fun endConnection() {
        runCatching { billingClient.endConnection() }
    }
}
