package com.rotas.entregas.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.rotas.entregas.App
import com.rotas.entregas.R
import com.rotas.entregas.data.RouteSummary

class MainActivity : AppCompatActivity() {

    private lateinit var txtCurrentRouteName: TextView
    private lateinit var txtCurrentRouteDate: TextView
    private lateinit var txtStatTotal: TextView
    private lateinit var txtStatDone: TextView
    private lateinit var txtStatPending: TextView
    private lateinit var txtStatCanceled: TextView
    private lateinit var btnContinue: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        txtCurrentRouteName = findViewById(R.id.txtCurrentRouteName)
        txtCurrentRouteDate = findViewById(R.id.txtCurrentRouteDate)
        txtStatTotal = findViewById(R.id.txtStatTotal)
        txtStatDone = findViewById(R.id.txtStatDone)
        txtStatPending = findViewById(R.id.txtStatPending)
        txtStatCanceled = findViewById(R.id.txtStatCanceled)
        btnContinue = findViewById(R.id.btnContinueRoute)

        findViewById<Button>(R.id.btnCreateRoute).setOnClickListener {
            startActivity(Intent(this, CreateRouteActivity::class.java))
        }
        btnContinue.setOnClickListener {
            val current = (application as App).db.getCurrentInProgressRoute()
            if (current != null) {
                val i = Intent(this, RouteInProgressActivity::class.java)
                i.putExtra("routeId", current.id)
                startActivity(i)
            }
        }
        findViewById<Button>(R.id.btnHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val db = (application as App).db
        val current = db.getCurrentInProgressRoute()
        if (current == null) {
            txtCurrentRouteName.text = getString(R.string.nenhuma_rota)
            txtCurrentRouteDate.text = ""
            bindStats(RouteSummary(current ?: com.rotas.entregas.data.Route(date = ""), 0, 0, 0, 0))
            btnContinue.isEnabled = false
            btnContinue.alpha = 0.5f
        } else {
            val summary = db.getRouteSummary(current)
            txtCurrentRouteName.text = if (current.name.isBlank()) "Rota do dia" else current.name
            txtCurrentRouteDate.text = "Data: ${current.date} • ${getString(R.string.status_em_andamento)}"
            bindStats(summary)
            btnContinue.isEnabled = true
            btnContinue.alpha = 1f
        }
    }

    private fun bindStats(s: RouteSummary) {
        txtStatTotal.text = "Total\n${s.total}"
        txtStatDone.text = "Concluídas\n${s.done}"
        txtStatPending.text = "Pendentes\n${s.pending}"
        txtStatCanceled.text = "Canceladas\n${s.canceled}"
    }
}
