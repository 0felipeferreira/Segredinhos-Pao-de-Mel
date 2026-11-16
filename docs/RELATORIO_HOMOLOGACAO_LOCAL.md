# Homologação local da infraestrutura

Data: 16/11/2026. Escopo: verificar a infraestrutura da Fase 1 e orientar teste manual. Fase 2 não iniciada.

Fontes lidas: [README.md](../README.md) e [RELATORIO_FASE1.md](RELATORIO_FASE1.md). Nenhum módulo, dependência ou configuração da aplicação foi alterado nesta homologação.

## Resultado objetivo

| Item | Resultado observado |
|---|---|
| PostgreSQL | **Funcionando**, versão 18.6; banco existente acessível em 127.0.0.1:55432. Consultas de inspeção em transações somente leitura. Papel runtime sem superusuário, criação de banco ou criação de papéis. |
| Backend existente | **Funcionando** em 127.0.0.1:8080. Requisição anônima de sessão retorna 401, conforme esperado. Instância existente preservada. |
| Nova inicialização Spring Boot | **Confirmada**, com o JAR existente, perfil local e porta temporária 8081; inicialização concluída e endpoint CSRF respondeu 200. A instância temporária foi encerrada; 8080 não foi interrompida. |
| Frontend | **Funcionando** em http://127.0.0.1:5173; resposta HTTP 200. A instância existente foi aproveitada. |
| Comunicação React/API | **Confirmada** por /api através do proxy Vite; CSRF responde 200 e rotas protegidas respondem 401 sem sessão. Cookie observado com HttpOnly e SameSite=Lax. |
| Flyway | **V1 — access foundation aplicada com sucesso**. Nova inicialização validou 1 migração, esquema na versão 1 e nenhuma migração pendente; não houve reaplicação ou limpeza de esquema. |
| Backend — testes existentes | **8 testes aprovados**, zero falhas/erros/ignorados; `./scripts/maven.ps1 -o test`, BUILD SUCCESS. PostgreSQL descartável separado do banco existente. |
| Frontend — testes existentes | **3 testes aprovados**, 1 arquivo; `./scripts/npm.ps1 test`. |
| Tela de autenticação | **Renderização confirmada em Chrome headless**, 1365×900; título “Bem-vinda, Esther”, campo de PIN mascarado e botão Entrar presentes. Captura inspecionada visualmente. Nenhuma credencial preenchida. |
| PIN e credenciais existentes | **PIN já configurado**. Hash e versão de credencial comparados privadamente antes/depois e preservados; valores não exibidos. Arquivos privados de configuração e senha do banco também preservados. |

A verificação de login com o PIN real não foi executada pelo agente. O caminho autenticado foi coberto com dados sintéticos exclusivamente na base descartável de testes; a entrada real permanece para o proprietário testar privadamente.

## Ocorrências e observações

1. A tentativa de iniciar outro Vite encontrou a porta 5173 ocupada. A aplicação existente estava acessível e foi preservada; não houve troca de porta ou encerramento do processo existente.
2. A conta restrita não conseguiu inspecionar/iniciar corretamente o PostgreSQL existente e não conseguiu iniciar o PostgreSQL descartável dos testes, com erro de token restrito do Windows. A inspeção com a conta proprietária confirmou o banco já ativo. A suíte backend foi repetida com essa conta, offline, e passou. Nenhuma alteração de permissões globais ou credenciais foi necessária.
3. `Get-NetTCPConnection` não está disponível funcionalmente neste Windows: retornou “Namespace inválido”. A confirmação foi feita pelo pg_ctl, JDBC, respostas HTTP e navegador, sem depender desse comando.
4. O Edge headless não produziu DOM utilizável nessa tentativa. A renderização foi verificada com sucesso no Chrome instalado, usando perfil separado dentro de .cache/.
5. **Fuso:** a aplicação define `app.business-zone=America/Araguaina`; o banco possui `TimeZone=America/Araguaina` configurado por padrão. A sessão JDBC de inspeção apresentou `America/Sao_Paulo`. Esse detalhe de sessão foi registrado sem modificar a configuração. Antes de implementar consultas/agregações temporais das próximas fases, conferir que elas usam explicitamente a convenção operacional aprovada, sem depender desse padrão de sessão.
6. Permanece o aviso de instrumentação dinâmica do Mockito no Java 23, já documentado na Fase 1; não provocou falha de teste.

