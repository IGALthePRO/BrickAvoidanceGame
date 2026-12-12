import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    java
    application
    id("com.github.johnrengelman.shadow") version "8.1.0" // Check for the latest version
}

group = "com.igalstudios"
version = "2.0"

repositories {
    mavenCentral()
}

application {
    mainClass.set("com.igalstudios.Main")
    applicationDefaultJvmArgs = listOf("-Dfile.encoding=UTF-8")
}

dependencies {
    implementation("org.jline:jline:3.21.0")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

tasks.named<Jar>("jar") {
    enabled = false // Disable the regular JAR task if using shadow JAR exclusively
}

tasks.named<ShadowJar>("shadowJar") {
    archiveBaseName.set("BrickAvoidance")
    archiveVersion.set("2.0")
    mergeServiceFiles()
    manifest {
        attributes["Main-Class"] = "com.igalstudios.Main"
        attributes["Encoding"] = "UTF-8" // Optional, for clarity
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<Test> {
    systemProperty("file.encoding", "UTF-8")
}

tasks.withType<JavaExec> {
    systemProperty("file.encoding", "UTF-8")
}

tasks.register<Exec>("runInCmd") {
    group = "application"
    description = "Runs the application in a new CMD window."

    val fatJarPath = "${project.buildDir}/libs/BrickAvoidance-2.0-all.jar"
    commandLine("cmd", "/c", "start", "cmd", "/k", "java", "-Dfile.encoding=UTF-8", "-jar", fatJarPath)
    //chcp 65001 &&
}
tasks.register<JavaExec>("runFatJar") {
    group = "application"
    description = "Runs the application using the fat JAR."

    classpath = files("${buildDir}/libs/BrickAvoidance-2.0-all.jar")
    mainClass.set("com.igalstudios.Main")

    standardInput = System.`in`
    systemProperty("file.encoding", "UTF-8")
}