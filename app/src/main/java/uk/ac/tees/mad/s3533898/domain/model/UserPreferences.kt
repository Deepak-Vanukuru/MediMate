package uk.ac.tees.mad.s3533898.domain.model

/** Appearance choice (story E2): follow the phone, or always light / always dark. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Local account + settings. No personal data ever leaves the device. */
data class UserPreferences(
    val hasAccount: Boolean = false,
    val displayName: String = "",
    val pinHash: String = "",
    val pinSalt: String = "",
    val biometricEnabled: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)
