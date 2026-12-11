# Instalação e configuração

## Pré-requisitos
Use JDK 21 para executar Gradle 8.14; o bytecode foi configurado para Java 8 para preservar compatibilidade com os JARs originais (v1_8_R3). Confirme o JVM real de execução do servidor customizado. A distribuição original utiliza APIs customizadas do Spigot, incluindo SpigotConstant, NMS 1.8 e Bungee. Não substitua cegamente por versões públicas modernas. Os quatro JARs em `libs/` são os fornecidos no arquivo original; não foram auditados e não são cobertos automaticamente pela licença do código-fonte.

## Configuração
As variáveis `LANDS_*` podem ser definidas pelo ambiente ou por propriedades JVM `-DLANDS_DB_TYPE=...` (propriedades têm prioridade). O arquivo `config/lands.env.example` é apenas um exemplo; o programa não lê arquivos `.env` automaticamente. No Linux, copie para um arquivo fora do repositório, restrinja permissões e exporte as variáveis via systemd/gerenciador de processos. No Windows, use `$env:LANDS_DB_TYPE = 'sqlite'` antes de iniciar o JVM. Nunca coloque senhas em parâmetros visíveis a outros usuários do host.

Para SQL, crie um database `lands` e um usuário com acesso a ele (CREATE TABLE, SELECT, INSERT, UPDATE, DELETE); para MongoDB, configure usuário de aplicação com permissão sobre o database escolhido. Redis deve ser privado e dedicado exclusivamente à rede. As configurações antigas de identidade visual continuam como `-Dserver_name=...` e `-Dserver_domain=...`; revise links antes da produção. Não altere `source_dir` sem alterar os pacotes Java.

## Compilação e instalação
Linux/macOS: `chmod +x gradlew && ./gradlew clean build distribution`. Windows: `gradlew.bat clean build distribution`. O primeiro build requer conexão com Gradle e Maven Central. Saída: `build/distribution/<module>/`. `:core` é biblioteca interna, embutida em Core Bukkit/Bungee. Use apenas um plugin de serviço/jogo adequado em cada backend, além de Core, ProtocolLib e SlimeWorldManager quando requerido. Não instale dois Core no mesmo processo.

## Topologia
Proxy Bungee → auth (quando necessário) → lobby → servidores BedWars/Duels/PvP/Aquatic. Todos os processos devem compartilhar Redis e a mesma base persistente, com as mesmas credenciais de aplicação. Configure encaminhamento de IP/UUID, portas e firewall para que backends não sejam acessados diretamente. Os mundos/arenas e a configuração real do proxy não vieram no ZIP original; são requisitos de instalação. Não se promete um servidor pronto para jogar sem esses recursos.

Faça testes em staging: criação/login de conta, transferência, atualização de cargo, criação de clã, punições, estatísticas/rankings após reinício, partidas completas, reconexão e desligamento seguro. Faça backup antes de usar a versão em um ambiente com dados reais.
