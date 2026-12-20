plugins {
    kotlin("jvm") version "2.4.21"
    application
}

group = "com.github.bittorrent"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("torrent.MainKt")
}

tasks.test {
    useJUnitPlatform()
}