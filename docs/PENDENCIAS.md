# Pendências — Segredinhos Pão de Mel

## Atualização documental — receita real, 16/11/2026

Receita recebida e registrada em [RECEITA_ESTHER.md](RECEITA_ESTHER.md), decisões J-19 a J-21. A Fase 4 não foi autorizada nem iniciada.

- **P-05 — parcialmente resolvida:** ingredientes e quantidades culinárias foram informados, com 500 g de doce de leite Itambé e 1,5 kg de chocolate fracionado Harald Top; rendimento confirmado em 100 unidades por fornada, 50 por sabor. Faltam conteúdo/unidade das embalagens, medida efetiva do leite de vaca, equivalências reais dos utensílios por ingrediente, tipo das colheres do brigadeiro, demais marcas/apresentações e identificação das formas. Detalhes P-05-R1 a R5 no documento da receita. Não cadastrar automaticamente.
- **P-06 — parcialmente resolvida:** uma fornada contém duas formas do mesmo tamanho, uma por sabor, e os sabores sempre são produzidos juntos. Quantidade operacional: inteiro positivo de fornadas. Não reapresentar produção individual ou proporção livre de sabores como decisões abertas do processo atual. Permanecem política de estoque insuficiente, relação com a forma cadastrada, correções/retroatividade e aprovação da modelagem revista.
- **P-04 — custeio ainda pendente:** FEFO já aprovado para ordem física futura de consumo; decidir valorização dos ingredientes, precisão/arredondamento e, para custos por sabor, alocação dos componentes compartilhados. Não presumir custos iguais por produzir 50 unidades de cada sabor.
- **P-13 — produção/correções:** a regra entregue na Fase 3 cobre compras e bloqueia estorno de lote consumido. Correção/estorno de produção e tratamento de dependências continuam sem definição.

Antes da Fase 4: completar as medidas necessárias ao consumo em g/ml/un, aprovar o modelo por fornada e as regras restantes de estoque/custo/histórico, e conceder autorização específica. Valores ausentes não podem virar zero ou conversões estimadas. A relação “leite na mesma medida da embalagem” não é um volume conhecido. As seções históricas abaixo permanecem aplicáveis somente onde não foram superadas por J-19 a J-21.

## Situação vigente — Fase 3, 16/11/2026

P-03 resolvida por rascunho persistente e confirmação integral. P-04 resolvida no alcance de entradas/lotes/movimentos e FEFO como política futura; método de custeio do consumo continua pendente para Fase 4. P-09 resolvida com alerta de 15 dias, exclusão de vencidos e bloqueio desde o início do próprio dia da validade, resposta expressa J-18 posterior ao anexo. P-13 resolvida para esta fase: edição em rascunho, estorno integral rastreável de compra confirmada sem consumo, novo lançamento para correção, bloqueio de estornos duplicados/negativos/consumidos.

Pacotes inteiros positivos, preços positivos, datas até hoje, validade não anterior à compra e cadastros ativos foram expressamente definidos. Cadastros inativados durante o rascunho são revalidados na confirmação, que fica bloqueada até correção/reativação. Nenhuma convenção de consumo no dia da validade permanece aberta após a resposta complementar.

Não há pendência de negócio bloqueando os fluxos entregues da Fase 3. Permanecem para suas fases: receita/dados reais e configurações (P-05/P-06), valorização do consumo (parte de P-04), regras de vendas/custos/recebimentos (P-07/P-08/P-12/P-14), lista/comparação (P-10/P-11) e disponibilização (parte operacional de P-01/P-02). Estorno de lote consumido permanece explicitamente bloqueado até regra futura; não será inferido automaticamente na Fase 4.

Aceite manual com dados/PIN reais continua com o proprietário. A Fase 4 exige nova autorização. O levantamento histórico abaixo conserva os IDs e não reabre decisões posteriores J-13 a J-18.

## Atualização de situação — 16/11/2026, Fase 2

