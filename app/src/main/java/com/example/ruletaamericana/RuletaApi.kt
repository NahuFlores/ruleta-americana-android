package com.example.ruletaamericana

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// CONEXIÓN CON LA API (Retrofit)
// 1) RuletaResponse: cómo es la respuesta que devuelve la API.
// 2) RuletaApiService: qué pedido le hacemos (la dirección y los datos que enviamos).
// 3) RetrofitClient: el objeto que arma la conexión y que usan las pantallas.
// En nuestra app solo lo usa ResultActivity, para consultar el color del número ganador.

/**
 * CLASE DE MODELO DE DATOS (DTO - Data Transfer Object)
 *
 * Representa la estructura de la respuesta JSON que devuelve la API REST.
 * La anotación @SerializedName mapea la clave del JSON con la propiedad en Kotlin.
 * Ejemplo de JSON recibido: {"bola": 7, "color": "rojo", "error": null}
 */
data class RuletaResponse(
    @SerializedName("bola") val bola: Int? = null,
    @SerializedName("color") val color: String? = null,
    @SerializedName("error") val error: String? = null
)

/**
 * INTERFAZ DE SERVICIO RETROFIT
 *
 * Define las peticiones HTTP disponibles utilizando anotaciones de Retrofit.
 */
interface RuletaApiService {

    /**
     * Realiza una petición HTTP GET al endpoint "api.php".
     *
     * La anotación @Query agrega parámetros a la URL (ejemplo: api.php?usuario=...&clave=...&bola=7).
     * La palabra clave 'suspend' permite ejecutar la función dentro de una Corrutina de Kotlin
     * en segundo plano, evitando congelar la interfaz de usuario.
     */
    // El usuario y la clave van fijos (valores por defecto), solo hay que pasar la bola (0 al 36)
    @GET("api.php")
    suspend fun getBolaColor(
        @Query("usuario") usuario: String = "usuario1",
        @Query("clave") clave: String = "1234567890",
        @Query("bola") bola: Int
    ): Response<RuletaResponse>
}

/**
 * CLIENTE RETROFIT (PATRÓN SINGLETON)
 *
 * Configura y provee una única instancia del servicio de API para toda la aplicación.
 */
// "object" hace que exista una sola copia en toda la app (singleton)
object RetrofitClient {

    // URL base de la API REST
    private const val BASE_URL = "https://www.menupro.com.ar/"

    /**
     * 'by lazy' inicializa la propiedad solo cuando se accede a ella por primera vez,
     * reutilizando la misma instancia en llamadas posteriores.
     */
    val apiService: RuletaApiService by lazy {
        // Interceptor de OkHttp para imprimir el cuerpo de las peticiones y respuestas en el Logcat
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Cliente OkHttp personalizado con configuración de tiempos de espera
        // Si pasan 10 segundos sin conexión o sin respuesta, falla y la app muestra el error
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()

        // Configuración y creación de Retrofit
        Retrofit.Builder()
            .baseUrl(BASE_URL) // URL base del servidor
            .client(okHttpClient) // Cliente HTTP configurado
            .addConverterFactory(GsonConverterFactory.create()) // Conversor automático de JSON a objetos Kotlin
            .build()
            .create(RuletaApiService::class.java) // Genera la implementación de la interfaz
    }
}
