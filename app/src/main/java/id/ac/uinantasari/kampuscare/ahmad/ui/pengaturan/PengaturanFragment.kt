package id.ac.uinantasari.kampuscare.ahmad.ui.pengaturan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import id.ac.uinantasari.kampuscare.ahmad.KampusCareApp
import id.ac.uinantasari.kampuscare.ahmad.MainActivity
import id.ac.uinantasari.kampuscare.ahmad.R
import id.ac.uinantasari.kampuscare.ahmad.data.prefs.SortOrder
import id.ac.uinantasari.kampuscare.ahmad.databinding.FragmentPengaturanBinding
import id.ac.uinantasari.kampuscare.ahmad.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class PengaturanFragment : Fragment() {

    private var _binding: FragmentPengaturanBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels {
        val app = requireActivity().application as KampusCareApp
        MainViewModel.Factory(app.repository, app.sortPreferences)
    }

    private var isUpdatingRadio = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPengaturanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rgSortOrder.setOnCheckedChangeListener { _, checkedId ->
            if (isUpdatingRadio) return@setOnCheckedChangeListener
            val newOrder = when (checkedId) {
                R.id.rbSortOldest -> SortOrder.TERLAMA
                else -> SortOrder.TERBARU
            }
            viewModel.setSortOrder(newOrder)
            Snackbar.make(binding.root, R.string.msg_sort_updated, Snackbar.LENGTH_SHORT).show()
        }

        binding.btnTestU15.setOnClickListener {
            // Membuka ID yang tidak ada di database untuk menguji skenario U15 secara aman
            (activity as? MainActivity)?.openDetail(999_999L)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.sortOrder.collect { order ->
                    isUpdatingRadio = true
                    when (order) {
                        SortOrder.TERBARU -> binding.rbSortLatest.isChecked = true
                        SortOrder.TERLAMA -> binding.rbSortOldest.isChecked = true
                    }
                    isUpdatingRadio = false
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
