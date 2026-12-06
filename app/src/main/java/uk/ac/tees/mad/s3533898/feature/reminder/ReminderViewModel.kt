package uk.ac.tees.mad.s3533898.feature.reminder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3533898.data.local.entity.ReminderEntity
import uk.ac.tees.mad.s3533898.data.repository.MedicineRepository
import uk.ac.tees.mad.s3533898.data.repository.ReminderRepository
import uk.ac.tees.mad.s3533898.domain.model.Medicine

data class MedicineReminders(
    val medicine: Medicine,
    val reminders: List<ReminderEntity>
)

data class ReminderUiState(
    val items: List<MedicineReminders> = emptyList(),
    val isLoading: Boolean = true
)

/** Reminders screen state (story D2): each medicine with its reminder times. */
class ReminderViewModel(
    medicineRepository: MedicineRepository,
    private val reminderRepository: ReminderRepository
) : ViewModel() {

    val uiState: StateFlow<ReminderUiState> =
        combine(
            medicineRepository.observeMedicines(),
            reminderRepository.observeAll()
        ) { medicines, reminders ->
            ReminderUiState(
                items = medicines.map { m ->
                    MedicineReminders(m, reminders.filter { it.medicineId == m.id })
                },
                isLoading = false
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ReminderUiState()
        )

    fun addReminder(medicineId: Long, hour: Int, minute: Int) {
        viewModelScope.launch { reminderRepository.add(medicineId, hour, minute) }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch { reminderRepository.delete(reminder) }
    }
}
