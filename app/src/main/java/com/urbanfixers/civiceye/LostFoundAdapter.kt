package com.urbanfixers.civiceye

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LostFoundAdapter(private val items: List<LostFoundItem>) : RecyclerView.Adapter<LostFoundAdapter.LostFoundViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LostFoundViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        return LostFoundViewHolder(view)
    }

    override fun onBindViewHolder(holder: LostFoundViewHolder, position: Int) {
        val item = items[position]
        holder.title.text = if (item.isFound) "Found: " + item.description else "Lost: " + item.description
        holder.subtitle.text = item.location
    }

    override fun getItemCount() = items.size

    class LostFoundViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(android.R.id.text1)
        val subtitle: TextView = itemView.findViewById(android.R.id.text2)
    }
} 