package com.bksd.monetization

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.bksd.foundation.Outcome
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import com.android.billingclient.api.Purchase as PlayPurchase

/** A [Store] on Google Play Billing; purchases launch from [currentActivity]. */
public fun playStore(
    context: Context,
    currentActivity: () -> Activity?,
): Store = PlayStore(context.applicationContext, currentActivity)

private val productTypes = listOf(BillingClient.ProductType.INAPP, BillingClient.ProductType.SUBS)

internal class PlayStore(
    context: Context,
    private val currentActivity: () -> Activity?,
) : Store {
    private val connection = Mutex()
    private val purchasing = Mutex()
    private val details = ConcurrentHashMap<String, ProductDetails>()

    @Volatile
    private var pendingPurchase: CompletableDeferred<Pair<BillingResult, List<PlayPurchase>?>>? = null

    private val client =
        BillingClient
            .newBuilder(context)
            .setListener { result, purchases -> pendingPurchase?.complete(result to purchases) }
            .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
            .enableAutoServiceReconnection()
            .build()

    override suspend fun products(ids: Set<String>): Outcome<List<Product>, StoreFault> {
        connect()?.let { return Outcome.Failure(it) }
        val found = mutableListOf<ProductDetails>()
        for (type in productTypes) {
            val params =
                QueryProductDetailsParams
                    .newBuilder()
                    .setProductList(
                        ids.map {
                            QueryProductDetailsParams.Product
                                .newBuilder()
                                .setProductId(it)
                                .setProductType(type)
                                .build()
                        },
                    ).build()
            val (result, list) =
                suspendCancellableCoroutine { continuation ->
                    client.queryProductDetailsAsync(params) { r, d -> continuation.resume(r to d.productDetailsList) }
                }
            billingFault(result.responseCode, result.debugMessage)?.let { return Outcome.Failure(it) }
            found += list
        }
        found.forEach { details[it.productId] = it }
        ids
            .firstOrNull { id ->
                found.none { it.productId == id }
            }?.let { return Outcome.Failure(StoreFault.ProductNotFound(it)) }
        return Outcome.Success(found.map { it.toProduct() })
    }

    override suspend fun purchase(product: Product): Outcome<Purchase, StoreFault> {
        connect()?.let { return Outcome.Failure(it) }
        val activity =
            currentActivity()
                ?: return Outcome.Failure(StoreFault.NotAvailable("No activity to show the purchase sheet"))
        val productDetails =
            details[product.id] ?: run {
                val lookup = products(setOf(product.id))
                if (lookup is Outcome.Failure) return lookup
                details[product.id]
            } ?: return Outcome.Failure(StoreFault.ProductNotFound(product.id))
        val flowParams = billingFlow(productDetails)
        return purchasing.withLock {
            val waiting = CompletableDeferred<Pair<BillingResult, List<PlayPurchase>?>>()
            pendingPurchase = waiting
            try {
                val launch =
                    suspendCancellableCoroutine { continuation ->
                        activity.runOnUiThread { continuation.resume(client.launchBillingFlow(activity, flowParams)) }
                    }
                billingFault(launch.responseCode, launch.debugMessage)?.let { return@withLock Outcome.Failure(it) }
                val (result, purchases) = waiting.await()
                billingFault(result.responseCode, result.debugMessage)?.let { return@withLock Outcome.Failure(it) }
                val purchase =
                    purchases?.firstOrNull { product.id in it.products }
                        ?: return@withLock Outcome.Failure(StoreFault.Unknown("The store returned no purchase"))
                acknowledgeIfNeeded(purchase)
                Outcome.Success(purchase.toModels().first { it.productId == product.id })
            } finally {
                pendingPurchase = null
            }
        }
    }

    override suspend fun ownedPurchases(): Outcome<List<Purchase>, StoreFault> {
        connect()?.let { return Outcome.Failure(it) }
        val owned = mutableListOf<Purchase>()
        for (type in productTypes) {
            val (result, purchases) =
                suspendCancellableCoroutine { continuation ->
                    client.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(type).build()) { r, p ->
                        continuation.resume(r to p)
                    }
                }
            billingFault(result.responseCode, result.debugMessage)?.let { return Outcome.Failure(it) }
            purchases.forEach { acknowledgeIfNeeded(it) }
            owned += purchases.flatMap { it.toModels() }
        }
        return Outcome.Success(owned)
    }

    private suspend fun connect(): StoreFault? =
        connection.withLock {
            if (client.isReady) return@withLock null
            suspendCancellableCoroutine { continuation ->
                val resumed = AtomicBoolean(false)
                client.startConnection(
                    object : BillingClientStateListener {
                        override fun onBillingSetupFinished(result: BillingResult) {
                            if (resumed.compareAndSet(
                                    false,
                                    true,
                                )
                            ) {
                                continuation.resume(billingFault(result.responseCode, result.debugMessage))
                            }
                        }

                        override fun onBillingServiceDisconnected() = Unit
                    },
                )
            }
        }

    private suspend fun acknowledgeIfNeeded(purchase: PlayPurchase) {
        if (purchase.purchaseState != PlayPurchase.PurchaseState.PURCHASED || purchase.isAcknowledged) return
        val params = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()
        suspendCancellableCoroutine { continuation -> client.acknowledgePurchase(params) { continuation.resume(Unit) } }
    }

    private fun billingFlow(productDetails: ProductDetails): BillingFlowParams {
        val params =
            BillingFlowParams.ProductDetailsParams
                .newBuilder()
                .setProductDetails(productDetails)
                .apply {
                    productDetails.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.offerToken
                        ?.let(::setOfferToken)
                }.build()
        return BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(params)).build()
    }
}

private fun ProductDetails.toProduct(): Product =
    Product(
        id = productId,
        type = if (productType == BillingClient.ProductType.SUBS) ProductType.Subscription else ProductType.OneTime,
        title = name,
        description = description,
        price =
            oneTimePurchaseOfferDetails?.formattedPrice
                ?: subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
                ?: "",
    )

private fun PlayPurchase.toModels(): List<Purchase> {
    val state =
        when (purchaseState) {
            PlayPurchase.PurchaseState.PURCHASED -> PurchaseState.Purchased
            PlayPurchase.PurchaseState.PENDING -> PurchaseState.Pending
            else -> return emptyList()
        }
    return products.map { Purchase(productId = it, token = purchaseToken, state = state) }
}
