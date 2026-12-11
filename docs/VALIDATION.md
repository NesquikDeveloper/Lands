# Validação

O ambiente de edição possui JDK 21, mas não possui a distribuição Gradle 8.14 nem todos os drivers/dependências Maven em cache. A tentativa de `gradlew --version` falhou por `UnknownHostException: services.gradle.org`. Consequentemente, não foi possível confirmar compilação completa, testes JUnit com drivers reais, nem inicialização do Minecraft/Redis/MongoDB/MySQL/PostgreSQL/MariaDB. Consulte `validation/local-checks.txt` para os testes efetivamente executados. O código contém adaptadores e testes, não uma garantia de funcionamento em produção.

Checklist antes de publicar:
1. `./gradlew clean build distribution` e `./gradlew :core:test` em ambiente com internet.
2. Validar CRUD, persistência após reinício, concorrência, Unicode e ranking em cada motor de banco com dados de teste. Validar a versão do MongoDB e índices antigos.
3. Testar autenticação legada, migração de senha, proteção de logs, falha de conexão, Redis Pub/Sub, permissões e entrada/saída do servidor.
4. Rodar partidas completas em cada modo, testar mapas/arenas e configurações originais; medir TPS e latência. Revisar APIs e JARs legados.
5. Inspecionar `LICENSE`, `NOTICE` e termos de terceiros antes de publicar.

O esquema SQL é documental (JSON por registro), não relacional normalizado. Não há migração automática ou replicação simultânea. O desempenho e compatibilidade dos JARs originais permanecem incertos. Nenhum dado externo foi acessado.
