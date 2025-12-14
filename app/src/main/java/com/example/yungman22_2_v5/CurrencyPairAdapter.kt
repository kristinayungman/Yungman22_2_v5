package com.example.yungman22_2_v5


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.yungman22_2_v5.data.db.CurrencyPair

class CurrencyPairAdapter(
    private val onItemClick: (CurrencyPair) -> Unit,
    private val onItemLongClick: (CurrencyPair) -> Boolean
) : RecyclerView.Adapter<CurrencyPairAdapter.ViewHolder>() {

    private val items = mutableListOf<CurrencyPair>()

    fun updateItems(newItems: List<CurrencyPair>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_currency_pair, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvPair: TextView = itemView.findViewById(R.id.tv_pair)
        private val tvRate: TextView = itemView.findViewById(R.id.tv_rate)

        init {
            itemView.setOnClickListener {
                val item = items[adapterPosition]
                onItemClick(item)
            }
            itemView.setOnLongClickListener {
                val item = items[adapterPosition]
                onItemLongClick(item)
            }
        }

        fun bind(pair: CurrencyPair) {
            tvPair.text = "${pair.baseCurrency} → ${pair.targetCurrency}"
            tvRate.text = pair.lastRate
        }
    }
}