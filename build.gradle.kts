plugins {
    kotlin("jvm") version "2.4.10"
    id("com.gradleup.shadow") version "9.6.1"
}

group = "com.boes.UHC"
version = "2.0"

kotlin {
    jvmToolchain(25)
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_25)
    }
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.aikar.co/content/groups/aikar/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.2.build.+")

    implementation("co.aikar:acf-paper:0.5.1-SNAPSHOT")
    implementation("fr.mrmicky:fastboard:2.2.1")
}

tasks {
    jar {
        archiveBaseName.set("UHC")
    }

    shadowJar {
        archiveBaseName.set("UHC")
        archiveClassifier.set("")
        minimize {
            exclude(dependency("org.jetbrains.kotlin:.*:.*"))
        }
        relocate("co.aikar.commands", "com.boes.UHC.libs.acf")
        relocate("co.aikar.locales", "com.boes.UHC.libs.locales")
        relocate("fr.mrmicky.fastboard", "com.boes.UHC.libs.fastboard")
    }

    build {
        dependsOn(shadowJar)
    }
}
