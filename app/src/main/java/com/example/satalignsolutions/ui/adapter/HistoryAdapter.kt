package com.example.satalignsolutions.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.satalignsolutions.data.model.AlignmentData
import com.example.satalignsolutions.data.model.SignalQuality
import com.example.satalignsolutions.databinding.ItemHistoryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Adapter for displaying alignment history in RecyclerView
 */
class HistoryAdapter(
    private val onDeleteClick: (AlignmentData) -> Unit,
    private val onItemClick: (AlignmentData) -> Unit = {}
) : ListAdapter<AlignmentData, HistoryAdapter.HistoryViewHolder>(HistoryDiffCallback()) {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HistoryViewHolder(
        private val binding: ItemHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(alignment: AlignmentData) {
            binding.apply {
                // Satellite name and date
                tvSatelliteName.text = alignment.satelliteName
                tvDate.text = dateFormat.format(Date(alignment.timestamp))

                // Location info
                tvLocation.text = String.format(
                    Locale.getDefault(),
                    "%.4f°, %.4f°",
                    alignment.userLatitude,
                    alignment.userLongitude
                )

                // Alignment angles
                tvAzimuth.text = alignment.getFormattedAzimuth()
                tvElevation.text = alignment.getFormattedElevation()

                // Signal quality
                val quality = alignment.getQualityColor()
                tvSignalQuality.text = "${alignment.signalQuality}% - ${quality.label}"
                progressSignalQuality.progress = alignment.signalQuality

                // Status indicator
                ivStatus.setImageResource(
                    if (alignment.isAligned) {
                        android.R.drawable.presence_online
                    } else {
                        android.R.drawable.presence_busy
                    }
                )

                // Click listeners
                btnDelete.setOnClickListener { onDeleteClick(alignment) }
                root.setOnClickListener { onItemClick(alignment) }
            }
        }
    }

    class HistoryDiffCallback : DiffUtil.ItemCallback<AlignmentData>() {
        override fun areItemsTheSame(oldItem: AlignmentData, newItem: AlignmentData): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AlignmentData, newItem: AlignmentData): Boolean {
            return oldItem == newItem
        }
    }
}
