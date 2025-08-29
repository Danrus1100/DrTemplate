plugins {
    id("dev.kikugie.stonecutter")
}

allprojects {
    repositories {
        mavenCentral()
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.fabricmc.net/")
        maven ("https://maven.terraformersmc.com/releases/")
        maven("https://maven.isxander.dev/releases/")
        maven ("https://thedarkcolour.github.io/KotlinForForge/")
        maven ("https://maven.architectury.dev/")
    }
}

stonecutter active "1.21.4-neoforge"