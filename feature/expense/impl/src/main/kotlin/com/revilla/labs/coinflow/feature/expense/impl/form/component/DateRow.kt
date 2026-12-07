package com.revilla.labs.coinflow.feature.expense.impl.form.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.expense.impl.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es-PE"))

@Composable
internal fun DateRow(
    date: LocalDate,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val formattedDate = remember(date) { DateFormatter.format(date) }
    FormRow(
        icon = CoinflowIcons.Calendar,
        label = stringResource(R.string.expense_form_date),
        modifier = modifier.clickable(role = Role.Button, onClick = onClick),
    ) {
        Text(
            text = if (isToday) stringResource(R.string.expense_form_date_today, formattedDate) else formattedDate,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@PreviewLightDark
@Composable
private fun DateRowPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            DateRow(
                date = LocalDate.of(2026, 12, 5),
                isToday = true,
                onClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
