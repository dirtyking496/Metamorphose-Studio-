import java.net.URL
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.metamorphose.studio"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.metamorphose.studio"
        minSdk = 26
        targetSdk = 35
        versionCode = 3
        versionName = "0.3.0"
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.camera:camera-camera2:1.4.1")
    implementation("androidx.camera:camera-lifecycle:1.4.1")
    implementation("androidx.camera:camera-view:1.4.1")
    implementation("com.google.mlkit:face-detection:16.1.7")
    implementation("com.google.mediapipe:tasks-vision:0.10.21")
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.20.0")
    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-ui:1.5.1")
    implementation("androidx.media3:media3-transformer:1.5.1")
    implementation("androidx.media3:media3-effect:1.5.1")
}


val faceStylizerModels = mapOf(
    "face_stylizer_color_sketch.task" to "https://storage.googleapis.com/mediapipe-models/face_stylizer/blaze_face_stylizer/float32/latest/face_stylizer_color_sketch.task",
    "face_stylizer_color_ink.task" to "https://storage.googleapis.com/mediapipe-models/face_stylizer/blaze_face_stylizer/float32/latest/face_stylizer_color_ink.task",
    "face_stylizer_oil_painting.task" to "https://storage.googleapis.com/mediapipe-models/face_stylizer/blaze_face_stylizer/float32/latest/face_stylizer_oil_painting.task"
)
val downloadFaceStylizerModels by tasks.registering {
    val targets = faceStylizerModels.keys.map { layout.projectDirectory.file("src/main/assets/$it") }
    outputs.files(targets)
    doLast {
        faceStylizerModels.forEach { (name, source) ->
            val target = layout.projectDirectory.file("src/main/assets/$name").asFile
            if (!target.exists() || target.length() < 100_000L) {
                target.parentFile.mkdirs()
                val temporary = target.resolveSibling("$name.download")
                try {
                    URL(source).openStream().use { input ->
                        temporary.outputStream().use { output -> input.copyTo(output) }
                    }
                    check(temporary.length() >= 100_000L) { "Face Stylizer download incomplete: $name" }
                    check(temporary.renameTo(target)) { "Cannot install model asset: $name" }
                } finally { temporary.delete() }
            }
            check(target.length() >= 100_000L) { "Face Stylizer model missing or invalid: $name" }
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(target.readBytes()).joinToString("") { "%02x".format(it) }
            logger.lifecycle("Face Stylizer asset $name SHA-256 $digest")
        }
    }
}

// Fetch the official Apache-2.0 MediaPipe Face Landmarker model and verify its checksum.
val downloadFaceLandmarker by tasks.registering {
    val modelFile = layout.projectDirectory.file("src/main/assets/face_landmarker.task")
    outputs.file(modelFile)
    doLast {
        val target = modelFile.asFile
        if (!target.exists()) {
            target.parentFile.mkdirs()
            val url = URL("https://storage.googleapis.com/mediapipe-models/face_landmarker/face_landmarker/float16/1/face_landmarker.task")
            url.openStream().use { input -> target.outputStream().use { output -> input.copyTo(output) } }
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(target.readBytes()).joinToString("") { "%02x".format(it) }
        val expected = "64184e229b263107bc2b804c6625db1341ff2bb731874b0bcc2fe6544e0bc9ff"
        check(digest == expected) { "Face Landmarker model checksum mismatch: $digest" }
    }
}
tasks.named("preBuild").configure { dependsOn(downloadFaceLandmarker, downloadFaceStylizerModels) }
