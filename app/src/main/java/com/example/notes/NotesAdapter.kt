package com.example.notes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.notes.databinding.ItemNoteBinding

class NotesAdapter(private val onClick: (Note) -> Unit) :
    RecyclerView.Adapter<NotesAdapter.Holder>() {

    private var items: List<Note> = emptyList()

    fun submit(list: List<Note>) {
        items = list
        notifyDataSetChanged()
    }

    class Holder(val b: ItemNoteBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val note = items[position]
        val context = holder.itemView.context
        holder.b.itemTitle.text =
            if (note.pinned) context.getString(R.string.pinned_title, note.title) else note.title
        holder.b.itemText.text = note.text
        holder.itemView.setOnClickListener { onClick(note) }
    }
}
