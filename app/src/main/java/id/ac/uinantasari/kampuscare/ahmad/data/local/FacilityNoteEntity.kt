package id.ac.uinantasari.kampuscare.ahmad.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entitas Room untuk menyimpan catatan temuan fasilitas kampus.
 */
@Entity(tableName = "facility_notes")
data class FacilityNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val judul: String,
    val kategori: String,
    val lokasi: String,
    val deskripsi: String,
    val waktuDibuat: Long
)
