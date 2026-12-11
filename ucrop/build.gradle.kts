plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
    jacoco
    alias(libs.plugins.cyclonedx)
}

/** Maven coordinates for JitPack. The version is raised here for releases (see the ucrop-git-flow skill). */
val publishGroupId = "com.github.jens-muenker"
val publishArtifactId = "ucropnedit"
val publishVersion = "5.0.2-SNAPSHOT"

android {
    namespace = "com.yalantis.ucrop"
    compileSdk = 37

    defaultConfig {
        minSdk = 23
        consumerProguardFiles("proguard-consumer-rules.pro")
        vectorDrawables.useSupportLibrary = true
        aarMetadata {
            minCompileSdk = 23
        }
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-consumer-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    resourcePrefix = "ucrop_"

    buildFeatures {
        compose = true
    }

    lint {
        abortOnError = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
        }
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

kotlin {
    explicitApi()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.exifinterface)
    implementation(libs.okhttp)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.androidx.test.core.ktx)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
}

afterEvaluate {
    publishing {
        publications {
            register<MavenPublication>("release") {
                groupId = publishGroupId
                artifactId = publishArtifactId
                version = publishVersion
                from(components["release"])

                pom {
                    name = publishArtifactId
                    description = "Image Cropping + Editing Library for Android"
                    url = "https://github.com/jens-muenker/uCrop-n-Edit"
                    licenses {
                        license {
                            name = "The Apache License, Version 2.0"
                            url = "https://www.apache.org/licenses/LICENSE-2.0.txt"
                        }
                    }
                    developers {
                        developer {
                            name = "Martin Anderson"
                            email = "martins.andersons@hotmail.com"
                        }
                        developer {
                            name = "Jens Münker"
                            email = "kontakt@jens-muenker-it-solutions.de"
                        }
                    }
                    scm {
                        connection = "scm:git:github.com/jens-muenker/uCrop-n-Edit.git"
                        developerConnection = "scm:git:ssh://github.com/jens-muenker/uCrop-n-Edit.git"
                        url = "https://github.com/jens-muenker/uCrop-n-Edit/tree/main"
                    }
                }
            }
        }
    }
}

// The SBOM describes what consumers of the library receive. Test and lint tooling is not shipped and would
// otherwise make the vulnerability scan fail on libraries no app ever gets.
tasks.withType<org.cyclonedx.gradle.CyclonedxDirectTask>().configureEach {
    includeConfigs = listOf("releaseRuntimeClasspath")
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

// Robolectric loads classes through its own class loaders, so classes without a source location must be instrumented too.
tasks.withType<Test>().configureEach {
    extensions.configure<JacocoTaskExtension> {
        isIncludeNoLocationClasses = true
        excludes = listOf("jdk.internal.*")
    }
}

/** Classes that do not count towards coverage: generated code, previews and pure device code. */
val coverageExcludes =
    listOf(
        "**/R.class",
        "**/R$*.class",
        "**/BuildConfig.*",
        "**/*ComposableSingletons*",
        "**/*PreviewKt*",
        // EGL can only be tested on a real device with a GPU.
        "**/util/EglUtils*",
    )

val coverageClasses =
    files(
        fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) { exclude(coverageExcludes) },
        fileTree(layout.buildDirectory.dir("intermediates/javac/debug/compileDebugJavaWithJavac/classes")) { exclude(coverageExcludes) },
    )
val coverageData = fileTree(layout.buildDirectory) { include("outputs/unit_test_code_coverage/debugUnitTest/*.exec", "jacoco/testDebugUnitTest.exec") }

tasks.register<JacocoReport>("jacocoTestReport") {
    group = "verification"
    description = "Creates the unit test coverage report (HTML and XML)."
    dependsOn("testDebugUnitTest")
    classDirectories.setFrom(coverageClasses)
    executionData.setFrom(coverageData)
    reports {
        html.required = true
        xml.required = true
    }
}

tasks.register<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    group = "verification"
    description = "Fails the build if the line coverage of the unit tests is below 80 %."
    dependsOn("testDebugUnitTest")
    classDirectories.setFrom(coverageClasses)
    executionData.setFrom(coverageData)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}
