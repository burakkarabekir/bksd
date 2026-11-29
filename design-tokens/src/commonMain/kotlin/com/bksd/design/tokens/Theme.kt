package com.bksd.design.tokens

import androidx.compose.runtime.Immutable

/** A bksd theme: a complete token set for light and one for dark. */
@Immutable
public class Theme(
    public val light: DesignTokens,
    public val dark: DesignTokens,
)
