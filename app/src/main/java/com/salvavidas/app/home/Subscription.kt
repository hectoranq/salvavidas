package com.salvavidas.app.home

data class Subscription(
    val userId: String = "",
    val type: String = "", // "monthly", "quarterly", "lifetime"
    val startDate: String = "",
    val endDate: String = "",
    val paymentStatus: String = "" // "paid", "pending", etc.
)