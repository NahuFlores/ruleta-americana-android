package com.example.ruletaamericana

import android.animation.ObjectAnimator
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.ruletaamericana.databinding.ActivityResultBinding
import kotlinx.coroutines.launch

// PANTALLA 3 – RESULTADOS
// Recibe el número ganador y las 3 apuestas, consulta el color a la API
// y compara cada apuesta contra el resultado.
// Orden de lo que pasa: la ruleta gira mientras se consulta la API, frena, y recién ahí
// aparecen el número, el color, la paridad, la docena, cada apuesta y el mensaje final
class ResultActivity : AppCompatActivity() {

    // Claves para recuperar los datos que llegan en el Intent
    // Tienen que ser las mismas que usa ApuestasActivity al enviarlos
    companion object {
        const val EXTRA_NUMERO = "extra_numero"
        const val EXTRA_APUESTA_1 = "extra_apuesta_1"
        const val EXTRA_APUESTA_2 = "extra_apuesta_2"
        const val EXTRA_APUESTA_3 = "extra_apuesta_3"
    }

    private lateinit var binding: ActivityResultBinding

    // Número ganador como texto (para no confundir 0 con 00)
    private var numeroGanador = "0"

    // Las 3 apuestas que hizo el usuario
    private val apuestas = mutableListOf<String>()

    // Animación de la ruleta girando mientras se consulta la API
    private var giroCarga: ObjectAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Se recuperan los datos enviados desde ApuestasActivity
        // El "?:" pone un valor por defecto por si no llegara el dato
        numeroGanador = intent.getStringExtra(EXTRA_NUMERO) ?: "0"
        apuestas.add(intent.getStringExtra(EXTRA_APUESTA_1) ?: "")
        apuestas.add(intent.getStringExtra(EXTRA_APUESTA_2) ?: "")
        apuestas.add(intent.getStringExtra(EXTRA_APUESTA_3) ?: "")

        // La bola con el número queda oculta hasta que la ruleta frena
        // INVISIBLE oculta la vista pero deja su lugar, así la pantalla no salta al aparecer
        binding.tvBola.text = numeroGanador
        binding.tvBola.visibility = View.INVISIBLE
        binding.btnVolverAJugar.visibility = View.INVISIBLE
        binding.btnFinalizar.visibility = View.INVISIBLE

        // Volver a jugar: se cierra esta pantalla y se regresa a la bienvenida
        // Funciona porque las pantallas anteriores ya se cerraron con finish()
        binding.btnVolverAJugar.setOnClickListener {
            finish()
        }
        // Finalizar juego: muestra la despedida y cierra la app
        binding.btnFinalizar.setOnClickListener {
            finalizarJuego()
        }

