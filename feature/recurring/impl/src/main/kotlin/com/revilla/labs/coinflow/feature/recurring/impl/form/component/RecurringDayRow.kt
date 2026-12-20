package com.revilla.labs.coinflow.feature.recurring.impl.form.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.recurring.impl.R

@Composable
internal fun RecurringDayRow(dayOfMonth: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    RecurringFormRow(
        icon = CoinflowIcons.Calendar,
        label = stringResource(R.string.recurring_form_day),
        modifier = modifier
            .clip(RecurringExpenseFormDimensions.RowShape)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        RecurringFormRowValue(text = stringResource(R.string.recurring_form_day_value, dayOfMonth))
    }
}

@PreviewLightDark
@Composable
private fun RecurringDayRowPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            RecurringDayRow(dayOfMonth = 10, onClick = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
