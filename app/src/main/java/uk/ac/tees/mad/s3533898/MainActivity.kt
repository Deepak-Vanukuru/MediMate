package uk.ac.tees.mad.s3533898

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.ac.tees.mad.s3533898.domain.model.ThemeMode
import androidx.fragment.app.FragmentActivity
import uk.ac.tees.mad.s3533898.core.navigation.MediMateNavHost
import uk.ac.tees.mad.s3533898.core.theme.MediMateTheme

/**
 * Single-activity host. Extends [FragmentActivity] so BiometricPrompt can attach.
 * ViewModels are provided in the Compose tree by MediMateViewModelFactory.
 */
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val preferences = (application as MediMateApp).container.authRepository.userPreferences
        setContent {
            // Appearance setting from Profile (story E2): system, light or dark.
            val prefs by preferences.collectAsStateWithLifecycle(initialValue = null)
            val dark = when (prefs?.themeMode ?: ThemeMode.SYSTEM) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            MediMateTheme(darkTheme = dark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MediMateNavHost()
                }
            }
        }
    }
}
