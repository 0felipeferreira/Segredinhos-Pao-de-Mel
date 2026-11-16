# ESPECIFICAÇÃO TÉCNICA — SEGREDINHOS PÃO DE MEL

> **Documento-base para desenvolvimento assistido pelo OpenAI Codex no Visual Studio Code**  
> **Versão:** 1.0 — levantamento inicial consolidado  
> **Data:** 16/11/2026  
> **Status:** especificação preliminar; contém decisões pendentes e propostas não aprovadas.  
> **Fonte:** informações fornecidas pelo solicitante na conversa e nas respostas às 20 perguntas de levantamento. Não contém receita, lista de ingredientes, preços ou rendimentos fictícios.

## COMO INTERPRETAR ESTE DOCUMENTO

- **[CONFIRMADO]**: necessidade, comportamento ou restrição explicitamente informados pelo solicitante.
- **[SUGESTÃO]**: recomendação de arquitetura, experiência de uso, implementação ou regra complementar. **Não foi aprovada**.
- **[PENDENTE]**: decisão ou dado ainda não fornecido, necessário para finalizar uma implementação ou cálculo.
- **[DERIVADO]**: implicação técnica necessária para cumprir um requisito confirmado, sem impor uma decisão específica de produto.

**Regra para o Codex:** nunca converter [SUGESTÃO] ou [PENDENTE] em [CONFIRMADO]. Não criar ingredientes, receitas, preços, capacidades de formas, clientes, perfis de usuário ou cenários operacionais fictícios como dados reais. Dados sintéticos são permitidos **apenas em testes e exemplos explicitamente identificados**. Implementar em etapas, registrar pressupostos, e apresentar opções quando uma lacuna afetar o comportamento final.

---

## 1. OBJETIVO GERAL DO PROJETO

### 1.1 Contexto de negócio [CONFIRMADO]

A **Segredinhos Pão de Mel** é uma microempresa da Esther que comercializa exclusivamente pães de mel. Os produtos têm massa de chocolate, cobertura de chocolate e um de dois recheios: **CHOCOLATE** ou **DOCE DE LEITE**. A receita é padronizada, com marcas e quantidades fixas de ingredientes por fornada. A empresa vende unidades em pontos de venda (cestinhas na faculdade, trabalho e escola) e quantidades personalizadas por encomenda.

Atualmente a operação está fechada, sem estoque inicial de ingredientes; a intenção é reabrir após o sistema estar disponível, fazendo as compras e lançando-as diretamente no sistema.

### 1.2 Objetivo [CONFIRMADO]

Construir um **sistema web simples e amigável**, acessível em celular, tablet e computador, para:

1. Registrar compras de ingredientes no mercado e refletir suas quantidades no estoque.
2. Consultar quantidades disponíveis, datas de validade e alertas.
3. Cadastrar as quantidades padronizadas de ingredientes e o rendimento por forma/fornada.
4. Registrar produção e descontar automaticamente o consumo de ingredientes.
5. Registrar vendas e descontos.
6. Consultar gastos com ingredientes, custos de produção, custo por unidade e lucro ligado às vendas.
7. Estimar capacidade produtiva com o estoque atual, gerar lista de compras e consultar histórico/comparação de preços por mercado.

### 1.3 Escopo inicial [CONFIRMADO]

- **Um único usuário operacional:** Esther.
- **Acesso por PIN**, sem login tradicional de usuário/senha, conforme solicitado.
- Controle de **ingredientes**; **embalagens e materiais auxiliares fora do escopo inicial**.
- Controle de despesas apenas com **ingredientes**; demais despesas (energia, transporte etc.) ficam fora da primeira versão.
- **Perdas, desperdícios e ajustes manuais de estoque fora do escopo inicial.**
- Dois sabores definidos, sem outros produtos informados.

### 1.4 Fora de escopo ou sem aprovação [PENDENTE / SUGESTÃO]

Não assumir implementação de controle de clientes, emissão fiscal, nota fiscal eletrônica, pagamentos integrados, contas a pagar/receber, relatórios tributários, gestão de funcionários, múltiplos perfis, fotos de notas fiscais, controle de embalagens, modo offline, notificações push, previsão de demanda, estoque de produtos prontos, perdas ou outras funcionalidades não confirmadas.

---

## 2. FUNCIONALIDADES E REQUISITOS

Os identificadores `RF` representam requisitos funcionais e `RNF` requisitos não funcionais.

