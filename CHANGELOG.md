# 1.1.0-refactor — 2026-12-11

- Grouped all nine Gradle modules by platform, services and games; Gradle project names and Java packages retained.
- Added DocumentStore/DocumentRepository abstraction, MongoDB adapter and JDBC adapters for SQLite, MySQL, PostgreSQL and MariaDB. Integrated accounts, punishments, clans, seasons and four game-statistic repositories.
- Added automatic SQL schema creation, prepared statements, unique record IDs and optimistic field-update revision checks.
- Moved connection credentials, Discord integration and protected UUIDs to runtime configuration; disabled global Redis flush, replaced KEYS with SCAN, added ping and reconnect handling.
- Passwords now use salted PBKDF2-HMAC-SHA256; legacy plaintext is migrated when successfully verified; old password history cleared on migration/change; redacted recognized password commands from existing log filters.
- Fixed clan tag lookup and the game-member list (now includes Aquatic). Removed unused Mongo-specific bulk-write methods; changed storage constant names. External code calling these internal APIs must adapt.
- Removed checked-in IDE/build cache from the deliverable, updated Gradle copy/distribution tasks and made game plugins depend on Core instead of bundling duplicated classes.
- Added multilingual documentation and tests. No game maps or server-specific deployment config were supplied/created. Full build and live integration remain unverified due to unavailable external downloads in the editing environment.
