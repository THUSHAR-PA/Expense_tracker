package com.site7x24learn.expense_tracker
data class Transaction(

    val merchant: String,

    val amount: Double,

    val type: String,

    val category: String,

    val bank: String,

    val timestamp: Long
)