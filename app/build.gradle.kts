plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.room)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.deadline.app"
    buildFeatures {
        buildConfig = true
    }
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.deadline.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    testOptions { unitTests { isIncludeAndroidResources = true } }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
room {
    schemaDirectory("$projectDir/schemas")
}
dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    // Room (Java : annotationProcessor)
implementation(libs.room.runtime)
annotationProcessor(libs.room.compiler)
testImplementation(libs.room.testing)
androidTestImplementation(libs.room.testing)

// MVVM
implementation(libs.lifecycle.viewmodel)
implementation(libs.lifecycle.livedata)

// Navigation
implementation(libs.navigation.fragment)
implementation(libs.navigation.ui)

// WorkManager
implementation(libs.work.runtime)

// Firebase
implementation(platform(libs.firebase.bom))
implementation(libs.firebase.auth)
testImplementation("org.robolectric:robolectric:4.16")
testImplementation("androidx.test:core:1.7.0")
testImplementation("androidx.fragment:fragment-testing:1.8.9")
debugImplementation("androidx.fragment:fragment-testing-manifest:1.8.9")
}