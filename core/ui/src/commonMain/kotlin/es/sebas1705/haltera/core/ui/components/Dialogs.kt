package es.sebas1705.haltera.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import es.sebas1705.haltera.core.ui.resources.Res
import es.sebas1705.haltera.core.ui.resources.close
import es.sebas1705.haltera.core.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/**
 * A yes/no question: [title], an optional [text], the [confirmLabel] action and [dismissLabel]. A [destructive]
 * confirmation (delete, discard) is drawn in the error colour. [onConfirm] does not close the dialog by itself;
 * the caller's state does.
 */
@Composable
fun ConfirmDialog(
    title: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    destructive: Boolean = false,
    confirmEnabled: Boolean = true,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = { Text(title) },
        text = text?.let { { Text(it) } },
        confirmButton = {
            AppTextButton(
                onClick = onConfirm,
                enabled = confirmEnabled,
                colors = if (destructive) {
                    ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                } else {
                    appTextButtonColors()
                },
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            // Next to a red action, an orange "Cancel" reads as a second warning: keep it neutral.
            AppTextButton(
                onClick = onDismiss,
                colors = if (destructive) {
                    ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                } else {
                    appTextButtonColors()
                },
            ) { Text(dismissLabel) }
        },
    )
}

/** An explanation with a single "Close": how a number is calculated, what a setting does. The body scrolls. */
@Composable
fun InfoDialog(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = { Text(title) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                content = content,
            )
        },
        confirmButton = { AppTextButton(onClick = onDismiss) { Text(stringResource(Res.string.close)) } },
    )
}
