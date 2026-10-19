package com.bibliogames.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Punto de entrada de la aplicación. La anotación @HiltAndroidApp genera el
 * contenedor de dependencias de Hilt a nivel de aplicación.
 * Recuerda registrarla en el AndroidManifest con android:name=".BiblioGamesApp".
 */
@HiltAndroidApp
class BiblioGamesApp : Application()
