package id.ac.uinantasari.kampuscare.ahmad.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO untuk operasi CRUD catatan fasilitas kampus pada SQLite via Room.
 */
@Dao
interface FacilityNoteDao {

    @Query("SELECT * FROM facility_notes ORDER BY waktuDibuat DESC, id DESC")
    fun observeAllLatest(): Flow<List<FacilityNoteEntity>>

    @Query("SELECT * FROM facility_notes ORDER BY waktuDibuat ASC, id ASC")
    fun observeAllOldest(): Flow<List<FacilityNoteEntity>>

    @Query("SELECT COUNT(*) FROM facility_notes")
    fun observeCount(): Flow<Int>

    @Query("SELECT * FROM facility_notes WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<FacilityNoteEntity?>

    @Query("SELECT * FROM facility_notes WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FacilityNoteEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(note: FacilityNoteEntity): Long

    @Update
    suspend fun update(note: FacilityNoteEntity): Int

    @Query("DELETE FROM facility_notes WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
