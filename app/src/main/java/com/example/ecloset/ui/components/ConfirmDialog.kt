package com.example.ecloset.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import com.example.ecloset.R

@Composable
fun ConfirmDialog(
	title: String,
	message: String,
	confirmText: String = stringResource(R.string.confirm_prompt),
	cancelText: String = stringResource(R.string.decline_prompt),
	onConfirm: () -> Unit,
	onCancel: () -> Unit,
	onDismiss: () -> Unit = onCancel
) {
	AlertDialog(
		onDismissRequest = onDismiss,
		modifier = Modifier,
		properties = DialogProperties(
			dismissOnBackPress = true,
			dismissOnClickOutside = true
		),
		title = {
			Text(text = title)
		},
		text = {
			Text(text = message)
		},
		confirmButton = {
			TextButton(onClick = onConfirm) {
				Text(confirmText)
			}
		},
		dismissButton = {
			TextButton(onClick = onCancel) {
				Text(cancelText)
			}
		}
	)
}
