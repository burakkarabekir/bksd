package com.bksd.monetization

import com.bksd.foundation.Outcome
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import platform.Foundation.NSError
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle
import platform.StoreKit.SKPayment
import platform.StoreKit.SKPaymentQueue
import platform.StoreKit.SKPaymentTransaction
import platform.StoreKit.SKPaymentTransactionObserverProtocol
import platform.StoreKit.SKPaymentTransactionState
import platform.StoreKit.SKProduct
import platform.StoreKit.SKProductsRequest
import platform.StoreKit.SKProductsRequestDelegateProtocol
import platform.StoreKit.SKProductsResponse
import platform.StoreKit.SKRequest
import platform.darwin.NSObject
import kotlin.coroutines.resume

private val transactionObserver: TransactionObserver by lazy {
    TransactionObserver().also { SKPaymentQueue.defaultQueue().addTransactionObserver(it) }
}

/** A [Store] on StoreKit 1 (StoreKit 2 is Swift-only and cannot be called from Kotlin). */
public fun appStore(): Store = AppStore()

internal class AppStore : Store {
    private val purchasing = Mutex()
    private val requests = mutableSetOf<ProductsDelegate>()
    private val knownProducts = mutableMapOf<String, SKProduct>()

    override suspend fun products(ids: Set<String>): Outcome<List<Product>, StoreFault> {
        if (!SKPaymentQueue.canMakePayments()) {
            return Outcome.Failure(
                StoreFault.NotAvailable("Payments are disabled on this device"),
            )
        }
        val (response, error) =
            suspendCancellableCoroutine { continuation ->
                val delegate = ProductsDelegate { response, error -> continuation.resume(response to error) }
                requests += delegate
                delegate.start(ids)
                continuation.invokeOnCancellation { requests -= delegate }
            }
        if (error !=
            null
        ) {
            return Outcome.Failure(storeKitFault(error.code, error.localizedDescription, productId = null))
        }
        val found = response?.products.orEmpty().filterIsInstance<SKProduct>()
        found.forEach { knownProducts[it.productIdentifier] = it }
        ids
            .firstOrNull { id ->
                found.none { it.productIdentifier == id }
            }?.let { return Outcome.Failure(StoreFault.ProductNotFound(it)) }
        return Outcome.Success(found.map { it.toProduct() })
    }

    override suspend fun purchase(product: Product): Outcome<Purchase, StoreFault> {
        val skProduct =
            knownProducts[product.id] ?: run {
                val lookup = products(setOf(product.id))
                if (lookup is Outcome.Failure) return lookup
                knownProducts[product.id]
            } ?: return Outcome.Failure(StoreFault.ProductNotFound(product.id))
        return purchasing.withLock {
            suspendCancellableCoroutine { continuation ->
                transactionObserver.awaitPurchase(product.id, continuation)
                SKPaymentQueue.defaultQueue().addPayment(SKPayment.paymentWithProduct(skProduct))
            }
        }
    }

    override suspend fun ownedPurchases(): Outcome<List<Purchase>, StoreFault> =
        purchasing.withLock {
            suspendCancellableCoroutine { continuation ->
                transactionObserver.awaitRestore(continuation)
                SKPaymentQueue.defaultQueue().restoreCompletedTransactions()
            }
        }

    private fun SKProduct.toProduct(): Product {
        val formatter =
            NSNumberFormatter().apply {
                numberStyle = NSNumberFormatterCurrencyStyle
                locale = priceLocale
            }
        return Product(
            id = productIdentifier,
            type = if (subscriptionPeriod != null) ProductType.Subscription else ProductType.OneTime,
            title = localizedTitle,
            description = localizedDescription,
            price = formatter.stringFromNumber(price).orEmpty(),
        )
    }

