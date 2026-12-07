import org.jetbrains.kotlin.gradle.dsl.JvmTarget

@Suppress("DSL_SCOPE_VIOLATION") // TODO: Remove once KTIJ-19369 is fixed
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
//    id("org.jetbrains.kotlin.android")
//    id("com.google.devtools.ksp").version(libs.versions.kspversion) // Or latest version of KSP
}

val SUPPORT_NATIVE_BUILD:String  by project
val enableCmake = "true".equals(SUPPORT_NATIVE_BUILD,true)
val SUPPORTED_ABI="arm64-v8a"
val MIN_SDK_VERSION:String by project
val NDK_VERSION:String by project
val CMAKE_VERSION:String by project

val COMPILE_SKD_VERSION:String by project
val BUILD_TOOLS_VERSION:String by project


android {
    namespace = "com.me.harris.avif"
    compileSdk = COMPILE_SKD_VERSION.toInt()
    compileSdkMinor = Integer.parseInt(libs.versions.compileSdkMinor.get())
    buildToolsVersion = BUILD_TOOLS_VERSION
    ndkVersion = NDK_VERSION


    buildFeatures {
        viewBinding = true
    }

    testOptions {
        targetSdk = libs.versions.targetSdk.get().toInt() // ✅ Correct way for specifying targetSdk for testing
    }
    lint {
        targetSdk = libs.versions.targetSdk.get().toInt() // ✅ Correct way for specifying targetSdk for linting
    }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")


        if(enableCmake){
            externalNativeBuild {
                cmake {
                    version =  CMAKE_VERSION
                    abiFilters(SUPPORTED_ABI)//只帮我打这个架构的就好了
                    cppFlags("-g -std=c++17 -frtti -fexceptions -Wno-unsafe-buffer-usage")
                    arguments("-DBUILD_SHARED_LIBS=OFF","-DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON","-DAVIF_LOCAL_DAV1D=ON","-DANDROID_PLATFORM=android-24","-DANDROID_TOOLCHAIN=clang","-DANDROID_CPP_FEATURES=rtti exceptions","-DANDROID_ARM_NEON=true","-DANDROID_STL=c++_shared")
                }
            }
            ndk {
                abiFilters.add(SUPPORTED_ABI)
            }


//        packagingOptions {
//            pickFirst "lib/arm64-v8a/*.so"
//        }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }



    if (enableCmake){
        externalNativeBuild {
            cmake {
                version = CMAKE_VERSION
//                path("vendor/libpng-1.6.37/CMakeLists.txt") // build libpng.so
                path("src/main/cpp/CMakeLists.txt") // link libpng.so with mypng.so
            }
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}

dependencies {

    implementation(libs.androidx.core.core.ktx)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat.appcompat)
    implementation(libs.google.android.material.material)
    implementation(libs.androidx.lifecycle.lifecycle.viewmodel.ktx)

    implementation (projects.awesomelib)
    implementation (projects.serviceloaderapi.serviceapi)


    testImplementation(libs.junit.junit)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.espresso.espresso.core)

    implementation(libs.androidx.lifecycle.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.lifecycle.livedata.ktx)
    implementation(libs.exoplayer.core)
    implementation(libs.exoplayer.ui)
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)
    implementation(libs.androidx.cardview.cardview)
    implementation(libs.coil.kt)
    implementation(libs.okio)
    implementation(libs.glide)
    ksp(libs.glide.ksp)
//    annotationProcessor(libs.glide.compiler)
    implementation(libs.androidx.recyclerview.recyclerview)
}
