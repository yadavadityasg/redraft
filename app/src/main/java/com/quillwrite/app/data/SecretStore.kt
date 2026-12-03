package com.quillwrite.app.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.quillwrite.app.BuildConfig
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class SecretStore(private val context: Context) {
    @Volatile
    private var cached: String? = null

    fun hasKey(): Boolean = deepSeekKey().isNotBlank()

    val modelId: String = BuildConfig.DS_MODEL

    @Synchronized
    fun deepSeekKey(): String {
        cached?.let { return it }
        val unlocked = runCatching { unlock() }.getOrDefault("")
        if (unlocked.isNotBlank()) cached = unlocked
        return unlocked
    }

    private fun unlock(): String {
        if (context.packageName != EXPECTED_PACKAGE) return ""
        val blob = context.assets.open("rd.bin").use { it.readBytes() }
        if (blob.size < 29 || blob[0].toInt() != 1) return ""
        val iv = blob.copyOfRange(1, 13)
        val ciphertext = blob.copyOfRange(13, blob.size)
        val aesKey = recoverKey()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(aesKey, "AES"), GCMParameterSpec(128, iv))
        val plain = String(cipher.doFinal(ciphertext), Charsets.UTF_8).trim()
        aesKey.fill(0)
        return if (plain.startsWith("sk-") && plain.length >= 20) plain else ""
    }

    private fun recoverKey(): ByteArray {
        val stored = ByteArray(Km.m.size) { index -> Km.m[index].toByte() }
        val mixed = xor(xor(stored, signingSha()), EXPECTED_PACKAGE.toByteArray(Charsets.UTF_8))
        stored.fill(0)
        return mixed
    }

    private fun signingSha(): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(signingCert())
    }

    @Suppress("DEPRECATION")
    private fun signingCert(): ByteArray {
        val packageManager = context.packageManager
        val packageName = context.packageName
        return if (Build.VERSION.SDK_INT >= 28) {
            val info = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray() ?: byteArrayOf()
        } else {
            val info = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
            info.signatures?.firstOrNull()?.toByteArray() ?: byteArrayOf()
        }
    }

    private fun xor(left: ByteArray, right: ByteArray): ByteArray {
        val out = ByteArray(left.size)
        for (index in left.indices) {
            out[index] = (left[index].toInt() xor right[index % right.size].toInt()).toByte()
        }
        return out
    }

    companion object {
        private const val EXPECTED_PACKAGE = "app.redraft.write"
    }
}
