package uk.ac.tees.mad.s3533898

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import uk.ac.tees.mad.s3533898.core.di.AppContainer

/**
 * Application entry point. Holds the manual dependency container ([AppContainer]),
 * which creates and shares the database, repositories and other singletons.
 * This replaces Hilt's generated @HiltAndroidApp container with plain Kotlin.
 */
const val REMINDER_CHANNEL_ID = "medimate_reminders"

class MediMateApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        createReminderChannel()
    }

    /** Notification channel for dose reminders (story D2). minSdk is 26, so channels always exist. */
    private fun createReminderChannel() {
        val channel = NotificationChannel(
            REMINDER_CHANNEL_ID,
            "Medicine reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Reminders to take your medicines on time" }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}
