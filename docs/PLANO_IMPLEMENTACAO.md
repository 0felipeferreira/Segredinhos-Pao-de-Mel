# Plano de implementação — Segredinhos Pão de Mel

## Atualização — Fase 3, 16/11/2026

Fase 3 autorizada e implementada conforme J-13 a J-18: F3-01 migração V3; F3-02 formulário móvel com rascunhos; F3-03 confirmação transacional/idempotente; F3-04 estorno rastreável; F3-05 saldo, lotes, validade e histórico; F3-06 testes de concorrência, integração, reinicialização e interface. Relatório em [RELATORIO_FASE3.md](RELATORIO_FASE3.md).

Escopo RF-02/03/04/05/18 e validade de RF-12. Não há alerta de insuficiência por receita nem capacidade produtiva (Fase 4). Não há lista/comparação/relatórios financeiros (Fase 6). FEFO somente registrado para futura baixa. Fase 4 não iniciada e não autorizada. Seções abaixo preservam o planejamento histórico no alcance ainda aplicável.

## Situação vigente — 16/11/2026

Fases 0 e 1 concluídas conforme confirmação do solicitante. Fase 2 autorizada e implementada com as regras J-05 a J-11; banco, API, telas, validações e testes entregues. F2-01/F2-02/F2-03 concluídas. F2-04 verificada em banco descartável sem seeds operacionais e por sessões HTTP independentes; homologação em dispositivos físicos continua na Fase 7. Sem compras ou tela de estoque. Dados reais e aceite manual dependem do proprietário.

Resultados, limites e passos manuais em [RELATORIO_FASE2.md](RELATORIO_FASE2.md). Fase 3 não iniciada e sem autorização. O detalhamento das fases abaixo permanece como plano/histórico, com a condição de entrada da Fase 2 agora atendida.

Atualizado em 16/11/2026. **Fase 0 aceita e Fase 1 implementada/verificada, aguardando avaliação do solicitante.** Arquitetura vigente: Java/Spring Boot no backend; React/TypeScript/Tailwind no frontend; PostgreSQL, REST, Maven, Flyway, JUnit. Fase 2 e posteriores não autorizadas. Entrega e verificações da fundação em [RELATORIO_FASE1.md](RELATORIO_FASE1.md).

Fontes lidas integralmente: [ESPECIFICACAO.md](../ESPECIFICACAO.md) e [PROMPT_INICIAL_CODEX.md](../PROMPT_INICIAL_CODEX.md). Decisões e arquitetura em [DECISOES.md](DECISOES.md); perguntas, prioridades e riscos em [PENDENCIAS.md](PENDENCIAS.md).

## 1. Inspeção e limites da entrega original da Fase 0

A pasta não estava vazia: continha somente `ESPECIFICACAO.md` e `PROMPT_INICIAL_CODEX.md`. Não foram encontrados aplicação, manifestos de dependências, migrações, testes, configuração de infraestrutura, pasta docs/ preexistente ou AGENTS.md aplicável. `git status --short` informou que a pasta não é um repositório Git; não houve inicialização.

Nesta fase foram criados exclusivamente os três documentos em docs/. Os arquivos de origem foram preservados. Não foram instaladas dependências, criados banco/serviços, programados módulos ou inseridos dados reais/sintéticos.

**[CONFIRMADO]** Executar apenas uma fase por autorização. Cada etapa futura termina com relatório e parada para autorização da próxima. O detalhamento abaixo é plano proposto, não permissão para executá-lo.

## 2. Ordem, dependências e critérios de avanço

```text
0 Planejamento
  -> aprovação G-01/G-02 e convenções de G-03 ou adiamento explícito
1 Fundação e acesso
  -> autorização + definições de cadastros
2 Cadastros vazios, prontos para dados reais
  -> autorização + compras/cancelamentos/custeio/validade
3 Compras e estoque
  -> autorização + receita/forma/sabor/consumo/custo
4 Produção, capacidade e custo
  -> autorização + vendas/apropriação/recebimentos
5 Vendas e resultado
  -> autorização + lista/comparação/agregações
6 Painel e planejamento de compras
  -> autorização + infraestrutura/dados reais/operação
7 Homologação e disponibilização
```

