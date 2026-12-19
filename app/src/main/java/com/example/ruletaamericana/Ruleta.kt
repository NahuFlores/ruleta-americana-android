package com.example.ruletaamericana

import kotlin.random.Random

// REGLAS DEL JUEGO – RULETA AMERICANA
// Este archivo no tiene nada de Android: son solo funciones de Kotlin
// Las usan las pantallas de Apuestas (validar y sortear) y de Resultados (comparar)

// Todos los números de la ruleta como TEXTO
// Si fueran Int no se podría diferenciar el 0 del 00
// Está fuera de las funciones para que cualquier archivo del proyecto la pueda usar
val numerosRuleta = mutableListOf(
    "00", "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12",
    "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24",
    "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36"
)

// Función que valida si una apuesta es correcta:
// un numero de la ruleta (00, 0 al 36), o las palabras rojo, negro, par, impar, 1d, 2d o 3d
// Devuelve true si es válida y false si no, y con eso la pantalla decide si avanza o muestra el error
fun esApuestaValida(apuesta: String): Boolean {
    val palabras = mutableListOf("rojo", "negro", "par", "impar", "1d", "2d", "3d")

    // "in" pregunta si el texto está dentro de la lista
    return apuesta in numerosRuleta || apuesta in palabras
}

// Función que sortea un número de la ruleta (puede salir el 00)
// Se sortea una POSICIÓN de la lista (de 0 a 37) y se devuelve el número que está ahí,
// así todos tienen la misma chance, incluido el 00
fun sortearNumero(): String {
    return numerosRuleta[Random.nextInt(0, numerosRuleta.size)]
}

// Función que devuelve la paridad de un número (el 0 y el 00 no tienen paridad)
// Se arma con un when sin argumento: usa la primera condición que sea verdadera
fun paridadDelNumero(numero: String): String {
    return when {
        // Primero se descartan el 0 y el 00, así abajo se puede usar toInt() sin problema
        numero == "00" || numero == "0" -> "sin paridad"
        // Si el resto de dividir por 2 es 0, es par
        numero.toInt() % 2 == 0 -> "par"
        // Los números que quedan son impares
        else -> "impar"
    }
}

// Función que devuelve la docena de un número (el 0 y el 00 no pertenecen a ninguna)
fun docenaDelNumero(numero: String): String {
    return when {
        numero == "00" || numero == "0" -> "ninguna"
        numero.toInt() in 1..12 -> "1d"
        numero.toInt() in 13..24 -> "2d"
        else -> "3d"
    }
}

// Función que compara una apuesta contra el resultado de la ruleta
// Gana si coincide con el número, el color, la paridad o la docena
// Con el 0 y el 00 las apuestas de paridad y docena pierden solas,
// porque "sin paridad" y "ninguna" no son apuestas válidas
// Los parámetros son texto, así el 0 y el 00 nunca se mezclan: "0" == "00" da falso
fun apuestaAcierta(apuesta: String, numero: String, color: String, paridad: String, docena: String): Boolean {
    return apuesta == numero || apuesta == color || apuesta == paridad || apuesta == docena
}
