# BiblioGames

BiblioGames es una aplicación Android para llevar un diario personal de videojuegos. Permite descubrir títulos en el catálogo de RAWG, organizar una biblioteca y recordar qué se ha jugado, qué queda pendiente y qué opinión mereció cada juego. Es un proyecto universitario de Ingeniería Informática.

## Funcionalidades principales

- **Catálogo.** Búsqueda por título y fichas con carátula, descripción, géneros, plataformas, fecha de lanzamiento y puntuación de RAWG.
- **Biblioteca personal.** Permite añadir y quitar juegos, clasificarlos como *Pendiente*, *Jugando* o *Jugado*, filtrarlos por estado y guardar una nota de una a cinco estrellas y una reseña.
- **Perfil y cuenta.** Registro e inicio de sesión con correo y contraseña, recuperación de contraseña por correo, edición del perfil, selección de hasta cuatro favoritos y consulta de actividad reciente.

### Cámara de perfil y gráficos de estadísticas

Desde el perfil se puede tomar una foto con la cámara del sistema o elegir una de la galería. La captura usa `TakePicture` y una URI de `FileProvider`. La aplicación guarda el avatar en el almacenamiento privado del dispositivo, separado por usuario.

Estadísticas dibuja con `Canvas` dos gráficos a partir de la biblioteca: el número de juegos por género y la distribución de las notas personales. Al cambiar una entrada en Firestore se actualizan los gráficos, los recuentos por estado, la nota media y los tres juegos mejor valorados.

## Identidad Arctic, navegación y diseño adaptativo

Arctic define dos esquemas propios de Material 3. En modo oscuro combina fondo azul noche (`#111B24`), superficies pizarra (`#20303E`), acentos hielo (`#A5E4F9`) y azul acero (`#6595C4`), y texto claro (`#F0F7FF`). La variante clara usa fondos suaves y acentos más oscuros. Desde Configuración se puede elegir **Claro**, **Oscuro** o **Según el sistema**. La preferencia se guarda en el dispositivo.

La barra inferior comunica Inicio, Biblioteca, Estadísticas y Perfil. Registro, inicio de sesión, detalle y configuración completan los ocho destinos de Navigation Compose. La ficha recibe el identificador del juego mediante la ruta tipada `Detail(gameId)`. Las cuadrículas ajustan sus columnas al ancho disponible y, a partir de 600 dp, la ficha sitúa la carátula y la información en dos columnas.

## Tecnologías y arquitectura

La interfaz está escrita en Kotlin con Jetpack Compose, Material 3 y Navigation Compose. Hilt proporciona las dependencias. Retrofit, OkHttp y Kotlin Serialization conectan con RAWG, y Coil carga las carátulas.

La aplicación sigue **MVVM**. Las pantallas envían acciones al `ViewModel` y observan su `StateFlow` con `collectAsStateWithLifecycle`. Los repositorios consultan las fuentes de datos mediante corrutinas. Por ejemplo, al puntuar un juego, el repositorio guarda la nota en Firestore y el flujo de la biblioteca permite a Estadísticas recalcular su distribución.

```mermaid
flowchart LR
    UI["Pantalla Compose"] -->|Acciones| VM["ViewModel"]
    VM -->|StateFlow| UI
    VM --> R["Repositorios"]
    R --> API["API de RAWG"]
    R --> FB["Firebase Authentication y Firestore"]
    R --> Local["Archivos y preferencias locales"]
```

### Persistencia

Firebase Authentication gestiona la identidad y la sesión. Cloud Firestore guarda el perfil en `users/{uid}` y cada entrada de la biblioteca en `users/{uid}/library/{gameId}`. El identificador de RAWG permite actualizar la nota, la reseña o el estado del mismo juego. Si la cuenta ya existe y falta el documento de perfil, la app puede crearlo al abrir Perfil o Configuración.

### Estructura del proyecto

```text
app/
└── src/
    ├── main/
    │   ├── AndroidManifest.xml
    │   ├── java/com/bibliogames/app/
    │   │   ├── BiblioGamesApp.kt   # Inicialización de Hilt
    │   │   ├── MainActivity.kt     # Entrada de la interfaz
    │   │   ├── data/               # Modelos, API de RAWG y repositorios
    │   │   ├── di/                 # Módulos de Firebase, red y repositorios
    │   │   └── ui/                 # Pantallas, ViewModels, navegación, componentes y tema
    │   └── res/                    # Recursos Android e iconos vectoriales
    ├── test/                       # Pruebas unitarias
    └── androidTest/                # Pruebas instrumentadas
gradle/                             # Wrapper, catálogo de versiones y configuración de la JVM
```

## Instalación y ejecución

Se necesita Git, Android Studio compatible con Android Gradle Plugin **9.4.1**, la plataforma **Android SDK 37** y un dispositivo o emulador con **Android 8.0 (API 26)** o superior. El repositorio incluye el wrapper de Gradle **9.6.0** y configura **JDK 25** para el daemon. La compatibilidad del código Java está fijada en 11. El catálogo y los servicios de Firebase necesitan conexión a Internet.

1. **Clona el repositorio** y abre la carpeta que contiene `settings.gradle.kts` en Android Studio.

   ```sh
   git clone https://github.com/pablopardoo12/BiblioGames.git
   cd BiblioGames
   ```

2. **Configura Firebase.** El repositorio incluye `app/google-services.json`. Para usar tu propio proyecto, registra en Firebase una aplicación Android con el identificador exacto `com.bibliogames.app`, descarga su `google-services.json` y sustituye la copia local en `app/`. El plugin de Google Services ya está configurado. [Guía de configuración de Firebase para Android](https://firebase.google.com/docs/android/setup)

3. **Habilita los servicios de tu proyecto Firebase.** En Authentication, activa el proveedor **Correo electrónico/contraseña**. En Cloud Firestore, crea la base de datos predeterminada y publica reglas que permitan a cada usuario autenticado leer y escribir su propio documento `users/{uid}` y los documentos de su subcolección `library`. En ambas rutas, el UID de la sesión debe coincidir con el de la ruta. [Authentication con contraseña](https://firebase.google.com/docs/auth/android/password-auth) · [Configuración de Cloud Firestore](https://firebase.google.com/docs/firestore/quickstart)

4. **Configura RAWG.** Obtén una clave desde la [página de la API de RAWG](https://rawg.io/apidocs). En el archivo `local.properties` de la **raíz**, conserva la línea `sdk.dir` si ya existe y añade la siguiente propiedad, sustituyendo el valor de ejemplo por tu clave. Git excluye este archivo.

   ```properties
   RAWG_API_KEY=TU_CLAVE_RAWG_DE_EJEMPLO
   ```

5. **Ejecuta la aplicación.** Sincroniza el proyecto con Gradle en Android Studio, selecciona el módulo `app` y el dispositivo, y pulsa **Run**. Para comprobar la configuración, registra una cuenta de prueba, busca un juego y guárdalo. Debe aparecer en Biblioteca y en los recuentos de Estadísticas.

## Equipo

El historial de contribuciones identifica a Alberto Conesa, Irene Yago Soriano, Jose Liria y Juan Aliaga Navarro, además de la cuenta `pablopardoo12`.

## Atribución

Los datos del catálogo, las puntuaciones de RAWG y las carátulas proceden de [RAWG Video Games Database](https://rawg.io/).
