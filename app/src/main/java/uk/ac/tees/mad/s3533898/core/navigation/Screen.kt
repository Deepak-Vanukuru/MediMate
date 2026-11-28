package uk.ac.tees.mad.s3533898.core.navigation

import android.net.Uri

/**
 * Type-safe navigation routes.
 *
 * Splash, register and login (Sprint 1), plus the medicine management flow.
 * From Sprint 3 the Home + button opens Search (openFDA), a result or a scanned
 * barcode opens a Medicine Detail screen, and tapping a saved medicine opens its
 * cached detail. Reminders and Profile remain placeholders until Sprint 4.
 */
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Register : Screen("register")
    data object Login : Screen("login")

    data object Home : Screen("home")
    data object Search : Screen("search")
    data object Scan : Screen("scan")

    /**
     * Medicine detail. Three modes:
     *  - savedId > 0  → a saved medicine (view stored FDA info, edit/delete)
     *  - name present → preview a search result (add to my medicines)
     *  - ndc present  → preview a scanned barcode result (add to my medicines)
     */
    data object MedicineDetail : Screen("medicine_detail?savedId={savedId}&name={name}&ndc={ndc}") {
        const val ARG_SAVED_ID = "savedId"
        const val ARG_NAME = "name"
        const val ARG_NDC = "ndc"
        fun forSaved(id: Long) = "medicine_detail?savedId=$id&name=&ndc="
        fun forName(name: String) = "medicine_detail?savedId=-1&name=${Uri.encode(name)}&ndc="
        fun forBarcode(ndc: String) = "medicine_detail?savedId=-1&name=&ndc=${Uri.encode(ndc)}"
    }

    /** Add (no id) or edit (with id) a medicine. */
    data object MedicineForm : Screen("medicine_form?medicineId={medicineId}") {
        const val ARG_ID = "medicineId"
        fun addRoute() = "medicine_form"
        fun editRoute(id: Long) = "medicine_form?medicineId=$id"
    }

    data object Reminders : Screen("reminders")
    data object Profile : Screen("profile")
}
