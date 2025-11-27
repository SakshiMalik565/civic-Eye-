package com.urbanfixers.civiceye

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ComplaintsAdapter(private val complaints: List<Complaint>) : RecyclerView.Adapter<ComplaintsAdapter.ComplaintViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComplaintViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        return ComplaintViewHolder(view)
    }

    override fun onBindViewHolder(holder: ComplaintViewHolder, position: Int) {
        val complaint = complaints[position]
        holder.title.text = complaint.issueType + " - " + complaint.status
        holder.subtitle.text = complaint.location + " | " + complaint.authority
    }

    override fun getItemCount() = complaints.size

    class ComplaintViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(android.R.id.text1)
        val subtitle: TextView = itemView.findViewById(android.R.id.text2)
    }
} 