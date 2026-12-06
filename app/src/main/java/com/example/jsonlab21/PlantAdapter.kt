package com.example.jsonpr9

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PlantAdapter : RecyclerView.Adapter<PlantAdapter.VH>() {

    private var items: List<Plant> = emptyList()

    fun submit(list: List<Plant>) {
        items = list
        notifyDataSetChanged()
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(android.R.id.text1)
        val info: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        val water = p.care?.water ?: "нет данных"
        holder.title.text = p.name
        holder.info.text = "Высота: ${p.heightCm} см | Полив: $water | Цветов: ${p.colors.size}"
    }

    override fun getItemCount() = items.size
}
