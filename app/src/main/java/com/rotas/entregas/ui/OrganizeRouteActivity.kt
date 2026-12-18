package com.rotas.entregas.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.rotas.entregas.App
import com.rotas.entregas.R
import com.rotas.entregas.data.Delivery
import java.util.Collections

class OrganizeRouteActivity : AppCompatActivity() {

    private var routeId: Long = -1
    private lateinit var adapter: OrganizeAdapter
    private lateinit var itemTouchHelper: ItemTouchHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_organize_route)

        routeId = intent.getLongExtra("routeId", -1)
        if (routeId <= 0) { finish(); return }

        val recycler = findViewById<RecyclerView>(R.id.recyclerOrganize)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = OrganizeAdapter(
            onDelete = { confirmDelete(it) },
            onStartDrag = { vh -> itemTouchHelper.startDrag(vh) }
        )
        recycler.adapter = adapter

        val callback = object : ItemTouchHelper.SimpleCallback(ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                val from = vh.bindingAdapterPosition
                val to = target.bindingAdapterPosition
                adapter.move(from, to)
                return true
            }
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}
            override fun isLongPressDragEnabled(): Boolean = false
            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                persistOrder()
            }
        }
        itemTouchHelper = ItemTouchHelper(callback)
        itemTouchHelper.attachToRecyclerView(recycler)

        findViewById<Button>(R.id.btnAddDelivery).setOnClickListener {
            val i = Intent(this, ManageDeliveriesActivity::class.java)
            i.putExtra("routeId", routeId)
            startActivity(i)
        }
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnStart).setOnClickListener {
            val items = adapter.currentItems()
            if (items.isEmpty()) {
                Toast.makeText(this, R.string.nenhuma_entrega_para_iniciar, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            persistOrder()
            val i = Intent(this, RouteInProgressActivity::class.java)
            i.putExtra("routeId", routeId)
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(i)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val db = (application as App).db
        // Organize should show pending deliveries in order; if none pending, show all
        val pending = db.getPendingDeliveries(routeId)
        val items = if (pending.isNotEmpty()) pending else db.getDeliveriesForRoute(routeId)
        adapter.submit(items)
    }

    private fun persistOrder() {
        val ids = adapter.currentItems().map { it.id }
        if (ids.isNotEmpty()) {
            (application as App).db.updatePositions(routeId, ids)
            adapter.notifyPositionsChanged()
        }
    }

    private fun confirmDelete(d: Delivery) {
        AlertDialog.Builder(this)
            .setMessage(R.string.confirmar_excluir_entrega)
            .setPositiveButton(R.string.excluir) { _, _ ->
                (application as App).db.deleteDelivery(d.id)
                refresh()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }
}

class OrganizeAdapter(
    private val onDelete: (Delivery) -> Unit,
    private val onStartDrag: (RecyclerView.ViewHolder) -> Unit
) : RecyclerView.Adapter<OrganizeAdapter.VH>() {
    private val items = mutableListOf<Delivery>()

    fun submit(list: List<Delivery>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    fun move(from: Int, to: Int) {
        if (from == RecyclerView.NO_POSITION || to == RecyclerView.NO_POSITION) return
        if (from < 0 || to < 0 || from >= items.size || to >= items.size) return
        Collections.swap(items, from, to)
        notifyItemMoved(from, to)
    }

    fun currentItems(): List<Delivery> = items.toList()

    fun notifyPositionsChanged() {
        notifyItemRangeChanged(0, items.size)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_organize, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position], position + 1, onDelete, onStartDrag)
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        private val handle: TextView = v.findViewById(R.id.txtHandle)
        private val pos: TextView = v.findViewById(R.id.txtPosition)
        private val title: TextView = v.findViewById(R.id.txtTitle)
        private val subtitle: TextView = v.findViewById(R.id.txtSubtitle)
        private val btnDelete: ImageButton = v.findViewById(R.id.btnDelete)

        fun bind(d: Delivery, position: Int, onDelete: (Delivery) -> Unit, onStartDrag: (RecyclerView.ViewHolder) -> Unit) {
            pos.text = position.toString()
            title.text = "${d.address}, ${d.number} - ${d.city}"
            val extra = listOfNotNull(
                d.neighborhood.takeIf { it.isNotBlank() }?.let { "Bairro: $it" },
                d.clientName.takeIf { it.isNotBlank() }?.let { "Cliente: $it" }
            ).joinToString(" • ")
            subtitle.text = extra.ifBlank { "Sem informações extras" }
            btnDelete.setOnClickListener { onDelete(d) }
            handle.setOnTouchListener { _, event ->
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    onStartDrag(this)
                }
                false
            }
            itemView.setOnLongClickListener {
                onStartDrag(this)
                true
            }
        }
    }
}
