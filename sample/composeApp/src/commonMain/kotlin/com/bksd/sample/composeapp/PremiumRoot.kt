package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.bksd.foundation.Outcome
import com.bksd.monetization.Product
import com.bksd.monetization.StoreFault
import kotlinx.coroutines.launch

@Composable
internal fun PremiumRoot(
    dependencies: SampleDependencies,
    onBack: () -> Unit,
) {
    val entitlements = dependencies.entitlements
    val active by entitlements.active.collectAsState()
    var product by remember { mutableStateOf<Product?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun run(action: suspend () -> String?) {
        scope.launch {
            busy = true
            message = action()
            busy = false
        }
    }

    LaunchedEffect(entitlements) {
        entitlements.refresh()
        product = (demoStore.products(setOf(PREMIUM_PRODUCT_ID)) as? Outcome.Success)?.value?.firstOrNull()
    }
    PremiumScreen(
        state = PremiumState(product, PREMIUM_ENTITLEMENT in active, busy, message),
        onBuy = { selected ->
            run { entitlements.purchase(selected).describe(success = "Thanks — Premium is active") }
        },
        onRestore = { run { entitlements.refresh().describe(success = "Purchases restored") } },
        onCheckPlatformStore = {
            run {
                when (val result = dependencies.platformStore.products(setOf(PREMIUM_PRODUCT_ID))) {
                    is Outcome.Success -> "The platform store sells ${result.value.first().title}"
                    is Outcome.Failure -> "Platform store: ${result.error.label()}"
                }
            }
        },
        onBack = onBack,
    )
}

private fun Outcome<*, StoreFault>.describe(success: String): String =
    when (this) {
        is Outcome.Success -> success
        is Outcome.Failure -> error.label()
    }

private fun StoreFault.label(): String =
    when (this) {
        is StoreFault.NotAvailable -> "billing unavailable (${message ?: "no details"})"
        StoreFault.Cancelled -> "purchase cancelled"
        is StoreFault.ProductNotFound -> "reachable, but product \"$id\" is not configured"
        StoreFault.AlreadyOwned -> "already owned"
        StoreFault.Network -> "network problem"
        is StoreFault.Unknown -> "error (${message ?: "unknown"})"
    }
