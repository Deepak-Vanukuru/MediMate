package uk.ac.tees.mad.s3533898.feature.search

import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.SearchOff
import uk.ac.tees.mad.s3533898.core.ui.LoadingState
import uk.ac.tees.mad.s3533898.core.ui.StatusMessage

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import uk.ac.tees.mad.s3533898.core.di.MediMateViewModelFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.ac.tees.mad.s3533898.domain.model.DrugInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onScanClick: () -> Unit,
    onResultClick: (DrugInfo) -> Unit,
    onAddManually: () -> Unit,
    viewModel: SearchViewModel = viewModel(factory = MediMateViewModelFactory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Find a medicine") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onScanClick) {
                        Icon(Icons.Filled.QrCodeScanner, contentDescription = "Scan barcode")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                label = { Text("Medicine name (e.g. Ibuprofen)") },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = viewModel::search) {
                        Icon(Icons.Filled.Search, contentDescription = "Search")
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )

            Text(
                "Can't find it? Add manually",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp).clickable(onClick = onAddManually)
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> LoadingState("Searching the FDA database…")
                    state.error != null -> StatusMessage(
                        icon = Icons.Filled.CloudOff,
                        title = "Can't reach the FDA database",
                        message = state.error!!,
                        isError = true,
                        actionLabel = "Try again",
                        onAction = viewModel::search,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    state.hasSearched && state.results.isEmpty() -> StatusMessage(
                        icon = Icons.Filled.SearchOff,
                        title = "No matches found",
                        message = "Try the generic name (for example ibuprofen), scan the barcode, or add it manually.",
                        actionLabel = "Add manually",
                        onAction = onAddManually,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    !state.hasSearched -> StatusMessage(
                        icon = Icons.Filled.Search,
                        title = "Search trusted drug information",
                        message = "Type a medicine name above, or tap the scan icon to read the barcode on the box.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                    else -> LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.results) { info ->
                            ResultCard(info = info, onClick = { onResultClick(info) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultCard(info: DrugInfo, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(info.name, style = MaterialTheme.typography.titleLarge)
            val sub = listOfNotNull(info.genericName, info.manufacturer)
                .filter { it.isNotBlank() }.joinToString(" · ")
            if (sub.isNotBlank()) {
                Text(
                    sub,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
