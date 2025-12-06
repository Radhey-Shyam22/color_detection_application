package com.radiumix.colorpicker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ColorHistoryAdapter(
    private val colors: MutableList<ColorInfo>,
    private val onColorClick: (ColorInfo) -> Unit,
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<ColorHistoryAdapter.ColorViewHolder>() {

    inner class ColorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val colorPreview: View = itemView.findViewById(R.id.colorPreview)
        val hexText: TextView = itemView.findViewById(R.id.hexText)
        val rgbText: TextView = itemView.findViewById(R.id.rgbText)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)

        fun bind(colorInfo: ColorInfo, position: Int) {
            colorPreview.setBackgroundColor(colorInfo.color)
            hexText.text = colorInfo.hex
            rgbText.text = colorInfo.rgb

            itemView.setOnClickListener {
                onColorClick(colorInfo)
            }

            btnDelete.setOnClickListener {
                onDeleteClick(position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ColorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_color_history, parent, false)
        return ColorViewHolder(view)
    }

    override fun onBindViewHolder(holder: ColorViewHolder, position: Int) {
        holder.bind(colors[position], position)
    }

    override fun getItemCount() = colors.size

    fun removeAt(position: Int) {
        colors.removeAt(position)
        notifyItemRemoved(position)
    }

    fun clear() {
        colors.clear()
        notifyDataSetChanged()
    }
}
