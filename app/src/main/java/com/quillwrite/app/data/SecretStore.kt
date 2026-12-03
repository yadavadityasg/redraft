package com.quillwrite.app.data

import android.content.Context
import com.quillwrite.app.BuildConfig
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
        if (blob.size < 29 || blob[0].toInt() != 2) return ""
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
        val mixed = xor(xor(stored, EXPECTED_PACKAGE.toByteArray(Charsets.UTF_8)), SALT)
        stored.fill(0)
        return mixed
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
        private val SALT = "redraft-write-v2".toByteArray(Charsets.UTF_8)
    }
}
