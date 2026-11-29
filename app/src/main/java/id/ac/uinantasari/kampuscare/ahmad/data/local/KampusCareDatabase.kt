package id.ac.uinantasari.kampuscare.ahmad.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Database Room utama untuk KampusCare.
 */
@Database(
    entities = [FacilityNoteEntity::class],
    version = 1,
    exportSchema = true
)
abstract class KampusCareDatabase : RoomDatabase() {

    abstract fun facilityNoteDao(): FacilityNoteDao

    companion object {
        @Volatile
        private var INSTANCE: KampusCareDatabase? = null

        fun getInstance(context: Context): KampusCareDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KampusCareDatabase::class.java,
                    "kampuscare_database.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
