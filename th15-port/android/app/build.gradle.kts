// TH15 Android app module (package com.zun.th15).
//
//   gradle.bat -p android assembleRelease -Pth15.versionName=0.1.0 -Pth15.versionCode=100
//
// Native side: ndk-build (same SDL2 + FreeType arrangement as the TH10 port;
// see src/main/jni/Android.mk for why this host uses ndk-build).
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import java.util.Properties

plugins {
    id("com.android.application")
}

val repoDir: File = rootDir.parentFile          // .../th15-port
val portDir: File = repoDir.parentFile          // workspace root
val thirdPartyDir: File = File(portDir, "third_party")

fun prop(name: String): String? = (findProperty(name) as String?)?.takeIf { it.isNotBlank() }

val abiList = (prop("th15.abis") ?: "arm64-v8a").split(',').map { it.trim() }.filter { it.isNotEmpty() }
val minSdkLevel = (prop("th15.minSdk") ?: "21").toInt()
val appChannel = (prop("th15.channel") ?: "release").also {
    if (it !in listOf("release", "dev", "debug")) throw GradleException("th15.channel $it: release, dev or debug")
}
val appVersion = prop("th15.versionName") ?: "1.0.10"
val doMinify = (prop("th15.minify") ?: "false").toBoolean()

// The real pack supplied by bilibili@封獣ぬえちゃん is a full TH15 archive with
// 24 changed entries. It is kept out of Git with the other user-supplied data;
// the build exposes the switch only when both the prepared archive and its
// redistribution notice are present. The archive is bundled, never faked.
val beautificationArchive = File(portDir, "beautification/assets/th15.dat")
val beautificationNotice = File(portDir, "beautification/AUTHOR-README.txt")
val beautificationAvailable = beautificationArchive.isFile && beautificationNotice.isFile
// Built-in i18n diff packs. Only the Chinese patch is present in the supplied
// three-language archive; the English flag becomes true automatically once a
// reviewed localization/assets/i18n/th15_en.zip is added to the workspace.
val i18nZhAvailable = File(portDir, "localization/assets/i18n/th15_zh.zip").isFile
val i18nEnAvailable = File(portDir, "localization/assets/i18n/th15_en.zip").isFile

// Every TH15 package must embed msgothic.ttc: user rule for all phone builds
// (and for public builds too). -Pth15.bundleData=true additionally requires
// th15.dat + thbgm.dat and produces the "-full" personal testing package.
// Files are taken from game-data/th15/ and copied into the APK assets root.
fun bundledDataFiles(): List<File> {
    val dir = File(prop("th15.data") ?: File(portDir, "game-data/th15").path)
    val full = (prop("th15.bundleData") ?: "false").toBoolean()
    val names = if (full) listOf("th15.dat", "thbgm.dat", "msgothic.ttc") else listOf("msgothic.ttc")
    val missing = names.filterNot { File(dir, it).isFile }
    if (missing.isNotEmpty()) {
        throw GradleException("TH15 ${if (full) "full " else ""}package requires ${names.joinToString()} in $dir; missing: ${missing.joinToString()}")
    }
    return names.map { File(dir, it) }
}

abstract class BundleDataAssets : DefaultTask() {
    @get:InputFiles abstract val files: ConfigurableFileCollection
    @get:OutputDirectory abstract val outputDir: DirectoryProperty

    @TaskAction
    fun run() {
        val out = outputDir.get().asFile
        out.deleteRecursively()
        out.mkdirs()
        files.files.forEach { it.copyTo(File(out, it.name.lowercase()), overwrite = true) }
    }
}

abstract class BundleBeautificationAssets : DefaultTask() {
    @get:InputFile abstract val archive: RegularFileProperty
    @get:InputFile abstract val notice: RegularFileProperty
    @get:OutputDirectory abstract val outputDir: DirectoryProperty

    @TaskAction
    fun run() {
        val out = outputDir.get().asFile
        out.deleteRecursively()
        val dir = File(out, "beautification")
        dir.mkdirs()
        archive.get().asFile.copyTo(File(dir, "th15.dat"), overwrite = true)
        notice.get().asFile.copyTo(File(dir, "AUTHOR-README.txt"), overwrite = true)
    }
}

