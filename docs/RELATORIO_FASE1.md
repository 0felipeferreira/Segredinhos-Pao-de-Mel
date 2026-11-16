# Relatório — Fase 1: fundação

Data: 16/11/2026. Estado: implementada e verificada; aguarda avaliação do solicitante. Nenhuma fase posterior iniciada.

## Escopo e decisões

A arquitetura Java/Spring Boot, React/TypeScript/Tailwind, PostgreSQL, API REST, Maven, Flyway e JUnit atende aos requisitos da especificação e foi adotada sob a autorização condicional do solicitante. Não foi identificado impedimento técnico relevante. A análise e as escolhas estão em [DECISOES.md](DECISOES.md), J-01 a J-04.

Idioma pt-BR, moeda BRL e fuso America/Araguaina confirmados. A proposta anterior Next.js/Supabase/Vercel foi superada. O solicitante escolheu recuperação administrativa local após apresentação das alternativas; código de recuperação não foi implementado.

Cobertura desta entrega: RF-17 (acesso), RNF-01/02 na estrutura responsiva inicial e fundação de RNF-03/04 para persistência/integridade de acesso. CA-16 e proteções técnicas de CA-20 verificadas; CA-15 apenas no alcance da interface inicial, com homologação física móvel/tablet/desktop reservada à Fase 7. Não declarar implementados os requisitos de compras, estoque, receitas/produção, vendas ou financeiro.

## Ferramentas verificadas

| Ferramenta | Situação inicial | Ação/resultado |
|---|---|---|
| Java / javac | 23, instalados | Utilizados; compilação com alvo Java 21. Sem troca de instalação global. JDK LTS mantido é recomendação para futura operação. |
| Maven | Não encontrado | Maven 3.9.16 portátil em .tools/, checksum SHA-512 verificado; cache em .cache/m2. |
| Node.js | 20.11.0 | Insuficiente para a toolchain atual. Node 24.22.3 LTS portátil, checksum SHA-256 verificado. |
| npm | 10.2.4 global | Usado npm 11.19.1 incluído no Node portátil; sem atualização global. |
| Git | 2.44.0.windows.1 | Repositório inicializado com branch main; .gitignore/.gitattributes criados. Nenhum commit, remoto ou publicação realizado. |
| PostgreSQL / psql | psql não encontrado | Servidor PostgreSQL 18.6 portátil com checksum SHA-256; provisionamento por JDBC. Cliente psql global não é necessário. |
| Docker | Não encontrado | Não necessário: testes usam PostgreSQL descartável e o ambiente local usa binários portáteis. |

Nenhuma instalação administrativa, mudança de PATH global ou serviço do Windows foi realizada. As permissões solicitadas nas ferramentas foram para acesso à rede e downloads/execuções dentro do projeto. O Git da conta restrita exigiu `-c safe.directory=C:/Users/USER/Desktop/Segredinhos` para a inspeção; não foi alterada a configuração global do Git.

## Arquivos criados e alterados

Os arquivos ESPECIFICACAO.md e PROMPT_INICIAL_CODEX.md foram preservados, com hashes SHA-256 iguais aos da Fase 0.

| Área | Arquivos |
|---|---|
| Raiz | README.md, .gitignore, .gitattributes, .env.example; repositório .git/ inicializado. |
| Configuração backend | backend/pom.xml; backend/src/main/resources/application.properties e application-local.properties. |
| Migração | backend/src/main/resources/db/migration/V1__access_foundation.sql: estado de credencial sem PIN, sessões/atributos e permissões do papel runtime. |
| Backend Java | SegredinhosApplication.java; access/AccessConfiguration.java, AccessService.java, PinPolicy.java, AccessAdminCommand.java, SecurityConfiguration.java, SessionGuardFilter.java, AccessController.java; foundation/FoundationController.java e ApiErrors.java. Todos sob backend/src/main/java/br/com/segredinhos/. |
| Testes backend | backend/src/test/java/br/com/segredinhos/AccessIntegrationTest.java. |
| Configuração frontend | frontend/package.json, package-lock.json, index.html, tsconfig.json, vite.config.ts, eslint.config.js. |
| Frontend | frontend/src/main.tsx, App.tsx, api.ts, styles.css, App.test.tsx e test/setup.ts. |
| Scripts | scripts/bootstrap-tools.ps1, maven.ps1, npm.ps1, postgres.ps1, DatabaseSetup.java e access.ps1. |
| Documentos atualizados | docs/DECISOES.md, PENDENCIAS.md e PLANO_IMPLEMENTACAO.md. |
| Documentos novos | docs/SEGURANCA.md e este RELATORIO_FASE1.md. |

Gerados localmente e ignorados: .tools/, .cache/, .local/, backend/target/, frontend/node_modules/ e frontend/dist/. A pasta .local/ contém configuração privada e senhas aleatórias do banco de desenvolvimento; nunca compartilhar. Não há PIN operacional nem dados de negócio nessas configurações.

## Segurança e comportamento

- PIN verificado exclusivamente no backend, hash Argon2id com salt aleatório; não há PIN padrão, em texto puro ou em código cliente.
- Spring Session JDBC persistente, cookie HttpOnly/SameSite=Lax/Secure por padrão; rotação no login e limites de 30 minutos de inatividade/12 horas absolutas. HTTP sem Secure permitido apenas no perfil local em loopback.
- Cinco falhas em janela de 15 minutos bloqueiam temporariamente por 15 minutos. Contador global persistente, com transação/bloqueio para requisições concorrentes. O bloqueio temporário do acesso único é um trade-off documentado.
- Rotas protegidas e CSRF inclusive no login/logout; falhas não ecoam PIN nem detalhes SQL. Frontend não grava PIN no armazenamento do navegador.
- Troca exige PIN atual e sessão; recuperação local exige acesso administrativo. Ambas revogam sessões de todos os dispositivos. Inicialização recusa sobrescrever um PIN existente.
- PostgreSQL local escuta em loopback, exige SCRAM e separa migrador/runtime. Runtime não é superusuário/proprietário e não escreve no histórico do Flyway.

