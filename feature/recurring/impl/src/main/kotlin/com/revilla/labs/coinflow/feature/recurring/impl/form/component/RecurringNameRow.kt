package com.revilla.labs.coinflow.feature.recurring.impl.form.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.recurring.impl.R

@Composable
internal fun RecurringNameRow(name: String, onNameChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.recurring_form_name)
    val style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
    RecurringFormRow(icon = CoinflowIcons.Note, label = label, modifier = modifier) {
        BasicTextField(
            value = name,
            onValueChange = onNameChange,
            singleLine = true,
            textStyle = style.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = label },
            decorationBox = { field ->
                if (name.isEmpty()) {
                    Text(
                        text = stringResource(R.string.recurring_form_name_placeholder),
                        style = style.copy(fontWeight = FontWeight.Medium),
                        color = CoinflowTheme.extendedColors.mutedContent,
                    )
                }
                field()
            },
        )
    }
}

@PreviewLightDark
@Composable
private fun RecurringNameRowPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            RecurringNameRow(name = "Streaming", onNameChange = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
