import java.io.File
import java.security.KeyStore
import java.security.MessageDigest
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val releasePropsFile = rootProject.file("release.properties")
val releaseProps = Properties().apply {
    if (releasePropsFile.exists()) {
        releasePropsFile.inputStream().use { load(it) }
    }
}
// Android only installs an update over the existing app when the APK is signed
// with the exact same certificate. The real key is kept out of git (see
// README); if it is missing, release builds fail instead of silently shipping
// an APK that nobody can install over the installed version.
val releaseStoreFile = releaseProps.getProperty("storeFile")
    ?.takeIf { it.isNotBlank() }
    ?.let { rootProject.file(it) }
val releaseKeyPresent = releaseStoreFile?.isFile == true

val localPropsFile = rootProject.file("local.properties")
val localProps = Properties().apply {
    if (localPropsFile.exists()) {
        localPropsFile.inputStream().use { load(it) }
    }
}
val apkOutputDir = localProps.getProperty("apk.output.dir")
if (!apkOutputDir.isNullOrBlank()) {
    val copyApkTask = tasks.register("copyApkToOutputDir") {
        doLast {
            val srcDir = layout.buildDirectory.dir("outputs/apk").get().asFile
            if (srcDir.exists()) {
                val destDir = File(apkOutputDir)
                destDir.mkdirs()
                srcDir.listFiles()?.forEach { variantDir ->
                    if (variantDir.isDirectory) {
                        variantDir.copyRecursively(destDir, overwrite = true)
                    }
                }
                srcDir.deleteRecursively()
            }
        }
    }
    tasks.configureEach {
        if (name == "assembleDebug" || name == "assembleRelease") {
            finalizedBy(copyApkTask)
        }
    }
}

