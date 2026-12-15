package tachiyomi.presentation.core.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Accent used for "this filter/state is active". Derived from the theme, never a literal. */
val ColorScheme.active: Color
    @Composable
    get() = MaterialTheme.colorScheme.primary
