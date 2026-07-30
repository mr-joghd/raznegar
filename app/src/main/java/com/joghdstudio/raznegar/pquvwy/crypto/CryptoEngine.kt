package com.joghdstudio.raznegar.pquvwy.crypto

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.security.SecureRandom
import java.security.spec.KeySpec
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object CryptoEngine {

    private const val ALGORITHM = "AES/GCM/NoPadding"
    private const val ITERATIONS = 10000
    private const val KEY_LENGTH = 256
    private const val TAG_LENGTH_BIT = 128
    private const val SALT_SIZE = 16
    private const val IV_SIZE = 12

    // Magic headers to identify our file containers
    val MAGIC_CONTAINER = "RAZNEGAR".toByteArray(Charsets.US_ASCII)
    val STEALTH_MARKER = "RAZNEGAR_STEALTH_MARKER".toByteArray(Charsets.US_ASCII)

    // Dummy valid 1x1 transparent PNG data to disguise stealth files
    private val DUMMY_PNG_HEADER = byteArrayOf(
        0x89.toByte(), 0x50.toByte(), 0x4E.toByte(), 0x47.toByte(),
        0x0D.toByte(), 0x0A.toByte(), 0x1A.toByte(), 0x0A.toByte(),
        0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x0D.toByte(),
        0x49.toByte(), 0x48.toByte(), 0x44.toByte(), 0x52.toByte(),
        0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x01.toByte(),
        0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x01.toByte(),
        0x08.toByte(), 0x06.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x00.toByte(), 0x1F.toByte(), 0x15.toByte(), 0xC4.toByte(),
        0x89.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x0A.toByte(), 0x49.toByte(), 0x44.toByte(), 0x41.toByte(),
        0x54.toByte(), 0x78.toByte(), 0x9C.toByte(), 0x63.toByte(),
        0x00.toByte(), 0x01.toByte(), 0x00.toByte(), 0x00.toByte(),
        0x05.toByte(), 0x00.toByte(), 0x01.toByte(), 0x0D.toByte(),
        0x0A.toByte(), 0x2D.toByte(), 0xB4.toByte(), 0x00.toByte(),
        0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x49.toByte(),
        0x45.toByte(), 0x4E.toByte(), 0x44.toByte(), 0xAE.toByte(),
        0x42.toByte(), 0x60.toByte(), 0x82.toByte()
    )

    /**
     * Derives a highly secure AES-256 key from a user password and salt using PBKDF2.
     */
    private fun deriveKey(password: CharArray, salt: ByteArray): SecretKey {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec: KeySpec = PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH)
        val tmp = factory.generateSecret(spec)
        return SecretKeySpec(tmp.encoded, "AES")
    }

    /**
     * Helper to retrieve file name from Uri.
     */
    private fun getFileName(context: Context, uri: Uri): String {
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
        return name
    }

    /**
     * Encrypts a file from [inputUri] into [outputUri] with streaming support.
     * Prepend original file extension and option-selected metadata.
     */
    fun encrypt(
        context: Context,
        inputUri: Uri,
        outputUri: Uri,
        password: CharArray,
        useStealthMode: Boolean,
        originalExtension: String,
        coverUri: Uri? = null
    ): Boolean {
        var inputStream: InputStream? = null
        var outputStream: OutputStream? = null
        var coverStream: InputStream? = null
        try {
            val contentResolver = context.contentResolver
            inputStream = contentResolver.openInputStream(inputUri) ?: return false
            outputStream = contentResolver.openOutputStream(outputUri) ?: return false

            // 1. Generate random IV and Salt
            val secureRandom = SecureRandom()
            val salt = ByteArray(SALT_SIZE)
            val iv = ByteArray(IV_SIZE)
            secureRandom.nextBytes(salt)
            secureRandom.nextBytes(iv)

            // 2. Initialize AES-GCM cipher
            val key = deriveKey(password, salt)
            val cipher = Cipher.getInstance(ALGORITHM)
            val spec = GCMParameterSpec(TAG_LENGTH_BIT, iv)
            cipher.init(Cipher.ENCRYPT_MODE, key, spec)

            // 3. Write Mode wrapper & layout prefix
            if (useStealthMode) {
                if (coverUri != null) {
                    // Write custom cover bytes
                    try {
                        coverStream = contentResolver.openInputStream(coverUri)
                        if (coverStream != null) {
                            val buf = ByteArray(8192)
                            var read: Int
                            while (coverStream.read(buf).also { read = it } != -1) {
                                outputStream.write(buf, 0, read)
                            }
                        } else {
                            outputStream.write(DUMMY_PNG_HEADER)
                        }
                    } catch (e: Exception) {
                        outputStream.write(DUMMY_PNG_HEADER)
                    } finally {
                        coverStream?.close()
                    }
                } else {
                    // Fallback to standard transparent PNG
                    outputStream.write(DUMMY_PNG_HEADER)
                }
                // Write stealth marker
                outputStream.write(STEALTH_MARKER)
            } else {
                outputStream.write(MAGIC_CONTAINER)
            }

            // 4. Write Dynamic Extension Metadata Header
            // We write: [1 byte: extension length] + [N bytes: extension string]
            val extBytes = originalExtension.lowercase().toByteArray(Charsets.UTF_8)
            val extLen = extBytes.size.coerceAtMost(255)
            outputStream.write(extLen)
            outputStream.write(extBytes, 0, extLen)

            // 5. Write cryptographic parameters required for decryption
            outputStream.write(salt)
            outputStream.write(iv)

            // 6. Encrypt payload chunk by chunk (for memory safety)
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                val encryptedChunk = cipher.update(buffer, 0, bytesRead)
                if (encryptedChunk != null) {
                    outputStream.write(encryptedChunk)
                }
            }

            // Write authentication tag & remaining data
            val finalChunk = cipher.doFinal()
            if (finalChunk != null) {
                outputStream.write(finalChunk)
            }

            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        } finally {
            inputStream?.close()
            outputStream?.close()
        }
    }

    /**
     * Interface to determine the container type before decryption.
     */
    enum class ContainerType {
        SECURE_CONTAINER,
        STEALTH_CONTAINER,
        INVALID
    }

    /**
     * High-reliability sliding window stream scanner to find a specific byte sequence.
     */
    fun skipToMarker(inputStream: java.io.InputStream, marker: ByteArray): Boolean {
        val markerSize = marker.size
        val buffer = ByteArray(markerSize)

        // Read the first markerSize bytes
        var bytesRead = 0
        while (bytesRead < markerSize) {
            val r = inputStream.read(buffer, bytesRead, markerSize - bytesRead)
            if (r == -1) return false
            bytesRead += r
        }

        // Slide the window byte-by-byte
        while (true) {
            var match = true
            for (i in 0 until markerSize) {
                if (buffer[i] != marker[i]) {
                    match = false
                    break
                }
            }
            if (match) return true

            // Shift left by 1 and read 1 more byte at the end
            System.arraycopy(buffer, 1, buffer, 0, markerSize - 1)
            val nextByte = inputStream.read()
            if (nextByte == -1) return false
            buffer[markerSize - 1] = nextByte.toByte()
        }
    }

    /**
     * Analyzes raw file prefix markers to discover if it's a RazNegar vault file.
     */
    fun detectContainerType(context: Context, uri: Uri): ContainerType {
        var inputStream: java.io.InputStream? = null
        try {
            inputStream = context.contentResolver.openInputStream(uri) ?: return ContainerType.INVALID
            val prefix = ByteArray(MAGIC_CONTAINER.size)
            val bytesRead = inputStream.read(prefix)
            if (bytesRead == MAGIC_CONTAINER.size && prefix.contentEquals(MAGIC_CONTAINER)) {
                return ContainerType.SECURE_CONTAINER
            }

            // Close and reopen to scan for stealth marker
            inputStream.close()
            inputStream = context.contentResolver.openInputStream(uri) ?: return ContainerType.INVALID
            if (skipToMarker(inputStream, STEALTH_MARKER)) {
                return ContainerType.STEALTH_CONTAINER
            }
            return ContainerType.INVALID
        } catch (e: Exception) {
            return ContainerType.INVALID
        } finally {
            inputStream?.close()
        }
    }

    /**
     * Decrypts a file from [inputUri] into an output file inside [outputDirectory]
     * with streaming support. Returns Result<File> for architecture cleanness.
     */
    fun decrypt(
        context: Context,
        inputUri: Uri,
        password: CharArray,
        outputDirectory: File
    ): Result<File> {
        var inputStream: java.io.InputStream? = null
        var outputStream: java.io.OutputStream? = null
        try {
            val contentResolver = context.contentResolver

            // 1. Detect Container Layout
            val type = detectContainerType(context, inputUri)
            if (type == ContainerType.INVALID) {
                return Result.failure(Exception("Invalid or tampered secure vault container format"))
            }

            inputStream = contentResolver.openInputStream(inputUri) ?: return Result.failure(Exception("Cannot read source container"))

            // Skip prefix headers depending on container layout to position ourselves at metadata info
            if (type == ContainerType.SECURE_CONTAINER) {
                var skipped = 0L
                val targetToSkip = MAGIC_CONTAINER.size.toLong()
                while (skipped < targetToSkip) {
                    val curSkip = inputStream.skip(targetToSkip - skipped)
                    if (curSkip <= 0) break
                    skipped += curSkip
                }
            } else {
                // Outer stealth files could have custom covers, skip all the way up to and including STEALTH_MARKER
                if (!skipToMarker(inputStream, STEALTH_MARKER)) {
                    return Result.failure(Exception("Stealth tracking sequence lost"))
                }
            }

            // 2. Read Original Extension Metadata Header
            val extLen = inputStream.read()
            if (extLen == -1 || extLen <= 0 || extLen > 255) {
                return Result.failure(Exception("Malformed metadata header: Invalid extension length"))
            }
            val extBytes = ByteArray(extLen)
            var extBytesRead = 0
            while (extBytesRead < extLen) {
                val r = inputStream.read(extBytes, extBytesRead, extLen - extBytesRead)
                if (r == -1) return Result.failure(Exception("Truncated extension header"))
                extBytesRead += r
            }
            val originalExtension = String(extBytes, Charsets.UTF_8)

            // 3. Read Salt & IV
            val salt = ByteArray(SALT_SIZE)
            val iv = ByteArray(IV_SIZE)
            if (inputStream.read(salt) != SALT_SIZE) {
                return Result.failure(Exception("Malformed security parameters: Salt missing"))
            }
            if (inputStream.read(iv) != IV_SIZE) {
                return Result.failure(Exception("Malformed security parameters: IV missing"))
            }

            // 4. Initialize AES-GCM decryption cipher
            val key = deriveKey(password, salt)
            val cipher = Cipher.getInstance(ALGORITHM)
            val spec = GCMParameterSpec(TAG_LENGTH_BIT, iv)
            cipher.init(Cipher.DECRYPT_MODE, key, spec)

            // 5. Establish exact reconstructed name with correct format/extension
            val rawInputName = getFileName(context, inputUri)
            val cleanName = if (rawInputName.contains("/")) rawInputName.substringAfterLast("/") else rawInputName
            val baseName = cleanName
                .replace("_sealed", "")
                .substringBeforeLast(".")
                .ifEmpty { "restored" }

            val outputName = "${baseName}_restored.$originalExtension"
            val outputFile = File(outputDirectory, outputName)

            outputStream = outputFile.outputStream()

            // 6. Decrypt in streaming chunks
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                val decryptedChunk = cipher.update(buffer, 0, bytesRead)
                if (decryptedChunk != null) {
                    outputStream.write(decryptedChunk)
                }
            }

            // Final verification and tag validation
            val finalChunk = cipher.doFinal()
            if (finalChunk != null) {
                outputStream.write(finalChunk)
            }

            return Result.success(outputFile)
        } catch (e: Exception) {
            e.printStackTrace()
            // Clean up incomplete/corrupted file if decryption failed
            try {
                val rawInputName = getFileName(context, inputUri)
                val cleanName = if (rawInputName.contains("/")) rawInputName.substringAfterLast("/") else rawInputName
                val baseName = cleanName.replace("_sealed", "").substringBeforeLast(".").ifEmpty { "restored" }
                val targetFile = File(outputDirectory, "${baseName}_restored.*")
                // Search and delete any partially written output file matching baseName
                outputDirectory.listFiles()?.forEach { file ->
                    if (file.name.startsWith("${baseName}_restored.")) {
                        file.delete()
                    }
                }
            } catch (_: Exception) {}
            return Result.failure(e)
        } finally {
            inputStream?.close()
            outputStream?.close()
        }
    }
}
