plugins {
    id("com.refinedmods.refinedarchitect.fabric")
}

repositories {
    maven {
        name = "ModMenu"
        url = uri("https://maven.terraformersmc.com/")
    }
    maven {
        name = "Cloth Config"
        url = uri("https://maven.shedaniel.me/")
    }
}

refinedarchitect {
    modId = "rangedpumps"
    fabric()
    publishing {
        maven = true
        curseForge = "247496"
        curseForgeRequiredDependencies = listOf("fabric-api")
        modrinth = "ceOkTRlU"
        modrinthRequiredDependencies = listOf("fabric-api")
    }
}

base {
    archivesName.set("rangedpumps-fabric")
}

val commonJava = configurations.named("commonJava")
val commonResources = configurations.named("commonResources")

dependencies {
    api(libs.cloth.config) {
        exclude(group = "net.fabricmc.fabric-api")
    }
    api(libs.teamreborn.energy) {
        exclude(group = "net.fabricmc.fabric-api")
    }
    include(libs.cloth.config)
    include(libs.teamreborn.energy)

    compileOnly(project(":rangedpumps-common"))
    commonJava(project(path = ":rangedpumps-common", configuration = "commonJava"))
    commonResources(project(path = ":rangedpumps-common", configuration = "commonResources"))
}
