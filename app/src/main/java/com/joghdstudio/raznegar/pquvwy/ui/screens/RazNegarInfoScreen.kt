package com.joghdstudio.raznegar.pquvwy.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joghdstudio.raznegar.pquvwy.ui.components.GlassmorphicCard
import com.joghdstudio.raznegar.pquvwy.ui.theme.*
import com.joghdstudio.raznegar.pquvwy.viewmodel.RazNegarViewModel

enum class InfoTab {
    RAZNEGAR,
    GUIDE
}

@Composable
fun RazNegarInfoScreen(
    viewModel: RazNegarViewModel,
    modifier: Modifier = Modifier
) {
    val isEnglish by viewModel.isEnglish.collectAsState()
    val activeTheme = ThemeManager.currentTheme
    val haptic = LocalHapticFeedback.current
    var selectedTab by remember { mutableStateOf(InfoTab.RAZNEGAR) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBackground),
        containerColor = CyberBackground,
        bottomBar = {
            CustomBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    selectedTab = tab
                },
                isEnglish = isEnglish
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CyberBackground)
        ) {
            // Header back row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.navigateTo(RazNegarViewModel.Screen.DASHBOARD)
                    },
                    modifier = Modifier.testTag("info_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = CyberOnBackground
                    )
                }
                Text(
                    text = if (isEnglish) "Back to Vault" else "بازگشت به گاوصندوق",
                    color = CyberOnBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(300)) + slideInVertically { it / 6 }) togetherWith
                            (fadeOut(animationSpec = tween(300)) + slideOutVertically { -it / 6 })
                },
                label = "info_tab_content",
                modifier = Modifier.weight(1f)
            ) { tab ->
                when (tab) {
                    InfoTab.RAZNEGAR -> BrandingView(isEnglish = isEnglish, viewModel = viewModel)
                    InfoTab.GUIDE -> GuideView(isEnglish = isEnglish)
                }
            }
        }
    }
}

