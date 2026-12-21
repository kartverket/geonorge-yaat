plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ktlint)
    alias(ktorLibs.plugins.ktor)
}

group = "no.kartverket.geonorge.yaat"
version = "1.0.0-SNAPSHOT"

application {
    mainClass = "no.kartverket.geonorge.yaat.MainKt"
}

kotlin {
    jvmToolchain(25)

    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
        optIn.add("io.ktor.util.ExperimentalKtorApi")
    }
}

ktor {
    fatJar {
        archiveFileName.set("application.jar")
    }
    openApi {
        enabled = true
        // Inference duplicates parameters that are also documented in comments, so routes are documented explicitly.
        codeInferenceEnabled = false
    }
}

tasks.test {
    testLogging {
        events("passed", "skipped", "failed")
    }
}

dependencies {

    implementation(ktorLibs.server.core)
    implementation(ktorLibs.server.netty)
    implementation(ktorLibs.server.contentNegotiation)
    implementation(ktorLibs.server.statusPages)
    implementation(ktorLibs.server.swagger)
    implementation(ktorLibs.server.routingOpenapi)
    implementation(ktorLibs.serialization.kotlinx.json)

    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.hikari)
    implementation(libs.postgresql)
    implementation(libs.flyway.core)
    runtimeOnly(libs.flyway.postgresql)
    runtimeOnly(libs.logback.classic)

    testImplementation(kotlin("test"))
    testImplementation(ktorLibs.server.testHost)
    testImplementation(ktorLibs.client.mock)
    testImplementation(libs.testcontainers.postgresql)
}
