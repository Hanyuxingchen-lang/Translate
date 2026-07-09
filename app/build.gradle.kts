import com.android.build.api.dsl.DataBinding
import org.gradle.internal.impldep.bsh.commands.dir

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.example.translate"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.example.translate"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    buildFeatures {
        viewBinding = true // 启用ViewBinding

    }
    kotlinOptions {
        jvmTarget = "1.8"
    }

}


dependencies {
    // Kotlin 核心库
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.webgpu:webgpu:1.0.0-alpha03")
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.0.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    implementation ("com.tencent.mm.opensdk:wechat-sdk-android-without-mta:6.8.0")
    implementation(fileTree("libs") { include("*.jar","*.aar") })
    // RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    // Gson（解析百度翻译API）
    implementation("com.google.code.gson:gson:2.10.1")
    // 网络权限（已在Manifest中声明）
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    //新增
    // 录音权限相关
    implementation ("androidx.activity:activity:1.8.0")
    // 测试依赖
    testImplementation ("junit:junit:4.13.2")
    androidTestImplementation ("androidx.test.ext:junit:1.1.5")
    androidTestImplementation ("androidx.test.espresso:espresso-core:3.5.1")
    // 圆形头像
    implementation ("de.hdodenhof:circleimageview:3.1.0")
    // 列表
    implementation ("androidx.recyclerview:recyclerview:1.3.2")

}

