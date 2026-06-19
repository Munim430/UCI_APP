package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.UciBackground

/**
 * A standard, high-fidelity screen scaffold for UCI screens.
 * Enforces standard 20dp horizontal screen margins, safe area drawing (status bar insets),
 * and standard aesthetic background globally.
 */
@Composable
fun UciScreenScaffold(
    modifier: Modifier = Modifier,
    containerColor: Color = UciBackground,
    applyStatusBarPadding: Boolean = true,
    applyHorizontalMargin: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(containerColor)
            .then(
                if (applyStatusBarPadding) Modifier.statusBarsPadding() else Modifier
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (applyHorizontalMargin) Modifier.padding(horizontal = 20.dp) else Modifier
                )
        ) {
            content()
        }
    }
}
