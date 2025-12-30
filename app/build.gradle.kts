plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
    id("dagger.hilt.android.plugin")
}

android {
    namespace = "com.fenghaohao.a202305100107.finance"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.fenghaohao.a202305100107.finance"
        minSdk = 21
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        javaCompileOptions {
            annotationProcessorOptions {
                arguments += mapOf(
                    "room.incremental" to "true",
                    "dagger.formatGeneratedSource" to "ENABLED"
                )
            }
        }
    }

    buildFeatures {
        viewBinding = true
        dataBinding = true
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

    // 保留你原有的Java 11编译配置
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        // 保留你原有的Kotlin JVM 11配置
        jvmTarget = "11"
        freeCompilerArgs = listOf(
            "-Xjvm-default=all",
            "-Xskip-prerelease-check"
        )
    }

    // Kapt配置
    kapt {
        correctErrorTypes = true
        strictMode = false
        javacOptions {
            option("-source", "11")
            option("-target", "11")
            option("-Xmx2048m")
        }
    }
}

dependencies {
    // Java 11兼容库（保留）
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    // Android基础库（保留）
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

    // Navigation组件（保留）
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.7")

    // 网络请求（保留）
    val retrofitVersion = "2.9.0"
    implementation("com.squareup.retrofit2:retrofit:$retrofitVersion")
    implementation("com.squareup.retrofit2:converter-gson:$retrofitVersion")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // 图片加载与压缩（保留）
    implementation("com.github.bumptech.glide:glide:4.16.0")
    kapt("com.github.bumptech.glide:compiler:4.16.0")
    implementation("id.zelory:compressor:3.0.1")

    // 图片选择器（保留）
    implementation("com.github.dhaval2404:imagepicker:2.1")

    // 权限管理（保留）
    implementation("com.guolindev.permissionx:permissionx:1.7.1")

    // 高德地图SDK（保留）
    implementation("com.amap.api:location:6.4.1")
    implementation("com.amap.api:map2d:6.0.0")
    implementation("com.amap.api:search:9.5.0")

    // JSON解析（保留）
    implementation("com.google.code.gson:gson:2.10.1")

    // Hilt依赖注入（版本统一）
    // 使用 Hilt 2.44 与 Kotlin 1.9.0 兼容
    implementation("com.google.dagger:hilt-android:2.44")
    kapt("com.google.dagger:hilt-compiler:2.44")
    // androidx.hilt 用于 ViewModel 支持（与 Hilt 2.44 兼容）
    implementation("androidx.hilt:hilt-lifecycle-viewmodel:1.0.0-alpha03")
    kapt("androidx.hilt:hilt-compiler:1.0.0-alpha03")

    // Kotlin协程（保留）
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")

    // Lifecycle生命周期组件（保留）
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")

    // 数据存储（保留）
    implementation("androidx.datastore:datastore-preferences:1.0.0")

    // Room数据库（保留）
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    kapt("androidx.room:room-compiler:$roomVersion")
}

// 保留你原有的Kotlin编译任务配置
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    kotlinOptions {
        jvmTarget = "11"
        freeCompilerArgs = listOf(
            "-Xjvm-default=all",
            "-Xskip-prerelease-check"
        )
    }
}