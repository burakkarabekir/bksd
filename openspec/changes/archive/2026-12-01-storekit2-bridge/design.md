# Design

`StoreKit2Store(bridge)` wraps each bridge call in `suspendCancellableCoroutine` and resumes only while the continuation is active, so a late callback after cancellation is dropped. Purchases run under a mutex, as in the StoreKit 1 adapter. `StoreKit2Error.toFault(productId)` maps kinds to `StoreFault`; `ProductNotFound` without a product id becomes `Unknown`.

The Swift class conforms to the generated protocol, starts one detached task over `Transaction.updates` in `init` and cancels it in `deinit`. Errors are mapped from `StoreKitError` and `Product.PurchaseError`; anything else is `unknown` with the localized description.

Tests (`StoreKit2StoreTest`, iOS target): products found, a missing id, an error per call, purchase by id, pending, cancelled, product-not-found naming the product, the empty callback, owned purchases.
