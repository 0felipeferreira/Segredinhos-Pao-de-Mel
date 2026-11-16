# Relatório — Fase 3: compras e controle de estoque

Data: 16/11/2026. Escopo autorizado pelo solicitante no anexo “IMPLEMENTAÇÃO DA FASE 3”, com decisão complementar de bloquear o lote desde o início do dia da validade. Implementação da Fase 3 concluída; aceite operacional manual pelo proprietário. Nenhum commit, push ou deploy. Fase 4 não iniciada.

## Entrega

- Compras em rascunho com data/mercado/filial e itens; persistência no PostgreSQL para retomar pelo histórico. Cabeçalho e itens editáveis antes da confirmação, remoção lógica sem apagar linhas.
- Ingrediente/marca, apresentação, pacotes inteiros positivos, preço positivo por pacote e validade. Datas de compra até hoje, validade não anterior à compra. Revalidação de cadastros ativos ao salvar e confirmar; confirmação bloqueada se houve inativação durante o rascunho.
- Confirmação integral com lotes e entradas na mesma transação. Um lote por linha, preservando aquisição, preço e validade. Reenvios/concorrência não duplicam estoque.
- Saldo de todos os ingredientes, inclusive zero/inativos; registrado, utilizável, vencido/bloqueado hoje e próximo do vencimento. Quantidades em g/ml/un, kg→g e L→ml exatos. Alertas até 15 dias, sem apagar vencidos ou gerar perdas.
- Histórico e detalhes com snapshots de ingrediente/marca, apresentação/conteúdo/unidade e mercado/filial. Alterar os cadastros não reescreve compras anteriores.
- Estorno integral com movimentos vinculados às entradas originais, sem exclusão de histórico. Repetições são idempotentes; negativo e lotes consumidos bloqueiam a operação inteira. Correção exige novo lançamento.
- Páginas `/compras`, `/compras/nova`, `/compras/:id`, `/estoque`, `/estoque/:ingredientId`, integradas ao início/menu responsivo, protegidas pelo acesso existente.

RF-02/03/04/05/18 e parte de validade de RF-12 atendidos; lotes e rascunhos RF-19/22 agora expressamente aprovados neste escopo. Não há receita, produção, capacidade, custeio de produção/vendas, vendas, financeiro, lista automática ou comparação de preços. FEFO está registrado para futura baixa por lote, sem implementação de consumo nesta fase.

## Banco e integridade

V3__purchases_and_stock.sql cria purchases, purchase_items, stock_lots, stock_movements e purchase_operations. V1/V2, tabelas e dados existentes preservados. FKs sem cascatas destrutivas, estados e restrições positivas, índices de busca, unicidade de lote por item e de entrada/estorno por lote. A estrutura aceita futuro movimento de consumo, sem endpoint de consumo exposto agora.

Saldo é a soma dos movimentos; nenhum saldo paralelo é mantido no ingrediente/lote. Quantidade original registra o tamanho da aquisição. O trigger serializa movimentos por lote, rejeita negativo, entrada incompatível e estorno que não corresponda à entrada original ou cujo lote já tenha consumo. O runtime não pode editar/apagar movimentos. Somente a coluna id de stock_lots recebe UPDATE para permitir SELECT FOR UPDATE, mantendo origem/quantidade sem atualização. Referências impedem trocar a chave de lote já movimentado.

Compra bloqueada durante as mutações; revisões detectam edição concorrente. Uma chave UUID de idempotência é registrada com fingerprint do destino/tipo/conteúdo e referência à compra, na mesma transação da mutação. Reutilização com conteúdo diferente gera 409. Confirmação/estorno repetidos de compra já no estado final retornam sucesso sem criar novos lotes/movimentos. Falha desfaz dados e chave, permitindo repetir com segurança. Leituras de detalhes usam snapshot consistente.

Valores calculados em BigDecimal/NUMERIC; preço NUMERIC(14,2), pacotes inteiros até 2.147.483.647, conteúdo-base NUMERIC(21,6), quantidade de lote/movimento NUMERIC(31,6). Totais/saldos derivados e strings decimais no JSON evitam perda de centavos/medidas no JavaScript. Formatação monetária também evita ponto flutuante. Não houve nova dependência.

Dia operacional = Instant convertido explicitamente em America/Araguaina. A resposta posterior do solicitante resolveu a pendência do anexo: validade igual a hoje está bloqueada desde o início do dia. `usable` considera validade > hoje; `expired` agrupa vencidos e os já bloqueados pela validade de hoje, como explicado na tela. `nearExpiry` considera amanhã até hoje+15 dias, inclusive. A consulta de alertas inclui também os já vencidos/bloqueados, com saldo positivo. Sem limpeza automática de lotes.

## Contrato REST

