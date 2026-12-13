package scoremate.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import scoremate.app.PlayerName
import scoremate.app.resources.Res
import scoremate.app.resources.bull_off_question
import scoremate.app.resources.cancel
import scoremate.app.text

/** Asks which Side won the Bull-off; one tap on a Player starts the Match. */
@Composable
fun BullOffDialog(names: List<PlayerName>, onWinner: (Int) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.bull_off_question), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                names.forEachIndexed { i, name ->
                    Button(onClick = { onWinner(i) }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text(name.text(), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) } },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    )
}
