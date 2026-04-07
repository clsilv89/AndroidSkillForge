plugins {
    id("skillforge.android.library")
    id("skillforge.android.compose")
}

android {
    namespace = "com.caiosilva.skillforge.core.designsystem"
}

dependencies {
    api(platform(libs.compose.bom))
    api(libs.compose.ui)
    api(libs.compose.ui.graphics)
    api(libs.compose.ui.tooling.preview)
    api(libs.compose.material3)
    api(libs.compose.material.icons)
    api(libs.compose.animation)
    api(libs.compose.foundation)
    debugApi(libs.compose.ui.tooling)
    coreLibraryDesugaring(libs.desugar.jdk)
}
