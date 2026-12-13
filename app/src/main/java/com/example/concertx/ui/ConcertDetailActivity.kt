package com.example.concertx.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.example.concertx.R
import com.example.concertx.data.Concert
import com.example.concertx.data.DatabaseHelper
import com.example.concertx.util.SessionManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import java.text.NumberFormat
import java.util.Locale

class ConcertDetailActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    private lateinit var ivPoster: ImageView
    private lateinit var tvTitle: TextView
    private lateinit var tvVenue: TextView
    private lateinit var tvCity: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvPrice: TextView
    private lateinit var tvStock: TextView
    private lateinit var tvDescription: TextView
    private lateinit var etQuantity: EditText
    private lateinit var btnBuy: Button

    private var concertId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        concertId = intent.getIntExtra("concert_id", -1)
        val concert = db.getConcertById(concertId)
        if (concert == null) {
            Toast.makeText(this, "Konser tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContentView(R.layout.activity_concert_detail)

        ivPoster = findViewById(R.id.ivPoster)
        tvTitle = findViewById(R.id.tvTitle)
        tvVenue = findViewById(R.id.tvVenue)
        tvCity = findViewById(R.id.tvCity)
        tvDate = findViewById(R.id.tvDate)
        tvPrice = findViewById(R.id.tvPrice)
        tvStock = findViewById(R.id.tvStock)
        tvDescription = findViewById(R.id.tvDescription)
        etQuantity = findViewById(R.id.etQuantity)
        btnBuy = findViewById(R.id.btnBuy)

        showConcert(concert)
        showMap(concert)

        btnBuy.isEnabled = false
        etQuantity.doAfterTextChanged {
            btnBuy.isEnabled = isQuantityValid()
        }

        btnBuy.setOnClickListener {
            buyTicket()
        }
    }

    private fun showConcert(concert: Concert) {
        tvTitle.text = concert.title
        tvVenue.text = concert.venue
        tvCity.text = concert.city
        tvDate.text = concert.date
        tvDescription.text = concert.description
        tvStock.text = "Stok tersedia: ${concert.stock}"

        val price = NumberFormat.getInstance(Locale("in", "ID")).format(concert.price)
        tvPrice.text = "Rp $price"

        val resId = resources.getIdentifier(concert.image, "drawable", packageName)
        if (resId != 0) {
            ivPoster.setImageResource(resId)
        } else {
            ivPoster.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun showMap(concert: Concert) {
        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment

        mapFragment.getMapAsync { googleMap ->
            val position = LatLng(concert.latitude, concert.longitude)

            val marker = googleMap.addMarker(
                MarkerOptions().position(position).title(concert.venue)
            )
            marker?.showInfoWindow()

            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 15f))
        }
    }

    private fun isQuantityValid(): Boolean {
        val quantity = etQuantity.text.toString().trim().toIntOrNull()
        return quantity != null && quantity > 0
    }

    private fun buyTicket() {
        val text = etQuantity.text.toString().trim()

        if (text.isEmpty()) {
            Toast.makeText(this, "Jumlah tiket harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val quantity = text.toIntOrNull()
        if (quantity == null || quantity <= 0) {
            Toast.makeText(this, "Jumlah tiket harus berupa angka lebih dari 0", Toast.LENGTH_SHORT).show()
            return
        }

        val concert = db.getConcertById(concertId)
        if (concert == null) {
            Toast.makeText(this, "Konser tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }
        if (quantity > concert.stock) {
            Toast.makeText(
                this,
                "Jumlah tiket melebihi stok yang tersedia (${concert.stock})",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val success = db.buyTicket(session.getUserId(), concertId, quantity)
        if (!success) {
            Toast.makeText(this, "Pembelian gagal, coba lagi", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "Pembelian tiket berhasil", Toast.LENGTH_SHORT).show()
        etQuantity.setText("")

        val updated = db.getConcertById(concertId)
        if (updated != null) {
            showConcert(updated)
        }
    }
}