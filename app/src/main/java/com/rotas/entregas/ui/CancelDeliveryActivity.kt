package com.rotas.entregas.ui

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.rotas.entregas.App
import com.rotas.entregas.R
import com.rotas.entregas.data.CancelReason

class CancelDeliveryActivity : AppCompatActivity() {

    private var deliveryId: Long = -1
    private lateinit var reasons: List<CancelReason>
    private var selectedReasonName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cancel_delivery)

        deliveryId = intent.getLongExtra("deliveryId", -1)
        val db = (application as App).db
        val delivery = db.getDelivery(deliveryId)
        if (delivery == null) { finish(); return }

        findViewById<TextView>(R.id.txtDeliveryInfo).text =
            "${delivery.address}, ${delivery.number} - ${delivery.city}"

        val group = findViewById<RadioGroup>(R.id.radioGroupReasons)
        val edtOther = findViewById<EditText>(R.id.edtOtherReason)
        val edtDesc = findViewById<EditText>(R.id.edtDescription)

        reasons = db.getCancelReasons(activeOnly = true)
        reasons.forEachIndexed { index, reason ->
            val rb = RadioButton(this).apply {
                id = View.generateViewId()
                text = reason.name
                textSize = 16f
                setPadding(8, 20, 8, 20)
                tag = reason.name
            }
            group.addView(rb)
            if (index == 0) { /* no auto select */ }
        }

        group.setOnCheckedChangeListener { _, checkedId ->
            val rb = findViewById<RadioButton>(checkedId)
            val name = rb?.tag as? String
            selectedReasonName = name
            val isOther = name.equals("Outro", ignoreCase = true)
            edtOther.visibility = if (isOther) View.VISIBLE else View.GONE
        }

        findViewById<Button>(R.id.btnConfirmCancel).setOnClickListener {
            val chosen = selectedReasonName
            if (chosen.isNullOrBlank()) {
                Toast.makeText(this, R.string.selecione_motivo, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val finalReason = if (chosen.equals("Outro", ignoreCase = true)) {
                val other = edtOther.text.toString().trim()
                if (other.isEmpty()) {
                    Toast.makeText(this, R.string.informe_motivo_outro, Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                other
            } else chosen

            db.markCanceled(deliveryId, finalReason, edtDesc.text.toString())
            Toast.makeText(this, R.string.entrega_cancelada, Toast.LENGTH_SHORT).show()
            finish()
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }
}
