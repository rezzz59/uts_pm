package id.ac.uinantasari.kampuscare.ahmad.ui.daftar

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
import androidx.recyclerview.widget.LinearLayoutManager
import id.ac.uinantasari.kampuscare.ahmad.KampusCareApp
import id.ac.uinantasari.kampuscare.ahmad.MainActivity
import id.ac.uinantasari.kampuscare.ahmad.R
import id.ac.uinantasari.kampuscare.ahmad.data.prefs.SortOrder
import id.ac.uinantasari.kampuscare.ahmad.databinding.FragmentDaftarBinding
import id.ac.uinantasari.kampuscare.ahmad.ui.viewmodel.MainViewModel
import id.ac.uinantasari.kampuscare.ahmad.ui.viewmodel.NotesListUiState
import kotlinx.coroutines.launch

class DaftarFragment : Fragment() {

    private var _binding: FragmentDaftarBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels {
        val app = requireActivity().application as KampusCareApp
        MainViewModel.Factory(app.repository, app.sortPreferences)
    }

    private lateinit var adapter: FacilityNoteAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDaftarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = FacilityNoteAdapter { note ->
            (activity as? MainActivity)?.openDetail(note.id)
        }

        binding.rvNotes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvNotes.adapter = adapter

        binding.fabAddNote.setOnClickListener {
            (activity as? MainActivity)?.openAddForm()
        }

        binding.btnEmptyAdd.setOnClickListener {
            (activity as? MainActivity)?.openAddForm()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.sortOrder.collect { order ->
                        binding.tvSortIndicator.setText(
                            if (order == SortOrder.TERBARU) {
                                R.string.daftar_sort_indicator_latest
                            } else {
                                R.string.daftar_sort_indicator_oldest
                            }
                        )
                    }
                }
                launch {
                    viewModel.notesListState.collect { state ->
                        when (state) {
                            NotesListUiState.Loading -> {
                                binding.progressLoading.isVisible = true
                                binding.rvNotes.isVisible = false
                                binding.layoutEmpty.isVisible = false
                            }
                            NotesListUiState.Empty -> {
                                binding.progressLoading.isVisible = false
                                binding.rvNotes.isVisible = false
                                binding.layoutEmpty.isVisible = true
                                binding.tvListCount.text = getString(R.string.beranda_count_format, 0)
                                adapter.submitList(emptyList())
                            }
                            is NotesListUiState.Success -> {
                                binding.progressLoading.isVisible = false
                                binding.rvNotes.isVisible = true
                                binding.layoutEmpty.isVisible = false
                                binding.tvListCount.text = getString(R.string.beranda_count_format, state.notes.size)
                                adapter.submitList(state.notes)
                            }
                            is NotesListUiState.Error -> {
                                binding.progressLoading.isVisible = false
                                binding.rvNotes.isVisible = false
                                binding.layoutEmpty.isVisible = true
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