| ID | Estado | Requisito |
|---|---|---|
| RF-01 | [CONFIRMADO] | Manter cadastro dos ingredientes utilizados na receita, incluindo identificação da marca. Os nomes/marcas reais serão informados depois. |
| RF-02 | [CONFIRMADO] | Apresentar o estoque de cada ingrediente com quantidade disponível e validade. |
| RF-03 | [CONFIRMADO] | Na compra pelo celular, selecionar um ingrediente já cadastrado, informar mercado, valor por pacote, quantidade adquirida e validade; registrar a data da compra. |
| RF-04 | [CONFIRMADO] | Atualizar as quantidades do estoque conforme os ingredientes são registrados durante a compra no mercado, com comportamento exato de confirmação ainda pendente. |
| RF-05 | [CONFIRMADO] | Armazenar histórico de compras por ingrediente e supermercado, com preços e datas. |
| RF-06 | [CONFIRMADO] | Oferecer consulta/sugestão baseada no histórico indicando o mercado de menor preço por ingrediente e o mercado mais econômico para uma compra total comparável. |
| RF-07 | [CONFIRMADO] | Cadastrar receita padronizada e quantidade de cada ingrediente usada na produção. |
| RF-08 | [CONFIRMADO] | Cadastrar diferentes formas identificadas por número/tipo e seu rendimento fixo, a ser fornecido. |
| RF-09 | [CONFIRMADO] | Registrar em uma data a quantidade de formas produzidas e o tipo/número de forma, calculando o total de unidades produzidas. |
| RF-10 | [CONFIRMADO] | Descontar automaticamente do estoque os ingredientes consumidos na produção. |
| RF-11 | [CONFIRMADO] | Calcular quantas formas e quantos pães de mel podem ser produzidos com os ingredientes disponíveis. |
| RF-12 | [CONFIRMADO] | Exibir alerta sobre ingredientes próximos do vencimento e ingredientes que não são suficientes para produzir uma receita. |
| RF-13 | [CONFIRMADO] | Possibilitar geração de lista de compras considerando a situação do estoque; composição/quantidade-alvo ainda pendentes. |
| RF-14 | [CONFIRMADO] | Registrar individualmente cada venda, quantidade, sabor, forma/canal da venda e eventual desconto/reajuste de valor. |
| RF-15 | [CONFIRMADO] | Exibir gastos mensais com cada ingrediente e total gasto por mês em compras. |
| RF-16 | [CONFIRMADO] | Exibir custo de produção por fornada específica e custo por unidade; disponibilizar acompanhamento de faturamento/lucro. |
| RF-17 | [CONFIRMADO] | Permitir acesso ao sistema por PIN para Esther em celular, tablet e computador. |
| RF-18 | [CONFIRMADO] | Iniciar a operação de estoque com zero unidades, sem importação de estoque inicial. |
| RF-19 | [SUGESTÃO] | Controlar lotes individuais de compra (saldo, validade, custo) para conservar rastreabilidade. |
| RF-20 | [SUGESTÃO] | Controlar também estoque de pães de mel prontos por sabor e vincular saídas às vendas. |
| RF-21 | [SUGESTÃO] | Usar uma base comum de receita para massa/cobertura e componentes específicos de recheio. |
| RF-22 | [SUGESTÃO] | Organizar compras em sessões por mercado, com possibilidade de conferência/fechamento. |
| RF-23 | [SUGESTÃO] | Disponibilizar gráficos, filtros por período, visão de produtos com estoque crítico e comparação histórica de preços. |

**Nota sobre RF-14:** quantidade e sabor decorrem da necessidade de registrar cada venda de um dos dois produtos; o detalhamento de uma venda com múltiplos sabores e a definição formal dos canais ainda precisam ser aprovados.

### Requisitos não funcionais

| ID | Estado | Requisito |
|---|---|---|
| RNF-01 | [CONFIRMADO] | Interface visual simples, amigável, de fácil navegação. |
| RNF-02 | [CONFIRMADO] | Uso funcional em celular, tablet e computador, com especial atenção ao lançamento de compras no mercado. |
| RNF-03 | [DERIVADO] | Persistência centralizada: os dados registrados em um dispositivo devem estar disponíveis nos demais quando conectados. |
| RNF-04 | [DERIVADO] | Preservar integridade entre registros de compras, lotes, estoque, consumo, produção e vendas. |
| RNF-05 | [SUGESTÃO] | Interface em português brasileiro, valores em reais (BRL), medidas explícitas e datas em formato brasileiro. |
| RNF-06 | [SUGESTÃO] | Layout responsivo mobile-first, carregamento claro, feedback de sucesso/erro, acessibilidade básica e navegação por teclado. |
| RNF-07 | [SUGESTÃO] | Registro de data/hora de operações críticas e testes automáticos para cálculos. |

---

## 3. REGRAS DE NEGÓCIO

### 3.1 Produtos, ingredientes e receitas

**[CONFIRMADO]** Há apenas dois sabores: chocolate e doce de leite. A massa e a cobertura são de chocolate; a diferença entre os sabores é o recheio. Receita padronizada e marcas de ingredientes utilizadas de modo consistente.

**[PENDENTE]** Lista exata de ingredientes, suas marcas, unidades de medida, medidas por receita, rendimento por forma, códigos/identificadores das formas, tamanho da porção por sabor e eventual distribuição de uma mesma fornada entre sabores.

**[SUGESTÃO]** Cadastrar quantidades em unidades básicas por ingrediente (por exemplo, gramas, mililitros ou unidades), convertendo os tamanhos de pacotes de compra. Evitar duplicação lógica da massa e cobertura compartilhadas. Manter uma versão da receita usada em cada produção para que alterações futuras não modifiquem custos históricos.

### 3.2 Compras e estoque

**[CONFIRMADO]** Esther informa o nome do mercado, escolhe ingrediente de uma lista, registra o preço **por pacote**, quantidade, validade e data. Exemplo fornecido pelo solicitante: um saco de açúcar de 5 kg por R$ 10,00 representa R$ 10,00 por pacote, não R$ 10,00 por kg. Entradas de compras devem aumentar o saldo de estoque. Histórico precisa preservar informações por mercado e ingrediente.

**[PENDENTE — decisão crítica]** O requisito inicial pede aumento do estoque *ao adicionar o item no carrinho físico*, mesmo antes de concluir a compra. É preciso definir o que acontece quando um item é devolvido à prateleira, uma compra é abandonada ou o preço muda no caixa. Não assumir confirmação no checkout nem atualização irreversível sem aprovação.

**[SUGESTÃO]** Utilizar uma sessão de compra com itens provisórios durante o mercado e efetivar o estoque ao confirmar a compra. **Esta sugestão altera o instante da atualização desejada originalmente e requer aprovação explícita.** Como alternativa, efetivar cada item imediatamente e prever cancelamento/estorno seguro — também sujeito a aprovação.

**[SUGESTÃO]** Separar cada entrada em lote de aquisição com custo, quantidade, data e validade, mesmo quando o ingrediente já existe no catálogo. Estoque agregado = soma das quantidades remanescentes dos lotes válidos para contagem, observando a política de vencimentos ainda não definida.

### 3.3 Validade e disponibilidade

**[CONFIRMADO]** Exibir quantidade e validade de cada ingrediente; destacar aqueles perto de vencer e os que não permitem preparar mais uma receita.

