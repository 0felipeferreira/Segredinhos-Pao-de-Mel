# Segredinhos Pão de Mel

Aplicação web da Esther. **Fases 1 a 3:** acesso por PIN, sessão protegida, layout responsivo, cadastros básicos, compras com rascunhos e controle de estoque por lote/validade. Receitas/produção, vendas e financeiro aguardam suas fases. Resultados e roteiro manual de compras/estoque em [RELATORIO_FASE3.md](docs/RELATORIO_FASE3.md).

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

**Neste ambiente o PIN já está configurado, conforme a homologação local. Use o PIN existente. As instruções de inicialização abaixo destinam-se somente a uma base nova, ainda sem acesso.**

Nenhum PIN padrão foi criado. Depois do build e com o PostgreSQL ativo, em terminal interativo:

```powershell
./scripts/access.ps1 initialize
```

O comando aplica as migrações, solicita o PIN de 8 dígitos duas vezes **sem exibi-lo** e encerra. Não aceita PIN em argumento ou arquivo. Sequências simples são recusadas. Execute no terminal normal, não em painel que redirecione a entrada ou não disponha de console.

Se esquecer o PIN, o responsável com acesso administrativo local executa `./scripts/access.ps1 reset`. Esse procedimento, escolhido pelo solicitante, redefine o PIN e encerra todas as sessões. A interface também permite trocar o PIN usando o atual. Detalhes em [SEGURANCA.md](docs/SEGURANCA.md).

## Executar

Terminal 1, a partir da raiz:

