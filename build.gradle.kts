import java.time.Duration

plugins {
    kotlin("jvm") version "2.5.0"
    application
    id("me.champeau.jmh") version "0.7.4"
}

group = "br.sf"
version = "1.1.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass = "br.com.sf.so.trab01.AppKt"
}

tasks.register<JavaExec>("demo") {
    group = "application"
    description = "Serves the demo page on http://localhost:8765"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "br.com.sf.so.trab01.demo.DemoServerKt"
}

tasks.register<JavaExec>("generate") {
    group = "application"
    description = "Writes the input files"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "br.com.sf.so.trab01.AppDataGeneratorKt"
}

tasks.register<JavaExec>("benchmark") {
    group = "application"
    description = "Measures the sort and records the results used by the static site"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "br.com.sf.so.trab01.demo.BenchmarkKt"
    args("src/main/resources/demo/benchmark.json")
}

tasks.register<JavaExec>("site") {
    group = "application"
    description = "Builds the static demo in build/site"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "br.com.sf.so.trab01.demo.SiteBuilderKt"
    args("build/site", "docs/images")
}

// ./gradlew jmh
jmh {
    jmhVersion = "1.37"
    fork = 1
    warmupIterations = 3
    iterations = 5
    warmup = "1s"
    timeOnIteration = "1s"
}

tasks.named("jmh") {
    timeout = Duration.ofMinutes(15)
}

tasks.test {
    // Stops a hung test run instead of waiting forever
    timeout = Duration.ofMinutes(2)
}
