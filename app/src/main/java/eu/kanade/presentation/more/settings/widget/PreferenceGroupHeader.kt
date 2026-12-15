package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.theme.KomoriType
import tachiyomi.presentation.core.theme.KomoriSpacing
import tachiyomi.presentation.core.theme.LocalKomoriColors

@Composable
fun PreferenceGroupHeader(title: String, highlighted: Boolean = false) {
    val colors = LocalKomoriColors.current
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .fillMaxWidth()
            .highlightBackground(highlighted)
            .padding(bottom = KomoriSpacing.xs, top = KomoriSpacing.xl),
    ) {
        Text(
            text = title.uppercase(),
            color = colors.live,
            modifier = Modifier.padding(horizontal = PrefsHorizontalPadding),
            style = KomoriType.meta,
        )
    }
}
