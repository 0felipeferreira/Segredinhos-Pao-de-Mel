# Acesso e operação local — Fase 1

Atualização da Fase 3: `/api/purchases/**` e `/api/stock/**` usam a mesma cadeia de sessão/CSRF, sem alteração de PIN ou política. O JAR administrativo passa a 0.3.0-SNAPSHOT. V3 concede DML restrito às novas tabelas; não concede DELETE e não permite UPDATE/DELETE de movimentos. `UPDATE(id)` em stock_lots atende o requisito do PostgreSQL para bloqueio FOR UPDATE, sem permitir atualização da quantidade/origem. Idempotência não armazena PIN, token CSRF ou cookie: guarda UUID, fingerprint do conteúdo de compra e referência ao resultado. Testes de migração e reinicialização preservam estado de acesso/sessão em banco descartável; nenhum procedimento operacional de initialize/reset foi executado.

Atualização da Fase 2: a política e o código de autenticação permanecem preservados. As novas rotas `/api/catalogs/**` passam pela mesma cadeia Spring Security, sessão e CSRF. V2 concede apenas SELECT/INSERT/UPDATE nos quatro catálogos ao runtime, sem DELETE/TRUNCATE/DDL. A aplicação administrativa usa agora o JAR 0.2.0-SNAPSHOT; a leitura privada e os procedimentos de PIN não mudaram. Conforme a homologação local posterior à Fase 1, o PIN deste ambiente já está configurado e não deve ser inicializado novamente.

Data: 16/11/2026. Uma única pessoa operacional: Esther. Recuperação administrativa local escolhida pelo solicitante após apresentação de alternativas. Não há cadastro público, PIN padrão, PIN de demonstração ou senha de usuário tradicional.

## Política implementada

- PIN numérico de 8 dígitos, com zeros iniciais preservados; rejeitar repetição de um dígito e sequências crescentes/decrescentes simples. Parâmetro técnico adotado no escopo delegado de implementação da segurança.
- Hash Argon2id com salt de 16 bytes, saída de 32 bytes, memória de 19 MiB, 2 iterações e paralelismo 1; o PIN não é salvo em texto puro. Campos da requisição têm representação textual censurada e erros não repetem a credencial.
- Limitação global do acesso único, persistida no PostgreSQL. Cinco falhas em janela de 15 minutos geram bloqueio temporário de 15 minutos. A linha é bloqueada na transação para impedir corrida de requisições; falhas são confirmadas no banco, não desfeitas por uma exceção de credencial.
- Bloqueio global também protege contra origens distribuídas, mas terceiros podem provocar indisponibilidade temporária. Não há bloqueio permanente. Endereços encaminhados não são confiados por padrão; uma eventual proteção adicional no proxy deve ser planejada para o ambiente de hospedagem.
- Sessões administradas por Spring Security/Spring Session JDBC. Cookies HttpOnly, SameSite=Lax, rotação no login, 30 minutos de inatividade e limite absoluto de 12 horas. Secure é padrão; o perfil local flexibiliza apenas o desenvolvimento HTTP em loopback.
- Todas as rotas, exceto CSRF, login e tratamento mínimo de erro, exigem autenticação. Mutações, inclusive login/logout, exigem token CSRF associado à sessão. O frontend busca o token por GET e o envia em header; não lê o cookie de sessão nem guarda credenciais em localStorage/sessionStorage.
- Troca de PIN exige sessão e PIN atual; troca e recuperação incrementam a versão da credencial e revogam as sessões. Versão e prazo absoluto são verificados no servidor a cada requisição autenticada. Requisição já em andamento não é revertida por uma revogação posterior.
- Sem CORS aberto, HTTP Basic, login/senha padrão, JWT em localStorage ou validação de PIN somente no navegador. Cache de respostas autenticadas desabilitado pelos headers do Spring Security.

## Inicialização e recuperação

Com o banco local iniciado e o backend empacotado, o responsável abre um terminal interativo na raiz:

```powershell
./scripts/access.ps1 initialize
```

O PIN é solicitado duas vezes sem eco. Não o digite em argumentos, arquivos, variáveis versionadas ou conversas. Inicialização recusa substituir um PIN existente. Nenhum PIN foi criado pelo desenvolvimento da Fase 1.

Para recuperação aprovada:

```powershell
./scripts/access.ps1 reset
```

O responsável com acesso ao computador e à configuração privada do banco informa o novo PIN sem eco. Todas as sessões são encerradas. Não existe endpoint público de recuperação, código mestre ou reset automático. Quem possui as credenciais administrativas do banco controla esse procedimento; mantenha a pasta local e as credenciais restritas no computador. O nome da pessoa responsável ainda pode ser registrado pelo proprietário antes da operação real.

O comando funciona em modo não web e encerra ao terminar. Exige console real; a execução redirecionada ou por terminal sem console falha, em vez de aceitar PIN em texto exposto. É possível deixar o backend web parado durante a administração.

## Banco e ambientes

O script PostgreSQL local gera senhas aleatórias para administrador local, migrador e papel da aplicação, somente em .local/, ignorada pelo Git. Não imprime essas senhas, não usa credenciais de produção e não configura serviços do Windows. O servidor local exige SCRAM e escuta apenas 127.0.0.1.

O papel de runtime `segredinhos_app` não é proprietário, superusuário ou migrador; recebe apenas DML nas três tabelas de acesso/sessão. A credencial Flyway é separada. A tabela de histórico Flyway não recebe permissões de escrita do runtime. No ambiente de destino, o responsável deve provisionar papéis equivalentes antes das migrações.

Testes criam uma instância PostgreSQL descartável e usam dados sintéticos exclusivamente nessa base. Nunca copiar fixtures para a base operacional. .tools/, .cache/, .local/, target/, dist/ e arquivos .env reais ficam fora do Git.

Antes de disponibilizar para celular/tablet remotamente: aprovar infraestrutura, HTTPS, domínio/origem, proxy confiável, restrição de rede do banco, backup/restauração, gestão de segredos e responsável pela recuperação. A Fase 1 não publica a aplicação e não comprova segurança de uma infraestrutura de produção ainda inexistente.

## Contrato REST mínimo

| Método e rota | Proteção | Resultado |
|---|---|---|
| GET /api/auth/csrf | Público; token associado à sessão anônima | token e nome do header para a próxima mutação. |
| POST /api/auth/login | CSRF, validação e limite persistido | Sessão autenticada ou 400/401/429/503, sem ecoar PIN. |
| GET /api/auth/session | Sessão válida | Nome de Esther; 401 sem acesso. |
| POST /api/auth/logout | CSRF; revoga sessão presente | 204. |
| POST /api/auth/change-pin | Sessão, CSRF e PIN atual | 204 e revogação de todas as sessões. |
| GET /api/foundation | Sessão válida | Identificação da fundação, pt-BR, BRL e America/Araguaina; nenhum dado de negócio. |

Referências: [Spring Security — sessão](https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html), [CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html), [Spring Session JDBC](https://docs.spring.io/spring-session/reference/configuration/jdbc.html) e [OWASP — hash de credenciais](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html).
