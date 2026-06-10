package com.site7x24learn.expense_tracker

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [TransactionEntity::class],
    version = 3
)
abstract class ExpenseDatabase : RoomDatabase() {

    abstract fun transactionDao():
            TransactionDao
}