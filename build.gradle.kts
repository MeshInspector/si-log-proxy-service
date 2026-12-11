plugins {
    id("org.jetbrains.kotlin.jvm") version "2.0.21"
    id("org.jetbrains.kotlin.plugin.allopen") version "2.0.21"
    id("com.google.devtools.ksp") version "2.0.21-1.0.27"
    id("io.micronaut.application") version "4.6.1"
    id("com.gradleup.shadow") version "8.3.9"
    id("io.micronaut.aot") version "4.6.1"
}

version = "1.0.0"
group = "io.smileinspector.lps"

val kotlinVersion = project.properties["kotlinVersion"]
val coroutinesVersion = project.properties["coroutinesVersion"]
val newRelicVersion = project.properties["newRelicVersion"]
val kotlinDateTimeVersion = project.properties["kotlinDateTimeVersion"]
val logbackEncoderVersion = project.properties["logbackEncoderVersion"]
val jdbiVersion = project.properties["jdbiVersion"]
val testcontainersVersion = project.properties["testcontainersVersion"]
repositories {
    mavenCentral()
}

dependencies {
    ksp("io.micronaut:micronaut-http-validation")
    ksp("io.micronaut.data:micronaut-data-processor")
    ksp("io.micronaut.serde:micronaut-serde-processor")
    ksp("io.micronaut.security:micronaut-security-annotations")
    ksp("io.micronaut.openapi:micronaut-openapi")
    compileOnly("io.micronaut.openapi:micronaut-openapi-annotations")
    implementation("io.micronaut.security:micronaut-security")
    implementation("io.micronaut.security:micronaut-security-jwt")
    implementation("io.micronaut:micronaut-management")
    implementation("io.micronaut.kotlin:micronaut-kotlin-runtime")
    implementation("io.micronaut.micrometer:micronaut-micrometer-core")
    implementation("io.micronaut.micrometer:micronaut-micrometer-registry-new-relic")
    implementation("io.micronaut.serde:micronaut-serde-jackson")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:${coroutinesVersion}")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactive:${coroutinesVersion}")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-slf4j:${coroutinesVersion}")
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:${kotlinDateTimeVersion}")
    implementation("io.micronaut:micronaut-http-client")
    implementation("io.micronaut.validation:micronaut-validation")
    implementation("io.micronaut:micronaut-http-validation")
    implementation("net.logstash.logback:logstash-logback-encoder:${logbackEncoderVersion}")
    implementation("io.micronaut:micronaut-retry")
    implementation("io.micronaut.data:micronaut-data-jdbc")
    implementation("io.micronaut.flyway:micronaut-flyway")
    implementation("io.micronaut.sql:micronaut-jdbc-hikari")
    runtimeOnly("org.postgresql:postgresql")
    runtimeOnly("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.yaml:snakeyaml")
    runtimeOnly("ch.qos.logback:logback-classic")
    runtimeOnly("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jdbi:jdbi3-core:${jdbiVersion}")
    implementation("org.jdbi:jdbi3-kotlin:${jdbiVersion}")
    testImplementation("org.testcontainers:testcontainers:${testcontainersVersion}")
    testImplementation("org.testcontainers:postgresql:${testcontainersVersion}")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:${coroutinesVersion}")
    testImplementation("ch.qos.logback:logback-classic")
}


application {
    mainClass = "io.smileinspector.lps.ApplicationKt"
}
java {
    // Align Java and Kotlin/KSP targets to avoid incompatibilities
    sourceCompatibility = JavaVersion.toVersion("21")
    targetCompatibility = JavaVersion.toVersion("21")
}


graalvmNative.toolchainDetection = false

micronaut {
    runtime("netty")
    testRuntime("kotest5")
    // Use Micronaut version from gradle.properties to manage dependency platform
    version.set(providers.gradleProperty("micronautVersion"))
    processing {
        incremental(true)
        annotations("io.smileinspector.*")
    }
    aot {
        // Please review carefully the optimizations enabled below
        // Check https://micronaut-projects.github.io/micronaut-aot/latest/guide/ for more details
        optimizeServiceLoading = false
        convertYamlToJava = false
        precomputeOperations = true
        cacheEnvironment = true
        optimizeClassLoading = true
        deduceEnvironment = true
        optimizeNetty = true
        replaceLogbackXml = false
        configurationProperties.put("micronaut.security.jwks.enabled", "false")
        configurationProperties.put("micronaut.security.openid-configuration.enabled", "false")
    }
}

// Register Micronaut Security AOT plugin
dependencies {
    aotPlugins("io.micronaut.security:micronaut-security-aot")
}


tasks.named<io.micronaut.gradle.docker.NativeImageDockerfile>("dockerfileNative") {
    // Use the same JDK version as the project/toolchain
    jdkVersion = "21"
}


tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }

    // https://github.com/kotest/kotest/issues/3126
    // this resolves https://github.com/kotest/kotest/issues/2765 when running tests from the command line
    // available from KoTest 5.1
    systemProperty("kotest.framework.classpath.scanning.config.disable", true)
    systemProperty("kotest.framework.classpath.scanning.autoscan.disable", true)
    systemProperty("kotest.framework.config.fqn", "io.kotest.provided.ProjectConfig")

    // allows us to run the tests repeatedly without any compilation.
    // Without this, Gradle decides that no inputs have changed therefore does not run the tests.
    outputs.upToDateWhen { false }
}

