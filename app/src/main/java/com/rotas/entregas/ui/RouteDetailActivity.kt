package com.rotas.entregas.ui

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.rotas.entregas.App
import com.rotas.entregas.R
import com.rotas.entregas.data.DeliveryStatus
import com.rotas.entregas.util.formatIsoToBr

class RouteDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_route_detail)

        val routeId = intent.getLongExtra("routeId", -1)
        val db = (application as App).db
        val summary = db.getRouteSummaryById(routeId) ?: run { finish(); return }
        val route = summary.route

        findViewById<TextView>(R.id.txtName).text = route.name.ifBlank { "Rota do dia" }
        findViewById<TextView>(R.id.txtDate).text = "Data: ${route.date} • Status: ${if (route.status == "FINALIZADA") "Finalizada" else "Em andamento"}"
        findViewById<TextView>(R.id.txtTotals).text =
            "Total: ${summary.total} | Concluídas: ${summary.done} | Canceladas: ${summary.canceled} | Pendentes: ${summary.pending}"

        val pending = db.getDeliveriesByStatus(routeId, DeliveryStatus.PENDING)
        val done = db.getDeliveriesByStatus(routeId, DeliveryStatus.DONE)
        val canceled = db.getDeliveriesByStatus(routeId, DeliveryStatus.CANCELED)

        findViewById<TextView>(R.id.txtPendingList).text = if (pending.isEmpty()) "Nenhuma." else pending.mapIndexed { i, d ->
            "${i + 1}. ${d.address}, ${d.number} - ${d.city}${if (d.neighborhood.isNotBlank()) " (${d.neighborhood})" else ""}"
        }.joinToString("\n")

        findViewById<TextView>(R.id.txtDoneList).text = if (done.isEmpty()) "Nenhuma." else done.mapIndexed { i, d ->
            "${i + 1}. ${d.address}, ${d.number} - ${d.city} • Concluída em ${formatIsoToBr(d.completedAt)}"
        }.joinToString("\n")

        findViewById<TextView>(R.id.txtCanceledList).text = if (canceled.isEmpty()) "Nenhuma." else canceled.mapIndexed { i, d ->
            val reason = d.cancelReason.ifBlank { "-" }
            val desc = if (d.cancelDescription.isNotBlank()) " (${d.cancelDescription})" else ""
            "${i + 1}. ${d.address}, ${d.number} - ${d.city}\n   Motivo: $reason$desc\n   Cancelada em ${formatIsoToBr(d.canceledAt)}"
        }.joinToString("\n\n")

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }
}