    inner class ProductsDelegate(
        private val onDone: (SKProductsResponse?, NSError?) -> Unit,
    ) : NSObject(),
        SKProductsRequestDelegateProtocol {
        private var request: SKProductsRequest? = null

        fun start(ids: Set<String>) {
            val created = SKProductsRequest(productIdentifiers = ids)
            request = created
            created.delegate = this
            created.start()
        }

        override fun productsRequest(
            request: SKProductsRequest,
            didReceiveResponse: SKProductsResponse,
        ) {
            requests -= this
            onDone(didReceiveResponse, null)
        }

        override fun request(
            request: SKRequest,
            didFailWithError: NSError,
        ) {
            requests -= this
            onDone(null, didFailWithError)
        }
    }
}

internal class TransactionObserver :
    NSObject(),
    SKPaymentTransactionObserverProtocol {
    private var purchaseWaiter: Pair<String, CancellableContinuation<Outcome<Purchase, StoreFault>>>? = null
    private var restoreWaiter: CancellableContinuation<Outcome<List<Purchase>, StoreFault>>? = null
    private val restored = mutableListOf<Purchase>()

    fun awaitPurchase(
        productId: String,
        continuation: CancellableContinuation<Outcome<Purchase, StoreFault>>,
    ) {
        purchaseWaiter = productId to continuation
    }

    fun awaitRestore(continuation: CancellableContinuation<Outcome<List<Purchase>, StoreFault>>) {
        restored.clear()
        restoreWaiter = continuation
    }

    override fun paymentQueue(
        queue: SKPaymentQueue,
        updatedTransactions: List<*>,
    ) {
        updatedTransactions.filterIsInstance<SKPaymentTransaction>().forEach { transaction ->
            handle(queue, transaction)
        }
    }

    override fun paymentQueueRestoreCompletedTransactionsFinished(queue: SKPaymentQueue) {
        restoreWaiter?.resume(Outcome.Success(restored.toList()))
        restoreWaiter = null
    }

    override fun paymentQueue(
        queue: SKPaymentQueue,
        restoreCompletedTransactionsFailedWithError: NSError,
    ) {
        val error = restoreCompletedTransactionsFailedWithError
        restoreWaiter?.resume(Outcome.Failure(storeKitFault(error.code, error.localizedDescription, productId = null)))
        restoreWaiter = null
    }

    private fun handle(
        queue: SKPaymentQueue,
        transaction: SKPaymentTransaction,
    ) {
        val productId = transaction.payment.productIdentifier
        when (transaction.transactionState) {
            SKPaymentTransactionState.SKPaymentTransactionStatePurchased -> {
                queue.finishTransaction(transaction)
                completePurchase(
                    productId,
                    Outcome.Success(
                        Purchase(productId, transaction.transactionIdentifier.orEmpty(), PurchaseState.Purchased),
                    ),
                )
            }

            SKPaymentTransactionState.SKPaymentTransactionStateFailed -> {
                queue.finishTransaction(transaction)
                val error = transaction.error
                completePurchase(
                    productId,
                    Outcome.Failure(storeKitFault(error?.code ?: -1, error?.localizedDescription, productId)),
                )
            }

            SKPaymentTransactionState.SKPaymentTransactionStateRestored -> {
                queue.finishTransaction(transaction)
                val token = transaction.originalTransaction?.transactionIdentifier ?: transaction.transactionIdentifier
                restored += Purchase(productId, token.orEmpty(), PurchaseState.Purchased)
            }

            SKPaymentTransactionState.SKPaymentTransactionStateDeferred -> {
                completePurchase(productId, Outcome.Success(Purchase(productId, "", PurchaseState.Pending)))
            }

            else -> {
                Unit
            }
        }
    }

    private fun completePurchase(
        productId: String,
        result: Outcome<Purchase, StoreFault>,
    ) {
        val (waitingFor, continuation) = purchaseWaiter ?: return
        if (waitingFor != productId) return
        purchaseWaiter = null
        continuation.resume(result)
    }
}
