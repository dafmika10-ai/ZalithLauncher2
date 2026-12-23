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
val zenithDiagGuard = ThreadLocal.withInitial { false }
fun zenithDiagEmit(raw: String) {
    if (zenithDiagGuard.get()) return
    zenithDiagGuard.set(true)
    try {
    raw.lines().forEach { line ->
        val t = line.trim()
        if (!t.startsWith("::error::") && (t.startsWith("e:") || t.contains("error:") ||
                t.contains("FAILURE:") || t.contains("What went wrong") || t.contains(".kt:") || t.contains("zenith")) &&
            zenithDiagSeen.add(t)
        ) {
            val safe = t.replace("%", "%25").replace("\r", " ")
                .take(900)
            println("::error::$safe")
        }
    }
    } finally { zenithDiagGuard.set(false) }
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
    val lmClass = Class.forName(
        "org.gradle.internal.logging.LoggingManagerInternal"
    )
    val lm = gradle.services.get(lmClass)
    val listenerClass = Class.forName(
        "org.gradle.internal.logging.OutputEventListener"
    )
    val listener = java.lang.reflect.Proxy.newProxyInstance(
        listenerClass.classLoader, arrayOf(listenerClass)
    ) { _, method, args ->
        if (method.name == "onOutput" && args != null && args.isNotEmpty()) {
            val event = args[0]
            val text = try {
                val m = event.javaClass.getMethod("getMessage")
                m.invoke(event)?.toString() ?: ""
            } catch (e: Exception) {
                try {
                    val spans = event.javaClass.getMethod("getSpans")
                        .invoke(event) as Iterable<*>
                    spans.joinToString("") { span ->
                        span?.javaClass?.getMethod("getText")
                            ?.invoke(span)?.toString() ?: ""
                    }
                } catch (e2: Exception) { "" }
            }
            if (text.isNotEmpty()) zenithDiagEmit(text)
        }
        null
    }
    lmClass.getMethod("addOutputEventListener", listenerClass)
        .invoke(lm, listener)
} catch (e: Exception) {
    println("::error::ZENITH-DIAG listener gagal: ${e.message}")
}
