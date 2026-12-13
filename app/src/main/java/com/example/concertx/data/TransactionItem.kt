package com.example.concertx.data

data class TransactionItem(
    val id: Int,
    val concertId: Int,
    val title: String,
    val venue: String,
    val date: String,
    val image: String,
    val quantity: Int
)