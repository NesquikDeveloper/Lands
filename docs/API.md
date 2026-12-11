# API de manutenção

## DocumentStore
`load()` abre e verifica o backend; `collection(name)` cria ou abre o repositório; `unload()` encerra o serviço; `isAvailable()` indica estado inicializado (não monitora conectividade contínua). Use `StoreFactory.create()` para aplicar a seleção configurada.

```java
DocumentStore store = StoreFactory.create();
store.load();
try {
    DocumentRepository repo = store.collection("example");
    JsonObject row = new JsonObject();
    row.addProperty("id", "demo-1");
    row.addProperty("name", "Player");
    boolean inserted = repo.insert(row); // false se já existir
    repo.update("demo-1", "name", new JsonPrimitive("NewName"));
    JsonObject saved = repo.find("demo-1");
    repo.delete("demo-1");
} finally { store.unload(); }
```

Imports: `com.minecraft.lands.core.backend.database.*`, `com.google.gson.*`. No plugin ativo, reutilize `Lands.getStore()` em vez de criar nova conexão. Não use `getMongo()` antigo. IDs numéricos devem manter seu tipo no MongoDB. `findIgnoreCase`, `findEqual` e `ranking` fornecem operações comuns. O método `update` altera/remova um campo de primeiro nível, nunca `id`/`_id`; `null` remove o campo. Não faça I/O pesado na thread principal do Bukkit.

## Domínio
`AccountData` acessa contas, `ClanData` clãs, `PunishmentData` punições, `SeasonData` temporadas, `MemberData<T>` estatísticas. Use esses objetos para manter efeitos colaterais, caches e notificações Redis em vez de editar tabelas diretamente.

## Testes
`./gradlew :core:test` roda os testes JUnit. `./gradlew :core:javadoc` pode gerar documentação Java das classes; APIs legadas sem Javadoc integral permanecem documentadas pelo código e pelo guia de arquitetura. O teste SQLite usa arquivo temporário; não aponte testes para dados de produção.
