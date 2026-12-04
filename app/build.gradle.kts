import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
}

// ข้อมูลลงนามอ่านจาก keystore.properties (ห้ามเอาเข้า repo) หรือ environment variable — ถ้าไม่มี release จะไม่ลงนาม
val signingProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun signingValue(key: String, env: String) = signingProps.getProperty(key) ?: System.getenv(env)
// เปิดใช้ Firebase เฉพาะเมื่อวาง google-services.json แล้ว (ไม่มี = ใช้เก็บในเครื่องอย่างเดียว)
if (file("google-services.json").exists()) apply(plugin = "com.google.gms.google-services")

android {
    namespace = "com.siwanonts.apphub"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.siwanonts.apphub"
        minSdk = 29
        targetSdk = 36
        versionCode = 3
        versionName = "0.1.2"
    }
    signingConfigs {
        val storePath = signingValue("storeFile", "APPHUB_STORE_FILE")
        if (storePath != null) create("release") {
            storeFile = rootProject.file(storePath)
            storePassword = signingValue("storePassword", "APPHUB_STORE_PASSWORD")
            keyAlias = signingValue("keyAlias", "APPHUB_KEY_ALIAS")
            keyPassword = signingValue("keyPassword", "APPHUB_KEY_PASSWORD")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    defaultConfig {
        buildConfigField("boolean", "FIREBASE", file("google-services.json").exists().toString())
        // Web client ID (OAuth) ของ Firebase project สำหรับ Google Sign-in — ใส่ใน local.properties: webClientId=...
        buildConfigField("String", "WEB_CLIENT_ID", "\"${rootProject.file("local.properties").takeIf { it.exists() }?.readLines()?.firstOrNull { it.startsWith("webClientId=") }?.substringAfter("=") ?: ""}\"")
    }
}
dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.icons)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.vm)
    implementation(libs.lifecycle.rt)
    implementation(libs.coroutines)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.credentials)
    implementation(libs.credentials.play)
    implementation(libs.googleid)
    testImplementation(libs.junit)
}
