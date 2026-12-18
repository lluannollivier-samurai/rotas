package com.rotas.entregas.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.rotas.entregas.App
import com.rotas.entregas.R
import com.rotas.entregas.data.RouteStatus
import kotlin.math.roundToInt

class RouteSummaryActivity : AppCompatActivity() {

    private var routeId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_route_summary)

        routeId = intent.getLongExtra("routeId", -1)
        if (routeId <= 0) { finish(); return }

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnFinish).setOnClickListener { confirmFinish() }
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val db = (application as App).db
        val summary = db.getRouteSummaryById(routeId) ?: run { finish(); return }
        val route = summary.route
        findViewById<TextView>(R.id.txtRouteName).text = route.name.ifBlank { "Rota do dia" }
        findViewById<TextView>(R.id.txtRouteDate).text = "Data: ${route.date} • ${if (route.status == RouteStatus.FINISHED) getString(R.string.status_finalizada) else getString(R.string.status_em_andamento)}"
        findViewById<TextView>(R.id.txtTotal).text = "Total: ${summary.total}"
        findViewById<TextView>(R.id.txtDone).text = "Concluídas: ${summary.done}"
        findViewById<TextView>(R.id.txtCanceled).text = "Canceladas: ${summary.canceled}"
        findViewById<TextView>(R.id.txtPending).text = "Pendentes: ${summary.pending}"
        val percent = if (summary.total == 0) 0 else ((summary.done.toDouble() / summary.total.toDouble()) * 100.0).roundToInt()
        findViewById<TextView>(R.id.txtPercent).text = getString(R.string.percentual_conclusao, percent)

        val btnFinish = findViewById<Button>(R.id.btnFinish)
        if (route.status == RouteStatus.FINISHED) {
            btnFinish.isEnabled = false
            btnFinish.text = "Rota já finalizada"
        } else {
            btnFinish.isEnabled = true
            btnFinish.text = getString(R.string.finalizar_rota)
        }
    }

    private fun confirmFinish() {
        val db = (application as App).db
        val summary = db.getRouteSummaryById(routeId) ?: return
        if (summary.route.status == RouteStatus.FINISHED) return

        val message = if (summary.pending > 0) R.string.confirmar_finalizar_pendentes else R.string.confirmar_finalizar
        AlertDialog.Builder(this)
            .setMessage(message)
            .setPositiveButton(R.string.confirmar) { _, _ ->
                db.finishRoute(routeId)
                Toast.makeText(this, R.string.rota_finalizada, Toast.LENGTH_LONG).show()
                val i = Intent(this, MainActivity::class.java)
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(i)
                finish()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }
}
