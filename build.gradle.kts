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
        fun dump(t: Throwable, depth: Int) {
            if (depth > 8) return
            val m = (t.message ?: t.javaClass.name)
                .replace("%", "%25").replace("\n", " | ").take(900)
            println("::error::ZENITH-DIAG failure[$depth] ${t.javaClass.name}: $m")
            t.suppressed.forEach { dump(it, depth + 1) }
            t.cause?.let { if (it !== t) dump(it, depth + 1) }
        }
        dump(f, 0)
    }
}
try {
    val lm = gradle.services.get(
        org.gradle.internal.logging.LoggingManagerInternal::class.java
    )
    lm.addOutputEventListener { event ->
        val text = when (event) {
            is org.gradle.internal.logging.events.LogEvent -> event.message
            is org.gradle.internal.logging.events.StyledTextOutputEvent ->
                event.spans.joinToString("") { it.text }
            else -> ""
        }
        if (text.isNotEmpty()) zenithDiagEmit(text)
    }
} catch (e: Exception) {
    println("::error::ZENITH-DIAG listener gagal: ${e.message}")
}