**[PENDENTE]** Quantos dias antes do vencimento gera alerta? Um lote vencido deve ser bloqueado para produção automaticamente? Lotes próximos do vencimento contam como disponíveis? Qual política quando há mais de um lote?

**[SUGESTÃO]** Política FEFO (*first expired, first out*): consumir primeiro o lote que vence antes. Registrar consumo por lote para custo correto. Não implementar FEFO ou descarte automático como decisões aprovadas.

### 3.4 Registro de produção

**[CONFIRMADO]** Informar data, tipo/número de forma e número de formas produzidas; calcular pães de mel e consumo de ingredientes automaticamente, fazendo baixa no estoque.

Fórmulas conceituais, **válidas apenas após configuração de receita e rendimento**:

```text
unidades_produzidas = quantidade_de_formas × rendimento_por_forma
consumo_ingrediente = quantidade_de_formas × quantidade_do_ingrediente_por_forma
capacidade_em_formas = mínimo, entre ingredientes necessários,
                       de piso(saldo_utilizável / consumo_por_forma)
capacidade_em_unidades = capacidade_em_formas × rendimento_por_forma
```

**[PENDENTE]** Se uma produção contiver vários tipos de formas ou ambos os sabores, como distribuí-los? Quais tipos de forma são compatíveis com cada receita? Qual política diante de estoque insuficiente?

**[SUGESTÃO]** Impedir produção que deixaria estoque negativo, executar a gravação e a baixa de ingredientes em uma única transação e mostrar antes da confirmação o consumo previsto. Capacidade por sabor não pode ser somada como se sabores concorrentes não compartilhassem ingredientes: informar cenários isolados ou exigir um plano de produção misto.

### 3.5 Custo e resultados financeiros

**[CONFIRMADO]** Mostrar compras mensais, gasto por ingrediente, custo de uma fornada e custo unitário, receitas de vendas e lucro. Nesta primeira versão os custos considerados são apenas os de ingredientes.

**[DERIVADO]** Diferenciar dinheiro gasto em compras de valor dos ingredientes consumidos. Comprar um pacote inteiro não significa consumi-lo integralmente na fornada.

```text
valor_compra_item = quantidade_de_pacotes × preço_por_pacote
custo_ingrediente_consumido = quantidade_consumida × custo_unitário_base_aplicável
custo_fornada = soma(custos_dos_ingredientes_consumidos)
custo_unitário_fornada = custo_fornada / unidades_produzidas   (se > 0)
valor_liquido_venda = valor_bruto - desconto  (+/- ajustes aprovados)
resultado_sobre_ingredientes = receita_das_vendas - custo_dos_ingredientes_das_unidades_vendidas
```

**[PENDENTE]** Método do custo unitário dos ingredientes: custo por lote consumido, média ponderada, último preço ou outro? Como relacionar unidades vendidas com fornadas/custos históricos? Como registrar venda ainda não recebida? Qual a semântica exata de “reajuste” (desconto, acréscimo, preço manual)?

**[SUGESTÃO]** Valorizar ingredientes pelo custo dos lotes efetivamente consumidos, registrar o custo da produção ao confirmar uma fornada e, se aprovado controle de estoque de produto pronto, vincular venda às unidades produzidas para apurar custo das unidades vendidas.

**Atenção:** sem energia, gás, transporte, mão de obra, taxas e outras despesas, o indicador chamado “lucro” **não é lucro líquido contábil do negócio**. Rotular o indicador como **“resultado sobre ingredientes”** ou **“margem após ingredientes”** é uma sugestão de transparência, sujeita à aprovação do texto exibido.

### 3.6 Histórico e comparação de mercados

**[CONFIRMADO]** O histórico deve permitir sugerir qual mercado teve o menor preço por ingrediente e qual teve a compra total mais barata.

**[PENDENTE]** Período histórico usado, comparação por marcas/tamanhos equivalentes, atualização de preços, tratamento de mercados sem histórico de todos os itens e se “compra total” significa uma cesta específica planejada.

**[SUGESTÃO]** Normalizar preço por unidade-base, respeitando marca e embalagem comparáveis; exibir data do último preço registrado e destacar dados desatualizados. Calcular “mercado mais barato para a cesta” somente quando houver preços históricos comparáveis para **todos** os itens da cesta, ou explicar claramente as lacunas. Preço histórico não garante preço vigente.

### 3.7 Lista de compras

**[CONFIRMADO]** Existirá um botão para gerar uma lista de compras baseada no estoque, com ênfase nos ingredientes próximos do vencimento e na falta de insumos para realizar ao menos uma receita.

**[PENDENTE]** Quantidades recomendadas e critério de inclusão: repor até estoque mínimo, comprar para N formas/itens ou simplesmente listar ingredientes em falta? Um item próximo do vencimento entra na lista mesmo que haja saldo alto?

**[SUGESTÃO]** Mostrar listas separadas: “precisa repor para produzir” e “atenção à validade”; permitir informar produção desejada para calcular quantidades faltantes. Não impor essas regras sem aprovação.

---

## 4. TELAS E FLUXOS DO SISTEMA

As telas abaixo são a organização proposta do que foi descrito; **a composição exata da navegação ainda não foi aprovada**.

### 4.1 Telas propostas

