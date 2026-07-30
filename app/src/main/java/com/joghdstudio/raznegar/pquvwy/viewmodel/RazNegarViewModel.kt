package com.joghdstudio.raznegar.pquvwy.viewmodel

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.joghdstudio.raznegar.pquvwy.crypto.CryptoEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch
import java.io.File
import com.joghdstudio.raznegar.pquvwy.ui.theme.AppTheme
import com.joghdstudio.raznegar.pquvwy.ui.theme.ThemeManager

class RazNegarViewModel : ViewModel() {

    // Localization Language
    private val _isEnglish = MutableStateFlow(true)
    val isEnglish: StateFlow<Boolean> = _isEnglish.asStateFlow()

    fun toggleLanguage(context: Context? = null) {
        val newVal = !_isEnglish.value
        _isEnglish.value = newVal
        if (context != null) {
            val prefs = context.getSharedPreferences("raznegar_prefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("is_english", newVal).apply()
        }
    }

    // Dynamic Theme Preference Initialization & Management
    fun initPreferences(context: Context) {
        val prefs = context.getSharedPreferences("raznegar_prefs", Context.MODE_PRIVATE)
        _isEnglish.value = prefs.getBoolean("is_english", true)
        ThemeManager.isVaultObsidianUnlocked = prefs.getBoolean("is_vault_obsidian_unlocked", false)
        val savedTheme = prefs.getString("theme_preference", null)
        if (savedTheme != null) {
            try {
                ThemeManager.currentTheme = AppTheme.valueOf(savedTheme)
            } catch (e: Exception) {
                ThemeManager.currentTheme = AppTheme.CYBER
            }
        }
    }

    fun setTheme(theme: AppTheme, context: Context) {
        ThemeManager.currentTheme = theme
        val prefs = context.getSharedPreferences("raznegar_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("theme_preference", theme.name).apply()
    }

    // Secret Dialog State and Taps Counter
    private var lastClickTime = 0L
    private var clickCount = 0

    private val _showUnlockDialog = MutableStateFlow(false)
    val showUnlockDialog: StateFlow<Boolean> = _showUnlockDialog.asStateFlow()

    fun dismissUnlockDialog() {
        _showUnlockDialog.value = false
    }

    fun onLogoClicked(context: Context) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime < 1000) {
            clickCount++
        } else {
            clickCount = 1
        }
        lastClickTime = currentTime

        if (clickCount >= 5) {
            clickCount = 0
            if (!ThemeManager.isVaultObsidianUnlocked) {
                ThemeManager.isVaultObsidianUnlocked = true
                _showUnlockDialog.value = true
                val prefs = context.getSharedPreferences("raznegar_prefs", Context.MODE_PRIVATE)
                prefs.edit().putBoolean("is_vault_obsidian_unlocked", true).apply()
            }
        }
    }

    // Modern Mode: "CONTAINER" (.raz / .joghd) or "STEALTH" (Disguised PNG)
    private val _isStealthMode = MutableStateFlow(false)
    val isStealthMode: StateFlow<Boolean> = _isStealthMode.asStateFlow()

    fun setStealthMode(enabled: Boolean) {
        _isStealthMode.value = enabled
    }

    // Dynamic output configuration options
    private val _containerFormat = MutableStateFlow(".raz")
    val containerFormat: StateFlow<String> = _containerFormat.asStateFlow()

    fun setContainerFormat(format: String) {
        _containerFormat.value = format
    }

    private val _stealthFormat = MutableStateFlow(".png")
    val stealthFormat: StateFlow<String> = _stealthFormat.asStateFlow()

    fun setStealthFormat(format: String) {
        _stealthFormat.value = format
    }

    private val _coverUri = MutableStateFlow<Uri?>(null)
    val coverUri: StateFlow<Uri?> = _coverUri.asStateFlow()

    private val _coverName = MutableStateFlow<String?>(null)
    val coverName: StateFlow<String?> = _coverName.asStateFlow()

