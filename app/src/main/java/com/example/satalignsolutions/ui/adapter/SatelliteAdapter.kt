package com.example.satalignsolutions.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.satalignsolutions.data.model.Satellite
import com.example.satalignsolutions.databinding.ItemSatelliteBinding

/**
 * Adapter for displaying satellites in RecyclerView
 */
class SatelliteAdapter(
    private val onSatelliteClick: (Satellite) -> Unit,
    private val onFavoriteClick: (Satellite) -> Unit
) : ListAdapter<Satellite, SatelliteAdapter.SatelliteViewHolder>(SatelliteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SatelliteViewHolder {
        val binding = ItemSatelliteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SatelliteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SatelliteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class SatelliteViewHolder(
        private val binding: ItemSatelliteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(satellite: Satellite) {
            binding.apply {
                tvSatelliteName.text = satellite.name
                tvSatellitePosition.text = satellite.getFormattedLongitude()
                tvSatelliteDetails.text = buildString {
                    append("${satellite.band.name.replace("_", " ")}")
                    satellite.country?.let { append(" • $it") }
                    satellite.region?.let { append(" • $it") }
                }

                // Favorite button state
                ivFavorite.setImageResource(
                    if (satellite.isFavorite) {
                        android.R.drawable.btn_star_big_on
                    } else {
                        android.R.drawable.btn_star_big_off
                    }
                )

                // Click listeners
                root.setOnClickListener { onSatelliteClick(satellite) }
                ivFavorite.setOnClickListener { onFavoriteClick(satellite) }
            }
        }
    }

    class SatelliteDiffCallback : DiffUtil.ItemCallback<Satellite>() {
        override fun areItemsTheSame(oldItem: Satellite, newItem: Satellite): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Satellite, newItem: Satellite): Boolean {
            return oldItem == newItem
        }
    }
}
