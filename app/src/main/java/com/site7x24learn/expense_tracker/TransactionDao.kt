package com.site7x24learn.expense_tracker

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface TransactionDao {

    @Insert
    suspend fun insert(
        transaction: TransactionEntity
    )
    @Insert
    suspend fun insertNotification(
        transaction: TransactionEntity
    )

    @Query(
        "SELECT * FROM transactions"
    )
    suspend fun getAll():
            List<TransactionEntity>

    @Query(
        "SELECT COUNT(*) FROM transactions WHERE uniqueId = :id"
    )
    suspend fun exists(
        id: String
    ): Int
    @Query(
        "SELECT * FROM transactions ORDER BY timestamp DESC"
    )
    suspend fun getAllSorted():
            List<TransactionEntity>
}