Dependências principais:

| Dependência | Requisitos envolvidos | Regra para prosseguir |
|---|---|---|
| PIN e sessão no servidor → todos os dados | RF-17, RNF-03/04 | Acesso seguro desde a fundação; não abrir endpoints provisoriamente sem proteção. |
| Ingrediente/unidade/pacote/mercado → compra → saldo/histórico | RF-01/02/03/04/05/18 | Sem conversão aprovada e evento de efetivação, não gerar entrada definitiva. |
| Saldo utilizável + receita + forma/rendimento → capacidade e alertas de insuficiência | RF-07/08/11/12 | Falta de configuração é estado explícito; não inventar receita nem somar capacidades com insumos compartilhados. |
| Receita + saldo + consumo/custeio → produção e custo unitário | RF-09/10/16 | Baixa/custo só entram juntos conforme política aprovada. Receita real necessária para validação operacional. |
| Produção/custo + atribuição por unidade + valor de venda → resultado | RF-14/16 | Não substituir custo de vendas por gasto de compra ou custo ausente por zero. |
| Compras e datas → gasto mensal; estoque/objetivo → lista; histórico/cesta → comparação | RF-05/06/13/15 | Definir período/fuso, alvo e comparabilidade antes de recomendar valores finais. |

Rastreabilidade: os CA abaixo mantêm os estados da especificação. CA-17 a CA-20 e RF-19 a RF-23 continuam sugestões; incluí-los como verificações/itens condicionais não os transforma em requisitos aprovados. As propostas de implementação devem ser aprovadas antes da execução correspondente.

## 3. Fase 0 — planejamento e arquitetura

| Tarefa | Entrega verificável | Resultado |
|---|---|---|
| F0-01 | Ler ambos os documentos e inspecionar arquivos, instruções locais e estado Git | Concluído; situação inicial registrada na seção 1. |
| F0-02 | Separar confirmações, consequências, propostas e lacunas | Concluído em DECISOES.md e PENDENCIAS.md, sem aprovações inventadas. |
| F0-03 | Propor stack, acesso por PIN, transações, modelo conceitual e custeio com trade-offs | Concluído em DECISOES.md, A-01 a A-08; fontes técnicas primárias consultadas. |
| F0-04 | Decompor fases, dependências, verificações e critérios de conclusão | Concluído neste plano. |
| F0-05 | Indicar aprovações mínimas e verificar que as mudanças se limitam aos documentos autorizados | Concluído; G-01/G-02/G-03 em PENDENCIAS.md. |

Saída: três documentos revisados; nenhum código de produto. Requisitos analisados: RF-01 a RF-23, RNF-01 a RNF-07 e CA-01 a CA-20, respeitando seus estados. **Nenhum requisito de produto foi implementado ou testado operacionalmente nesta fase.**

## 4. Fase 1 — fundação

**Entrada atendida:** autorização do solicitante para somente esta fase; arquitetura Java avaliada e adotada, segurança delegada e recuperação local escolhida. pt-BR/BRL/America/Araguaina confirmados. Ambiente exclusivamente local, sem serviços pagos/deploy. Receita e políticas de compra não bloqueiam esta fundação.

