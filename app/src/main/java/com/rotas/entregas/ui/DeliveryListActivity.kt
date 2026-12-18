package com.rotas.entregas.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.rotas.entregas.App
import com.rotas.entregas.R
import com.rotas.entregas.data.Delivery
import com.rotas.entregas.data.DeliveryStatus
import com.rotas.entregas.util.formatIsoToBr
import java.util.Collections

class DeliveryListActivity : AppCompatActivity() {

    private var routeId: Long = -1
    private lateinit var pendingAdapter: StatusDeliveryAdapter
    private lateinit var doneAdapter: StatusDeliveryAdapter
    private lateinit var canceledAdapter: StatusDeliveryAdapter
    private lateinit var touchHelper: ItemTouchHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_delivery_list)
        routeId = intent.getLongExtra("routeId", -1)
        if (routeId <= 0) { finish(); return }

        pendingAdapter = StatusDeliveryAdapter(
            mode = Mode.PENDING,
            onPrimary = { d -> // concluir
                (application as App).db.markDone(d.id)
                Toast.makeText(this, R.string.entrega_concluida, Toast.LENGTH_SHORT).show()
                refresh()
            },
            onSecondary = { d -> // cancelar
                val i = Intent(this, CancelDeliveryActivity::class.java)
                i.putExtra("deliveryId", d.id)
                startActivity(i)
            },
            onStartDrag = { vh -> touchHelper.startDrag(vh) },
            onClick = { d -> showPendingActions(d) }
        )
        doneAdapter = StatusDeliveryAdapter(
            mode = Mode.DONE,
            onPrimary = { d ->
                (application as App).db.markPending(d.id)
                Toast.makeText(this, R.string.entrega_reaberta, Toast.LENGTH_SHORT).show()
                refresh()
            },
            onSecondary = {},
            onStartDrag = {},
            onClick = {}
        )
        canceledAdapter = StatusDeliveryAdapter(
            mode = Mode.CANCELED,
            onPrimary = { d ->
                (application as App).db.markPending(d.id)
                Toast.makeText(this, R.string.entrega_reaberta, Toast.LENGTH_SHORT).show()
                refresh()
            },
            onSecondary = {},
            onStartDrag = {},
            onClick = {}
        )

        val rp = findViewById<RecyclerView>(R.id.recyclerPending)
        rp.layoutManager = LinearLayoutManager(this)
        rp.adapter = pendingAdapter
        rp.isNestedScrollingEnabled = false

        val rd = findViewById<RecyclerView>(R.id.recyclerDone)
        rd.layoutManager = LinearLayoutManager(this)
        rd.adapter = doneAdapter
        rd.isNestedScrollingEnabled = false

        val rc = findViewById<RecyclerView>(R.id.recyclerCanceled)
        rc.layoutManager = LinearLayoutManager(this)
        rc.adapter = canceledAdapter
        rc.isNestedScrollingEnabled = false

        val callback = object : ItemTouchHelper.SimpleCallback(ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                pendingAdapter.move(vh.bindingAdapterPosition, target.bindingAdapterPosition)
                return true
            }
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}
            override fun isLongPressDragEnabled(): Boolean = false
            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                persistPendingOrder()
            }
        }
        touchHelper = ItemTouchHelper(callback)
        touchHelper.attachToRecyclerView(rp)

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val db = (application as App).db
        val pending = db.getDeliveriesByStatus(routeId, DeliveryStatus.PENDING)
        val done = db.getDeliveriesByStatus(routeId, DeliveryStatus.DONE)
        val canceled = db.getDeliveriesByStatus(routeId, DeliveryStatus.CANCELED)

        pendingAdapter.submit(pending)
        doneAdapter.submit(done)
        canceledAdapter.submit(canceled)

        findViewById<TextView>(R.id.headerPending).text = "Pendentes (${pending.size})"
        findViewById<TextView>(R.id.headerDone).text = "Concluídas (${done.size})"
        findViewById<TextView>(R.id.headerCanceled).text = "Canceladas (${canceled.size})"

        findViewById<View>(R.id.emptyPending).visibility = if (pending.isEmpty()) View.VISIBLE else View.GONE
        findViewById<View>(R.id.emptyDone).visibility = if (done.isEmpty()) View.VISIBLE else View.GONE
        findViewById<View>(R.id.emptyCanceled).visibility = if (canceled.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun persistPendingOrder() {
        val ids = pendingAdapter.currentItems().map { it.id }
        if (ids.isNotEmpty()) (application as App).db.updatePositions(routeId, ids)
        pendingAdapter.notifyDataSetChanged()
    }

    private fun showPendingActions(d: Delivery) {
        val options = arrayOf("Concluir", "Cancelar", "Editar", "Excluir")
        AlertDialog.Builder(this)
            .setTitle("Entrega")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        (application as App).db.markDone(d.id)
                        Toast.makeText(this, R.string.entrega_concluida, Toast.LENGTH_SHORT).show()
                        refresh()
                    }
                    1 -> {
                        val i = Intent(this, CancelDeliveryActivity::class.java)
                        i.putExtra("deliveryId", d.id)
                        startActivity(i)
                    }
                    2 -> {
                        val i = Intent(this, EditDeliveryActivity::class.java)
                        i.putExtra("deliveryId", d.id)
                        startActivity(i)
                    }
                    3 -> confirmDelete(d)
                }
            }
            .show()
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

