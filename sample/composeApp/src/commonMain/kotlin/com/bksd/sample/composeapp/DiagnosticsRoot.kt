package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.bksd.foundation.Outcome
import com.bksd.notifications.NotificationFault
import com.bksd.notifications.PushRegistration
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private const val PUSH_IDLE = "Runs a data message through the push path"
private const val SECURE_IDLE = "Writes, reads back and removes a secret"

private val samplePushData =
    mapOf(
        "id" to "sample-push",
        "title" to "Powder Canister is on sale",
        "body" to "Tap to see the product",
        "deep_link" to "bksd://product/3",
    )

@Composable
internal fun DiagnosticsRoot(
    dependencies: SampleDependencies,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val registration by dependencies.push.registration.collectAsState()
    val lastAction by dependencies.lastNotificationAction.collectAsState()
    var pushLabel by remember { mutableStateOf(PUSH_IDLE) }
    var secureLabel by remember { mutableStateOf(SECURE_IDLE) }
    DiagnosticsScreen(
        registrationLabel = registrationLabel(registration),
        pushLabel = pushLabel,
        onSimulatePush = {
            scope.launch {
                pushLabel =
                    when (val result = dependencies.push.onMessage(samplePushData)) {
                        is Outcome.Success -> {
                            if (result.value) "Shown — tap the notification" else "Nothing to show"
                        }

                        is Outcome.Failure -> {
                            if (result.error == NotificationFault.NotPermitted) {
                                "Allow notifications first"
                            } else {
                                "Couldn't show it"
                            }
                        }
                    }
            }
        },
        secureLabel = secureLabel,
        onCheckSecureStorage = {
            scope.launch {
                secureLabel = "Checking…"
                secureLabel = secureStorageCheck(dependencies.secureStorage, secret = "check-${Random.nextInt()}")
            }
        },
        actionLabel = lastAction,
        humLabel =
            if (dependencies.haptics.supportsHum) "Supported on this device" else "Not supported on this device",
        onPlayHaptic = { effect -> dependencies.haptics.play(effect) },
        onHum = {
            scope.launch {
                dependencies.haptics.startHum()
                delay(HUM_DEMO_MILLIS)
                dependencies.haptics.stopHum()
            }
        },
        onBack = onBack,
    )
}

private fun registrationLabel(registration: PushRegistration): String =
    when (registration) {
        PushRegistration.None -> "No token yet"
        is PushRegistration.Registered -> "Token ${registration.token.take(TOKEN_PREVIEW_LENGTH)}…"
        is PushRegistration.Failed -> "Not registered: ${registration.message ?: "unknown reason"}"
    }

private const val TOKEN_PREVIEW_LENGTH = 12
private const val HUM_DEMO_MILLIS = 1_000L
