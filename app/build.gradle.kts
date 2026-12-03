import java.net.URI

plugins { id("com.android.application") }
android { namespace = "com.dinkolami.dinnote"; compileSdk = 35
 defaultConfig { applicationId = "com.dinkolami.dinnote.fresh"; minSdk = 26; targetSdk = 35; versionCode = 3; versionName = "1.0.2-fresh" }
 signingConfigs { create("persistent") { storeFile = file(System.getenv("DINNOTE_KEYSTORE_PATH") ?: "missing-release-key.jks"); storePassword = System.getenv("DINNOTE_STORE_PASSWORD"); keyAlias = System.getenv("DINNOTE_KEY_ALIAS"); keyPassword = System.getenv("DINNOTE_KEY_PASSWORD") } }
 buildTypes { getByName("release") { isMinifyEnabled = false; signingConfig = signingConfigs.getByName("persistent") } }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 testOptions { unitTests.isIncludeAndroidResources = true }
}


dependencies {
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
}

val alluraAssets = layout.buildDirectory.dir("generated/alluraAssets")
val prepareAllura by tasks.registering {
    outputs.dir(alluraAssets)
    doLast {
        val dir = alluraAssets.get().asFile
        dir.mkdirs()
        for (name in listOf("Allura-Regular.ttf", "OFL.txt")) {
            val target = dir.resolve(name)
            URI("https://raw.githubusercontent.com/google/fonts/main/ofl/allura/" + name).toURL().openStream().use { input -> target.outputStream().use { output -> input.copyTo(output) } }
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
            URI("https://raw.githubusercontent.com/google/fonts/main/ofl/amiri/" + name).toURL().openStream().use { input -> target.outputStream().use { output -> input.copyTo(output) } }
        }
    }
}
android.sourceSets.getByName("main").assets.srcDir(amiriAssets)
tasks.named("preBuild").configure { dependsOn(prepareAmiri) }

 // Shared Quran asset; downloaded at build time, available offline on device.
val quranAssets = layout.buildDirectory.dir("generated/quranAssets")
val prepareQuran by tasks.registering {
    outputs.dir(quranAssets)
    doLast {
        val dir = quranAssets.get().asFile.resolve("quran")
        dir.mkdirs()
        val url = "https://quran-json.risanb.com/text/uthmani/quran.json"
        val connection = URI(url).toURL().openConnection()
        connection.connectTimeout = 30000
        connection.readTimeout = 60000
        val bytes = connection.getInputStream().use { it.readBytes() }
        val parsed = groovy.json.JsonSlurper().parseText(bytes.toString(Charsets.UTF_8))
        require(parsed is List<*> && parsed.size == 114) { "Unexpected Quran chapter structure" }
        var total = 0
        parsed.forEachIndexed { index, item ->
            val chapter = item as Map<*, *>
            require((chapter["id"] as Number).toInt() == index + 1)
            val verses = chapter["verses"] as List<*>
            verses.forEachIndexed { v, entry ->
                val verse = entry as Map<*, *>
                require((verse["id"] as Number).toInt() == v + 1)
                require((verse["text"] as String).isNotBlank())
            }
            total += verses.size
        }
        require(total == 6236) { "Unexpected Quran verse count" }
        dir.resolve("uthmani.json").writeBytes(bytes)
        dir.resolve("SOURCE.txt").writeText("Quran JSON: https://github.com/risan/quran-json (CC BY-SA 4.0). Arabic text: Tanzil Project, https://tanzil.net (CC BY 3.0, verbatim only). Source: " + url + "\n")
    }
}
android.sourceSets.getByName("main").assets.srcDir(quranAssets)
tasks.named("preBuild").configure { dependsOn(prepareQuran) }

val amiriQuranAssets = layout.buildDirectory.dir("generated/amiriQuranAssets")
val prepareAmiriQuran by tasks.registering {
    outputs.dir(amiriQuranAssets)
    doLast {
        val dir = amiriQuranAssets.get().asFile.resolve("amiriquran")
        dir.mkdirs()
        for (name in listOf("AmiriQuran-Regular.ttf", "OFL.txt")) {
            val connection = URI("https://raw.githubusercontent.com/google/fonts/main/ofl/amiriquran/" + name).toURL().openConnection()
            connection.connectTimeout = 30000
            connection.readTimeout = 60000
            connection.getInputStream().use { input -> dir.resolve(name).outputStream().use { output -> input.copyTo(output) } }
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
