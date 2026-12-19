// Same AGP / toolchain family as the existing TH10 port so C:\th08-toolchain's
// JDK 17, Gradle 9.8.2, SDK 36, NDK r27b and CMake 3.31 are reusable.
plugins {
    id("com.android.application") version "9.4.1" apply false
}
