
package com.site7x24learn.expense_tracker

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
class NotificationService : NotificationListenerService() {
    private lateinit var db: ExpenseDatabase

    private lateinit var dao: TransactionDao
    override fun onListenerConnected() {

        super.onListenerConnected()
        db =
            Room.databaseBuilder(
                applicationContext,
                ExpenseDatabase::class.java,
                "expense_db"
            )
                .fallbackToDestructiveMigration()
                .build()

        dao =
            db.transactionDao()
        Log.d(
            "NOTIFICATION_TEST",
            "Notification Service Connected"
        )
    }

    override fun onNotificationPosted(
        sbn: StatusBarNotification
    ) {
        val extras = sbn.notification.extras

        for (key in extras.keySet()) {

            Log.d(
                "NOTIFICATION_KEYS",
                "$key = ${extras.get(key)}"
            )
        }

        Log.d(
            "NOTIFICATION_TEST",
            "Notification Received"
        )


        val packageName =
            sbn.packageName



        val title =
            extras.getCharSequence(
                "android.title"
            )?.toString()

        val text =
            extras.getCharSequence(
                "android.text"
            )?.toString()

        Log.d(
            "NOTIFICATION",
            """
Package: $packageName

Title: $title

Text: $text
            """.trimIndent()
        )

// Finance / Payment Apps
        if (
            packageName.contains("phonepe") ||
            packageName.contains("paytm") ||
            packageName.contains("hdfc") ||
            packageName.contains("sbi") ||
            packageName.contains("paisa")
        ) {

            Log.d(
                "PAYMENT_NOTIFICATION",
                """
Package: $packageName

Title: $title

Text: $text
        """.trimIndent()
            )

            if (
                packageName.contains("paisa")
            ) {

                Log.d(
                    "GPAY_DEBUG",
                    "TITLE = $title"
                )

                val paymentMatch =
                    Regex("""(.+?) paid you ₹\s*([0-9.]+)""")
                        .find(title ?: "")

                if (paymentMatch != null) {

                    Log.d(
                        "GPAY_TRANSACTION",
                        """
Sender: ${paymentMatch.groupValues[1]}

Amount: ₹${paymentMatch.groupValues[2]}
        """.trimIndent()
                    )

                    Log.d(
                        "GPAY_HERE",
                        "Reached after transaction parse"
                    )

                    val sender =
                        paymentMatch.groupValues[1]

                    val amount =
                        paymentMatch.groupValues[2]

                    val uniqueId =
                        "GPAY_${sender}_${amount}"

                    CoroutineScope(
                        Dispatchers.IO
                    ).launch {

                        try {

                            Log.d(
                                "GPAY_DB",
                                "Checking database..."
                            )

                            if (
                                dao.exists(uniqueId) == 0
                            ) {

                                dao.insertNotification(

                                    TransactionEntity(
                                        merchant = sender,
                                        amount = amount.toDouble(),
                                        type = "INCOME",
                                        category = "Transfer",
                                        bank = "GPAY",
                                        timestamp =
                                        System.currentTimeMillis(),
                                        uniqueId = uniqueId
                                    )
                                )

                                Log.d(
                                    "GPAY_DB",
                                    "Saved $sender ₹$amount"
                                )
                            }

                        } catch (e: Exception) {

                            Log.e(
                                "GPAY_DB_ERROR",
                                e.stackTraceToString()
                            )
                        }
                    }

                } else {

                    Log.d(
                        "GPAY_DEBUG",
                        "REGEX DID NOT MATCH"
                    )
                }
            }
        }
    }

    override fun onNotificationRemoved(
        sbn: StatusBarNotification
    ) {

        Log.d(
            "NOTIFICATION_TEST",
            "Notification Removed"
        )
    }
}