@Composable
fun BrandingView(isEnglish: Boolean, viewModel: RazNegarViewModel) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_rotation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Futuristic Logo Placeholder
        Box(
            modifier = Modifier
                .size(180.dp)
                .clip(CircleShape)
                .background(CyberSurface.copy(alpha = 0.5f))
                .border(1.dp, CyberPrimary.copy(alpha = 0.2f), CircleShape)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Rotating Outer Cyber-Grid
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(rotationAngle)
            ) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(CyberPrimary, CyberSecondary, CyberPrimary)
                    ),
                    style = Stroke(width = 2.dp.toPx()),
                    alpha = 0.6f
                )
            }

            // Inner Steady Pulse Ring
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(CyberSurfaceVariant.copy(alpha = 0.8f))
                    .border(2.dp, CyberSecondary.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = "Shield Logo",
                    tint = CyberPrimary,
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Futuristic Font Branding Name
        Text(
            text = "RAZ NEGAR",
            color = CyberPrimary,
            fontWeight = FontWeight.Black,
            fontSize = 32.sp,
            letterSpacing = 6.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Privacy Tagline
        Text(
            text = if (isEnglish) {
                "MILITARY-GRADE HOLOGRAPHIC ENCRYPTION ENGINE\nCOMPACT, SECURE, OFFLINE-ONLY."
            } else {
                "موتور رمزنگاری پیشرفته نظامی آفلاین\nکم‌حجم، نفوذناپذیر، بدون اتصال اینترنتی"
            },
            color = CyberOnBackground.copy(alpha = 0.7f),
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            lineHeight = 20.sp,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Security badges
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BadgeItem(
                icon = Icons.Default.LockOpen,
                label = if (isEnglish) "No Servers" else "بدون سرور"
            )
            BadgeItem(
                icon = Icons.Default.Fingerprint,
                label = if (isEnglish) "Local Keys" else "کلید محلی"
            )
            BadgeItem(
                icon = Icons.Default.AutoMode,
                label = if (isEnglish) "Stealth Shield" else "سپر پوششی"
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // High-end Appearance theme selection module
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = CyberSurface.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassmorphismBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Appearance Access",
                        tint = CyberPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isEnglish) "APPEARANCE CONFIG MODULE" else "ماژول پیکربندی پوسته",
                        color = CyberPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }

                // List of Theme Selection Options
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val availableThemes = AppTheme.values().filter { theme ->
                        theme != AppTheme.VAULT_OBSIDIAN || ThemeManager.isVaultObsidianUnlocked
                    }

                    availableThemes.forEach { theme ->
                        val isSelected = ThemeManager.currentTheme == theme
                        val borderGlowColor = when (theme) {
                            AppTheme.CYBER -> Color(0xFF00E5FF)
                            AppTheme.SIMPLE_DARK -> Color(0xFF90CAF9)
                            AppTheme.LIGHT_MODE -> Color(0xFF1976D2)
                            AppTheme.PINKY -> Color(0xFFFF4081)
                            AppTheme.GALAXY -> Color(0xFFD500F9)
                            AppTheme.EMERALD -> Color(0xFF00E676)
                            AppTheme.VAULT_OBSIDIAN -> Color(0xFFFF0D0D)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) borderGlowColor.copy(alpha = 0.08f) 
                                    else CyberSurfaceVariant.copy(alpha = 0.15f)
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.5.dp,
                                    color = if (isSelected) borderGlowColor else Color.White.copy(alpha = 0.05f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    viewModel.setTheme(theme, context)
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(borderGlowColor)
                                    )
                                    Text(
                                        text = if (isEnglish) theme.labelEn else theme.labelFa,
                                        color = CyberOnBackground,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }

                                if (theme == AppTheme.VAULT_OBSIDIAN) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LockOpen,
                                            contentDescription = "Unlocked",
                                            tint = Color(0xFFFF0D0D),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (isEnglish) "DECRYPTED" else "رمزگشایی شده",
                                            color = Color(0xFFFF0D0D),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                } else if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = borderGlowColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeItem(icon: ImageVector, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CyberSurface.copy(alpha = 0.6f))
            .border(0.5.dp, CyberPrimary.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CyberPrimary,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            color = CyberOnBackground.copy(alpha = 0.8f),
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

data class GuideStep(
    val titleEn: String,
    val titleFa: String,
    val textEn: String,
    val textFa: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun GuideView(isEnglish: Boolean) {
    val context = LocalContext.current

    val steps = remember {
        listOf(
            GuideStep(
                titleEn = "1. Encrypting a File",
                titleFa = "۱. رمزگذاری و قفل فایل",
                textEn = "Tap the scanner box on the dashboard to import any file (e.g., photo, document, PDF). Set a secure, memorable password. Once processed, you can download the hardened encrypted file securely.",
                textFa = "روی گاوصندوق وسط داشبورد ضربه بزنید و یک فایل (مانند تصویر، سند، ویدیو) انتخاب کنید. سپس رمز عبور قوی تعریف کنید تا فایل رمزگذاری شده تولید و ذخیره گردد.",
                icon = Icons.Outlined.Lock,
                accent = CyberPrimary
            ),
            GuideStep(
                titleEn = "2. Using Stealth Mode",
                titleFa = "۲. استفاده از حالت پوششی (استتار)",
                textEn = "Toggle 'Stealth Mode' in dashboard. This encodes your encrypted bytes directly inside a normal image (.png or .jpg) or playable video file (.mp4). To outward eyes, it is a standard media file!",
                textFa = "حالت پوششی را روشن کنید تا بایت‌های شما فشرده شده و درون بدنه یک فایل عکس صوری یا ویدیو مخفی شوند، به طوری که در ظاهر فقط یک فایل چندرسانه‌ای ساده به نظر برسد.",
                icon = Icons.Outlined.VisibilityOff,
                accent = CyberSecondary
            ),
            GuideStep(
                titleEn = "3. Generating Passwords",
                titleFa = "۳. ساخت رمزهای فوق امنیتی",
                textEn = "Need extreme security? While locking files, tap 'Generate Random Password' to generate a mathematically unhackable 24-character cryptographic passcode instantaneously.",
                textFa = "به رمز عبور مستحکم نیاز دارید؟ در حین کار با زدن دکمه ایجاد رمز تصادفی، فورا یک رمز تصادفی قدرتمند ۲۴ علامتی ریاضی کاملا نشکستنی تحویل بگیرید.",
                icon = Icons.Outlined.Key,
                accent = CyberTertiary
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("guide_lazy_column"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = if (isEnglish) "HOW TO USE VIRTUAL SECUREMENT" else "راهنمای استفاده از سامانه رازنگار",
                color = CyberPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                letterSpacing = 1.5.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        itemsIndexed(steps) { _, step ->
            GlassmorphicCard(
                glowColor = step.accent,
                borderColor = step.accent.copy(alpha = 0.2f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(step.accent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = step.icon,
                            contentDescription = null,
                            tint = step.accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isEnglish) step.titleEn else step.titleFa,
                            color = CyberOnBackground,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = if (isEnglish) step.textEn else step.textFa,
                            color = CyberOnBackground.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            lineHeight = 20.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Support Contact Button
            Button(
                onClick = {
                    try {
                        val telegramUri = Uri.parse("https://t.me/JoghdStudio")
                        val telegramIntent = Intent(Intent.ACTION_VIEW, telegramUri)
                        context.startActivity(telegramIntent)
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            if (isEnglish) "Telegram app or web browser not found." else "مرورگر یا پیامرسان تلگرام یافت نشد.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(CyberSecondary, CyberPrimary)
                        )
                    )
                    .testTag("contact_support_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = CyberOnSurface
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send, 
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isEnglish) "Contact Support" else "ارتباط با پشتیبانی تلگرام",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))

            // Bottom Section (About & Legal)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CyberSurface.copy(alpha = 0.5f))
                    .border(0.5.dp, GlassmorphismBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isEnglish) "DEVELOPMENT CREDENTIALS" else "شناسنامه توسعه نرم‌افزار",
                        color = CyberPrimary.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    
                    HorizontalDivider(
                        color = GlassmorphismBorder,
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isEnglish) "Developer:" else "توسعه‌دهنده:",
                            color = CyberOnBackground.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "MR_joghd",
                            color = CyberOnBackground,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isEnglish) "Team:" else "تیم توسعه:",
                            color = CyberOnBackground.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Starrynight Studio",
                            color = CyberOnBackground,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isEnglish) "Copyright:" else "حق نشر:",
                            color = CyberOnBackground.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "© 2026 RazNegar. All Rights Reserved.",
                            color = CyberOnBackground,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun CustomBottomBar(
    selectedTab: InfoTab,
    onTabSelected: (InfoTab) -> Unit,
    isEnglish: Boolean
) {
    // Elegant custom NavigationBar ensuring no-edges clipping and respecting navigation bar insets
    NavigationBar(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .height(72.dp)
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .border(
                width = 1.dp,
                color = GlassmorphismBorder,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ),
        containerColor = CyberSurface.copy(alpha = 0.9f),
        tonalElevation = 8.dp
    ) {
        // Tab 1: RazNegar BRAND
        NavigationBarItem(
            selected = selectedTab == InfoTab.RAZNEGAR,
            onClick = { onTabSelected(InfoTab.RAZNEGAR) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == InfoTab.RAZNEGAR) Icons.Default.Info else Icons.Outlined.Info,
                    contentDescription = "RazNegar Tab"
                )
            },
            label = {
                Text(
                    text = "RazNegar",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = CyberPrimary,
                selectedTextColor = CyberPrimary,
                indicatorColor = CyberPrimary.copy(alpha = 0.1f),
                unselectedIconColor = CyberOnBackground.copy(alpha = 0.4f),
                unselectedTextColor = CyberOnBackground.copy(alpha = 0.4f)
            ),
            modifier = Modifier.testTag("tab_raznegar")
        )

        // Tab 2: Guide
        NavigationBarItem(
            selected = selectedTab == InfoTab.GUIDE,
            onClick = { onTabSelected(InfoTab.GUIDE) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == InfoTab.GUIDE) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook,
                    contentDescription = "Guide Tab"
                )
            },
            label = {
                Text(
                    text = if (isEnglish) "Guide" else "راهنما",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = CyberPrimary,
                selectedTextColor = CyberPrimary,
                indicatorColor = CyberPrimary.copy(alpha = 0.1f),
                unselectedIconColor = CyberOnBackground.copy(alpha = 0.4f),
                unselectedTextColor = CyberOnBackground.copy(alpha = 0.4f)
            ),
            modifier = Modifier.testTag("tab_guide")
        )
    }
}
