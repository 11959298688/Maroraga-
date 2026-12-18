package com.mahoraga.ai.ui

import androidx.compose.runtime.Composable

@Composable
fun SacredHome(
    state: WheelState,
    onOpen: (String) -> Unit
) {
    HomeScreen(
        state = state,
        onOpen = onOpen
    )
}
