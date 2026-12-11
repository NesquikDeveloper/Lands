# Persistência e bancos de dados

| LANDS_DB_TYPE | LANDS_JDBC_URL / URI | Uso |
|---|---|---|
| mongodb (padrão) | LANDS_MONGO_URI=mongodb://127.0.0.1:27017/ | mantém coleções antigas |
| sqlite | jdbc:sqlite:/caminho/absoluto/lands.db | desenvolvimento em um host |
| mysql | jdbc:mysql://127.0.0.1:3306/lands | rede compartilhada |
| postgresql | jdbc:postgresql://127.0.0.1:5432/lands | rede compartilhada |
| mariadb | jdbc:mariadb://127.0.0.1:3306/lands | rede compartilhada |

Aliases: `mongo`, `postgres`. Para SQL, `LANDS_DB_USER` e `LANDS_DB_PASSWORD`. SQLite ignora usuário/senha. SQLite exige arquivo persistente e ativa WAL + busy timeout. Use caminho absoluto idêntico quando vários processos do mesmo host compartilham o arquivo; não use NFS. Para uma rede distribuída, prefira banco central com TLS configurado pelo JDBC URL/URI. Não coloque SQLite na internet. Nunca misture os backends durante a operação da rede.

## Modelo
O banco cria automaticamente oito tabelas SQL: `lands_accounts`, `lands_clans`, `lands_punishments`, `lands_seasons`, `lands_bedwars`, `lands_duels`, `lands_pvp`, `lands_aquatic`. Em MongoDB, os nomes das coleções originais são mantidos sem prefixo. O modelo SQL usa `record_id VARCHAR(191) PRIMARY KEY`, `payload TEXT/LONGTEXT NOT NULL`, `revision BIGINT DEFAULT 0`. O payload é JSON do domínio (não é uma normalização relacional de cada atributo). Chaves e valores são passados por PreparedStatement; nomes de tabela são validados. Atualizações de campo usam revisão otimista para reduzir perda de alterações concorrentes em campos diferentes; incrementos concorrentes do mesmo campo e alterações em múltiplas entidades não são transações distribuídas. Rankings e filtros secundários em SQL são calculados sobre os documentos lidos (adequado para pequenos ambientes, requer índices/consultas nativas e benchmarks em grande escala).

MongoDB usa índices de id únicos e preserva as coleções antigas; bancos antigos com IDs duplicados ou índices incompatíveis podem exigir limpeza/migração manual antes de inicializar. Redis continua sendo cache e transporte para rotas, parties, relatórios, reconexões e outras informações temporárias. Não substitui persistência de contas; não desative Redis. Use Redis exclusivo (as chaves legadas não são namespaceadas por rede) e persistência própria de Redis caso necessária para estado temporário.

## Migração
Mudar `LANDS_DB_TYPE` não transfere dados automaticamente. Faça backup, pare todos os processos que escrevem, exporte as coleções MongoDB com ferramentas oficiais, preserve tipos e identificadores, importe o JSON usando o novo repositório em ferramenta offline e compare contagens e amostras. Não altere o backend em produção sem processo de migração testado. A ferramenta de migração automática entre motores não está incluída. Senhas antigas serão migradas no primeiro login bem-sucedido; considere reset obrigatório e eliminação segura de backups antigos. Nunca exponha dumps de contas.
