package uk.ac.tees.mad.s3533898

import android.app.Application
import uk.ac.tees.mad.s3533898.core.di.AppContainer

/**
 * Application entry point. Holds the manual dependency container ([AppContainer]),
 * which creates and shares the database, repositories and other singletons.
 * This replaces Hilt's generated @HiltAndroidApp container with plain Kotlin.
 */
class MediMateApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
