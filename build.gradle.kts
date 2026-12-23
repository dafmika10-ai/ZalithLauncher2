// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp.plugin) apply false
    kotlin("plugin.serialization") version libs.versions.kotlin apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.hilt) apply false
}

buildscript {
    repositories {
        maven { url = uri("https://jitpack.io") }
        google()
        mavenCentral()
    }
    dependencies {
        classpath(libs.buildkeys)
    }
}

// DIAGNOSTIK SEMENTARA ZENITH AETHER: log rinci Actions tidak bisa
// dibaca tanpa sign-in, jadi error compiler diteruskan sebagai
// annotation GitHub (::error::) yang terlihat publik. Hapus blok
// ini setelah build hijau.
val zenithDiagSeen = java.util.Collections.synchronizedSet(mutableSetOf<String>())
fun zenithDiagEmit(raw: String) {
    raw.lines().forEach { line ->
        val t = line.trim()
        if ((t.startsWith("e:") || t.contains("error:") ||
                t.contains("FAILURE:") || t.contains("What went wrong") || t.contains(".kt:") || t.contains("zenith")) &&
            zenithDiagSeen.add(t)
        ) {
            val safe = t.replace("%", "%25").replace("\r", " ")
                .take(900)
            println("::error::$safe")
        }
    }
}
logging.addStandardOutputListener { msg -> zenithDiagEmit(msg.toString()) }
logging.addStandardErrorListener { msg -> zenithDiagEmit(msg.toString()) }
gradle.buildFinished {
    failure?.let { f ->
        var cur: Throwable? = f
        var depth = 0
        while (cur != null && depth < 6) {
            val m = (cur.message ?: cur.javaClass.name)
                .replace("%", "%25").replace("\n", " | ").take(900)
            println("::error::ZENITH-DIAG failure[$depth]: $m")
            cur = cur.cause
            depth++
        }
    }
}