fun keyConfig(): Map<String, Any> {
    prop("th15.keystore")?.let { path ->
        val f = File(path).absoluteFile
        if (!f.isFile) throw GradleException("no keystore properties file $path")
        val p = Properties().apply { f.inputStream().use { load(it) } }
        fun v(k: String) = p.getProperty(k)?.trim() ?: throw GradleException("$path: missing $k")
        val store = File(v("storeFile")).let { if (it.isAbsolute) it else File(f.parentFile, it.path) }
        if (!store.isFile) throw GradleException("keystore named by $path not found")
        return mapOf("file" to store, "storePass" to v("storePassword"), "alias" to v("keyAlias"), "keyPass" to v("keyPassword"))
    }
    val ks = File(prop("th15.debugKey") ?: File(portDir, "secrets/debug.keystore").path).absoluteFile
    if (!ks.isFile) throw GradleException("debug keystore $ks is missing; run scripts/build-apk.ps1 once or create it under secrets/")
    return mapOf("file" to ks, "storePass" to "android", "alias" to "th15debug", "keyPass" to "android")
}

android {
    namespace = "com.zun.th15"
    compileSdk = 36
    ndkVersion = "27.1.12297006"

    defaultConfig {
        applicationId = "com.zun.th15"
        minSdk = minSdkLevel
        targetSdk = 36
        versionCode = (prop("th15.versionCode") ?: "10010").toInt()
        versionName = appVersion
        ndk { abiFilters += abiList }
        externalNativeBuild { ndkBuild { } }
    }

    externalNativeBuild {
        ndkBuild { path = file("src/main/jni/Android.mk") }
    }

    signingConfigs {
        create("th15") {
            val k = keyConfig()
            storeFile = k["file"] as File
            storePassword = k["storePass"] as String
            keyAlias = k["alias"] as String
            keyPassword = k["keyPass"] as String
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = doMinify
            isShrinkResources = doMinify
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("th15")
            if (appChannel != "release") applicationIdSuffix = ".$appChannel"
            buildConfigField("String", "CHANNEL", "\"$appChannel\"")
        }
        debug {
            applicationIdSuffix = ".debug"
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("th15")
            buildConfigField("String", "CHANNEL", "\"debug\"")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    sourceSets {
        getByName("main") {
            // SDL2's Java glue comes from the copied dependency, never from the
            // adjacent TH10 project at build time.
            java.srcDir(File(thirdPartyDir, "SDL2/android-project/app/src/main/java"))
            assets.srcDir(File(portDir, "localization/assets"))
        }
    }

    packaging { jniLibs { useLegacyPackaging = false } }
    androidResources { noCompress += listOf("dat", "ttc", "ogg", "wav", "png", "jpg") }
    lint { checkReleaseBuilds = false; abortOnError = false }
}

// Add the availability flags after the android block so they apply to every
// build type. The beautification gate is true only when the real archive and
// its author notice are present in the local workspace.
android.defaultConfig.buildConfigField("boolean", "BEAUTIFICATION_PACK_AVAILABLE", beautificationAvailable.toString())
android.defaultConfig.buildConfigField("boolean", "I18N_ZH_AVAILABLE", i18nZhAvailable.toString())
android.defaultConfig.buildConfigField("boolean", "I18N_EN_AVAILABLE", i18nEnAvailable.toString())

androidComponents {
    onVariants { v ->
        val cap = v.name.replaceFirstChar { it.uppercase() }
        val task = tasks.register<BundleDataAssets>("bundleDataAssets$cap") {
            files.from(bundledDataFiles())
        }
        v.sources.assets?.addGeneratedSourceDirectory(task, BundleDataAssets::outputDir)
        if (beautificationAvailable) {
            val beautyTask = tasks.register<BundleBeautificationAssets>("bundleBeautificationAssets$cap") {
                archive.set(beautificationArchive)
                notice.set(beautificationNotice)
            }
            v.sources.assets?.addGeneratedSourceDirectory(beautyTask, BundleBeautificationAssets::outputDir)
        }
    }
}

dependencies { }
