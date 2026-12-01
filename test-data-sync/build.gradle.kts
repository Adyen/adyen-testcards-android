import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    id("com.google.devtools.ksp")
    alias(libs.plugins.spotless)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    implementation(libs.jsoup)
    implementation(libs.moshi)

    ksp(libs.moshi.code.gen)

    testImplementation(libs.junit)
}

tasks.register<JavaExec>("updateTestData") {
    description = "Scrapes the Adyen docs test card and credential pages into the app's bundled test-data.json."
    group = "test data"
    mainClass = "com.adyen.testcards.sync.MainKt"
    classpath = sourceSets.main.get().runtimeClasspath
    workingDir = rootDir
    args(
        "--output",
        "app/src/main/assets/test-data.json",
        "--manual",
        "data/manual.json",
    )
    if (providers.gradleProperty("allowRemovals").isPresent) {
        args("--allow-removals")
    }
}

spotless {
    kotlin {
        target("**/*.kt")
        ktlint()
    }
    kotlinGradle {
        target("*.gradle.kts")
        ktlint()
    }
}
