package com.example.socialmediaapplication

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.socialmediaapplication.databinding.ItemStoryBinding

class StoryAdapter(private val items: List<Story>) :
    RecyclerView.Adapter<StoryAdapter.VH>() {

    inner class VH(val b: ItemStoryBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemStoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = items[position]
        holder.b.imgAvatar.setImageResource(s.avatarRes)
        holder.b.tvUsername.text = s.username
    }

    override fun getItemCount() = items.size
}