| Ordem / tarefa | Entrega | Critério de conclusão |
|---|---|---|
| F1-01 | Registrar as escolhas aprovadas e preparar versionamento | DECISOES.md com origem da aprovação; Git inicializado se autorizado, arquivos de segredos ignorados e nenhum segredo versionado. |
| F1-02 | Criar backend Maven e frontend Vite; fixar dependências | Spring Boot/Java, Flyway e JUnit; React/TypeScript/Tailwind, lockfile, scripts de execução/build/tipos/lint/testes e convenções de estilo. |
| F1-03 | Separar cliente, servidor e domínio | backend/ com controllers/serviços Java e frontend/ React via REST; layout responsivo, carregamento/erro e nenhum módulo de negócio antecipado. |
| F1-04 | Preparar banco local e migrações de fundação | Conexão e aplicação das migrações em base isolada; papéis separados, privilégios mínimos e ambiente de teste distinto. Sem esquema que imponha decisões abertas de estoque/custo. |
| F1-05 | Implementar inicialização administrativa e PIN | Nenhum PIN padrão; criação administrativa protegida, hash seguro, falhas limitadas com estado persistente, sem credencial no navegador/logs. |
| F1-06 | Implementar sessões, saída, troca e recuperação | Cookie e sessão conforme política aprovada; expiração, revogação e recuperação verificadas em ambiente local; procedimento documentado sem segredos. |
| F1-07 | Proteger todas as entradas de dados e validar o conjunto | Leituras/mutações recusadas sem sessão, proteção CSRF/origem, cache privado e restrições do banco verificados; scripts de qualidade passam. |

**Verificação proposta:** testes de PIN incorreto/correto sem registrar o segredo; limites persistentes e concorrentes; expiração por inatividade/absoluta; logout, troca e recuperação invalidando sessões; requisição direta sem sessão e origem inválida recusadas; leitura direta por papéis públicos recusada. Fluxo mínimo de acesso em tela móvel e desktop. Migrações aplicadas do zero em banco descartável.

**Saída:** RF-17 e fundação para RNF-01/02/03/04; CA-15/16 e proteção técnica proposta de CA-20, no alcance da fundação. Sem alegar cobertura dos fluxos de compra/produção. Relatório da fase e nova parada.

## 5. Fase 2 — cadastros básicos

**Entrada:** Fase 1 aceita, autorização desta fase e definições de estrutura/unidades/validações de P-05. Os nomes, marcas e quantidades reais podem chegar depois; não preencher por conta própria.

| Ordem / tarefa | Entrega | Critério de conclusão |
|---|---|---|
| F2-01 | Definir e migrar cadastros aprovados | Ingredientes com marca/unidade-base, mercados, formas/rendimentos e sabores confirmados; apresentação comercial só no formato aprovado. Referências e restrições efetivas. |
| F2-02 | Criar telas de cadastro e consulta | Campos/erros compreensíveis e persistência protegida; Esther consegue inserir seus dados reais sem alteração de código. |
| F2-03 | Configurar medidas e conteúdo dos pacotes | Conversões explícitas entre unidades compatíveis; nenhuma conversão automática massa↔volume; alteração futura não reescreve histórico. |
| F2-04 | Verificar base vazia e uso entre dispositivos | Sem compras, saldo inicial conceitual zero; cadastros persistidos acessíveis nos dispositivos conectados; nenhum ingrediente, preço ou rendimento fictício como dado operacional. |

**Verificação proposta:** validação de quantidades/unidades/rendimento, persistência e autorização; fixtures sintéticas apenas na base de teste. Não construir painel de estoque antes da Fase 3.

**Saída:** RF-01/08 e preparações de RF-07/18; CA-01 será concluído na tela de estoque da Fase 3. Nenhuma receita real presumida. Relatório e parada.

## 6. Fase 3 — compras e estoque

**Entrada:** autorização, cadastros e respostas P-03/P-04/P-09; P-13 antes de habilitar correções/cancelamentos. Validar detalhes de preço zero, pacotes/validades e datas. P-04 deve liberar o modelo de entradas/custo antes da migração correspondente.

