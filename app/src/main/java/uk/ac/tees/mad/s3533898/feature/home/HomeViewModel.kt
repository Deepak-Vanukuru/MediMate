package uk.ac.tees.mad.s3533898.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import uk.ac.tees.mad.s3533898.data.repository.AuthRepository
import uk.ac.tees.mad.s3533898.data.repository.MedicineRepository
import uk.ac.tees.mad.s3533898.domain.InteractionScreener
import uk.ac.tees.mad.s3533898.domain.model.InteractionFlag
import uk.ac.tees.mad.s3533898.domain.model.Medicine

data class HomeUiState(
    val displayName: String = "",
    val medicines: List<Medicine> = emptyList(),
    val interactions: List<InteractionFlag> = emptyList(),
    val isLoading: Boolean = true
)

/**
 * Home dashboard state (story B2): the user's greeting plus the live list of
 * medicines observed from the offline Room database. From Sprint 4 (story D1)
 * every change to the list is also screened for possible interactions.
 */
class HomeViewModel constructor(
    medicineRepository: MedicineRepository,
    authRepository: AuthRepository,
    private val interactionScreener: InteractionScreener
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> =
        combine(
            medicineRepository.observeMedicines(),
            authRepository.userPreferences
        ) { medicines, prefs ->
            HomeUiState(
                displayName = prefs.displayName,
                medicines = medicines,
                interactions = interactionScreener.screen(medicines),
                isLoading = false
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )
}
