import java.net.URI
import java.io.IOException
import java.io.File

plugins { id("com.android.application") }
android { namespace = "com.dinkolami.dinnote"; compileSdk = 35
 defaultConfig { applicationId = "com.dinkolami.dinnote.fresh"; minSdk = 26; targetSdk = 35; versionCode = 7; versionName = "1.0.6-fresh" }
 signingConfigs { create("persistent") { storeFile = file(System.getenv("DINNOTE_KEYSTORE_PATH") ?: "missing-release-key.jks"); storePassword = System.getenv("DINNOTE_STORE_PASSWORD"); keyAlias = System.getenv("DINNOTE_KEY_ALIAS"); keyPassword = System.getenv("DINNOTE_KEY_PASSWORD") } }
 buildTypes { getByName("release") { isMinifyEnabled = false; signingConfig = signingConfigs.getByName("persistent") } }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 testOptions { unitTests.isIncludeAndroidResources = true }
 packaging { resources { excludes += "META-INF/versions/**/OSGI-INF/MANIFEST.MF"; merges += setOf("META-INF/LICENSE", "META-INF/NOTICE", "META-INF/DEPENDENCIES") } }
}


dependencies {
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
}


// Preserve the same font files and licenses; retry through an independent CDN.
fun fetchFont(family: String, name: String, target: File) {
    var failure: Exception? = null
    val urls = listOf(
        "https://raw.githubusercontent.com/google/fonts/main/ofl/$family/$name",
        "https://cdn.jsdelivr.net/gh/google/fonts@main/ofl/$family/$name"
    )
    repeat(3) { attempt ->
        for (url in urls) {
            try {
                val connection = URI(url).toURL().openConnection()
                connection.connectTimeout = 15000
                connection.readTimeout = 30000
                val bytes = connection.getInputStream().use { it.readBytes() }
                require(if (name.endsWith(".ttf")) bytes.size > 1000 && bytes[0] == 0.toByte() && bytes[1] == 1.toByte() else bytes.size > 100 && String(bytes, Charsets.UTF_8).contains("SIL OPEN FONT LICENSE")) { "Invalid font asset: $name" }
                target.writeBytes(bytes)
                return
            } catch (e: Exception) { failure = e }
        }
        if (attempt < 2) Thread.sleep(2000L * (attempt + 1))
    }
    throw IOException("Unable to download $family/$name", failure)
}

val alluraAssets = layout.buildDirectory.dir("generated/alluraAssets")
val prepareAllura by tasks.registering {
    outputs.dir(alluraAssets)
    doLast {
        val dir = alluraAssets.get().asFile
        dir.mkdirs()
        for (name in listOf("Allura-Regular.ttf", "OFL.txt")) {
            val target = dir.resolve(name)
            fetchFont("allura", name, target)
        }
    }
}
android.sourceSets.getByName("main").assets.srcDir(alluraAssets)
tasks.named("preBuild").configure { dependsOn(prepareAllura) }

val amiriAssets = layout.buildDirectory.dir("generated/amiriAssets")
val prepareAmiri by tasks.registering {
    outputs.dir(amiriAssets)
    doLast {
        val dir = amiriAssets.get().asFile.resolve("amiri")
        dir.mkdirs()
        for (name in listOf("Amiri-Regular.ttf", "OFL.txt")) {
            val target = dir.resolve(name)
            fetchFont("amiri", name, target)
        }
    }
}
android.sourceSets.getByName("main").assets.srcDir(amiriAssets)
tasks.named("preBuild").configure { dependsOn(prepareAmiri) }

// Temporarily omit offline Quran datasets while retaining user tafsir and Matan data.
val filteredMainAssets = layout.buildDirectory.dir("generated/filteredMainAssets")
val prepareFilteredMainAssets by tasks.registering(Sync::class) {
    from("src/main/assets")
    exclude("quran/uthmani.json", "quran/malay_basumayyah.sqlite")
    into(filteredMainAssets)
}
android.sourceSets.getByName("main").assets.setSrcDirs(listOf(filteredMainAssets, alluraAssets, amiriAssets))
tasks.named("preBuild").configure { dependsOn(prepareFilteredMainAssets) }

val amiriQuranAssets = layout.buildDirectory.dir("generated/amiriQuranAssets")
val prepareAmiriQuran by tasks.registering {
    outputs.dir(amiriQuranAssets)
    doLast {
        val dir = amiriQuranAssets.get().asFile.resolve("amiriquran")
        dir.mkdirs()
        for (name in listOf("AmiriQuran-Regular.ttf", "OFL.txt")) {
            fetchFont("amiriquran", name, dir.resolve(name))
        }
    }
}
android.sourceSets.getByName("main").assets.srcDir(amiriQuranAssets)
tasks.named("preBuild").configure { dependsOn(prepareAmiriQuran) }


 // Offline Mermaid engine: bundled at build time, never fetched by the reader.
val mermaidAssets = layout.buildDirectory.dir("generated/mermaidAssets")
val prepareMermaid by tasks.registering {
    inputs.property("mermaidVersion", "10.9.3")
    outputs.dir(mermaidAssets)
    doLast {
        val dir = mermaidAssets.get().asFile.resolve("mermaid")
        dir.mkdirs()
        val base = "https://cdn.jsdelivr.net/npm/mermaid@10.9.3/"
        for ((source, name) in listOf("dist/mermaid.min.js" to "mermaid.min.js", "LICENSE" to "LICENSE")) {
            val connection = URI(base + source).toURL().openConnection()
            connection.connectTimeout = 30000
            connection.readTimeout = 60000
            val bytes = connection.getInputStream().use { it.readBytes() }
            require(bytes.size > (if (name.endsWith(".js")) 100000 else 100)) { "Invalid Mermaid asset: " + name }
            dir.resolve(name).writeBytes(bytes)
        }
    }
}
android.sourceSets.getByName("main").assets.srcDir(mermaidAssets)
tasks.named("preBuild").configure { dependsOn(prepareMermaid) }

// Optimize only the three audited background images; keep original PNGs in Git.
val optimizedRes = layout.buildDirectory.dir("generated/optimizedRes")
val prepareOptimizedRes by tasks.registering {
    inputs.dir("src/main/res")
    outputs.dir(optimizedRes)
    doLast {
        val dest = optimizedRes.get().asFile
        project.sync {
            from("src/main/res")
            into(dest)
        }
        for (name in listOf("dinnote_content_bg", "dinnote_footer_bg", "dinnote_header_bg")) {
            val png = dest.resolve("drawable/$name.png")
            if (!png.isFile) continue
            val webp = dest.resolve("drawable/$name.webp")
            try {
                val process = ProcessBuilder("cwebp", "-q", "92", "-m", "6", png.absolutePath, "-o", webp.absolutePath)
                    .redirectErrorStream(true).start()
                val log = process.inputStream.bufferedReader().use { it.readText() }
                if (process.waitFor() == 0 && webp.isFile && webp.length() > 0 && webp.length() < png.length()) {
                    check(png.delete())
                    logger.lifecycle("Optimized background: $name -> ${webp.length()} bytes")
                } else {
                    webp.delete()
                    logger.warn("Keeping original PNG: $name ($log)")
                }
            } catch (e: IOException) {
                webp.delete()
                logger.warn("WebP encoder unavailable; keeping original PNG: $name")
            }
        }
    }
}
android.sourceSets.getByName("main").res.setSrcDirs(listOf(optimizedRes))
tasks.named("preBuild").configure { dependsOn(prepareOptimizedRes) }
