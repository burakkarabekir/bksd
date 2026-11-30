package com.bksd.navigation.ui

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.contains
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.OverlayScene
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import com.bksd.design.tokens.MotionTokens

/**
 * Renders entries marked with [sheet] as token-styled bottom sheets over the previous
 * screen: scrim tap, dragging down past the threshold or back dismisses them.
 */
public class SheetSceneStrategy<T : Any> : SceneStrategy<T> {
    private val states = mutableMapOf<Any, SheetState>()

    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val last = entries.lastOrNull() ?: return null
        if (SheetKey !in last.metadata) return null
        val state = states.getOrPut(last.contentKey) { SheetState() }
        return SheetScene(
            key = last.contentKey,
            entry = last,
            previousEntries = entries.dropLast(1),
            state = state,
            onBack = onBack,
            onRemoved = { states.remove(last.contentKey) },
        )
    }

    public companion object {
        internal object SheetKey : NavMetadataKey<Unit>

        /** Entry metadata that shows the entry as a bottom sheet. */
        public fun sheet(): Map<String, Any> = metadata { put(SheetKey, Unit) }
    }
}

internal class SheetScene<T : Any>(
    override val key: Any,
    private val entry: NavEntry<T>,
    override val previousEntries: List<NavEntry<T>>,
    private val state: SheetState,
    private val onBack: () -> Unit,
    private val onRemoved: () -> Unit,
) : OverlayScene<T> {
    private var motion: MotionTokens? = null

    override val entries: List<NavEntry<T>> = listOf(entry)
    override val overlaidEntries: List<NavEntry<T>> get() = previousEntries

    override val content: @Composable () -> Unit = {
        motion = com.bksd.design.tokens.Tokens.motion
        SheetContainer(state = state, onDismiss = onBack) { entry.Content() }
    }

    override suspend fun onRemove() {
        motion?.let { state.hide(it) }
        onRemoved()
    }

    override fun equals(other: Any?): Boolean =
        other is SheetScene<*> && key == other.key && entry == other.entry && previousEntries == other.previousEntries

    override fun hashCode(): Int = (key.hashCode() * 31 + entry.hashCode()) * 31 + previousEntries.hashCode()
}
