package uk.ac.tees.mad.s3533898.core.di

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import uk.ac.tees.mad.s3533898.MediMateApp
import uk.ac.tees.mad.s3533898.feature.auth.AuthViewModel
import uk.ac.tees.mad.s3533898.feature.home.HomeViewModel
import uk.ac.tees.mad.s3533898.feature.medicine.AddEditMedicineViewModel
import uk.ac.tees.mad.s3533898.feature.medicine.MedicineDetailViewModel
import uk.ac.tees.mad.s3533898.feature.profile.ProfileViewModel
import uk.ac.tees.mad.s3533898.feature.reminder.ReminderViewModel
import uk.ac.tees.mad.s3533898.feature.search.SearchViewModel

/** The app's dependency container, read from the Application in these extras. */
private fun CreationExtras.container() =
    (this[APPLICATION_KEY] as MediMateApp).container

/**
 * Builds every ViewModel by hand from [AppContainer]. This is the manual
 * replacement for Hilt's @HiltViewModel injection. `createSavedStateHandle()`
 * supplies the navigation arguments (medicine id, name, ndc) to the ViewModels
 * that need them. Screens use it as `viewModel(factory = MediMateViewModelFactory)`.
 */
val MediMateViewModelFactory = viewModelFactory {
    initializer { AuthViewModel(container().authRepository) }
    initializer {
        HomeViewModel(
            container().medicineRepository,
            container().authRepository,
            container().interactionScreener
        )
    }
    initializer { SearchViewModel(container().drugInfoRepository) }
    initializer {
        ProfileViewModel(
            container().authRepository,
            container().medicineRepository,
            container().reminderRepository
        )
    }
    initializer {
        ReminderViewModel(container().medicineRepository, container().reminderRepository)
    }
    initializer {
        AddEditMedicineViewModel(container().medicineRepository, createSavedStateHandle())
    }
    initializer {
        MedicineDetailViewModel(
            container().medicineRepository,
            container().drugInfoRepository,
            createSavedStateHandle()
        )
    }
}
