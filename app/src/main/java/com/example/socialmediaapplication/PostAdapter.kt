package com.example.socialmediaapplication

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.example.socialmediaapplication.databinding.ItemPostBinding

class PostAdapter(
    initial: List<Post>,
    private val onEdit: (Post) -> Unit,
    private val onDelete: (Post) -> Unit
) : RecyclerView.Adapter<PostAdapter.VH>() {

    private var items: List<Post> = initial
    fun submit(list: List<Post>) { items = list; notifyDataSetChanged() }

    inner class VH(val b: ItemPostBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        with(holder.b) {
            tvUsername.text = p.username
            tvCaption.text  = p.caption

            when {
                !p.imageUri.isNullOrBlank() -> {
                    val f = java.io.File(p.imageUri)
                    if (f.exists()) ivPhoto.setImageURI(Uri.fromFile(f))
                    else ivPhoto.setImageResource(R.drawable.demo_placeholder)
                }
                p.imageRes != null -> ivPhoto.setImageResource(p.imageRes)
                else -> ivPhoto.setImageResource(R.drawable.demo_placeholder)

            }

            btnMore.setOnClickListener { v ->
                PopupMenu(v.context, v).apply {
                    menuInflater.inflate(R.menu.menu, menu)
                    setOnMenuItemClickListener {
                        when (it.itemId) {
                            R.id.action_edit   -> onEdit(p)
                            R.id.action_delete -> onDelete(p)
                        }
                        true
                    }
                }.show()
            }
        }
    }

    override fun getItemCount() = items.size
}