Essas ocorrências não impediram a comunicação local, a inicialização do backend, a validação Flyway ou os testes finais. A homologação observada cobre infraestrutura e tela de entrada; o aceite manual do acesso real depende do proprietário.

## Preservação e evidências

- Nenhuma execução de `scripts/access.ps1`, modo `--access-admin`, redefinição, criação de PIN operacional, limpeza de banco, exclusão de dados existentes ou alteração de credenciais.
- O script de início do banco foi chamado somente após verificar a presença dos arquivos de banco/configuração existentes; nenhum ramo de provisionamento ou criação de credenciais foi necessário/executado.
- Testes backend usam instância PostgreSQL própria e descartável. Seus cenários de criação/troca/recuperação não operam na base local existente.
- Inspeção do estado de credencial feita por comparação privada, sem imprimir PIN, hash de PIN ou senhas. Configuração privada e arquivos de especificação foram comparados por SHA-256 e preservados.
- Apenas este relatório foi acrescentado aos documentos. Artefatos temporários de diagnóstico ficaram em .cache/homologacao/, ignorada pelo Git: código de inspeção somente leitura, referências privadas de integridade, logs de inicialização, DOM e captura de tela. Não compartilhar a pasta completa, pois contém evidências privadas de integridade.
- [Captura da tela sem credenciais](../.cache/homologacao/login-desktop.png); [log de inicialização temporária](../.cache/homologacao/backend-start.log). Relatório JUnit: backend/target/surefire-reports/br.com.segredinhos.AccessIntegrationTest.txt.

## Como acessar e testar manualmente

As instâncias existentes foram mantidas ativas: frontend 5173, backend 8080 e PostgreSQL 55432. Somente o backend temporário de verificação, 8081, foi encerrado.

1. No navegador deste computador, abra **http://127.0.0.1:5173**. Use 127.0.0.1 consistentemente para compartilhar a mesma sessão entre as páginas.
2. Em uma janela privativa, confirme que a tela pede o PIN. Antes de entrar, abrir http://127.0.0.1:5173/api/foundation deve retornar 401 e não deve revelar informações da área protegida.
3. Digite **privadamente o PIN que você já configurou**, sem compartilhá-lo em chat, captura de tela ou terminal de comandos. Clique em Entrar. A área deve mostrar “Olá, Esther”.
4. Atualize a página: a sessão deve continuar válida. No mesmo navegador/janela, abrir /api/foundation deve responder 200 e apresentar as convenções da aplicação, incluindo pt-BR, BRL e America/Araguaina.
5. Clique em Sair e confirme o retorno à tela de entrada. Abrir /api/foundation novamente deve retornar 401.
6. Para verificar adaptação visual, redimensione a janela ou use a emulação de dispositivo do navegador. Essa emulação não equivale à homologação em celular físico. Não altere o PIN nem execute recuperação para realizar essa rodada.

Se os processos forem encerrados posteriormente, inicie o banco com `./scripts/postgres.ps1 start`; abra dois terminais na raiz e execute o backend e o frontend conforme o README:

```powershell
java -jar backend/target/segredinhos-backend-0.1.0-SNAPSHOT.jar --spring.profiles.active=local
```

```powershell
./scripts/npm.ps1 run dev
```

Se houver aviso de porta ocupada, verifique a instância existente antes de tentar iniciar outra. Os serviços escutam em loopback; esta homologação não disponibiliza o sistema para outro aparelho na rede.

## Configuração privada do PIN inicial

**Neste ambiente o PIN já está configurado. Não execute a inicialização novamente e não use reset para homologar.** Utilize o PIN que definiu.

Apenas como referência para uma base futura ainda sem PIN: o próprio responsável deve abrir um terminal interativo privado na raiz, com o banco ativo e o JAR disponível, e executar `./scripts/access.ps1 initialize`. O programa solicita 8 dígitos duas vezes sem eco, preserva zeros iniciais e recusa sequências simples. Não passar o valor por argumento, arquivo, variável versionada ou mensagem. O agente não executou esse procedimento nesta rodada. Se o acesso já tiver sido inicializado, o comando recusa sobrescrevê-lo.

Próxima etapa: realizar o teste manual com o PIN existente e avaliar esta homologação. **A Fase 2 continua aguardando autorização explícita.**
