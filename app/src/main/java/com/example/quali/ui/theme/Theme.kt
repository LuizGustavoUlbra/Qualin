package com.example.quali.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VerdeQualiNoite,
    onPrimary = VerdeQualiEscuro,
    primaryContainer = Color(0xFF164E40),
    onPrimaryContainer = Color(0xFFC7E8D9),
    secondary = OcreQualiClaro,
    onSecondary = Color(0xFF432F00),
    tertiary = Color(0xFFA9CAD0),
    background = Color(0xFF101714),
    onBackground = Color(0xFFE0E5E1),
    surface = Color(0xFF151D19),
    onSurface = Color(0xFFE0E5E1),
    surfaceVariant = Color(0xFF3F4A44),
    onSurfaceVariant = Color(0xFFC0CAC3),
    outline = Color(0xFF89948D),
    error = ErroQualiNoite,
    onError = Color(0xFF690005),
    errorContainer = FundoErroQualiNoite,
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightColorScheme = lightColorScheme(
    primary = VerdeQuali,
    onPrimary = Color.White,
    primaryContainer = VerdeQualiClaro,
    onPrimaryContainer = VerdeQualiEscuro,
    secondary = OcreQuali,
    onSecondary = Color.White,
    secondaryContainer = OcreQualiClaro,
    onSecondaryContainer = Color(0xFF281900),
    tertiary = Color(0xFF41666C),
    background = FundoQuali,
    onBackground = TextoQuali,
    surface = SuperficieQuali,
    onSurface = TextoQuali,
    surfaceVariant = Color(0xFFE5ECE7),
    onSurfaceVariant = TextoSecundarioQuali,
    outline = Color(0xFF707C74),
    error = ErroQuali,
    onError = Color.White,
    errorContainer = FundoErroQuali,
    onErrorContainer = Color(0xFF410E0B)
)

@Composable
fun QualiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
