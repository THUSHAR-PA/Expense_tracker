
package com.site7x24learn.expense_tracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar
import android.widget.Button

class MainActivity : AppCompatActivity() {
    private lateinit var db: ExpenseDatabase

    private lateinit var dao: TransactionDao

    private var totalExpense = 0.0

    private var totalIncome = 0.0

    private var hdfcExpense = 0.0

    private var sbiExpense = 0.0





    private val transactionList =
        mutableListOf<Transaction>()
    private val allTransactions =
        mutableListOf<Transaction>()

    private lateinit var adapter: TransactionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val btnAll =
            findViewById<Button>(
                R.id.btnAll
            )

        val btnFood =
            findViewById<Button>(
                R.id.btnFood
            )

        val btnShopping =
            findViewById<Button>(
                R.id.btnShopping
            )

        val btnTransport =
            findViewById<Button>(
                R.id.btnTransport
            )

        val btnTransfer =
            findViewById<Button>(
                R.id.btnTransfer
            )
        db =
            androidx.room.Room.databaseBuilder(
                applicationContext,
                ExpenseDatabase::class.java,
                "expense_db"
            )
                .fallbackToDestructiveMigration()
                .build()

        dao =
            db.transactionDao()
        loadTransactionsFromRoom()

        // RecyclerView setup
        val recyclerView =
            findViewById<RecyclerView>(
                R.id.recyclerTransactions
            )

        adapter =
            TransactionAdapter(transactionList)

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        recyclerView.adapter =
            adapter

