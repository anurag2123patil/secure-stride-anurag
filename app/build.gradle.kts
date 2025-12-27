plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)

}
android {
    namespace = "com.example.womensafety"
    compileSdk = 34
    packagingOptions {
        resources {
            excludes += setOf("META-INF/DEPENDENCIES")
        }
    }


    defaultConfig {
        applicationId = "com.example.womensafety"
        minSdk = 24
        targetSdk = 34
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {


    implementation(libs.play.services.auth.v2070)
    implementation(libs.google.api.client.android.v220)
    implementation(libs.google.api.services.drive)
    implementation("com.google.android.gms:play-services-maps:19.0.0")
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")


    // Google Sign-In for authentication
    implementation(libs.play.services.auth)

    // Google Drive API client library
    implementation(libs.google.api.client.android)
    implementation(libs.google.api.client.gson)

    // Google HTTP Client
    implementation(libs.google.http.client.gson)

    implementation (libs.google.api.client.android.v1332)
    implementation (libs.google.http.client.gson.v1433)
    implementation (libs.google.auth.library.oauth2.http)
    implementation (libs.google.api.services.oauth2)
    implementation("androidx.credentials:credentials:1.2.2")
    implementation("androidx.credentials:credentials-play-services-auth:1.2.2")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.0")
    implementation(libs.appcompat)
    implementation(libs.play.services.location)

    implementation (libs.firebase.auth.v2105)
    implementation (libs.firebase.firestore)

    implementation (libs.appcompat.v140)
   
    implementation (libs.material.v150)
    implementation (libs.drawerlayout)
    implementation (libs.material.v161)
    implementation (libs.appcompat.v150)

    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.9.1")

    implementation("com.squareup.okhttp3:okhttp:4.9.1")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation(libs.firebase.bom)
        
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.database)
    implementation(libs.firebase.storage)
    implementation(libs.foundation.android)
    implementation(libs.play.services.maps)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

}