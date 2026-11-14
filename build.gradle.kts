plugins {
    java
    application
}

group = "com.nangorblast"
version = "1.0.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.googlecode.lanterna:lanterna:3.1.1")
    implementation("org.slf4j:slf4j-api:2.0.13")
    runtimeOnly("ch.qos.logback:logback-classic:1.5.6")

    testImplementation(platform("org.junit:junit-bom:5.10.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass.set("com.nangorblast.Main")
    // Dijalankan dari root repo (lewat `make run`) supaya path config/ ketemu.
    applicationDefaultJvmArgs = listOf("-Dlogback.configurationFile=config/logback.xml")
}

tasks.test {
    useJUnitPlatform()
}