```powershell
java -jar backend/target/segredinhos-backend-0.3.0-SNAPSHOT.jar --spring.profiles.active=local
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

Os arquivos ESPECIFICACAO.md e PROMPT_INICIAL_CODEX.md foram preservados. Somente as decisões posteriores explicitamente autorizadas substituem propostas da especificação. A Fase 3 foi autorizada e implementada; a Fase 4 exige nova autorização.

## Cadastros básicos — Fase 2

Depois de entrar com o PIN existente, a página inicial mostra os acessos a Ingredientes, Mercados e Formas, além da alteração de PIN. Use o menu lateral no computador ou o botão Menu no celular/tablet para navegar entre módulos. A opção Sair permanece disponível no cabeçalho. Cada combinação ingrediente/marca tem cadastro próprio; as apresentações ficam no link Apresentações de cada ingrediente. Os sabores são fixos: Chocolate e Doce de Leite.

### Páginas e navegação

| URL | Página |
|---|---|
| `/` | Boas-vindas, acessos aos módulos e alteração de PIN |
| `/ingredientes` | Ingredientes e marcas |
| `/ingredientes/{id}/apresentacoes` | Apresentações comerciais do ingrediente |
| `/mercados` | Mercados e filiais |
| `/formas` | Formas e rendimentos |
| `/compras` | Histórico de compras e rascunhos |
| `/compras/nova` | Criar rascunho e continuar com os itens |
| `/compras/{id}` | Editar rascunho, confirmar ou consultar/estornar compra |
| `/estoque` | Saldos de todos os ingredientes e alertas |
| `/estoque/{ingredientId}` | Lotes, origens e movimentos do ingrediente |

O frontend usa React Router com histórico do navegador. Voltar/Avançar, links diretos e atualização de páginas internas são suportados pelo servidor Vite usado no desenvolvimento. A sessão é verificada ao abrir e ao mudar de página; sem sessão válida, a tela pede o PIN e não carrega os cadastros. Após entrar por um link interno, a página solicitada é mantida. URLs desconhecidas mostram uma página com retorno ao início.

Após instalar novas dependências, reinicie somente o frontend: Ctrl+C no terminal do Vite e `./scripts/npm.ps1 run dev`. Se a porta 5173 já estiver ocupada por uma instância funcional, não inicie outra. Em uma nova cópia, execute `./scripts/npm.ps1 ci` antes de iniciar. O backend e o banco não precisam ser alterados para esta navegação.

Quando houver implantação aprovada, o servidor de arquivos do frontend deverá encaminhar URLs internas para `index.html`, mantendo `/api` direcionado ao backend. O Vite já fornece esse comportamento localmente; não abrir os arquivos de dist diretamente. Não houve configuração de hospedagem nesta entrega.

Verificações e roteiro manual da refatoração: [RELATORIO_NAVEGACAO_FASE2.md](docs/RELATORIO_NAVEGACAO_FASE2.md).

Unidades-base: g, ml e un. Nas apresentações, kg converte explicitamente para g e L para ml (fator 1.000). Não há conversão entre massa e volume. Conteúdo usa decimal exato, até 12 dígitos inteiros e 6 decimais; a API transmite conteúdo/conversão como texto para preservar precisão no navegador. Formas exigem rendimento inteiro positivo, até 2.147.483.647 unidades. Preços pertencem às compras futuras.

Nome/marca, nome/filial e código de forma são únicos, inclusive entre inativos, ignorando caixa e espaços excedentes. Filial vazia equivale à ausência de filial. Não há exclusão; use Inativar/Reativar. A unidade-base e as medidas de uma apresentação existente não são editáveis: inative a apresentação e crie outra para um novo tamanho. Alterações futuras nos catálogos não poderão reescrever transações históricas, a serem modeladas nas próximas fases.

O Flyway aplica V2 na primeira inicialização da versão 0.2, preservando V1 e o acesso existente. Nenhum cadastro operacional é inserido automaticamente. Se houver uma instância antiga na porta 8080, encerre-a com Ctrl+C no terminal dela e inicie o novo JAR; a aplicação antiga não oferece estas APIs. Não inicialize nem redefina o PIN existente.

API protegida: GET/POST `/api/catalogs/ingredients`, `/markets`, `/molds`; PUT nas mesmas rotas com `/{id}`. Apresentações: GET/POST `/api/catalogs/ingredients/{ingredientId}/packages` e PUT com `/{id}`. GET `/api/catalogs/flavors` retorna os dois sabores. Mutações exigem sessão e CSRF. Respostas: 201 criação, 200 consulta/edição, 400 dados inválidos, 404 inexistente, 409 duplicata, 401 sem sessão e 403 sem CSRF. Não existe endpoint DELETE.

## Compras e estoque — Fase 3

Em Compras → Nova compra, selecione mercado/filial ativos e a data. Salve o cabeçalho para abrir o rascunho persistente e adicionar itens. Cada item escolhe ingrediente/marca e apresentação ativos, quantidade inteira positiva de pacotes, preço positivo por pacote e validade. A data da compra deve ser até hoje; a validade não pode anteceder a compra. Linhas com preços/validades diferentes originam lotes separados.

O rascunho fica salvo em Compras e pode ser retomado após fechar o navegador. Apenas itens efetivamente salvos são persistidos; campos ainda não enviados não são salvos automaticamente. É possível editar mercado/data, adicionar, editar e remover itens enquanto o estado for Rascunho. A remoção é lógica e não apaga registros do banco. Rascunhos não alteram estoque.

Confirmar compra exige revisão da ação e grava todos os lotes/movimentos em uma transação. Cadastros são revalidados na confirmação; se algum foi inativado, corrija o rascunho ou reative o cadastro. Uma compra confirmada fica somente para consulta ou estorno. Para corrigir, estorne e registre nova compra; histórico original e movimentos permanecem. Não há estorno parcial. Estornos duplicados não geram novos movimentos, e lotes consumidos têm o estorno bloqueado.

Estoque lista ingredientes ativos e inativos, inclusive sem entradas. O saldo é a soma dos movimentos, sem saldo paralelo no cadastro. Registrado mantém os lotes vencidos; utilizável exclui validade igual ou anterior a hoje, por decisão explícita do proprietário de bloquear desde o início do dia da validade. A tela mostra separadamente o saldo vencido/bloqueado pela validade de hoje. Alertas próximos incluem os próximos 15 dias; lotes já bloqueados também aparecem na API de alertas. Datas são calculadas em America/Araguaina, independentemente do fuso da sessão PostgreSQL/JVM.

Não há baixa por produção, perda/descarte automático, receitas, vendas, lista automática, comparação de preços ou relatório financeiro. FEFO está aprovado como política para futura baixa por lote, ainda não implementada.

Limites técnicos: pacotes de 1 a 2.147.483.647; preço por pacote até 999.999.999.999,99, com 2 decimais. Quantidades e valores são calculados com BigDecimal/NUMERIC, enviados como texto decimal para preservar precisão no frontend. Preços não ficam no cadastro da apresentação. Nome/marca, descrição/conteúdo/unidade e mercado/filial são preservados no histórico do lançamento.

Todas as mutações de compra exigem CSRF e header `Idempotency-Key` UUID. O cliente mantém a mesma chave para a mesma requisição após falha de rede. As revisões detectam alterações concorrentes; em conflito, atualize a compra e confira seu estado antes de editar novamente. Confirmação e estorno repetidos não duplicam estoque, inclusive após reabrir a página. Em resposta perdida na criação do rascunho, consulte Compras para localizar o registro antes de iniciar outro.

API: GET/POST `/api/purchases`, GET/PUT `/api/purchases/{id}`, PUT `/api/purchases/{id}/items/{itemId}`, POST nas ações `/items/{itemId}/remove`, `/confirm` e `/reverse` da compra. Consultas GET `/api/stock`, `/api/stock/{ingredientId}` e `/api/stock/alerts`. Detalhes em [RELATORIO_FASE3.md](docs/RELATORIO_FASE3.md).

O novo JAR é 0.3.0-SNAPSHOT. Encerre a instância antiga do backend antes de iniciar a nova na porta 8080; não apague .local/ nem reinicialize o PIN. Flyway aplicará V3 na primeira inicialização, preservando V1/V2 e os cadastros. O script access.ps1 somente mudou a referência ao JAR; a política de acesso permanece igual.
