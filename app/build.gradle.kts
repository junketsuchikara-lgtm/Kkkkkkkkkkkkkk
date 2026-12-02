plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android { namespace = "com.Nexus.build"; compileSdk = 36; defaultConfig { applicationId = "com.Nexus.build"; minSdk = 23; targetSdk = 36; versionCode = 1; versionName = "1.0.0" }; compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 } }
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
