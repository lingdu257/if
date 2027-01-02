plugins { id("com.android.application") }
android {
    namespace = "top.jianpushibie.hymnstudio.nativeqa"
    compileSdk = 36
    defaultConfig {
        applicationId = "top.jianpushibie.hymnstudio.nativeqa"
        minSdk = 24
        targetSdk = 36
        versionCode = 3
        versionName = "0.3.0-P03B-lab"
        val sha = providers.environmentVariable("GITHUB_SHA").orNull
            ?.takeIf { it.matches(Regex("[0-9a-f]{40}")) } ?: "local"
        buildConfigField("String","LAB_COMMIT", "\"$sha\"")
    }
    buildFeatures { buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildTypes {
        debug { isDebuggable = true }
        // No release credentials or release tasks in the lab CI.
        release { isMinifyEnabled = false }
    }
}
kotlin { compilerOptions { jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17 } }
dependencies { testImplementation("junit:junit:4.13.2") }
