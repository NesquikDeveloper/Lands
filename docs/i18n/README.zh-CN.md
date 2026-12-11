# LandsMC — 社区重构版

[English](../../README.md) · [LICENSE](../../LICENSE) · [NOTICE](../../NOTICE)

基于 LandsMC Minecraft 1.8 服务器网络的修订版本。维护者并非原始代码的作者；保留原始署名与 Apache 2.0 许可证。

## 安装

安装 JDK 21，用于 Gradle 8.14。配置私有 Redis，选择 MongoDB、SQLite、MySQL、PostgreSQL 或 MariaDB。执行 `./gradlew clean build distribution`（Windows 使用 `gradlew.bat`）。代理服务器安装 `core-bungee`，后端安装 `core-bukkit`、ProtocolLib 和对应服务或游戏插件；游戏需要 SlimeWorldManager。配置地图和竞技场。

## 架构与存储

`platform/` 包含核心模块，`services/` 包含登录与大厅，`games/` 包含 BedWars、Duels、PvP 和 Aquatic。Redis 仍为必需服务。SQLite 适用于本地测试，生产环境使用共享数据库。

## 验证

当前环境无法验证完整构建及 Minecraft 运行情况。请查看验证说明，并在公开发布前确认第三方 JAR 的再分发权限。

[Installation](../INSTALLATION.md) · [Architecture](../ARCHITECTURE.md) · [Database](../DATABASES.md) · [API](../API.md) · [Security](../SECURITY.md) · [Validation](../VALIDATION.md)
