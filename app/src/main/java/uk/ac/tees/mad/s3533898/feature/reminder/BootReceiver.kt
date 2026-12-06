package uk.ac.tees.mad.s3533898.feature.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3533898.MediMateApp

/** Re-arms all saved reminders after the phone restarts (story D2). */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val reminderRepository = (context.applicationContext as MediMateApp).container.reminderRepository
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                reminderRepository.rescheduleAll()
            } finally {
                pending.finish()
            }
        }
    }
}
