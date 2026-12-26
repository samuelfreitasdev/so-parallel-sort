import java.time.Duration

plugins {
    kotlin("jvm") version "2.5.0"
    application
}

group = "br.sf"
version = "1.0.0"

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

tasks.test {
    // Stops a hung test run instead of waiting forever
    timeout = Duration.ofMinutes(2)
}