android {
    namespace = "com.example.musicplayer"
    compileSdk = 36

    defaultConfig {
        // UPDATE CONTRACT — do not break:
        //   same applicationId + same signing certificate + minSdk not raised
        //   + versionCode strictly greater than the installed build.
        // Any of these changing means Android rejects the APK with "App not
        // installed as package conflicts with an existing package", and users
        // have to uninstall (losing their data). The signing key is checked by
        // verifyUpdateIdentity below; applicationId, minSdk and versionCode are
        // checked there as well. Never add an applicationIdSuffix.
        applicationId = "com.vzt.sonora"
        minSdk = 31
        targetSdk = 35
        // 46 > 8 (last published 1.2) and > 43 (last local 1.3 build). Raise it
        // for every build that leaves this machine.
        versionCode = 48
        versionName = "1.4"
    }

    signingConfigs {
        // Signed with the original Sonora release key (release.properties +
        // release.keystore). Never add a debug fallback here — shipping a build
        // signed with any other key is exactly how "App not installed as
        // package conflicts with an existing package" happens.
        if (releaseKeyPresent) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = releaseProps.getProperty("storePassword")
                keyAlias = releaseProps.getProperty("keyAlias")
                keyPassword = releaseProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Local testing only: this APK cannot be installed over a release
            // build (different certificate). Never distribute it.
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = false
            // No fallback. If the real key is missing this is null and
            // verifyUpdateIdentity fails before anything is packaged.
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

// Reads the signing certificate out of the keystore so the build can compare it
// with the certificate of the installed app. l10n: keep the messages actionable.
fun certificateSha256(store: File, storePassword: String, alias: String): String {
    fun open(type: String): KeyStore = KeyStore.getInstance(type).apply {
        store.inputStream().use { load(it, storePassword.toCharArray()) }
    }
    val keyStore = try {
        open("PKCS12")
    } catch (pkcs12: Exception) {
        try {
            open("JKS")
        } catch (_: Exception) {
            throw GradleException(
                "Cannot open ${store.name} as PKCS12 or JKS. " +
                    "Check storePassword/keyAlias in release.properties (PKCS12: ${pkcs12.message})."
            )
        }
    }
    val certificate = keyStore.getCertificate(alias)
        ?: throw GradleException("Key alias '$alias' does not exist in ${store.name}.")
    return MessageDigest.getInstance("SHA-256")
        .digest(certificate.encoded)
        .joinToString(":") { (it.toInt() and 0xFF).toString(16).uppercase().padStart(2, '0') }
}

// Fails the release build BEFORE packaging when the APK would not install over
// the current Sonora build. This is the guard that prevents "App not installed
// as package conflicts with an existing package" from ever being shipped.
val verifyUpdateIdentity = tasks.register("verifyUpdateIdentity") {
    group = "verification"
    description = "Fails release builds that cannot be installed over the existing Sonora app."
    doLast {
        val expectedAppId = "com.vzt.sonora"
        val publishedVersionCode = providers.gradleProperty("sonora.lastPublishedVersionCode")
            .orNull?.toIntOrNull()
            ?: throw GradleException("sonora.lastPublishedVersionCode is missing in gradle.properties.")
        val expectedSigner = providers.gradleProperty("sonora.expectedCertSha256")
            .orNull?.trim()?.takeIf { it.isNotBlank() }
            ?: throw GradleException("sonora.expectedCertSha256 is missing in gradle.properties.")

        val appId = android.defaultConfig.applicationId
        check(appId == expectedAppId) {
            "applicationId changed ($appId). It must stay $expectedAppId, otherwise the update installs as a new app."
        }
        val minSdk = android.defaultConfig.minSdk
        check(minSdk == 31) {
            "minSdk changed ($minSdk). Raising it blocks updates for users still on Android 8.0."
        }
        val code = android.defaultConfig.versionCode ?: 0
        check(code > publishedVersionCode) {
            "versionCode=$code is not greater than the published $publishedVersionCode. " +
                "Android rejects equal/lower version codes as a package conflict. Bump versionCode."
        }

        val keyFile = releaseStoreFile
        check(keyFile != null && keyFile.isFile) {
            """
            |Release signing key is missing.
            |
            |release.properties must exist and point to release.keystore. The key that
            |signed the installed 1.2 build is on the phone, in the Code On The Go project:
            |
            |  /storage/emulated/0/CodeOnTheGoProjects/Sonora/release.keystore
            |  /storage/emulated/0/CodeOnTheGoProjects/Sonora/release.properties
            |
            |Copy both files to the repository root. Do NOT generate a new key: an APK
            |signed with a different key cannot update the installed app.
            """.trimMargin()
        }
        val storePassword = releaseProps.getProperty("storePassword")
        val keyAlias = releaseProps.getProperty("keyAlias")
        check(!storePassword.isNullOrBlank() && !keyAlias.isNullOrBlank()) {
            "release.properties is incomplete: storePassword and keyAlias are required."
        }

        val actualSigner = certificateSha256(keyFile, storePassword, keyAlias)
        check(actualSigner.equals(expectedSigner, ignoreCase = true)) {
            """
            |Signing key mismatch - this APK would not update the installed app.
            |
            |  installed app certificate: $expectedSigner
            |  this build certificate:    $actualSigner
            |
            |Android only installs an update signed with the same certificate. The
            |installed 1.2 build was signed by the original release key, which is kept
            |on the phone:
            |
            |  /storage/emulated/0/CodeOnTheGoProjects/Sonora/release.keystore
            |  /storage/emulated/0/CodeOnTheGoProjects/Sonora/release.properties
            |
            |Copy both files to the repository root and rebuild. Never switch the
            |signing key: that forces every user to uninstall and lose their data.
            """.trimMargin()
        }
        logger.lifecycle(
            "Update identity OK: package=$appId, versionCode=$code, signer SHA-256=$actualSigner"
        )
    }
}
tasks.configureEach {
    if (name == "assembleRelease" || name == "bundleRelease" || name == "preReleaseBuild") {
        dependsOn(verifyUpdateIdentity)
    }
}

dependencies {
    implementation("dev.chrisbanes.haze:haze:1.7.2")
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3:1.3.1")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.3")

    val lifecycleVersion = "2.9.4"
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:$lifecycleVersion")
    implementation("androidx.lifecycle:lifecycle-common-jvm:$lifecycleVersion")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycleVersion")

    val media3Version = "1.4.1"
    implementation("androidx.media3:media3-exoplayer:$media3Version")
    implementation("androidx.media3:media3-session:$media3Version")
    implementation("androidx.media3:media3-ui:$media3Version")

    implementation("androidx.palette:palette-ktx:1.0.0")
    implementation("io.coil-kt:coil-compose:2.7.0")

    testImplementation("junit:junit:4.13.2")
}

configurations.all {
    resolutionStrategy {
        force(
            "androidx.lifecycle:lifecycle-runtime-ktx:2.9.4",
            "androidx.lifecycle:lifecycle-runtime-android:2.9.4",
            "androidx.lifecycle:lifecycle-common:2.9.4",
            "androidx.lifecycle:lifecycle-common-jvm:2.9.4",
            "androidx.lifecycle:lifecycle-viewmodel:2.9.4",
            "androidx.lifecycle:lifecycle-viewmodel-android:2.9.4",
            "androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4",
            "androidx.lifecycle:lifecycle-livedata-core:2.9.4",
            "androidx.lifecycle:lifecycle-viewmodel-savedstate:2.9.4",
            "androidx.lifecycle:lifecycle-viewmodel-savedstate-android:2.9.4"
        )
    }
}
