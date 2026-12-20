package com.revilla.labs.coinflow.feature.settings.impl.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.model.RecurringExpensesSummary
import com.revilla.labs.coinflow.core.ui.format.AmountFormatter
import com.revilla.labs.coinflow.feature.settings.impl.R
import com.revilla.labs.coinflow.feature.settings.impl.settings.component.PrivacyNote
import com.revilla.labs.coinflow.feature.settings.impl.settings.component.SettingsDimensions
import com.revilla.labs.coinflow.feature.settings.impl.settings.component.SettingsGroup
import com.revilla.labs.coinflow.feature.settings.impl.settings.component.SettingsRow
import com.revilla.labs.coinflow.feature.settings.impl.settings.component.SettingsTopBar

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(
                start = SettingsDimensions.ScreenHorizontalPadding,
                end = SettingsDimensions.ScreenHorizontalPadding,
                top = SettingsDimensions.ScreenTopPadding,
                bottom = SettingsDimensions.ScreenBottomPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SectionSpacing),
    ) {
        SettingsTopBar(
            title = stringResource(R.string.settings_title),
            onBack = { onAction(SettingsAction.BackClicked) },
        )
        SettingsGroup(title = stringResource(R.string.settings_your_expenses)) {
            SettingsRow(
                icon = CoinflowIcons.Recurring,
                title = stringResource(R.string.settings_recurring_expenses),
                subtitle = if (uiState.isLoading) null else recurringSummaryText(uiState.recurringExpenses),
                onClick = { onAction(SettingsAction.RecurringExpensesClicked) },
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        PrivacyNote()
    }
}

@Composable
private fun recurringSummaryText(summary: RecurringExpensesSummary): String =
    if (summary.activeCount == 0) {
        stringResource(R.string.settings_recurring_empty)
    } else {
        pluralStringResource(
            R.plurals.settings_recurring_summary,
            summary.activeCount,
            summary.activeCount,
            AmountFormatter.format(summary.monthlyTotal),
        )
    }

@PreviewLightDark
@Composable
private fun SettingsScreenPreview() {
    CoinflowTheme {
        SettingsScreen(
            uiState = SettingsUiState(
                recurringExpenses = RecurringExpensesSummary(activeCount = 5, monthlyTotal = Money(149_470)),
                isLoading = false,
            ),
            onAction = {},
        )
    }
}
