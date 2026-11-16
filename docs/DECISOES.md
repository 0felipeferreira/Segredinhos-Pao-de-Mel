# Decisões e propostas — Segredinhos Pão de Mel

## Atualização documental — receita real da Esther, 16/11/2026

Fonte: receita fornecida pelo solicitante nesta sessão. Transcrição integral e limites em [RECEITA_ESTHER.md](RECEITA_ESTHER.md). Esta atualização prevalece sobre propostas históricas conflitantes de produção por forma/sabor e não autoriza a Fase 4.

| ID | Estado e decisão |
|---|---|
| J-19 | [CONFIRMADO] Uma receita completa é uma fornada de duas formas do mesmo tamanho: uma produz 50 unidades de chocolate, outra 50 de doce de leite; total 100. Sempre produzir ambos os sabores juntos; entrada do sistema em número inteiro positivo de fornadas, sem produção individual por sabor no processo atual. |
| J-20 | [CONFIRMADO] Receita real registrada nas medidas originais, separando massa, brigadeiro, doce de leite (500 g Itambé) e cobertura (1,5 kg de chocolate fracionado Harald Top). Não inventar marcas/conteúdo de embalagens, volumes ou conversões culinárias. Dados completos no documento de receita. |
| J-21 | [CONFIRMADO — limite da tarefa] Atualizar somente docs/, sem cadastro operacional, alteração de banco/funcionalidades ou baixa de estoque. Sem implementação da Fase 4, commit ou push. |

**[DERIVADO]** N fornadas inteiras positivas produzem 50N unidades de cada sabor e 100N no total. A receita informada é por duas formas conjuntamente, não por forma: não multiplicá-la por duas nem duplicar massa/cobertura em receitas independentes por sabor. O rendimento 50 por forma não identifica código/tamanho de forma existente. P-05 parcialmente resolvida pelos dados reais; equivalências e catálogos restantes continuam pendentes. P-06 resolvida quanto à produção conjunta fixa, não quanto a estoque insuficiente ou correções/retroatividade. Os grupos culinários não aprovam automaticamente modelo de tabelas de componentes ou regra de alocação de custo por sabor.

## Atualização — Fase 3, 16/11/2026

As decisões abaixo decorrem da autorização expressa no anexo “IMPLEMENTAÇÃO DA FASE 3” nesta sessão e da resposta complementar sobre o dia da validade. Prevalecem sobre as propostas históricas apenas nos escopos descritos.

| ID | Decisão aprovada |
|---|---|
| J-13 | Compras com mercado, data e itens; pacotes inteiros positivos, preço positivo, data de compra até hoje e validade não anterior à compra. Mercado, ingrediente e apresentação ativos em novos lançamentos; revalidar ao confirmar. |
| J-14 | Rascunhos persistidos, com edição/remoção de itens e sem estoque. Confirmação integral transacional, sem duplicação. |
| J-15 | Lotes por item de aquisição, separando compra/preço/validade; preservar quantidade original, origem e histórico de movimentos. Saldo calculado sem redundância, em g/ml/un e conversões exatas. |
| J-16 | Aviso de 15 dias, vencidos preservados e excluídos do utilizável; nenhum descarte/perda automática; America/Araguaina. FEFO aprovado exclusivamente como política de consumo futuro, sem baixa por produção nesta fase. |
| J-17 | Rascunho editável; compra confirmada corrigida por estorno rastreável e novo lançamento. Preservar original, impedir duplicação, negativo e estorno de lote já consumido até regra específica. |
| J-18 | Após a pergunta de esclarecimento, solicitante respondeu “Bloqueado desde o início do dia”. A convenção deixou de ser pendente: validade igual a hoje já não compõe saldo utilizável. |

Escolhas técnicas dentro da autorização: estados DRAFT/CONFIRMED/REVERSED; confirmação e estorno de toda a compra; um lote por linha efetivada; linhas removidas de rascunho recebem flag lógica. UUIDs e revisão otimista; Idempotency-Key persistida com SHA-256 do tipo/destino/conteúdo da requisição na mesma transação. Reenvio idêntico retorna referência anterior; reutilização para conteúdo diferente gera conflito. A compra é travada para edição/confirmação/estorno; os lotes são travados em ordem estável no estorno. O saldo vem exclusivamente dos movimentos. Índices únicos impedem entrada/estorno duplicado, e trigger bloqueia movimento negativo ou estorno incompatível/consumido. Movimentos não recebem UPDATE/DELETE; a coluna id de stock_lots recebe UPDATE apenas para permitir o bloqueio FOR UPDATE do PostgreSQL, sem permissão para alterar quantidade/origem. Futuro consumo usará estrutura por lote; não há endpoint/tela para consumo nesta entrega.

