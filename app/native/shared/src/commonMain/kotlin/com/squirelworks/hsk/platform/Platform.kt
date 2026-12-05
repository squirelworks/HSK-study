package com.squirelworks.hsk.platform

import androidx.compose.runtime.Composable

@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)

@Composable
expect fun rememberExternalUrlOpener(): (String) -> Unit
