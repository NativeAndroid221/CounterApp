package com.example.delivery.uiux

/**
 * Filtra todos los caracteres que no sean dígitos (0-9).
 */
fun String.filterDigits(): String = this.filter { it.isDigit() }

/**
 * Filtra todos los caracteres que no sean dígitos o punto decimal.
 * Sólo permite un único punto en la cadena.
 */
fun String.filterDecimal(): String {
    // Filtrar dígitos y puntos
    val filtered = this.filter { it.isDigit() || it == '.' }
    // Si no hay punto, devolvemos directamente

    val firstDotIndex = filtered.indexOf('.')
    if (firstDotIndex == -1) return filtered

    // Construir la cadena: todo hasta el primer punto (incluido), y luego sin más puntos
    val beforeDot = filtered.substring(0, firstDotIndex + 1)
    val afterDot = filtered.substring(firstDotIndex + 1).replace(".", "")
    return beforeDot + afterDot
}
