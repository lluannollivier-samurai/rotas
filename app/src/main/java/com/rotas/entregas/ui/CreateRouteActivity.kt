package com.rotas.entregas.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.rotas.entregas.App
import com.rotas.entregas.R
import com.rotas.entregas.util.todayBr

class CreateRouteActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_route)

        val edtDate = findViewById<EditText>(R.id.edtDate)
        val edtName = findViewById<EditText>(R.id.edtRouteName)
        edtDate.setText(todayBr())

        findViewById<Button>(R.id.btnSaveRoute).setOnClickListener {
            val name = edtName.text.toString().trim()
            val id = (application as App).db.createRoute(name, todayBr())
            val i = Intent(this, ManageDeliveriesActivity::class.java)
            i.putExtra("routeId", id)
            startActivity(i)
            finish()
        }
        findViewById<Button>(R.id.btnCancel).setOnClickListener { finish() }
    }
}
