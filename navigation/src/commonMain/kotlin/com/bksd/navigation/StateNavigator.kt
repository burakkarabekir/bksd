package com.bksd.navigation

import androidx.appstate.statestore.StateStore
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.bksd.state.OnboardingCompletedKey
import com.bksd.state.PendingDeepLinkKey
import com.bksd.state.Session
import com.bksd.state.SessionKey
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

internal val DOUBLE_TAP_WINDOW = 300.milliseconds

internal class StateNavigator(
    private val stacks: NavStacks,
    private val registry: RouteRegistry,
    private val stateStore: StateStore,
    override val tabs: List<Tab>,
    private val onboardingStart: Route,
    private val authStart: Route,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : Navigator {
    private var lastAcceptedPush: TimeMark? = null

    init {
        require(tabs.isNotEmpty()) { "The main root needs at least one tab" }
    }

    override val root: AppRoot
        get() =
            appRoot(
                onboardingCompleted = stateStore.getState(OnboardingCompletedKey).value,
                session = stateStore.getState(SessionKey).value,
            )

    override val backStack: List<Route> get() = visibleStack()

    override val selectedTab: Tab? get() = tabs.firstOrNull { it.id == stacks.selectedTabId }

    override fun stackOf(tab: Tab): List<Route> = stacks.tabStacks.getValue(tab.id)

    override fun navigate(route: Route): Boolean {
        val stack = visibleStack()
        val refused =
            (route.requiresAuth && stateStore.getState(SessionKey).value is Session.LoggedOut) ||
                stack.lastOrNull() == route ||
                lastAcceptedPush?.let { it.elapsedNow() < DOUBLE_TAP_WINDOW } == true
        if (refused) return false
        stack.add(route)
        lastAcceptedPush = timeSource.markNow()
        return true
    }

    override fun back(): Boolean {
        val stack = visibleStack()
        if (stack.size > 1) {
            stack.removeAt(stack.lastIndex)
            return true
        }
        val startTab = tabs.first()
        if (root == AppRoot.Main && stacks.selectedTabId != startTab.id) {
            stacks.selectedTabId = startTab.id
            return true
        }
        return false
    }

    override fun popUpTo(
        route: Route,
        inclusive: Boolean,
    ): Boolean {
        val stack = visibleStack()
        val index = stack.lastIndexOf(route)
        val keep = if (inclusive) index else index + 1
        if (index < 0 || keep < 1) return false
        Snapshot.withMutableSnapshot { stack.trimTo(keep) }
        return true
    }

    override fun replaceStack(route: Route) {
        Snapshot.withMutableSnapshot { visibleStack().resetTo(listOf(route)) }
    }

    override fun selectTab(tab: Tab) {
        require(tabs.any { it.id == tab.id }) { "Unknown tab ${tab.id}" }
        if (stacks.selectedTabId == tab.id) {
            Snapshot.withMutableSnapshot { stacks.tabStacks.getValue(tab.id).trimTo(1) }
        } else {
            stacks.selectedTabId = tab.id
        }
    }

    override fun handleDeepLink(uri: String): Boolean {
        val target = registry.match(uri) ?: return false
        if (root == AppRoot.Main) {
            show(target)
        } else {
            stateStore.setState(PendingDeepLinkKey, uri)
        }
        return true
    }

    fun onRootChanged(
        previous: AppRoot?,
        current: AppRoot,
    ) {
        if (previous != null && previous != current) reset(previous)
        if (current == AppRoot.Main) replayPendingDeepLink()
    }

    private fun replayPendingDeepLink() {
        val pending = stateStore.getState(PendingDeepLinkKey).value
        if (pending.isEmpty()) return
        stateStore.setState(PendingDeepLinkKey, "")
        registry.match(pending)?.let(::show)
    }

    private fun show(target: List<Route>) {
        val owner = tabs.firstOrNull { it.root == target.first() }
        Snapshot.withMutableSnapshot {
            if (owner != null) {
                stacks.selectedTabId = owner.id
                stacks.tabStacks.getValue(owner.id).resetTo(target)
            } else {
                visibleStack().addAll(target)
            }
        }
    }

    private fun reset(root: AppRoot) {
        Snapshot.withMutableSnapshot {
            when (root) {
                AppRoot.Onboarding -> {
                    stacks.onboarding.resetTo(listOf(onboardingStart))
                }

                AppRoot.Auth -> {
                    stacks.auth.resetTo(listOf(authStart))
                }

                AppRoot.Main -> {
                    tabs.forEach { tab -> stacks.tabStacks.getValue(tab.id).resetTo(listOf(tab.root)) }
                    stacks.selectedTabId = tabs.first().id
                }
            }
        }
    }

    private fun visibleStack(): SnapshotStateList<Route> =
        when (root) {
            AppRoot.Onboarding -> stacks.onboarding
            AppRoot.Auth -> stacks.auth
            AppRoot.Main -> stacks.tabStacks.getValue(stacks.selectedTabId)
        }
}

private fun SnapshotStateList<Route>.trimTo(size: Int) {
    while (this.size > size) removeAt(lastIndex)
}

private fun SnapshotStateList<Route>.resetTo(routes: List<Route>) {
    clear()
    addAll(routes)
}