        consultarApi()
    }
    // onDestroy se ejecuta cuando la pantalla se cierra, se frena la animación
    override fun onDestroy() {
        super.onDestroy()
        giroCarga?.cancel()
    }

    // Consulta el color del número ganador a la API (en segundo plano, con corrutina)
    // El color viene SOLO de la API
    private fun consultarApi() {
        binding.layoutCarga.visibility = View.VISIBLE
        binding.layoutResultado.visibility = View.GONE
        binding.layoutError.visibility = View.GONE

        // La ruleta gira rápido mientras se espera la respuesta
        girarRuleta()

        // La API solo acepta del 0 al 36: el 00 también es verde, igual que el 0
        val bolaParaApi = if (numeroGanador == "00") 0 else numeroGanador.toInt()

        // lifecycleScope.launch abre una corrutina, ya que el pedido a internet se hace en segundo plano
        // y la pantalla no se congela. Si se cierra la pantalla, el pedido se cancela solo
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getBolaColor(bola = bolaParaApi)
                binding.layoutCarga.visibility = View.GONE

                // isSuccessful es true cuando el servidor responde bien (código 200)
                if (response.isSuccessful) {
                    // Se lee el color de la respuesta; si no vino, queda "desconocido"
                    val colorApi = response.body()?.color ?: "desconocido"
                    // Se frena la ruleta y, al terminar, se muestran los resultados
                    frenarRuleta { mostrarResultados(colorApi) }
                } else {
                    frenarRuleta { mostrarError("Error HTTP ${response.code()}") }
                }
            } catch (e: Exception) {
                // Sin internet, servidor caído, etc.
                binding.layoutCarga.visibility = View.GONE
                frenarRuleta {
                    mostrarError("Error de conexión: ${e.localizedMessage ?: e.message}")
                }
            }
        }
    }

    // La ruleta da vueltas rápido (una por segundo) hasta que llega la respuesta
    private fun girarRuleta() {
        giroCarga = ObjectAnimator.ofFloat(binding.imgResultado, View.ROTATION, 0f, 360f)
        giroCarga?.duration = 1000
        giroCarga?.repeatCount = ObjectAnimator.INFINITE
        giroCarga?.interpolator = LinearInterpolator()
        giroCarga?.start()
    }

    // Frena la ruleta poco a poco y, cuando termina, ejecuta lo que se le pase
    // "alTerminar" es una función que se recibe como parámetro: se ejecuta al final del frenado
    private fun frenarRuleta(alTerminar: () -> Unit) {
        giroCarga?.cancel()
        // Da una vuelta y media más, perdiendo velocidad (DecelerateInterpolator)
        binding.imgResultado.animate()
            .rotationBy(540f)
            .setDuration(1500)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction { alTerminar() }
            .start()
    }

    // La bola con el número aparece creciendo con un pequeño rebote
    private fun mostrarBola() {
        binding.tvBola.scaleX = 0f
        binding.tvBola.scaleY = 0f
        binding.tvBola.visibility = View.VISIBLE
        binding.tvBola.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(600)
            .setInterpolator(OvershootInterpolator())
            .start()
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

    // Muestra color, paridad, docena y compara cada apuesta
    private fun mostrarResultados(colorApi: String) {
        // El color viene de la API, la paridad y la docena se calculan con las funciones de Ruleta.kt
        val color = colorApi.lowercase()
        val paridad = paridadDelNumero(numeroGanador)
        val docena = docenaDelNumero(numeroGanador)

        // El fondo de la bola toma el color que devolvió la API (mantiene el borde dorado)
        val colorFondo = when (color) {
            "rojo" -> Color.parseColor("#C62828")
            "negro" -> Color.parseColor("#1B1B1B")
            "verde" -> Color.parseColor("#2E7D32")
            else -> Color.GRAY
        }
        // mutate() hace una copia del fondo para cambiarle el color sin afectar a otras vistas
        val fondoBola = binding.tvBola.background.mutate() as GradientDrawable
        fondoBola.setColor(colorFondo)
        mostrarBola()

        binding.tvColor.text = "Color: ${color.uppercase()}"
        binding.tvParidad.text = "Paridad: $paridad"
        binding.tvDocena.text = "Docena: ${docena.uppercase()}"

        // Comparación de cada apuesta contra el resultado
        // Se guardan los 3 textos en una lista para recorrerlos con un for, sin repetir código
        val textosApuestas = mutableListOf(binding.tvApuesta1, binding.tvApuesta2, binding.tvApuesta3)
        var aciertos = 0

        for (i in 0..2) {
            val apuesta = apuestas[i]

            // Se compara con la función de Ruleta.kt y se escribe ACIERTO o NO ACIERTO
            if (apuestaAcierta(apuesta, numeroGanador, color, paridad, docena)) {
                textosApuestas[i].text = "Apuesta ${i + 1}: ${apuesta.uppercase()} → ACIERTO"
                aciertos++
            } else {
                textosApuestas[i].text = "Apuesta ${i + 1}: ${apuesta.uppercase()} → NO ACIERTO"
            }
        }
        // Mensaje final según la cantidad de aciertos
        if (aciertos == 0) {
            binding.tvMensajeFinal.text = "No acertaste ninguna apuesta. ¡Gracias por participar!"
        } else {
            binding.tvMensajeFinal.text = "¡Felicitaciones! Acertaste $aciertos de 3 apuestas"
        }

        binding.layoutResultado.visibility = View.VISIBLE

        // Los resultados aparecen en cascada, uno detrás del otro
        aparecer(binding.tvColor, 300)
        aparecer(binding.tvParidad, 450)
        aparecer(binding.tvDocena, 600)
        aparecer(binding.tvApuesta1, 800)
        aparecer(binding.tvApuesta2, 1000)
        aparecer(binding.tvApuesta3, 1200)
        aparecer(binding.tvMensajeFinal, 1500)
        binding.btnVolverAJugar.visibility = View.VISIBLE
        aparecer(binding.btnVolverAJugar, 1800)
        binding.btnFinalizar.visibility = View.VISIBLE
        aparecer(binding.btnFinalizar, 2000)
    }

    // Muestra el mensaje de error en pantalla (el número igual se ve)
    // También se muestra el botón, para poder volver a jugar aunque haya fallado la API
    private fun mostrarError(mensaje: String) {
        mostrarBola()
        binding.tvError.text = mensaje
        binding.layoutError.visibility = View.VISIBLE
        binding.btnVolverAJugar.visibility = View.VISIBLE
        aparecer(binding.btnVolverAJugar, 400)
        binding.btnFinalizar.visibility = View.VISIBLE
        aparecer(binding.btnFinalizar, 600)
    }

    // Función que termina el juego: muestra un mensaje de despedida y cierra la app.
    private fun finalizarJuego() {
        binding.layoutResultado.visibility = View.GONE
        binding.layoutError.visibility = View.GONE
        binding.tvLabelNumero.visibility = View.GONE
        binding.tvBola.visibility = View.GONE
        binding.btnVolverAJugar.visibility = View.GONE
        binding.btnFinalizar.visibility = View.GONE

        binding.tvDespedida.text = "¡Gracias por jugar!\nHasta la próxima"
        binding.tvDespedida.visibility = View.VISIBLE
        aparecer(binding.tvDespedida, 0)

        // A los 2,5 segundos se cierra la app (finishAffinity cierra todas las pantallas abiertas)
        binding.root.postDelayed({ finishAffinity() }, 2500)
    }
}
