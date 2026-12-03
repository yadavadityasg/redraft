import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Properties
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}
val embeddedKey = localProperties.getProperty("DEEPSEEK_API_KEY").orEmpty().trim()
val secretsDir = layout.buildDirectory.dir("generated/redraftSecrets")
val secretsKotlinDir = secretsDir.map { it.dir("kotlin") }
val secretsAssetsDir = secretsDir.map { it.dir("assets") }

fun signingCertSha256(): ByteArray {
    val playStorePath = localProperties.getProperty("REDRAFT_STORE_FILE").orEmpty()
    val playStore = file(playStorePath)
    val usePlay = playStore.exists()
    val storeFile = if (usePlay) playStore else file("${System.getProperty("user.home")}/.android/debug.keystore")
    check(storeFile.exists()) { "Missing signing keystore at ${storeFile.path}" }
    val password = (if (usePlay) {
        localProperties.getProperty("REDRAFT_STORE_PASSWORD")
    } else {
        "android"
    }).orEmpty().toCharArray()
    val alias = if (usePlay) {
        localProperties.getProperty("REDRAFT_KEY_ALIAS").orEmpty()
    } else {
        "androiddebugkey"
    }
    val keyStore = KeyStore.getInstance(if (usePlay) "PKCS12" else "JKS")
    storeFile.inputStream().use { keyStore.load(it, password) }
    val cert = keyStore.getCertificate(alias)
    check(cert != null) { "Missing certificate for alias $alias" }
    return MessageDigest.getInstance("SHA-256").digest(cert.encoded)
}

fun xorBytes(left: ByteArray, right: ByteArray): ByteArray {
    val out = ByteArray(left.size)
    for (index in left.indices) {
        out[index] = (left[index].toInt() xor right[index % right.size].toInt()).toByte()
    }
    return out
}

val generateSecrets = tasks.register("generateSecrets") {
    val playStorePath = localProperties.getProperty("REDRAFT_STORE_FILE").orEmpty()
    if (playStorePath.isNotBlank()) {
        inputs.file(playStorePath)
    }
    inputs.property("hasEmbeddedKey", embeddedKey.isNotBlank())
    inputs.property("secretScheme", 2)
    outputs.dir(secretsDir)
    doLast {
        val kotlinOut = secretsKotlinDir.get().asFile
        val assetsOut = secretsAssetsDir.get().asFile
        kotlinOut.mkdirs()
        assetsOut.mkdirs()

        val random = SecureRandom()
        val aesKey = ByteArray(32).also { random.nextBytes(it) }
        val iv = ByteArray(12).also { random.nextBytes(it) }
        val payload = embeddedKey.toByteArray(Charsets.UTF_8)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(aesKey, "AES"), GCMParameterSpec(128, iv))
        val ciphertext = if (payload.isEmpty()) {
            ByteArray(16).also { random.nextBytes(it) }
        } else {
            cipher.doFinal(payload)
        }

        val blob = ByteArray(1 + iv.size + ciphertext.size)
        blob[0] = 2
        System.arraycopy(iv, 0, blob, 1, iv.size)
        System.arraycopy(ciphertext, 0, blob, 1 + iv.size, ciphertext.size)
        file("${assetsOut.path}/rd.bin").writeBytes(blob)

        val packageBytes = "app.redraft.write".toByteArray(Charsets.UTF_8)
        val salt = "redraft-write-v2".toByteArray(Charsets.UTF_8)
        val stored = xorBytes(xorBytes(aesKey, packageBytes), salt)
        val material = stored.joinToString(", ") { (it.toInt() and 0xFF).toString() }
        val target = file("${kotlinOut.path}/com/quillwrite/app/data/Km.kt")
        target.parentFile.mkdirs()
        target.writeText(
            """
            package com.quillwrite.app.data
            internal object Km {
                val m: IntArray = intArrayOf($material)
            }
            """.trimIndent() + "\n"
        )
    }
}

android {
    namespace = "com.quillwrite.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.redraft.write"
        minSdk = 26
        targetSdk = 36
        versionCode = 10
        versionName = "1.3.6"
        buildConfigField("String", "DS_MODEL", "\"deepseek-v4-flash\"")
    }

    signingConfigs {
        create("local") {
            storeFile = file("${System.getProperty("user.home")}/.android/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        create("play") {
            val storePath = localProperties.getProperty("REDRAFT_STORE_FILE").orEmpty()
            storeFile = if (storePath.isNotBlank()) file(storePath) else file("${System.getProperty("user.home")}/.android/debug.keystore")
            storePassword = localProperties.getProperty("REDRAFT_STORE_PASSWORD") ?: "android"
            keyAlias = localProperties.getProperty("REDRAFT_KEY_ALIAS") ?: "androiddebugkey"
            keyPassword = localProperties.getProperty("REDRAFT_KEY_PASSWORD") ?: "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("play")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("local")
        }
    }

    sourceSets.getByName("main") {
        assets.srcDir(secretsAssetsDir)
        java.srcDir(secretsKotlinDir)
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

tasks.named("preBuild").configure { dependsOn(generateSecrets) }

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
