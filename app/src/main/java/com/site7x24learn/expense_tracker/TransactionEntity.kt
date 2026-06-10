package com.site7x24learn.expense_tracker

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val merchant: String,

    val amount: Double,

    val type: String,

    val category: String,

    val bank: String,

    val timestamp: Long,

    val uniqueId: String
)