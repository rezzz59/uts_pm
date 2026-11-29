package id.ac.uinantasari.kampuscare.ahmad.ui.beranda

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import id.ac.uinantasari.kampuscare.ahmad.KampusCareApp
import id.ac.uinantasari.kampuscare.ahmad.MainActivity
import id.ac.uinantasari.kampuscare.ahmad.R
import id.ac.uinantasari.kampuscare.ahmad.databinding.FragmentBerandaBinding
import id.ac.uinantasari.kampuscare.ahmad.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class BerandaFragment : Fragment() {

    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels {
        val app = requireActivity().application as KampusCareApp
        MainViewModel.Factory(app.repository, app.sortPreferences)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnTambahCatatan.setOnClickListener {
            (activity as? MainActivity)?.openAddForm()
        }

        binding.btnLihatDaftar.setOnClickListener {
            (activity as? MainActivity)?.navigateToDaftarTab()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.totalCount.collect { count ->
                    binding.tvTotalNotes.text = getString(R.string.beranda_count_format, count)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
