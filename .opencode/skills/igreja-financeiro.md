---
name: Igreja Financeiro — regras do projeto
description: Regras de trabalho, validação, documentação e cuidados específicos do sistema financeiro da igreja (Spring Boot 4 + Angular 22 + MySQL). Usar ao alterar, testar ou entregar qualquer mudança neste projeto.
---

# Sistema financeiro da igreja — regras do projeto

## Stack e ambiente de desenvolvimento

- **Backend**: Spring Boot 4 / Java 21, arquitetura hexagonal, em `igreja-backend/` (porta **8080**).
  - Rodar em dev: `cd igreja-backend && mvn spring-boot:run -q` (log em `/tmp/opencode/backend-8080.log`).
- **Frontend**: Angular 22, em `igreja-frontend/` (porta **4200**).
  - Rodar em dev: `ng serve` (log em `/tmp/opencode/frontend-4200.log`).
  - O usuário costuma deixar os dois serviços rodando o dia todo: não derrubar sem necessidade; após mudança no backend, reiniciar o processo da 8080 para carregar a nova versão.
- **Banco**: MySQL 8 no container `igreja-mysql` (porta **3307**; banco `igreja_db`, usuário da app `igreja`). Testes usam H2 em memória.

## Validação antes de entregar

- Backend: `cd igreja-backend && mvn test` — suíte JUnit 5 / Spring Boot Test com H2 em memória. Ver os totais em `target/surefire-reports/`.
- Frontend: validar o build com `npx ng build --output-path /tmp/opencode/<pasta>` (e apagar a pasta depois).
- **Nunca** rebuildar/copiar `dist/`, `igreja-backend/src/main/resources/static/` nem atualizar `deploy/` sem pedido explícito do usuário — são artefatos de deploy e ficam desatualizados de propósito. Não rodar `ng build` no `dist/` padrão.
- Verificar API em dev com `curl` (rotas `/api/**` sem sessão retornam 401 — esperado).

## Documentação (`docs/`)

- **Regra do usuário**: a cada atualização de sistema solicitada, atualizar a documentação em `docs/` no **mesmo entregável** (contratos de API em `api-contratos.md`, regras em `dominio-regras.md`, telas/arquitetura em `context.md`, backlog em `tasks.md`, contagens de testes em `constitution.md`/`operacao-deploy.md`/`rebuild-from-zero.md`, etc.), mantendo consistência com o código.
- Em tarefas que não são atualização de sistema (ex.: organização do repositório), **não** mexer em `docs/`.
- `docs/` está no `.gitignore` da raiz (contém credenciais/detalhes internos); os arquivos continuam existindo localmente e devem ser mantidos atualizados.

## Segurança e dados sensíveis

- O repositório GitHub é **público**: `.gitignore` da raiz ignora READMEs, `docs/`, `deploy/`, dumps `.sql`, CSVs, backups, `uploads/`/comprovantes, `.env*` e arquivos de IDE/build. Nunca forçar commit desses arquivos.
- Senhas reais dos usuários de dev (`pastor@igreja.local`, `tesoureiro@igreja.local`) são desconhecidas: **não sobrescrever** e **não tentar login com `igreja123` no dev** (5 tentativas erradas bloqueiam a conta por 30 minutos). Testes de login usam H2.
- `igreja-backend/src/main/resources/application.properties`, `docker-compose.yml` e scripts da raiz são versionáveis; contêm apenas credenciais padrão de primeira instalação (`igreja123`/`root123`), que devem ser trocadas em produção.

## Padrões de código

- Backend segue hexagonal: `domain/model`, `domain/service`, `domain/port/{in,out}`, `adapter/in/web` (controllers + DTOs record `*Response`/`*Request`), `adapter/out` (JPA adapters), `infrastructure/config` (beans em `UseCaseConfig`).
- Erros de negócio: `NegocioException` (400), `NaoEncontradoException` (404), `ContaBloqueadaException` (429), tratados em `GlobalExceptionHandler`.
- Listagens paginadas usam `Pagina<T>` e DTOs no formato `{ conteudo, pagina, tamanho, totalElementos, totalPaginas }`; `pagina` é base 0 e página além do fim volta à última válida. A paginação atual é feita em memória nos services.
- Frontend Angular usa standalone components, signals, Reactive Forms e services em `src/app/core/`.

## Regras de domínio que não podem quebrar

- Login apenas para membros com cargo **PASTOR** ou **TESOUREIRO**, via e-mail; sessão por cookie (`JSESSIONID`), senha BCrypt, senha inicial `igreja123` com troca obrigatória; redefinição pelo outro responsável (sem SMTP).
- Força bruta: **5 tentativas erradas → bloqueio de 30 minutos**, HTTP 429, persistido no banco (`usuarios_acesso.tentativas_invalidas` e `bloqueado_ate`).
- Fechamento do mês bloqueia criar/editar/excluir lançamentos financeiros naquele mês (dízimos, ofertas, despesas, recibos, movimentações de reserva e comprovantes). Só Pastor/Tesoureiro fecha.
- Auditoria de toda alteração em dízimos, ofertas e despesas, com tela `/historico` paginada em **15 registros por página** (`GET /api/historico/paginado`); `GET /api/historico` continua existindo.
- Dados de membro opcionais/não editáveis: data de casamento, CPF, e-mail, telefone (`disabled` no front; preservados no `MembroService.atualizar`).
- Importação CSV: layout `nome,valor,formaPagamento,data,tipoRegistro,tipoOferta`.
- PDF de dízimos: uma linha por dízimo (nunca somado), ordinal por extenso (`(Primeiro Dízimo)`, `(Segundo Dízimo)`… `(11º Dízimo)`) quando o membro tem mais de um, valor só na coluna da modalidade.
- Recibo de pagamento em PDF fiel ao modelo em papel, com logo Assembleia de Deus.
- Rótulo "Oferta destinada SEDE" para o código `ALCADA`; categorias de despesa incluem `AJUDA_DE_CUSTO` e `ALIMENTACAO`.
- Consulta Histórico Membro: resultados financeiros somente em PDF; filtro de datas com máximo de 30 dias.
- CORS do backend (`WebConfig`) aceita apenas `http://localhost:4200` e `http://localhost:4002`; o interceptor Angular envia `withCredentials` somente para a própria API.

## Cuidados com comandos

- Não usar `pkill -f` para derrubar serviços (pode matar o próprio shell); identificar o PID via `ss -ltnp` / `ps` e encerrar só o processo certo.
- Não modificar/remover arquivos do usuário sem necessidade; se um arquivo estiver com dono `root` no workspace, ajustar com cautela (o repositório já teve problemas de permissão em `.git`).
