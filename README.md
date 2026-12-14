# Brick Breaker UNSAAC

Videojuego **Brick Breaker para Android**, desarrollado en **Java** con
renderizado gráfico mediante **OpenGL ES 2.0**. El proyecto forma parte
de la Práctica Calificada 02 del curso **Desarrollo de Software II** de
la Universidad Nacional de San Antonio Abad del Cusco (UNSAAC).

El jugador controla una paleta horizontal para mantener la pelota en
juego, destruir los ladrillos y acumular puntos. La aplicación incorpora
distintos tipos de bloques, efectos visuales, audio, objetos especiales,
generación aleatoria de niveles y una dificultad configurable.

> **Estado del proyecto:** aplicación implementada y ejecutada en un
> dispositivo Android. Las capturas incluidas en este repositorio
> documentan el menú, la partida, el tutorial, la pausa, los Bumpers y
> el fin de partida.

------------------------------------------------------------------------

## Tabla de contenido

-   [Características principales](#características-principales)
-   [Tecnologías utilizadas](#tecnologías-utilizadas)
-   [Arquitectura del proyecto](#arquitectura-del-proyecto)
-   [Requisitos previos](#requisitos-previos)
-   [Instalación y ejecución](#instalación-y-ejecución)
-   [Generación del APK](#generación-del-apk)
-   [Controles del juego](#controles-del-juego)
-   [Ladrillos y puntuación](#ladrillos-y-puntuación)
-   [Power-Ups y Power-Downs](#power-ups-y-power-downs)
-   [Dificultades y generación de
    niveles](#dificultades-y-generación-de-niveles)
-   [Capturas de pantalla](#capturas-de-pantalla)
-   [Pruebas funcionales
    recomendadas](#pruebas-funcionales-recomendadas)
-   [Información académica](#información-académica)
-   [Repositorio](#repositorio)
-   [Licencia](#licencia)

------------------------------------------------------------------------

## Características principales

### Mecánica básica

-   Sala de juego rectangular con paredes laterales y superior.
-   Borde inferior abierto: la pelota que cae por esa zona provoca la
    pérdida de una vida.
-   Paleta controlada horizontalmente mediante gestos táctiles.
-   Lanzamiento de la pelota mediante un toque en la pantalla.
-   Rebote de la pelota contra las paredes, la paleta y los ladrillos.
-   Indicadores durante la partida: puntuación, vidas, nivel y Power-Up
    activo.

### Funcionalidades fáciles

-   **High Score:** guarda la puntuación máxima localmente mediante
    `SharedPreferences`, para conservarla entre ejecuciones.
-   **Tipos de ladrillos:** bloques normales, de granito y explosivos,
    con comportamientos diferenciados.
-   **Audio:** música y efectos de sonido, con opción para activar o
    silenciar el audio.
-   **Tutorial:** pantalla informativa con instrucciones de control,
    tipos de ladrillos y objetos especiales.

### Funcionalidades medias

-   **Bloques móviles:** incorpora bloques que se desplazan durante la
    partida.
-   **Efectos gráficos:** partículas y efectos visuales asociados a
    eventos del juego.
-   **Power-Ups y Power-Downs:** objetos que modifican temporalmente las
    condiciones de juego:
    -   Multiball: permite jugar con tres pelotas.
    -   Paleta expandida: aumenta el ancho de la paleta.
    -   Paleta corta: reduce el ancho de la paleta.
    -   Bola de fuego: permite atravesar ladrillos según la mecánica
        implementada.

### Funcionalidad difícil

-   **Generación aleatoria parametrizada de niveles:** el sistema
    construye distribuciones de ladrillos según la dificultad
    seleccionada: Fácil, Medio o Difícil.

### Mecánica adicional

-   **Bumpers de estilo Pinball:** dos impulsores aparecen
    exclusivamente en el modo Difícil. Al impactar con ellos, la pelota
    recibe un impulso y se agregan 50 puntos por impacto.

> La funcionalidad difícil principal es la generación aleatoria
> parametrizada. Los Bumpers son una mecánica adicional inspirada en
> Pinball; no se afirma que implementen por sí solos toda la modalidad
> Flipper descrita en la guía.

------------------------------------------------------------------------

## Tecnologías utilizadas

  -----------------------------------------------------------------------
  Tecnología / componente             Uso en el proyecto
  ----------------------------------- -----------------------------------
  Java                                Lenguaje de programación de la
                                      aplicación.

  Android SDK                         Plataforma de ejecución y APIs
                                      nativas de Android.

  Android Studio                      Entorno de desarrollo.

  OpenGL ES 2.0                       Renderizado de los elementos
                                      gráficos del juego.

  `GLSurfaceView`                     Superficie Android para renderizado
                                      OpenGL.

  `GLES20`                            Operaciones de dibujo mediante
                                      OpenGL ES 2.0.

  `Matrix`                            Transformaciones y configuración de
                                      la proyección gráfica.

  `MotionEvent`                       Captura de gestos y eventos
                                      táctiles.

  `SharedPreferences`                 Persistencia local de la puntuación
                                      máxima.

  `SoundManager`                      Gestión del audio y sus controles
                                      dentro del juego.

  Gradle                              Configuración y compilación del
                                      proyecto Android.
  -----------------------------------------------------------------------

**Identificador de aplicación:** `com.unsaac.brickbreaker`\
**Motor gráfico:** OpenGL ES 2.0\
**Lenguaje:** Java\
**Orientación de juego:** vertical (`portrait`)

La versión mínima de Android debe verificarse en `app/build.gradle` o
`app/build.gradle.kts`, según el archivo de configuración del proyecto.
El nombre `BrickBreaker-API23.apk` debe utilizarse únicamente si el
valor real de `minSdk` es 23.

------------------------------------------------------------------------

## Arquitectura del proyecto

El código se organiza en cinco paquetes principales, con
responsabilidades diferenciadas:

  -----------------------------------------------------------------------
  Paquete                             Responsabilidad
  ----------------------------------- -----------------------------------
  `core`                              Vista OpenGL, ciclo de renderizado,
                                      shaders y dibujo de figuras.

  `engine`                            Lógica de juego, simulación,
                                      colisiones y generación de niveles.

  `model`                             Entidades y objetos que participan
                                      en la partida.

  `managers`                          Servicios de puntuación y audio.

  `ui`                                Actividades, pantallas y cuadros de
                                      diálogo.
  -----------------------------------------------------------------------

### Estructura de referencia

``` text
BrickBreakerAndroid/
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/unsaac/brickbreaker/
│           │       ├── core/
│           │       │   ├── GameGLSurfaceView.java
│           │       │   ├── GameRenderer.java
│           │       │   ├── ShaderProgram.java
│           │       │   └── ShapeRenderer.java
│           │       ├── engine/
│           │       │   ├── GameEngine.java
│           │       │   └── LevelGenerator.java
│           │       ├── model/
│           │       │   ├── Ball.java
│           │       │   ├── Brick.java
│           │       │   ├── Paddle.java
│           │       │   ├── PowerUp.java
│           │       │   └── Particle.java
│           │       ├── managers/
│           │       │   ├── ScoreManager.java
│           │       │   └── SoundManager.java
│           │       └── ui/
│           │           ├── MainActivity.java
│           │           ├── GameActivity.java
│           │           └── StyledDialog.java
│           ├── res/
│           └── AndroidManifest.xml
├── docs/
│   └── screenshots/
├── gradle/
├── build.gradle
├── settings.gradle
└── README.md
```

> La estructura anterior resume los paquetes y clases documentados para
> el proyecto. Si la distribución física de archivos de tu copia del
> repositorio difiere, conserva la estructura real del código al
> actualizar este árbol.

### Flujo general de ejecución

1.  `MainActivity` presenta el menú principal, la puntuación máxima y la
    selección de dificultad.
2.  Al iniciar una partida, `GameActivity` integra la vista de juego y
    los controles de interfaz.
3.  `GameGLSurfaceView` proporciona la superficie de renderizado y
    recibe los eventos táctiles.
4.  `GameRenderer` coordina el dibujo de la escena OpenGL.
5.  `GameEngine` administra el estado de la partida, las entidades, la
    física y las colisiones.
6.  `LevelGenerator` genera la distribución de ladrillos de acuerdo con
    la dificultad seleccionada.
7.  `ScoreManager` administra la puntuación máxima y `SoundManager`
    gestiona el audio.

------------------------------------------------------------------------

## Requisitos previos

-   Android Studio compatible con la configuración Gradle del proyecto.
-   Android SDK instalado.
-   JDK compatible con la versión de Gradle configurada en el proyecto.
-   Dispositivo Android o emulador con soporte para **OpenGL ES 2.0**.
-   Conexión a Internet durante la primera sincronización de
    dependencias Gradle, si aún no están descargadas.

Antes de compilar, comprueba en el archivo Gradle del módulo `app`:

-   `applicationId`: debe corresponder a `com.unsaac.brickbreaker`.
-   `minSdk`: debe coincidir con la API mínima que se declarará en el
    APK.
-   `targetSdk` y `compileSdk`: deben ser compatibles con el SDK
    instalado.

------------------------------------------------------------------------

## Instalación y ejecución

### 1. Clonar el repositorio

``` bash
git clone https://github.com/GamoLG/pc02-brick-breaker-android.git
```

### 2. Abrir el proyecto

1.  Iniciar Android Studio.
2.  Seleccionar **Open**.
3.  Elegir la carpeta raíz `pc02-brick-breaker-android`.
4.  Esperar a que Android Studio reconozca el proyecto y complete la
    sincronización de Gradle.

### 3. Configurar el dispositivo

-   Conectar un teléfono Android con la depuración USB habilitada, o
    iniciar un emulador.
-   Verificar que el dispositivo sea compatible con OpenGL ES 2.0.
-   Aceptar la instalación de la aplicación si Android lo solicita.

### 4. Ejecutar

Seleccionar la configuración `app` y pulsar **Run** en Android Studio.

La aplicación debe abrir el menú principal, desde el cual se puede
seleccionar la dificultad, consultar el tutorial e iniciar una partida.

------------------------------------------------------------------------

## Generación del APK

Para generar el instalador desde Android Studio:

1.  Abrir el proyecto y esperar la sincronización de Gradle.
2.  Seleccionar **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
3.  Esperar el mensaje de compilación satisfactoria.
4.  Seleccionar **Locate** para abrir la carpeta de salida.

La ruta habitual del APK de depuración es:

``` text
app/build/outputs/apk/debug/app-debug.apk
```

Para la entrega, copiar el archivo generado y asignarle el nombre
correspondiente a la API mínima real. Por ejemplo:

``` text
BrickBreaker-API23.apk
```

**Importante:** el nombre del archivo no cambia la compatibilidad de
Android. La API mínima depende de `minSdk` en la configuración Gradle.
No declarar API 23 si el proyecto está configurado con otro valor.

Para instalar mediante ADB, si está disponible:

``` bash
adb install -r app-debug.apk
```

------------------------------------------------------------------------

## Controles del juego

  -----------------------------------------------------------------------
  Acción                              Control
  ----------------------------------- -----------------------------------
  Lanzar la pelota                    Tocar la pantalla.

  Mover la paleta                     Deslizar el dedo horizontalmente.

  Pausar la partida                   Pulsar el botón de pausa.

  Reanudar                            Seleccionar «Continuar partida».

  Salir de la partida                 Elegir la opción correspondiente en
                                      el menú de pausa.

  Activar / silenciar audio           Pulsar el control de audio.
  -----------------------------------------------------------------------

### Menú de pausa

El cuadro de pausa permite:

-   Continuar la partida.
-   Guardar el récord y salir.
-   Salir sin guardar.

El comportamiento de guardado debe interpretarse según la lógica
implementada en la versión del código entregada.

------------------------------------------------------------------------

## Ladrillos y puntuación

  ------------------------------------------------------------------------
  Tipo de ladrillo Identificación   Resistencia /               Puntuación
                   visual en el     comportamiento             documentada
                   tutorial                          
  ---------------- ---------------- ---------------- ---------------------
  Normal           Celeste / azul   Se destruye con             100 puntos
                                    un golpe.        

  Granito          Gris             Requiere dos                200 puntos
                                    golpes.          

  Explosivo        Rojo             Detona y            Según la lógica de
                                    destruye bloques            puntuación
                                    cercanos.                 implementada
  ------------------------------------------------------------------------

La puntuación obtenida se muestra durante la partida. La puntuación
máxima se conserva localmente para futuras ejecuciones de la aplicación.

------------------------------------------------------------------------

## Power-Ups y Power-Downs

Los objetos especiales modifican temporalmente la dinámica de juego:

  -----------------------------------------------------------------------
  Objeto                              Efecto
  ----------------------------------- -----------------------------------
  Multiball                           Genera tres pelotas simultáneas.

  Paleta expandida                    Aumenta el ancho de la paleta y
                                      facilita interceptar la pelota.

  Paleta corta                        Reduce el ancho de la paleta y
                                      aumenta la dificultad de control.

  Bola de fuego                       Permite atravesar ladrillos según
                                      la mecánica implementada.
  -----------------------------------------------------------------------

Los efectos se activan al obtener la cápsula correspondiente. La
interfaz muestra el Power-Up activo en el HUD.

------------------------------------------------------------------------

## Dificultades y generación de niveles

El menú principal permite seleccionar tres niveles de dificultad:

-   **Fácil:** generación de una distribución de ladrillos
    correspondiente al nivel de dificultad bajo.
-   **Medio:** generación de una distribución con parámetros
    intermedios.
-   **Difícil:** generación de una distribución de mayor dificultad e
    incorporación de los Bumpers de estilo Pinball.

La generación aleatoria parametrizada constituye la funcionalidad
difícil principal del proyecto. Los Bumpers aparecen exclusivamente en
el modo Difícil, impulsan la pelota y otorgan 50 puntos por impacto.

------------------------------------------------------------------------

## Capturas de pantalla

Las siguientes imágenes corresponden a capturas reales compartidas
durante las pruebas del videojuego.

### Aplicación instalada y menú principal

![Aplicación instalada en
Android](docs/screenshots/aplicacion-instalada.webp)

![Menú principal y selección de
dificultad](docs/screenshots/menu-principal.webp)

### Partida en ejecución

![Partida inicial](docs/screenshots/partida-inicial.webp)

![Partida en ejecución](docs/screenshots/partida-en-ejecucion.webp)

### Pausa y tutorial

![Menú de pausa](docs/screenshots/menu-pausa.webp)

![Tutorial y controles](docs/screenshots/tutorial-y-controles.webp)

### Mecánica adicional y fin de partida

![Bumpers de estilo Pinball](docs/screenshots/bumpers-pinball.webp)

![Fin de partida con puntuación de 1300
puntos](docs/screenshots/fin-de-partida-1300-puntos.webp)

![Fin de partida con puntuación de 850
puntos](docs/screenshots/fin-de-partida-850-puntos.webp)

------------------------------------------------------------------------

## Pruebas funcionales recomendadas

La siguiente matriz sirve como lista de verificación antes de publicar
una versión final. Debe marcarse como aprobada únicamente después de
ejecutar cada prueba en el dispositivo o emulador.

  -----------------------------------------------------------------------
  Prueba                  Procedimiento           Resultado esperado
  ----------------------- ----------------------- -----------------------
  Inicio de aplicación    Abrir Brick Breaker.    Se muestra el menú
                                                  principal.

  Selección de dificultad Elegir Fácil, Medio y   Se inicia la partida
                          Difícil.                con la dificultad
                                                  seleccionada.

  Control táctil          Arrastrar el dedo       La paleta se desplaza
                          horizontalmente.        horizontalmente.

  Lanzamiento             Tocar la pantalla.      La pelota comienza a
                                                  moverse.

  Colisión con ladrillos  Impactar distintos      Se aplica el
                          bloques.                comportamiento
                                                  correspondiente al tipo
                                                  de ladrillo.

  Ladrillo de granito     Golpearlo dos veces.    Se destruye después de
                                                  los impactos
                                                  requeridos.

  Ladrillo explosivo      Impactar un bloque      Se produce la
                          explosivo.              detonación de bloques
                                                  cercanos.

  Power-Ups               Recoger las cápsulas    Se activa el efecto
                          disponibles.            correspondiente.

  Audio                   Activar y silenciar el  El sonido responde al
                          control de audio.       control.

  Pausa                   Pulsar el botón de      Se detiene la partida y
                          pausa.                  aparece el diálogo.

  High Score              Superar el récord y     La puntuación máxima
                          reiniciar la            permanece guardada.
                          aplicación.             

  Generador de niveles    Iniciar partidas con    Se generan
                          distintas dificultades. configuraciones acordes
                                                  con los parámetros de
                                                  dificultad.

  Bumpers                 Iniciar una partida     Aparecen los impulsores
                          Difícil.                y aplican el efecto de
                                                  impacto.

  Fin de partida          Perder todas las vidas. Se muestra la
                                                  puntuación final y la
                                                  opción de volver al
                                                  menú.
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## Información académica

  -----------------------------------------------------------------------
  Campo                               Información
  ----------------------------------- -----------------------------------
  Universidad                         Universidad Nacional de San Antonio
                                      Abad del Cusco (UNSAAC)

  Facultad                            Facultad de Ingeniería Eléctrica,
                                      Electrónica, Informática y Mecánica

  Escuela profesional                 Ingeniería Informática y de
                                      Sistemas

  Curso                               Desarrollo de Software II

  Docente                             Hans Harley Ccacyahuillca Bejar

  Estudiante                          Jhoel Alex Luicho Quispe

  Código universitario                224871

  Año                                 2026

  Lugar                               Cusco, Perú
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## Repositorio

Código fuente del proyecto:

**https://github.com/GamoLG/pc02-brick-breaker-android**

Rama de trabajo documentada: `main`.

Para obtener la versión más reciente:

``` bash
git pull origin main
```

------------------------------------------------------------------------

## Entregables de la práctica

La entrega académica debe organizarse en una carpeta comprimida que
contenga:

``` text
Entrega_BrickBreaker_Jhoel_Alex_Luicho_Quispe/
├── BrickBreakerAndroid/
│   └── Código fuente importable del proyecto
├── BrickBreaker-API23.apk
├── Informe_Tecnico_Brick_Breaker.pdf
└── README.md
```

El nombre del APK debe coincidir con la API mínima real configurada en
el proyecto. El archivo APK debe incorporarse después de compilarlo y
comprobar su instalación.

------------------------------------------------------------------------

## Licencia

Este proyecto fue desarrollado con fines académicos. No se ha
especificado una licencia de distribución o reutilización del código.
Para reutilizar o redistribuir el proyecto, se debe solicitar
autorización al autor o incorporar una licencia explícita.

------------------------------------------------------------------------

**Brick Breaker UNSAAC --- Desarrollo de Software II --- 2026**
