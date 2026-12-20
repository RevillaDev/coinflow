package com.revilla.labs.coinflow.feature.recurring.impl.form.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.recurring.impl.R

@Composable
internal fun PauseResumeButton(isPaused: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        shape = RecurringExpenseFormDimensions.SecondaryButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = modifier.height(RecurringExpenseFormDimensions.SecondaryButtonHeight),
    ) {
        Icon(
            imageVector = if (isPaused) CoinflowIcons.Play else CoinflowIcons.Pause,
            contentDescription = null,
            modifier = Modifier.size(RecurringExpenseFormDimensions.SecondaryButtonIconSize),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(if (isPaused) R.string.recurring_form_resume else R.string.recurring_form_pause),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        )
    }
}

@PreviewLightDark
@Composable
private fun PauseResumeButtonPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            PauseResumeButton(isPaused = false, onClick = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
