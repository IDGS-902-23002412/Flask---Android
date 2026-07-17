package com.danna.reservasrestaurante.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaColores = lightColorScheme(
    primary = Primario,
    onPrimary = Superficie,
    secondary = Acento,
    onSecondary = TextoPrincipal,
    background = Fondo,
    onBackground = TextoPrincipal,
    surface = Superficie,
    onSurface = TextoPrincipal,
    error = ColorError,
    onError = Superficie,
    outline = Divisor
)

@Composable
fun ReservasRestauranteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaColores,
        typography = Tipografia,
        content = content
    )
}