        // SMS Permission Check
        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_SMS),
                1
            )

        } else {

            readSms()
        }
        btnAll.setOnClickListener {

            transactionList.clear()

            transactionList.addAll(
                allTransactions
            )

            adapter.notifyDataSetChanged()
        }

        btnFood.setOnClickListener {

            filterCategory("Food")
        }

        btnShopping.setOnClickListener {

            filterCategory("Shopping")
        }

        btnTransport.setOnClickListener {

            filterCategory("Transport")
        }

        btnTransfer.setOnClickListener {

            filterCategory("Transfer")
        }
    }

    // Permission Result
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (
            requestCode == 1 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {

            readSms()
        }
    }

    // Read SMS Inbox
    private fun readSms() {

        val cursor = contentResolver.query(
            Uri.parse("content://sms/inbox"),
            null,
            null,
            null,
            null
        )

        cursor?.use {

            while (it.moveToNext()) {

                val body =
                    it.getString(
                        it.getColumnIndexOrThrow("body")
                    )

                val dateMillis =
                    it.getLong(
                        it.getColumnIndexOrThrow("date")
                    )

                val lowerBody =
                    body.lowercase()

                // Filter transaction SMS
                if (
                    lowerBody.contains("debited") ||
                    lowerBody.contains("credited") ||
                    lowerBody.contains("sent") ||
                    lowerBody.contains("upi")
                ) {

                    extractTransaction(
                        body,
                        dateMillis
                    )
                }
            }
        }
    }

    private fun extractTransaction(
        message: String,

        timestamp : Long
    ) {

        var amount = "0"
        var merchant = "Unknown"
        var bank = "Unknown"
        val lower =
            message.lowercase()
        if (
            lower.contains("hdfc")
        ) {

            bank = "HDFC"

        } else if (
            lower.contains("sbi")
        ) {

            bank = "SBI"
        }
        // -------------------------
        // MONTH FILTER
        // -------------------------



        // -------------------------
        // IGNORE NON-TRANSACTIONS
        // -------------------------

        if (
            lower.contains("otp") ||
            lower.contains("upi registration") ||
            lower.contains("mandate") ||
            lower.contains("autopay") ||
            lower.contains("complaint") ||
            lower.contains("not completed") ||
            lower.contains("upi pin") ||
            lower.contains("registration initiated") ||
            lower.contains("verify number") ||
            lower.contains("groww upi") ||
            lower.contains("registered in commodity") ||
            lower.contains("mcx") ||
            lower.contains("secure sms")
        ) {

            return
        }

        // -------------------------
        // AMOUNT EXTRACTION
        // -------------------------

        val amountPatterns = listOf(

            Regex("""Rs\.?\s?(\d+(?:\.\d+)?)"""),

            Regex("""debited by\s([0-9]+\.[0-9]+)"""),

            Regex("""debited by\s([0-9]+)"""),

            Regex("""credited by\sRs\.?(\d+(?:\.\d+)?)"""),

            Regex("""INR\s?(\d+(?:\.\d+)?)"""),

            Regex("""₹\s?(\d+(?:\.\d+)?)""")
        )

        for (pattern in amountPatterns) {

            val match =
                pattern.find(message)

            if (match != null) {

                amount =
                    match.groupValues[1]

                break
            }
        }

        // -------------------------
        // HDFC FORMAT
        // -------------------------

        val hdfcMatch =
            Regex("""To\s([A-Za-z0-9\s&._@-]+)\n""")
                .find(message)

        if (hdfcMatch != null) {

            merchant =
                hdfcMatch.groupValues[1]
                    .trim()
        }

        // -------------------------
        // SBI FORMAT
        // -------------------------

        val sbiMatch =
            Regex("""trf to\s([A-Za-z0-9\s&._@-]+)\sRefno""")
                .find(message)

        if (sbiMatch != null) {

            merchant =
                sbiMatch.groupValues[1]
                    .trim()
        }

        // -------------------------
        // CREDIT FORMAT
        // -------------------------

        val creditMatch =
            Regex("""from VPA\s([A-Za-z0-9@._-]+)""")
                .find(message)

        if (creditMatch != null) {

            merchant =
                creditMatch.groupValues[1]
        }

        // -------------------------
        // CLEANUP
        // -------------------------

        merchant = merchant
            .replace("\n", " ")
            .replace(
                Regex("""If not.*"""),
                ""
            )
            .trim()

        // -------------------------
        // INVALID MERCHANT CHECK
        // -------------------------

        if (
            merchant.matches(
                Regex("""\d+""")
            )
        ) {

            merchant = "Unknown"
        }

        // -------------------------
        // TRANSACTION TYPE
        // -------------------------

        val transactionType =
            if (
                lower.contains("credited")
            ) {
                "INCOME"
            } else {
                "EXPENSE"
            }

        // -------------------------
        // CATEGORY
        // -------------------------

        val category =
            getCategory(merchant)
        val uniqueId =
            "${merchant}_${amount}_${transactionType}_${bank}"

        // -------------------------
        // ADD TRANSACTION
        // -------------------------

        transactionList.add(
            Transaction(
                merchant,
                amount.toDouble(),
                transactionType,
                category,
                bank,
                timestamp
            )
        )
        CoroutineScope(
            Dispatchers.IO
        ).launch {

            val exists =
                dao.exists(uniqueId)

            if (exists == 0) {

                dao.insert(

                    TransactionEntity(
                        merchant = merchant,
                        amount = amount.toDouble(),
                        type = transactionType,
                        category = category,
                        bank = bank,
                        timestamp = timestamp,
                        uniqueId = uniqueId
                    )
                )
                Log.d(
                    "ROOM_TEST",
                    "Saved: $merchant"
                )
            }
        }

        // -------------------------
        // UPDATE TOTALS
        // -------------------------

        if (transactionType == "INCOME") {

            totalIncome += amount.toDouble()

        } else {

            totalExpense += amount.toDouble()

            if (bank == "HDFC") {

                hdfcExpense += amount.toDouble()

            } else if (bank == "SBI") {

                sbiExpense += amount.toDouble()
            }
        }

        // -------------------------
        // UPDATE UI
        // -------------------------

        updateSummary()

        adapter.notifyDataSetChanged()

        // -------------------------
        // DEBUG LOG
        // -------------------------

        Log.d(
            "PARSED_TRANSACTION",
            """
MESSAGE:
$message

Merchant: $merchant
Amount: ₹$amount
Type: $transactionType
Category: $category
-------------------------
""".trimIndent()
        )
    }

    private fun updateSummary() {

        val txtExpense =
            findViewById<TextView>(
                R.id.txtExpense
            )
        val txtHdfc =
            findViewById<TextView>(
                R.id.txtHdfc
            )

        val txtSbi =
            findViewById<TextView>(
                R.id.txtSbi
            )
        val txtIncome =
            findViewById<TextView>(
                R.id.txtIncome
            )

        val txtNet =
            findViewById<TextView>(
                R.id.txtNet
            )

        txtExpense.text =
            "Expense This Month: ₹%.2f"
                .format(totalExpense)
        txtHdfc.text =
            "HDFC Expense: ₹%.2f"
                .format(hdfcExpense)

        txtSbi.text =
            "SBI Expense: ₹%.2f"
                .format(sbiExpense)
        txtIncome.text =
            "Income This Month: ₹%.2f"
                .format(totalIncome)

        val net =
            totalIncome - totalExpense

        txtNet.text =
            "Net Balance: ₹%.2f"
                .format(net)
    }
    private fun loadTransactionsFromRoom() {

        CoroutineScope(
            Dispatchers.IO
        ).launch {

            val all =
                dao.getAllSorted()

            val loadedTransactions =
                all.map {

                    Transaction(
                        merchant = it.merchant,
                        amount = it.amount,
                        type = it.type,
                        category = it.category,
                        bank = it.bank,
                        timestamp = it.timestamp
                    )
                }

            runOnUiThread {

                allTransactions.clear()

                allTransactions.addAll(
                    loadedTransactions
                )

                transactionList.clear()

                transactionList.addAll(
                    loadedTransactions
                )

                adapter.notifyDataSetChanged()

                Log.d(
                    "ROOM_RELOAD",
                    "Loaded ${loadedTransactions.size} transactions"
                )
            }
        }
    }

    private fun getCategory(
        merchant: String
    ): String {

        val name =
            merchant.lowercase()

        return when {

            name.contains("swiggy") ||
                    name.contains("bakes") ||
                    name.contains("restaurant") ||
                    name.contains("scoops") ||
                    name.contains("hotel") ||
                    name.contains("canteen") ||
                    name.contains("fruits")
                -> "Food"

            name.contains("uber") ||
                    name.contains("ola")
                -> "Transport"

            name.contains("amazon") ||
                    name.contains("clothing")
                -> "Shopping"

            name.contains("@")
                -> "Transfer"

            else -> "Other"
        }
    }
    private fun filterCategory(
        category: String
    ) {

        transactionList.clear()

        transactionList.addAll(

            allTransactions.filter {

                it.category == category
            }
        )

        adapter.notifyDataSetChanged()
    }
}
