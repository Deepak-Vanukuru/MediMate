package uk.ac.tees.mad.s3533898.feature.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.RadioButton
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import uk.ac.tees.mad.s3533898.domain.model.ThemeMode
import androidx.lifecycle.viewmodel.compose.viewModel
import uk.ac.tees.mad.s3533898.core.di.MediMateViewModelFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    onDataWiped: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = MediMateViewModelFactory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val wiped by viewModel.dataWiped.collectAsStateWithLifecycle()
    var showWipeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(wiped) { if (wiped) onDataWiped() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile & settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(state.displayName, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Text("Your data is stored only on this device.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)

            Spacer(Modifier.height(24.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                // The whole row toggles, so it is one large target read as a switch (E2).
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = state.biometricEnabled,
                            onValueChange = viewModel::toggleBiometric,
                            role = Role.Switch
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Biometric unlock", style = MaterialTheme.typography.titleLarge)
                        Text("Use fingerprint / face to open MediMate", style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(checked = state.biometricEnabled, onCheckedChange = null)
                }
            }

            Spacer(Modifier.height(16.dp))
            AppearanceCard(selected = state.themeMode, onSelect = viewModel::setThemeMode)

            Spacer(Modifier.height(16.dp))
            OutlinedButton(onClick = onLoggedOut, modifier = Modifier.fillMaxWidth()) {
                Text("Lock app (log out)")
            }

            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showWipeDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Delete all my data", color = MaterialTheme.colorScheme.error) }

            Spacer(Modifier.height(24.dp))
            Text(
                "MediMate is an information aid and is not a medical device. Always consult a qualified professional. " +
                    "Data source: U.S. FDA (openFDA).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }

    if (showWipeDialog) {
        AlertDialog(
            onDismissRequest = { showWipeDialog = false },
            title = { Text("Delete all data?") },
            text = { Text("This permanently removes all your medicines, reminders and your account from this device. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { showWipeDialog = false; viewModel.deleteAllData() }) {
                    Text("Delete everything", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeDialog = false }) { Text("Cancel") }
            }
        )
    }
}

/**
 * Appearance setting (story E2). Each option is a whole selectable row with the
 * radio button role, so it is a large touch target and TalkBack reads it as
 * "System default, radio button, selected".
 */
@Composable
private fun AppearanceCard(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "Appearance",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() }
            )
            Column(Modifier.selectableGroup().padding(top = 8.dp)) {
                listOf(
                    ThemeMode.SYSTEM to "System default",
                    ThemeMode.LIGHT to "Light",
                    ThemeMode.DARK to "Dark"
                ).forEach { (mode, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = selected == mode,
                                onClick = { onSelect(mode) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 8.dp)
                    ) {
                        RadioButton(selected = selected == mode, onClick = null)
                        Text(
                            label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
            }
        }
    }
}
