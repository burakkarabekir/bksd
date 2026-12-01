package com.bksd.navigation.ui

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.bksd.design.tokens.Tokens

/**
 * Tags content that looks the same on two screens of a [NavHost], such as an image. When
 * navigation moves between two screens that both show an element with an equal [key], the
 * element travels from its old place to its new one on the theme's spatial spring instead of
 * sliding with its screen. Use [sharedBounds] when the content differs between the screens.
 * Does nothing outside a [NavHost], in sheet routes, or with reduced motion.
 */
@Composable
public fun Modifier.sharedElement(key: Any): Modifier {
    val scope = LocalSharedTransitionScope.current
    if (scope == null || Tokens.reduceMotion) return this
    val spring = rememberSharedBoundsSpring()
    val visibility = LocalNavAnimatedContentScope.current
    return with(scope) {
        this@sharedElement.sharedElement(
            sharedContentState = rememberSharedContentState(key),
            animatedVisibilityScope = visibility,
            boundsTransform = spring,
        )
    }
}

@Preview
@Composable
private fun SharedElementPreview() {
    BasicText(text = "Shared", modifier = Modifier.sharedElement(key = "preview"))
}
