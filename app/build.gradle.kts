// build.gradle.kts (Module: app)

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.habbittracker_03"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.habbittracker_03"
        minSdk = 25 // Targeting API 25 (Android 7.1)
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

    compileOptions {
        // Using Java 11
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11

        // 🚨 CRUCIAL FIX: Enable desugaring to support java.time.LocalDate on older devices (API < 26)
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.activity)
    implementation(libs.androidx.material3)
    // --- Core Desugaring Dependency (FIXES DATE/LOCALDATE ISSUES ON API 25) ---
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    // --- Project Dependencies ---

    // Gson library for JSON serialization/deserialization
    implementation("com.google.code.gson:gson:2.10.1")
    
    // MPAndroidChart for mood trend visualization
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    // AndroidX core & appcompat
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.activity:activity-ktx:1.9.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")

    // Compact Calendar View (Required for your XML attributes)
    implementation("com.github.sundeepk:compact-calendar-view:3.0.0")

    // RecyclerView & CardView (Used for Mood History)
    implementation("androidx.recyclerview:recyclerview:1.3.1")
    implementation("androidx.cardview:cardview:1.0.0")

    // The line below is redundant since activity-ktx is already included above
    // implementation(libs.androidx.activity)

    // Unit testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.6")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    // ... existing dependencies ...
    implementation("androidx.core:core-ktx:1.12.0")
// Use the latest stable version
}