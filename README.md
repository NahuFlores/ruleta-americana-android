# Ruleta Americana

Juego de **ruleta americana** para Android, hecho en **Kotlin**. El usuario hace **3 apuestas**, la app sortea un número del **00 al 36**, consulta el **color** a una **API REST** y muestra para cada apuesta si fue **ACIERTO** o **NO ACIERTO**.

<p align="center">
  <img src="docs/screenshots/01-bienvenida.png" alt="Pantalla de bienvenida" width="240">
  <img src="docs/screenshots/02-apuestas.png" alt="Pantalla de apuestas" width="240">
  <img src="docs/screenshots/03-resultados.png" alt="Pantalla de resultados" width="240">
</p>

## Características

- **Tres pantallas:** bienvenida, apuestas y resultados.
- **Ruleta americana completa:** 38 números (`00`, `0` al `36`). El `0` y el `00` son verdes y no tienen paridad ni docena.
- **Tres apuestas por ronda**, cargadas de a una en una misma pantalla que se vuelve a abrir tres veces.
- **Validación de entradas:** no se avanza con una apuesta inválida, el campo vibra y se muestra un mensaje de error. No distingue mayúsculas ni espacios de más (`ROJO`, ` rojo `).
- **Color desde una API REST** con Retrofit y corrutinas, sin congelar la interfaz.
- **Paridad y docena calculadas dentro de la app.**
- **Comparación de cada apuesta** contra el resultado, con mensaje final según los aciertos.
- **Animaciones:** ruleta que gira, entrada en cascada de los elementos, bola con rebote y vibración ante un error.
- **Manejo de errores de red:** si falla la conexión, la app no se cierra y permite volver a jugar.
- **Botones "Volver a jugar" y "Finalizar juego"** (con mensaje de despedida).

## Cómo se juega

1. Tocá **¡JUGAR!**.
2. Cargá **3 apuestas**, una por pantalla. Las apuestas válidas son:

   | Tipo | Valores permitidos |
   |---|---|
   | Número (pleno) | `00`, `0`, `1` … `36` |
   | Color | `rojo`, `negro` |
   | Paridad | `par`, `impar` |
   | Docena | `1d` (1-12), `2d` (13-24), `3d` (25-36) |

3. En la tercera apuesta tocá **¡Girar la ruleta!**.
4. La app muestra el número ganador, su color, su paridad y su docena, y marca cada apuesta como **ACIERTO** o **NO ACIERTO**.
5. Podés **volver a jugar** o **finalizar el juego**.

> Con el `0` y el `00` ganan solo las apuestas a ese número exacto. Las de paridad, docena y color rojo/negro pierden.

## Tecnologías

| Área | Herramienta |
|---|---|
| Lenguaje | Kotlin |
| Interfaz | Vistas XML con **View Binding** y Material 3 |
| Red | **Retrofit 2.11.0** + **Gson 2.11.0** |
| Logs de red | OkHttp Logging Interceptor 4.12.0 |
| Asincronía | **Corrutinas** (`lifecycleScope`) |
| Navegación | `Intent` entre Activities |
| Animaciones | `ObjectAnimator` y `ViewPropertyAnimator` |
| Gráficos | Drawables XML (shapes y vectores) e imágenes WebP |
| Build | Gradle (Kotlin DSL) con Version Catalog |
| Android | `minSdk` 26 · `targetSdk` 37 |

## Estructura del proyecto

```
app/src/main/
├── java/com/example/ruletaamericana/
│   ├── MainActivity.kt        # Pantalla 1: bienvenida
│   ├── ApuestasActivity.kt    # Pantalla 2: pide una apuesta (se abre 3 veces)
│   ├── ResultActivity.kt      # Pantalla 3: consulta la API y muestra resultados
│   ├── Ruleta.kt              # Reglas del juego (validación, sorteo, paridad, docena, aciertos)
│   └── RuletaApi.kt           # Retrofit: modelo, interfaz y cliente
└── res/
    ├── layout/                # activity_main, activity_apuestas, activity_result
    ├── drawable/              # fondos, tarjetas, ruleta vectorial
    ├── drawable-nodpi/        # imágenes WebP (fondo y fichas)
    └── values/                # textos, colores y tema
```

## Cómo funciona

- **`Ruleta.kt`** guarda los números como `String` para poder distinguir el `0` del `00`. Contiene `esApuestaValida`, `sortearNumero`, `paridadDelNumero`, `docenaDelNumero` y `apuestaAcierta`.
- **`ApuestasActivity`** es una sola pantalla que se llama tres veces. Recibe por `Intent` el número de apuesta actual y las apuestas ya cargadas, valida la nueva y, si falta alguna, se vuelve a abrir con el contador sumado. En la tercera sortea el número y pasa a resultados.
- **`ResultActivity`** hace girar la ruleta mientras consulta el color en una corrutina. Como la API solo acepta del 0 al 36, el `00` se consulta como `0` (ambos son verdes). Cuando llega la respuesta, la ruleta frena y aparecen los resultados.

### Respuesta de la API

La app consulta un endpoint `GET` que recibe el número de la bola. La respuesta incluye el color, que es el único dato que usa la app, ya que el número lo sortea ella misma y la paridad y la docena las calcula internamente:

```json
{ "bola": 7, "color": "rojo", "error": null }
```

> Requiere conexión a internet. Si el servicio no responde, la app muestra un mensaje de error y permite volver a jugar.

## ▶️ Cómo ejecutarlo

1. Cloná el repositorio:
   ```bash
   git clone https://github.com/NahuFlores/ruleta-americana-android.git
   ```
2. Abrí la carpeta con **Android Studio** (*File > Open*) y esperá a que termine el *Sync* de Gradle.
3. Elegí un emulador o un celular con depuración USB y tocá **Run ▶**.

**Requisitos:** Android Studio reciente y un dispositivo o emulador con **Android 8.0 (API 26)** o superior.

## Autor

**Nahuel Flores**
GitHub: [@NahuFlores](https://github.com/NahuFlores)
