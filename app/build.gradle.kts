import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// バージョンはここと version.json で管理する（versionCode は毎回 1 ずつ増やす）
val appVersionName = "1.0.0"
val appVersionCode = 2

// 署名：固定キーストア signing/m3u.keystore を毎回使う（同じキーなので上書き更新できる）
val keystoreFile = rootProject.file("signing/m3u.keystore")
val keystoreProps = Properties().apply {
    val f = rootProject.file("signing/keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "jp.urushihara.m3u"
    compileSdk = 35

    defaultConfig {
        applicationId = "jp.urushihara.m3u"
        minSdk = 26
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName
    }

    signingConfigs {
        create("fixed") {
            storeFile = keystoreFile
            storePassword = keystoreProps.getProperty("storePassword")
            keyAlias = keystoreProps.getProperty("keyAlias")
            keyPassword = keystoreProps.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("fixed")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

// 外部ライブラリは使わない
dependencies {
}
