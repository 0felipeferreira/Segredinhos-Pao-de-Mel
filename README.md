# Segredinhos Pão de Mel

Fundação da aplicação web da Esther. **Somente Fase 1:** acesso por PIN, sessão protegida, layout responsivo e configuração de desenvolvimento/testes. Compras, estoque, receitas/produção, vendas e financeiro aguardam suas fases e não foram implementados.

Backend Java/Spring Boot com REST; frontend React/TypeScript/Tailwind com Vite; PostgreSQL, Maven, Flyway e JUnit. Interface pt-BR, moeda BRL e fuso de negócio **America/Araguaina**. A arquitetura foi avaliada e adotada conforme autorização do solicitante; [decisões](docs/DECISOES.md), [plano](docs/PLANO_IMPLEMENTACAO.md), [pendências](docs/PENDENCIAS.md), [segurança](docs/SEGURANCA.md) e [relatório da Fase 1](docs/RELATORIO_FASE1.md).

## Ferramentas

Verificadas no computador: Java/Javac 23, Node.js 20.11.0, npm 10.2.4 e Git 2.44.0. Maven, Docker e psql não foram encontrados no PATH. Java 23 executa o projeto, cujo alvo de compilação é Java 21; um JDK LTS 21/25 mantido é recomendável antes da operação real, sem necessidade de substituir a instalação para esta verificação local.

O Node global é antigo para a toolchain escolhida. Os scripts preparam **Maven 3.9.16**, **Node 24.22.3 LTS** (com npm próprio) e **PostgreSQL 18.6** portáteis no projeto. Não alteram PATH global, registro ou serviços do Windows; nenhuma permissão administrativa é necessária. Downloads exigem rede. Checksums dos arquivos portáteis são verificados. Os scripts de conveniência abaixo destinam-se a Windows x64/PowerShell.

## Preparar uma cópia local

Execute na raiz do projeto, em PowerShell:

```powershell
./scripts/bootstrap-tools.ps1
./scripts/npm.ps1 ci
./scripts/maven.ps1 verify
./scripts/postgres.ps1 start
```

Os caches Maven/npm e binários ficam em .cache/ e .tools/. O PostgreSQL persistente de desenvolvimento fica em .local/, escuta somente 127.0.0.1:55432 e gera suas próprias senhas locais aleatórias, sem PIN. A configuração privada é criada em .local/database.properties e carregada pelo backend. Não compartilhe nem versione essa pasta. A base de testes é separada e descartável.

Em caso de bloqueio da política do PowerShell, siga a política aprovada pelo responsável pelo computador; não é necessário alterar permanentemente políticas globais. Os scripts não fazem essa alteração.

## Inicializar o acesso

Nenhum PIN padrão foi criado. Depois do build e com o PostgreSQL ativo, em terminal interativo:

```powershell
./scripts/access.ps1 initialize
```

O comando aplica as migrações, solicita o PIN de 8 dígitos duas vezes **sem exibi-lo** e encerra. Não aceita PIN em argumento ou arquivo. Sequências simples são recusadas. Execute no terminal normal, não em painel que redirecione a entrada ou não disponha de console.

Se esquecer o PIN, o responsável com acesso administrativo local executa `./scripts/access.ps1 reset`. Esse procedimento, escolhido pelo solicitante, redefine o PIN e encerra todas as sessões. A interface também permite trocar o PIN usando o atual. Detalhes em [SEGURANCA.md](docs/SEGURANCA.md).

## Executar

Terminal 1, a partir da raiz:

```powershell
java -jar backend/target/segredinhos-backend-0.1.0-SNAPSHOT.jar --spring.profiles.active=local
```

Terminal 2, também na raiz:

```powershell
./scripts/npm.ps1 run dev
```

Abra **http://127.0.0.1:5173**. O frontend encaminha /api para 127.0.0.1:8080; as portas são fixas para evitar perder a configuração do proxy. Use o mesmo hostname. Não abra apenas index.html nem use o preview como substituto desse proxy.

O perfil local libera cookie sem Secure apenas para HTTP em loopback. O comportamento padrão exige HTTPS. Esta etapa não expõe o sistema à rede ou faz deploy; acesso real por outros dispositivos precisará da configuração HTTPS aprovada na fase de disponibilização.

Para parar, use Ctrl+C nos terminais web e:

```powershell
./scripts/postgres.ps1 stop
```

O banco mantém seus dados em .local/. Não apague essa pasta para resolver um erro sem avaliar o conteúdo. `./scripts/postgres.ps1 status` consulta o processo.

## Verificações

```powershell
./scripts/maven.ps1 verify
./scripts/npm.ps1 run typecheck
./scripts/npm.ps1 run lint
./scripts/npm.ps1 test
./scripts/npm.ps1 run build
./scripts/npm.ps1 audit
```

JUnit executa requisições HTTP reais contra Spring Boot e PostgreSQL descartável, validando acesso, CSRF, hash, limite persistente/concorrente, expiração, troca e recuperação. Vitest/Testing Library verifica estados de acesso, erros, envio de CSRF e ausência de persistência do PIN. Relatórios Maven ficam em backend/target/surefire-reports; resultados e limites da execução em [RELATORIO_FASE1.md](docs/RELATORIO_FASE1.md).

O override de minimatch aplica-se somente à dependência de desenvolvimento de typescript-eslint, para remover a versão afetada indicada pelo audit inicial; lint e build validam a compatibilidade. Não executar `npm audit fix --force` sem avaliar alterações de versões.

## Usar um PostgreSQL já existente

Alternativamente, configure DB_URL, DB_USER, DB_PASSWORD, DB_MIGRATION_USER e DB_MIGRATION_PASSWORD no ambiente; .env.example é referência e não contém segredos nem é carregado automaticamente. Não deixe uma configuração .local/database.properties contraditória: a configuração local usa propriedades Spring e pode ter precedência sobre os valores indiretos DB_*.

O responsável deve criar banco/papel migrador e papel `segredinhos_app`, conceder CONNECT/USAGE e permitir DDL apenas ao migrador. A migração concede DML das tabelas de acesso ao papel runtime quando ele existe. Não conectar o runtime como superusuário. Ver [SEGURANCA.md](docs/SEGURANCA.md). Nenhum serviço pago ou banco remoto foi configurado.

## Estrutura

```text
backend/                    Spring Boot, Maven, acesso/sessão, Flyway e JUnit
frontend/                   React, TypeScript, Tailwind, Vite e Vitest
scripts/                    Ferramentas e operação local no Windows
docs/                       Planejamento, decisões, segurança e evidências
.tools/ .cache/ .local/      Gerados localmente; ignorados pelo Git
```

Os arquivos ESPECIFICACAO.md e PROMPT_INICIAL_CODEX.md foram preservados. Somente as decisões posteriores explicitamente autorizadas substituem propostas da especificação; pendências de negócio não foram resolvidas por suposição. A Fase 2 exige nova autorização.
