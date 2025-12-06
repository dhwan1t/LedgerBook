plugins {
    id("java")
    id("application")
    // Temporarily disabled due to Gradle 9.2.1 compatibility
    // id("com.github.johnrengelman.shadow") version "8.1.1"
    id("jacoco")
}

group = "com.udhaar"
version = "1.0.0"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

dependencies {
    // Use local JARs to bypass SSL issues
    implementation(files("lib/sqlite-jdbc-3.44.1.0.jar"))
    implementation(files("lib/picocli-4.7.5.jar"))
    implementation(files("lib/gson-2.10.1.jar"))
    implementation(files("lib/slf4j-api-2.0.9.jar"))
    implementation(files("lib/slf4j-simple-2.0.9.jar"))
    
    // Testing
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass.set("com.udhaar.app.cli.UdhaarCli")
}

// Configure JAR manifest
tasks.jar {
    manifest {
        attributes["Main-Class"] = "com.udhaar.app.cli.UdhaarCli"
        attributes["Class-Path"] = configurations.runtimeClasspath.get().files.joinToString(" ") { "lib/${it.name}" }
    }
    // Include dependencies in the JAR
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}

/*
tasks.shadowJar {
    archiveBaseName.set("udhaar-mvp")
    archiveClassifier.set("")
    archiveVersion.set("")
    destinationDirectory.set(file("${project.rootDir}/release"))
    
    manifest {
        attributes["Main-Class"] = "com.udhaar.app.cli.UdhaarCli"
    }
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
*/

// Custom task to copy test reports to release directory
tasks.register<Copy>("copyTestReports") {
    dependsOn(tasks.test, tasks.jacocoTestReport)
    from("build/reports/tests/test")
    into("release/tests-report/junit")
    from("build/reports/jacoco/test/html")
    into("release/tests-report/coverage")
}
