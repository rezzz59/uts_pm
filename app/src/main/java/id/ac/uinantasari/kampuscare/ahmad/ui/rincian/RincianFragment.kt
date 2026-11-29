package id.ac.uinantasari.kampuscare.ahmad.ui.rincian

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import id.ac.uinantasari.kampuscare.ahmad.KampusCareApp
import id.ac.uinantasari.kampuscare.ahmad.MainActivity
import id.ac.uinantasari.kampuscare.ahmad.R
import id.ac.uinantasari.kampuscare.ahmad.data.local.FacilityNoteEntity
import id.ac.uinantasari.kampuscare.ahmad.databinding.FragmentRincianBinding
import id.ac.uinantasari.kampuscare.ahmad.ui.DateFormatter
import id.ac.uinantasari.kampuscare.ahmad.ui.viewmodel.DetailUiState
import id.ac.uinantasari.kampuscare.ahmad.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class RincianFragment : Fragment() {

    private var _binding: FragmentRincianBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels {
        val app = requireActivity().application as KampusCareApp
        MainViewModel.Factory(app.repository, app.sortPreferences)
    }

    private var currentNote: FacilityNoteEntity? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRincianBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val noteId = arguments?.getLong(ARG_NOTE_ID, -1L) ?: -1L
        viewModel.selectNote(noteId)

        binding.btnEdit.setOnClickListener {
            currentNote?.let { note ->
                (activity as? MainActivity)?.openEditForm(note.id)
            }
        }

        binding.btnDelete.setOnClickListener {
            currentNote?.let { note ->
                showDeleteConfirmation(note)
            }
        }

        binding.btnBackToList.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.detailState.collect { state ->
                    when (state) {
                        DetailUiState.Loading -> {
                            binding.progressDetail.isVisible = true
                            binding.layoutDetailContent.isVisible = false
                            binding.layoutNotFound.isVisible = false
                        }
                        is DetailUiState.Found -> {
                            currentNote = state.note
                            binding.progressDetail.isVisible = false
                            binding.layoutDetailContent.isVisible = true
                            binding.layoutNotFound.isVisible = false
                            bindNote(state.note)
                        }
                        DetailUiState.NotFound, is DetailUiState.Error -> {
                            currentNote = null
                            binding.progressDetail.isVisible = false
                            binding.layoutDetailContent.isVisible = false
                            binding.layoutNotFound.isVisible = true
                        }
                    }
                }
            }
        }
    }

    private fun bindNote(note: FacilityNoteEntity) {
        binding.tvDetailTitle.text = note.judul
        binding.tvDetailCategory.text = note.kategori
        binding.tvDetailLocation.text = note.lokasi
        binding.tvDetailCreatedAt.text = DateFormatter.formatTimestamp(note.waktuDibuat)
        binding.tvDetailId.text = "#${note.id}"
        binding.tvDetailDescription.text = note.deskripsi
    }

    private fun showDeleteConfirmation(note: FacilityNoteEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_dialog_title)
            .setMessage(getString(R.string.delete_dialog_message, note.judul))
            .setNegativeButton(R.string.delete_dialog_cancel, null)
            .setPositiveButton(R.string.delete_dialog_confirm) { _, _ ->
                viewModel.deleteNote(note.id)
                parentFragmentManager.popBackStack()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_NOTE_ID = "arg_note_id"

        fun newInstance(noteId: Long): RincianFragment {
            return RincianFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_NOTE_ID, noteId)
                }
            }
        }
    }
}
