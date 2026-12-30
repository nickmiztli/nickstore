plugins {
    java
}

group = "com.example"
version = "0.1.21"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    // Ajusta la versión exacta del build disponible en repo.papermc.io para 26.4.1
    compileOnly("io.papermc.paper:paper-api:26.4.1.build.+")
    compileOnly(files("libs/AlansTouch-1.18.1.jar"))
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
}

tasks.jar {
    archiveBaseName.set("NickStore")
}
