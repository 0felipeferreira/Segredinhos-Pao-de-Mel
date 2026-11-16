# Prompt inicial para o Codex (colar no painel do Codex no VS Code)

Você é o responsável técnico por iniciar o projeto web **Segredinhos Pão de Mel** neste diretório de trabalho do Visual Studio Code.

**Fonte de verdade:** leia integralmente o arquivo `ESPECIFICACAO.md` na raiz do projeto antes de planejar ou escrever código. Ele consolida o levantamento de requisitos, regras de negócio, fluxos, modelo de dados proposto, pendências, etapas e critérios de aceitação.

## Regras obrigatórias

1. Diferencie rigorosamente **[CONFIRMADO]**, **[SUGESTÃO]**, **[PENDENTE]** e **[DERIVADO]**. Não trate uma sugestão tecnológica ou operacional como decisão aprovada.
2. **Não invente** ingredientes, marcas, receitas, pesos, rendimento das formas, preços, custos, usuários, clientes ou dados reais. Dados sintéticos podem existir exclusivamente em testes, claramente identificados.
3. O sistema é destinado à Esther e deve ser simples e responsivo, com atenção especial às compras pelo celular, estoque, produção, vendas e relatórios financeiros.
4. A experiência solicitada é de acesso por **PIN**, mas não implemente uma verificação insegura apenas no frontend. Proponha uma solução segura de autenticação/autorização no backend antes de executá-la.
5. Não confunda **gasto na compra de ingredientes** com **custo dos ingredientes consumidos na produção** ou com **custo das unidades vendidas**.
6. Não implemente automaticamente decisões abertas, especialmente: instante de atualização do estoque durante compras, FEFO, método de custo, estoque de produtos prontos, lógica de lucro e stack tecnológica.
7. Trabalhe em fases curtas, com testes, migrações versionadas quando cabíveis e relatório de alterações ao final de cada fase.

## Sua tarefa AGORA: executar somente a Fase 0

1. Inspecione o conteúdo atual do repositório e informe se ele está vazio ou já contém arquivos.
2. Leia `ESPECIFICACAO.md` e identifique dependências entre requisitos, lacunas e riscos para estoque/financeiro/segurança.
3. Crie `docs/PLANO_IMPLEMENTACAO.md`, decompondo as fases da especificação em tarefas objetivas e verificáveis, com critérios de conclusão e ordem de implementação.
4. Crie `docs/DECISOES.md` com uma seção para decisões já confirmadas e outra para propostas **ainda não aprovadas**. Não registre aprovações fictícias.
5. Crie `docs/PENDENCIAS.md`, ordenando as perguntas realmente bloqueantes por impacto e indicando qual fase cada uma afeta.
6. Apresente uma proposta coerente de stack e arquitetura (pode avaliar React, TypeScript, Tailwind, PostgreSQL, Supabase e Vercel, mencionados anteriormente como sugestões) e explique os trade-offs de implementação do PIN e das operações transacionais de estoque.
7. Liste as **decisões mínimas** que preciso aprovar antes da Fase 1. Agrupe perguntas para não criar idas e vindas desnecessárias.

**Limite desta execução:** não instale dependências, não crie banco de produção, não configure serviços externos e não implemente módulos ainda. Entregue os documentos da Fase 0 e um resumo do que foi identificado. Pare e aguarde minha aprovação das decisões bloqueantes para iniciar a Fase 1.

Quando uma fase for aprovada futuramente, execute **apenas aquela fase**, rode os testes disponíveis e conclua com: requisitos cobertos, arquivos alterados, comandos executados, resultados dos testes, riscos/pontos pendentes e sugestão da próxima fase. Preserve as decisões tomadas em `docs/DECISOES.md`.
