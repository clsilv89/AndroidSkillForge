plugins {
    id("skillforge.android.library")
}

android {
    namespace = "com.caiosilva.skillforge.core.model"
}

dependencies {
    implementation(libs.coroutines.core)
    coreLibraryDesugaring(libs.desugar.jdk)
}
