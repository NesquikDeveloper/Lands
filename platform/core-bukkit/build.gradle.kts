plugins {
    id("java")
}

dependencies {
    implementation(project(":core"))

    // Particle API
    implementation("xyz.xenondevs:particle:1.8.4")

    compileOnly("redis.clients:jedis:5.1.2")

    compileOnly(files(rootProject.file("libs/spigot.jar"), rootProject.file("libs/protocol.jar")))
}


tasks.jar {
    exclude("META-INF/*.RSA", "META-INF/*.SF", "META-INF/*.DSA", "META-INF/INDEX.LIST", "module-info.class", "META-INF/versions/**/module-info.class")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}
