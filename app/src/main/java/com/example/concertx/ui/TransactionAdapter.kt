package com.example.concertx.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.concertx.R
import com.example.concertx.data.TransactionItem

class TransactionAdapter(
    private var list: List<TransactionItem>,
    private val onUpdate: (TransactionItem, Int) -> Unit,
    private val onDelete: (TransactionItem) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivPoster: ImageView = itemView.findViewById(R.id.ivPoster)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvVenue: TextView = itemView.findViewById(R.id.tvVenue)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val etQuantity: EditText = itemView.findViewById(R.id.etQuantity)
        val btnUpdate: Button = itemView.findViewById(R.id.btnUpdate)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val item = list[position]

        holder.tvTitle.text = item.title
        holder.tvVenue.text = item.venue
        holder.tvDate.text = item.date
        holder.tvQuantity.text = "Jumlah tiket: ${item.quantity}"

        holder.etQuantity.setText("")
        holder.etQuantity.error = null

        val context = holder.itemView.context
        val resId = context.resources.getIdentifier(item.image, "drawable", context.packageName)
        if (resId != 0) {
            holder.ivPoster.setImageResource(resId)
        } else {
            holder.ivPoster.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.btnUpdate.setOnClickListener {
            val text = holder.etQuantity.text.toString().trim()

            if (text.isEmpty()) {
                holder.etQuantity.error = "Jumlah tiket harus diisi"
                return@setOnClickListener
            }

            val quantity = text.toIntOrNull()
            if (quantity == null || quantity <= 0) {
                holder.etQuantity.error = "Jumlah tiket harus berupa angka lebih dari 0"
                return@setOnClickListener
            }

            onUpdate(item, quantity)
        }

        holder.btnDelete.setOnClickListener {
            onDelete(item)
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<TransactionItem>) {
        list = newList
        notifyDataSetChanged()
    }
}
