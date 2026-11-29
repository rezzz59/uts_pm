package id.ac.uinantasari.kampuscare.ahmad.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.ac.uinantasari.kampuscare.ahmad.data.local.FacilityNoteEntity
import id.ac.uinantasari.kampuscare.ahmad.data.prefs.SortOrder
import id.ac.uinantasari.kampuscare.ahmad.data.prefs.SortPreferences
import id.ac.uinantasari.kampuscare.ahmad.data.repository.FacilityNoteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface NotesListUiState {
    data object Loading : NotesListUiState
    data object Empty : NotesListUiState
    data class Success(val notes: List<FacilityNoteEntity>) : NotesListUiState
    data class Error(val message: String) : NotesListUiState
}

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Found(val note: FacilityNoteEntity) : DetailUiState
    data object NotFound : DetailUiState
    data class Error(val message: String) : DetailUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: FacilityNoteRepository,
    private val sortPreferences: SortPreferences
) : ViewModel() {

    val sortOrder: StateFlow<SortOrder> = sortPreferences.sortOrder

    val totalCount: StateFlow<Int> = repository.observeCount()
        .catch { emit(0) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val notesListState: StateFlow<NotesListUiState> = sortOrder
        .flatMapLatest { order ->
            repository.observeNotes(order)
                .map<List<FacilityNoteEntity>, NotesListUiState> { list ->
                    if (list.isEmpty()) NotesListUiState.Empty else NotesListUiState.Success(list)
                }
                .onStart { emit(NotesListUiState.Loading) }
                .catch { e -> emit(NotesListUiState.Error(e.message ?: "Gagal memuat catatan.")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotesListUiState.Loading)

    private val selectedNoteId = MutableStateFlow<Long?>(null)

    val detailState: StateFlow<DetailUiState> = selectedNoteId
        .flatMapLatest { id ->
            if (id == null || id <= 0L) {
                flowOf(DetailUiState.NotFound)
            } else {
                repository.observeNoteById(id)
                    .map { note ->
                        if (note == null) DetailUiState.NotFound else DetailUiState.Found(note)
                    }
                    .onStart { emit(DetailUiState.Loading) }
                    .catch { e -> emit(DetailUiState.Error(e.message ?: "Gagal memuat rincian.")) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState.Loading)

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    fun selectNote(noteId: Long) {
        selectedNoteId.value = noteId
    }

    fun setSortOrder(order: SortOrder) {
        sortPreferences.setSortOrder(order)
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            val deleted = repository.deleteNote(noteId)
            if (deleted) {
                _events.emit("Catatan berhasil dihapus")
            } else {
                _events.emit("Catatan tidak ditemukan atau sudah dihapus")
            }
        }
    }

    class Factory(
        private val repository: FacilityNoteRepository,
        private val sortPreferences: SortPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, sortPreferences) as T
        }
    }
}