O solicitante autorizou exclusivamente a Fase 2 e resolveu a estrutura/unidades/validações da P-05 para os cadastros, conforme J-05 a J-11 em DECISOES.md. Ingrediente/marca, apresentações múltiplas, g/ml/un e conversões kg/L, identidade mercado/filial, forma/rendimento e inativação foram implementados. A parte de P-05 relativa aos dados reais e receitas/rendimentos operacionais continua dependente do fornecimento de Esther. Não há necessidade de preencher cadastros fictícios para entregar a estrutura.

P-03/P-04/P-09/P-13 continuam pendentes para a Fase 3; demais pendências permanecem para suas fases. P-01/P-02/P-15 já resolvidas no alcance documentado. O PIN existente já foi configurado conforme a homologação posterior à Fase 1: não inicializar nem redefinir para testar cadastros. Ainda falta registrar o responsável operacional e realizar o aceite manual com o PIN privado.

Próxima etapa: avaliar a entrega da Fase 2 e homologar cadastros com dados reais. Não avançar à Fase 3 sem autorização explícita e definições necessárias. As seções abaixo preservam o levantamento histórico; referências a aguardar autorização da Fase 2 foram superadas por esta aprovação.

Atualizado em 16/11/2026. Fase 0 aceita; Fase 1 autorizada, com arquitetura Java adotada após avaliação técnica. Recuperação administrativa local escolhida pelo solicitante. Somente fases futuras e itens identificados abaixo permanecem pendentes.

Fonte: [ESPECIFICACAO.md](../ESPECIFICACAO.md), especialmente §§3, 5 e 11. IDs P-01 a P-15 preservados. Propostas detalhadas em [DECISOES.md](DECISOES.md). As perguntas abaixo são para decisão posterior; nenhuma regra foi implementada.

**Bloqueante significa impedir uma fase, subfluxo ou cálculo específico.** Falta de receita real não impede preparar a fundação ou construir cadastros vazios. Não é necessário responder a todas as perguntas para autorizar somente a Fase 1.

## 1. Situação das aprovações da Fase 1

| Grupo | Situação atual |
|---|---|
| G-01 / P-01 | Resolvida para desenvolvimento local: Java/Spring Boot, React/TypeScript/Tailwind, PostgreSQL, REST, Maven, Flyway e JUnit. A proposta Next.js/Supabase/Vercel foi substituída. Hospedagem/produção continuam pendentes para Fase 7. |
| G-02 / P-02 | Implementação de segurança delegada: PIN no backend, Argon2id, Spring Session JDBC, expiração, bloqueio persistente e CSRF. Recuperação local expressamente aprovada em resposta à pergunta de alternativas. Parâmetros técnicos e operação em SEGURANCA.md. |
| G-03 / P-15 | Resolvida: pt-BR, BRL e America/Araguaina. Não usar a proposta anterior America/Sao_Paulo. |

Nenhuma instalação global foi autorizada ou realizada. Maven/Node/PostgreSQL são portáteis no projeto. Java 23 e Git existentes foram usados. A adoção futura de um JDK LTS global ou de infraestrutura externa exige escolha e autorização próprias.

### Histórico das perguntas anteriores à autorização

A tabela abaixo é registro histórico da Fase 0, já respondida/substituída pelos estados acima. Não reapresentar essas perguntas como bloqueio da Fase 1.

Estes três grupos permitem uma resposta conjunta. Aprovar apenas um grupo mantém os demais pendentes. As propostas são referências concretas para aprovação ou alteração; não presumir concordância por silêncio.

