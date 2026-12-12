plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "ir.zarb.sotooni"
    compileSdk = 35
    defaultConfig {
        applicationId = "ir.zarb.sotooni"
        minSdk = 24
        targetSdk = 35
        versionCode = 2
        versionName = "1.1"
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(project(":core"))
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
}

// فونت وزیرمتن (مجوز OFL) فقط هنگام ساخت دانلود و داخل APK قرار می‌گیرد؛ برنامه آفلاین می‌ماند.
val downloadFonts by tasks.registering {
    val dir = file("src/main/res/font")
    doLast {
        dir.mkdirs()
        listOf("Regular", "Bold").forEach { weight ->
            val target = dir.resolve("vazirmatn_${weight.lowercase()}.ttf")
            if (!target.exists()) {
                val url = "https://raw.githubusercontent.com/rastikerdar/vazirmatn/v33.003/fonts/ttf/Vazirmatn-$weight.ttf"
                val bytes = uri(url).toURL().readBytes()
                target.writeBytes(bytes)
            }
        }
    }
}
tasks.named("preBuild") { dependsOn(downloadFonts) }
