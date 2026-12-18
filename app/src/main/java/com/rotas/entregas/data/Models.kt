package com.rotas.entregas.data

object RouteStatus {
    const val IN_PROGRESS = "EM_ANDAMENTO"
    const val FINISHED = "FINALIZADA"
}

object DeliveryStatus {
    const val PENDING = "PENDENTE"
    const val DONE = "CONCLUIDA"
    const val CANCELED = "CANCELADA"
}

data class Route(
    val id: Long = 0,
    val name: String = "",
    val date: String = "",
    val status: String = RouteStatus.IN_PROGRESS,
    val createdAt: String = "",
    val finishedAt: String? = null
)

data class Delivery(
    val id: Long = 0,
    val routeId: Long = 0,
    val position: Int = 0,
    val address: String = "",
    val number: String = "",
    val city: String = "",
    val neighborhood: String = "",
    val clientName: String = "",
    val orderNumber: String = "",
    val phone: String = "",
    val notes: String = "",
    val status: String = DeliveryStatus.PENDING,
    val cancelReason: String = "",
    val cancelDescription: String = "",
    val canceledAt: String? = null,
    val completedAt: String? = null
)

data class RouteSummary(
    val route: Route,
    val total: Int,
    val done: Int,
    val canceled: Int,
    val pending: Int
)

data class CancelReason(
    val id: Long = 0,
    val name: String,
    val isDefault: Boolean = false,
    val active: Boolean = true,
    val sortOrder: Int = 0
)