Preços NUMERIC(14,2), quantidades de pacotes inteiras até 2.147.483.647, conteúdo-base NUMERIC(21,6) e quantidade original/movimentos NUMERIC(31,6) acomodam o produto dos limites aprovados nos cadastros. Totais e saldos são derivados; medidas/valores decimais são strings no JSON. Snapshots dos catálogos são capturados no salvamento do cabeçalho/item e ficam congelados após confirmar. O método de valorização do consumo na produção continua pendente para a Fase 4; valor de aquisição não equivale a custo de produção/venda.

Fase 3 exclusivamente; não autoriza receitas, produção, vendas, financeiro, lista, comparação, deploy, commit ou push. Relatório: [RELATORIO_FASE3.md](RELATORIO_FASE3.md).

## Atualização — navegação da Fase 2, 16/11/2026

J-12 — [CONFIRMADO] Solicitante autorizou refatorar somente a navegação e a apresentação do frontend: início em `/`, módulos em `/ingredientes`, `/mercados`, `/formas`, layout compartilhado, menu lateral/compacto, histórico do navegador, URLs internas e proteção por PIN. Sem alteração das regras de negócio, backend, banco ou cadastros existentes; Fase 3 continua sem autorização.

Escolha técnica: React Router em modo declarativo, BrowserRouter/Routes/Route, Link/NavLink e rota adicional `/ingredientes/:ingredientId/apresentacoes`. Componente genérico de cadastros reaproveitado com módulo explícito; formulário e serviços HTTP mantidos. Sessão revalidada a cada URL, antes da exibição dos cadastros; resposta 401 das APIs também retorna à entrada. Os sabores permanecem fixos e a página inicial não cria indicadores de negócio.

Relatório em [RELATORIO_NAVEGACAO_FASE2.md](RELATORIO_NAVEGACAO_FASE2.md). As atualizações anteriores abaixo continuam vigentes nos respectivos escopos.

## Atualização — Fase 2, autorizada pelo solicitante em 16/11/2026

A mensagem de autorização nesta sessão aprovou exclusivamente os cadastros básicos. Este registro posterior prevalece sobre o planejamento histórico abaixo no escopo da Fase 2.

| ID | Decisão aprovada |
|---|---|
| J-05 | Cada combinação ingrediente/marca possui cadastro próprio. |
| J-06 | Unidades-base g, ml e un; conversões explícitas kg→g e L→ml. Sem conversão massa↔volume. |
| J-07 | Múltiplas apresentações por ingrediente, com descrição e conteúdo obrigatórios; preços somente nas compras futuras. |
| J-08 | Mercado com nome obrigatório e filial opcional; identidade composta por nome/filial. |
| J-09 | Forma com código único, descrição opcional e rendimento inteiro positivo obrigatório. |
| J-10 | Cadastros inativáveis, sem exclusões que prejudiquem referências históricas; sabores exclusivamente Chocolate e Doce de Leite. |
| J-11 | Preservar autenticação, tecnologias e convenções vigentes; implementar banco/API/telas/validações/testes/documentação. Nenhum dado fictício operacional, compra, estoque, produção, venda ou financeiro. Fase 3 exige autorização. |

Escolhas técnicas dentro desta autorização: UUIDs, índices únicos que incluem inativos e ignoram caixa/espaços excedentes, filial ausente normalizada para texto vazio; conteúdo NUMERIC(18,6), limitado na entrada a 12 dígitos inteiros e 6 decimais; rendimento INTEGER positivo. Quantidades decimais são transmitidas como texto na API para evitar perda de precisão no JavaScript. Não há DELETE na API e o runtime não recebe DELETE/TRUNCATE/DDL nos catálogos. Unidade-base do ingrediente e conteúdo/unidade da apresentação são imutáveis; um novo tamanho exige outra apresentação, mantendo a anterior inativa. Nome/descrição, rendimento e estado ativo são editáveis; as futuras transações precisarão preservar snapshots dos dados usados, sem recalcular o passado.

Backend mantém controllers finos e serviço JDBC parametrizado, com transações nas operações que bloqueiam ingrediente/apresentação. A API fecha os sabores em uma lista constante, sem CRUD nem dados operacionais fictícios. Migração V2 não insere catálogos e não modifica V1 ou tabelas de acesso. O backend passa a 0.2.0-SNAPSHOT; somente a referência ao JAR no script administrativo muda, sem alteração do procedimento de PIN.

Entrega em [RELATORIO_FASE2.md](RELATORIO_FASE2.md). Regras de compras, validade, custeio, produção e vendas continuam pendentes.

Atualizado em 16/11/2026. Fase 0 aceita; Fase 1 autorizada. Este registro preserva as pendências de negócio das fases posteriores.

Fontes: [especificação](../ESPECIFICACAO.md), lida integralmente, [instruções iniciais](../PROMPT_INICIAL_CODEX.md) e autorização desta execução. Este documento não substitui a especificação.

## 1. Convenções e registro de aprovação

