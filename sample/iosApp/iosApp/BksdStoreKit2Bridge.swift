import Foundation
import StoreKit
import SampleComposeApp

typealias BksdBridge = MonetizationStoreKit2Bridge
typealias BksdProduct = MonetizationProduct
typealias BksdProductType = MonetizationProductType
typealias BksdPurchase = MonetizationPurchase
typealias BksdPurchaseState = MonetizationPurchaseState
typealias BksdStoreError = MonetizationStoreKit2Error
typealias BksdStoreErrorKind = MonetizationStoreKit2ErrorKind

@available(iOS 15.0, *)
final class BksdStoreKit2Bridge: BksdBridge {
    private var updates: Task<Void, Never>?

    init() {
        updates = Task.detached {
            for await update in Transaction.updates {
                if case .verified(let transaction) = update {
                    await transaction.finish()
                }
            }
        }
    }

    deinit {
        updates?.cancel()
    }

    func products(ids: Set<String>, onResult: @escaping ([BksdProduct], BksdStoreError?) -> Void) {
        Task {
            do {
                let found = try await StoreKit.Product.products(for: ids)
                onResult(found.map(Self.product), nil)
            } catch {
                onResult([], Self.storeError(error))
            }
        }
    }

    func purchase(productId: String, onResult: @escaping (BksdPurchase?, BksdStoreError?) -> Void) {
        Task {
            do {
                guard let product = try await StoreKit.Product.products(for: [productId]).first else {
                    onResult(nil, BksdStoreError(kind: .productnotfound, message: nil))
                    return
                }
                switch try await product.purchase() {
                case .success(.verified(let transaction)):
                    await transaction.finish()
                    onResult(Self.purchase(transaction), nil)
                case .success(.unverified(_, let error)):
                    onResult(nil, BksdStoreError(kind: .unknown, message: error.localizedDescription))
                case .pending:
                    onResult(BksdPurchase(productId: productId, token: "", state: .pending), nil)
                case .userCancelled:
                    onResult(nil, BksdStoreError(kind: .cancelled, message: nil))
                @unknown default:
                    onResult(nil, BksdStoreError(kind: .unknown, message: nil))
                }
            } catch {
                onResult(nil, Self.storeError(error))
            }
        }
    }

    func ownedPurchases(onResult: @escaping ([BksdPurchase], BksdStoreError?) -> Void) {
        Task {
            var owned: [BksdPurchase] = []
            for await entitlement in Transaction.currentEntitlements {
                if case .verified(let transaction) = entitlement {
                    owned.append(Self.purchase(transaction))
                }
            }
            onResult(owned, nil)
        }
    }

    private static func product(_ product: StoreKit.Product) -> BksdProduct {
        BksdProduct(
            id: product.id,
            type: product.subscription != nil ? BksdProductType.subscription : BksdProductType.onetime,
            title: product.displayName,
            description: product.description,
            price: product.displayPrice
        )
    }

    private static func purchase(_ transaction: Transaction) -> BksdPurchase {
        BksdPurchase(
            productId: transaction.productID,
            token: String(transaction.originalID),
            state: BksdPurchaseState.purchased
        )
    }

    private static func storeError(_ error: Error) -> BksdStoreError {
        let message = error.localizedDescription
        if let storeKitError = error as? StoreKitError {
            switch storeKitError {
            case .userCancelled:
                return BksdStoreError(kind: .cancelled, message: message)
            case .networkError:
                return BksdStoreError(kind: .network, message: message)
            case .notAvailableInStorefront, .notEntitled:
                return BksdStoreError(kind: .notavailable, message: message)
            default:
                return BksdStoreError(kind: .unknown, message: message)
            }
        }
        if let purchaseError = error as? StoreKit.Product.PurchaseError {
            switch purchaseError {
            case .productUnavailable:
                return BksdStoreError(kind: .productnotfound, message: message)
            case .purchaseNotAllowed:
                return BksdStoreError(kind: .notavailable, message: message)
            default:
                return BksdStoreError(kind: .unknown, message: message)
            }
        }
        return BksdStoreError(kind: .unknown, message: message)
    }
}
