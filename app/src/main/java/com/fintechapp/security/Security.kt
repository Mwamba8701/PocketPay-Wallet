package com.fintechapp.security

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.scottyab.rootbeer.RootBeer
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

// ─── Android Keystore Manager ─────────────────────────────────────────────────
@Singleton
class KeystoreManager @Inject constructor() {
    private val KEY_ALIAS = "fintech_wallet_master_key"
    private val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private val TRANSFORMATION = "AES/GCM/NoPadding"

    private val keyStore: KeyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }

    // Generate key once — it lives in hardware secure element, never leaves device
    private fun getOrCreateSecretKey(): SecretKey {
        keyStore.getKey(KEY_ALIAS, null)?.let { return it as SecretKey }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        keyGenerator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setUserAuthenticationRequired(false)    // set true to require biometric per-use
                .build()
        )
        return keyGenerator.generateKey()
    }

    // Encrypt bytes — returns IV + ciphertext concatenated
    fun encrypt(plaintext: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv                               // 12 bytes for GCM
        val ciphertext = cipher.doFinal(plaintext)
        return iv + ciphertext                           // store IV with data
    }

    // Decrypt bytes — splits IV from ciphertext
    fun decrypt(encryptedData: ByteArray): ByteArray {
        val iv = encryptedData.copyOfRange(0, 12)
        val ciphertext = encryptedData.copyOfRange(12, encryptedData.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val spec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), spec)
        return cipher.doFinal(ciphertext)
    }

    // Convenience: encrypt string → base64 string
    fun encryptString(value: String): String {
        val encrypted = encrypt(value.toByteArray(Charsets.UTF_8))
        return android.util.Base64.encodeToString(encrypted, android.util.Base64.DEFAULT)
    }

    fun decryptString(encoded: String): String {
        val encrypted = android.util.Base64.decode(encoded, android.util.Base64.DEFAULT)
        return String(decrypt(encrypted), Charsets.UTF_8)
    }

    // Generate a 32-byte key for SQLCipher DB encryption
    fun getDatabasePassphrase(): ByteArray {
        val KEY_ALIAS_DB = "fintech_db_key"
        // Store the DB passphrase itself encrypted under the master key
        // In a real app: retrieve from EncryptedSharedPreferences or generate deterministically
        return encrypt("db_passphrase_seed_replace_with_real".toByteArray())
    }
}

// ─── Biometric Manager ────────────────────────────────────────────────────────
class FintechBiometricManager @Inject constructor() {

    fun isBiometricAvailable(context: Context): Boolean {
        val manager = BiometricManager.from(context)
        return manager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun authenticate(
        fragment: Fragment,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onFailed: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(fragment.requireContext())

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }
            override fun onAuthenticationFailed() {
                onFailed()
            }
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                if (errorCode != BiometricPrompt.ERROR_CANCELED &&
                    errorCode != BiometricPrompt.ERROR_USER_CANCELED) {
                    onError(errString.toString())
                }
            }
        }

        val prompt = BiometricPrompt(fragment, executor, callback)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        prompt.authenticate(promptInfo)
    }
}

// ─── Security Checker ────────────────────────────────────────────────────────
@Singleton
class SecurityChecker @Inject constructor() {

    data class SecurityStatus(
        val isRooted: Boolean,
        val isEmulator: Boolean,
        val hasDebugger: Boolean,
        val isSecure: Boolean
    ) {
        val threatLevel: ThreatLevel get() = when {
            isRooted -> ThreatLevel.HIGH
            isEmulator -> ThreatLevel.MEDIUM
            hasDebugger -> ThreatLevel.MEDIUM
            else -> ThreatLevel.NONE
        }
    }

    enum class ThreatLevel { NONE, MEDIUM, HIGH }

    fun checkDevice(context: Context): SecurityStatus {
        val rootBeer = RootBeer(context)

        val isRooted = rootBeer.isRooted
        val isEmulator = checkIsEmulator()
        val hasDebugger = android.os.Debug.isDebuggerConnected()

        return SecurityStatus(
            isRooted = isRooted,
            isEmulator = isEmulator,
            hasDebugger = hasDebugger,
            isSecure = !isRooted && !hasDebugger
        )
    }

    private fun checkIsEmulator(): Boolean {
        return (Build.FINGERPRINT.startsWith("generic")
            || Build.FINGERPRINT.startsWith("unknown")
            || Build.MODEL.contains("google_sdk")
            || Build.MODEL.contains("Emulator")
            || Build.MODEL.contains("Android SDK built for x86")
            || Build.MANUFACTURER.contains("Genymotion")
            || Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")
            || "google_sdk" == Build.PRODUCT)
    }
}