| Ordem / tarefa | Entrega | Critério de conclusão |
|---|---|---|
| F3-01 | Formalizar estados e migrar compras/entradas | Fluxo imediato ou provisório aprovado, com evento claro de efetivação; histórico de preço/pacote/data/validade preservado. Lotes/sessões somente se aprovados. |
| F3-02 | Criar formulário de compra para celular | Selecionar ingrediente cadastrado, mercado/data, quantidade, preço por pacote e validade; distinguir registrado/salvo/pendente conforme fluxo aprovado. |
| F3-03 | Efetivar compra com transação e idempotência | Histórico, entrada e saldo consistentes; reenvio não duplica; falha não deixa registro parcial; perda de rede permite consultar o mesmo resultado. |
| F3-04 | Implementar correção/cancelamento aprovado | Referência ao original e histórico preservado; bloquear casos não definidos de operações já consumidas. Sem ajustes manuais gerais ou perdas. |
| F3-05 | Consultar saldo, validade e histórico | Saldo zero sem entradas; compras distintas não sobrescritas; validade rastreável; política de saldo utilizável e alertas aplicada. |
| F3-06 | Verificar consistência e sincronização | Resultado salvo no celular aparece no computador; erro preserva preenchimento e não confirma gravação inexistente. |

**Verificação proposta:** CA-01 a CA-05; propostas CA-17/19 conforme aprovadas. Casos de preços/validades distintos, conversão de pacotes, entrada repetida, falha entre gravações, timeout após commit, concorrência e correções. Alertas de insuficiência dependentes de receita só se completam na Fase 4; não inserir receita para simulá-los na operação.

**Saída:** RF-02/03/04/05/18; parcela de RF-12 referente à validade. RF-19/22 somente se aprovados. Histórico pronto para relatórios, sem antecipar comparação/lista. Relatório e parada.

## 7. Fase 4 — receitas, produção e custo

**Atualização documental em 16/11/2026 — Fase 4 ainda não autorizada:** receita real em [RECEITA_ESTHER.md](RECEITA_ESTHER.md), J-19 a J-21. Unidade de registro: fornadas inteiras positivas. Uma fornada = receita completa + duas formas do mesmo tamanho, com 50 unidades de chocolate e 50 de doce de leite; total 100. O modelo operacional anterior por quantidade de formas/sabor isolado foi superado para o processo atual. Medidas culinárias/embalagens ainda não podem ser utilizadas diretamente em baixas de g/ml/un sem equivalências reais.

No futuro planejamento autorizado: F4-01 deverá configurar a receita por fornada e sua relação com as formas/duas saídas fixas; F4-02 deverá calcular 100N unidades totais e 50N por sabor, consumindo a receita completa N vezes; F4-03 deverá calcular capacidade em fornadas completas sem somar capacidades isoladas por sabor. O desenho concreto de tabelas/componentes e histórico exige aprovação própria. Não alterar `molds` ou preencher rendimentos automaticamente. A tabela abaixo é atualizada para refletir o processo confirmado, sem autorizar sua execução.

**Entrada:** autorização, P-04/P-05/P-06/P-09 resolvidas para os cálculos; P-13 para correções de produção. Dados reais necessários para aceitação operacional; infraestrutura de cálculo pode ser testada com fixtures sintéticas isoladas.

| Ordem / tarefa | Entrega | Critério de conclusão |
|---|---|---|
| F4-01 | Configurar receita por fornada, formas e saídas dos dois sabores | Relação de duas formas do mesmo tamanho e 50 unidades por sabor preservada; completar equivalências reais dos insumos e aprovar identificação das formas, modelo e histórico. Componentes técnicos apenas se aprovados. |
| F4-02 | Implementar cálculo de consumo/unidades por fornada completa | N inteiro positivo; produção de 100N unidades, sendo 50N de cada sabor; receita completa consumida N vezes. Não duplicar massa/cobertura, não permitir sabor isolado e não calcular consumo operacional com medidas incompletas. |
| F4-03 | Implementar capacidade em fornadas completas e insuficiência | Ingrediente limitante, saldo utilizável e quantidade de fornadas completas corretos; não somar capacidades independentes por sabor; política de insuficiência aprovada antes da execução. |
| F4-04 | Registrar produção com baixa atômica | Sessão validada, saldo relido/bloqueado, consumo integral e produção salvos juntos; política aprovada de insuficiência; concorrência/reenvio sem duplicação. |
| F4-05 | Apurar custo e preservar histórico | Método aprovado e precisão definidos; custo da fornada/unidade conservado mesmo após alteração de compra/catálogo/receita. |
| F4-06 | Homologar configurações reais fornecidas | Resultados conferidos com Esther, sem inventar ingredientes, receita ou rendimento. Se os dados não chegarem, registrar limite e não declarar aceitação operacional. |