Detalhes e operação em [SEGURANCA.md](SEGURANCA.md).

## Comandos e resultados de verificação

| Verificação | Comandos/ferramentas | Resultado final |
|---|---|---|
| Inventário | Get-Command; java/javac/node/npm/git -version; mvn -version | Ferramentas e ausências registradas acima. |
| Git | git init -b main; status --short; check-ignore | Inicializado; caches, artefatos e configurações privadas ignorados. |
| Dependências | bootstrap-tools.ps1, npm.ps1 install/ci e Maven | Ferramentas portáteis e dependências preparadas; lockfile criado. ci é a instrução reprodutível para novas cópias; nesta execução foi usado install. |
| Backend | ./scripts/maven.ps1 verify | **8 testes, 0 falhas, 0 erros, 0 ignorados; BUILD SUCCESS**. JAR executável gerado. |
| Frontend — tipos | ./scripts/npm.ps1 run typecheck | Passou. |
| Frontend — lint | ./scripts/npm.ps1 run lint | Passou, sem warnings. |
| Frontend — testes | ./scripts/npm.ps1 test | **3 testes aprovados**, em 1 arquivo. |
| Frontend — build | ./scripts/npm.ps1 run build | Passou; Vite 8.3.8 gerou dist/. |
| Dependências frontend | ./scripts/npm.ps1 audit --json | **0 vulnerabilidades reportadas** na consulta final. Não substitui revisão de segurança ou auditoria do backend. |
| Ambiente real local | postgres.ps1 start; java -jar ... --spring.profiles.active=local; npm.ps1 run dev | Flyway aplicou/validou V1 e aplicação iniciou com papéis separados. |
| Comunicação pelo proxy | Requisições HTTP a 127.0.0.1:5173 | Frontend HTTP 200; /api/auth/csrf HTTP 200, cookie HttpOnly/SameSite=Lax; /api/foundation sem sessão HTTP 401. Token/segredos não impressos. |
| Administração sem entrada | java -jar ... --access-admin=initialize, sem fornecer PIN | Comando não web carregou banco/migração e recusou a entrada encerrada; nenhum PIN definido. Caminhos de inicialização/reset efetivos cobertos em testes isolados. |
| Preservação/documentação | Get-FileHash, inventário, validação de links locais | Fontes preservadas; documentos e instruções revisados. |

Os oito testes de integração cobrem ausência de PIN padrão e limites do papel runtime; CSRF/rotas/rotação/logout; hash e janela de bloqueio; tentativas concorrentes; expiração por inatividade e absoluta; recuperação/revogação entre dispositivos; troca de PIN; validação e erros sem eco da credencial. Executam HTTP real e PostgreSQL 18.6 descartável, não H2 nem mocks de banco. Os três testes frontend cobrem indisponibilidade, CSRF/limpeza/ausência de armazenamento do PIN e entrada/saída mediante confirmação da API.

As primeiras execuções detectaram a ausência do starter de sessão JDBC e, depois, uma simulação incompleta de expiração no teste (coluna expiry_time isolada não determina a validade no Spring Session). A configuração foi corrigida; o teste agora altera a última atividade e comprova a existência da sessão persistida. A suíte final passou com papel runtime restrito.

O audit inicial apontou sete ocorrências moderadas em dependências de desenvolvimento. Ferramentas foram atualizadas e minimatch foi corrigido por override restrito a typescript-eslint; lint/testes/build e audit final passaram. Não foi usado audit fix --force. O pacote PostgreSQL portátil não inclui psql; o provisionamento foi ajustado para JDBC e validado. Nenhuma dessas falhas iniciais permanece bloqueante.

## Pendências e limites

- O responsável deve definir o PIN em terminal privado com `scripts/access.ps1 initialize`; não houve criação de credencial operacional pelo agente. Pode registrar seu nome como responsável pela recuperação antes de uso real.
- Homologação visual em dispositivos físicos, HTTPS/rede para vários dispositivos e infraestrutura de produção pertencem à Fase 7; não foram executadas nesta etapa.
- A JVM 23 emite aviso de instrumentação dinâmica do Mockito trazido pela infraestrutura de testes. Não causou falha; rever configuração de testes ao adotar futuramente outro JDK. Não há uso desse agente em produção.
- Provedores, orçamento, backup/restauração e implantação não foram definidos/configurados. Nenhum deploy ou serviço pago.
- P-03 a P-14 preservam as decisões de negócio: compras, cancelamentos, validade, ingredientes/receitas/formas, custeio, vendas, resultado, lista e comparação. Nenhum desses módulos foi iniciado.

## Executar localmente e próxima fase

Instruções completas no [README](../README.md). Com ferramentas/dependências já preparadas:

1. `./scripts/postgres.ps1 start`
2. `./scripts/access.ps1 initialize` — somente na primeira inicialização e em terminal privado.
3. `java -jar backend/target/segredinhos-backend-0.1.0-SNAPSHOT.jar --spring.profiles.active=local`
4. Em outro terminal: `./scripts/npm.ps1 run dev`
5. Abrir http://127.0.0.1:5173.

Os servidores iniciados para a verificação foram encerrados ao concluir; o banco local pode ser reiniciado pelo script. Nenhuma credencial ou dado foi apagado para essa parada.

Próxima etapa sugerida: **Fase 2 — cadastros básicos**, após avaliação desta entrega e autorização explícita. Não avançar automaticamente.
