
plugins {
    alias(libs.plugins.android.application) apply false

    id("com.google.gms.google-services") version "4.4.4" apply false

    id("com.google.devtools.ksp") version "2.2.10-2.0.2" apply false

    id("com.google.dagger.hilt.android") version "2.59.1" apply false
}
