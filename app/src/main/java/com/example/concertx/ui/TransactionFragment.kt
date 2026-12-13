package com.example.concertx.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.concertx.R
import com.example.concertx.data.DatabaseHelper
import com.example.concertx.data.TransactionItem
import com.example.concertx.util.SessionManager

class TransactionFragment : Fragment(R.layout.fragment_transaction) {

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private lateinit var adapter: TransactionAdapter
    private lateinit var tvEmpty: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = DatabaseHelper(requireContext())
        session = SessionManager(requireContext())

        val rvTransactions = view.findViewById<RecyclerView>(R.id.rvTransactions)
        tvEmpty = view.findViewById(R.id.tvEmpty)

        adapter = TransactionAdapter(
            ArrayList(),
            { item, quantity -> updateTransaction(item, quantity) },
            { item -> confirmDelete(item) }
        )
        rvTransactions.layoutManager = LinearLayoutManager(requireContext())
        rvTransactions.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadTransactions()
    }

    private fun loadTransactions() {
        val list = db.getTransactionsByUser(session.getUserId())
        adapter.setData(list)

        if (list.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
        } else {
            tvEmpty.visibility = View.GONE
        }
    }

    private fun updateTransaction(item: TransactionItem, quantity: Int) {
        val result = db.updateTransactionQuantity(item.id, quantity)
        if (result == 1) {
            Toast.makeText(requireContext(), "Jumlah tiket berhasil diubah", Toast.LENGTH_SHORT).show()
            loadTransactions()
        } else if (result == -1) {
            Toast.makeText(requireContext(), "Jumlah melebihi stok yang tersedia", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Gagal mengubah transaksi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmDelete(item: TransactionItem) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Transaksi")
            .setMessage("Yakin ingin menghapus transaksi ${item.title}?")
            .setPositiveButton("Hapus") { _, _ ->
                if (db.deleteTransaction(item.id)) {
                    Toast.makeText(requireContext(), "Transaksi dihapus", Toast.LENGTH_SHORT).show()
                    loadTransactions()
                } else {
                    Toast.makeText(requireContext(), "Gagal menghapus transaksi", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
