package com.example.concertx.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.example.concertx.R
import com.example.concertx.data.Concert
import com.example.concertx.data.DatabaseHelper

class HomeFragment : Fragment() {

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: ConcertAdapter
    private lateinit var rvConcerts: RecyclerView
    private lateinit var ivSearch: ImageView
    private lateinit var tvEmpty: TextView

    private val concertUrl =
        "https://gist.githubusercontent.com/axelkrnwn/31139c9cfee4aca4acee3a36907a8c7e/raw/f4be1d6783d4331363e92b1bc450bf77259ea07c/concertx.json"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = DatabaseHelper(requireContext())

        rvConcerts = view.findViewById(R.id.rvConcerts)
        ivSearch = view.findViewById(R.id.ivSearch)
        tvEmpty = view.findViewById(R.id.tvEmpty)

        adapter = ConcertAdapter(ArrayList()) { concert ->
            val intent = Intent(requireContext(), ConcertDetailActivity::class.java)
            intent.putExtra("concert_id", concert.id)
            startActivity(intent)
        }
        rvConcerts.layoutManager = LinearLayoutManager(requireContext())
        rvConcerts.adapter = adapter

        ivSearch.setOnClickListener {
            startActivity(Intent(requireContext(), SearchActivity::class.java))
        }

        fetchConcertsFromApi()
    }

    override fun onResume() {
        super.onResume()
        loadConcertsFromDb()
    }

    private fun loadConcertsFromDb() {
        val list = db.getAllConcerts()
        adapter.setData(list)

        if (list.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
        } else {
            tvEmpty.visibility = View.GONE
        }
    }

    private fun fetchConcertsFromApi() {
        val queue = Volley.newRequestQueue(requireContext())

        val request = JsonArrayRequest(
            Request.Method.GET, concertUrl, null,
            { response ->
                if (!isAdded) {
                    return@JsonArrayRequest
                }

                try {
                    for (i in 0 until response.length()) {
                        val obj = response.getJSONObject(i)
                        val concert = Concert(
                            obj.getInt("concertId"),
                            obj.getString("title"),
                            obj.getString("artist"),
                            obj.getString("venue"),
                            obj.getString("city"),
                            obj.getDouble("latitude"),
                            obj.getDouble("longitude"),
                            obj.getString("date"),
                            obj.getInt("price"),
                            obj.getString("image"),
                            obj.getString("description"),
                            obj.getInt("stock")
                        )
                        db.insertConcertIfNotExist(concert)
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Data konser tidak valid", Toast.LENGTH_SHORT)
                        .show()
                }

                loadConcertsFromDb()
            },
            { _ ->
                if (!isAdded) {
                    return@JsonArrayRequest
                }
                Toast.makeText(
                    requireContext(),
                    "Gagal mengambil data, menampilkan data tersimpan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        queue.add(request)
    }
}