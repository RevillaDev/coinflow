package com.revilla.labs.coinflow.feature.budgets.impl.form.component

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.budgets.impl.R

private val BackButtonShape = RoundedCornerShape(14.dp)

@Composable
internal fun BudgetFormTopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(BudgetFormDimensions.TopBarHeight)
                .clip(BackButtonShape)
                .background(MaterialTheme.colorScheme.surface),
        ) {
            Icon(
                imageVector = CoinflowIcons.Back,
                contentDescription = stringResource(R.string.budget_form_back),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .semantics { heading() }
                .weight(1f)
                .padding(end = BudgetFormDimensions.TopBarHeight),
        )
    }
}

@PreviewLightDark
@Composable
private fun BudgetFormTopBarPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BudgetFormTopBar(title = "Nuevo presupuesto", onBack = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
