plugins {
    application
}

group = "com.nangorblast"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    // Lanterna: membaca tombol keyboard real-time & menggambar di terminal
    implementation("com.googlecode.lanterna:lanterna:3.1.3")

    // JUnit 5: untuk unit test
    testImplementation(platform("org.junit:junit-bom:5.11.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

    // Kode di-compile untuk Java 21 dengan encoding UTF-8
tasks.withType<JavaCompile>().configureEach {
    options.release.set(21)
    options.encoding = "UTF-8"
}

// Isi folder config/ (mis. file map) ikut dimuat sebagai resource program
sourceSets {
    main {
        resources.srcDir("config")
    }
}

// Class yang dijalankan pertama kali
application {
    mainClass.set("com.nangorblast.Main")
}

// Saat "gradlew run": keyboard tersambung ke program, folder kerja = folder proyek
tasks.named<JavaExec>("run") {
    standardInput = System.`in`
    workingDir = rootDir
}

// Unit test memakai JUnit 5
tasks.test {
    useJUnitPlatform()
}