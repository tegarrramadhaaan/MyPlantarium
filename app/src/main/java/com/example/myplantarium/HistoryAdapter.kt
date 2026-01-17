package com.example.myplantarium

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class HistoryAdapter(private val transactions: List<Transaction>) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val transaction = transactions[position]
        holder.bind(transaction)
    }

    override fun getItemCount() = transactions.size

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvPlantName: TextView = itemView.findViewById(R.id.tv_transaction_code) // Reusing existing IDs
        private val tvTransactionDate: TextView = itemView.findViewById(R.id.tv_transaction_date)
        private val tvTransactionTotal: TextView = itemView.findViewById(R.id.tv_transaction_total)

        fun bind(transaction: Transaction) {
            tvPlantName.text = "Tanaman: ${transaction.plantName}"
            
            // Format Tanggal
            val date = transaction.timestamp?.toDate()
            val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            val formattedDate = if (date != null) sdf.format(date) else "-"
            
            tvTransactionDate.text = "Waktu: $formattedDate"
            tvTransactionTotal.text = "Total: Rp ${String.format("%,.0f", transaction.totalPrice)} (${transaction.status})"
        }
    }
}
