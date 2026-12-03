package com.discovertunisia.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.discovertunisia.app.data.Categories

private val LightColors = lightColorScheme(
    primary = Color(0xFFB71C1C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = Color(0xFF410002),
    secondary = Color(0xFF00695C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB2DFDB),
    onSecondaryContainer = Color(0xFF00201C),
    tertiary = Color(0xFF8D6E3F),
    background = Color(0xFFFFFBF5),
    surface = Color(0xFFFFFBF5),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB4AB),
    onPrimary = Color(0xFF690005),
    primaryContainer = Color(0xFF93000A),
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = Color(0xFF80CBC4),
    onSecondary = Color(0xFF00352E),
    secondaryContainer = Color(0xFF004D43),
    onSecondaryContainer = Color(0xFFB2DFDB),
    tertiary = Color(0xFFE0C28F),
)

@Composable
fun DiscoverTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}

/** Couleur de repère par catégorie (visuel de remplacement et pastilles). */
fun categoryColor(category: String): Color = when (category) {
    Categories.CULTURE -> Color(0xFF6A4C93)
    Categories.NATURE -> Color(0xFF2E7D32)
    Categories.PLAGE -> Color(0xFF0277BD)
    Categories.PATRIMOINE -> Color(0xFFA1522B)
    Categories.DESERT -> Color(0xFFC08A2E)
    else -> Color(0xFF546E7A)
}
