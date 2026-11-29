package id.ac.uinantasari.kampuscare.ahmad.data.repository

import id.ac.uinantasari.kampuscare.ahmad.data.local.FacilityNoteDao
import id.ac.uinantasari.kampuscare.ahmad.data.local.FacilityNoteEntity
import id.ac.uinantasari.kampuscare.ahmad.data.prefs.SortOrder
import kotlinx.coroutines.flow.Flow

/**
 * Hasil validasi per kolom untuk formulir catatan fasilitas kampus.
 */
data class FormValidationErrors(
    val judulError: String? = null,
    val kategoriError: String? = null,
    val lokasiError: String? = null,
    val deskripsiError: String? = null
) {
    val isValid: Boolean
        get() = judulError == null &&
            kategoriError == null &&
            lokasiError == null &&
            deskripsiError == null
}

sealed interface SaveNoteResult {
    data class Success(val noteId: Long, val isNew: Boolean) : SaveNoteResult
    data class ValidationFailed(val errors: FormValidationErrors) : SaveNoteResult
    data object NotFound : SaveNoteResult
    data class Error(val message: String) : SaveNoteResult
}

/**
 * Repository memusatkan validasi input dan akses DAO Room.
 */
class FacilityNoteRepository(
    private val dao: FacilityNoteDao,
    private val timeProvider: () -> Long = { System.currentTimeMillis() }
) {

    fun observeNotes(sortOrder: SortOrder): Flow<List<FacilityNoteEntity>> {
        return when (sortOrder) {
            SortOrder.TERBARU -> dao.observeAllLatest()
            SortOrder.TERLAMA -> dao.observeAllOldest()
        }
    }

    fun observeCount(): Flow<Int> = dao.observeCount()

    fun observeNoteById(id: Long): Flow<FacilityNoteEntity?> = dao.observeById(id)

    suspend fun getNoteById(id: Long): FacilityNoteEntity? = dao.getById(id)

    fun validate(
        judul: String,
        kategori: String,
        lokasi: String,
        deskripsi: String
    ): FormValidationErrors {
        val cleanJudul = judul.trim()
        val cleanKategori = kategori.trim()
        val cleanLokasi = lokasi.trim()
        val cleanDeskripsi = deskripsi.trim()

        val judulErr = when {
            cleanJudul.isEmpty() -> "Judul wajib diisi."
            cleanJudul.length < 5 -> "Judul minimal 5 karakter (saat ini ${cleanJudul.length})."
            cleanJudul.length > 100 -> "Judul maksimal 100 karakter."
            else -> null
        }

        val kategoriErr = when {
            cleanKategori.isEmpty() || cleanKategori !in VALID_CATEGORIES ->
                "Pilih salah satu kategori yang tersedia."
            else -> null
        }

        val lokasiErr = when {
            cleanLokasi.isEmpty() -> "Lokasi wajib diisi."
            cleanLokasi.length < 3 -> "Lokasi minimal 3 karakter (saat ini ${cleanLokasi.length})."
            cleanLokasi.length > 80 -> "Lokasi maksimal 80 karakter."
            else -> null
        }

        val deskripsiErr = when {
            cleanDeskripsi.isEmpty() -> "Deskripsi masalah wajib diisi."
            cleanDeskripsi.length < 20 -> "Deskripsi minimal 20 karakter (saat ini ${cleanDeskripsi.length})."
            cleanDeskripsi.length > 500 -> "Deskripsi maksimal 500 karakter."
            else -> null
        }

        return FormValidationErrors(
            judulError = judulErr,
            kategoriError = kategoriErr,
            lokasiError = lokasiErr,
            deskripsiError = deskripsiErr
        )
    }

    suspend fun createNote(
        judul: String,
        kategori: String,
        lokasi: String,
        deskripsi: String
    ): SaveNoteResult {
        val errors = validate(judul, kategori, lokasi, deskripsi)
        if (!errors.isValid) return SaveNoteResult.ValidationFailed(errors)

        return try {
            val newId = dao.insert(
                FacilityNoteEntity(
                    judul = judul.trim(),
                    kategori = kategori.trim(),
                    lokasi = lokasi.trim(),
                    deskripsi = deskripsi.trim(),
                    waktuDibuat = timeProvider()
                )
            )
            SaveNoteResult.Success(noteId = newId, isNew = true)
        } catch (e: Exception) {
            SaveNoteResult.Error(e.message ?: "Gagal menyimpan catatan.")
        }
    }

    suspend fun updateNote(
        id: Long,
        judul: String,
        kategori: String,
        lokasi: String,
        deskripsi: String
    ): SaveNoteResult {
        val errors = validate(judul, kategori, lokasi, deskripsi)
        if (!errors.isValid) return SaveNoteResult.ValidationFailed(errors)

        return try {
            val existing = dao.getById(id) ?: return SaveNoteResult.NotFound
            val updated = existing.copy(
                judul = judul.trim(),
                kategori = kategori.trim(),
                lokasi = lokasi.trim(),
                deskripsi = deskripsi.trim()
                // id dan waktuDibuat dipertahankan sesuai ketentuan
            )
            val rows = dao.update(updated)
            if (rows > 0) {
                SaveNoteResult.Success(noteId = existing.id, isNew = false)
            } else {
                SaveNoteResult.NotFound
            }
        } catch (e: Exception) {
            SaveNoteResult.Error(e.message ?: "Gagal memperbarui catatan.")
        }
    }

    suspend fun deleteNote(id: Long): Boolean {
        return dao.deleteById(id) > 0
    }

    companion object {
        val VALID_CATEGORIES = listOf(
            "Penerangan",
            "Kebersihan",
            "Perabot",
            "Jaringan",
            "Lainnya"
        )
    }
}