- **[CONFIRMADO]**: requisito ou limite explicitamente definido pelo solicitante.
- **[DERIVADO]**: consequência técnica de uma necessidade confirmada, sem escolher uma solução específica.
- **[SUGESTÃO]**: proposta técnica ou operacional sem aprovação.
- **[PENDENTE]**: resposta ainda necessária, com fase afetada em [PENDENCIAS.md](PENDENCIAS.md).

As decisões J-01 a J-04 abaixo substituem a proposta Next.js da Fase 0. As propostas de negócio A-04 a A-07 permanecem pendentes, salvo as convenções explicitamente aprovadas. Uma futura aprovação deve registrar ID, escopo, data, responsável e referência à manifestação do solicitante. A Fase 1 não autoriza compras, FEFO, custeio, produto pronto ou implantação. Não registrar PIN ou outros segredos neste histórico.

## Arquitetura aprovada e decisões da Fase 1

| ID | Estado e origem | Decisão |
|---|---|---|
| J-01 | [CONFIRMADO] Solicitante, autorização da Fase 1 em 16/11/2026; adoção condicionada à análise técnica delegada | Backend Java com Spring Boot; frontend React/TypeScript/Tailwind; PostgreSQL; API REST; Maven; Flyway; JUnit e ferramentas adequadas no frontend. Avaliação sem impedimento relevante, arquitetura adotada. |
| J-02 | [CONFIRMADO] Solicitante, mesma mensagem | Web responsiva; pt-BR, BRL e **America/Araguaina**. A proposta America/Sao_Paulo foi substituída. |
| J-03 | [CONFIRMADO] Solicitante, resposta à pergunta sobre recuperação | Recuperação por procedimento administrativo local, com acesso ao computador/banco; redefine o PIN e encerra as sessões. A alternativa de código de recuperação foi apresentada e não foi escolhida. |
| J-04 | [CONFIRMADO] Solicitante, autorização da Fase 1 | Git, estrutura, configurações, autenticação backend, README e testes iniciais. Sem deploy, serviços pagos ou módulos de negócio. Instalações fora do projeto exigem nova permissão. |

**Avaliação:** a interface atende RNF-01/02 e o backend protege RF-17. PostgreSQL atende persistência entre dispositivos (RNF-03) e oferece transações para integridade (RNF-04). Spring permite serviços transacionais e Flyway preserva evolução do esquema. BigDecimal/NUMERIC poderão atender custeio e medidas sem flutuação binária. Não há incompatibilidade com RF-01 a RF-18; suas regras de negócio continuam condicionadas às decisões das fases correspondentes. Maven e JUnit são adequados ao backend Java. A separação frontend/API exige duas aplicações locais e tratamento explícito de cookie/CSRF; o proxy /api evita CORS desnecessário na fundação. Provedores de hospedagem permanecem indefinidos.

**Escolhas de implementação por delegação técnica, sem atribuir ao solicitante aprovação individual de cada parâmetro:** Java alvo 21 (JDK 23 instalado é compatível), Spring Boot 4.1.2, Maven 3.9.16, React, Vite 8, Tailwind 4, TypeScript, Vitest/Testing Library e ESLint 10. Versões resolvidas do frontend estão no lockfile. Ferramentas portáteis/cache ficam em .tools/ e .cache/, sem PATH global. PostgreSQL 18.6 local; nenhuma contratação. O backend usa Spring JDBC e consultas parametrizadas; ORM não é necessário para o esquema de acesso desta fase.

**Segurança adotada tecnicamente na Fase 1:** PIN de 8 dígitos sem sequências triviais; Argon2id com salt aleatório, 19 MiB, 2 iterações e paralelismo 1; 5 falhas por janela de 15 minutos, com bloqueio global temporário de 15 minutos persistido e serializado por bloqueio no banco. O limite global protege o acesso único contra tentativas distribuídas, mas pode causar indisponibilidade temporária sob ataque. Não há bloqueio permanente nem contador só em memória. O limite pode ser ajustado após avaliação de uso.

Spring Security e Spring Session JDBC gerenciam sessões opacas, rotação ao entrar, cookies HttpOnly/SameSite=Lax e Secure por padrão; expiração por 30 minutos de inatividade e 12 horas absolutas. Credencial alterada ou recuperada incrementa uma versão verificada nas requisições e revoga sessões. Adota-se o formato de sessão do Spring, substituindo a antiga sugestão de token próprio cujo hash seria armazenado no banco. Não foi criado Supabase Auth, login/senha padrão ou cadastro de usuários.

Inicialização e recuperação exigem terminal administrativo local e leitura sem eco. Nenhum PIN real foi criado nesta execução. O perfil local permite cookie HTTP somente para desenvolvimento em loopback; acesso remoto/móvel exige uma configuração HTTPS aprovada na fase de disponibilização. Segredos de banco de desenvolvimento são gerados aleatoriamente pelo script local e ignorados pelo Git; não são credenciais de produção ou valores fixos no código.

