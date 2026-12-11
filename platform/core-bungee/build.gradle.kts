plugins {
    id("java")
}

dependencies {
    implementation(project(":core"))
    implementation("org.javacord:javacord:3.8.0")

    compileOnly("redis.clients:jedis:5.1.2")

    compileOnly(files(rootProject.file("libs/bungee.jar")))
}


tasks.jar {
    exclude("META-INF/*.RSA", "META-INF/*.SF", "META-INF/*.DSA", "META-INF/INDEX.LIST", "module-info.class", "META-INF/versions/**/module-info.class")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}
