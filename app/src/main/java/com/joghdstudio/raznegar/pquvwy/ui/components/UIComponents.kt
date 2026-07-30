package com.joghdstudio.raznegar.pquvwy.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joghdstudio.raznegar.pquvwy.ui.theme.*

/**
 * Premium Glassmorphic container with laser-thin cyberpunk styling.
 */
@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GlassmorphismBorder,
    glowColor: Color = Color.Transparent,
    content: @Composable ColumnScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "border_glow")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        CyberSurface.copy(alpha = 0.85f),
                        CyberSurface.copy(alpha = 0.60f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        borderColor,
                        if (glowColor != Color.Transparent) glowColor.copy(alpha = pulseAlpha) else borderColor,
                        borderColor.copy(alpha = 0.3f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .drawBehind {
                if (glowColor != Color.Transparent) {
                    drawRoundRect(
                        color = glowColor.copy(alpha = 0.04f),
                        size = size,
                        cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                    )
                }
            }
            .padding(16.dp)
    ) {
        Column {
            content()
        }
    }
}

/**
 * Animated Glowing Vault Scanner portraying active secure lines and circular futuristic portal layers.
 */
@Composable
fun LaserScannerBox(
    modifier: Modifier = Modifier,
    isProcessing: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "laser_scanner")
    
    val scanY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isProcessing) 1000 else 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanner_line"
    )

    val portalRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val neonColor = if (isProcessing) CyberSecondary else CyberPrimary

    Box(
        modifier = modifier
            .padding(vertical = 12.dp)
            .fillMaxWidth()
    ) {
        // Core interactive wrapper
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.15f)
                .clip(RoundedCornerShape(32.dp))
                .background(CyberBackground.copy(alpha = 0.4f))
                .border(
                    width = 1.5.dp,
                    brush = Brush.radialGradient(
                        colors = listOf(
                            neonColor.copy(alpha = 0.7f),
                            neonColor.copy(alpha = 0.1f)
                        )
                    ),
                    shape = RoundedCornerShape(32.dp)
                )
                .drawBehind {
                    // Soft glowing core background blur
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(neonColor.copy(alpha = 0.08f), Color.Transparent),
                            radius = size.minDimension * 0.45f
                        ),
                        center = center
                    )

                    // Triple decorative concentric dashed rings simulating premium secure vault mechanics
                    rotate(degrees = portalRotation, pivot = center) {
                        drawCircle(
                            color = neonColor.copy(alpha = 0.12f),
                            radius = size.minDimension * 0.48f,
                            style = Stroke(
                                width = 1.dp.toPx(),
                                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                    floatArrayOf(15.dp.toPx(), 25.dp.toPx()), 0f
                                )
                            )
                        )
                    }

                    rotate(degrees = -portalRotation * 1.5f, pivot = center) {
                        drawCircle(
                            color = CyberSecondary.copy(alpha = 0.08f),
                            radius = size.minDimension * 0.42f,
                            style = Stroke(
                                width = 1.dp.toPx(),
                                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                    floatArrayOf(30.dp.toPx(), 15.dp.toPx()), 0f
                                )
                            )
                        )
                    }

                    val yOffset = scanY * size.height
                    // Glowing sweeping laser gradient field
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                neonColor.copy(alpha = 0.12f),
                                neonColor,
                                neonColor.copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            startY = yOffset - 24.dp.toPx(),
                            endY = yOffset + 24.dp.toPx()
                        ),
                        topLeft = Offset(0f, yOffset - 24.dp.toPx()),
                        size = Size(size.width, 48.dp.toPx())
                    )
                    // Laser thin core scanner beam
                    drawLine(
                        color = neonColor,
                        start = Offset(0f, yOffset),
                        end = Offset(size.width, yOffset),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }

        // Cybernetic status floating badge particle: "ENGINE: READY"
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-16).dp, y = (-2).dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CyberSurface)
                .border(1.dp, neonColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Pulse indicator
                val alphaPulse by infiniteTransition.animateFloat(
                    initialValue = 0.3f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(800, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulse"
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF00FF66).copy(alpha = alphaPulse))
                )
                Text(
                    text = "VAULT: ACTIVE",
                    color = CyberOnBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

/**
 * Custom Sliding Glass Segmented control.
 */
@Composable
fun ModeSegmentedControl(
    selectedStealth: Boolean,
    onModeChange: (Boolean) -> Unit,
    containerLabel: String,
    stealthLabel: String,
    modifier: Modifier = Modifier
) {
    val indicatorOffset by animateFloatAsState(
        targetValue = if (selectedStealth) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "indicator"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CyberSurfaceVariant.copy(alpha = 0.4f))
            .border(1.dp, GlassmorphismBorder, RoundedCornerShape(16.dp))
            .testTag("mode_selector")
    ) {
        val width = maxWidth
        val halfWidth = width / 2

        // Animated neon backplate indicator
        Box(
            modifier = Modifier
                .offset(x = halfWidth * indicatorOffset)
                .width(halfWidth)
                .fillMaxHeight()
                .padding(4.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = if (selectedStealth) {
                            listOf(CyberSecondary.copy(alpha = 0.25f), CyberPrimary.copy(alpha = 0.25f))
                        } else {
                            listOf(CyberPrimary.copy(alpha = 0.25f), CyberSecondary.copy(alpha = 0.25f))
                        }
                    )
                )
                .border(
                    width = 1.dp,
                    color = if (selectedStealth) CyberSecondary.copy(alpha = 0.6f) else CyberPrimary.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp)
                )
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onModeChange(false) }
                    .testTag("secure_mode_tab"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = containerLabel,
                    color = if (!selectedStealth) CyberPrimary else CyberOnBackground.copy(alpha = 0.5f),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onModeChange(true) }
                    .testTag("stealth_mode_tab"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stealthLabel,
                    color = if (selectedStealth) CyberSecondary else CyberOnBackground.copy(alpha = 0.5f),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Animated Gradient Strength Meter displaying keys status.
 */
@Composable
fun PasswordStrengthBar(
    score: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    val barColor by animateColorAsState(
        targetValue = when (score) {
            0 -> CyberError
            1 -> Color(0xFFFFA726) // Orange
            2 -> Color(0xFFFFEE58) // Yellow
            3 -> CyberPrimary
            else -> CyberTertiary
        },
        label = "bar_color"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Key Complexity",
                color = CyberOnBackground.copy(alpha = 0.6f),
                style = MaterialTheme.typography.bodySmall,
                fontSize = 12.sp
            )
            Text(
                text = label,
                color = barColor,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 12.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (i in 0..3) {
                val filled = i < score
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (filled) barColor else CyberSurfaceVariant.copy(alpha = 0.5f))
                        .border(
                            width = 0.5.dp,
                            color = if (filled) Color.Transparent else GlassmorphismBorder,
                            shape = RoundedCornerShape(3.dp)
                        )
                )
            }
        }
    }
}

