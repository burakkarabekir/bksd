package com.bksd.navigation.ui

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.bksd.design.tokens.Tokens

/**
 * Tags a container whose content differs between two screens of a [NavHost], such as a
 * title set in two text styles or a row that grows into a page. When navigation moves
 * between two screens that both have bounds with an equal [key], the bounds travel from the
 * old place and size to the new on the theme's spatial spring while the old content fades
 * into the new. Use [sharedElement] when the content is the same on both screens.
 * Does nothing outside a [NavHost], in sheet routes, or with reduced motion.
 */
@Composable
public fun Modifier.sharedBounds(key: Any): Modifier {
    val scope = LocalSharedTransitionScope.current
    if (scope == null || Tokens.reduceMotion) return this
    val spring = rememberSharedBoundsSpring()
    val visibility = LocalNavAnimatedContentScope.current
    return with(scope) {
        this@sharedBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key),
            animatedVisibilityScope = visibility,
            boundsTransform = spring,
        )
    }
}

@Preview
@Composable
private fun SharedBoundsPreview() {
    BasicText(text = "Shared", modifier = Modifier.sharedBounds(key = "preview"))
}