**Verificação proposta:** CA-06/07/08/11; CA-17/18/19 conforme aprovados. Estoque vazio, ingrediente limitante, vários lotes/preços, validade no limite, receita incompleta, rendimento inválido, falha no último ingrediente, duas produções simultâneas disputando saldo, reenvio, alteração de receita e arredondamento. Valores somente em fixtures de teste.

**Saída:** RF-07/09/10/11/12 e custo de produção de RF-16; RF-21 apenas se aprovado. Não tratar custo produzido como custo vendido. Relatório e parada.

## 8. Fase 5 — vendas e resultado financeiro

**Entrada:** autorização e P-07/P-08/P-12/P-14; P-13 para correções de venda. Custeio de produção aprovado não basta: aprovar também atribuição às unidades vendidas.

| Ordem / tarefa | Entrega | Critério de conclusão |
|---|---|---|
| F5-01 | Formalizar venda, itens e valores | Sabores/canais/campos e preço/desconto/reajuste no formato aprovado; total preservado e validado no servidor. |
| F5-02 | Implementar registro/histórico protegido | Cada venda com data e itens; gravação consistente/idempotente; correções apenas no fluxo aprovado. |
| F5-03 | Vincular custo às unidades vendidas | Regra aprovada, sem dupla apropriação; custo ausente não vira zero. Estoque de prontos só entra se explicitamente autorizado. |
| F5-04 | Calcular faturamento e resultado | Separar compra, consumo, custo vendido e eventual recebimento; rótulo financeiro aprovado e sem alegação de lucro líquido. |

**Verificação proposta:** CA-09/12 e propostas CA-17/19; venda de um/ambos os sabores conforme decisão, descontos/ajustes nos limites, custo histórico, quantidade sem alocação suficiente, duplicação, cancelamento e venda ainda não recebida somente se aprovada.

**Saída:** RF-14 e parcela de RF-16 relativa a vendas/resultado; RF-20 condicional. Sem introduzir clientes, pagamentos ou contas a receber por iniciativa técnica. Relatório e parada.

## 9. Fase 6 — painel, lista de compras e comparação

**Entrada:** autorização, dados/fluxos anteriores aceitos; P-10/P-11/P-15 e texto/período de P-12 resolvidos. Gráficos são opcionais, sem aprovação implícita de RF-23.

| Ordem / tarefa | Entrega | Critério de conclusão |
|---|---|---|
| F6-01 | Relatórios de compras mensais | Totais por ingrediente e mês conforme data de negócio/fuso; só operações efetivadas e correções tratadas conforme política aprovada. |
| F6-02 | Consolidar painel de custo/vendas/alertas | Valores reconciliam com suas origens; estados vazio/configuração incompleta/dados insuficientes diferenciados; período e rótulos explícitos. |
| F6-03 | Gerar lista de compras | Critério e alvo aprovados; faltas calculadas com conversões corretas; validade não implica reposição automática sem regra. |
| F6-04 | Comparar mercados e cesta | Preços históricos comparáveis, datas visíveis, cobertura da cesta explicitada; não classificar cesta incompleta como mais barata. |

**Verificação proposta:** CA-10/13/14 e regressão de CA-08/11/12; limites mensais no fuso escolhido, sem histórico, embalagens diferentes, preço desatualizado, ingrediente faltante em um mercado, estoque alto perto de vencer e cenários compartilhando insumos.

**Saída:** RF-06/13/15/16, integração dos avisos de RF-12; RF-23 somente no alcance aprovado. Relatório e parada.

## 10. Fase 7 — homologação e disponibilização

