package com.example.concertx

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ConcertDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_concert_detail)

        val concertId = intent.getIntExtra("concert_id", -1)
        val concert = DatabaseHelper(this).getConcertById(concertId)

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        if (concert != null) {
            tvTitle.text = concert.title
        } else {
            tvTitle.text = "Konser tidak ditemukan"
        }
    }
}
