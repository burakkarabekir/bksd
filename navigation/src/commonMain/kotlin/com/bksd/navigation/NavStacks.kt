package com.bksd.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.toMutableStateList
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

internal class NavStacks(
    val onboarding: SnapshotStateList<Route>,
    val auth: SnapshotStateList<Route>,
    val tabStacks: SnapshotStateMap<String, SnapshotStateList<Route>>,
    selectedTabId: String,
) {
    var selectedTabId by mutableStateOf(selectedTabId)

    fun reconcile(tabs: List<Tab>) {
        tabs.forEach { tab ->
            if (tabStacks[tab.id].isNullOrEmpty()) tabStacks[tab.id] = mutableStateListOf(tab.root)
        }
        tabStacks.keys.filter { id -> tabs.none { it.id == id } }.forEach { tabStacks.remove(it) }
        if (tabs.none { it.id == selectedTabId }) selectedTabId = tabs.first().id
    }

    companion object {
        fun initial(
            onboardingStart: Route,
            authStart: Route,
            tabs: List<Tab>,
        ): NavStacks =
            NavStacks(
                onboarding = mutableStateListOf(onboardingStart),
                auth = mutableStateListOf(authStart),
                tabStacks = mutableStateMapOf(*tabs.map { it.id to mutableStateListOf(it.root) }.toTypedArray()),
                selectedTabId = tabs.first().id,
            )
    }
}

@Serializable
private class NavStacksSurrogate(
    val onboarding: List<Route>,
    val auth: List<Route>,
    val tabStacks: Map<String, List<Route>>,
    val selectedTabId: String,
)

internal object NavStacksSerializer : KSerializer<NavStacks> {
    override val descriptor: SerialDescriptor = NavStacksSurrogate.serializer().descriptor

    override fun serialize(
        encoder: Encoder,
        value: NavStacks,
    ) {
        val surrogate =
            NavStacksSurrogate(
                onboarding = value.onboarding.toList(),
                auth = value.auth.toList(),
                tabStacks = value.tabStacks.mapValues { (_, stack) -> stack.toList() },
                selectedTabId = value.selectedTabId,
            )
        encoder.encodeSerializableValue(NavStacksSurrogate.serializer(), surrogate)
    }

    override fun deserialize(decoder: Decoder): NavStacks {
        val surrogate = decoder.decodeSerializableValue(NavStacksSurrogate.serializer())
        return NavStacks(
            onboarding = surrogate.onboarding.toMutableStateList(),
            auth = surrogate.auth.toMutableStateList(),
            tabStacks =
                mutableStateMapOf(
                    *surrogate.tabStacks.map { (id, stack) -> id to stack.toMutableStateList() }.toTypedArray(),
                ),
            selectedTabId = surrogate.selectedTabId,
        )
    }
}
