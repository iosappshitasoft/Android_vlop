val releaseGroup: String by project
val releaseArtifact: String by project

plugins {
    id("com.android.library")
    id("checkstyle")
    id("jacoco")
    id("com.vanniktech.maven.publish.base") version "0.25.3"
}


android {
    namespace = "$releaseGroup.$releaseArtifact.autocomplete"
    testNamespace = "$namespace.test"
    buildFeatures.buildConfig = false
    testOptions.unitTests.isIncludeAndroidResources = true
    compileSdk = 33 // Specify the compile SDK version here
    defaultConfig {
        minSdk = 21 // Specify the minimum SDK version here
        targetSdk = 33 // Specify the target SDK version here
    }
}

dependencies {
    checkstyle(libs.rulebook.checkstyle)

    api(project(":$releaseArtifact"))
    implementation(libs.androidx.appcompat)
    implementation(libs.picasso)

    testImplementation(libs.bundles.androidx.test)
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
//    id("checkstyle")
//    id("jacoco")
//    id("com.vanniktech.maven.publish.base") version "0.25.3"
//}
//
//
//android {
//    namespace = "com.app.alhawanajd"
//    testNamespace = "$namespace.test"
//    buildFeatures.buildConfig = false
//    testOptions.unitTests.isIncludeAndroidResources = true
//    compileSdk = 33 // Specify the compile SDK version here
//    defaultConfig {
//        minSdk = 21 // Specify the minimum SDK version here
//        targetSdk = 33 // Specify the target SDK version here
//    }
//}
//
//dependencies {
//    checkstyle(libs.rulebook.checkstyle)
//
////    api(project(":$releaseArtifact"))
//    implementation(libs.androidx.appcompat)
//    implementation(libs.picasso)
////    implementation((project)':socialview')
//
//    implementation(project(":socialview"))
//
//    testImplementation(libs.bundles.androidx.test)
//}
//
//tasks {
//    withType<Test> {
//        configure<JacocoTaskExtension> {
//            isIncludeNoLocationClasses = true
//            excludes = listOf("jdk.internal.*")
//        }
//    }
//    register<JacocoReport>("jacocoTestReport") {
//        dependsOn("testDebugUnitTest")
//        reports {
//            xml.required.set(true)
//            html.required.set(true)
//        }
//        val fileFilter = listOf(
//            "**/R.class", "**/R\$*.class", "**/BuildConfig.*",
//            "**/Manifest*.*", "**/*Test*.*", "android/**/*.*"
//        )
//        val debugTree =
//            fileTree("dir" to "$buildDir/intermediates/javac/debug", "excludes" to fileFilter)
//        val mainSrc = "$projectDir/src/main/java"
//        sourceDirectories.setFrom(mainSrc)
//        classDirectories.setFrom(debugTree)
//        executionData.setFrom(
//            fileTree(
//                "dir" to buildDir,
//                "includes" to listOf("jacoco/testDebugUnitTest.exec")
//            )
//        )
//    }
//}
