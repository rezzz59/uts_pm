package id.ac.uinantasari.kampuscare.ahmad

import id.ac.uinantasari.kampuscare.ahmad.data.local.FacilityNoteDao
import id.ac.uinantasari.kampuscare.ahmad.data.local.FacilityNoteEntity
import id.ac.uinantasari.kampuscare.ahmad.data.prefs.SortOrder
import id.ac.uinantasari.kampuscare.ahmad.data.repository.FacilityNoteRepository
import id.ac.uinantasari.kampuscare.ahmad.data.repository.SaveNoteResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FacilityNoteRepositoryTest {

    private class FakeFacilityNoteDao : FacilityNoteDao {
        private val items = MutableStateFlow<List<FacilityNoteEntity>>(emptyList())
        private var nextId = 1L

        override fun observeAllLatest(): Flow<List<FacilityNoteEntity>> =
            items.map { list ->
                list.sortedWith(
                    compareByDescending<FacilityNoteEntity> { it.waktuDibuat }
                        .thenByDescending { it.id }
                )
            }

        override fun observeAllOldest(): Flow<List<FacilityNoteEntity>> =
            items.map { list ->
                list.sortedWith(
                    compareBy<FacilityNoteEntity> { it.waktuDibuat }
                        .thenBy { it.id }
                )
            }

        override fun observeCount(): Flow<Int> = items.map { it.size }

        override fun observeById(id: Long): Flow<FacilityNoteEntity?> =
            items.map { list -> list.find { it.id == id } }

        override suspend fun getById(id: Long): FacilityNoteEntity? =
            items.value.find { it.id == id }

        override suspend fun insert(note: FacilityNoteEntity): Long {
            val id = nextId++
            items.value = items.value + note.copy(id = id)
            return id
        }

        override suspend fun update(note: FacilityNoteEntity): Int {
            val index = items.value.indexOfFirst { it.id == note.id }
            if (index == -1) return 0
            val mutable = items.value.toMutableList()
            mutable[index] = note
            items.value = mutable
            return 1
        }

        override suspend fun deleteById(id: Long): Int {
            val before = items.value.size
            items.value = items.value.filterNot { it.id == id }
            return if (items.value.size < before) 1 else 0
        }
    }

    @Test
    fun `validasi menolak input kosong atau tidak memenuhi panjang minimum`() = runTest {
        val repo = FacilityNoteRepository(FakeFacilityNoteDao())
        val result = repo.createNote(
            judul = "  abc ",
            kategori = "Pilih kategori…",
            lokasi = "R1",
            deskripsi = "Terlalu pendek"
        )

        assertTrue(result is SaveNoteResult.ValidationFailed)
        val errors = (result as SaveNoteResult.ValidationFailed).errors
        assertFalse(errors.isValid)
        assertTrue(errors.judulError != null)
        assertTrue(errors.kategoriError != null)
        assertTrue(errors.lokasiError != null)
        assertTrue(errors.deskripsiError != null)
    }

    @Test
    fun `createNote dan updateNote mempertahankan ID dan waktuDibuat`() = runTest {
        var fakeTime = 1_000L
        val dao = FakeFacilityNoteDao()
        val repo = FacilityNoteRepository(dao) { fakeTime }

        val createRes = repo.createNote(
            judul = "  Lampu Kelas Padam  ",
            kategori = "Penerangan",
            lokasi = "Gedung B R.201",
            deskripsi = "Dua lampu neon di bagian depan ruangan mati total sejak pagi."
        )
        assertTrue(createRes is SaveNoteResult.Success)
        val createdId = (createRes as SaveNoteResult.Success).noteId
        assertEquals(1, repo.observeCount().first())

        fakeTime = 5_000L
        val updateRes = repo.updateNote(
            id = createdId,
            judul = "Lampu Proyektor dan Kelas Padam",
            kategori = "Penerangan",
            lokasi = "Gedung B R.201",
            deskripsi = "Semua lampu ruangan dan stop kontak proyektor tidak menyala."
        )
        assertTrue(updateRes is SaveNoteResult.Success)
        assertEquals(1, repo.observeCount().first())

        val updated = repo.getNoteById(createdId)!!
        assertEquals(createdId, updated.id)
        assertEquals(1_000L, updated.waktuDibuat)
        assertEquals("Lampu Proyektor dan Kelas Padam", updated.judul)
    }

    @Test
    fun `updateNote dengan ID tidak ditemukan mengembalikan NotFound`() = runTest {
        val repo = FacilityNoteRepository(FakeFacilityNoteDao())
        val result = repo.updateNote(
            id = 999L,
            judul = "Kursi Kuliah Patah",
            kategori = "Perabot",
            lokasi = "Gedung C R.102",
            deskripsi = "Sandaran kursi kuliah baris kedua patah dan membahayakan."
        )
        assertTrue(result is SaveNoteResult.NotFound)
        assertEquals(0, repo.observeCount().first())
    }

    @Test
    fun `urutan terbaru dan terlama menggunakan waktuDibuat dan ID sebagai pembeda`() = runTest {
        val dao = FakeFacilityNoteDao()
        val repo = FacilityNoteRepository(dao) { 10_000L }

        val id1 = (repo.createNote("Judul Pertama", "Jaringan", "Lab 1", "WiFi sering putus saat praktikum berlangsung.") as SaveNoteResult.Success).noteId
        val id2 = (repo.createNote("Judul Kedua", "Kebersihan", "Lab 2", "Tempat sampah penuh dan belum dibersihkan.") as SaveNoteResult.Success).noteId

        val latest = repo.observeNotes(SortOrder.TERBARU).first()
        assertEquals(listOf(id2, id1), latest.map { it.id })

        val oldest = repo.observeNotes(SortOrder.TERLAMA).first()
        assertEquals(listOf(id1, id2), oldest.map { it.id })
    }
}
