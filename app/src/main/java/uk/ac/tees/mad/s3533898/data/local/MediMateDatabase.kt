package uk.ac.tees.mad.s3533898.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import uk.ac.tees.mad.s3533898.data.local.dao.MedicineDao
import uk.ac.tees.mad.s3533898.data.local.dao.ReminderDao
import uk.ac.tees.mad.s3533898.data.local.entity.MedicineEntity
import uk.ac.tees.mad.s3533898.data.local.entity.ReminderEntity

@Database(
    entities = [MedicineEntity::class, ReminderEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MediMateDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        const val NAME = "medimate.db"

        /**
         * Sprint 4 adds the reminders table. This migration keeps the medicines
         * a user already saved in Sprints 2 and 3 instead of wiping them.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `reminders` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`medicineId` INTEGER NOT NULL, " +
                        "`hour` INTEGER NOT NULL, " +
                        "`minute` INTEGER NOT NULL, " +
                        "`daysOfWeek` TEXT NOT NULL, " +
                        "`enabled` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`medicineId`) REFERENCES `medicines`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_reminders_medicineId` ON `reminders` (`medicineId`)"
                )
            }
        }
    }
}
