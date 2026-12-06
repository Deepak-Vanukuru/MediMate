package uk.ac.tees.mad.s3533898.core.di

import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import uk.ac.tees.mad.s3533898.BuildConfig
import uk.ac.tees.mad.s3533898.core.reminder.ReminderScheduler
import uk.ac.tees.mad.s3533898.core.security.CryptoManager
import uk.ac.tees.mad.s3533898.core.security.DatabaseKeyProvider
import uk.ac.tees.mad.s3533898.data.local.MediMateDatabase
import uk.ac.tees.mad.s3533898.data.local.dao.MedicineDao
import uk.ac.tees.mad.s3533898.data.local.dao.ReminderDao
import uk.ac.tees.mad.s3533898.data.local.datastore.UserPreferencesDataSource
import uk.ac.tees.mad.s3533898.data.remote.api.OpenFdaApi
import uk.ac.tees.mad.s3533898.data.repository.AuthRepository
import uk.ac.tees.mad.s3533898.data.repository.DrugInfoRepository
import uk.ac.tees.mad.s3533898.data.repository.MedicineRepository
import uk.ac.tees.mad.s3533898.data.repository.ReminderRepository
import uk.ac.tees.mad.s3533898.domain.InteractionScreener
import java.util.concurrent.TimeUnit

/**
 * Manual dependency container (a simple service locator).
 *
 * This is the hand written replacement for Hilt: it creates each dependency
 * once, lazily, and shares it. The repositories are built here, and the
 * ViewModels are built from these by [MediMateViewModelFactory]. Everything that
 * Hilt's @Module / @Provides / @Inject code used to generate is now in one
 * readable place.
 */
class AppContainer(private val context: Context) {

    val cryptoManager: CryptoManager by lazy { CryptoManager() }

    val userPreferencesDataSource: UserPreferencesDataSource by lazy {
        UserPreferencesDataSource(context)
    }

    private val databaseKeyProvider: DatabaseKeyProvider by lazy { DatabaseKeyProvider(context) }

    private val database: MediMateDatabase by lazy {
        // Encryption at rest: the Room database is backed by SQLCipher using a
        // random passphrase kept in the Keystore protected secure prefs.
        System.loadLibrary("sqlcipher")
        val factory = SupportOpenHelperFactory(databaseKeyProvider.getOrCreatePassphrase())
        Room.databaseBuilder(context, MediMateDatabase::class.java, MediMateDatabase.NAME)
            .openHelperFactory(factory)
            .addMigrations(MediMateDatabase.MIGRATION_1_2)
            .fallbackToDestructiveMigration()
            .build()
    }

    private val medicineDao: MedicineDao by lazy { database.medicineDao() }

    private val reminderDao: ReminderDao by lazy { database.reminderDao() }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
            else HttpLoggingInterceptor.Level.NONE
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val openFdaApi: OpenFdaApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.fda.gov/") // HTTPS only — cleartext disabled in manifest
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(Gson()))
            .build()
            .create(OpenFdaApi::class.java)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(userPreferencesDataSource, cryptoManager)
    }

    val medicineRepository: MedicineRepository by lazy { MedicineRepository(medicineDao) }

    val drugInfoRepository: DrugInfoRepository by lazy { DrugInfoRepository(openFdaApi) }

    /** Dose reminders (story D2): AlarmManager scheduling plus the Room backed repository. */
    val reminderScheduler: ReminderScheduler by lazy { ReminderScheduler(context) }

    val reminderRepository: ReminderRepository by lazy {
        ReminderRepository(reminderDao, medicineDao, reminderScheduler)
    }

    /** Label based interaction screening (story D1). Pure logic, no Android dependencies. */
    val interactionScreener: InteractionScreener by lazy { InteractionScreener() }
}
