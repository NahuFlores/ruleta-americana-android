package com.example.ruletaamericana

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.ruletaamericana.databinding.ActivityApuestasBinding

// PANTALLA 2 – APUESTAS
// Esta misma pantalla se llama 3 veces: cada llamada pide UNA apuesta y, si es válida,
// se vuelve a llamar con el contador sumado y las apuestas ya cargadas.
// Es una sola clase y un solo layout para las 3 apuestas, así no se repite código
class ApuestasActivity : AppCompatActivity() {

    // Claves para pasar los datos de una llamada a la siguiente
    // Son los "nombres" con los que se guardan los datos dentro del Intent.
    companion object {
        const val EXTRA_APUESTA_ACTUAL = "extra_apuesta_actual"
        const val EXTRA_APUESTAS = "extra_apuestas"
    }

    private lateinit var binding: ActivityApuestasBinding

    // Cuántas apuestas pide el juego en total
    private val cantidadApuestas = 3

    // Número de apuesta en la que estamos (1, 2 o 3)
    private var apuestaActual = 1

    // Apuestas ya cargadas y validadas
    private val apuestas = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityApuestasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // La primera vez no llega nada: se empieza en la apuesta 1 con la lista vacía
        // Si la pantalla fue llamada por la anterior, el segundo valor de getIntExtra (1) no se usa
        // y se toma el número que mandó la apuesta anterior. Lo mismo con la lista de apuestas
        apuestaActual = intent.getIntExtra(EXTRA_APUESTA_ACTUAL, 1)
        apuestas.addAll(intent.getStringArrayListExtra(EXTRA_APUESTAS) ?: arrayListOf())

        // Título ("Apuesta 1 de 3") y texto del botón en la última apuesta
        binding.tvNumeroApuesta.text = "Apuesta $apuestaActual de $cantidadApuestas"

        if (apuestaActual == cantidadApuestas) {
            binding.btnSiguiente.text = "¡Girar la ruleta!"
        }

        // Entrada suave de la tarjeta de ayuda, del campo de texto y del botón
        aparecer(binding.tvAyuda, 100)
        aparecer(binding.etApuesta, 250)
        aparecer(binding.btnSiguiente, 400)

        binding.btnSiguiente.setOnClickListener {
            // Se toma lo escrito, sin espacios de los costados y en minúscula
            val texto = binding.etApuesta.text.toString().trim().lowercase()

            // Se valida con la función de Ruleta.kt
            if (esApuestaValida(texto)) {
                apuestas.add(texto)
                // Si todavía faltan apuestas se pide la siguiente, si no se va a los resultados
                if (apuestaActual < cantidadApuestas) {
                    irASiguienteApuesta()
                } else {
                    irAResultados()
                }
            } else {
                // Apuesta vacía o inválida: no se avanza y se vuelve a pedir la misma
                binding.tvError.visibility = View.VISIBLE
                vibrarCampo()
            }
        }
    }

    // Hace aparecer una vista subiendo un poco y con fundido (fade in)
    private fun aparecer(vista: View, retraso: Long) {
        vista.alpha = 0f
        vista.translationY = 40f
        vista.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(retraso)
            .setDuration(450)
            .start()
    }

    // Sacudida del campo de texto cuando la apuesta es inválida
    // Mueve el campo a la derecha y a la izquierda, cada vez con menos fuerza, hasta que vuelve a su lugar
    private fun vibrarCampo() {
        ObjectAnimator.ofFloat(binding.etApuesta, View.TRANSLATION_X, 0f, 25f, -25f, 15f, -15f, 0f)
            .setDuration(400)
            .start()
    }

    // Vuelve a llamar a esta misma pantalla para pedir la apuesta siguiente
    // Le manda el número que sigue y las apuestas que ya se cargaron, porque una pantalla
    // nueva arranca vacía y no puede leer las variables de la anterior
    private fun irASiguienteApuesta() {
        val intent = Intent(this, ApuestasActivity::class.java)
        intent.putExtra(EXTRA_APUESTA_ACTUAL, apuestaActual + 1)
        intent.putStringArrayListExtra(EXTRA_APUESTAS, ArrayList(apuestas))
        startActivity(intent)

        // Se cierra esta llamada para no acumular pantallas
        finish()
    }

    // Sortea el número y pasa los datos a la pantalla de resultados
    // El número ganador se sortea acá y viaja junto con las 3 apuestas en el Intent
    private fun irAResultados() {
        val numeroGanador = sortearNumero()

        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra(ResultActivity.EXTRA_NUMERO, numeroGanador)
        intent.putExtra(ResultActivity.EXTRA_APUESTA_1, apuestas[0])
        intent.putExtra(ResultActivity.EXTRA_APUESTA_2, apuestas[1])
        intent.putExtra(ResultActivity.EXTRA_APUESTA_3, apuestas[2])
        startActivity(intent)

        // Se cierra esta pantalla para que "Volver a jugar" regrese directo a la bienvenida
        finish()
    }
}