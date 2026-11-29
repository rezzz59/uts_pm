package id.ac.uinantasari.kampuscare.ahmad

import android.app.Application
import id.ac.uinantasari.kampuscare.ahmad.data.local.KampusCareDatabase
import id.ac.uinantasari.kampuscare.ahmad.data.prefs.SortPreferences
import id.ac.uinantasari.kampuscare.ahmad.data.repository.FacilityNoteRepository

class KampusCareApp : Application() {

    val database: KampusCareDatabase by lazy {
        KampusCareDatabase.getInstance(this)
    }

    val sortPreferences: SortPreferences by lazy {
        SortPreferences(this)
    }

    val repository: FacilityNoteRepository by lazy {
        FacilityNoteRepository(database.facilityNoteDao())
    }
}
