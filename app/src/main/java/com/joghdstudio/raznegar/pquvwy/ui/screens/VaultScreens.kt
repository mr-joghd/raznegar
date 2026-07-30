package com.joghdstudio.raznegar.pquvwy.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.widget.Toast
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.joghdstudio.raznegar.pquvwy.ui.components.*
import com.joghdstudio.raznegar.pquvwy.ui.theme.*
import com.joghdstudio.raznegar.pquvwy.viewmodel.RazNegarViewModel

@Composable
fun MainVaultLayout(
    viewModel: RazNegarViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isEnglish by viewModel.isEnglish.collectAsState()
    val showUnlockDialog by viewModel.showUnlockDialog.collectAsState()
    val activeTheme = ThemeManager.currentTheme
    val context = LocalContext.current

    // Dynamically apply LTR or RTL layout based on active bilingual language!
    val layoutDirection = if (isEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = modifier
                    .fillMaxSize()
                    .background(CyberBackground),
                containerColor = CyberBackground,
                topBar = {
                    VaultTopAppBar(viewModel = viewModel)
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding() // Automatically adjusts when the keyboard shows
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            slideInHorizontally { width -> if (targetState.ordinal > initialState.ordinal) width else -width } + fadeIn() togetherWith
                                    slideOutHorizontally { width -> if (targetState.ordinal > initialState.ordinal) -width else width } + fadeOut()
                        },
                        label = "screen_nav"
                    ) { screen ->
                        when (screen) {
                            RazNegarViewModel.Screen.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                            RazNegarViewModel.Screen.ENCRYPT -> EncryptScreen(viewModel = viewModel)
                            RazNegarViewModel.Screen.DECRYPT -> DecryptScreen(viewModel = viewModel)
                            RazNegarViewModel.Screen.INFO -> RazNegarInfoScreen(viewModel = viewModel)
                        }
                    }
                }
            }

            // Unlocked Animation Overlay Pop-up Dialog
            if (showUnlockDialog) {
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = { viewModel.dismissUnlockDialog() }
                ) {
                    var animateScale by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        animateScale = true
                    }

                    val scale by animateFloatAsState(
                        targetValue = if (animateScale) 1.0f else 0.3f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )

                    Box(
                        modifier = Modifier
                            .graphicsLayer(scaleX = scale, scaleY = scale)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFF000000)) // Deep Obsidian pure black
                            .border(2.dp, Color(0xFFFF0D0D), RoundedCornerShape(24.dp)) // Blood red border
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF140000)) // Blood-red shadow background
                                    .border(1.dp, Color(0xFFFF0D0D), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LockOpen,
                                    contentDescription = "Unlocked",
                                    tint = Color(0xFFFF0D0D),
                                    modifier = Modifier.size(36.dp)
                                )
                            }

                            Text(
                                text = if (isEnglish) "VAULT OBSIDIAN SECURED" else "دسترسی به آبسیدین امن",
                                color = Color(0xFFFF0D0D),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                letterSpacing = 2.sp
                            )

                            Text(
                                text = if (isEnglish) "Vault Obsidian Unlocked!" else "پوسته مخفی آبسیدین آزاد شد!",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = if (isEnglish) {
                                    "Deep Obsidian pitch-black and blood-red wireframe profiles are now available in the Appearance Access Module."
                                } else {
                                    "پروفایل کاربری فوق پیشرفته و تماماً مشکی با حاشیه و اکسنت‌های قرمز هم‌اکنون در منوی تنطیمات تم در دسترس است."
                                },
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    viewModel.setTheme(com.joghdstudio.raznegar.pquvwy.ui.theme.AppTheme.VAULT_OBSIDIAN, context)
                                    viewModel.dismissUnlockDialog()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFF0D0D),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = if (isEnglish) "ACTIVATE PROTOCOL" else "فعال‌سازی پروتکل",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VaultTopAppBar(viewModel: RazNegarViewModel) {
    val isEnglish by viewModel.isEnglish.collectAsState()
    val context = LocalContext.current
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Logo + Branding with Immersive UI details & Secret click triggers
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            ) {
                viewModel.onLogoClicked(context)
            }
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(CyberPrimary, CyberSecondary)
                        )
                    )
                    .border(0.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .border(2.dp, Color.White, RoundedCornerShape(3.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(4.dp)
                            .background(Color.White, RoundedCornerShape(3.dp))
                    )
                }
            }
            
            Text(
                text = viewModel.getString("app_title"),
                color = CyberOnBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = if (isEnglish) 0.5.sp else 0.sp
            )
        }

        // English vs Persian dynamic switch + Info/Help button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LanguageToggleHeader(
                isEnglish = isEnglish,
                onLangToggle = { viewModel.toggleLanguage(context) }
            )
            
            val currentScreen by viewModel.currentScreen.collectAsState()
            IconButton(
                onClick = {
                    if (currentScreen == RazNegarViewModel.Screen.INFO) {
                        viewModel.navigateTo(RazNegarViewModel.Screen.DASHBOARD)
                    } else {
                        viewModel.navigateTo(RazNegarViewModel.Screen.INFO)
                    }
                },
                modifier = Modifier.testTag("help_top_bar_button")
            ) {
                Icon(
                    imageVector = if (currentScreen == RazNegarViewModel.Screen.INFO) Icons.Default.Close else Icons.AutoMirrored.Filled.Help,
                    contentDescription = "Help Guide",
                    tint = CyberPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun DashboardScreen(viewModel: RazNegarViewModel) {
    val context = LocalContext.current
    val isStealth by viewModel.isStealthMode.collectAsState()
    val selectedFile by viewModel.selectedFile.collectAsState()
    val containerFormat by viewModel.containerFormat.collectAsState()
    val stealthFormat by viewModel.stealthFormat.collectAsState()
    val coverUri by viewModel.coverUri.collectAsState()
    val coverName by viewModel.coverName.collectAsState()

    // Storage Access Framework File Picker Launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.selectFile(context, uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = viewModel.getString("dashboard_title"),
            color = CyberPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 2.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )

        // Modern Segmented Mode Controller (Container .raz vs Stealth Image)
        ModeSegmentedControl(
            selectedStealth = isStealth,
            onModeChange = { viewModel.setStealthMode(it) },
            containerLabel = viewModel.getString("secure_container"),
            stealthLabel = viewModel.getString("stealth_mode")
        )

        // New Dynamic Sub-selectors with AnimatedContent for ultra-fluid screen transitions
        AnimatedContent(
            targetState = isStealth,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "mode_sub_selectors"
        ) { targetIsStealth ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!targetIsStealth) {
                    // Secure Container: format sub-selector
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(CyberSurface.copy(alpha = 0.6f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (viewModel.isEnglish.value) "Format:" else "فرمت:",
                            color = CyberOnBackground.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )

                        listOf(".raz", ".joghd", ".star").forEach { format ->
                            val isSelected = containerFormat == format
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) CyberPrimary.copy(alpha = 0.15f) else Color.Transparent)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) CyberPrimary else Color.White.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.setContainerFormat(format) }
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = format,
                                    color = if (isSelected) CyberPrimary else CyberOnBackground.copy(alpha = 0.6f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                )
                            }
                        }
                    }
                } else {
                    // Stealth mode options: disguise format selection AND Cover file selector
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Disguise format sub-selector chips
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(CyberSurface.copy(alpha = 0.6f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (viewModel.isEnglish.value) "Disguise:" else "پوشش:",
                                color = CyberOnBackground.copy(alpha = 0.6f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )

                            listOf(".png", ".jpg", ".mp4").forEach { format ->
                                val isSelected = stealthFormat == format
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) CyberSecondary.copy(alpha = 0.15f) else Color.Transparent)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) CyberSecondary else Color.White.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { viewModel.setStealthFormat(format) }
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = format,
                                        color = if (isSelected) CyberSecondary else CyberOnBackground.copy(alpha = 0.6f),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        // Select Cover Placeholder option
                        val coverPickerLauncher = rememberLauncherForActivityResult(
                            contract = ActivityResultContracts.GetContent()
                        ) { uri: Uri? ->
                            if (uri != null) {
                                viewModel.setCoverUri(uri, context)
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(CyberSurface.copy(alpha = 0.4f))
                                .border(
                                    width = 0.5.dp,
                                    color = if (coverUri != null) CyberSecondary.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.05f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    if (coverUri == null) {
                                        coverPickerLauncher.launch("*/*")
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (coverUri != null) Icons.Default.Image else Icons.Default.Add,
                                contentDescription = "Cover Image",
                                tint = if (coverUri != null) CyberSecondary else CyberOnBackground.copy(alpha = 0.4f),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = coverName ?: (if (viewModel.isEnglish.value) "Select Disguise Cover File (Default 1x1)" else "انتخاب فایل کاور پوششی (پیش‌فرض ۱x۱)"),
                                color = if (coverUri != null) CyberSecondary else CyberOnBackground.copy(alpha = 0.5f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                modifier = Modifier.widthIn(max = 240.dp)
                            )
                            if (coverUri != null) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove Cover",
                                    tint = Color.Red.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { viewModel.setCoverUri(null, context) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Huge Neon Scanning Interactive Area
        LaserScannerBox(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 280.dp)
                .clickable { filePickerLauncher.launch("*/*") }
                .testTag("file_tap_area")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = if (selectedFile != null) Icons.Default.CloudDone else Icons.Default.FolderOpen,
                    contentDescription = "Upload Shield",
                    tint = if (isStealth) CyberSecondary else CyberPrimary,
                    modifier = Modifier.size(56.dp)
                )

                Text(
                    text = selectedFile?.name ?: viewModel.getString("drop_files"),
                    color = CyberOnBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )

                Text(
                    text = selectedFile?.sizeFormatted ?: viewModel.getString("or_tap_to_browse"),
                    color = CyberOnBackground.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Large Dual Action Buttons with Immersive UI details
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ENCRYPT FLOW DECIDE Button (Gradient overlay)
            Button(
                onClick = {
                    if (selectedFile != null) {
                        viewModel.navigateTo(RazNegarViewModel.Screen.ENCRYPT)
                    } else {
                        filePickerLauncher.launch("*/*")
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(CyberPrimary, Color(0xFF00B8D4))
                        )
                    )
                    .testTag("action_encrypt_nav"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = CyberBackground
                )
            ) {
                Text(
                    text = viewModel.getString("encrypt_btn"),
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }

            // DECRYPT FLOW DECIDE Button (Border outlined dark core)
            Button(
                onClick = {
                    if (selectedFile != null) {
                        viewModel.navigateTo(RazNegarViewModel.Screen.DECRYPT)
                    } else {
                        filePickerLauncher.launch("*/*")
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    .testTag("action_decrypt_nav"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberSurface,
                    contentColor = CyberOnBackground
                )
            ) {
                Text(
                    text = viewModel.getString("decrypt_btn"),
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }

        // Micro-detail footer metrics and Android gesture line
        VaultMicroFooter()
        BottomIndicatorPill()
    }
}

@Composable
fun EncryptScreen(viewModel: RazNegarViewModel) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val hapticFeedback = LocalHapticFeedback.current
    val fileMeta by viewModel.selectedFile.collectAsState()
    val password by viewModel.passwordInput.collectAsState()
    val strength by viewModel.passwordStrength.collectAsState()
    val isStealth by viewModel.isStealthMode.collectAsState()
    val processState by viewModel.processState.collectAsState()
    val outputUri by viewModel.outputUri.collectAsState()
    val statusMsg by viewModel.statusMessage.collectAsState()

    var showPassword by remember { mutableStateOf(false) }

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        if (uri != null && outputUri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    context.contentResolver.openInputStream(outputUri!!)?.use { inputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                Toast.makeText(context, "Saved to device successfully!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to save: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(RazNegarViewModel.Screen.DASHBOARD) },
                modifier = Modifier.testTag("back_to_dashboard")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = CyberOnBackground
                )
            }
            Text(
                text = viewModel.getString("back_btn"),
                color = CyberOnBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        if (processState == RazNegarViewModel.ProcessState.PROCESSING) {
            // Holographic processing grid
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                RotatingIrisVault(isCycling = true)
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = viewModel.getString("processing_encrypt"),
                    color = CyberPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else if (processState == RazNegarViewModel.ProcessState.SUCCESS) {
            // Complete success splash
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                RotatingIrisVault(isSuccess = true)
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = viewModel.getString("success_encrypt"),
                    color = CyberTertiary,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = statusMsg,
                    color = CyberOnBackground.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            shareOutput(context, outputUri)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("share_secure_file"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberTertiary, contentColor = CyberOnPrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share File")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (viewModel.isEnglish.value) "Share" else "اشتراک‌گذاری",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = {
                            val fileName = outputUri?.lastPathSegment ?: "secured_file"
                            saveLauncher.launch(fileName)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("save_secure_file"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary, contentColor = CyberOnPrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Save File")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (viewModel.isEnglish.value) "Save" else "ذخیره در دستگاه",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            // Standard Encrypt Form Screen UI
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Selected file detail item
                fileMeta?.let { meta ->
                    GlassmorphicCard(borderColor = CyberPrimary) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Unencrypted File",
                                tint = CyberPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                            Column {
                                Text(
                                    text = meta.name,
                                    color = CyberOnBackground,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = meta.sizeFormatted,
                                    color = CyberOnBackground.copy(alpha = 0.6f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Password container entry with strength feedback
                GlassmorphicCard(borderColor = GlassmorphismBorder) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = viewModel.getString("password_label"),
                            color = CyberPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        // Generate Secure Random Key button
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberPrimary.copy(alpha = 0.1f))
                                .border(1.dp, CyberPrimary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.generateRandomPassword()
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = "Generate Key",
                                    tint = CyberPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = viewModel.getString("generate_secure_btn"),
                                    color = CyberPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = password,
                        onValueChange = { viewModel.setPassword(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("encrypt_password_input"),
                        placeholder = { Text("••••••••", color = CyberOnBackground.copy(alpha = 0.3f)) },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (password.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(password))
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                            Toast.makeText(context, viewModel.getString("copy_secure_toast"), Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.testTag("copy_password_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy Password",
                                            tint = CyberPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle Password Visibility",
                                        tint = CyberPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberPrimary,
                            unfocusedBorderColor = GlassmorphismBorder,
                            focusedTextColor = CyberOnBackground,
                            unfocusedTextColor = CyberOnBackground
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    val strengthLabel = when (strength) {
                        0 -> viewModel.getString("strength_0")
                        1 -> viewModel.getString("strength_1")
                        2 -> viewModel.getString("strength_2")
                        3 -> viewModel.getString("strength_3")
                        else -> viewModel.getString("strength_4")
                    }

                    PasswordStrengthBar(score = strength, label = strengthLabel)

                    // Clear Clipboard Safety Advice Notice
                    AnimatedVisibility(
                        visible = password.isNotEmpty(),
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Yellow.copy(alpha = 0.05f))
                                    .border(0.5.dp, Color.Yellow.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Security Alert",
                                    tint = Color.Yellow.copy(alpha = 0.7f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = viewModel.getString("clear_clipboard_advice"),
                                        color = CyberOnBackground.copy(alpha = 0.7f),
                                        fontSize = 10.sp,
                                        lineHeight = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = viewModel.getString("clear_clipboard_btn"),
                                        color = Color.Yellow.copy(alpha = 0.9f),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        modifier = Modifier
                                            .clickable {
                                                clipboardManager.setText(AnnotatedString(""))
                                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                                Toast.makeText(context, viewModel.getString("clear_clipboard_toast"), Toast.LENGTH_SHORT).show()
                                            }
                                            .padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // If Stealth mode, display disguised warning chip information
                if (isStealth) {
                    GlassmorphicCard(borderColor = CyberSecondary, glowColor = CyberSecondary) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "Camouflage Active",
                                tint = CyberSecondary,
                                modifier = Modifier.size(32.dp)
                            )
                            Column {
                                Text(
                                    text = viewModel.getString("disguised_container"),
                                    color = CyberSecondary,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = viewModel.getString("stealth_warning"),
                                    color = CyberOnBackground.copy(alpha = 0.7f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                if (processState == RazNegarViewModel.ProcessState.ERROR) {
                    Text(
                        text = statusMsg,
                        color = CyberError,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Action "Seal File Into Vault" button with Immersive aesthetics
                Button(
                    onClick = { viewModel.sealFile(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(CyberPrimary, Color(0xFF00B8D4))
                            )
                        )
                        .testTag("action_seal_file"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = CyberBackground
                    )
                ) {
                    Text(
                        text = viewModel.getString("seal_file"),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }

                BottomIndicatorPill()
            }
        }
    }
}

@Composable
fun DecryptScreen(viewModel: RazNegarViewModel) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val hapticFeedback = LocalHapticFeedback.current
    val fileMeta by viewModel.selectedFile.collectAsState()
    val password by viewModel.passwordInput.collectAsState()
    val processState by viewModel.processState.collectAsState()
    val outputUri by viewModel.outputUri.collectAsState()
    val statusMsg by viewModel.statusMessage.collectAsState()

    var showPassword by remember { mutableStateOf(false) }

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        if (uri != null && outputUri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    context.contentResolver.openInputStream(outputUri!!)?.use { inputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                Toast.makeText(context, "Saved to device successfully!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to save: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(RazNegarViewModel.Screen.DASHBOARD) },
                modifier = Modifier.testTag("back_to_dashboard")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = CyberOnBackground
                )
            }
            Text(
                text = viewModel.getString("back_btn"),
                color = CyberOnBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        if (processState == RazNegarViewModel.ProcessState.PROCESSING) {
            // Decrypting progress animations
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                RotatingIrisVault(isCycling = true)
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = viewModel.getString("processing_decrypt"),
                    color = CyberSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else if (processState == RazNegarViewModel.ProcessState.SUCCESS) {
            // Decryption completed layout
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                RotatingIrisVault(isSuccess = true)
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = viewModel.getString("success_decrypt"),
                    color = CyberTertiary,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = statusMsg,
                    color = CyberOnBackground.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            shareOutput(context, outputUri)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("share_restored_file"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberTertiary, contentColor = CyberOnPrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share File")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (viewModel.isEnglish.value) "Share" else "اشتراک‌گذاری",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = {
                            val fileName = outputUri?.lastPathSegment ?: "restored_file"
                            saveLauncher.launch(fileName)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("save_restored_file"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary, contentColor = CyberOnPrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Save File")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (viewModel.isEnglish.value) "Save" else "ذخیره در دستگاه",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            // Main Decrypt Layout Form
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // File summary Card
                fileMeta?.let { meta ->
                    GlassmorphicCard(borderColor = CyberSecondary) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VpnKey,
                                contentDescription = "Locked Portal",
                                tint = CyberSecondary,
                                modifier = Modifier.size(36.dp)
                            )
                            Column {
                                Text(
                                    text = meta.name,
                                    color = CyberOnBackground,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = meta.sizeFormatted,
                                    color = CyberOnBackground.copy(alpha = 0.6f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Password container entry with strength feedback
                GlassmorphicCard(borderColor = GlassmorphismBorder) {
                    Text(
                        text = viewModel.getString("password_label"),
                        color = CyberSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { viewModel.setPassword(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("decrypt_password_input"),
                        placeholder = { Text("••••••••", color = CyberOnBackground.copy(alpha = 0.3f)) },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (password.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(password))
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                            Toast.makeText(context, viewModel.getString("copy_secure_toast"), Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.testTag("copy_decrypt_password_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy Password",
                                            tint = CyberSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle Password Visibility",
                                        tint = CyberSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberSecondary,
                            unfocusedBorderColor = GlassmorphismBorder,
                            focusedTextColor = CyberOnBackground,
                            unfocusedTextColor = CyberOnBackground
                        )
                    )

                    // Clear Clipboard Safety Advice Notice
                    AnimatedVisibility(
                        visible = password.isNotEmpty(),
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Yellow.copy(alpha = 0.05f))
                                    .border(0.5.dp, Color.Yellow.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Security Alert",
                                    tint = Color.Yellow.copy(alpha = 0.7f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = viewModel.getString("clear_clipboard_advice"),
                                        color = CyberOnBackground.copy(alpha = 0.7f),
                                        fontSize = 10.sp,
                                        lineHeight = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = viewModel.getString("clear_clipboard_btn"),
                                        color = Color.Yellow.copy(alpha = 0.9f),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        modifier = Modifier
                                            .clickable {
                                                clipboardManager.setText(AnnotatedString(""))
                                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                                Toast.makeText(context, viewModel.getString("clear_clipboard_toast"), Toast.LENGTH_SHORT).show()
                                            }
                                            .padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (processState == RazNegarViewModel.ProcessState.ERROR) {
                    Text(
                        text = statusMsg,
                        color = CyberError,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Action "Decrypt Portal Open" button with Immersive aesthetics
                Button(
                    onClick = { viewModel.unsealFile(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .testTag("action_unseal_file"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberSurface,
                        contentColor = CyberOnBackground
                    )
                ) {
                    Text(
                        text = viewModel.getString("unseal_file"),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }

                BottomIndicatorPill()
            }
        }
    }
}

/**
 * Android standard file sharing with secure FileProvider URI permissions.
 */
private fun shareOutput(context: Context, uri: Uri?) {
    if (uri == null) return
    try {
        // Since we are compiling into the local cache directory, convert to a safe FileProvider Uri
        val fileParts = uri.path?.split("/") ?: return
        val fileName = fileParts.lastOrNull() ?: return
        val cacheFile = java.io.File(context.cacheDir, fileName)

        val secureProviderUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            cacheFile
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = context.contentResolver.getType(uri) ?: "application/octet-stream"
            putExtra(Intent.EXTRA_STREAM, secureProviderUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "Share Finished Vault Output"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