| Tela | Estado da necessidade | Conteúdo e ações |
|---|---|---|
| Entrada por PIN | [CONFIRMADO] | Digitar PIN para acessar; tratamento seguro de falhas é [SUGESTÃO]. |
| Painel geral | [CONFIRMADO] | Gastos mensais, gasto por ingrediente, custo por fornada/unidade, vendas/resultado, avisos de estoque e validade. Gráficos são [SUGESTÃO]. |
| Compras no mercado | [CONFIRMADO] | Mercado, data, ingrediente em seleção, quantidade de pacotes, preço por pacote e validade. Estado provisório/efetivado é [PENDENTE]. |
| Estoque | [CONFIRMADO] | Lista de ingredientes, quantidades, validade, destaques de insuficiência e vencimento, capacidade de produção. Exibição por lote é [SUGESTÃO]. |
| Receitas e formas | [DERIVADO] | Configurar ingredientes e quantidades por receita/forma, capacidade e sabores, quando dados reais forem fornecidos. |
| Produção | [CONFIRMADO] | Data, tipo de forma, número de formas, cálculo de unidades, prévia de consumo e confirmação da baixa. Prévia é [SUGESTÃO]. |
| Vendas | [CONFIRMADO] | Lançamento de venda, sabor/quantidade, canal/forma, preço e desconto/reajuste. Controle de estoque de prontos é [SUGESTÃO]. |
| Histórico e preços | [CONFIRMADO] | Pesquisar compras por ingrediente/mercado, comparar valores unitários e compras históricas. |
| Lista de compras | [CONFIRMADO] | Indicar estoque e itens críticos, gerar lista de reposição conforme critério a definir. |
| Configuração | [SUGESTÃO] | Dados de catálogos, PIN, limites de alertas e preferências. |

### 4.2 Fluxo A — comprar no mercado

```text
Abrir sistema no celular → informar PIN → abrir Compras
→ informar/selecionar supermercado e data
→ selecionar ingrediente já cadastrado
→ informar embalagem/tamanho (se houver mais de uma), quantidade de pacotes,
   preço por pacote e validade
→ registrar item → visualizar itens registrados e estado do estoque
→ repetir para os demais produtos
→ [PENDENTE: confirmar/encerrar compra ou manter entradas imediatas]
→ consultar histórico e saldo no computador
```

### 4.3 Fluxo B — produzir

```text
Abrir Produção → informar data → escolher forma/tipo e quantidade
→ [PENDENTE: escolher sabor ou divisão entre sabores]
→ calcular ingredientes, unidades e custo previsto
→ validar disponibilidade conforme política aprovada
→ confirmar operação → registrar produção e descontar ingredientes
→ disponibilizar custo da fornada e custo por unidade
```

### 4.4 Fluxo C — vender

```text
Abrir Vendas → informar data, sabor(es), quantidade e canal de venda
→ indicar valor/preço e desconto/reajuste, se houver
→ salvar venda → atualizar histórico e faturamento
→ [SUGESTÃO: baixar produtos prontos e apropriar custo das unidades vendidas]
```

### 4.5 Fluxo D — consultar estoque e planejar compras

```text
Abrir Estoque → verificar saldos, validade e capacidade produtiva
→ visualizar alertas de vencimento/insuficiência
→ gerar lista de compras [quantidades e lógica pendentes]
→ consultar preços históricos por ingrediente e mercado
```

---

## 5. TECNOLOGIAS E ARQUITETURA

### 5.1 Decidido em termos de produto [CONFIRMADO]

- Aplicação **web**, adaptada para **celular, tablet e computador**.
- Uso por **uma pessoa**, sem contas individuais tradicionais, com **acesso solicitado por PIN**.
- Dados compartilhados entre os dispositivos e histórico persistente são consequências do objetivo declarado.
- Fluxo de compra pensado prioritariamente para uso no celular.

### 5.2 Tecnologias mencionadas anteriormente, **não aprovadas** [SUGESTÃO]

| Camada | Proposta anterior | Status |
|---|---|---|
| Interface | React | Sugerido, não decidido |
| Linguagem | TypeScript | Sugerido, não decidido |
| Estilos | Tailwind CSS | Sugerido, não decidido |
| Banco relacional | PostgreSQL | Sugerido, não decidido |
| Backend e serviços | Supabase | Sugerido, não decidido |
| Implantação web | Vercel | Sugerido, não decidido |

**[PENDENTE]** A estrutura concreta do frontend (ex.: Vite, Next.js ou outra), a implementação de autenticação com PIN, a forma de executar operações de estoque de maneira atômica, o provedor de hospedagem e a estratégia de backup. **Não selecionar automaticamente uma opção como se tivesse aprovação.**

### 5.3 Princípios de arquitetura [SUGESTÃO]

1. Separar interface, validação de entrada, lógica de negócios, acesso a dados e relatórios.
2. Executar mutações de compras/produção em operações transacionais no servidor/banco, com proteção contra duplicação.
3. Centralizar cálculos monetários e conversões de unidades; evitar regras espalhadas pelos componentes visuais.
4. Usar migrações versionadas do banco, índices apropriados, chave estrangeira e restrições de integridade.
5. Manter segredos fora do frontend e do repositório; fornecer `.env.example` sem valores reais.
6. Apoiar os fluxos críticos em testes de unidade, integração e ponta a ponta.

### 5.4 Segurança do PIN — atenção [SUGESTÃO / PENDENTE]

O pedido de “somente PIN, sem login” define a **experiência do usuário**, não uma autorização para deixar dados públicos. Um PIN curto isolado é fraco se utilizado sem proteções. Decidir como autenticar de forma segura sem exigir uma segunda senha rotineira. Uma opção é validação **no servidor**, PIN armazenado como hash forte com salt, limitação de tentativas, sessão segura e acesso a dados apenas após validação. Se for adotado Supabase, impedir acesso irrestrito às tabelas via chaves públicas e planejar o mecanismo de autorização/RLS compatível com o PIN. **Não colocar PIN nem credenciais privilegiadas no código cliente.**

---

## 6. ESTRUTURA SUGERIDA DE PASTAS E ARQUIVOS

> **[SUGESTÃO]** Estrutura ilustrativa para uma aplicação React/TypeScript com uma API/serviços de backend separados. Só criar após aprovação da stack. O Codex pode adaptar a organização ao framework escolhido.

