# LandsMC — Refactorisation communautaire

[English](../../README.md) · [LICENSE](../../LICENSE) · [NOTICE](../../NOTICE)

Version révisée du réseau Minecraft LandsMC 1.8. Le mainteneur de cette révision ne revendique pas la création du code d’origine. Les crédits et la licence sont conservés.

## Installation

Installez le JDK 21 pour Gradle 8.14. Configurez Redis sur un réseau privé et choisissez MongoDB, SQLite, MySQL, PostgreSQL ou MariaDB. Exécutez `./gradlew clean build distribution` (`gradlew.bat` sous Windows). Installez `core-bungee` sur le proxy, `core-bukkit` sur les serveurs avec ProtocolLib, puis le module voulu et SlimeWorldManager pour les jeux. Configurez les mondes et les arènes.

## Architecture et stockage

`platform/` contient le noyau, `services/` le lobby et l’authentification, `games/` BedWars, Duels, PvP et Aquatic. Redis reste obligatoire. SQLite est destiné aux essais locaux; utilisez une base partagée en production.

## Validation

La compilation complète et le fonctionnement en jeu n’ont pas été vérifiés ici. Consultez les limites et vérifiez les droits de redistribution des JAR tiers.

[Installation](../INSTALLATION.md) · [Architecture](../ARCHITECTURE.md) · [Database](../DATABASES.md) · [API](../API.md) · [Security](../SECURITY.md) · [Validation](../VALIDATION.md)
