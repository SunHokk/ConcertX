package com.example.concertx.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.concertx.R
import com.example.concertx.data.Concert

class ConcertAdapter(
    private var list: List<Concert>,
    private val onItemClick: (Concert) -> Unit
) : RecyclerView.Adapter<ConcertAdapter.ConcertViewHolder>() {

    class ConcertViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivPoster: ImageView = itemView.findViewById(R.id.ivPoster)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvVenue: TextView = itemView.findViewById(R.id.tvVenue)
        val tvCity: TextView = itemView.findViewById(R.id.tvCity)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConcertViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_concert, parent, false)
        return ConcertViewHolder(view)
    }

    override fun onBindViewHolder(holder: ConcertViewHolder, position: Int) {
        val concert = list[position]

        holder.tvTitle.text = concert.title
        holder.tvVenue.text = concert.venue
        holder.tvCity.text = concert.city
        holder.tvDate.text = concert.date

        val context = holder.itemView.context
        val resId = context.resources.getIdentifier(concert.image, "drawable", context.packageName)
        if (resId != 0) {
            holder.ivPoster.setImageResource(resId)
        } else {
            holder.ivPoster.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.itemView.setOnClickListener {
            onItemClick(concert)
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<Concert>) {
        list = newList
        notifyDataSetChanged()
    }
}
