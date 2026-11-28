package uk.ac.tees.mad.s3533898.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3533898.data.repository.DrugInfoRepository
import uk.ac.tees.mad.s3533898.domain.model.DrugInfo
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val results: List<DrugInfo> = emptyList(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: DrugInfoRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SearchUiState())
    val state = _state.asStateFlow()

    fun onQueryChange(q: String) = _state.update { it.copy(query = q) }

    fun search() {
        val q = _state.value.query.trim()
        if (q.isBlank()) return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            repository.searchByName(q)
                .onSuccess { results ->
                    _state.update {
                        it.copy(isLoading = false, hasSearched = true, results = results)
                    }
                }
                .onFailure {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            hasSearched = true,
                            error = "Couldn't reach the medicine database. Check your connection and try again."
                        )
                    }
                }
        }
    }
}
