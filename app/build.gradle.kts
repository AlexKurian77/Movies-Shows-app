import java.util.Properties
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.watchmode"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.watchmode"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        val props = Properties()
        file("${rootDir}/local.properties").inputStream().use { props.load(it) }

        val watchmodeApiKey = props.getProperty("WATCHMODE_API_KEY") ?: ""
        buildConfigField("String", "WATCHMODE_API_KEY", "\"$watchmodeApiKey\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    // Retrofit + RxJava
    implementation(libs.rxjava)
    implementation(libs.rxandroid)
    implementation(libs.retrofit)
    implementation(libs.adapter.rxjava3)
    implementation(libs.converter.gson)
    implementation(libs.logging.interceptor)
    // Koin
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    // Coil for images
    implementation(libs.coil.compose)
    // Compose navigation
    implementation(libs.androidx.navigation.compose)
    // Compose placeholder shimmer (Accompanist)
    implementation(libs.accompanist.placeholder.material)

    implementation(libs.rxkotlin)
    implementation(libs.androidx.compose.material.icons.extended)
}