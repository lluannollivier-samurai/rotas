package com.rotas.entregas.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.rotas.entregas.App
import com.rotas.entregas.R
import com.rotas.entregas.data.Delivery

class RouteInProgressActivity : AppCompatActivity() {

    private var routeId: Long = -1
    private var nextDelivery: Delivery? = null

    private lateinit var txtRouteInfo: TextView
    private lateinit var txtStatTotal: TextView
    private lateinit var txtStatDone: TextView
    private lateinit var txtStatPending: TextView
    private lateinit var txtStatCanceled: TextView
    private lateinit var txtNextTitle: TextView
    private lateinit var txtNextDetails: TextView
    private lateinit var txtNextNotes: TextView
    private lateinit var layoutNextActions: LinearLayout
    private lateinit var btnEdit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_route_in_progress)

        routeId = intent.getLongExtra("routeId", -1)
        if (routeId <= 0) { finish(); return }

        txtRouteInfo = findViewById(R.id.txtRouteInfo)
        txtStatTotal = findViewById(R.id.txtStatTotal)
        txtStatDone = findViewById(R.id.txtStatDone)
        txtStatPending = findViewById(R.id.txtStatPending)
        txtStatCanceled = findViewById(R.id.txtStatCanceled)
        txtNextTitle = findViewById(R.id.txtNextTitle)
        txtNextDetails = findViewById(R.id.txtNextDetails)
        txtNextNotes = findViewById(R.id.txtNextNotes)
        layoutNextActions = findViewById(R.id.layoutNextActions)
        btnEdit = findViewById(R.id.btnEditDelivery)

        findViewById<Button>(R.id.btnDone).setOnClickListener {
            val d = nextDelivery ?: return@setOnClickListener
            (application as App).db.markDone(d.id)
            Toast.makeText(this, R.string.entrega_concluida, Toast.LENGTH_SHORT).show()
            refresh()
        }
        findViewById<Button>(R.id.btnCancelDelivery).setOnClickListener {
            val d = nextDelivery ?: return@setOnClickListener
            val i = Intent(this, CancelDeliveryActivity::class.java)
            i.putExtra("deliveryId", d.id)
            startActivity(i)
        }
        btnEdit.setOnClickListener {
            val d = nextDelivery ?: return@setOnClickListener
            val i = Intent(this, EditDeliveryActivity::class.java)
            i.putExtra("deliveryId", d.id)
            startActivity(i)
        }
        findViewById<Button>(R.id.btnViewList).setOnClickListener {
            val i = Intent(this, DeliveryListActivity::class.java)
            i.putExtra("routeId", routeId)
            startActivity(i)
        }
        findViewById<Button>(R.id.btnAddDelivery).setOnClickListener {
            val i = Intent(this, ManageDeliveriesActivity::class.java)
            i.putExtra("routeId", routeId)
            startActivity(i)
        }
        findViewById<Button>(R.id.btnFinishRoute).setOnClickListener {
            val i = Intent(this, RouteSummaryActivity::class.java)
            i.putExtra("routeId", routeId)
            startActivity(i)
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val db = (application as App).db
        val route = db.getRoute(routeId)
        if (route == null) { finish(); return }
        val summary = db.getRouteSummary(route)
        txtRouteInfo.text = "${route.name.ifBlank { "Rota do dia" }} • ${route.date}"
        txtStatTotal.text = "Total\n${summary.total}"
        txtStatDone.text = "Concluídas\n${summary.done}"
        txtStatPending.text = "Pendentes\n${summary.pending}"
        txtStatCanceled.text = "Canceladas\n${summary.canceled}"

        val pending = db.getPendingDeliveries(routeId)
        nextDelivery = pending.firstOrNull()
        val d = nextDelivery
        if (d == null) {
            txtNextTitle.text = getString(R.string.todas_concluidas)
            txtNextDetails.text = "Toque em \"Finalizar rota\" para ver o resumo."
            txtNextNotes.visibility = View.GONE
            layoutNextActions.visibility = View.GONE
            btnEdit.visibility = View.GONE
        } else {
            val addr = "${d.address}, ${d.number} - ${d.city}"
            val bairro = if (d.neighborhood.isNotBlank()) " • Bairro: ${d.neighborhood}" else ""
            txtNextTitle.text = addr + bairro
            val details = mutableListOf<String>()
            if (d.clientName.isNotBlank()) details.add("Cliente: ${d.clientName}")
            if (d.orderNumber.isNotBlank()) details.add("OS: ${d.orderNumber}")
            if (d.phone.isNotBlank()) details.add("Tel: ${d.phone}")
            txtNextDetails.text = if (details.isEmpty()) "Sem informações extras" else details.joinToString(" • ")
            if (d.notes.isNotBlank()) {
                txtNextNotes.visibility = View.VISIBLE
                txtNextNotes.text = "Obs.: ${d.notes}"
            } else {
                txtNextNotes.visibility = View.GONE
            }
            layoutNextActions.visibility = View.VISIBLE
            btnEdit.visibility = View.VISIBLE
        }
    }
}
