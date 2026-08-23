package com.dangtho.quizeme.core.designsystem.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun VibeDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(text = message, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            VibeTextButton(text = confirmLabel, onClick = onConfirm)
        },
        dismissButton = dismissLabel?.let { label ->
            { VibeTextButton(text = label, onClick = onDismiss) }
        },
        shape = MaterialTheme.shapes.large,
    )
}
