plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

fun prop(name: String, default: String = ""): String =
    (project.findProperty(name) as String?)?.trim().takeUnless { it.isNullOrEmpty() } ?: default

android {
    namespace = "com.uk04explore.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.uk04explore.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 2
        versionName = "1.1.0"

        // Live backend on Render (same API the website + admin use).
        // To test against a laptop backend: add  uk04.apiUrl=http://192.168.1.5:5000/api/  to gradle.properties.
        buildConfigField("String", "API_BASE_URL", "\"${prop("uk04.apiUrl", "https://uk04explore-backend-1.onrender.com/api/")}\"")
        buildConfigField("String", "WEBSITE_URL", "\"${prop("uk04.websiteUrl", "https://uk04explore.com")}\"")

        // ── Firebase push (dormant until filled) ──
        // Firebase console → Project settings → General → your Android app. Copy the 4 values into
        // gradle.properties (uk04.firebase.*). Leave empty = in-app + background-check notifications only.
        buildConfigField("String", "FIREBASE_APP_ID", "\"${prop("uk04.firebase.appId")}\"")
        buildConfigField("String", "FIREBASE_API_KEY", "\"${prop("uk04.firebase.apiKey")}\"")
        buildConfigField("String", "FIREBASE_PROJECT_ID", "\"${prop("uk04.firebase.projectId")}\"")
        buildConfigField("String", "FIREBASE_SENDER_ID", "\"${prop("uk04.firebase.senderId")}\"")
    }

    buildTypes {
        debug {
            // Debug builds now talk to the live backend too (see defaultConfig / uk04.apiUrl).
        }
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.activity:activity-compose:1.9.3")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.navigation:navigation-compose:2.8.3")

    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Background check for new trip plans (works today, no Firebase needed)
    implementation("androidx.work:work-runtime-ktx:2.9.1")

    // Firebase Cloud Messaging — compiled in, only activated when uk04.firebase.* values are set
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-messaging")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
