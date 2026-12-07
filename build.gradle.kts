import java.time.LocalDate

plugins {
    application
    kotlin("jvm") version "2.4.21"
}

application {
    mainClass.set(project.findProperty("main").toString())
}

version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation("org.jetbrains.kotlinx:multik-core:0.3.1")
    implementation("org.jetbrains.kotlinx:multik-default:0.3.1")
    implementation("org.reflections:reflections:0.10.2")
    implementation("joda-time:joda-time:2.15.1")
    implementation("tools.aqua:z3-turnkey:5.3.3")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.hamcrest:hamcrest:3.0")
}

kotlin {
    jvmToolchain(21)
}



tasks.test {
    filter {
        val year = LocalDate.now().year
        val day = LocalDate.now().dayOfMonth

        // include today's tests
        //includeTestsMatching("*")
        includeTestsMatching("days.aoc${year}.Day${day}Test.*")
        includeTestsMatching("days.aoc2025.Day11Test.*")

        // Don't test this unless we change the extensions
        //includeTestsMatching("util.ExtensionsTest")

        // Don't test this unless we change the pathfinder
        //includeTestsMatching("*PathfindingTest*")
    }
}

