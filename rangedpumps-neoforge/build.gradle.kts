plugins {
    id("com.refinedmods.refinedarchitect.neoforge")
}

refinedarchitect {
    modId = "rangedpumps"
    neoForge()
    publishing {
        maven = true
        curseForge = "247496"
        modrinth = "ceOkTRlU"
    }
}

base {
    archivesName.set("rangedpumps-neoforge")
}

val commonJava = configurations.named("commonJava")
val commonResources = configurations.named("commonResources")

dependencies {
    compileOnly(project(":rangedpumps-common"))
    commonJava(project(path = ":rangedpumps-common", configuration = "commonJava"))
    commonResources(project(path = ":rangedpumps-common", configuration = "commonResources"))
}
