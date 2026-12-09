package com.meuapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Paleta sóbria, sem o visual "de IA": fundo neutro quente, texto quase
 * branco e um único acento contido (âmbar), usado só onde precisa chamar
 * atenção — aba selecionada, botão principal, estado. Nada de gradiente
 * roxo/azul, nada de cartão brilhando: o app precisa parecer uma
 * ferramenta profissional acabada, não uma demonstração.
 */
private val DarkColors = darkColorScheme(
    primary = Color(0xFFD9A05B),
    onPrimary = Color(0xFF221503),
    secondary = Color(0xFF8F8F84),
    background = Color(0xFF101210),
    surface = Color(0xFF1A1C1A),
    surfaceVariant = Color(0xFF242824),
    onBackground = Color(0xFFEDEDE8),
    onSurface = Color(0xFFEDEDE8),
    onSurfaceVariant = Color(0xFF9C9C92)
)

@Composable
fun SynapseTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
