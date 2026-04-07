plugins {
    id("skillforge.android.library")
    id("skillforge.android.hilt")
}

android {
    namespace = "com.caiosilva.skillforge.core.data"
}

dependencies {
    implementation(project(":core:model"))
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)
    coreLibraryDesugaring(libs.desugar.jdk)
}
