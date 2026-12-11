# Arquitetura

| Diretório | Projeto Gradle | Responsabilidade |
|---|---|---|
| platform/core | :core | Domínio, contas, ranks, controladores, persistência, mensagens Redis |
| platform/core-bukkit | :core-bukkit | Bukkit/NMS, menus, eventos, comandos, mecânicas compartilhadas |
| platform/core-bungee | :core-bungee | Proxy, roteamento, moderação e Discord opcional |
| services/auth | :auth | Registro e login |
| services/lobby | :lobby | Lobby e experiência de entrada |
| games/bedwars | :bedwars | BedWars |
| games/duels | :duels | Duels |
| games/pvp | :pvp | PvP |
| games/aquatic | :aquatic | Aquatic |

```text
Bungee / Bukkit -> Lands.load -> StoreFactory -> DocumentStore
                                      |           |-- MongoDatabase
                                      |           `-- JdbcDocumentStore
                                      `-- RedisDatabase (cache, Pub/Sub, roteamento)
Domain: AccountData / ClanData / PunishmentData / SeasonData / MemberData
```

Os nomes de projetos Gradle (`:core`, `:auth` etc.) e pacotes Java foram preservados para não quebrar registro por reflexão. Os plugins de minigames usam Core por dependência de plugin, não incorporam outra cópia da biblioteca. A API `UserTemplate` perdeu o método Mongo-específico `bulkWrite`, que não tinha chamadas internas na source; migre extensões externas para operações de DocumentRepository.

A fonte ainda mantém classes e dependências legadas, incluindo alguns acessos síncronos e serialização original. Este trabalho reorganiza os módulos e a infraestrutura, não reimplementa as centenas de classes de gameplay.