enum class Mode { PENDING, DONE, CANCELED }

class StatusDeliveryAdapter(
    private val mode: Mode,
    private val onPrimary: (Delivery) -> Unit,
    private val onSecondary: (Delivery) -> Unit,
    private val onStartDrag: (RecyclerView.ViewHolder) -> Unit,
    private val onClick: (Delivery) -> Unit
) : RecyclerView.Adapter<StatusDeliveryAdapter.VH>() {

    private val items = mutableListOf<Delivery>()

    fun submit(list: List<Delivery>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    fun move(from: Int, to: Int) {
        if (from < 0 || to < 0 || from >= items.size || to >= items.size) return
        Collections.swap(items, from, to)
        notifyItemMoved(from, to)
        notifyItemChanged(from)
        notifyItemChanged(to)
    }

    fun currentItems(): List<Delivery> = items.toList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_delivery_status, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position], position + 1, mode, onPrimary, onSecondary, onStartDrag, onClick)
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        private val handle: TextView = v.findViewById(R.id.txtHandle)
        private val pos: TextView = v.findViewById(R.id.txtPosition)
        private val title: TextView = v.findViewById(R.id.txtTitle)
        private val subtitle: TextView = v.findViewById(R.id.txtSubtitle)
        private val meta: TextView = v.findViewById(R.id.txtMeta)
        private val actionRow: View = v.findViewById(R.id.actionRow)
        private val btnPrimary: Button = v.findViewById(R.id.btnPrimary)
        private val btnSecondary: Button = v.findViewById(R.id.btnSecondary)

        fun bind(
            d: Delivery,
            position: Int,
            mode: Mode,
            onPrimary: (Delivery) -> Unit,
            onSecondary: (Delivery) -> Unit,
            onStartDrag: (RecyclerView.ViewHolder) -> Unit,
            onClick: (Delivery) -> Unit
        ) {
            pos.text = "#$position"
            title.text = "${d.address}, ${d.number} - ${d.city}" + if (d.neighborhood.isNotBlank()) " (${d.neighborhood})" else ""
            val parts = mutableListOf<String>()
            if (d.clientName.isNotBlank()) parts.add("Cliente: ${d.clientName}")
            if (d.orderNumber.isNotBlank()) parts.add("OS: ${d.orderNumber}")
            if (d.phone.isNotBlank()) parts.add("Tel: ${d.phone}")
            subtitle.text = if (parts.isEmpty()) "Sem informações extras" else parts.joinToString(" • ")

            when (mode) {
                Mode.PENDING -> {
                    handle.visibility = View.VISIBLE
                    actionRow.visibility = View.VISIBLE
                    btnPrimary.text = "Concluir"
                    btnSecondary.text = "Cancelar"
                    btnSecondary.visibility = View.VISIBLE
                    meta.visibility = View.GONE
                    btnPrimary.setOnClickListener { onPrimary(d) }
                    btnSecondary.setOnClickListener { onSecondary(d) }
                    handle.setOnTouchListener { _, event ->
                        if (event.actionMasked == MotionEvent.ACTION_DOWN) onStartDrag(this)
                        false
                    }
                    itemView.setOnClickListener { onClick(d) }
                    itemView.setOnLongClickListener { onStartDrag(this); true }
                }
                Mode.DONE -> {
                    handle.visibility = View.GONE
                    actionRow.visibility = View.VISIBLE
                    btnPrimary.text = "Desfazer"
                    btnSecondary.visibility = View.GONE
                    meta.visibility = View.VISIBLE
                    meta.text = "Concluída em: ${formatIsoToBr(d.completedAt)}"
                    btnPrimary.setOnClickListener { onPrimary(d) }
                    itemView.setOnClickListener(null)
                    itemView.setOnLongClickListener(null)
                    handle.setOnTouchListener(null)
                }
                Mode.CANCELED -> {
                    handle.visibility = View.GONE
                    actionRow.visibility = View.VISIBLE
                    btnPrimary.text = "Desfazer"
                    btnSecondary.visibility = View.GONE
                    val reason = if (d.cancelReason.isNotBlank()) d.cancelReason else "-"
                    val desc = if (d.cancelDescription.isNotBlank()) " • ${d.cancelDescription}" else ""
                    meta.visibility = View.VISIBLE
                    meta.text = "Motivo: $reason$desc\nCancelada em: ${formatIsoToBr(d.canceledAt)}"
                    btnPrimary.setOnClickListener { onPrimary(d) }
                    itemView.setOnClickListener(null)
                    itemView.setOnLongClickListener(null)
                    handle.setOnTouchListener(null)
                }
            }
        }
    }
}
