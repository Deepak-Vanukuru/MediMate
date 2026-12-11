package uk.ac.tees.mad.s3533898.feature.medicine

import androidx.compose.material.icons.filled.CloudOff
import uk.ac.tees.mad.s3533898.core.ui.LoadingState
import uk.ac.tees.mad.s3533898.core.ui.StatusMessage

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.viewmodel.compose.viewModel
import uk.ac.tees.mad.s3533898.core.di.MediMateViewModelFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineDetailScreen(
    onBack: () -> Unit,
    onAdded: () -> Unit,
    onEdit: (Long) -> Unit,
    onDeleted: () -> Unit,
    viewModel: MedicineDetailViewModel = viewModel(factory = MediMateViewModelFactory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.added) { if (state.added) onAdded() }
    LaunchedEffect(state.deleted) { if (state.deleted) onDeleted() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = { Text(state.title.ifBlank { "Medicine" }) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (state.mode == DetailMode.SAVED) {
                        IconButton(onClick = { onEdit(state.savedMedicineId) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            LoadingState("Loading drug information…", Modifier.padding(padding))
            return@Scaffold
        }

        if (state.mode == DetailMode.EMPTY && state.error != null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StatusMessage(
                    icon = Icons.Filled.CloudOff,
                    title = "Drug information unavailable",
                    message = state.error!!,
                    isError = true,
                    actionLabel = if (viewModel.canRetry) "Try again" else null,
                    onAction = if (viewModel.canRetry) viewModel::retry else null
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (state.subtitle.isNotBlank()) {
                Text(
                    state.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }

            InfoSection("What it's for", state.purpose)
            InfoSection("Dosage & administration", state.dosage)
            InfoSection("Warnings", state.warnings)
            InfoSection("Drug interactions", state.interactions)

            // Medical disclaimer — always visible on drug info (ethical/legal).
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                ),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Text(
                    "This information comes from the US FDA and is for guidance only. " +
                        "It is not medical advice — always consult a pharmacist or doctor.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }

            if (state.mode == DetailMode.PREVIEW) {
                Button(
                    onClick = viewModel::addToMyMedicines,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                ) { Text("Add to my medicines") }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    // Confirm before deleting, the same as on the edit form (Sprint 4 review fix).
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete medicine?") },
            text = { Text("This will remove ${state.title} and its reminders.") },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; viewModel.delete() }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun InfoSection(title: String, body: String?) {
    if (body.isNullOrBlank()) return
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            body.take(1500),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