    fun setCoverUri(uri: Uri?, context: Context? = null) {
        _coverUri.value = uri
        if (uri != null && context != null) {
            var name = "unknown"
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1) {
                            name = cursor.getString(nameIndex) ?: "unknown"
                        }
                    }
                }
            } catch (e: Exception) {
                name = uri.lastPathSegment ?: "unknown"
            }
            _coverName.value = name
        } else {
            _coverName.value = null
        }
    }

    // App Navigation Screens: DASHBOARD, ENCRYPT, DECRYPT, STEALTH_DETAILS, INFO
    enum class Screen {
        DASHBOARD,
        ENCRYPT,
        DECRYPT,
        INFO
    }

    private val _currentScreen = MutableStateFlow(Screen.DASHBOARD)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
        if (screen == Screen.DASHBOARD) {
            clearFileSelection()
        }
    }

    // Selected File Info
    data class FileMeta(
        val uri: Uri,
        val name: String,
        val sizeFormatted: String,
        val mimeType: String
    )

    private val _selectedFile = MutableStateFlow<FileMeta?>(null)
    val selectedFile: StateFlow<FileMeta?> = _selectedFile.asStateFlow()

    // Passwords & Strength Check
    private val _passwordInput = MutableStateFlow("")
    val passwordInput: StateFlow<String> = _passwordInput.asStateFlow()

    private val _passwordStrength = MutableStateFlow(0)
    val passwordStrength: StateFlow<Int> = _passwordStrength.asStateFlow()

    private fun calculateStrength(pass: String): Int {
        var score = 0
        if (pass.length >= 6) score++
        if (pass.length >= 10) score++
        if (pass.any { it.isDigit() }) score++
        if (pass.any { !it.isLetterOrDigit() }) score++
        return score
    }

    fun setPassword(password: String) {
        _passwordInput.value = password
        _passwordStrength.value = calculateStrength(password)
    }

    fun generateRandomPassword() {
        val pw = com.joghdstudio.raznegar.pquvwy.crypto.PasswordUtils.generateSecurePassword(16)
        _passwordInput.value = pw
        _passwordStrength.value = calculateStrength(pw)
    }

    // Encryption States: IDLE, SEALING, DECRYPTING, SUCCESS, ERROR
    enum class ProcessState {
        IDLE,
        PROCESSING,
        SUCCESS,
        ERROR
    }

    private val _processState = MutableStateFlow(ProcessState.IDLE)
    val processState: StateFlow<ProcessState> = _processState.asStateFlow()

    private val _outputUri = MutableStateFlow<Uri?>(null)
    val outputUri: StateFlow<Uri?> = _outputUri.asStateFlow()

    private val _statusMessage = MutableStateFlow("")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    // Query file name and size from SAF ContentResolver Uri
    fun selectFile(context: Context, uri: Uri) {
        var name = "unknown_file"
        var sizeBytes = 0L
        val projection = arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)

        try {
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = cursor.getColumnIndexOrThrow(OpenableColumns.SIZE)
                    name = cursor.getString(nameIndex) ?: "unknown"
                    sizeBytes = cursor.getLong(sizeIndex)
                }
            }
        } catch (e: Exception) {
            name = uri.lastPathSegment ?: "unknown"
        }

        val sizeFormatted = when {
            sizeBytes >= 1024 * 1024 -> String.format("%.2f MB", sizeBytes.toDouble() / (1024 * 1024))
            sizeBytes >= 1024 -> String.format("%.2f KB", sizeBytes.toDouble() / 1024)
            sizeBytes > 0 -> "$sizeBytes B"
            else -> "Stream Size"
        }

        val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"

        _selectedFile.value = FileMeta(uri, name, sizeFormatted, mimeType)
    }

    fun clearFileSelection() {
        _selectedFile.value = null
        setPassword("")
        _processState.value = ProcessState.IDLE
        _outputUri.value = null
        _statusMessage.value = ""
        _coverUri.value = null
        _coverName.value = null
    }

    /**
     * Executes the File "Sealing" (Encryption) stream using CryptoEngine
     */
    fun sealFile(context: Context) {
        val fileMeta = _selectedFile.value ?: return
        val password = _passwordInput.value
        val isStealth = _isStealthMode.value

        if (password.isEmpty()) {
            _statusMessage.value = if (_isEnglish.value) "Password cannot be empty" else "رمز عبور نمی‌تواند خالی باشد"
            _processState.value = ProcessState.ERROR
            return
        }

        _processState.value = ProcessState.PROCESSING

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Add tiny visual delay for luxurious premium user experience transitions
                delay(1800)

                val cacheDir = context.cacheDir
                val suffixExt = if (isStealth) {
                    _stealthFormat.value.removePrefix(".")
                } else {
                    _containerFormat.value.removePrefix(".")
                }

                // Extract original file extension if present, otherwise default to bin
                val originalExtension = if (fileMeta.name.contains(".")) {
                    fileMeta.name.substringAfterLast(".")
                } else {
                    "bin"
                }

                val baseName = fileMeta.name.substringBeforeLast(".")
                val outputName = "${baseName}_sealed.$suffixExt"
                val outputFile = File(cacheDir, outputName)

                val outUri = Uri.fromFile(outputFile)

                val success = CryptoEngine.encrypt(
                    context = context,
                    inputUri = fileMeta.uri,
                    outputUri = outUri,
                    password = password.toCharArray(),
                    useStealthMode = isStealth,
                    originalExtension = originalExtension,
                    coverUri = if (isStealth) _coverUri.value else null
                )

                if (success) {
                    _outputUri.value = outUri
                    _processState.value = ProcessState.SUCCESS
                    _statusMessage.value = if (_isEnglish.value) {
                        "Vault Sealing Complete: $outputName"
                    } else {
                        "مهر و موم صندوق کامل شد: $outputName"
                    }
                } else {
                    _processState.value = ProcessState.ERROR
                    _statusMessage.value = if (_isEnglish.value) "Sealing failed. Try again." else "مهر و موم ناموفق بود. مجدداً تلاش کنید."
                }
            } catch (e: Exception) {
                _processState.value = ProcessState.ERROR
                _statusMessage.value = e.localizedMessage ?: "Unknown crypt error"
            }
        }
    }

    /**
     * Executes the File "Iris Opening" (Decryption) stream using CryptoEngine
     */
    fun unsealFile(context: Context) {
        val fileMeta = _selectedFile.value ?: return
        val password = _passwordInput.value

        if (password.isEmpty()) {
            _statusMessage.value = if (_isEnglish.value) "Enter decryption password" else "رمز عبور رمزگشایی را وارد کنید"
            _processState.value = ProcessState.ERROR
            return
        }

        _processState.value = ProcessState.PROCESSING

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Cyber security loading delay
                delay(1800)

                val cacheDir = context.cacheDir
                val decryptResult = CryptoEngine.decrypt(
                    context = context,
                    inputUri = fileMeta.uri,
                    password = password.toCharArray(),
                    outputDirectory = cacheDir
                )

                decryptResult.fold(
                    onSuccess = { outputFile ->
                        _outputUri.value = Uri.fromFile(outputFile)
                        _processState.value = ProcessState.SUCCESS
                        _statusMessage.value = if (_isEnglish.value) {
                            "Vault Iris Opened. File Restored!"
                        } else {
                            "عنبیه صندوق باز شد. فایل بازیابی شد!"
                        }
                    },
                    onFailure = { error ->
                        _processState.value = ProcessState.ERROR
                        _statusMessage.value = if (_isEnglish.value) {
                            "Access Denied: ${error.localizedMessage ?: "Incorrect Password or Tampered Container"}"
                        } else {
                            "دسترسی رد شد: ${error.localizedMessage ?: "رمز عبور نادرست یا ظرف مخدوش‌شده"}"
                        }
                    }
                )
            } catch (e: Exception) {
                _processState.value = ProcessState.ERROR
                _statusMessage.value = if (_isEnglish.value) "Incorrect secret key or corrupted container." else "کلید سری نادرست یا ظرف آسیب دیده است."
            }
        }
    }

    /**
     * Dynamic localization helper dictionaries
     */
    fun getString(key: String): String {
        val pair = translations[key] ?: (key to key)
        return if (_isEnglish.value) pair.first else pair.second
    }

    private val translations = mapOf(
        "app_title" to ("RazNegar" to "رازنگار"),
        "dashboard_title" to ("SECURE VAULT" to "صندوق فوق امنیتی"),
        "drop_files" to ("Drop files into your vault" to "فایل‌ها را به صندوق خود بسپارید"),
        "or_tap_to_browse" to ("Or tap here to browse local files" to "یا برای جستجوی فایل ضربه بزنید"),
        "encrypt_btn" to ("🔒 Encrypt File" to "🔒 رمزگذاری فـایل"),
        "decrypt_btn" to ("🔓 Decrypt File" to "🔓 رمزگشایی فـایل"),
        "secure_container" to ("Secure Container" to "کانتینر امن (.raz)"),
        "stealth_mode" to ("Stealth Mode" to "حالت پنهان (PNG)"),
        "disguised_container" to ("Disguised container active" to "کانتینر پنهان فعال است"),
        "stealth_warning" to ("File appears normal but is encrypted inside" to "فایل عادی به نظر می‌رسد اما در درون رمزگذاری شده"),
        "file_name" to ("File Name" to "نام فایل"),
        "file_size" to ("File Size" to "اندازه فایل"),
        "password_strength" to ("Security Level" to "سطح امنیت"),
        "strength_0" to ("Unsafe / Too Short" to "ناامن / خیلی کوتاه"),
        "strength_1" to ("Weak Key" to "کلید ضعیف"),
        "strength_2" to ("Standard Security" to "امنیت استاندارد"),
        "strength_3" to ("High Security" to "سازمانی قوی"),
        "strength_4" to ("Military Grade Vault" to "حفاظت الگوریتمی نظامی"),
        "seal_file" to ("Seal File Into Vault" to "مهر و موم کردن فایل در صندوق"),
        "unseal_file" to ("Unseal & Open" to "کشودن قفل و بازیابی فایل"),
        "password_label" to ("Vault Password Key" to "کلید عبور صندوق"),
        "processing_encrypt" to ("Compiling encryption grids..." to "در حال محاسبه و رمزگذاری فایل..."),
        "processing_decrypt" to ("Decrypting iris security layer..." to "در حال رمزگشایی و اثبات اصالت..."),
        "success_encrypt" to ("File Sealed Successfully!" to "فایل با موفقیت مهر و موم شد!"),
        "success_decrypt" to ("File Decrypted Successfully!" to "فایل با موفقیت بازگشایی شد!"),
        "error_title" to ("Operation Failed" to "خطا در عملیات"),
        "back_btn" to ("Back to Vault" to "بازگشت به صندوق"),
        "share_btn" to ("Share Encrypted File" to "اشتراک‌گذاری خروجی"),
        "share_restored_btn" to ("Open / Share Restored File" to "باز کردن و اشتراک‌گذاری فایل"),
        "drag_decrypt" to ("Unseal Portal" to "پرتال رمزگشایی"),
        "drag_decrypt_desc" to ("Select a .raz or .png disguised vault to unlock" to "یک فایل رمزدار یا تصویر پنهان انتخاب کنید"),
        "generate_secure_btn" to ("Generate Secure Key" to "تولید کلید فوق امن"),
        "copy_secure_toast" to ("Password copied securely" to "رمز عبور با امنیت بالا کپی شد"),
        "clear_clipboard_advice" to ("Security Note: Clear your clipboard after usage to prevent leakage." to "نکته امنیتی: برای جلوگیری از درز اطلاعات، حافظه کپی را پس از مصرف پاک کنید."),
        "clear_clipboard_btn" to ("Clear Clipboard" to "پاک کردن حافظه کپی"),
        "clear_clipboard_toast" to ("Clipboard cleared" to "حافظه کپی پاکسازی شد")

    )
}