**Entrada:** autorização específica, P-01/P-02 operacionais resolvidas, infraestrutura/orçamento/dados reais aprovados. Implantação não é consequência automática das fases anteriores.

| Ordem / tarefa | Entrega | Critério de conclusão |
|---|---|---|
| F7-01 | Homologação de ponta a ponta | Comprar no celular, consultar em outro dispositivo, configurar receita, produzir, vender e consultar relatórios/lista/histórico; acessibilidade e erros revisados. |
| F7-02 | Revisão de segurança/consistência | Sessão/API/grants, segredos, concorrência, idempotência, rollback e comportamento de desconexão verificados no ambiente de destino. |
| F7-03 | Validar migrações e recuperação | Aplicação do zero e evolução do banco ensaiadas; backup restaurado em base isolada e conferido; recuperação de PIN testada. |
| F7-04 | Preparar e executar implantação autorizada | HTTPS, variáveis secretas, conexões e ambientes configurados; sem fixtures de teste em produção; nenhum estoque inicial importado. |
| F7-05 | Entregar operação para Esther | Instruções curtas de uso, saída, erros e suporte; responsáveis por backup/recuperação definidos e aceite registrado. |

**Verificação proposta:** CA-01 a CA-16 completos conforme decisões; CA-17 a CA-20 no alcance aprovado, fluxos móveis/tablet/desktop e relatórios reconciliados. Evidências sem segredos. Banco começa sem estoque; cadastros reais somente com dados fornecidos/aprovados.

**Saída:** versão homologada e disponibilizada no escopo aprovado, limitações registradas e rotina operacional validada.

## 11. Estratégia de verificação e relatório por fase

Testes futuros devem verificar comportamento de risco, e não apenas repetir a implementação. Prioridades: autorização no servidor, conversões, consistência de estoque, concorrência/idempotência, custo histórico e atribuição às vendas. Não ampliar testes sem mudança ou risco que justifique. Fixtures sintéticas ficam exclusivamente em ambiente de teste identificado.

Ao concluir uma fase autorizada, registrar:

1. Requisitos/CA cobertos e limites da cobertura; sugestões somente se aprovadas.
2. Decisões usadas e pendências ainda abertas, com fase/cálculo bloqueado.
3. Arquivos criados/alterados e migrações aplicadas, quando houver.
4. Comandos/checks executados, resultados e falhas remanescentes; nunca declarar teste não executado como aprovado.
5. Riscos materiais e proposta concreta para a próxima fase, aguardando nova autorização.

## 12. Verificação executada na Fase 0

| Ação | Comando/ferramenta | Resultado |
|---|---|---|
| Inspeção | `Get-Location`, `Get-ChildItem -Force`, `rg --files --hidden` e busca por AGENTS.md na hierarquia | Apenas os dois documentos iniciais; sem instrução AGENTS.md encontrada. |
| Leitura integral | `Get-Content -Encoding UTF8`, em trechos para evitar truncamento | Especificação e prompt integralmente lidos; primeira exibição com acentos incorretos foi refeita em UTF-8. |
| Estado Git | `git status --short` | Falhou por ausência de repositório Git; situação diagnosticada, sem inicializar. |
| Referências técnicas | Consulta de documentação oficial Next.js, Supabase, PostgreSQL e OWASP | Links e escopo das recomendações registrados em DECISOES.md; nenhum serviço configurado. |
| Escrita documental | `apply_patch` | Criados somente PLANO_IMPLEMENTACAO.md, DECISOES.md e PENDENCIAS.md em docs/. |
| Revisão final | Inventário, hashes SHA-256 das fontes, leitura dos documentos, busca de estados/IDs e verificação de links locais | Documentos revisados; fontes preservadas e mudanças limitadas a docs/. |
| Testes de aplicação | Não executados | Não há código, dependências ou suíte de testes nesta fase; validação exclusivamente documental. |

**Registro histórico:** a primeira execução encerrou na Fase 0. A autorização posterior liberou somente a Fase 1 com Java e fuso America/Araguaina; a Fase 2 exige nova autorização.