```text
segredinhos-pao-de-mel/
├── ESPECIFICACAO.md
├── README.md
├── .gitignore
├── .env.example
├── docs/
│   ├── DECISOES.md                 # decisões aprovadas, datas e responsáveis
│   ├── PENDENCIAS.md                # perguntas sem resposta e impactos
│   ├── FLUXOS.md                    # fluxos definidos
│   └── MODELO_DADOS.md             # diagrama, campos e invariantes
├── frontend/
│   ├── package.json
│   ├── src/
│   │   ├── app/                     # inicialização e rotas
│   │   ├── components/              # componentes reutilizáveis
│   │   ├── features/
│   │   │   ├── access-pin/
│   │   │   ├── dashboard/
│   │   │   ├── ingredients/
│   │   │   ├── purchases/
│   │   │   ├── inventory/
│   │   │   ├── recipes/
│   │   │   ├── production/
│   │   │   ├── sales/
│   │   │   └── shopping-list/
│   │   ├── services/                # integração com API
│   │   ├── lib/                     # utilitários e formatos
│   │   ├── types/
│   │   └── styles/
│   └── tests/
├── backend/
│   ├── src/
│   │   ├── modules/
│   │   │   ├── auth/
│   │   │   ├── catalogs/
│   │   │   ├── purchases/
│   │   │   ├── inventory/
│   │   │   ├── recipes/
│   │   │   ├── production/
│   │   │   ├── sales/
│   │   │   └── reports/
│   │   ├── db/
│   │   ├── shared/
│   │   └── main.ts
│   └── tests/
├── database/
│   ├── migrations/
│   └── seed/                         # apenas catálogos REAIS aprovados
└── tests/
    └── e2e/
```

**[SUGESTÃO]** Se for adotada uma plataforma *backend-as-a-service*, substituir o diretório `backend/` por funções server-side e políticas de autorização adequadas, preservando testes e segregação da lógica. Não gerar código backend duplicado sem necessidade.

---

## 7. BANCO DE DADOS E RELACIONAMENTOS NECESSÁRIOS

### 7.1 Modelo conceitual mínimo proposto [SUGESTÃO]

As entidades abaixo são um **projeto de modelagem**, não uma lista de tabelas formalmente aprovada. Os nomes são sugestões. Os campos listados são mínimos conceituais; chaves técnicas/índices/auditoria serão definidos após a escolha da stack.

| Entidade sugerida | Campos conceituais relevantes | Relações e finalidade |
|---|---|---|
| `ingredients` | id, nome, marca, unidade_base, ativo | Catálogo de ingredientes reais. |
| `ingredient_packages` | id, ingredient_id, descrição, quantidade_na_unidade_base | Um ingrediente pode ter uma ou mais apresentações comerciais; cadastros dependem da definição de embalagens. |
| `markets` | id, nome | Referência de mercado para comparar históricos. |
| `purchases` | id, market_id, data_compra, estado_se_aprovado | Compra/visita a mercado, com múltiplos itens. |
| `purchase_items` | id, purchase_id, ingredient_id, package_id, quantidade_pacotes, preço_pacote, validade | Linhas de compra e preço histórico, preservando tamanho do pacote usado na transação. |
| `stock_lots` | id, purchase_item_id, ingredient_id, qtd_original_base, qtd_restante_base, validade, custo_total | Saldo por entrada e vencimento; recomendado pela necessidade de distinguir compras diferentes. |
| `stock_movements` | id, ingredient_id, lot_id, tipo, quantidade_base, referência_origem, data_hora | Rastro de entradas e consumos (invariantes de auditoria). |
| `product_variants` | id, nome_sabor | Duas variações: chocolate e doce de leite. |
| `mold_types` | id, código_número, capacidade_unidades | Formas numeradas/tipificadas e rendimento fixo. |
| `recipe_versions` | id, mold_type_id, product_variant_id, rendimento_unidades, versão/ativo | Receita aplicável a uma configuração de produção; formato final pendente. |
| `recipe_ingredients` | id, recipe_version_id, ingredient_id, quantidade_base | Quantidade padronizada por forma/configuração. |
| `production_batches` | id, data_produção, recipe_version_id, quantidade_formas, unidades_produzidas, custo_ingredientes | Registro da fornada com resultado e custo congelados historicamente. |
| `production_consumptions` | id, production_batch_id, stock_lot_id, ingredient_id, quantidade_base, custo_atribuído | Detalha de quais entradas saíram ingredientes e os custos. |
| `sales` | id, data_venda, canal, valor_bruto, desconto, ajuste, valor_final | Cabeçalho de venda. Sem dados de cliente até eventual aprovação. |
| `sale_items` | id, sale_id, product_variant_id, quantidade, valor_unitário, desconto_item_se_aprovado | Detalhamento de sabores e unidades vendidos. |

### 7.2 Tabelas condicionais [SUGESTÃO — precisam de aprovação]

- `finished_goods_batches` ou `finished_goods_stock`: saldo de pães de mel prontos por sabor/produção, **somente** se o controle de produto acabado for aprovado.
- `sale_batch_allocations`: ligação de unidades vendidas às fornadas, para custo das unidades vendidas, **somente** se o método de custeio exigir/autorizar esse detalhamento.
- `shopping_sessions` e `shopping_session_items`: rascunhos de carrinho antes de efetivar estoque, **somente** se esse fluxo for aprovado.
- `settings` / `security_sessions`: configurações de validade e estado de sessões do PIN, dependendo da arquitetura de autenticação escolhida.
- `recipe_components` e `recipe_component_ingredients`: modelo opcional para massa/cobertura compartilhadas e variações de recheio; alternativa a cadastrar todas as linhas de cada receita por sabor e forma.

### 7.3 Relacionamentos principais [SUGESTÃO]

```text
markets (1) ─── (N) purchases (1) ─── (N) purchase_items
ingredients (1) ─── (N) ingredient_packages
ingredients (1) ─── (N) purchase_items
purchase_items (1) ─── (0..N) stock_lots
stock_lots (1) ─── (N) stock_movements
mold_types (1) ─── (N) recipe_versions
product_variants (1) ─── (N) recipe_versions
recipe_versions (1) ─── (N) recipe_ingredients (N) ─── (1) ingredients
recipe_versions (1) ─── (N) production_batches
production_batches (1) ─── (N) production_consumptions (N) ─── (1) stock_lots
sales (1) ─── (N) sale_items (N) ─── (1) product_variants
```

