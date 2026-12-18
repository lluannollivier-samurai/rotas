package com.rotas.entregas.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.rotas.entregas.App
import com.rotas.entregas.R
import com.rotas.entregas.data.Delivery

class ManageDeliveriesActivity : AppCompatActivity() {

    private var routeId: Long = -1
    private lateinit var adapter: SimpleDeliveryAdapter
    private lateinit var edtAddress: EditText
    private lateinit var edtNumber: EditText
    private lateinit var edtCity: EditText
    private lateinit var edtNeighborhood: EditText
    private lateinit var edtClient: EditText
    private lateinit var edtOrder: EditText
    private lateinit var edtPhone: EditText
    private lateinit var edtNotes: EditText
    private lateinit var txtCount: TextView
    private lateinit var txtRouteInfo: TextView
    private var editingId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_deliveries)

        routeId = intent.getLongExtra("routeId", -1)
        if (routeId <= 0) { finish(); return }

        edtAddress = findViewById(R.id.edtAddress)
        edtNumber = findViewById(R.id.edtNumber)
        edtCity = findViewById(R.id.edtCity)
        edtNeighborhood = findViewById(R.id.edtNeighborhood)
        edtClient = findViewById(R.id.edtClient)
        edtOrder = findViewById(R.id.edtOrder)
        edtPhone = findViewById(R.id.edtPhone)
        edtNotes = findViewById(R.id.edtNotes)
        txtCount = findViewById(R.id.txtCount)
        txtRouteInfo = findViewById(R.id.txtRouteInfo)

        val route = (application as App).db.getRoute(routeId)
        txtRouteInfo.text = if (route != null) "Rota: ${route.name.ifBlank { "Sem nome" }} • ${route.date}" else ""

        adapter = SimpleDeliveryAdapter(
            onEdit = { startEdit(it) },
            onDelete = { confirmDelete(it) }
        )
        val recycler = findViewById<RecyclerView>(R.id.recyclerDeliveries)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        findViewById<Button>(R.id.btnAddDelivery).setOnClickListener { saveDelivery() }
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnOrganize).setOnClickListener {
            val count = (application as App).db.countDeliveries(routeId)
            if (count == 0) {
                Toast.makeText(this, R.string.nenhuma_entrega_para_iniciar, Toast.LENGTH_SHORT).show()
            } else {
                val i = Intent(this, OrganizeRouteActivity::class.java)
                i.putExtra("routeId", routeId)
                startActivity(i)
            }
        }

        refresh()
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val db = (application as App).db
        val items = db.getDeliveriesForRoute(routeId)
        adapter.submit(items)
        txtCount.text = getString(R.string.entregas_cadastradas, items.size)
    }

    private fun saveDelivery() {
        val address = edtAddress.text.toString().trim()
        val number = edtNumber.text.toString().trim()
        val city = edtCity.text.toString().trim()
        if (address.isEmpty() || number.isEmpty() || city.isEmpty()) {
            Toast.makeText(this, R.string.campo_obrigatorio, Toast.LENGTH_SHORT).show()
            return
        }
        val db = (application as App).db
        val d = Delivery(
            id = editingId ?: 0,
            routeId = routeId,
            address = address,
            number = number,
            city = city,
            neighborhood = edtNeighborhood.text.toString().trim(),
            clientName = edtClient.text.toString().trim(),
            orderNumber = edtOrder.text.toString().trim(),
            phone = edtPhone.text.toString().trim(),
            notes = edtNotes.text.toString().trim()
        )
        if (editingId == null) {
            db.addDelivery(routeId, d)
        } else {
            val existing = db.getDelivery(editingId!!)
            if (existing != null) {
                db.updateDelivery(existing.copy(
                    address = d.address, number = d.number, city = d.city,
                    neighborhood = d.neighborhood, clientName = d.clientName,
                    orderNumber = d.orderNumber, phone = d.phone, notes = d.notes
                ))
            }
            editingId = null
            findViewById<Button>(R.id.btnAddDelivery).setText(R.string.adicionar_entrega)
        }
        clearForm()
        refresh()
    }

    private fun startEdit(d: Delivery) {
        editingId = d.id
        edtAddress.setText(d.address)
        edtNumber.setText(d.number)
        edtCity.setText(d.city)
        edtNeighborhood.setText(d.neighborhood)
        edtClient.setText(d.clientName)
        edtOrder.setText(d.orderNumber)
        edtPhone.setText(d.phone)
        edtNotes.setText(d.notes)
        findViewById<Button>(R.id.btnAddDelivery).setText(R.string.salvar_alteracoes)
        Toast.makeText(this, "Editando entrega. Altere os dados e toque em Salvar alterações.", Toast.LENGTH_SHORT).show()
    }

    private fun confirmDelete(d: Delivery) {
        AlertDialog.Builder(this)
            .setMessage(R.string.confirmar_excluir_entrega)
            .setPositiveButton(R.string.excluir) { _, _ ->
                (application as App).db.deleteDelivery(d.id)
                if (editingId == d.id) {
                    editingId = null
                    clearForm()
                    findViewById<Button>(R.id.btnAddDelivery).setText(R.string.adicionar_entrega)
                }
                refresh()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun clearForm() {
        listOf(edtAddress, edtNumber, edtCity, edtNeighborhood, edtClient, edtOrder, edtPhone, edtNotes).forEach { it.setText("") }
        edtAddress.requestFocus()
    }
}

class SimpleDeliveryAdapter(
    private val onEdit: (Delivery) -> Unit,
    private val onDelete: (Delivery) -> Unit
) : RecyclerView.Adapter<SimpleDeliveryAdapter.VH>() {

    private val items = mutableListOf<Delivery>()

    fun submit(list: List<Delivery>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_delivery_simple, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position], onEdit, onDelete)

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        private val title: TextView = v.findViewById(R.id.txtTitle)
        private val subtitle: TextView = v.findViewById(R.id.txtSubtitle)
        private val btnEdit: Button = v.findViewById(R.id.btnEdit)
        private val btnDelete: Button = v.findViewById(R.id.btnDelete)
        fun bind(d: Delivery, onEdit: (Delivery) -> Unit, onDelete: (Delivery) -> Unit) {
            val addr = "${d.address}, ${d.number} - ${d.city}" + if (d.neighborhood.isNotBlank()) " (${d.neighborhood})" else ""
            title.text = addr
            val parts = mutableListOf<String>()
            if (d.clientName.isNotBlank()) parts.add("Cliente: ${d.clientName}")
            if (d.orderNumber.isNotBlank()) parts.add("OS: ${d.orderNumber}")
            if (d.phone.isNotBlank()) parts.add("Tel: ${d.phone}")
            subtitle.text = if (parts.isEmpty()) "Sem informações extras" else parts.joinToString(" • ")
            btnEdit.setOnClickListener { onEdit(d) }
            btnDelete.setOnClickListener { onDelete(d) }
        }
    }
}
