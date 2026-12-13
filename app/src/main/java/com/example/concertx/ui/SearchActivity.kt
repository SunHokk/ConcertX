package com.example.concertx.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.concertx.R
import com.example.concertx.data.DatabaseHelper

class SearchActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: ConcertAdapter
    private lateinit var etSearch: EditText
    private lateinit var rvResults: RecyclerView
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        db = DatabaseHelper(this)

        etSearch = findViewById(R.id.etSearch)
        rvResults = findViewById(R.id.rvResults)
        tvEmpty = findViewById(R.id.tvEmpty)

        adapter = ConcertAdapter(ArrayList()) { concert ->
            val intent = Intent(this, ConcertDetailActivity::class.java)
            intent.putExtra("concert_id", concert.id)
            startActivity(intent)
        }
        rvResults.layoutManager = LinearLayoutManager(this)
        rvResults.adapter = adapter

        etSearch.doAfterTextChanged {
            search()
        }

        search()
    }

    private fun search() {
        val keyword = etSearch.text.toString().trim()

        val results = if (keyword.isEmpty()) {
            db.getAllConcerts()
        } else {
            db.searchConcerts(keyword)
        }

        adapter.setData(results)

        if (results.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
        } else {
            tvEmpty.visibility = View.GONE
        }
    }
}
