plugins {
    id("java")
}

dependencies {
    implementation("redis.clients:jedis:5.1.2")
    compileOnly("com.google.code.gson:gson:2.10.1")
    implementation("org.mongodb:mongodb-driver-sync:5.1.0")
    runtimeOnly("org.xerial:sqlite-jdbc:3.46.1.3")
    runtimeOnly("com.mysql:mysql-connector-j:8.4.0")
    runtimeOnly("org.postgresql:postgresql:42.7.4")
    runtimeOnly("org.mariadb.jdbc:mariadb-java-client:3.4.1")
    testImplementation("com.google.code.gson:gson:2.10.1")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")

    compileOnly(files(rootProject.file("libs/spigot.jar"), rootProject.file("libs/bungee.jar"), rootProject.file("libs/slime.jar")))
}

tasks.test { useJUnitPlatform() }
