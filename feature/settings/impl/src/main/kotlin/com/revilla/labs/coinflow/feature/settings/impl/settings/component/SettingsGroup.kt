package com.revilla.labs.coinflow.feature.settings.impl.settings.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun SettingsGroup(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SettingsDimensions.GroupTitleSpacing),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { heading() },
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(SettingsDimensions.GroupShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = SettingsDimensions.GroupHorizontalPadding),
            content = content,
        )
    }
}

@PreviewLightDark
@Composable
private fun SettingsGroupPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsGroup(title = "Tus gastos", modifier = Modifier.padding(16.dp)) {
                SettingsRow(
                    icon = CoinflowIcons.Recurring,
                    title = "Gastos fijos",
                    subtitle = "5 activos · S/ 1,494.70 al mes",
                    onClick = {},
                )
            }
        }
    }
}
