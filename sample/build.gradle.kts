plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.yalantis.ucrop.sample"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.yalantis.ucrop.sample"
        minSdk = 23
        targetSdk = 36
        versionCode = 16
        versionName = "1.2.9"
    }

    flavorDimensions += "default"
    productFlavors {
        create("activity") {
            dimension = "default"
            buildConfigField("int", "RequestMode", "1")
        }
        create("fragment") {
            dimension = "default"
            buildConfigField("int", "RequestMode", "2")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    lint {
        abortOnError = false
    }
}

dependencies {
    implementation(project(":ucrop"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.okhttp)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
