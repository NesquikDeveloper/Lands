# LandsMC — Refactorización comunitaria

[English](../../README.md) · [LICENSE](../../LICENSE) · [NOTICE](../../NOTICE)

Versión revisada de la red Minecraft LandsMC 1.8. El mantenedor no creó el código original; se conservan los créditos y la licencia originales.

## Instalación

Instala JDK 21 para Gradle 8.14. Configura Redis privado y elige MongoDB, SQLite, MySQL, PostgreSQL o MariaDB. Ejecuta `./gradlew clean build distribution` (`gradlew.bat` en Windows). Instala `core-bungee` en el proxy y `core-bukkit` en los servidores con ProtocolLib; instala el módulo de juego o servicio correspondiente y SlimeWorldManager para juegos. Configura mundos y arenas.

## Arquitectura y almacenamiento

`platform/` contiene el núcleo; `services/`, autenticación y lobby; `games/`, BedWars, Duels, PvP y Aquatic. Redis sigue siendo obligatorio. SQLite se recomienda solo para pruebas locales; usa una base de datos compartida para producción.

## Validación

La compilación completa y el funcionamiento en Minecraft no han sido comprobados aquí. Consulta las limitaciones y verifica las licencias de los JAR de terceros.

[Installation](../INSTALLATION.md) · [Architecture](../ARCHITECTURE.md) · [Database](../DATABASES.md) · [API](../API.md) · [Security](../SECURITY.md) · [Validation](../VALIDATION.md)