Todas as rotas exigem sessão; POST/PUT exigem CSRF e Idempotency-Key UUID. A autenticação da Fase 1 não foi modificada.

| Método/rota | Função |
|---|---|
| GET /api/purchases | Histórico, incluindo rascunhos e estornadas, estado e total. |
| POST /api/purchases | Criar cabeçalho de rascunho, com UUID escolhido pelo cliente. |
| GET /api/purchases/{id} | Detalhes, itens, total, estado e revisão. |
| PUT /api/purchases/{id} | Editar mercado/data de rascunho com revisão. |
| PUT /api/purchases/{id}/items/{itemId} | Adicionar/editar item do rascunho com revisão. |
| POST /api/purchases/{id}/items/{itemId}/remove | Remover item logicamente. |
| POST /api/purchases/{id}/confirm | Confirmar todos os itens e gerar entradas. |
| POST /api/purchases/{id}/reverse | Estornar integralmente conforme regra. |
| GET /api/stock | Saldos por ingrediente e data/fuso da consulta. |
| GET /api/stock/{ingredientId} | Lotes, origens e histórico de movimentos. |
| GET /api/stock/alerts | Lotes com saldo positivo vencidos/bloqueados ou dentro da janela de 15 dias. |

Criação retorna 201 e demais sucessos 200; validação 400, sessão ausente 401, CSRF inválido 403, referência inexistente 404 e conflito 409. Serviços validam vínculos, atividade, estado, datas e precisão; o servidor recalcula medidas/valores, sem confiar em total enviado pelo cliente.

## Verificações

| Verificação | Resultado |
|---|---|
| Maven verify offline | BUILD SUCCESS; 16 testes backend, zero falhas/erros/ignorados; regressão de acesso/cadastros, cinco cenários amplos de compras/estoque e um ciclo de migração/reinicialização. JAR executável 0.3.0-SNAPSHOT. |
| npm test | 28 testes frontend aprovados em 3 arquivos. |
| npm run build | TypeScript/build Vite aprovados. |
| npm run lint e typecheck | Aprovados. |
| PostgreSQL descartável | Rascunho sem estoque, edição/remoção, confirmação/reenvio, concorrência, conversões g/ml/un, totais, lotes separados, alerta de 15 dias, hoje/vencido, saldo zero e estorno. |
| Atomicidade | Confirmação com cadastro inativo não deixa lotes parciais; estorno com um lote consumido não deixa estornos parciais; trigger recusa saldo negativo. |
| Histórico | Renomear/inativar catálogos não altera os snapshots de compras. |
| HTTP e segurança | APIs novas sem sessão recusadas, CSRF preservado, requisições inválidas rejeitadas; criação, consulta, confirmação, lotes/alertas e estorno por HTTP real. |
| Evolução/reinicialização | Base descartável migrada até V2 recebe fixtures de catálogo/acesso/sessão; V3 preserva tudo. Duas inicializações reais do Spring sobre o mesmo banco mantêm rascunho, compra confirmada e operações idempotentes. |
| Navegador | Chrome isolado, 1440×1000, 820×1180 e 390×844: criação/retomada por reload, confirmação, estoque, lotes, Voltar e estorno. Sem overflow horizontal; capturas inspecionadas. |
| Ambiente local existente | Backend anterior substituído pelo JAR 0.3 na porta 8080; Flyway validou V1/V2 e aplicou V3 sobre esquema v2 com sucesso. Frontend/URLs internas e CSRF via proxy respondem 200; compras/estoque sem sessão respondem 401. Nenhum cadastro/compra de teste foi inserido na base local. |

Fixtures ficaram exclusivamente no PostgreSQL descartável, nos mocks de Vitest ou no perfil isolado do navegador. A simulação de consumo do teste serve apenas para verificar o bloqueio de estorno; não existe consumo operacional implementado. Nenhum PIN real foi solicitado/usado nem houve inicialização/reset do acesso.

Evidências: backend/target/surefire-reports e .cache/phase3/results.json, capturas e script de navegador, todos gerados/ignorados. Testes visuais usam API simulada somente no perfil de teste; a persistência/consistência reais são verificadas pelo PostgreSQL e HTTP dos testes backend. Homologação com dados/PIN reais e dispositivos físicos permanece com o proprietário.

Ocorrências resolvidas: acesso direto a campo de repositório proxificado foi substituído por acesso via método; privilégio de travamento do PostgreSQL foi limitado à coluna id; teste da virada do dia levou à conversão explícita de Instant no fuso aprovado. O teste HTTP detectou datas JDBC serializadas como instantes, corrigidas para strings YYYY-MM-DD apenas nos contratos de compras/estoque, sem alterar a serialização global/autenticação. O primeiro empacotamento encontrou o JAR 0.2 aberto pela instância anterior, resolvido pelo versionamento da entrega como 0.3. O teste frontend passou a consultar o título do item sem confundi-lo com a opção do select. Avisos conhecidos de Mockito/JDK 23 e casts de estruturas de teste não afetam resultados.

