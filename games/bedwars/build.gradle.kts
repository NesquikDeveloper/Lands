plugins {
    id("java")
}

dependencies {
    compileOnly("xyz.xenondevs:particle:1.8.4")
    compileOnly(project(":core"))
    compileOnly(project(":core-bukkit"))

    compileOnly(files(rootProject.file("libs/spigot.jar"), rootProject.file("libs/slime.jar"), rootProject.file("libs/protocol.jar")))
}
