plugins {
    id("com.android.application")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.alienai.aivoiceassistant"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.alienai.aivoiceassistant"
        minSdk = 24
        targetSdk = 34
        versionCode = 25
        versionName = "1.3.3"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
//            isShrinkResources = true
//            isDebuggable = false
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
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.navigation:navigation-fragment:2.7.7")
    implementation("androidx.navigation:navigation-ui:2.7.7")
    implementation("com.google.firebase:firebase-analytics:21.5.1")
    implementation("com.google.firebase:firebase-messaging:23.4.1")
    implementation("com.google.firebase:firebase-inappmessaging-display:20.4.0")
    implementation("com.google.firebase:firebase-database:20.3.1")
    //    implementation("com.google.firebase:firebase-ml-vision:24.1.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")

    // Microsoft azure speech recognition api sdk
    implementation("com.microsoft.cognitiveservices.speech:client-sdk:1.34.1")

    // lottie animation sdk
    implementation ("com.airbnb.android:lottie:6.3.0")

    // for http requests and more...
    implementation ("com.squareup.okhttp3:okhttp:4.9.3")
    implementation ("com.google.code.gson:gson:2.10")
    implementation ("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation ("com.fasterxml.jackson.core:jackson-annotations:2.11.3")
    implementation ("com.fasterxml.jackson.core:jackson-databind:2.11.3")
    implementation ("com.squareup.retrofit2:retrofit:2.9.0")
    implementation ("com.squareup.retrofit2:converter-jackson:2.9.0")
    implementation ("com.squareup.retrofit2:adapter-rxjava2:2.9.0")
    annotationProcessor ("org.projectlombok:lombok:1.18.24")
    annotationProcessor ("org.projectlombok:lombok:1.18.24")
    annotationProcessor ("org.projectlombok:lombok:1.18.24")

    implementation ("de.hdodenhof:circleimageview:3.1.0")

    // sdp library for better UI responsiveness on various devices
    implementation ("com.intuit.sdp:sdp-android:1.1.0")

    // google play billing
    // subscription
    implementation ("com.android.billingclient:billing:6.2.0")
    implementation ("com.anjlab.android.iab.v3:library:2.0.3")
    // in app purchases
    implementation ("com.github.akshaaatt:Google-IAP:1.2.5")
    // Picasso for loading images online by url
    implementation ("com.squareup.picasso:picasso:2.71828")
    // fb ads sdk
    implementation ("com.facebook.android:audience-network-sdk:6.16.0")
    // unity ads sdk
    implementation ("com.unity3d.ads:unity-ads:4.7.0")

    // more classes
    implementation ("com.facebook.infer.annotation:infer-annotation:0.18.0")

}