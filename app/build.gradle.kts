import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // firebase google-services.json u okuyup uygulamaya bağlıyor
    alias(libs.plugins.google.services)
}

// imzalı apk için
// apk yı başka telefonlara kurmak için imza anahtarıyla imzalamak gerekiyor
// şifreler koda yazılmıyor keystore.properties dosyasından okunuyor
// bu dosya ve .jks gitignore da githuba gitmiyor
// dosya yoksa release debug anahtarıyla imzalanıyor
val imzaDosyasi = rootProject.file("keystore.properties")
val imzaBilgileri = Properties()
if (imzaDosyasi.exists()) {
    imzaDosyasi.inputStream().use { imzaBilgileri.load(it) }
}

android {
    namespace = "com.nceyda1.kitkaf"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.nceyda1.kitkaf"
        minSdk = 30
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            if (imzaDosyasi.exists()) {
                storeFile = rootProject.file(imzaBilgileri.getProperty("storeFile"))
                storePassword = imzaBilgileri.getProperty("storePassword")
                keyAlias = imzaBilgileri.getProperty("keyAlias")
                keyPassword = imzaBilgileri.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("debug")
            if (imzaDosyasi.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // ekranlar arası geçiş için
    implementation(libs.androidx.navigation.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    // BoM firebase kütüphanelerinin uyumlu sürümlerini seçiyor
    // o yüzden alttakilere sürüm yazılmıyor
    implementation(platform(libs.firebase.bom))
    // kullanıcı hesapları kayıt giriş çıkış
    implementation(libs.firebase.auth)
    // veritabanı ürünler kullanıcılar siparişler
    implementation(libs.firebase.firestore)
}