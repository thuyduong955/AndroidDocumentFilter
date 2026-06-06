plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.namangarg.androiddocumentfilter"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.namangarg.androiddocumentfilter"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Ép ứng dụng chỉ sử dụng kiến trúc 32-bit (vì OpenCV 2.4.11 không hỗ trợ 64-bit)
        ndk {
            abiFilters.add("armeabi-v7a")
            abiFilters.add("x86")
        }
    }

    sourceSets {
        getByName("main") {
            // Đảm bảo Gradle tìm thấy thư viện Native
            jniLibs.srcDirs(file("../opencv/sdk/native/libs"))
        }
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":opencv"))
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
