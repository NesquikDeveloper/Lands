# LandsMC — Community Refactor

**English** · [Português](docs/i18n/README.pt-BR.md) · [Español](docs/i18n/README.es.md) · [Français](docs/i18n/README.fr.md) · [Deutsch](docs/i18n/README.de.md) · [中文](docs/i18n/README.zh-CN.md)

A maintained revision of the supplied LandsMC Minecraft 1.8.8-era network source. This is **not an original creation by the revision maintainer**. Original attribution: Lands Inc. and Cássio Martim (plugin metadata); archive label: NesquikDeveloper. See [NOTICE](NOTICE), [LICENSE](LICENSE) (Apache-2.0) and [CHANGELOG](CHANGELOG.md).

## Repository

```text
platform/  core, core-bukkit, core-bungee
services/  auth, lobby
games/     bedwars, duels, pvp, aquatic
libs/      supplied legacy server/API jars
config/    deployment configuration examples
docs/      installation, architecture, persistence, security and API
```

## Getting started

1. Install JDK 21 for Gradle 8.14 (the build targets Java 8 bytecode); confirm your custom server and runtime dependencies support the chosen JVM.
2. Configure a private Redis instance. Select one persistent backend: MongoDB (default), SQLite, MySQL, PostgreSQL or MariaDB. Create the SQL database/user in advance, except SQLite. Copy settings from `config/lands.env.example` into the environment of **every** proxy and backend process.
3. Run `./gradlew clean build distribution` (Windows: `gradlew.bat clean build distribution`). The plugin jars will be in `build/distribution/<module>/`. No server jars are generated.
4. Place `core-bungee` on the BungeeCord proxy; place `core-bukkit` on each Bukkit backend with ProtocolLib. Install the appropriate lobby/auth/game plugin (and SlimeWorldManager for games). Do not install the plain `core` jar or the proxy plugin on Bukkit.
5. Configure the original proxy/server topology, worlds and game arenas; test login, transfers, permissions and game results in a private staging network.

Redis remains mandatory for communication and transient network state. SQLite is for local development with an absolute common database path on one host, not a distributed network filesystem. Use a shared server database for production. Backends are alternatives, not simultaneous replication targets.

## Documentation

- [Installation and configuration](docs/INSTALLATION.md)
- [Architecture and module map](docs/ARCHITECTURE.md)
- [Persistence, schema and migration](docs/DATABASES.md)
- [Developer API](docs/API.md)
- [Security and deployment checklist](docs/SECURITY.md)
- [Validation and known limitations](docs/VALIDATION.md)

The full Gradle build and Minecraft runtime have not been verified in this environment; see validation notes. Do not publish or deploy the supplied third-party server jars without checking their provenance and redistribution terms.
