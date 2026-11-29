package id.ac.uinantasari.kampuscare.ahmad.ui.viewmodel

import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.savedstate.SavedStateRegistryOwner
import id.ac.uinantasari.kampuscare.ahmad.data.repository.FacilityNoteRepository
import id.ac.uinantasari.kampuscare.ahmad.data.repository.FormValidationErrors
import id.ac.uinantasari.kampuscare.ahmad.data.repository.SaveNoteResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FormUiState(
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val isNotFound: Boolean = false,
    val isSubmitting: Boolean = false,
    val judul: String = "",
    val kategori: String = "",
    val lokasi: String = "",
    val deskripsi: String = "",
    val errors: FormValidationErrors = FormValidationErrors()
)

sealed interface FormEvent {
    data class SaveSuccess(val isNew: Boolean) : FormEvent
    data class ShowMessage(val message: String) : FormEvent
}

/**
 * ViewModel untuk FormActivity dengan SavedStateHandle agar input pengguna
 * tetap bertahan saat rotasi layar dan tidak tertimpa nilai awal database.
 */
class FormViewModel(
    private val repository: FacilityNoteRepository,
    private val savedStateHandle: SavedStateHandle,
    private val noteId: Long
) : ViewModel() {

    private val isEditMode = noteId > 0L

    private val _uiState = MutableStateFlow(
        FormUiState(
            isLoading = isEditMode && !isInitialized(),
            isEditMode = isEditMode,
            judul = savedStateHandle[KEY_JUDUL] ?: "",
            kategori = savedStateHandle[KEY_KATEGORI] ?: "",
            lokasi = savedStateHandle[KEY_LOKASI] ?: "",
            deskripsi = savedStateHandle[KEY_DESKRIPSI] ?: ""
        )
    )
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<FormEvent>()
    val events: SharedFlow<FormEvent> = _events.asSharedFlow()

    init {
        if (isEditMode && !isInitialized()) {
            loadExistingNote()
        }
    }

    private fun isInitialized(): Boolean = savedStateHandle.get<Boolean>(KEY_INITIALIZED) == true

    private fun loadExistingNote() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val note = repository.getNoteById(noteId)
            if (note == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isNotFound = true
                )
            } else {
                savedStateHandle[KEY_JUDUL] = note.judul
                savedStateHandle[KEY_KATEGORI] = note.kategori
                savedStateHandle[KEY_LOKASI] = note.lokasi
                savedStateHandle[KEY_DESKRIPSI] = note.deskripsi
                savedStateHandle[KEY_INITIALIZED] = true
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isNotFound = false,
                    judul = note.judul,
                    kategori = note.kategori,
                    lokasi = note.lokasi,
                    deskripsi = note.deskripsi
                )
            }
        }
    }

    fun onJudulChanged(value: String) {
        savedStateHandle[KEY_JUDUL] = value
        savedStateHandle[KEY_INITIALIZED] = true
        _uiState.value = _uiState.value.copy(
            judul = value,
            errors = _uiState.value.errors.copy(judulError = null)
        )
    }

    fun onKategoriChanged(value: String) {
        savedStateHandle[KEY_KATEGORI] = value
        savedStateHandle[KEY_INITIALIZED] = true
        _uiState.value = _uiState.value.copy(
            kategori = value,
            errors = _uiState.value.errors.copy(kategoriError = null)
        )
    }

    fun onLokasiChanged(value: String) {
        savedStateHandle[KEY_LOKASI] = value
        savedStateHandle[KEY_INITIALIZED] = true
        _uiState.value = _uiState.value.copy(
            lokasi = value,
            errors = _uiState.value.errors.copy(lokasiError = null)
        )
    }

    fun onDeskripsiChanged(value: String) {
        savedStateHandle[KEY_DESKRIPSI] = value
        savedStateHandle[KEY_INITIALIZED] = true
        _uiState.value = _uiState.value.copy(
            deskripsi = value,
            errors = _uiState.value.errors.copy(deskripsiError = null)
        )
    }

    fun submit() {
        val current = _uiState.value
        if (current.isSubmitting || current.isLoading || current.isNotFound) return

        viewModelScope.launch {
            _uiState.value = current.copy(isSubmitting = true)
            val result = if (isEditMode) {
                repository.updateNote(
                    id = noteId,
                    judul = current.judul,
                    kategori = current.kategori,
                    lokasi = current.lokasi,
                    deskripsi = current.deskripsi
                )
            } else {
                repository.createNote(
                    judul = current.judul,
                    kategori = current.kategori,
                    lokasi = current.lokasi,
                    deskripsi = current.deskripsi
                )
            }

            when (result) {
                is SaveNoteResult.Success -> {
                    _uiState.value = _uiState.value.copy(isSubmitting = false)
                    _events.emit(FormEvent.SaveSuccess(result.isNew))
                }
                is SaveNoteResult.ValidationFailed -> {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        errors = result.errors
                    )
                    _events.emit(FormEvent.ShowMessage("Periksa kembali kolom yang belum valid."))
                }
                SaveNoteResult.NotFound -> {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        isNotFound = true
                    )
                }
                is SaveNoteResult.Error -> {
                    _uiState.value = _uiState.value.copy(isSubmitting = false)
                    _events.emit(FormEvent.ShowMessage(result.message))
                }
            }
        }
    }

    class Factory(
        owner: SavedStateRegistryOwner,
        private val repository: FacilityNoteRepository,
        private val noteId: Long
    ) : AbstractSavedStateViewModelFactory(owner, null) {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            key: String,
            modelClass: Class<T>,
            handle: SavedStateHandle
        ): T {
            return FormViewModel(repository, handle, noteId) as T
        }
    }

    companion object {
        private const val KEY_JUDUL = "key_judul"
        private const val KEY_KATEGORI = "key_kategori"
        private const val KEY_LOKASI = "key_lokasi"
        private const val KEY_DESKRIPSI = "key_deskripsi"
        private const val KEY_INITIALIZED = "key_initialized"
    }
}
