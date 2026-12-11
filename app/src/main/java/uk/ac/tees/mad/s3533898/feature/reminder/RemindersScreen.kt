package uk.ac.tees.mad.s3533898.feature.reminder

import androidx.compose.material.icons.filled.NotificationsNone
import uk.ac.tees.mad.s3533898.core.ui.LoadingState
import uk.ac.tees.mad.s3533898.core.ui.StatusMessage

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import uk.ac.tees.mad.s3533898.core.di.MediMateViewModelFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import uk.ac.tees.mad.s3533898.data.local.entity.ReminderEntity
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class, ExperimentalLayoutApi::class)
@Composable
fun RemindersScreen(
    onBack: () -> Unit,
    viewModel: ReminderViewModel = viewModel(factory = MediMateViewModelFactory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val notifPermission =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            rememberPermissionState(Manifest.permission.POST_NOTIFICATIONS) else null

    fun pickTime(onPicked: (Int, Int) -> Unit) {
        val now = Calendar.getInstance()
        TimePickerDialog(
            context,
            { _, h, m -> onPicked(h, m) },
            now.get(Calendar.HOUR_OF_DAY),
            now.get(Calendar.MINUTE),
            true
        ).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reminders") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (state.isLoading) {
                LoadingState("Loading your reminders…")
            } else if (state.items.isEmpty()) {
                StatusMessage(
                    icon = Icons.Filled.NotificationsNone,
                    title = "No medicines yet",
                    message = "Add a medicine first, then set reminder times for it here.",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (notifPermission != null && !notifPermission.status.isGranted) {
                        item {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp)) {
                                    Text("Allow notifications so reminders can alert you.")
                                    Button(
                                        onClick = { notifPermission.launchPermissionRequest() },
                                        modifier = Modifier.padding(top = 8.dp)
                                    ) { Text("Enable notifications") }
                                }
                            }
                        }
                    }
                    items(state.items, key = { it.medicine.id }) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text(item.medicine.name, style = MaterialTheme.typography.titleLarge)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    item.reminders.forEach { r ->
                                        AssistChip(
                                            onClick = { viewModel.deleteReminder(r) },
                                            label = { Text(formatTime(r)) },
                                            trailingIcon = {
                                                Icon(
                                                    Icons.Filled.Close,
                                                    contentDescription = "Remove",
                                                    modifier = Modifier.padding(start = 2.dp)
                                                )
                                            }
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        pickTime { h, m -> viewModel.addReminder(item.medicine.id, h, m) }
                                    }
                                ) { Text("+ Add reminder time") }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime(r: ReminderEntity): String =
    String.format("%02d:%02d", r.hour, r.minute)
