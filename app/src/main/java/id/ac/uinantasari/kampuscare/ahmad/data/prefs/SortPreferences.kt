package id.ac.uinantasari.kampuscare.ahmad.data.prefs

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SortOrder {
    TERBARU,
    TERLAMA
}

/**
 * Pengelola preferensi urutan daftar catatan menggunakan SharedPreferences.
 */
class SortPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _sortOrder = MutableStateFlow(readSortOrder())
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    private fun readSortOrder(): SortOrder {
        val raw = prefs.getString(KEY_SORT_ORDER, SortOrder.TERBARU.name)
        return runCatching { SortOrder.valueOf(raw ?: SortOrder.TERBARU.name) }
            .getOrDefault(SortOrder.TERBARU)
    }

    fun setSortOrder(order: SortOrder) {
        prefs.edit().putString(KEY_SORT_ORDER, order.name).apply()
        _sortOrder.value = order
    }

    companion object {
        private const val PREFS_NAME = "kampuscare_prefs"
        private const val KEY_SORT_ORDER = "sort_order"
    }
}
