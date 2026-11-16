# Receita informada pela Esther

Registro documental em 16/11/2026. Fonte: informações reais fornecidas pelo solicitante como receita da Esther nesta sessão. As quantidades e marcas abaixo estão **[CONFIRMADAS] como informadas**, sem completar embalagens ou converter medidas culinárias. Este documento não é um cadastro operacional e não autoriza a implementação da Fase 4.

## Produção confirmada

- Uma receita completa corresponde a uma fornada.
- Cada fornada utiliza duas formas do mesmo tamanho.
- Uma forma produz 50 pães de mel de chocolate.
- A outra produz 50 pães de mel de doce de leite.
- O total é de 100 pães de mel por fornada.
- Esther sempre produz os dois sabores juntos; não existe produção individual de um sabor no processo atual.
- O sistema deverá registrar quantidades inteiras positivas de fornadas.

**[DERIVADO]** Para N fornadas, com N inteiro positivo: 50 × N unidades de chocolate, 50 × N unidades de doce de leite e 100 × N unidades totais. São duas formas por fornada, não duas fornadas. Essa relação não pressupõe quantos pares de formas físicos existem nem quantas fornadas podem ser assadas simultaneamente.

As listas seguintes pertencem à receita completa de uma fornada. Não duplicar massa/cobertura ao representar os dois sabores. A divisão quantitativa de consumo/custo entre sabores não foi definida; não assumir divisão igual só porque as quantidades produzidas são iguais.

## Massa — por fornada [CONFIRMADO]

| Ingrediente | Quantidade informada |
|---|---|
| Leite condensado | 1 embalagem |
| Leite de vaca | Na mesma medida da embalagem de leite condensado |
| Ovos | 3 ovos |
| Mel | 1/2 xícara |
| Óleo | 1/2 xícara |
| Chocolate em pó | 1/2 xícara |
| Canela | 1 colher de sopa |
| Cravo-da-índia | 1 colher de chá |
| Noz-moscada | 1 colher de chá |
| Farinha de trigo | 3 xícaras |
| Bicarbonato | 1 colher de chá |
| Fermento | 1 colher de chá |

## Recheio de brigadeiro [CONFIRMADO]

| Ingrediente | Quantidade informada |
|---|---|
| Leite condensado | 2 embalagens |
| Creme de leite | 1 embalagem |
| Manteiga | 1 colher |
| Chocolate em pó | 2 colheres |

O tamanho das colheres de manteiga e chocolate em pó não foi informado. Não substituir automaticamente por colher de sopa ou de chá.

## Recheio de doce de leite [CONFIRMADO]

| Ingrediente | Quantidade informada | Marca informada |
|---|---|---|
| Doce de leite | 500 g | Itambé |

## Cobertura [CONFIRMADO]

| Ingrediente | Quantidade informada | Marca/linha informada |
|---|---|---|
| Chocolate fracionado | 1,5 kg | Harald Top |

500 g e 1,5 kg são quantidades de consumo informadas para a receita, não tamanhos aprovados das embalagens de compra. Chocolate em pó e chocolate fracionado são ingredientes distintos; não unificar seus cadastros. Não inferir composição, teor, variedade ou apresentação comercial a partir dos nomes.

## Dados ainda necessários [PENDENTE — P-05]