/**
 * Custom Concentric Iris Ring Rotating lock view.
 */
@Composable
fun RotatingIrisVault(
    modifier: Modifier = Modifier,
    isCycling: Boolean = false,
    isSuccess: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "iris_transition")

    val outerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isCycling) 1200 else 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer"
    )

    val innerRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isCycling) 1500 else 8500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner"
    )

    val activeColor = if (isSuccess) CyberTertiary else if (isCycling) CyberSecondary else CyberPrimary

    Canvas(modifier = modifier.size(160.dp)) {
        val width = size.width
        val center = Offset(width / 2, width / 2)

        // Draw Outer Track Segmented Ring
        rotate(degrees = outerRotation, pivot = center) {
            drawCircle(
                color = activeColor.copy(alpha = 0.15f),
                radius = width * 0.45f,
                style = Stroke(
                    width = 4.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                        floatArrayOf(40.dp.toPx(), 15.dp.toPx()), 0f
                    )
                )
            )
        }

        // Draw Middle Steel Iris
        rotate(degrees = innerRotation, pivot = center) {
            drawCircle(
                color = activeColor.copy(alpha = 0.40f),
                radius = width * 0.33f,
                style = Stroke(
                    width = 6.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                        floatArrayOf(20.dp.toPx(), 20.dp.toPx()), 0f
                    )
                )
            )
        }

        // Draw Centered Locking Triangle Shield
        rotate(degrees = if (isCycling) -outerRotation else 0f, pivot = center) {
            val triSize = width * 0.18f
            val path = Path().apply {
                moveTo(center.x, center.y - triSize)
                lineTo(center.x + triSize, center.y + triSize)
                lineTo(center.x - triSize, center.y + triSize)
                close()
            }
            drawPath(
                path = path,
                color = activeColor,
                style = Stroke(width = 3.dp.toPx())
            )
            // Center Core Core
            drawCircle(
                color = activeColor.copy(alpha = 0.3f),
                radius = width * 0.08f
            )
        }
    }
}

/**
 * Custom Language selector button sliding text panel.
 */
@Composable
fun LanguageToggleHeader(
    isEnglish: Boolean,
    onLangToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CyberSurfaceVariant.copy(alpha = 0.6f))
            .border(1.dp, GlassmorphismBorder, RoundedCornerShape(12.dp))
            .clickable { onLangToggle() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("language_toggle"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "EN",
                color = if (isEnglish) CyberPrimary else CyberOnBackground.copy(alpha = 0.3f),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp
            )
            Text(
                text = "|",
                color = CyberOnBackground.copy(alpha = 0.2f),
                fontSize = 11.sp
            )
            Text(
                text = "فارسی",
                color = if (!isEnglish) CyberPrimary else CyberOnBackground.copy(alpha = 0.3f),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp
            )
        }
    }
}

/**
 * Micro-Detail status footer mimicking high-fidelity enterprise cryptography.
 */
@Composable
fun VaultMicroFooter(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "AES-256 GCM",
                color = CyberOnBackground.copy(alpha = 0.4f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "v4.0.2-BETA",
                color = CyberOnBackground.copy(alpha = 0.6f),
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(RoundedCornerShape(2.5.dp))
                    .background(CyberPrimary)
            )
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(RoundedCornerShape(2.5.dp))
                    .background(CyberOnBackground.copy(alpha = 0.2f))
            )
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(RoundedCornerShape(2.5.dp))
                    .background(CyberOnBackground.copy(alpha = 0.2f))
            )
        }
    }
}

/**
 * Bottom touch-gesture indicator bar.
 */
@Composable
fun BottomIndicatorPill(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp, top = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(80.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.2f))
        )
    }
}
