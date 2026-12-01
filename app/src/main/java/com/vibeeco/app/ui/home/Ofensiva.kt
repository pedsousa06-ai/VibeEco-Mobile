package com.vibeeco.app.ui.home

import com.vibeeco.app.data.api.model.OfensivaInicioDto
import java.time.LocalDate

/**
 * Mesma regra da ofensiva do site:
 *  - só conta o dia com status_ofensiva = 1;
 *  - a sequência são dias CONSECUTIVOS até hoje (se hoje ainda não foi cumprido, continua viva a partir de ontem).
 * data_ofensiva chega do back como "dd/MM/yyyy HH:mm".
 */
private fun diasCumpridos(registros: List<OfensivaInicioDto>): Set<LocalDate> =
    registros
        .filter { it.statusOfensiva == 1 }
        .mapNotNull { paraData(it.dataOfensiva) }
        .toSet()

private fun paraData(texto: String?): LocalDate? {
    val dia = texto?.trim()?.substringBefore(' ')?.split('/') ?: return null
    if (dia.size != 3) return null
    return try {
        LocalDate.of(dia[2].toInt(), dia[1].toInt(), dia[0].toInt())
    } catch (e: Exception) {
        null
    }
}

fun calcularSequencia(registros: List<OfensivaInicioDto>, hoje: LocalDate = LocalDate.now()): Int {
    val dias = diasCumpridos(registros)
    var cursor = if (hoje in dias) hoje else hoje.minusDays(1)
    var total = 0
    while (cursor in dias) {
        total++
        cursor = cursor.minusDays(1)
    }
    return total
}

/** Segunda a domingo da semana atual: true nos dias cumpridos. */
fun semanaAtual(registros: List<OfensivaInicioDto>, hoje: LocalDate = LocalDate.now()): List<Boolean> {
    val dias = diasCumpridos(registros)
    val segunda = hoje.minusDays((hoje.dayOfWeek.value - 1).toLong())
    return List(7) { i -> segunda.plusDays(i.toLong()) in dias }
}