Referências: [requisitos do Spring Boot](https://docs.spring.io/spring-boot/system-requirements.html), [Spring Session JDBC no Boot](https://docs.spring.io/spring-boot/reference/web/spring-session.html), [CSRF no Spring Security](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html), [Vite](https://vite.dev/guide/) e [Tailwind com Vite](https://tailwindcss.com/docs/installation/using-vite). A política concreta de PIN/tentativas é decisão técnica deste projeto.

## 2. Decisões já confirmadas

| ID | Estado | Definição e origem |
|---|---|---|
| C-01 | [CONFIRMADO] | Sistema web simples para Esther, único usuário operacional, acessível por celular, tablet e computador; prioridade às compras no celular. Especificação §§1, 5.1; RNF-01/02. |
| C-02 | [CONFIRMADO] | Acesso por PIN, sem login tradicional de usuário/senha. Não validar credencial apenas no frontend. RF-17 e instruções iniciais, regra 4. |
| C-03 | [CONFIRMADO] | Apenas pães de mel de chocolate ou doce de leite; massa/cobertura de chocolate, receita e marcas padronizadas. Dados reais ainda serão fornecidos. Especificação §3.1. |
| C-04 | [CONFIRMADO] | Compras registram ingrediente, mercado, data, quantidade de pacotes, preço por pacote e validade; preservam histórico e alimentam estoque. Momento exato da efetivação permanece aberto. RF-03/04/05. |
| C-05 | [CONFIRMADO] | Estoque inicial zero, sem importação; acompanhar quantidade, validade, insuficiência e capacidade de produção. RF-02/11/12/18. |
| C-06 | [CONFIRMADO] | Cadastrar ingredientes/marcas, receitas, formas e rendimentos; produção calcula unidades e baixa ingredientes. RF-01/07/08/09/10. |
| C-07 | [CONFIRMADO] | Registrar cada venda com quantidade, sabor, canal/forma e desconto/reajuste; acompanhar gastos, custos por fornada/unidade e resultado ligado às vendas. RF-14/15/16. |
| C-08 | [CONFIRMADO] | Gerar lista de compras e consultar comparação histórica entre mercados. Critérios ainda pendentes. RF-06/13. |
| C-09 | [CONFIRMADO] | Primeira versão controla ingredientes e despesas com ingredientes. Embalagens de venda, materiais auxiliares, demais despesas, perdas, desperdícios e ajustes manuais de estoque ficam fora do escopo. Especificação §1.3. |
| C-10 | [CONFIRMADO] | Não inventar dados reais nem aprovações; dados sintéticos exclusivamente em testes identificados. Não ampliar para clientes, fiscal, pagamentos, múltiplos perfis, offline ou produto pronto sem autorização específica. Instruções iniciais e especificação §1.4. |
| C-11 | [CONFIRMADO — histórico] | A primeira execução limitou-se à Fase 0 e a docs/. Limite substituído, somente para a Fase 1, pela autorização J-04. |
| D-01 | [DERIVADO] | Persistência centralizada para consultar os mesmos dados nos dispositivos conectados. RNF-03. |
| D-02 | [DERIVADO] | Integridade entre compras, estoque, consumo, produção e vendas. O mecanismo específico continua proposto. RNF-04. |
| D-03 | [DERIVADO] | Gasto de compra, custo consumido na produção e custo das unidades vendidas são grandezas distintas. Especificação §3.5. |

## 3. Propostas originais e situação atual

### A-01 — Stack e implantação [HISTÓRICO SUPERADO; P-01 resolvida para desenvolvimento local]

**Não implementar a proposta Next.js abaixo.** Foi registrada na Fase 0, não chegou a ser implementada e foi substituída por J-01. Supabase/Vercel não são provedores aprovados.

Recomendo uma aplicação modular única, com interface e backend no mesmo projeto, sem microsserviços:

| Camada | Proposta | Motivo e contrapartida |
|---|---|---|
| Aplicação | Next.js com App Router, React e TypeScript em modo estrito | Reúne páginas e operações de servidor, reduzindo projetos e contratos duplicados. Exige cuidado com autorização, cache e fronteira cliente/servidor. |
| Interface | Tailwind CSS, formulários responsivos e componentes pequenos | Agiliza consistência visual; requer convenções para legibilidade. Navegação final ainda precisa ser validada com Esther. |
| Servidor | Runtime Node.js; Route Handlers finos e serviços de domínio | Uma fronteira clara para sessão, validação e transações. As regras não ficam nos componentes de interface. |
| Dados | PostgreSQL; consultas parametrizadas com driver Postgres.js e migrações SQL versionadas | Transações e precisão decimal; SQL explícito exige disciplina na tipagem e manutenção. Não usar números de ponto flutuante para custeio. |
| Hospedagem de banco | Supabase como PostgreSQL gerenciado | Reduz administração da infraestrutura; cria dependência operacional de um provedor. Supabase Auth, Storage e Realtime não são necessários na proposta inicial. |
| Hospedagem web | Vercel | Integração com Next.js; avaliar limites, conexões, região e orçamento antes de contratar ou publicar. Não pressupor gratuidade ou plano comercial adequado. |
| Verificação futura | Vitest para domínio/integração, Playwright para fluxos e ferramentas de lint, formatação e tipos | Testes focados nos riscos de segurança, estoque e cálculo; nenhuma ferramenta instalada na Fase 0. |

Versões exatas e compatibilidade serão verificadas e fixadas em lockfile na Fase 1 autorizada. Não escolher versões por memória. O uso comercial, orçamento, região e rotina de backup dos provedores serão avaliados antes de qualquer contratação ou dado real.

**Alternativas:** React com Vite e uma API Node separada oferece implantação independente, mas acrescenta contratos, configuração e possivelmente CORS/cookies entre origens. PostgreSQL em outro provedor mantém o modelo de domínio, mas muda operação, backups e conexão. Um backend tradicional persistente simplifica conexões longas, em troca de mais administração. Recomendo Next.js integrado para o tamanho atual do projeto; não há aprovação de nenhuma opção.

O guia oficial do [Next.js sobre autenticação](https://nextjs.org/docs/app/guides/authentication) orienta verificar autorização nas entradas de servidor. A escolha de uma aplicação única é uma avaliação deste planejamento, não uma exigência do framework.

### A-02 — Arquitetura e autorização de dados [ATUALIZADA pela Fase 1]

Arquitetura vigente: navegador → React/Vite → /api (REST) → Spring Security → controllers → serviços Java → Spring JDBC/PostgreSQL. Flyway executa migrações com papel separado do runtime; o usuário da aplicação não tem DDL, propriedade ou acesso à escrita do histórico Flyway. Somente rotas de CSRF/entrada e erros mínimos são públicas. As demais exigem sessão; mutações, inclusive entrada/saída, exigem CSRF. O backend não habilita CORS genérico e o proxy local mantém a mesma origem no navegador.

**O texto e diagrama Next.js/Supabase abaixo são histórico da Fase 0, substituído por J-01.** Não há integração Supabase, chave pública ou RLS por identidade de PIN nesta implementação. Os princípios de privilégio mínimo, cache privado e validação de sessão permanecem aplicáveis.

Fluxo proposto:

```text
Celular / tablet / computador
             | HTTPS + cookie de sessão
             v
Next.js: páginas e endpoints
             | validação de sessão + entradas + proteção de mutações
             v
Serviços: acesso, cadastros, compras, estoque, receitas, produção, vendas, relatórios
             | regras de domínio e fronteira transacional
             v
Repositórios de dados -> PostgreSQL
```

Organização futura sugerida: `src/app` para rotas/layout, `src/modules` para os módulos, `src/server` para sessão/conexão, `src/shared` para medidas/dinheiro, `database/migrations` e `tests`. Essa estrutura é apenas documental nesta fase.

Todas as leituras e mutações de negócio passam pelo servidor e pela verificação central de sessão; proteger também páginas renderizadas no servidor e exportações. Não confiar em esconder botões ou redirecionar o navegador. Respostas autenticadas não devem entrar em cache público ou cache compartilhado entre sessões.

Com Supabase, proponho esquema de negócio não exposto à Data API e desativar a Data API se ela não for utilizada. Revogar acessos e execução desnecessários de `PUBLIC`, `anon` e `authenticated`. Credencial de migração fica separada do papel de runtime, que terá apenas os privilégios necessários, sem propriedade das tabelas, DDL ou `BYPASSRLS`. Não usar a conta `postgres` nem `service_role` como credencial cotidiana da aplicação.

RLS poderá reforçar o isolamento onde aplicável, com políticas específicas para o papel de servidor. **O cookie próprio de PIN não cria uma identidade Supabase Auth nem faz `auth.uid()` funcionar automaticamente.** A sessão é validada pelo backend; não prometer autorização RLS por usuário sem integração expressamente projetada e testada. Se houver futura exposição via Data API, revisar grants, RLS e funções antes de habilitá-la. A [documentação de segurança da Data API](https://supabase.com/docs/guides/api/securing-your-api) descreve essas fronteiras. Chaves privilegiadas podem ignorar RLS, conforme a [documentação de papéis](https://supabase.com/docs/guides/database/postgres/roles).

Para Vercel, avaliar conexão pelo pooler transacional, limitar o pool de cada instância e executar toda transação em uma conexão reservada até commit/rollback. Não depender de estado de sessão SQL entre transações. A [documentação de conexão do Supabase](https://supabase.com/docs/guides/database/connecting-to-postgres) explica os modos e restrições, incluindo prepared statements no pooler compartilhado. Consultas continuam parametrizadas mesmo quando prepared statements persistentes são desativados. Migrações usarão conexão apropriada e credencial separada.

### A-03 — PIN e ciclo de sessão [HISTÓRICO; implementação atual nas decisões J-01/J-03 acima]

A tabela original abaixo preserva o planejamento da Fase 0. A política efetiva é a descrita no início deste documento e em [SEGURANCA.md](SEGURANCA.md); o token próprio foi substituído por Spring Session, e a recuperação local foi explicitamente escolhida pelo solicitante. Não interpretar a tabela histórica como requisito adicional de implementação.

Proposta para aprovação conjunta, sem PIN real neste documento:

| Aspecto | Política proposta |
|---|---|
| Experiência | Um único acesso de Esther, somente PIN na rotina, sem cadastro público e sem perfis adicionais. |
| Comprimento | PIN numérico de 8 dígitos, preservando zeros à esquerda e rejeitando sequências triviais. Esse tamanho ainda não foi aprovado. |
| Inicialização | Operador autorizado executa procedimento administrativo, com entrada de PIN sem eco e sem argumento de linha de comando. Nenhuma rota pública para criar o primeiro PIN. Ambientes começam sem credencial padrão. |
| Verificação | No servidor, hash Argon2id com salt aleatório e parâmetros aferidos no runtime. Usar implementação mantida; scrypt é alternativa se Argon2id não for viável, com revisão registrada antes da implementação. |
| Tentativas | Contadores persistidos de forma atômica por origem e para o acesso único; proposta de 5 falhas em janela de 15 minutos, com atrasos e bloqueio temporário de até 15 minutos. Não depender da memória de uma instância serverless. Mensagens genéricas, sem PIN em logs. |
| Sessão | Token opaco aleatório de 256 bits, armazenando apenas seu hash no banco; cookie `Secure`, `HttpOnly`, `SameSite=Lax`, sem acesso por JavaScript. Renovar identificador ao autenticar. |
| Prazos | Expiração por 30 minutos de inatividade e limite absoluto de 12 horas; verificar no servidor. Sessões independentes nos dispositivos. |
| Mutações | Verificação de origem e proteção CSRF compatível com o framework; nenhum efeito de escrita via GET. Proteger inclusive troca de PIN e logout. |
| Troca | Exigir sessão válida e PIN atual; ao trocar, invalidar todas as sessões e exigir novo acesso nos dispositivos. |
| Recuperação | Procedimento administrativo autenticado pela posse das credenciais de administração da infraestrutura; redefinir PIN e revogar sessões. Sem perguntas pessoais, PIN mestre ou recuperação pública. |
| Saída e revogação | Logout revoga sessão no servidor e remove cookie; prever revogação de todas as sessões no procedimento administrativo. |

Os números acima são **parâmetros propostos**, não dados operacionais ou aprovações. Testar limites inclusive com requisições concorrentes e com tempo controlado. Antes de operar, documentar quem será o responsável pela inicialização e recuperação; não solicitar segredos no chat.

**Trade-offs:** PIN tem espaço de busca limitado; hash não impede tentativa online sozinho. Limitação global protege o acesso único, mas pode permitir bloqueio temporário provocado por terceiros; evitar bloqueio permanente e oferecer recuperação administrativa. Sessões no banco tornam logout e troca revogáveis, em troca de consultas adicionais. JWT sem estado facilita distribuição, mas dificulta revogação imediata; não é a recomendação inicial. Supabase Auth poderia reduzir parte do trabalho de sessão, mas o fluxo por PIN exigiria adaptação explícita; não criar conta/senha fictícia para simulá-lo.

O hash segue a orientação de [armazenamento de credenciais da OWASP](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html); os cuidados de cookie e expiração têm referência no [guia de sessões da OWASP](https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html). Os valores de tentativas e duração são propostas deste projeto, não prescrições dessas fontes.

### A-04 — Compras, estoque e transações [SUGESTÃO; P-03/P-04/P-09/P-13]

Há duas alternativas operacionais ainda abertas:

| Alternativa | Comportamento | Benefício e custo |
|---|---|---|
| A: entrada imediata por item | Após confirmação do servidor ao registrar o item no mercado, o estoque aumenta. Remover/abandonar exige estorno aprovado. | Mais próxima do pedido original de atualização durante a compra. Pode disponibilizar à produção um ingrediente ainda não comprado; corrigir após consumo exige regra específica. |
| B: rascunho de compra e confirmação | Registrar itens provisórios sem alterar saldo; efetivar tudo ao confirmar a compra. | Simplifica abandono e conferência. **Altera o instante originalmente solicitado e depende de aprovação explícita.** |

Recomendo B como proposta de consistência, mas não a considero autorizada. Nenhuma das alternativas autoriza ajuste manual geral, perdas ou descarte. Cancelamento de erro deve ser operação vinculada ao documento original e só será habilitado com regra aprovada. Definir também preço alterado no caixa, devolução à prateleira e compra abandonada.

Proponho entradas discriminadas por validade/custo e movimentos rastreáveis; agregados de estoque serão derivados dessas entradas ou mantidos na mesma transação. Lotes completos (RF-19), escolha FEFO e saldo utilizável continuam sem aprovação.

**Transação proposta de compra:** autenticar e validar; reservar chave idempotente; registrar cabeçalho/item e seus valores históricos; criar entrada/lote/movimentos apenas no evento de efetivação aprovado; confirmar tudo junto. Rascunho, se aprovado, não gera entrada nem gasto efetivado no relatório.

**Transação proposta de produção:** autenticar; reservar chave idempotente; bloquear os registros de saldo envolvidos em ordem estável; reler disponibilidade e receita aplicável; calcular consumo e custo no servidor; validar conforme política aprovada; registrar produção, consumos, movimentos e novos saldos; confirmar tudo ou desfazer tudo. A prévia da tela não substitui a validação dentro da transação.

Recomendo impedir saldo negativo. Bloqueios de linha com `SELECT FOR UPDATE` e ordem consistente são a primeira opção; isolamento serializável com repetição limitada de conflitos é alternativa. Não realizar chamadas de rede externas enquanto houver bloqueios. A documentação do [PostgreSQL sobre bloqueios](https://www.postgresql.org/docs/current/explicit-locking.html) fundamenta o mecanismo; aplicá-lo neste domínio é uma proposta do projeto.

Idempotência proposta: chave única por operação, vinculada ao conteúdo normalizado e ao resultado, persistida junto da mutação. Reenvio com a mesma chave e mesmo conteúdo retorna o resultado anterior; conteúdo diferente gera conflito. Se a rede cair após commit, recuperar o resultado pela mesma chave, sem repetir o estoque. Desabilitar botão sozinho não oferece essa garantia.

**Trade-offs atualizados para Java:** serviços com `@Transactional` e uma única conexão transacional permitem manter regras/testes no backend Java. Funções PostgreSQL são alternativa que transfere lógica para SQL e exige atenção a privilégios. Chamadas REST independentes não formam uma transação única. As transações de negócio só serão implementadas nas fases aprovadas; na Fase 1, o contador de tentativas e a troca/recuperação de credencial já usam transações.

### A-05 — Modelo conceitual e histórico [SUGESTÃO]

Os nomes a seguir descrevem entidades, não tabelas autorizadas para criar agora:

| Grupo | Entidades e vínculos propostos | Condição |
|---|---|---|
| Cadastros | Ingrediente/marca/unidade-base; apresentação comercial; mercado; forma/rendimento; variante de sabor | Fase 2 e definições de unidades/validações. Tamanho do pacote de ingrediente não é controle de embalagens de venda. |
| Compras | Compra → itens; item preserva quantidade, preço, tamanho/unidade do pacote, data, validade e mercado | P-03/P-13. Catálogo editado não pode alterar o histórico. |
| Estoque | Item de compra → entradas/lotes → movimentos e saldos remanescentes | P-04/P-09; RF-19 continua sugestão. |
| Receitas | Forma + sabor → versão de receita → ingredientes/quantidades | P-05/P-06. Componentes compartilhados opcionais, RF-21. |
| Produção | Fornada → consumo de ingredientes/entradas, receita e rendimento utilizados, custo atribuído | P-04/P-05/P-06. Itens-filhos se produção mista for aprovada. |
| Vendas | Venda → itens de sabor/quantidade/valor; alocação de custo conforme política | P-07/P-08/P-12/P-14. Não adicionar clientes. |
| Acesso | Configuração de credencial única, sessões e contadores de tentativas | A-03; sem usuários operacionais fictícios. |

Somente após autorização específica: rascunhos de compra (RF-22), saldo de produto pronto (RF-20), alocação venda/fornada e receitas por componentes (RF-21). Uma necessidade de custo de vendas não autoriza automaticamente um módulo de estoque de produtos prontos.

Recomendo chaves estrangeiras, restrições, valores decimais exatos para medidas e custo fracionário, centavos para preço de pacote e totais monetários quando adequado; definir escala e pontos de arredondamento antes do custeio. Conversão de massa, volume e unidade não é intercambiável sem dados reais. Manter data de negócio separada do instante de registro; preservar histórico de receita, pacote, rendimento, preço e custo usados na operação.

### A-06 — Custo, vendas e resultado [SUGESTÃO; P-04/P-07/P-08/P-12]

Recomendo custo dos lotes efetivamente consumidos e congelamento do custo da fornada. FEFO define ordem física de consumo; método de custo define valorização. São decisões relacionadas, mas distintas. Média ponderada é alternativa que simplifica valorização agregada e exige política consistente ao longo do histórico. Último preço é útil como referência, mas não representa necessariamente o custo do material consumido.

As relações conceituais seguem a especificação, sempre condicionadas aos dados e políticas aprovados:

```text
gasto de compra = pacotes efetivados × preço por pacote
entrada na unidade-base = pacotes × conteúdo do pacote
custo-base do lote = valor atribuído à entrada / quantidade-base recebida
custo consumido = soma(quantidade consumida de cada origem × custo-base aplicável)
custo da fornada = soma dos custos consumidos
custo unitário da fornada = custo da fornada / unidades produzidas (se maior que zero)
resultado sobre ingredientes = valor das vendas − custo atribuído às unidades vendidas
```

Desconto e reajuste entram no valor da venda conforme P-08, sem presumir formato. Não usar gasto mensal em compras como custo mensal de vendas. Receita recebida e faturamento também não são intercambiáveis enquanto P-12 estiver aberta.

Para vincular custos às vendas, apresentar duas opções ao chegar à Fase 5: alocação explícita de unidades vendidas às fornadas, sem criar automaticamente estoque de prontos; ou controle de prontos por sabor/fornada, se autorizado. A primeira ainda precisa de regra para distribuição, limites e prevenção de dupla alocação; a segunda aumenta o escopo e exige regras de saldo/saída. Sem método aprovado, não mostrar resultado aparentemente exato ou custo ausente como zero.

Proponho o rótulo “resultado sobre ingredientes”, pois outras despesas não entram no escopo; texto final pendente. Não se trata de apuração contábil de lucro líquido.

### A-07 — Validade, capacidade, lista e preços [SUGESTÃO]

- **P-09:** distinguir saldo registrado e utilizável; propor bloqueio do vencido na produção, sem zerar saldo ou registrar perda automaticamente. Prazo de alerta e inclusão de lotes próximos do vencimento precisam de resposta. Capacidade de produção usa somente saldo definido como utilizável.
- **P-05/P-06:** capacidade para uma configuração = mínimo dos pisos de saldo utilizável dividido pelo consumo por forma; unidades = formas × rendimento. Receita incompleta produz estado de configuração pendente, não capacidade zero enganosa. Capacidades isoladas por sabor não são somadas quando compartilham ingredientes.
- **P-10:** propor produção-alvo para calcular faltantes e separar avisos de validade. Não presumir estoque mínimo ou quantidade de reposição.
- **P-11:** propor preço normalizado por unidade-base, com marca/apresentação comparáveis, data e janela histórica visíveis. Só classificar uma cesta total com cobertura comparável de todos os seus itens; informar lacunas. Preço histórico não é cotação atual.
- **P-15 [CONFIRMADO]:** português brasileiro, BRL e fuso de negócio **America/Araguaina**, por decisão explícita J-02. Usar Instant para instantes e ZoneId de negócio para interpretação operacional; relatórios só nas fases autorizadas.
- **RNF-06/07 e RF-23:** propor acessibilidade, feedback de erro sem perder formulário, auditoria técnica mínima e testes críticos; gráficos continuam opcionais e dependem de aprovação.

### A-08 — Ambientes e operação [ATUALIZADA; Fase 1 local autorizada]

A Fase 1 local, instalação de dependências dentro do projeto e inicialização do Git foram autorizadas por J-04. Ferramentas portáteis não alteram instalações globais. PostgreSQL local tem autenticação SCRAM e papéis distintos; testes usam base PostgreSQL descartável. Implantação, provedores e uso de dados reais permanecem pendentes. O parágrafo seguinte é a recomendação histórica anterior à autorização.

Recomendo começar a Fase 1 apenas localmente, com banco de desenvolvimento/teste isolado, migrações de segurança e nenhum dado real de operação. A autorização da Fase 1 deve incluir instalação das ferramentas necessárias e inicialização do Git; nada disso foi feito nesta execução.

Não criar antecipadamente tabelas de compras, estoque ou custeio cuja semântica depende de fases posteriores. `.env.example` futuro contém apenas nomes e placeholders; segredos ficam fora do Git. Testes sintéticos não podem alimentar a operação real.

Antes da Fase 7: aprovar provedores, orçamento e região; separar credenciais/ambientes; definir retenção de backup e objetivos de recuperação; testar restauração em ambiente isolado; aprovar dados reais e implantação. Não assumir que existir backup gerenciado dispensa ensaio de restauração.

## 4. Histórico desta entrega

| Data | Registro | Estado |
|---|---|---|
| 16/11/2026 | Requisitos confirmados e limites extraídos dos documentos e da solicitação; propostas A-01 a A-08 redigidas. | Planejamento concluído; propostas sem aprovação. |
| 16/11/2026 | Solicitante aceitou Fase 0, autorizou Fase 1 e delegou adoção da arquitetura Java após avaliação; pt-BR/BRL/America/Araguaina confirmados. | J-01/J-02/J-04; proposta Next.js superada. |
| 16/11/2026 | Solicitante escolheu recuperação administrativa local após apresentação de alternativas. | J-03; código de recuperação não adotado. |

O [plano](PLANO_IMPLEMENTACAO.md) define os critérios por fase; [PENDENCIAS.md](PENDENCIAS.md) preserva as decisões de negócio ainda abertas. A Fase 2 depende de nova autorização.
