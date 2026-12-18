package com.rotas.entregas.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.rotas.entregas.util.nowIso
import com.rotas.entregas.util.todayBr

class DbHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE routes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL DEFAULT '',
                date TEXT NOT NULL,
                status TEXT NOT NULL,
                created_at TEXT NOT NULL,
                finished_at TEXT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE deliveries (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                route_id INTEGER NOT NULL,
                position INTEGER NOT NULL,
                address TEXT NOT NULL,
                number TEXT NOT NULL DEFAULT '',
                city TEXT NOT NULL DEFAULT '',
                neighborhood TEXT NOT NULL DEFAULT '',
                client_name TEXT NOT NULL DEFAULT '',
                order_number TEXT NOT NULL DEFAULT '',
                phone TEXT NOT NULL DEFAULT '',
                notes TEXT NOT NULL DEFAULT '',
                status TEXT NOT NULL,
                cancel_reason TEXT NOT NULL DEFAULT '',
                cancel_description TEXT NOT NULL DEFAULT '',
                canceled_at TEXT,
                completed_at TEXT,
                FOREIGN KEY(route_id) REFERENCES routes(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE cancel_reasons (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                is_default INTEGER NOT NULL DEFAULT 0,
                active INTEGER NOT NULL DEFAULT 1,
                sort_order INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        seedDefaultReasons(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // v1 initial
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    private fun seedDefaultReasons(db: SQLiteDatabase) {
        val defaults = listOf(
            "Cliente ausente",
            "Endereço incorreto",
            "Cliente recusou o recebimento",
            "Estabelecimento fechado",
            "Problema no produto ou pedido",
            "Outro"
        )
        defaults.forEachIndexed { index, name ->
            val cv = ContentValues().apply {
                put("name", name)
                put("is_default", 1)
                put("active", 1)
                put("sort_order", index)
            }
            db.insert("cancel_reasons", null, cv)
        }
    }

    // Routes
    fun createRoute(name: String, date: String = todayBr()): Long {
        val cv = ContentValues().apply {
            put("name", name.trim())
            put("date", date)
            put("status", RouteStatus.IN_PROGRESS)
            put("created_at", nowIso())
        }
        return writableDatabase.insert("routes", null, cv)
    }

    fun getRoute(id: Long): Route? {
        readableDatabase.rawQuery("SELECT * FROM routes WHERE id=?", arrayOf(id.toString())).use { c ->
            if (c.moveToFirst()) return c.toRoute()
        }
        return null
    }

    fun getCurrentInProgressRoute(): Route? {
        readableDatabase.rawQuery(
            "SELECT * FROM routes WHERE status=? ORDER BY id DESC LIMIT 1",
            arrayOf(RouteStatus.IN_PROGRESS)
        ).use { c ->
            if (c.moveToFirst()) return c.toRoute()
        }
        return null
    }

    fun getAllRoutes(): List<RouteSummary> {
        val list = mutableListOf<RouteSummary>()
        readableDatabase.rawQuery(
            "SELECT * FROM routes ORDER BY id DESC", null
        ).use { c ->
            while (c.moveToNext()) {
                val route = c.toRoute()
                list.add(getRouteSummary(route))
            }
        }
        return list
    }

    fun finishRoute(routeId: Long) {
        val cv = ContentValues().apply {
            put("status", RouteStatus.FINISHED)
            put("finished_at", nowIso())
        }
        writableDatabase.update("routes", cv, "id=?", arrayOf(routeId.toString()))
    }

    fun deleteRoute(routeId: Long) {
        writableDatabase.delete("routes", "id=?", arrayOf(routeId.toString()))
    }

    fun getRouteSummary(route: Route): RouteSummary {
        var total = 0; var done = 0; var canceled = 0; var pending = 0
        readableDatabase.rawQuery(
            "SELECT status, COUNT(*) FROM deliveries WHERE route_id=? GROUP BY status",
            arrayOf(route.id.toString())
        ).use { c ->
            while (c.moveToNext()) {
                val status = c.getString(0)
                val count = c.getInt(1)
                total += count
                when (status) {
                    DeliveryStatus.DONE -> done = count
                    DeliveryStatus.CANCELED -> canceled = count
                    DeliveryStatus.PENDING -> pending = count
                }
            }
        }
        return RouteSummary(route, total, done, canceled, pending)
    }

    fun getRouteSummaryById(routeId: Long): RouteSummary? {
        val route = getRoute(routeId) ?: return null
        return getRouteSummary(route)
    }

    // Deliveries
    fun addDelivery(routeId: Long, d: Delivery): Long {
        val pos = nextPosition(routeId)
        val cv = d.toContentValues().apply {
            put("route_id", routeId)
            put("position", pos)
            put("status", DeliveryStatus.PENDING)
            putNull("canceled_at")
            putNull("completed_at")
            put("cancel_reason", "")
            put("cancel_description", "")
        }
        return writableDatabase.insert("deliveries", null, cv)
    }

    fun updateDelivery(d: Delivery) {
        val cv = d.toContentValues()
        writableDatabase.update("deliveries", cv, "id=?", arrayOf(d.id.toString()))
    }

    fun deleteDelivery(id: Long) {
        writableDatabase.delete("deliveries", "id=?", arrayOf(id.toString()))
    }

    fun getDelivery(id: Long): Delivery? {
        readableDatabase.rawQuery("SELECT * FROM deliveries WHERE id=?", arrayOf(id.toString())).use { c ->
            if (c.moveToFirst()) return c.toDelivery()
        }
        return null
    }

    fun getDeliveriesForRoute(routeId: Long): List<Delivery> {
        val list = mutableListOf<Delivery>()
        readableDatabase.rawQuery(
            """
            SELECT * FROM deliveries WHERE route_id=?
            ORDER BY 
              CASE status WHEN 'PENDENTE' THEN 0 WHEN 'CONCLUIDA' THEN 1 WHEN 'CANCELADA' THEN 2 ELSE 3 END,
              CASE status WHEN 'CONCLUIDA' THEN IFNULL(completed_at, '') ELSE '' END ASC,
              position ASC, id ASC
            """.trimIndent(),
            arrayOf(routeId.toString())
        ).use { c -> while (c.moveToNext()) list.add(c.toDelivery()) }
        return list
    }

    fun getPendingDeliveries(routeId: Long): List<Delivery> {
        val list = mutableListOf<Delivery>()
        readableDatabase.rawQuery(
            "SELECT * FROM deliveries WHERE route_id=? AND status=? ORDER BY position ASC, id ASC",
            arrayOf(routeId.toString(), DeliveryStatus.PENDING)
        ).use { c -> while (c.moveToNext()) list.add(c.toDelivery()) }
        return list
    }

    fun getDeliveriesByStatus(routeId: Long, status: String): List<Delivery> {
        val list = mutableListOf<Delivery>()
        val order = when (status) {
            DeliveryStatus.DONE -> "ORDER BY IFNULL(completed_at,'') ASC, position ASC, id ASC"
            DeliveryStatus.CANCELED -> "ORDER BY IFNULL(canceled_at,'') ASC, position ASC, id ASC"
            else -> "ORDER BY position ASC, id ASC"
        }
        readableDatabase.rawQuery(
            "SELECT * FROM deliveries WHERE route_id=? AND status=? $order",
            arrayOf(routeId.toString(), status)
        ).use { c -> while (c.moveToNext()) list.add(c.toDelivery()) }
        return list
    }

    fun countDeliveries(routeId: Long): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM deliveries WHERE route_id=?",
            arrayOf(routeId.toString())
        ).use { c -> if (c.moveToFirst()) return c.getInt(0) }
        return 0
    }

    fun nextPosition(routeId: Long): Int {
        readableDatabase.rawQuery(
            "SELECT COALESCE(MAX(position), 0) + 1 FROM deliveries WHERE route_id=?",
            arrayOf(routeId.toString())
        ).use { c -> if (c.moveToFirst()) return c.getInt(0) }
        return 1
    }

    fun updatePositions(routeId: Long, orderedIds: List<Long>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            orderedIds.forEachIndexed { index, id ->
                val cv = ContentValues().apply { put("position", index + 1) }
                db.update("deliveries", cv, "id=? AND route_id=?", arrayOf(id.toString(), routeId.toString()))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun markDone(id: Long) {
        val cv = ContentValues().apply {
            put("status", DeliveryStatus.DONE)
            put("completed_at", nowIso())
            put("cancel_reason", "")
            put("cancel_description", "")
            putNull("canceled_at")
        }
        writableDatabase.update("deliveries", cv, "id=?", arrayOf(id.toString()))
    }

    fun markCanceled(id: Long, reason: String, description: String) {
        val cv = ContentValues().apply {
            put("status", DeliveryStatus.CANCELED)
            put("cancel_reason", reason)
            put("cancel_description", description.trim())
            put("canceled_at", nowIso())
            putNull("completed_at")
        }
        writableDatabase.update("deliveries", cv, "id=?", arrayOf(id.toString()))
    }

    fun markPending(id: Long) {
        // When undoing, put back at end of pending list
        val delivery = getDelivery(id) ?: return
        val pos = nextPosition(delivery.routeId)
        val cv = ContentValues().apply {
            put("status", DeliveryStatus.PENDING)
            put("position", pos)
            put("cancel_reason", "")
            put("cancel_description", "")
            putNull("canceled_at")
            putNull("completed_at")
        }
        writableDatabase.update("deliveries", cv, "id=?", arrayOf(id.toString()))
    }

    // Cancel reasons
    fun getCancelReasons(activeOnly: Boolean = true): List<CancelReason> {
        val list = mutableListOf<CancelReason>()
        val where = if (activeOnly) "WHERE active=1" else ""
        readableDatabase.rawQuery(
            "SELECT * FROM cancel_reasons $where ORDER BY sort_order ASC, id ASC", null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    CancelReason(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        name = c.getString(c.getColumnIndexOrThrow("name")),
                        isDefault = c.getInt(c.getColumnIndexOrThrow("is_default")) == 1,
                        active = c.getInt(c.getColumnIndexOrThrow("active")) == 1,
                        sortOrder = c.getInt(c.getColumnIndexOrThrow("sort_order"))
                    )
                )
            }
        }
        return list
    }

    fun addCancelReason(name: String): Long {
        val max = readableDatabase.rawQuery("SELECT COALESCE(MAX(sort_order),0)+1 FROM cancel_reasons", null).use {
            if (it.moveToFirst()) it.getInt(0) else 0
        }
        val cv = ContentValues().apply {
            put("name", name.trim())
            put("is_default", 0)
            put("active", 1)
            put("sort_order", max)
        }
        return writableDatabase.insert("cancel_reasons", null, cv)
    }

    fun updateCancelReason(id: Long, name: String, active: Boolean) {
        val cv = ContentValues().apply {
            put("name", name.trim())
            put("active", if (active) 1 else 0)
        }
        writableDatabase.update("cancel_reasons", cv, "id=?", arrayOf(id.toString()))
    }

    fun deleteCancelReason(id: Long) {
        // only non-default
        writableDatabase.delete("cancel_reasons", "id=? AND is_default=0", arrayOf(id.toString()))
    }

    // Backup
    fun exportBackup(): BackupPayload {
        val routes = mutableListOf<Route>()
        readableDatabase.rawQuery("SELECT * FROM routes ORDER BY id ASC", null).use { c ->
            while (c.moveToNext()) routes.add(c.toRoute())
        }
        val deliveries = mutableListOf<Delivery>()
        readableDatabase.rawQuery("SELECT * FROM deliveries ORDER BY id ASC", null).use { c ->
            while (c.moveToNext()) deliveries.add(c.toDelivery())
        }
        val reasons = getCancelReasons(activeOnly = false)
        return BackupPayload(routes = routes, deliveries = deliveries, cancelReasons = reasons, exportedAt = nowIso())
    }

    fun importBackup(payload: BackupPayload) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("deliveries", null, null)
            db.delete("routes", null, null)
            db.delete("cancel_reasons", null, null)

            for (r in payload.routes) {
                val cv = ContentValues().apply {
                    put("id", r.id)
                    put("name", r.name)
                    put("date", r.date)
                    put("status", r.status)
                    put("created_at", r.createdAt)
                    if (r.finishedAt == null) putNull("finished_at") else put("finished_at", r.finishedAt)
                }
                db.insert("routes", null, cv)
            }
            for (d in payload.deliveries) {
                val cv = d.toContentValues().apply {
                    put("id", d.id)
                    put("route_id", d.routeId)
                    put("position", d.position)
                    put("status", d.status)
                    put("cancel_reason", d.cancelReason)
                    put("cancel_description", d.cancelDescription)
                    if (d.canceledAt == null) putNull("canceled_at") else put("canceled_at", d.canceledAt)
                    if (d.completedAt == null) putNull("completed_at") else put("completed_at", d.completedAt)
                }
                db.insert("deliveries", null, cv)
            }
            for (reason in payload.cancelReasons) {
                val cv = ContentValues().apply {
                    put("id", reason.id)
                    put("name", reason.name)
                    put("is_default", if (reason.isDefault) 1 else 0)
                    put("active", if (reason.active) 1 else 0)
                    put("sort_order", reason.sortOrder)
                }
                db.insert("cancel_reasons", null, cv)
            }
            // Ensure default reasons exist if backup had none
            val count = db.rawQuery("SELECT COUNT(*) FROM cancel_reasons", null).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
            if (count == 0) seedDefaultReasons(db)

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun android.database.Cursor.toRoute(): Route = Route(
        id = getLong(getColumnIndexOrThrow("id")),
        name = getString(getColumnIndexOrThrow("name")) ?: "",
        date = getString(getColumnIndexOrThrow("date")) ?: "",
        status = getString(getColumnIndexOrThrow("status")) ?: RouteStatus.IN_PROGRESS,
        createdAt = getString(getColumnIndexOrThrow("created_at")) ?: "",
        finishedAt = getString(getColumnIndexOrThrow("finished_at"))
    )

    private fun android.database.Cursor.toDelivery(): Delivery = Delivery(
        id = getLong(getColumnIndexOrThrow("id")),
        routeId = getLong(getColumnIndexOrThrow("route_id")),
        position = getInt(getColumnIndexOrThrow("position")),
        address = getString(getColumnIndexOrThrow("address")) ?: "",
        number = getString(getColumnIndexOrThrow("number")) ?: "",
        city = getString(getColumnIndexOrThrow("city")) ?: "",
        neighborhood = getString(getColumnIndexOrThrow("neighborhood")) ?: "",
        clientName = getString(getColumnIndexOrThrow("client_name")) ?: "",
        orderNumber = getString(getColumnIndexOrThrow("order_number")) ?: "",
        phone = getString(getColumnIndexOrThrow("phone")) ?: "",
        notes = getString(getColumnIndexOrThrow("notes")) ?: "",
        status = getString(getColumnIndexOrThrow("status")) ?: DeliveryStatus.PENDING,
        cancelReason = getString(getColumnIndexOrThrow("cancel_reason")) ?: "",
        cancelDescription = getString(getColumnIndexOrThrow("cancel_description")) ?: "",
        canceledAt = getString(getColumnIndexOrThrow("canceled_at")),
        completedAt = getString(getColumnIndexOrThrow("completed_at"))
    )

    private fun Delivery.toContentValues(): ContentValues = ContentValues().apply {
        put("address", address.trim())
        put("number", number.trim())
        put("city", city.trim())
        put("neighborhood", neighborhood.trim())
        put("client_name", clientName.trim())
        put("order_number", orderNumber.trim())
        put("phone", phone.trim())
        put("notes", notes.trim())
    }

    companion object {
        private const val DB_NAME = "rotas.db"
        private const val DB_VERSION = 1
    }
}

data class BackupPayload(
    val schemaVersion: Int = 1,
    val exportedAt: String = "",
    val routes: List<Route> = emptyList(),
    val deliveries: List<Delivery> = emptyList(),
    val cancelReasons: List<CancelReason> = emptyList()
)
