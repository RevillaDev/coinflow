package com.revilla.labs.coinflow.feature.settings.impl.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.settings.impl.R

@Composable
internal fun PrivacyNote(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SettingsDimensions.PrivacySpacing),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = CoinflowIcons.Shield,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(SettingsDimensions.PrivacyIconSize),
        )
        Text(
            text = stringResource(R.string.settings_privacy),
            style = MaterialTheme.typography.labelMedium.copy(lineHeight = SettingsDimensions.PrivacyLineHeight),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

@PreviewLightDark
@Composable
private fun PrivacyNotePreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            PrivacyNote(modifier = Modifier.padding(16.dp))
        }
    }
}