**Ponto de modelagem a validar:** `production_batches` pode exigir itens-filhos (`production_batch_items`) caso uma única operação produza vários tipos de formas e sabores. Escolher estrutura após definir o comportamento real da Esther.

### 7.4 Restrições e armazenamento [SUGESTÃO]

- Identificadores únicos e chaves estrangeiras efetivas; campos obrigatórios no banco, além do frontend.
- Quantidades armazenadas em decimal exato (`NUMERIC/DECIMAL`) com unidade-base identificada; nunca interpretar “1 pacote” automaticamente como “1 kg”.
- Preços preferencialmente em centavos inteiros para o valor por pacote, com cálculos fracionários de custo por grama/mL em decimal de precisão adequada; arredondar apenas em pontos financeiros definidos.
- Proibir saldos negativos e quantidades inválidas conforme as regras aprovadas.
- Imutabilidade ou rastreio das informações históricas relevantes: não recalcular retroativamente custo de uma produção quando o preço do catálogo mudar.
- Registrar data/hora da operação e data de negócio informada separadamente quando necessário.
- Definir política de alterações/cancelamentos de compras, produção e vendas antes de habilitá-los.

---

## 8. VALIDAÇÕES, SEGURANÇA E TRATAMENTO DE ERROS

### 8.1 Validações funcionais [SUGESTÃO / DERIVADO]

| Operação | Validação recomendada |
|---|---|
| Compra | Mercado e ingrediente existentes; pacote/tamanho válido; quantidade de pacotes > 0; preço por pacote >= 0 (definir se zero é admissível); data real; validade conforme política decidida. |
| Estoque | Conversão pacote→unidade-base sem perda de precisão; impedir quantidades inconsistentes; distinguir lotes com validade diferente. |
| Receita | Referências a ingredientes válidos; quantidade de ingrediente > 0; rendimento de forma > 0; versão válida no momento da produção. |
| Produção | Data válida, tipo de forma cadastrado, quantidade de formas inteiro positivo; insumos disponíveis; operação atômica. |
| Venda | Quantidade inteira positiva, sabor válido, preço/desconto numérico; evitar valor final negativo sem regra explícita. |
| PIN | Não armazenar nem conferir PIN em JavaScript do navegador; processar/verificar credencial de forma segura no servidor. |

### 8.2 Segurança [SUGESTÃO]

- Aplicar HTTPS em produção e isolar segredos no ambiente servidor.
- Guardar PIN com hash resistente a força bruta e sal; não registrar PIN em logs.
- Limitar tentativas de PIN, aplicar atraso/bloqueio progressivo; definir processo seguro de recuperação/troca do PIN.
- Proteger **todas** as leituras e gravações de dados, incluindo endpoints/API e políticas do banco, não apenas as rotas visuais.
- Sessões com prazo de validade e possibilidade de sair; preferir cookies seguros e `HttpOnly` quando aplicável.
- Validar dados tanto no frontend quanto no servidor; usar parâmetros preparados/ORM para consultas.
- Criar rotinas de backup, restauração e monitoramento básico antes de colocar dados reais da empresa.
- Não incluir segredos em commits, prints, mensagens de erro ou `.env.example`.

### 8.3 Erros e conflitos [SUGESTÃO]

- Exibir erro compreensível sem apagar os dados que Esther digitou.
- Informar quando estiver sem conexão e **não afirmar que uma compra foi salva até confirmação do servidor**.
- Proteger duplo clique, reenvio e concorrência com identificador idempotente/controle transacional para evitar estoque duplicado.
- Se a baixa de qualquer ingrediente falhar, não gravar produção parcialmente.
- Distinguir “estoque insuficiente”, “receita não configurada”, “validade incompatível”, “PIN incorreto” e “falha temporária”.
- Não esconder ausência de preços históricos em comparação de mercado; usar “dados insuficientes” quando apropriado.

---

## 9. ETAPAS DE IMPLEMENTAÇÃO EM ORDEM LÓGICA

Cada etapa exige entregáveis verificáveis. Não antecipar funcionalidades de etapas posteriores sem aprovação.

### Fase 0 — Definições e plano técnico (obrigatória antes do código de produto)

- Ler esta especificação e inspecionar o repositório existente.
- Criar `docs/PENDENCIAS.md` e `docs/DECISOES.md`, registrando propostas e decisões confirmadas sem inventar respostas.
- Propor stack, modelo de segurança por PIN, transação de estoque, custos e fluxo de compras; destacar decisões bloqueantes.
- Redigir plano de implementação em tarefas pequenas, com critérios de conclusão.
- **Parada de aprovação:** não instalar stack, construir banco real ou implementar fluxos ambíguos até que as decisões necessárias sejam aprovadas.

### Fase 1 — Fundação

- Após aprovação da stack: criar o projeto, lint/formatter, validação de tipos, testes, scripts, configuração de ambiente e layout responsivo básico.
- Implementar mecanismo seguro de acesso por PIN conforme decisão aprovada, sem dados reais.
- Configurar migrações e conexão ao banco, com proteções adequadas.

### Fase 2 — Cadastros básicos

- Implementar cadastro dos ingredientes, marcas, unidades, embalagens se aprovadas, mercados, formas e variações de sabor.
- Permitir que Esther informe a receita real posteriormente sem depender de dados fictícios.
- Registrar as regras de validação dos cadastros e testar persistência.

### Fase 3 — Compras e estoque

- Implementar fluxo de compras **segundo a política aprovada de registro/efetivação**.
- Salvar histórico de preços, validades e quantidades; manter saldos consistentes.
- Implementar consulta de estoque e alertas conforme prazo/política aprovados.