## Arquivos criados e modificados

Novos: backend/src/main/java/br/com/segredinhos/purchases/PurchaseController.java, PurchaseService.java, PurchaseRepository.java, PurchaseErrors.java, StockController.java, StockService.java; V3__purchases_and_stock.sql; backend/src/test/java/br/com/segredinhos/PurchaseLifecycleTest.java; frontend/src/Purchases.tsx, Stock.tsx, purchasesApi.ts, Purchases.test.tsx; este relatório.

Modificados: backend/pom.xml (versão 0.3), AccessIntegrationTest.java; frontend/src/App.tsx, App.test.tsx, AuthenticatedLayout.tsx, api.ts; scripts/access.ps1 (somente caminho do JAR); README.md, docs/DECISOES.md, PENDENCIAS.md, PLANO_IMPLEMENTACAO.md e SEGURANCA.md. Sem alteração de ESPECIFICACAO.md, PROMPT_INICIAL_CODEX.md, migrações V1/V2 ou classes de autenticação.

## Como testar manualmente

Na conclusão desta execução, PostgreSQL, backend 0.3/8080 e frontend/5173 estão ativos. Abra o navegador diretamente; não inicie uma segunda instância nas mesmas portas. Os passos de inicialização abaixo são referência caso os processos sejam encerrados depois.

1. Com dependências preparadas, execute `./scripts/postgres.ps1 start` se o banco estiver parado. Mensagem “PostgreSQL local ativo” indica sucesso. Não apague .local/ nem inicialize novamente o PIN.
2. Se o backend antigo estiver na porta 8080, encerre-o com Ctrl+C no terminal dele antes de iniciar `java -jar backend/target/segredinhos-backend-0.3.0-SNAPSHOT.jar --spring.profiles.active=local`. V3 é aplicada automaticamente na primeira inicialização. Não execute duas instâncias na mesma porta.
3. Se necessário, execute `./scripts/npm.ps1 run dev` em outro terminal. Abra http://127.0.0.1:5173 e entre com o PIN existente.
4. Abra Estoque: ingredientes sem entradas devem mostrar zero. Em Compras → Nova compra, escolha mercado/filial ativos e uma data real até hoje. Clique em Salvar rascunho e adicionar itens.
5. Adicione somente compras e quantidades reais: ingrediente/marca, apresentação, pacotes inteiros, preço por pacote positivo e validade. Confira a conversão e o total. Cadastre linhas separadas para preços/validades diferentes. Use Editar item, Remover item e Editar mercado/data enquanto for rascunho.
6. Volte a Compras ou feche/reabra o navegador. Continue o rascunho salvo. Campos digitados mas ainda não salvos não são persistidos automaticamente. Confira que o estoque não aumentou enquanto rascunho.
7. Confirme a compra e revise a ação. Consulte Estoque, Ver lotes e Ver compra de origem. O saldo deve refletir os itens uma única vez, mesmo se atualizar a página.
8. Confira alertas de 15 dias com dados reais quando existirem. Lote cuja validade é hoje já está bloqueado no utilizável; saldo registrado/histórico permanecem. Não invente compras/validades operacionais para forçar alertas.
9. Para uma compra realmente lançada incorretamente, use Estornar compra e revise a ação. A compra continua no histórico; o saldo dos lotes fica zerado. Faça novo lançamento com os dados corretos. Não há estorno parcial ou de lote consumido.
10. Para validar múltiplos acessos, consulte o mesmo rascunho em dois navegadores autenticados e tente editar versões antigas: a revisão obsoleta deve ser recusada e pedir atualização. Não faça duplicação de compras reais para testar.
11. Saia e abra /compras, /estoque e URLs de detalhes: devem pedir PIN. Em janela estreita, use Menu e os links entre páginas. A aplicação mantém Voltar/Avançar e atualização de URLs internas.

Em falha de conexão, repita a mesma ação antes de mudar os campos, preservando a identificação para recuperação segura. Após reabrir a página, confira o estado/histórico antes de lançar de novo; confirmação e estorno continuam protegidos pelo estado persistido. Para resposta perdida na criação de rascunho, procure-o em Compras antes de criar outro.

## Pendências e limites

Não há decisão bloqueante da Fase 3 após J-18. Permanecem para a Fase 4 receita/configurações reais, método de custeio do consumo e autorização específica. FEFO já aprovado, execução futura. Estorno de lotes consumidos fica explicitamente bloqueado até regra própria. Sem perda/descarte, ajuste manual, estoque de produto pronto, consumo por produção ou relatórios financeiros.

Não foi feito commit/push. A próxima ação depende da avaliação do solicitante; não avançar à Fase 4.
