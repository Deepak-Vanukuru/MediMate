package uk.ac.tees.mad.s3533898.data.repository

import kotlinx.coroutines.flow.Flow
import uk.ac.tees.mad.s3533898.core.reminder.ReminderScheduler
import uk.ac.tees.mad.s3533898.data.local.dao.MedicineDao
import uk.ac.tees.mad.s3533898.data.local.dao.ReminderDao
import uk.ac.tees.mad.s3533898.data.local.entity.ReminderEntity

/**
 * Single entry point for dose reminders (story D2): saves them in Room and
 * keeps the AlarmManager alarms in step with the database.
 */
class ReminderRepository(
    private val reminderDao: ReminderDao,
    private val medicineDao: MedicineDao,
    private val scheduler: ReminderScheduler
) {
    fun observeAll(): Flow<List<ReminderEntity>> = reminderDao.observeAll()

    suspend fun add(medicineId: Long, hour: Int, minute: Int): Long {
        val id = reminderDao.insert(ReminderEntity(medicineId = medicineId, hour = hour, minute = minute))
        scheduler.schedule(id, medicineName(medicineId), hour, minute)
        return id
    }

    suspend fun delete(reminder: ReminderEntity) {
        reminderDao.delete(reminder)
        scheduler.cancel(reminder.id)
    }

    /**
     * True if the reminder still exists and is enabled. The alarm receiver checks
     * this before notifying, so a reminder whose medicine was deleted never fires.
     */
    suspend fun isActive(id: Long): Boolean = reminderDao.getById(id)?.enabled == true

    /** Cancel every pending alarm (used by the GDPR "delete all my data" wipe). */
    suspend fun cancelAll() {
        reminderDao.getAll().forEach { scheduler.cancel(it.id) }
    }

    /** Re-arm every enabled reminder (used after the phone restarts). */
    suspend fun rescheduleAll() {
        reminderDao.getAllEnabled().forEach { r ->
            scheduler.schedule(r.id, medicineName(r.medicineId), r.hour, r.minute)
        }
    }

    private suspend fun medicineName(medicineId: Long): String =
        medicineDao.getById(medicineId)?.name ?: "your medicine"
}
