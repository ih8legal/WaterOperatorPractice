package io.github.ih8legal.waterprep.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.ih8legal.waterprep.StudyModel
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private const val EVENING = 19 * 60

@Composable
fun ReminderPanel(model: StudyModel) {
    val context = LocalContext.current
    var picking by rememberSaveable { mutableStateOf(false) }
    val minute = model.saved.reminder
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { model.refresh() }
    Panel {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Daily reminder", style = MaterialTheme.typography.bodyLarge)
                Text(
                    if (minute == null) "Off" else "Every day at ${clock(minute, DateFormat.is24HourFormat(context))}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (minute != null) TextButton({ picking = true }) { Text("Change time") }
            Switch(
                checked = minute != null,
                onCheckedChange = { on -> if (on) picking = true else model.setReminder(null) },
                modifier = Modifier.semantics { contentDescription = "Daily reminder" },
            )
        }
        if (minute != null && !model.remindersAllowed) {
            Text("Your phone is blocking this app's notifications.", color = MaterialTheme.colorScheme.error)
            TextButton({
                context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
            }) { Text("Allow them") }
        }
    }
    if (picking) {
        PickTime(minute ?: EVENING, onClose = { picking = false }) {
            model.setReminder(it)
            picking = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !model.remindersAllowed) ask.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

private fun clock(minute: Int, whole: Boolean) =
    LocalTime.of(minute / 60, minute % 60).format(DateTimeFormatter.ofPattern(if (whole) "HH:mm" else "h:mm a"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PickTime(start: Int, onClose: () -> Unit, onPick: (Int) -> Unit) {
    val state = rememberTimePickerState(start / 60, start % 60, DateFormat.is24HourFormat(LocalContext.current))
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Remind me at") },
        text = { Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) { TimePicker(state) } },
        confirmButton = { TextButton({ onPick(state.hour * 60 + state.minute) }) { Text("Save time") } },
        dismissButton = { TextButton(onClose) { Text("Cancel") } },
    )
}
