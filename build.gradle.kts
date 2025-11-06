plugins {
    id("java")
    id("com.gradleup.shadow") version "9.2.2"
}

group = "com.boes.UHC"
version = "1.3"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.aikar.co/content/groups/aikar/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.8-R0.1-SNAPSHOT")

    implementation("co.aikar:acf-paper:0.5.1-SNAPSHOT")
    implementation("fr.mrmicky:fastboard:2.1.5")
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
        options.release.set(21)
    }

    jar {
        archiveBaseName.set("UHC")
    }

    shadowJar {
        archiveBaseName.set("UHC")
        archiveClassifier.set("")
        minimize()
        relocate("co.aikar.commands", "com.boes.UHC.libs.acf")
        relocate("fr.mrmicky.fastboard", "com.boes.UHC.libs.fastboard")
    }

    build {
        dependsOn(shadowJar)
    }
}
