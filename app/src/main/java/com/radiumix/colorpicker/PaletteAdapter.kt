package com.radiumix.colorpicker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PaletteAdapter(
    private val paletteColors: List<PaletteColor>,
    private val onColorClick: (PaletteColor) -> Unit
) : RecyclerView.Adapter<PaletteAdapter.PaletteViewHolder>() {

    inner class PaletteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val colorView: View = itemView.findViewById(R.id.paletteColorView)
        val colorName: TextView = itemView.findViewById(R.id.paletteColorName)
        val colorHex: TextView = itemView.findViewById(R.id.paletteColorHex)

        fun bind(paletteColor: PaletteColor) {
            colorView.setBackgroundColor(paletteColor.color)
            colorName.text = paletteColor.name
            colorHex.text = paletteColor.hex

            itemView.setOnClickListener {
                onColorClick(paletteColor)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaletteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_palette_color, parent, false)
        return PaletteViewHolder(view)
    }

    override fun onBindViewHolder(holder: PaletteViewHolder, position: Int) {
        holder.bind(paletteColors[position])
    }

    override fun getItemCount() = paletteColors.size
}
