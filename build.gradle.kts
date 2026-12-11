plugins { base }

subprojects {
    apply(plugin = "java")
    group = "com.minecraft.lands"
    version = "1.1.0-refactor"
    repositories { mavenCentral() }
    tasks.withType<JavaCompile>().configureEach { options.encoding = "UTF-8"; options.release.set(8) }
    tasks.withType<Jar>().configureEach {
        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true
        from(rootProject.file("LICENSE")) { into("META-INF"); rename { "LICENSE-landsmc" } }
        from(rootProject.file("NOTICE")) { into("META-INF"); rename { "NOTICE-landsmc" } }
        manifest.attributes("Implementation-Version" to project.version)
    }
    dependencies {
        val lombok = "org.projectlombok:lombok:1.18.34"
        "compileOnly"(lombok)
        "annotationProcessor"(lombok)
    }
    tasks.register<Copy>("copyJar") {
        dependsOn("jar")
        from(tasks.named<Jar>("jar").flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.dir("distribution/${project.name}"))
    }
}

tasks.register("distribution") {
    group = "build"
    description = "Builds plugins into build/distribution, separated by module."
    dependsOn(subprojects.filter { it.name != "core" }.map { "${it.path}:copyJar" })
}