| Grupo | IDs e propostas | Decisão solicitada |
|---|---|---|
| G-01 — stack e limite de execução | P-01; A-01/A-02/A-08 | Aprovar Next.js/React/TypeScript/Tailwind, backend Node.js integrado, PostgreSQL com Postgres.js e migrações SQL; Supabase/Vercel como destino proposto, sem criar contas, serviços ou produção na Fase 1. Autorizar somente a Fase 1 local, incluindo dependências, ferramentas e Git. Se houver preferência por outra stack, indicar a substituição. |
| G-02 — acesso e recuperação | P-02; A-03 | Aprovar PIN de 8 dígitos verificado no servidor, hash Argon2id, limitação persistente (5 falhas/15 minutos, bloqueio temporário até 15 minutos), sessão opaca com 30 minutos de inatividade e 12 horas absolutas, troca com revogação e recuperação administrativa. Indicar quem administrará inicialização/recuperação, sem fornecer PIN ou segredos. |
| G-03 — convenções iniciais | P-15; A-07 | Aprovar interface pt-BR, moeda BRL e fuso de negócio America/Sao_Paulo para datas/relatórios. Se preferir decidir depois, autorizar expressamente apenas a base técnica neutra e adiar formatos e agregações temporais. |

Para esta recomendação de Fase 1, o banco será local e isolado. Uso de banco remoto de desenvolvimento exigirá autorização específica caso seja escolhido no lugar dessa proposta; aprovação de Supabase como destino não autoriza provisionamento externo.

Não é necessário aprovar agora FEFO, carrinho/checkout, lotes, custeio ou estoque de prontos. A Fase 1 não criará modelo de negócio que dependa dessas respostas. Produção e contratação continuam fora da autorização proposta.

## 2. Perguntas ordenadas pelo impacto e pela primeira fase afetada

P-01 (desenvolvimento), P-02 e P-15 foram resolvidas para esta fase conforme seção 1. A tabela preserva o levantamento original; P-03 a P-14 continuam **[PENDENTE]**, e a parte operacional/produção de P-01 será resolvida antes da Fase 7. A ordem agrupa fundação, estoque e financeiro.

