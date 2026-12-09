plugins {
    kotlin("jvm")
    application
}

kotlin {
    jvmToolchain(21)
}

val ktorVersion = "3.6.2"

dependencies {
    implementation("io.ktor:ktor-server-core:$ktorVersion")
    implementation("io.ktor:ktor-server-netty:$ktorVersion")
    implementation("ch.qos.logback:logback-classic:1.5.21")
}

application {
    mainClass.set("ru.serggrad.platform.ApplicationKt")
}
