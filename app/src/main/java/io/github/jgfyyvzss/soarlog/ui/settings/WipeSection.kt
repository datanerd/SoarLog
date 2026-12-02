package io.github.jgfyyvzss.soarlog.ui.settings

import android.app.ActivityManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.jgfyyvzss.soarlog.R
import io.github.jgfyyvzss.soarlog.core.WipePuzzle

private enum class WipeStep { NONE, PUZZLE, CONFIRM }

/**
 * Wipe all data: a sum to solve, then a final confirmation, then Android's own clear of the app's data, which
 * closes the app. Nothing is deleted unless both steps were passed.
 */
@Composable
fun WipeSection() {
    val context = LocalContext.current
    var step by rememberSaveable { mutableStateOf(WipeStep.NONE) }
    var a by rememberSaveable { mutableStateOf(0) }
    var b by rememberSaveable { mutableStateOf(0) }
    var answer by rememberSaveable { mutableStateOf("") }
    var wrong by rememberSaveable { mutableStateOf(false) }
    var failed by rememberSaveable { mutableStateOf(false) }

    fun newPuzzle(after: WipePuzzle?) {
        val p = WipePuzzle.next(after)
        a = p.a; b = p.b; answer = ""
    }

    fun cancel() {
        step = WipeStep.NONE; answer = ""; wrong = false
    }

    OutlinedButton(
        onClick = { newPuzzle(null); wrong = false; failed = false; step = WipeStep.PUZZLE },
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth(),
    ) { Text(stringResource(R.string.wipe_button)) }
    if (failed) Text(stringResource(R.string.wipe_failed), color = MaterialTheme.colorScheme.error)

    when (step) {
        WipeStep.NONE -> Unit
        WipeStep.PUZZLE -> AlertDialog(
            onDismissRequest = ::cancel,
            title = { Text(stringResource(R.string.wipe_puzzle_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (wrong) Text(stringResource(R.string.wipe_puzzle_wrong), color = MaterialTheme.colorScheme.error)
                    Text(stringResource(R.string.wipe_puzzle_question, a, b))
                    OutlinedTextField(
                        answer, { answer = it },
                        label = { Text(stringResource(R.string.wipe_puzzle_answer)) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val p = WipePuzzle(a, b)
                    if (p.accepts(answer)) {
                        wrong = false; answer = ""; step = WipeStep.CONFIRM
                    } else {
                        wrong = true; newPuzzle(p)
                    }
                }) { Text(stringResource(R.string.wipe_puzzle_check)) }
            },
            dismissButton = { TextButton(onClick = ::cancel) { Text(stringResource(R.string.common_cancel)) } },
        )
        WipeStep.CONFIRM -> AlertDialog(
            onDismissRequest = ::cancel,
            title = { Text(stringResource(R.string.wipe_confirm_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.wipe_confirm_everything))
                    Text(stringResource(R.string.wipe_confirm_backups))
                    Text(stringResource(R.string.wipe_confirm_auto_backup))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { if (!wipeAppData(context)) { failed = true; cancel() } },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(R.string.wipe_confirm_button)) }
            },
            dismissButton = { TextButton(onClick = ::cancel) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
}

/** Android's clear of the app's data, as in the device settings; the app is closed when it succeeds. */
private fun wipeAppData(context: Context): Boolean =
    context.getSystemService(ActivityManager::class.java)?.clearApplicationUserData() ?: false
