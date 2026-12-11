# LandsMC — Community-Überarbeitung

[English](../../README.md) · [LICENSE](../../LICENSE) · [NOTICE](../../NOTICE)

Überarbeitete Version des Minecraft-1.8-Netzwerks LandsMC. Der Bearbeiter ist nicht der ursprüngliche Autor. Ursprüngliche Lizenz und Urheberhinweise bleiben erhalten.

## Installation

Installiere JDK 21 für Gradle 8.14. Konfiguriere privates Redis und wähle MongoDB, SQLite, MySQL, PostgreSQL oder MariaDB. Führe `./gradlew clean build distribution` aus (Windows: `gradlew.bat`). Installiere `core-bungee` auf dem Proxy und `core-bukkit` auf den Backends mit ProtocolLib; ergänze den jeweiligen Dienst oder das Spiel und SlimeWorldManager. Konfiguriere Welten und Arenen.

## Architektur und Speicherung

`platform/` enthält den Kern, `services/` Lobby und Anmeldung, `games/` BedWars, Duels, PvP und Aquatic. Redis ist weiterhin erforderlich. SQLite eignet sich für lokale Tests; im Produktivbetrieb eine gemeinsame Datenbank verwenden.

## Validierung

Vollständiger Build und Minecraft-Laufzeit wurden hier nicht überprüft. Beachte die dokumentierten Einschränkungen und prüfe die Rechte an Drittanbieter-JARs.

[Installation](../INSTALLATION.md) · [Architecture](../ARCHITECTURE.md) · [Database](../DATABASES.md) · [API](../API.md) · [Security](../SECURITY.md) · [Validation](../VALIDATION.md)
