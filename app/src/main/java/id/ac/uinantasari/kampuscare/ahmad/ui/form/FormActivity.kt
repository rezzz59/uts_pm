package id.ac.uinantasari.kampuscare.ahmad.ui.form

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import id.ac.uinantasari.kampuscare.ahmad.KampusCareApp
import id.ac.uinantasari.kampuscare.ahmad.R
import id.ac.uinantasari.kampuscare.ahmad.data.repository.FacilityNoteRepository
import id.ac.uinantasari.kampuscare.ahmad.databinding.ActivityFormBinding
import id.ac.uinantasari.kampuscare.ahmad.ui.viewmodel.FormEvent
import id.ac.uinantasari.kampuscare.ahmad.ui.viewmodel.FormViewModel
import kotlinx.coroutines.launch

class FormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormBinding
    private val noteId: Long by lazy { intent.getLongExtra(EXTRA_NOTE_ID, -1L) }

    private val viewModel: FormViewModel by viewModels {
        val app = application as KampusCareApp
        FormViewModel.Factory(this, app.repository, noteId)
    }

    private var isSyncingFields = false
    private var hasPopulatedInitialFields = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG_LIFECYCLE, "FormActivity.onCreate(noteId=$noteId, savedInstanceState=${savedInstanceState != null})")

        binding = ActivityFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupCategoryDropdown()
        setupListeners()
        observeViewModel()
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG_LIFECYCLE, "FormActivity.onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG_LIFECYCLE, "FormActivity.onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG_LIFECYCLE, "FormActivity.onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG_LIFECYCLE, "FormActivity.onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG_LIFECYCLE, "FormActivity.onDestroy")
    }

    private fun setupToolbar() {
        binding.toolbarForm.title = if (noteId > 0L) {
            getString(R.string.form_title_edit)
        } else {
            getString(R.string.form_title_add)
        }
        binding.toolbarForm.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        binding.toolbarForm.setNavigationContentDescription(R.string.rincian_back_to_list)
        binding.toolbarForm.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupCategoryDropdown() {
        val options = listOf(getString(R.string.cat_placeholder)) + FacilityNoteRepository.VALID_CATEGORIES
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, options)
        binding.actKategori.setAdapter(adapter)
    }

    private fun setupListeners() {
        binding.etJudul.doAfterTextChanged { text ->
            if (!isSyncingFields) {
                viewModel.onJudulChanged(text?.toString().orEmpty())
            }
        }

        binding.actKategori.setOnItemClickListener { parent, _, position, _ ->
            if (!isSyncingFields) {
                val selected = parent.getItemAtPosition(position)?.toString().orEmpty()
                viewModel.onKategoriChanged(selected)
            }
        }

        binding.etLokasi.doAfterTextChanged { text ->
            if (!isSyncingFields) {
                viewModel.onLokasiChanged(text?.toString().orEmpty())
            }
        }

        binding.etDeskripsi.doAfterTextChanged { text ->
            if (!isSyncingFields) {
                viewModel.onDeskripsiChanged(text?.toString().orEmpty())
            }
        }

        binding.btnSimpan.setOnClickListener {
            viewModel.submit()
        }

        binding.btnFormBack.setOnClickListener {
            finish()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        binding.progressFormLoad.isVisible = state.isLoading
                        binding.layoutFormNotFound.isVisible = !state.isLoading && state.isNotFound
                        binding.layoutFormContent.isVisible = !state.isLoading && !state.isNotFound

                        if (!state.isLoading && !state.isNotFound && !hasPopulatedInitialFields) {
                            hasPopulatedInitialFields = true
                            isSyncingFields = true
                            if (binding.etJudul.text?.toString() != state.judul) {
                                binding.etJudul.setText(state.judul)
                            }
                            if (state.kategori.isNotEmpty()) {
                                binding.actKategori.setText(state.kategori, false)
                            } else if (binding.actKategori.text.isNullOrEmpty()) {
                                binding.actKategori.setText(getString(R.string.cat_placeholder), false)
                            }
                            if (binding.etLokasi.text?.toString() != state.lokasi) {
                                binding.etLokasi.setText(state.lokasi)
                            }
                            if (binding.etDeskripsi.text?.toString() != state.deskripsi) {
                                binding.etDeskripsi.setText(state.deskripsi)
                            }
                            isSyncingFields = false
                        }

                        binding.tilJudul.error = state.errors.judulError
                        binding.tilKategori.error = state.errors.kategoriError
                        binding.tilLokasi.error = state.errors.lokasiError
                        binding.tilDeskripsi.error = state.errors.deskripsiError

                        binding.btnSimpan.isEnabled = !state.isSubmitting
                        binding.btnSimpan.setText(
                            if (state.isSubmitting) R.string.form_btn_saving else R.string.form_btn_save
                        )
                    }
                }

                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is FormEvent.SaveSuccess -> {
                                val resultIntent = Intent().putExtra(EXTRA_IS_NEW, event.isNew)
                                setResult(Activity.RESULT_OK, resultIntent)
                                finish()
                            }
                            is FormEvent.ShowMessage -> {
                                Snackbar.make(binding.root, event.message, Snackbar.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }

    companion object {
        private const val TAG_LIFECYCLE = "KampusCareLifecycle"
        const val EXTRA_NOTE_ID = "extra_note_id"
        const val EXTRA_IS_NEW = "extra_is_new"

        fun newAddIntent(context: Context): Intent {
            return Intent(context, FormActivity::class.java)
        }

        fun newEditIntent(context: Context, noteId: Long): Intent {
            return Intent(context, FormActivity::class.java).apply {
                putExtra(EXTRA_NOTE_ID, noteId)
            }
        }
    }
}
