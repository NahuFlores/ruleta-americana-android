package com.example.ruletaamericana

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.example.ruletaamericana.databinding.ActivityMainBinding

// PANTALLA 1 – BIENVENIDA
// Es la primera pantalla que se abre: imagen de la ruleta girando, título, botón JUGAR y fichas
// Lo único "lógico" que hace es abrir la pantalla de apuestas cuando se toca JUGAR
class MainActivity : AppCompatActivity() {

    // Variable que relaciona esta parte lógica con el layout activity_main.xml
    // (View Binding: así usamos binding.btnJugar en lugar de findViewById)
    private lateinit var binding: ActivityMainBinding

    // Animación de la ruleta girando (se guarda para poder frenarla)
    private var giroRuleta: ObjectAnimator? = null

    // onCreate se ejecuta una sola vez, cuando la pantalla se crea
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Se "infla" el layout (se convierte el XML en pantalla) y se muestra
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Entrada suave: el título, el subtítulo y el botón aparecen de a uno
        // El segundo número es el retraso en milisegundos, por eso salen en cascada
        aparecer(binding.tvTitulo, 200)
        aparecer(binding.tvSubtitulo, 400)
        aparecer(binding.btnJugar, 600)
        aparecer(binding.imgFichas, 800)

        // Al presionar JUGAR se pasa a la pantalla de apuestas
        // Un Intent es el "pedido" a Android para abrir otra pantalla
        binding.btnJugar.setOnClickListener {
            val intent = Intent(this, ApuestasActivity::class.java)
            startActivity(intent)
        }
    }

    // La ruleta gira mientras la pantalla está a la vista
    // onResume se ejecuta cada vez que la pantalla vuelve a mostrarse
    override fun onResume() {
        super.onResume()
        giroRuleta = ObjectAnimator.ofFloat(binding.imgRuleta, View.ROTATION, 0f, 360f)
        giroRuleta?.duration = 10000 // una vuelta cada 10 segundos
        giroRuleta?.repeatCount = ObjectAnimator.INFINITE
        giroRuleta?.interpolator = LinearInterpolator() // velocidad constante
        giroRuleta?.start()
    }

    // Se frena al salir de la pantalla para no gastar recursos
    // onPause se ejecuta cuando la pantalla deja de verse (por ejemplo, al abrir Apuestas)
    override fun onPause() {
        super.onPause()
        giroRuleta?.cancel()
    }

    // Hace aparecer una vista subiendo un poco y con fundido (fade in)
    // Primero la deja invisible y 40 píxeles más abajo, y después la anima hasta su lugar
    private fun aparecer(vista: View, retraso: Long) {
        vista.alpha = 0f
        vista.translationY = 40f
        vista.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(retraso)
            .setDuration(500)
            .start()
    }
}