### Fase 4 — Receitas, produção e custo

- Configurar formas, quantidades exatas por receita e recheio/sabor.
- Calcular capacidade produtiva, unidades por forma e consumo previsto.
- Implementar baixa atômica e custeio conforme política aprovada.
- Testar receitas com números **sintéticos exclusivamente em ambiente de teste**.

### Fase 5 — Vendas e resultado financeiro

- Implementar registro de vendas, sabores, canais, desconto/reajuste.
- Calcular faturamento e custo/resultado com método de apropriação aprovado.
- Se o estoque de produtos prontos for aprovado, implementá-lo e vinculá-lo às vendas.

### Fase 6 — Dashboard, lista de compras e comparação

- Relatórios mensais de compra e gastos por ingrediente.
- Custos por produção e custo unitário, resultado relacionado às vendas.
- Lista de compras, vencimentos, capacidade produtiva e comparação entre mercados segundo regras aprovadas.

### Fase 7 — Homologação e disponibilização

- Testes ponta a ponta em celular, tablet e desktop; correções de acessibilidade e usabilidade.
- Testes de concorrência/idempotência, backup/recuperação, autenticação e migrações.
- Implantar apenas após aprovação da infraestrutura e dos dados reais.
- Preparar instruções curtas de operação para Esther.

**Critério de avanço:** registrar o que foi implementado, decisões adotadas, testes executados, arquivos alterados e pendências antes da próxima fase.

---

## 10. CRITÉRIOS DE ACEITAÇÃO E TESTES

A tabela separa critérios para **comportamentos confirmados** de testes que só podem ser finalizados após decisão de negócio.

| ID | Estado | Cenário de aceitação / teste |
|---|---|---|
| CA-01 | [CONFIRMADO] | Ao iniciar a operação, sem nenhuma compra, todos os ingredientes cadastrados apresentam quantidade 0. |
| CA-02 | [CONFIRMADO + PENDENTE] | Ao registrar ingrediente na compra pelo celular com mercado, preço por pacote, quantidade e validade, o histórico é preservado e o estoque aumenta **no momento de efetivação que for aprovado**. |
| CA-03 | [CONFIRMADO] | Duas compras do mesmo ingrediente por preços, mercados ou validades distintos aparecem no histórico sem sobrescrever a compra anterior. |
| CA-04 | [CONFIRMADO] | A consulta de estoque mostra quantidade disponível e permite identificar datas de validade das entradas. |
| CA-05 | [CONFIRMADO + PENDENTE] | O sistema destaca ingredientes perto de vencer conforme o prazo de alerta configurado/aprovado. |
| CA-06 | [CONFIRMADO] | Depois de cadastrar receitas e rendimentos reais, registrar N formas calcula a quantidade correta de unidades e ingredientes consumidos. |
| CA-07 | [CONFIRMADO] | Uma produção confirmada reduz o estoque exatamente nas quantidades calculadas e mantém o histórico de produção. |
| CA-08 | [CONFIRMADO + PENDENTE] | A capacidade de produção é calculada a partir do ingrediente limitante segundo a regra de saldo utilizável aprovada; ingredientes compartilhados não são contados duas vezes em cenários simultâneos. |
| CA-09 | [CONFIRMADO] | Uma venda registra data, itens/sabor, quantidade, canal e eventual desconto/reajuste, preservando seu valor final. |
| CA-10 | [CONFIRMADO] | Relatório do mês soma os valores das compras do período e apresenta gasto por ingrediente. |
| CA-11 | [CONFIRMADO + PENDENTE] | Custo da fornada = custo dos ingredientes efetivamente consumidos segundo método de valorização aprovado; custo unitário divide pelo rendimento registrado. |
| CA-12 | [CONFIRMADO + PENDENTE] | O resultado financeiro deduz custos das unidades vendidas das vendas correspondentes, quando método de apropriação estiver aprovado, sem confundir compras com consumo. |
| CA-13 | [CONFIRMADO + PENDENTE] | A comparação por mercado usa preços históricos identificáveis, com tamanho de pacote e período comparáveis segundo política aprovada. |
| CA-14 | [CONFIRMADO + PENDENTE] | A lista de compras evidencia ingredientes em falta e alertas de validade; quantitativos de reposição dependem do critério aprovado. |
| CA-15 | [CONFIRMADO] | A interface é utilizável em celular, tablet e computador, e o lançamento de compra funciona no celular. |
| CA-16 | [CONFIRMADO + SUGESTÃO] | Sem informar PIN válido, nenhum dado de negócio fica acessível; verificar proteção também no backend, não apenas na UI. |
| CA-17 | [SUGESTÃO] | Enviar duas vezes a mesma operação não duplica entradas, vendas ou baixas de estoque. |
| CA-18 | [SUGESTÃO] | Falha na baixa de um ingrediente desfaz integralmente a transação de produção. |
| CA-19 | [SUGESTÃO] | Preços fracionários por grama/mL mantêm precisão e os totais em reais apresentam arredondamento consistente. |
| CA-20 | [SUGESTÃO] | Não há acesso a dados via API sem sessão válida; segredos e PIN não aparecem no frontend. |

### Conjunto recomendado de testes [SUGESTÃO]

- **Unitários:** conversão de medidas, quantidade de ingredientes por forma, rendimento, capacidade limitada pelo ingrediente mais escasso, custo por lote/média conforme decisão, preço por pacote, desconto, agregação mensal, limites de validade e arredondamentos.
- **Integração:** lançamento de compra/entrada de estoque, produção/saída de estoque, venda/resultado, histórico por supermercado, autorização pelo PIN e regras de consistência do banco.
- **End-to-end:** fluxo de compra no celular, consulta no desktop, cadastro de receita, produção, venda, geração de lista e tratamento de erro.
- **Casos-limite:** estoque vazio, receita incompleta, validade vencida, produto com vários lotes/preços, falta de um ingrediente, operação repetida, duas requisições simultâneas, queda de conexão, PIN incorreto e mercado sem histórico comparável.
- **Dados de testes:** inventar números somente em fixtures explícitas de teste; jamais inserir dados fictícios como ingredientes/estoque real de produção.

