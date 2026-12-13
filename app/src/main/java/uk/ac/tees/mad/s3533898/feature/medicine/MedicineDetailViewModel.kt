package uk.ac.tees.mad.s3533898.feature.medicine

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3533898.core.navigation.Screen
import uk.ac.tees.mad.s3533898.data.repository.DrugInfoRepository
import uk.ac.tees.mad.s3533898.data.repository.MedicineRepository
import uk.ac.tees.mad.s3533898.domain.model.DrugInfo
import uk.ac.tees.mad.s3533898.domain.model.Medicine
import uk.ac.tees.mad.s3533898.domain.model.withFda

enum class DetailMode { SAVED, PREVIEW, EMPTY }

data class DetailUiState(
    val isLoading: Boolean = true,
    val mode: DetailMode = DetailMode.EMPTY,
    val title: String = "",
    val subtitle: String = "",
    val purpose: String? = null,
    val dosage: String? = null,
    val warnings: String? = null,
    val interactions: String? = null,
    val savedMedicineId: Long = -1,
    val error: String? = null,
    val added: Boolean = false,
    val deleted: Boolean = false
)

class MedicineDetailViewModel constructor(
    private val medicineRepository: MedicineRepository,
    private val drugInfoRepository: DrugInfoRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val savedId = savedStateHandle.get<String>(Screen.MedicineDetail.ARG_SAVED_ID)?.toLongOrNull() ?: -1L
    private val name = savedStateHandle.get<String>(Screen.MedicineDetail.ARG_NAME).orEmpty()
    private val ndc = savedStateHandle.get<String>(Screen.MedicineDetail.ARG_NDC).orEmpty()

    private val _state = MutableStateFlow(DetailUiState())
    val state = _state.asStateFlow()

    private var previewInfo: DrugInfo? = null
    private var savedMedicine: Medicine? = null
    private var deleting = false

    init { load() }

    private fun load() {
        viewModelScope.launch {
            when {
                savedId > 0 -> loadSaved()
                ndc.isNotBlank() -> loadPreview { drugInfoRepository.lookupByBarcode(ndc).getOrNull() }
                name.isNotBlank() -> loadPreview { drugInfoRepository.searchByName(name).getOrNull()?.firstOrNull() }
                else -> _state.update { it.copy(isLoading = false, mode = DetailMode.EMPTY) }
            }
        }
    }

    /**
     * Watches the saved medicine, so the screen updates straight away after it
     * is edited (found while recording the Sprint 5 demo: it used to keep
     * showing the old dosage until reopened).
     */
    private suspend fun loadSaved() {
        medicineRepository.observeMedicine(savedId).collect { med -> showSaved(med) }
    }

    private fun showSaved(med: Medicine?) {
        if (med == null) {
            // Null after a delete is expected: the screen is already closing.
            if (!deleting) {
                _state.update { it.copy(isLoading = false, error = "Medicine not found") }
            }
            return
        }
        savedMedicine = med
        _state.update {
            it.copy(
                isLoading = false,
                mode = DetailMode.SAVED,
                title = med.name,
                subtitle = listOfNotNull(med.dosage, med.form).filter { s -> s.isNotBlank() }
                    .joinToString(" · "),
                purpose = med.fdaPurpose,
                warnings = med.fdaWarnings,
                interactions = med.fdaInteractions,
                savedMedicineId = med.id
            )
        }
    }

    private suspend fun loadPreview(fetch: suspend () -> DrugInfo?) {
        val info = try { fetch() } catch (e: Exception) { null }
        if (info == null) {
            _state.update {
                it.copy(
                    isLoading = false,
                    mode = DetailMode.EMPTY,
                    error = "Couldn't load drug information. You can still add it manually."
                )
            }
            return
        }
        previewInfo = info
        _state.update {
            it.copy(
                isLoading = false,
                mode = DetailMode.PREVIEW,
                title = info.name,
                subtitle = listOfNotNull(info.genericName, info.manufacturer)
                    .filter { s -> s.isNotBlank() }.joinToString(" · "),
                purpose = info.purpose,
                dosage = info.dosage,
                warnings = info.warnings,
                interactions = info.interactions
            )
        }
    }

    /** Retry a failed FDA lookup (story E1). */
    fun retry() {
        _state.update { it.copy(isLoading = true, error = null) }
        load()
    }

    /** True when the error came from the network, so retrying can help. */
    val canRetry: Boolean get() = savedId <= 0 && (ndc.isNotBlank() || name.isNotBlank())

    fun addToMyMedicines() {
        val info = previewInfo ?: return
        viewModelScope.launch {
            val medicine = Medicine(name = info.name).withFda(info)
            medicineRepository.addOrUpdate(medicine)
            _state.update { it.copy(added = true) }
        }
    }

    fun delete() {
        val med = savedMedicine ?: return
        deleting = true
        viewModelScope.launch {
            medicineRepository.delete(med)
            _state.update { it.copy(deleted = true) }
        }
    }
}
