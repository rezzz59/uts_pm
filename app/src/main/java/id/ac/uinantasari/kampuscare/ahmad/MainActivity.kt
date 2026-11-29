package id.ac.uinantasari.kampuscare.ahmad

import android.app.Activity
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import id.ac.uinantasari.kampuscare.ahmad.databinding.ActivityMainBinding
import id.ac.uinantasari.kampuscare.ahmad.ui.beranda.BerandaFragment
import id.ac.uinantasari.kampuscare.ahmad.ui.daftar.DaftarFragment
import id.ac.uinantasari.kampuscare.ahmad.ui.form.FormActivity
import id.ac.uinantasari.kampuscare.ahmad.ui.pengaturan.PengaturanFragment
import id.ac.uinantasari.kampuscare.ahmad.ui.rincian.RincianFragment
import id.ac.uinantasari.kampuscare.ahmad.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: MainViewModel by viewModels {
        val app = application as KampusCareApp
        MainViewModel.Factory(app.repository, app.sortPreferences)
    }

    private val formLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val isNew = result.data?.getBooleanExtra(FormActivity.EXTRA_IS_NEW, true) ?: true
            val msgRes = if (isNew) R.string.msg_note_created else R.string.msg_note_updated
            Snackbar.make(binding.root, msgRes, Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG_LIFECYCLE, "MainActivity.onCreate(savedInstanceState=${savedInstanceState != null})")

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNavigation(savedInstanceState)
        observeEvents()
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG_LIFECYCLE, "MainActivity.onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG_LIFECYCLE, "MainActivity.onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG_LIFECYCLE, "MainActivity.onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG_LIFECYCLE, "MainActivity.onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG_LIFECYCLE, "MainActivity.onDestroy")
    }

    private fun setupNavigation(savedInstanceState: Bundle?) {
        binding.toolbar.setNavigationOnClickListener {
            supportFragmentManager.popBackStack()
        }

        supportFragmentManager.addOnBackStackChangedListener {
            updateToolbarAndBottomBar()
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            supportFragmentManager.popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE)
            when (item.itemId) {
                R.id.nav_beranda -> switchRootFragment(BerandaFragment(), getString(R.string.app_name))
                R.id.nav_daftar -> switchRootFragment(DaftarFragment(), getString(R.string.daftar_title))
                R.id.nav_pengaturan -> switchRootFragment(PengaturanFragment(), getString(R.string.pengaturan_title))
                else -> false
            }
        }

        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = R.id.nav_beranda
        } else {
            updateToolbarAndBottomBar()
        }
    }

    private fun switchRootFragment(fragment: Fragment, title: String): Boolean {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
        binding.toolbar.title = title
        updateToolbarAndBottomBar()
        return true
    }

    private fun updateToolbarAndBottomBar() {
        val inDetail = supportFragmentManager.backStackEntryCount > 0
        binding.bottomNavigation.isVisible = !inDetail
        if (inDetail) {
            binding.toolbar.title = getString(R.string.rincian_title)
            binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
            binding.toolbar.setNavigationContentDescription(R.string.rincian_back_to_list)
        } else {
            binding.toolbar.navigationIcon = null
            binding.toolbar.title = when (binding.bottomNavigation.selectedItemId) {
                R.id.nav_daftar -> getString(R.string.daftar_title)
                R.id.nav_pengaturan -> getString(R.string.pengaturan_title)
                else -> getString(R.string.app_name)
            }
        }
    }

    private fun observeEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { msg ->
                    Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun navigateToDaftarTab() {
        binding.bottomNavigation.selectedItemId = R.id.nav_daftar
    }

    fun openAddForm() {
        formLauncher.launch(FormActivity.newAddIntent(this))
    }

    fun openEditForm(noteId: Long) {
        formLauncher.launch(FormActivity.newEditIntent(this, noteId))
    }

    fun openDetail(noteId: Long) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, RincianFragment.newInstance(noteId))
            .addToBackStack(TAG_DETAIL)
            .commit()
    }

    companion object {
        private const val TAG_LIFECYCLE = "KampusCareLifecycle"
        private const val TAG_DETAIL = "detail"
    }
}
