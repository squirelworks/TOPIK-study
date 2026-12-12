import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// The study files stay in the repository data/ folder. This task copies them
// into the build directory (gitignored) so the app can read them as classpath
// resources. Nothing under data/ is duplicated into git.
val studyDataRoot = rootProject.projectDir.resolve("../../data")
val generatedStudyData = file("build/generated/topik-data")

val copyStudyData = tasks.register<Copy>("copyStudyData") {
    group = "topik"
    description = "Copy repository data/ into build/generated for the app classpath. Not committed."
    from(studyDataRoot) {
        include("nikl-standard-2017/**")
        include("krdict/glosses/**")
        include("krdict/hanja-by-word.csv")
        include("krdict/hanja-by-topik-level.csv")
        include("krdict/headwords.csv")
        include("krdict/senses.csv")
        include("nikl-learner-2003/vocabulary.csv")
        include("unihan/characters.csv")
        include("references.json")
    }
    into(generatedStudyData)
    from(rootProject.projectDir.resolve("../PRIVACY.md"))
    doFirst {
        check(studyDataRoot.resolve("nikl-standard-2017/L1/vocabulary.csv").isFile) {
            "Study data not found at ${studyDataRoot.absolutePath}. " +
                "The Gradle project is app/native and reads ../../data (the repository data/ folder)."
        }
    }
}

kotlin {
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
        jvmTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

kotlin.sourceSets.getByName("jvmMain").resources.srcDir(generatedStudyData)

android {
    namespace = "com.squirelworks.topik.shared"
    compileSdk = 37
    defaultConfig {
        minSdk = 24
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    sourceSets.getByName("main").resources.srcDir(generatedStudyData)
}

tasks.named("jvmProcessResources").configure { dependsOn(copyStudyData) }
tasks.named("preBuild").configure { dependsOn(copyStudyData) }
tasks.withType<Test>().configureEach {
    workingDir = rootProject.projectDir
}
