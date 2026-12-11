# LandsMC — Refatoração comunitária

[English](../../README.md) · [LICENSE](../../LICENSE) · [NOTICE](../../NOTICE)

Versão revisada da rede Minecraft LandsMC 1.8. O mantenedor desta revisão não criou o código original. Os créditos originais (Lands Inc., Cássio Martim e identificação do arquivo NesquikDeveloper) são preservados.

## Instalação

Instale JDK 21 para compilar com Gradle 8.14. Configure Redis privado e selecione MongoDB, SQLite, MySQL, PostgreSQL ou MariaDB pelas variáveis de ambiente. Execute `./gradlew clean build distribution` (`gradlew.bat` no Windows). Instale `core-bungee` no proxy, `core-bukkit` nos backends, ProtocolLib e os plugins de serviço/jogo adequados; jogos exigem SlimeWorldManager. Configure os mundos e servidores antes de abrir ao público.

## Estrutura e armazenamento

`platform/` contém o núcleo e integrações; `services/` contém lobby e autenticação; `games/` contém BedWars, Duels, PvP e Aquatic. Redis continua obrigatório; SQLite é recomendado somente para testes locais. Use um banco central para rede distribuída.

## Validação

A compilação completa e a execução dos servidores não foram verificadas neste ambiente; confira os testes e limitações. Não distribua os JARs de terceiros sem verificar seus direitos.

[Installation](../INSTALLATION.md) · [Architecture](../ARCHITECTURE.md) · [Database](../DATABASES.md) · [API](../API.md) · [Security](../SECURITY.md) · [Validation](../VALIDATION.md)