| Ordem | ID | Questão agrupada a responder | Bloqueia / afeta | Referência de proposta e efeito da lacuna |
|---|---|---|---|---|
| 1 | P-01 | **RESOLVIDA para Fase 1:** arquitetura Java/React/PostgreSQL/REST/Maven/Flyway, J-01. | Provedores e implantação permanecem pendentes para Fase 7 | Não há bloqueio da fundação. Orçamento, região, backups/restauração e provedores devem ser decididos antes da operação real. Supabase/Vercel não aprovados. |
| 2 | P-02 | **RESOLVIDA tecnicamente na Fase 1:** PIN no servidor, Argon2id, sessão JDBC, limites e proteção de rotas; recuperação local escolhida. | Nomear responsável operacional antes do uso real | J-03 e SEGURANCA.md. Nenhum PIN operacional foi criado; o responsável deve inicializá-lo em terminal privado. |
| 3 | P-15 | **RESOLVIDA:** pt-BR, BRL e America/Araguaina. | Aplicar as mesmas convenções nos relatórios da Fase 6 | J-02. A necessidade de aprovação dessas convenções foi encerrada. |
| 4 | P-03 | O saldo aumenta ao registrar cada item durante a compra ou ao confirmar tudo? Como ficam item devolvido à prateleira, preço alterado no caixa e compra abandonada? | Fase 3; modelo e efetivação de compras | A-04. Rascunho com checkout altera o momento do pedido original e exige aprovação explícita. Entrada imediata precisa resolver consumo antes da compra efetiva e estorno. |
| 5 | P-04 | Aprovar entradas/lotes com saldo/custo/validade? Qual ordem de consumo (FEFO, outra) e qual método de custo (lote efetivamente consumido, média ou outro)? | Modelagem da Fase 3; baixa/custo da Fase 4; resultado da Fase 5 | A-04/A-05/A-06. Separar regra física de consumo de método de valorização. Sem isso não consolidar esquema que imponha custeio nem mostrar custo definitivo. |
| 6 | P-13 | Como corrigir/cancelar compra, produção e venda lançadas incorretamente? O que fazer quando a origem já foi consumida ou vinculada a outra operação? | Fases 3–5, antes de habilitar cada correção | A-04. Estorno rastreável vinculado ao original é proposta; não equivale a módulo de ajuste manual/perdas. Sem resposta, não habilitar edição destrutiva/cancelamento com efeito em cadeia. |
| 7 | P-09 | Quantos dias antes do vencimento alertar? Pode consumir no dia da validade? Vencidos ficam bloqueados? Próximos de vencer contam na capacidade? Como mostrar saldo registrado e utilizável? | Alertas/estoque da Fase 3; capacidade/produção da Fase 4 | A-07. Recomenda-se não consumir vencidos; regra ainda não aprovada. Não descartar ou zerar saldo automaticamente. |
| 8 | P-05 | Fornecer ingredientes/marcas, unidade-base, conteúdo dos pacotes, receita por configuração, códigos das formas e rendimentos reais. Como a receita se relaciona com forma/fornada? | Dados reais de cadastros da Fase 2; produção real e homologação da Fase 4 | A-05/A-07. Cadastros vazios e testes sintéticos isolados podem avançar após autorização; cálculo operacional não pode ser validado sem os dados. |
| 9 | P-06 | Uma operação reúne tipos diferentes de forma e/ou ambos os sabores? Como distribuir quantidades, massa/cobertura e recheios? Quais receitas são compatíveis com cada forma? Qual comportamento com estoque insuficiente? | Modelagem e cálculos da Fase 4 | A-05/A-07. Uma linha por configuração é alternativa a fornada com itens-filhos. Propõe-se rejeitar saldo negativo, sem assumir aprovação. |
| 10 | P-07 | Haverá estoque de produtos prontos? Com ou sem esse controle, como atribuir unidades vendidas às fornadas e evitar dupla alocação de custo? | Fase 5; custo de vendas e resultado | A-06. RF-20 não está aprovado. Não assumir que custo de produção resolve automaticamente custo das unidades vendidas. |
| 11 | P-08 | Haverá preço padrão por sabor? Preço pode ser manual? “Reajuste” significa acréscimo, desconto ou troca de preço? Desconto é valor ou percentual, por item ou por venda? Uma venda pode ter ambos os sabores? | Venda e valor final na Fase 5 | A-06. Precisar base de cálculo, arredondamento e limites para não alterar a intenção do preço. Não inventar valores reais. |
| 12 | P-12 | Toda venda é recebida imediatamente? Se não, qual registro mínimo é necessário sem criar contas a receber? Aprovar o rótulo “resultado sobre ingredientes” e a referência temporal do resultado? | Fases 5–6 | A-06. Separar faturamento, recebimento e custo atribuído; um fluxo a prazo pode exigir delimitação adicional de escopo. |
| 13 | P-14 | Quais canais/formas de venda devem existir e quais campos são obrigatórios? O preço por sabor é editável e há dados adicionais realmente necessários? | Fase 5 | Combinar resposta com P-08. Cestinhas e encomendas são contextos conhecidos, não uma taxonomia formal aprovada. Não criar clientes ou dados pessoais por conveniência. |
| 14 | P-10 | Lista apenas aponta faltas ou calcula compra para uma produção-alvo/estoque mínimo? Qual quantidade-alvo? Validade próxima implica reposição mesmo com saldo suficiente? | Lista de compras da Fase 6 | A-07. Não escolher mínimo, meta ou critério de reposição sem resposta. |
| 15 | P-11 | Comparar último preço ou menor preço em qual período? Exigir mesma marca e apresentação ou normalizar pacotes equivalentes? Qual cesta define a compra total? Como tratar preço antigo e mercado sem todos os itens? | Comparação da Fase 6 | A-07. Sem resposta, preservar histórico, mas não classificar mercado como vencedor usando uma cesta incompleta. |

## 3. Detalhes complementares nas decisões existentes

