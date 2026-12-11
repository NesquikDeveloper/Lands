plugins {
    id("java")
}

dependencies {
    compileOnly(project(":core"))
    compileOnly(project(":core-bukkit"))

    compileOnly(files(rootProject.file("libs/spigot.jar"), rootProject.file("libs/slime.jar"), rootProject.file("libs/protocol.jar")))
}
