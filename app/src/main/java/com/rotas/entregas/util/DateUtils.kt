package com.rotas.entregas.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val brDate: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val iso: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

fun todayBr(): String = LocalDate.now().format(brDate)

fun nowIso(): String = LocalDateTime.now().format(iso)

fun formatIsoToBr(isoStr: String?): String {
    if (isoStr.isNullOrBlank()) return "-"
    return try {
        LocalDateTime.parse(isoStr, iso).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
    } catch (_: Exception) {
        isoStr
    }
}
