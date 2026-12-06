package uk.ac.tees.mad.s3533898.feature.reminder

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3533898.MainActivity
import uk.ac.tees.mad.s3533898.MediMateApp
import uk.ac.tees.mad.s3533898.R
import uk.ac.tees.mad.s3533898.REMINDER_CHANNEL_ID
import uk.ac.tees.mad.s3533898.core.reminder.ReminderScheduler

/**
 * Fires when a dose reminder alarm goes off: posts the notification and re-arms
 * the alarm for the same time tomorrow. Dependencies come from the app's
 * AppContainer (no Hilt).
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(ReminderScheduler.EXTRA_ID, -1L)
        val name = intent.getStringExtra(ReminderScheduler.EXTRA_NAME) ?: "your medicine"
        val hour = intent.getIntExtra(ReminderScheduler.EXTRA_HOUR, 8)
        val minute = intent.getIntExtra(ReminderScheduler.EXTRA_MINUTE, 0)
        if (id <= 0) return

        val container = (context.applicationContext as MediMateApp).container
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Skip reminders that were deleted (or whose medicine was deleted).
                if (container.reminderRepository.isActive(id)) {
                    postNotification(context, id, name)
                    container.reminderScheduler.schedule(id, name, hour, minute)
                }
            } finally {
                pending.finish()
            }
        }
    }

    private fun postNotification(context: Context, id: Long, name: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return // No notification permission, so skip quietly.
        }

        val tapIntent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val contentIntent = PendingIntent.getActivity(
            context, id.toInt(), tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Time for your medicine")
            .setContentText("Take $name")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        NotificationManagerCompat.from(context).notify(id.toInt(), notification)
    }
}