Estes pontos aprofundam os IDs originais, sem criar requisitos aprovados:

- **Antes da Fase 2 — P-05:** definir dimensões/unidades aceitas, vínculo marca/ingrediente, necessidade de várias apresentações e validações dos campos. Aprovar tamanho comercial do ingrediente não inclui controle de embalagens de venda.
- **Antes da Fase 3 — P-03/P-04/P-09:** definir se pacote fracionado e preço zero são admissíveis; se uma linha pode ter várias validades, como separar entradas; permitir ou rejeitar lançamentos retroativos/futuros e como afetam histórico.
- **Antes da Fase 4 — P-04/P-06:** definir precisão de quantidades/custo e onde arredondar, preservação de versões de receita/rendimento e ordem de operações retroativas. Não recalcular custo antigo com preço novo.
- **Antes da Fase 5 — P-07/P-08/P-12/P-13:** definir consistência de cancelamentos, atribuição de custo e apropriação temporal; venda sem custo conhecido não deve receber custo zero implícito.
- **Antes da Fase 7 — P-01/P-02:** definir orçamento/uso comercial, região, responsável pelas credenciais, retenção de backups, perda de dados tolerável e tempo desejado de recuperação; ensaiar restauração e recuperação do acesso antes de usar dados reais.

## 4. Riscos e dependências a acompanhar

| Risco | Consequência | Tratamento proposto, ainda sujeito a aprovação | IDs / fases |
|---|---|---|---|
| Confundir pacote com unidade-base | Saldo, comparação de preço e capacidade incorretos | Preservar conteúdo/unidade por compra e converter apenas dimensões compatíveis | P-04/P-05; 2–4/6 |
| Compra provisória tratada como definitiva | Produzir com ingrediente não adquirido; gasto indevido | Separar estados ou aprovar entrada imediata e seu estorno | P-03/P-13; 3 |
| Duplo envio, timeout ou dois dispositivos | Entrada/baixa duplicada ou saldo negativo | Idempotência persistida, bloqueios e commit atômico | P-01/P-04; 3–5 |
| Saldo vencido tratado como utilizável | Capacidade e consumo incompatíveis com validade | Política explícita de disponibilidade, sem descarte implícito | P-09; 3–4 |
| Mudança de receita/preço refaz o passado | Custo e resultado históricos deixam de ser confiáveis | Preservar valores/versões e regras de correção | P-04/P-05/P-13; 3–5 |
| Usar compras ou custo médio não aprovado como custo de vendas | Resultado financeiro incorreto | Aprovar custeio e atribuição às unidades vendidas; estados de dados insuficientes | P-04/P-07/P-12; 4–6 |
| PIN curto ou dados protegidos só na tela | Acesso indevido por API ou tentativa automatizada | Sessão/validação no servidor, proteção de endpoints, privilégios mínimos e limites persistentes | P-02; 1/7 |
| Tomar RLS como integração automática ao PIN | Tabelas abertas ou bloqueadas de modo inesperado | Desenhar acesso pelo servidor; testar grants e acessos diretos separadamente | P-01/P-02; 1/7 |
| Comparar cestas incompletas ou somar capacidades concorrentes | Recomendações aparentemente exatas, mas inválidas | Critérios explícitos e cenários separados/planejamento misto | P-06/P-11; 4/6 |

## 5. Como resolver e encerrar pendências

Registrar cada resposta em [DECISOES.md](DECISOES.md), com data, responsável e escopo, e atualizar esta lista preservando os IDs. Identificar quais critérios de aceitação foram liberados. A ausência de resposta mantém o estado pendente; uma autorização de fase não aprova todas as propostas deste documento.

Próxima fase depende de nova autorização: Fase 2, cadastros básicos, com definição de estrutura/unidades/validações de P-05. Os dados reais podem ser fornecidos posteriormente. P-03/P-04/P-09/P-13 seguem bloqueando os fluxos correspondentes, sem impedir a fundação.
