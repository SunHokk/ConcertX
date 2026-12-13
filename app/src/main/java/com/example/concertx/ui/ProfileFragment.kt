package com.example.concertx.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.concertx.R
import com.example.concertx.data.DatabaseHelper
import com.example.concertx.util.SessionManager

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val session = SessionManager(requireContext())
        val db = DatabaseHelper(requireContext())

        val tvUsername = view.findViewById<TextView>(R.id.tvUsername)
        val tvEmail = view.findViewById<TextView>(R.id.tvEmail)
        val tvPhone = view.findViewById<TextView>(R.id.tvPhone)
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)

        val user = db.getUserById(session.getUserId())
        if (user != null) {
            tvUsername.text = user.username
            tvEmail.text = user.email
            tvPhone.text = user.phone
        }

        btnLogout.setOnClickListener {
            confirmLogout(session)
        }
    }

    private fun confirmLogout(session: SessionManager) {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Yakin ingin keluar dari akun ini?")
            .setPositiveButton("Logout") { _, _ ->
                session.clearSession()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
