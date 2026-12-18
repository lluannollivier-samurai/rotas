package com.rotas.entregas.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.rotas.entregas.App
import com.rotas.entregas.R

class EditDeliveryActivity : AppCompatActivity() {
    private var deliveryId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_delivery)

        deliveryId = intent.getLongExtra("deliveryId", -1)
        val db = (application as App).db
        val d = db.getDelivery(deliveryId)
        if (d == null) { finish(); return }

        val edtAddress = findViewById<EditText>(R.id.edtAddress)
        val edtNumber = findViewById<EditText>(R.id.edtNumber)
        val edtCity = findViewById<EditText>(R.id.edtCity)
        val edtNeighborhood = findViewById<EditText>(R.id.edtNeighborhood)
        val edtClient = findViewById<EditText>(R.id.edtClient)
        val edtOrder = findViewById<EditText>(R.id.edtOrder)
        val edtPhone = findViewById<EditText>(R.id.edtPhone)
        val edtNotes = findViewById<EditText>(R.id.edtNotes)

        edtAddress.setText(d.address)
        edtNumber.setText(d.number)
        edtCity.setText(d.city)
        edtNeighborhood.setText(d.neighborhood)
        edtClient.setText(d.clientName)
        edtOrder.setText(d.orderNumber)
        edtPhone.setText(d.phone)
        edtNotes.setText(d.notes)

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val address = edtAddress.text.toString().trim()
            val number = edtNumber.text.toString().trim()
            val city = edtCity.text.toString().trim()
            if (address.isEmpty() || number.isEmpty() || city.isEmpty()) {
                Toast.makeText(this, R.string.campo_obrigatorio, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            db.updateDelivery(
                d.copy(
                    address = address, number = number, city = city,
                    neighborhood = edtNeighborhood.text.toString().trim(),
                    clientName = edtClient.text.toString().trim(),
                    orderNumber = edtOrder.text.toString().trim(),
                    phone = edtPhone.text.toString().trim(),
                    notes = edtNotes.text.toString().trim()
                )
            )
            finish()
        }
        findViewById<Button>(R.id.btnCancel).setOnClickListener { finish() }
    }
}
