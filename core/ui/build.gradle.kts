plugins {
    id("skillforge.android.library")
    id("skillforge.android.compose")
}

android {
    namespace = "com.caiosilva.skillforge.core.ui"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:designsystem"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    coreLibraryDesugaring(libs.desugar.jdk)
}
