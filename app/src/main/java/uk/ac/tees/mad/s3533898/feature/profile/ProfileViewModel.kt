package uk.ac.tees.mad.s3533898.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3533898.data.repository.AuthRepository
import uk.ac.tees.mad.s3533898.data.repository.MedicineRepository
import uk.ac.tees.mad.s3533898.data.repository.ReminderRepository
import uk.ac.tees.mad.s3533898.domain.model.ThemeMode

data class ProfileUiState(
    val displayName: String = "",
    val biometricEnabled: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

/** Profile screen state (story D3): fingerprint toggle and GDPR data wipe. */
class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val medicineRepository: MedicineRepository,
    private val reminderRepository: ReminderRepository
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> =
        authRepository.userPreferences.map {
            ProfileUiState(
                displayName = it.displayName,
                biometricEnabled = it.biometricEnabled,
                themeMode = it.themeMode
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileUiState()
        )

    private val _dataWiped = MutableStateFlow(false)
    val dataWiped = _dataWiped.asStateFlow()

    fun toggleBiometric(enabled: Boolean) {
        viewModelScope.launch { authRepository.setBiometricEnabled(enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { authRepository.setThemeMode(mode) }
    }

    /** GDPR right to erasure: cancel alarms, wipe all health data and the local account. */
    fun deleteAllData() {
        viewModelScope.launch {
            reminderRepository.cancelAll()   // stop any pending alarms
            medicineRepository.deleteAll()   // cascades to reminders
            authRepository.clearAccount()    // wipes the local account
            _dataWiped.value = true
        }
    }
}
