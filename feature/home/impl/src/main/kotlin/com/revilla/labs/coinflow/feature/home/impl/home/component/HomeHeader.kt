package com.revilla.labs.coinflow.feature.home.impl.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.home.impl.R
import java.time.YearMonth

private val ButtonShape = RoundedCornerShape(14.dp)

@Composable
internal fun HomeHeader(
    month: YearMonth,
    onMonthSelectorClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.home_month_summary),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = month.displayName(),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )
        }
        IconButton(
            onClick = onMonthSelectorClick,
            modifier = Modifier
                .size(HomeDimensions.IconButtonSize)
                .clip(ButtonShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, ButtonShape),
        ) {
            Icon(
                imageVector = CoinflowIcons.Calendar,
                contentDescription = stringResource(R.string.home_change_month),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun HomeHeaderPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeHeader(month = YearMonth.of(2026, 12), onMonthSelectorClick = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
