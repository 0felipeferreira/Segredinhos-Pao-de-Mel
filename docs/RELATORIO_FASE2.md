# Relatório — Fase 2: cadastros básicos

Atualização posterior: a navegação da Fase 2 foi separada em páginas por autorização específica, preservando as regras desta entrega. Consulte [RELATORIO_NAVEGACAO_FASE2.md](RELATORIO_NAVEGACAO_FASE2.md) para o layout vigente, testes e roteiro de navegação. O restante deste documento registra a implementação original dos cadastros.

Data: 16/11/2026. Estado: implementação concluída e verificações automatizadas aprovadas; aceite manual pelo proprietário pendente. Fase 3 não iniciada. Autorização: mensagem do solicitante nesta sessão, registrada em DECISOES.md, J-05 a J-11.

## Entrega e limites

- Ingredientes com cadastro próprio por nome/marca, unidade-base obrigatória g/ml/un e estado ativo.
- Apresentações comerciais múltiplas, descrição/conteúdo obrigatórios e conversão explícita kg→g e L→ml. Não há preço nesta fase nem conversão entre massa e volume.
- Mercados com nome obrigatório, filial opcional e unicidade nome/filial; formas com código único, descrição opcional e rendimento inteiro positivo.
- Consultas, criação, edição, inativação e reativação nas telas e APIs. Inativos ficam visíveis e reservam sua identificação. Duplicatas ignoram caixa e espaços excedentes. Não existe exclusão pela API; o runtime não recebe permissão DELETE/TRUNCATE/DDL nos catálogos.
- Sabores fechados em Chocolate e Doce de Leite, sem CRUD. Nenhum ingrediente, marca, apresentação, mercado ou rendimento fictício foi cadastrado na base operacional.
- Interface em pt-BR, simples e responsiva, com campos rotulados, mensagens de erro/sucesso, preservação do formulário após falha e botões bloqueados durante gravação.

RF-01/RF-08 atendidos no alcance dos cadastros; preparações de RF-07/RF-18. Não há receita configurada nem estoque operacional: CA-01 será concluído com a consulta de estoque na Fase 3. Compras, lotes, produção, vendas, financeiro e seus critérios não foram implementados.

## Banco, contratos e preservação

V2__basic_catalogs.sql cria ingredients, ingredient_packages, markets e molds, com UUIDs, restrições, índices únicos e FK sem exclusão em cascata. Não insere dados e não altera a migração V1 nem as tabelas de acesso. Conteúdo usa NUMERIC(18,6) e validação de até 12 dígitos inteiros/6 decimais; rendimento INTEGER de 1 a 2.147.483.647. Conteúdo e conversão são strings decimais no JSON para não perder precisão no navegador.

Unidade-base não pode ser trocada. Conteúdo/unidade de apresentação também não: um tamanho novo exige outra apresentação. Demais campos podem ser editados, com identidades únicas preservadas. Futuras transações deverão guardar os dados históricos usados em cada lançamento; não há transações de negócio para migrar nesta fase.

API: GET/POST /api/catalogs/ingredients, /api/catalogs/markets, /api/catalogs/molds; PUT nas mesmas rotas com /{id}. GET/POST /api/catalogs/ingredients/{ingredientId}/packages e PUT com /{id}. GET /api/catalogs/flavors. Todas exigem sessão; POST/PUT exigem CSRF. Respostas 200/201, 400, 401, 403, 404 e 409 conforme contrato documentado no README. Consultas JDBC são parametrizadas; bloqueios e transações preservam consistência na edição de medidas.

Nenhum arquivo Java do módulo access, configuração de segurança, PIN, credencial privada ou V1 foi alterado. O script access.ps1 apenas aponta para o JAR 0.2.0-SNAPSHOT. Inicialização/reset não foram executados. ESPECIFICACAO.md e PROMPT_INICIAL_CODEX.md permanecem intactos. Nenhum deploy, instalação global, commit ou push.

## Verificações executadas

| Verificação | Resultado |
|---|---|
| ./scripts/maven.ps1 -o verify | BUILD SUCCESS; 10 testes, zero falhas/erros/ignorados; JAR executável 0.2.0-SNAPSHOT gerado. |
| ./scripts/npm.ps1 test | 6 testes aprovados, em 2 arquivos. |
| ./scripts/npm.ps1 run lint | Passou sem warnings. |
| ./scripts/npm.ps1 run build | TypeScript e build Vite aprovados. |
| Flyway em PostgreSQL 18.6 descartável | V1 e V2 aplicadas com sucesso, esquema v2. |
| Persistência | Criação/consulta/edição/inativação e apresentação vinculada verificadas por HTTP e SQL; outro cliente autenticado lê o registro persistido. |
| Validações | Duplicatas ingrediente/marca, nome/filial, código; filial ausente/vazia; rendimento zero/negativo/fracionário/fora do limite; conteúdo positivo; unidade incompatível e imutabilidade de medidas. Conversões kg/g, L/ml e un verificadas. |
| Proteção | Rotas de catálogo recusam acesso anônimo; gravação sem CSRF retorna 403; runtime sem DELETE/TRUNCATE; oito testes de acesso da Fase 1 continuam aprovados. |
| Frontend | Edição com conflito preserva valores; envio de CSRF; opções de unidades compatíveis e conteúdo decimal como texto; sessão recusada retorna ao acesso. |

