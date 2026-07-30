package com.joghdstudio.raznegar.pquvwy.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppTheme(val labelEn: String, val labelFa: String) {
    CYBER("Cyber", "سایبر"),
    SIMPLE_DARK("Dark", "تاریک"),
    LIGHT_MODE("Light", "روشن"),
    PINKY("Pinky", "صورتی"),
    GALAXY("Galaxy", "کهکشان"),
    EMERALD("Emerald", "زمرد"),
    VAULT_OBSIDIAN("Obsidian", "آبسیدین")
}

data class ThemeColors(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val error: Color,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onBackground: Color,
    val onSurface: Color,
    val onPrimary: Color,
    val onSecondary: Color,
    val borderCyan: Color,
    val borderPurple: Color,
    val glassmorphismBorder: Color,
    val shieldGlow: Color
)

// 1. CYBER THEME (ORIGINAL ACCIDENTS)
val CyberColors = ThemeColors(
    primary = Color(0xFF00E5FF),
    secondary = Color(0xFF7C4DFF),
    tertiary = Color(0xFF00FFA2),
    error = Color(0xFFFF5252),
    background = Color(0xFF0B0F1A),
    surface = Color(0xFF121A2A),
    surfaceVariant = Color(0xFF1E2A3F),
    onBackground = Color(0xFFF0F4FC),
    onSurface = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF00151A),
    onSecondary = Color(0xFFFFFFFF),
    borderCyan = Color(0x3300E5FF),
    borderPurple = Color(0x337C4DFF),
    glassmorphismBorder = Color(0x1FFFFFFF),
    shieldGlow = Color(0x1400E5FF)
)

// 2. SIMPLE DARK THEME (SLEEK & SOLID)
val SimpleDarkColors = ThemeColors(
    primary = Color(0xFF90CAF9),
    secondary = Color(0xFFCE93D8),
    tertiary = Color(0xFFA5D6A7),
    error = Color(0xFFEF9A9A),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    surfaceVariant = Color(0xFF2D2D2D),
    onBackground = Color(0xFFE0E0E0),
    onSurface = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF0D47A1),
    onSecondary = Color(0xFF4A148C),
    borderCyan = Color(0x2290CAF9),
    borderPurple = Color(0x22CE93D8),
    glassmorphismBorder = Color(0x11FFFFFF),
    shieldGlow = Color(0x1090CAF9)
)

// 3. LIGHT MODE THEME (BRIGHT & CRISP)
val LightModeColors = ThemeColors(
    primary = Color(0xFF1976D2),
    secondary = Color(0xFF9C27B0),
    tertiary = Color(0xFF2E7D32),
    error = Color(0xFFD32F2F),
    background = Color(0xFFF5F7FA),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE0E6ED),
    onBackground = Color(0xFF1A1C1E),
    onSurface = Color(0xFF1A1C1E),
    onPrimary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFFFFFFFF),
    borderCyan = Color(0x221976D2),
    borderPurple = Color(0x229C27B0),
    glassmorphismBorder = Color(0x1E000000),
    shieldGlow = Color(0x101976D2)
)

// 4. PINKY THEME (VIBRANT ROSE & ADRENALINE)
val PinkyColors = ThemeColors(
    primary = Color(0xFFFF4081),
    secondary = Color(0xFFE040FB),
    tertiary = Color(0xFF00E676),
    error = Color(0xFFFF1744),
    background = Color(0xFF1A0B16),
    surface = Color(0xFF2A1224),
    surfaceVariant = Color(0xFF3F1D36),
    onBackground = Color(0xFFFFF0F5),
    onSurface = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF1A000A),
    onSecondary = Color(0xFFFFFFFF),
    borderCyan = Color(0x33FF4081),
    borderPurple = Color(0x33E040FB),
    glassmorphismBorder = Color(0x24FF4081),
    shieldGlow = Color(0x14FF4081)
)

// 5. GALAXY THEME (COSMIC NEBULA & STARLIGHT)
val GalaxyColors = ThemeColors(
    primary = Color(0xFF00E5FF),
    secondary = Color(0xFFD500F9),
    tertiary = Color(0xFFFFD700),
    error = Color(0xFFFF1744),
    background = Color(0xFF060814),
    surface = Color(0xFF0E1126),
    surfaceVariant = Color(0xFF191D3A),
    onBackground = Color(0xFFE2E7FF),
    onSurface = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF020914),
    onSecondary = Color(0xFFFFFFFF),
    borderCyan = Color(0x3300E5FF),
    borderPurple = Color(0x33D500F9),
    glassmorphismBorder = Color(0x2280D8FF),
    shieldGlow = Color(0x1800E5FF)
)

// 6. EMERALD THEME (LUSH EMERALD & MINT JADE)
val EmeraldColors = ThemeColors(
    primary = Color(0xFF00E676),
    secondary = Color(0xFF00BFA5),
    tertiary = Color(0xFF69F0AE),
    error = Color(0xFFFF5252),
    background = Color(0xFF051710),
    surface = Color(0xFF0B291D),
    surfaceVariant = Color(0xFF133D2D),
    onBackground = Color(0xFFE0F2F1),
    onSurface = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF002715),
    onSecondary = Color(0xFFFFFFFF),
    borderCyan = Color(0x3300E676),
    borderPurple = Color(0x3300BFA5),
    glassmorphismBorder = Color(0x2269F0AE),
    shieldGlow = Color(0x1800E676)
)

// 7. VAULT OBSIDIAN THEME (HIDDEN RED/BLACK WIREFRAME)
val VaultObsidianColors = ThemeColors(
    primary = Color(0xFFFF0D0D),
    secondary = Color(0xFF8B0000),
    tertiary = Color(0xFF333333),
    error = Color(0xFFFF0055),
    background = Color(0xFF000000),
    surface = Color(0xFF0A0A0A),
    surfaceVariant = Color(0xFF121212),
    onBackground = Color(0xFFF5E1E1),
    onSurface = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    onSecondary = Color(0xFFFFFFFF),
    borderCyan = Color(0x33FF0D0D),
    borderPurple = Color(0x338B0000),
    glassmorphismBorder = Color(0x20FF0D0D),
    shieldGlow = Color(0x14FF0D0D)
)

// DYNAMIC GLOBAL PROPERTY GETTERS
val CyberBackground: Color
    get() = ThemeManager.currentThemeColors.background

val CyberSurface: Color
    get() = ThemeManager.currentThemeColors.surface

val CyberSurfaceVariant: Color
    get() = ThemeManager.currentThemeColors.surfaceVariant

val CyberPrimary: Color
    get() = ThemeManager.currentThemeColors.primary

val CyberSecondary: Color
    get() = ThemeManager.currentThemeColors.secondary

val CyberTertiary: Color
    get() = ThemeManager.currentThemeColors.tertiary

val CyberError: Color
    get() = ThemeManager.currentThemeColors.error

val CyberOnBackground: Color
    get() = ThemeManager.currentThemeColors.onBackground

val CyberOnSurface: Color
    get() = ThemeManager.currentThemeColors.onSurface

val CyberOnPrimary: Color
    get() = ThemeManager.currentThemeColors.onPrimary

val CyberOnSecondary: Color
    get() = ThemeManager.currentThemeColors.onSecondary

val BorderCyan: Color
    get() = ThemeManager.currentThemeColors.borderCyan

val BorderPurple: Color
    get() = ThemeManager.currentThemeColors.borderPurple

val GlassmorphismBorder: Color
    get() = ThemeManager.currentThemeColors.glassmorphismBorder

val ShieldGlow: Color
    get() = ThemeManager.currentThemeColors.shieldGlow
