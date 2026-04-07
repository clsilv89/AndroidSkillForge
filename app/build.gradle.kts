plugins {
    id("skillforge.android.application")
    id("skillforge.android.compose")
    id("skillforge.android.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.caiosilva.skillforge"

    defaultConfig {
        applicationId = "com.caiosilva.skillforge"
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))
    implementation(project(":feature:home"))
    implementation(project(":feature:challenges"))

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.navigation.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.serialization.json)
    implementation(libs.hilt.navigation.compose)
    coreLibraryDesugaring(libs.desugar.jdk)
}
