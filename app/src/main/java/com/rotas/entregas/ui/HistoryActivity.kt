package com.rotas.entregas.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.rotas.entregas.App
import com.rotas.entregas.R
import com.rotas.entregas.data.RouteStatus
import com.rotas.entregas.data.RouteSummary

class HistoryActivity : AppCompatActivity() {

    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        adapter = HistoryAdapter(
            onClick = { summary ->
                val i = Intent(this, RouteDetailActivity::class.java)
                i.putExtra("routeId", summary.route.id)
                startActivity(i)
            },
            onLongClick = { summary -> confirmDelete(summary) }
        )
        val rv = findViewById<RecyclerView>(R.id.recyclerHistory)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val items = (application as App).db.getAllRoutes()
        adapter.submit(items)
        findViewById<View>(R.id.txtEmpty).visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun confirmDelete(summary: RouteSummary) {
        AlertDialog.Builder(this)
            .setMessage(R.string.confirmar_excluir_rota)
            .setPositiveButton(R.string.excluir) { _, _ ->
                (application as App).db.deleteRoute(summary.route.id)
                refresh()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }
}

class HistoryAdapter(
    private val onClick: (RouteSummary) -> Unit,
    private val onLongClick: (RouteSummary) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.VH>() {
    private val items = mutableListOf<RouteSummary>()
    fun submit(list: List<RouteSummary>) { items.clear(); items.addAll(list); notifyDataSetChanged() }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_history_route, parent, false)
        return VH(v)
    }
    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position], onClick, onLongClick)

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        private val name: TextView = v.findViewById(R.id.txtName)
        private val status: TextView = v.findViewById(R.id.txtStatus)
        private val date: TextView = v.findViewById(R.id.txtDate)
        private val totals: TextView = v.findViewById(R.id.txtTotals)
        fun bind(s: RouteSummary, onClick: (RouteSummary) -> Unit, onLongClick: (RouteSummary) -> Unit) {
            name.text = s.route.name.ifBlank { "Rota do dia" }
            date.text = "Data: ${s.route.date}"
            val finished = s.route.status == RouteStatus.FINISHED
            status.text = if (finished) "Finalizada" else "Em andamento"
            status.setBackgroundColor(itemView.context.getColor(if (finished) R.color.status_done_bg else R.color.status_pending_bg))
            status.setTextColor(itemView.context.getColor(if (finished) R.color.status_done else R.color.status_pending))
            totals.text = "Total: ${s.total} • Concluídas: ${s.done} • Canceladas: ${s.canceled} • Pendentes: ${s.pending}"
            itemView.setOnClickListener { onClick(s) }
            itemView.setOnLongClickListener { onLongClick(s); true }
        }
    }
}
