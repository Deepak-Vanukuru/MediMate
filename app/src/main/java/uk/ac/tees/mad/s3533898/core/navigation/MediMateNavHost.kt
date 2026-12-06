package uk.ac.tees.mad.s3533898.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import uk.ac.tees.mad.s3533898.feature.auth.LoginScreen
import uk.ac.tees.mad.s3533898.feature.auth.RegisterScreen
import uk.ac.tees.mad.s3533898.feature.home.HomeScreen
import uk.ac.tees.mad.s3533898.feature.medicine.AddEditMedicineScreen
import uk.ac.tees.mad.s3533898.feature.medicine.MedicineDetailScreen
import uk.ac.tees.mad.s3533898.feature.profile.ProfileScreen
import uk.ac.tees.mad.s3533898.feature.reminder.RemindersScreen
import uk.ac.tees.mad.s3533898.feature.scan.ScanScreen
import uk.ac.tees.mad.s3533898.feature.search.SearchScreen
import uk.ac.tees.mad.s3533898.feature.splash.SplashScreen

/**
 * App navigation graph.
 *
 * Access flow (splash then register or login then home), the medicine flow
 * (search, scan, detail, add/edit), and from Sprint 4 the Reminders and
 * Profile screens. Logging out or wiping data clears the whole back stack.
 */
@Composable
fun MediMateNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(
                onDecide = { hasAccount ->
                    val target = if (hasAccount) Screen.Login.route else Screen.Register.route
                    navController.navigate(target) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegistered = { navController.goToHome() },
                onGoToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(onAuthenticated = { navController.goToHome() })
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onAddClick = { navController.navigate(Screen.Search.route) },
                onMedicineClick = { id -> navController.navigate(Screen.MedicineDetail.forSaved(id)) },
                onRemindersClick = { navController.navigate(Screen.Reminders.route) },
                onProfileClick = { navController.navigate(Screen.Profile.route) }
            )
        }

        composable(
            route = Screen.MedicineForm.route,
            arguments = listOf(
                navArgument(Screen.MedicineForm.ARG_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            AddEditMedicineScreen(onDone = { navController.popBackStack() })
        }

        composable(Screen.Search.route) {
            SearchScreen(
                onBack = { navController.popBackStack() },
                onScanClick = { navController.navigate(Screen.Scan.route) },
                onResultClick = { info -> navController.navigate(Screen.MedicineDetail.forName(info.name)) },
                onAddManually = { navController.navigate(Screen.MedicineForm.addRoute()) }
            )
        }

        composable(Screen.Scan.route) {
            ScanScreen(
                onBack = { navController.popBackStack() },
                onBarcode = { code ->
                    navController.navigate(Screen.MedicineDetail.forBarcode(code)) {
                        popUpTo(Screen.Scan.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.MedicineDetail.route,
            arguments = listOf(
                navArgument(Screen.MedicineDetail.ARG_SAVED_ID) {
                    type = NavType.StringType; defaultValue = "-1"
                },
                navArgument(Screen.MedicineDetail.ARG_NAME) {
                    type = NavType.StringType; defaultValue = ""
                },
                navArgument(Screen.MedicineDetail.ARG_NDC) {
                    type = NavType.StringType; defaultValue = ""
                }
            )
        ) {
            MedicineDetailScreen(
                onBack = { navController.popBackStack() },
                onAdded = { navController.popBackStack(Screen.Home.route, inclusive = false) },
                onEdit = { id -> navController.navigate(Screen.MedicineForm.editRoute(id)) },
                onDeleted = { navController.popBackStack(Screen.Home.route, inclusive = false) }
            )
        }

        composable(Screen.Reminders.route) {
            RemindersScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onDataWiped = {
                    navController.navigate(Screen.Register.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

private fun NavHostController.goToHome() {
    navigate(Screen.Home.route) {
        popUpTo(0) { inclusive = true } // clear the auth back stack
        launchSingleTop = true
    }
}
