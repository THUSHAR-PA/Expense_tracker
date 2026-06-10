package com.site7x24learn.expense_tracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TransactionAdapter(
    private val transactions: List<Transaction>
) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    class ViewHolder(view: View)
        : RecyclerView.ViewHolder(view) {

        val merchant: TextView =
            view.findViewById(R.id.txtMerchant)

        val amount: TextView =
            view.findViewById(R.id.txtAmount)

        val type: TextView =
            view.findViewById(R.id.txtType)
        val bank: TextView =
            view.findViewById(R.id.txtBank)
        val date: TextView =
            view.findViewById(R.id.txtDate)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view =
            LayoutInflater.from(parent.context)
                .inflate(
                    R.layout.item_transaction,
                    parent,
                    false
                )

        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {


        val transaction =
            transactions[position]

        holder.merchant.text =
            transaction.merchant

        holder.type.text =
            transaction.type
        holder.bank.text =
            transaction.bank

        if (transaction.type == "INCOME") {

            holder.amount.text =
                "+₹${transaction.amount}"

            holder.amount.setTextColor(
                android.graphics.Color.parseColor("#2E7D32")
            )

        } else {

            holder.amount.text =
                "-₹${transaction.amount}"

            holder.amount.setTextColor(
                android.graphics.Color.parseColor("#C62828")
            )
        }

        val sdf =
            java.text.SimpleDateFormat(
                "dd MMM yyyy hh:mm a",
                java.util.Locale.getDefault()
            )

        holder.date.text =
            sdf.format(
                java.util.Date(
                    transaction.timestamp
                )
            )
    }

    override fun getItemCount(): Int {

        return transactions.size
    }
}