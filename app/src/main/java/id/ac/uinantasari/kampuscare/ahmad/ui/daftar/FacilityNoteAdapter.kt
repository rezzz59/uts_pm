package id.ac.uinantasari.kampuscare.ahmad.ui.daftar

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import id.ac.uinantasari.kampuscare.ahmad.data.local.FacilityNoteEntity
import id.ac.uinantasari.kampuscare.ahmad.databinding.ItemFacilityNoteBinding
import id.ac.uinantasari.kampuscare.ahmad.ui.DateFormatter

class FacilityNoteAdapter(
    private val onItemClick: (FacilityNoteEntity) -> Unit
) : ListAdapter<FacilityNoteEntity, FacilityNoteAdapter.NoteViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemFacilityNoteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return NoteViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class NoteViewHolder(
        private val binding: ItemFacilityNoteBinding,
        private val onItemClick: (FacilityNoteEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(note: FacilityNoteEntity) {
            binding.tvTitle.text = note.judul
            binding.tvCategory.text = note.kategori
            binding.tvLocation.text = note.lokasi
            binding.tvCreatedAt.text = DateFormatter.formatTimestamp(note.waktuDibuat)
            binding.root.setOnClickListener { onItemClick(note) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<FacilityNoteEntity>() {
        override fun areItemsTheSame(oldItem: FacilityNoteEntity, newItem: FacilityNoteEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: FacilityNoteEntity, newItem: FacilityNoteEntity): Boolean {
            return oldItem == newItem
        }
    }
}
