package com.meuapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Paleta sóbria, sem o visual "de IA": fundo neutro quente, texto quase
 * branco e um único acento contido (âmbar), usado só onde precisa chamar
 * atenção — aba selecionada, botão principal, estado. Nada de gradiente
 * roxo/azul, nada de cartão brilhando: o app precisa parecer uma
 * ferramenta profissional acabada, não uma demonstração.
 *
 * v1.5.5: tema claro de verdade, com o mesmo acento âmbar em versão
 * clara. O tema escuro continua sendo o padrão (SettingsStore.darkTheme
 * = true); o toggle fica em Ajustes.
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

private val LightColors = lightColorScheme(
    primary = Color(0xFF9A6B2E),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF6B6B63),
    background = Color(0xFFF5F5F0),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE8E8E0),
    onBackground = Color(0xFF1A1C1A),
    onSurface = Color(0xFF1A1C1A),
    onSurfaceVariant = Color(0xFF4A4A42)
)

@Composable
fun SynapseTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
