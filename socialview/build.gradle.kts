plugins {
    id("com.android.library")
    checkstyle
    jacoco
    id("maven-publish")
}

val releaseGroup: String = "com.example"
val releaseArtifact: String = "myLibrary"

android {
    namespace = "$releaseGroup.$releaseArtifact"
    testNamespace = "$namespace.test"
    compileSdk = 33 // Specify the compile SDK version here
    defaultConfig {
        minSdk = 21 // Specify the minimum SDK version here
        targetSdk = 33 // Specify the target SDK version here
    }
    buildFeatures.buildConfig = false
    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    checkstyle("com.puppycrawl.tools:checkstyle:8.36")
    implementation("androidx.appcompat:appcompat:1.3.1")
    testImplementation("androidx.test:core:1.4.0")
}

tasks {
    withType<Test> {
        configure<JacocoTaskExtension> {
            isIncludeNoLocationClasses = true
            excludes = listOf("jdk.internal.*")
        }
    }

    register<JacocoReport>("jacocoTestReport") {
        dependsOn("testDebugUnitTest")

        reports {
            xml.required.set(true)
            html.required.set(true)
        }

        val fileFilter = listOf(
            "**/R.class", "**/R\$*.class", "**/BuildConfig.*",
            "**/Manifest*.*", "**/*Test*.*", "android/**/*.*"
        )

        val debugTree =
            fileTree("dir" to "$buildDir/intermediates/javac/debug", "excludes" to fileFilter)

        val mainSrc = "$projectDir/src/main/java"

        sourceDirectories.setFrom(mainSrc)
        classDirectories.setFrom(debugTree)

        executionData.setFrom(
            fileTree(
                "dir" to buildDir,
                "includes" to listOf("jacoco/testDebugUnitTest.exec")
            )
        )
    }
}


//plugins {
//    id("com.android.library")
//    checkstyle
//    jacoco
//    id("maven-publish")
//}
//
//val releaseGroup: String = "com.example"
//val releaseArtifact: String = "myLibrary"
//
//android {
//    namespace = "$releaseGroup.$releaseArtifact"
//    testNamespace = "$namespace.test"
//    compileSdk = 33 // Specify the compile SDK version here
//    defaultConfig {
//        minSdk = 21 // Specify the minimum SDK version here
//        targetSdk = 33 // Specify the target SDK version here
//    }
//    buildFeatures.buildConfig = false
//    testOptions.unitTests.isIncludeAndroidResources = true
//}
//
//dependencies {
//    checkstyle("com.puppycrawl.tools:checkstyle:8.36")
//    implementation("androidx.appcompat:appcompat:1.3.1")
//    testImplementation("androidx.test:core:1.4.0")
//    testImplementation("junit:junit:4.13.2")
//    testImplementation("com.google.truth:truth:1.1.3")
//    testImplementation("org.robolectric:robolectric:4.8.1")
//}
//
//tasks {
//    withType<Test> {
//        configure<JacocoTaskExtension> {
//            isIncludeNoLocationClasses = true
//            excludes = listOf("jdk.internal.*")
//        }
//    }
//
//    register<JacocoReport>("jacocoTestReport") {
//        dependsOn("testDebugUnitTest")
//
//        reports {
//            xml.required.set(true)
//            html.required.set(true)
//        }
//
//        val fileFilter = listOf(
//                "**/R.class", "**/R\$*.class", "**/BuildConfig.*",
//                "**/Manifest*.*", "**/*Test*.*", "android/**/*.*"
//        )
//
//        val debugTree =
//                fileTree("dir" to "$buildDir/intermediates/javac/debug", "excludes" to fileFilter)
//
//        val mainSrc = "$projectDir/src/main/java"
//
//        sourceDirectories.setFrom(mainSrc)
//        classDirectories.setFrom(debugTree)
//
//        executionData.setFrom(
//                fileTree(
//                        "dir" to buildDir,
//                        "includes" to listOf("jacoco/testDebugUnitTest.exec")
//                )
//        )
//    }
//}
