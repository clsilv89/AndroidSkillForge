plugins {
    id("skillforge.android.library")
    id("skillforge.android.compose")
    id("skillforge.android.hilt")
}

android {
    namespace = "com.caiosilva.skillforge.feature.home"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    implementation(libs.compose.foundation)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.hilt.navigation.compose)
    coreLibraryDesugaring(libs.desugar.jdk)
}