---

## 11. MATRIZ DE DECISÕES PENDENTES

> Perguntas a responder com o solicitante/Esther. `BLOQUEANTE` significa que a decisão impede **determinada etapa** ou cálculo, não necessariamente a criação de toda a aplicação.

| ID | Prioridade | Questão pendente | Impacto |
|---|---|---|---|
| P-01 | **BLOQUEANTE: arquitetura** | Aprovar ou alterar React, TypeScript, Tailwind, PostgreSQL, Supabase e Vercel; definir framework e implantação. | Fases 1–7 |
| P-02 | **BLOQUEANTE: segurança** | Como criar, trocar/recuperar e validar o PIN; tempo de sessão; política de tentativas e autorização de dados. | Fase 1 |
| P-03 | **BLOQUEANTE: compras** | Estoque aumenta ao selecionar item na prateleira ou somente ao fechar compra? Como cancelar/remover/alterar item? | Fase 3 |
| P-04 | **BLOQUEANTE: modelagem de custo** | Definir custeio dos ingredientes (por lote, média etc.) e política de consumo dos lotes/FEFO. | Fases 3–5 |
| P-05 | **BLOQUEANTE: produção real** | Informar catálogo de ingredientes, marcas, unidades, quantidades, formas, rendimentos e receitas por sabor. | Fase 4 e validação com dados reais |
| P-06 | Alta | A mesma operação pode conter formas de diferentes tipos e dois sabores? Como distribuir quantidades? | Fase 4 |
| P-07 | Alta | Controlar estoque de pães de mel prontos por sabor? Como vincular venda à fornada/custo? | Fase 5 e lucro |
| P-08 | Alta | Definir preço padrão de venda por sabor, reajuste, desconto e possibilidade de vários sabores na mesma venda. | Fase 5 |
| P-09 | Alta | Definir prazo de aviso de validade, política para produtos vencidos e cálculo do saldo utilizável. | Fases 3–4 |
| P-10 | Média | Definir regra de geração de lista e quantidade de reposição (mínimo ou produção-alvo). | Fase 6 |
| P-11 | Média | Definir referência temporal e critérios de comparação de supermercado/cesta e ausência de dados. | Fase 6 |
| P-12 | Média | Definir se a venda pode ocorrer sem recebimento imediato e como será exibido o “lucro”. | Fases 5–6 |
| P-13 | Média | Definir correção/cancelamento de lançamentos errados sem um módulo geral de ajustes de estoque. | Fases 3–5 |
| P-14 | Média | Definir quais dados adicionais de venda/canal serão obrigatórios e se preço por sabor é editável. | Fase 5 |
| P-15 | Média | Confirmar padronização pt-BR, moeda BRL e fuso de negócio usado para relatórios por data. | Fases 1 e 6 |

**Não confundir ausência de dados de receita com bloqueio absoluto do projeto:** cadastros, telas e fluxos podem ser construídos para receber a receita posteriormente, mas cálculos operacionais reais não podem ser validados antes da informação da Esther.

---

## 12. INSTRUÇÕES DE EXECUÇÃO PARA O CODEX

1. Ler integralmente `ESPECIFICACAO.md` antes de fazer alterações.
2. Inspecionar a pasta do projeto; não pressupor que já há dependências, arquivos ou infraestrutura configurados.
3. Tratar requisitos [CONFIRMADO] como objetivos e [SUGESTÃO] como opções não autorizadas; tornar [PENDENTE] explícito, com impacto e proposta de resolução.
4. **Iniciar pela Fase 0.** Produzir proposta técnica e plano de execução; **não assumir que sugestões anteriores de tecnologia estão aprovadas**.
5. Solicitar apenas aprovações realmente necessárias para avançar à próxima fase, agrupando perguntas por decisão.
6. Depois da aprovação, implementar uma etapa por vez, com código limpo, migrações e testes, sem pular para funcionalidades futuras.
7. Para toda mudança, listar: requisitos atendidos, arquivos criados/alterados, comandos/testes executados, resultados e pontos pendentes.
8. Não criar dados reais fictícios, não expor segredos e não implementar autenticação client-side insegura como substituto do PIN.
9. Se uma regra essencial estiver ambígua, registrar a pendência antes de implementar comportamento que possa gerar dados ou resultados financeiros incorretos.
10. Manter o documento de decisões atualizado à medida que o proprietário do projeto aprovar escolhas.

---

## 13. RESUMO EXECUTIVO PARA DESENVOLVIMENTO

**Confirmado:** sistema web simples e responsivo para Esther; dois sabores; compras com mercado/data/quantidade/valor por pacote/validade; estoque e alertas; receita e formas padronizadas; produção com baixa automática; vendas com desconto; gastos e custo unitário por fornada; consulta de lucro; comparação histórica de mercados; lista de compras; acesso por PIN; sem estoque inicial; sem embalagem/despesas extras/perdas na primeira versão.

**Sugerido, não aprovado:** React, TypeScript, Tailwind, PostgreSQL, Supabase, Vercel; arquitetura em módulos; lotes de estoque; FEFO; sessões de compra; estoque de produto acabado; versionamento de receitas; custeio por lotes; transações atômicas; componentes compartilhados das receitas e estrutura de pastas proposta.

**Ainda precisa de definição:** ingredientes, marcas, quantidades/rendimentos, comportamento de carrinho/checkout, critérios de validade e reposição, método de custo e alocação às vendas, controle do produto final, regras de desconto/preço, segurança prática do PIN e stack.

**Princípio central:** produzir números confiáveis, não apenas uma interface agradável. É melhor adiar um cálculo sem dados/regra suficientes do que mostrar um valor aparentemente exato, porém incorreto.