| ID de detalhe | Informação necessária | Motivo |
|---|---|---|
| P-05-R1 | Conteúdo e unidade de cada embalagem de leite condensado e creme de leite usada na receita; confirmar se o leite condensado da massa e do brigadeiro tem mesma marca/apresentação. | “Embalagem” ainda não identifica uma quantidade-base nem autoriza somar pacotes de apresentações desconhecidas. |
| P-05-R2 | Medida efetiva de leite de vaca em ml ou descrição mensurável do enchimento da embalagem usada como referência. | A massa líquida do leite condensado não determina o volume do recipiente nem a quantidade de leite de vaca. |
| P-05-R3 | Equivalência real em g/ml/un das xícaras/colheres por ingrediente; tipo/tamanho das colheres não especificadas do brigadeiro e modo de preenchimento dos utensílios quando necessário. | Não usar xícara/colher padrão ou densidade presumida; ingredientes diferentes não têm a mesma massa por volume. Uma medição real direta em unidade-base é alternativa à conversão por utensílio. |
| P-05-R4 | Marcas dos demais ingredientes e apresentações comerciais reais, com conteúdo/unidade. Confirmar também a apresentação comprada de Itambé e Harald Top. | O sistema usa cadastro por ingrediente/marca e apresentações; as duas marcas informadas não completam o catálogo. Se houver ingrediente sem marca, definir sua identificação sem inventar um valor. |
| P-05-R5 | Código/identificação e tamanho real das formas utilizadas; relação com os cadastros existentes. | “Mesmo tamanho” e rendimento 50 não identificam automaticamente um registro de forma nem suas dimensões. |

Quantidades originais e medidas culinárias serão preservadas neste documento mesmo após futuras equivalências confirmadas. Não usar informação ausente como zero, nem declarar consumo/capacidade/custo operacional calculável enquanto faltar uma quantidade necessária.

## Conflitos e impacto na modelagem anterior

| Proposta/cadastro anterior | Informação nova e consequência documental |
|---|---|
| Registrar quantidade de formas e escolher sabor/configuração isoladamente. | O registro operacional deverá usar fornadas inteiras positivas e sempre produzir ambos os sabores na proporção fixa 50/50. Escolha individual de sabor não representa o processo atual. |
| Consumo por forma multiplicado pelo número de formas. | A receita agora foi informada por fornada de duas formas. Usá-la como consumo de uma forma e multiplicar por duas duplicaria o consumo. Não dividir a receita em duas metades iguais para resolver isso sem informação adicional. |
| Receita ligada a uma forma e a um sabor, com capacidade por cenário isolado. | Precisa ser revista para representar uma receita completa com duas saídas simultâneas. A capacidade operacional deverá ser expressa em fornadas completas; não calcular capacidades independentes por sabor nem somá-las. |
| Cadastro `molds` com código, descrição e rendimento por forma. | O rendimento físico informado é 50 por forma, enquanto a fornada rende 100. Não gravar 100 como rendimento de uma forma, duplicar tipos de forma apenas pelo sabor, escolher código existente ou alterar dados automaticamente. Duas formas físicas do mesmo tamanho não implicam dois tipos de forma distintos no cadastro. |
| Componentes compartilhados opcionais (RF-21). | Os grupos massa, brigadeiro, doce de leite e cobertura são dados confirmados da receita. Isso não aprova por si só tabelas de componentes, versionamento ou uma arquitetura de receita específica. |
| Custo unitário genérico por fornada/sabor. | Método de custeio e alocação de massa/cobertura entre sabores continuam pendentes. Igual rendimento por sabor não prova igual custo. |

**[SUGESTÃO para o planejamento futuro, sem implementação autorizada]** Representar uma configuração de receita por fornada completa, com insumos consumidos uma única vez e saídas fixas por sabor. Preservar receita/rendimento usados historicamente. A estrutura concreta deverá ser apresentada para aprovação antes da Fase 4.

P-06 fica resolvida quanto à composição da produção atual: duas formas do mesmo tamanho, sabores sempre juntos e entrada em fornadas inteiras. Permanecem a identificação das formas, a política diante de estoque insuficiente, o tratamento de produções retroativas/correções e o desenho técnico/histórico da receita. FEFO e bloqueio desde o início do dia da validade já foram aprovados na Fase 3; método de valorização do consumo (P-04) não foi decidido por este registro.

## Limites desta atualização

Somente documentação. Não houve cadastro automático de ingredientes/marcas/apresentações/formas, alteração de banco/migração, mudança de funcionalidades ou implementação de receita, consumo, baixa de estoque, produção ou custeio. A Fase 4 continua sem autorização. Não houve commit ou push.
