package com.joghdstudio.raznegar.pquvwy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

object ThemeManager {
    var currentTheme by mutableStateOf(AppTheme.CYBER)
    var isVaultObsidianUnlocked by mutableStateOf(false)

    val currentThemeColors: ThemeColors
        get() = when (currentTheme) {
            AppTheme.CYBER -> CyberColors
            AppTheme.SIMPLE_DARK -> SimpleDarkColors
            AppTheme.LIGHT_MODE -> LightModeColors
            AppTheme.PINKY -> PinkyColors
            AppTheme.GALAXY -> GalaxyColors
            AppTheme.EMERALD -> EmeraldColors
            AppTheme.VAULT_OBSIDIAN -> VaultObsidianColors
        }
}

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    val colors = ThemeManager.currentThemeColors
    val colorScheme = if (ThemeManager.currentTheme == AppTheme.LIGHT_MODE) {
        lightColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            secondary = colors.secondary,
            onSecondary = colors.onSecondary,
            tertiary = colors.tertiary,
            background = colors.background,
            onBackground = colors.onBackground,
            surface = colors.surface,
            onSurface = colors.onSurface,
            surfaceVariant = colors.surfaceVariant,
            error = colors.error
        )
    } else {
        darkColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            secondary = colors.secondary,
            onSecondary = colors.onSecondary,
            tertiary = colors.tertiary,
            background = colors.background,
            onBackground = colors.onBackground,
            surface = colors.surface,
            onSurface = colors.onSurface,
            surfaceVariant = colors.surfaceVariant,
            error = colors.error
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun getThemeIcon(
    filled: androidx.compose.ui.graphics.vector.ImageVector,
    outlined: androidx.compose.ui.graphics.vector.ImageVector
): androidx.compose.ui.graphics.vector.ImageVector {
    return if (ThemeManager.currentTheme == AppTheme.VAULT_OBSIDIAN) outlined else filled
}