Todos os dados sintéticos ficaram na base PostgreSQL descartável dos testes ou nos mocks de frontend, sem uso na base operacional. Não foi feita gravação operacional nem utilizado o PIN real. A persistência está comprovada no ambiente de integração; aceite em navegador com o PIN existente e dispositivos físicos depende do proprietário. V2 será aplicada ao banco local na inicialização do novo JAR, não pelo simples build.

Ocorrências resolvidas: a conta restrita falhou no acesso a JAR do cache; Maven foi executado com permissão fora dessa conta, offline e usando banco descartável. A instância antiga mantinha o JAR 0.1 aberto, impedindo renomeação no primeiro empacotamento; a versão da entrega passou a 0.2, preservando a instância existente. A simulação frontend da Fase 1 foi atualizada para responder à nova consulta de catálogo. O lint apontou atualização de estado no effect; o reset passou às ações de navegação. Uma tentativa auxiliar de usar Python não estava disponível e foi substituída pelas ferramentas de edição; nenhum arquivo foi gerado por essa tentativa. Permanece apenas o aviso já conhecido do Mockito/Java 23, sem falhas.

## Arquivos da entrega

- Backend: pom.xml (versão 0.2), catalog/CatalogController.java, CatalogService.java, CatalogErrors.java; V2__basic_catalogs.sql; AccessIntegrationTest.java com regressão e cenários de catálogos.
- Frontend: Catalogs.tsx, Catalogs.test.tsx; integração em App.tsx, suporte a PUT em api.ts, estilos e ajuste do mock em App.test.tsx. Sem novas dependências.
- Operação: scripts/access.ps1 atualiza somente o caminho da versão do JAR.
- Documentação: README, DECISOES, PENDENCIAS, PLANO_IMPLEMENTACAO, SEGURANCA e este relatório. Relatórios anteriores preservados como histórico.

## Como testar pelo navegador

1. Se o backend antigo estiver na porta 8080, encerre-o com Ctrl+C no terminal dele. Não apague .local/ nem reinicialize o PIN.
2. Na raiz, mantenha o banco ativo (`./scripts/postgres.ps1 start`, se necessário). Inicie `java -jar backend/target/segredinhos-backend-0.2.0-SNAPSHOT.jar --spring.profiles.active=local`. O Flyway aplicará V2 sem recriar o acesso.
3. Em outro terminal, execute `./scripts/npm.ps1 run dev`, se o frontend ainda não estiver ativo. Abra http://127.0.0.1:5173 e entre privadamente com seu PIN existente.
4. Em Ingredientes, clique em Novo cadastro. Informe somente um ingrediente e marca reais, selecione g/ml/un e salve. Atualize a página e confirme que o registro permanece.
5. No ingrediente, clique em Apresentações. Cadastre descrição e conteúdo reais, selecionando uma unidade compatível. Confira a equivalência exibida. Para outro tamanho, crie uma nova apresentação; medidas já salvas não são editáveis.
6. Em Mercados, informe um mercado real e, se houver, a filial. Confira que uma duplicata é recusada, enquanto filiais diferentes são permitidas. Cancele o formulário depois de conferir a mensagem.
7. Em Formas, informe código e rendimento reais. Campo vazio, zero e fração devem impedir salvamento; código repetido deve mostrar conflito. Não use rendimento fictício para preencher a operação.
8. Edite uma descrição, inative e reative um cadastro. Confirme que o registro e suas apresentações continuam visíveis e que não há botão de exclusão.
9. Saia. Em janela privativa sem autenticação, abra http://127.0.0.1:5173/api/catalogs/ingredients: deve retornar 401. Entre novamente e confira os registros persistidos.
10. Reduza a largura da janela para verificar a disposição em tela pequena. Homologação em celular físico e acesso por rede/HTTPS permanecem na Fase 7.

Se ainda não tiver os dados reais, use apenas os estados vazios e adie o cadastro operacional. Próxima etapa é o aceite desta entrega; Fase 3 exige nova autorização e decisões P-03/P-04/P-09/P-13.
