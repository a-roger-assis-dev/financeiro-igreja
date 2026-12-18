# Igreja — Controle Financeiro

Aplicação para controle financeiro de uma igreja: cadastro de **membros**,
lançamento de **dízimos**, **ofertas** e **despesas**.

- **Backend:** Spring Boot 4.0.2 · Java 21 · Maven · MySQL 8 · **Arquitetura Hexagonal**
- **Frontend:** Angular 22 · TypeScript (standalone components, Reactive Forms)
- **Autenticação por sessão:** acesso restrito a membros com cargo **Pastor** ou **Tesoureiro**

## Documentação de contexto

A documentação para manutenção, evolução e reconstrução do sistema está em [`docs/`](docs/):

- [`docs/context.md`](docs/context.md): contexto de produto, stack, módulos, regras e mapa do código.
- [`docs/constitution.md`](docs/constitution.md): princípios técnicos e regras que devem guiar mudanças.
- [`docs/tasks.md`](docs/tasks.md): backlog e tarefas recomendadas.
- [`docs/rebuild-from-zero.md`](docs/rebuild-from-zero.md): roteiro para recriar o sistema do zero.

## Estrutura

```
.
├── docker-compose.yml          # MySQL 8 (porta 3307 -> 3306 no container)
├── igreja-backend/             # API REST Spring Boot (hexagonal)
└── igreja-frontend/            # SPA Angular
```

> A porta **3307** foi escolhida porque a 3306 já estava ocupada nesta máquina.
> Se preferir 3306, altere o `docker-compose.yml` e a `DB_URL` em
> `igreja-backend/src/main/resources/application.properties`.

## Arquitetura hexagonal (backend)

```
com.igreja.financeiro
├── domain/
│   ├── model/        Membro, Dizimo, Oferta, Despesa, ResumoFinanceiro,
│   │                 FormaPagamento (PIX, DINHEIRO), TipoOferta, CategoriaDespesa
│   ├── port/in/      MembroUseCase, DizimoUseCase, OfertaUseCase,
│   │                 DespesaUseCase, ResumoFinanceiroUseCase
│   ├── port/out/     Membro/Dizimo/Oferta/DespesaRepositoryPort
│   ├── service/      regras de negócio (valida CPF, duplicidade, membro existe etc.)
│   └── exception/    NegocioException, NaoEncontradoException
├── adapter/
│   ├── in/web/       Controllers REST + DTOs + GlobalExceptionHandler
│   └── out/persistence/  Controllers JPA (entidades, Spring Data, adapters)
└── infrastructure/config/  UseCaseConfig (composition root) e CORS
```

O domínio não conhece Spring/JPA: os *services* só falam com as portas (`port/in`
e `port/out`). Controllers e persistência são adaptadores substituíveis.

## Como executar

### 1. Banco de dados

```bash
docker compose up -d        # MySQL em localhost:3307
# banco: igreja_db | usuário: igreja | senha: igreja123
```

### 2. Backend (porta 8080)

```bash
cd igreja-backend
mvn spring-boot:run
# ou: mvn package -DskipTests && java -jar target/igreja-financeiro-1.0.0.jar
```

### 3. Frontend (porta 4200)

```bash
cd igreja-frontend
npm install   # só na primeira vez
npm start     # ng serve -> http://localhost:4200
```

As tabelas (`membros`, `dizimos`, `ofertas`, `despesas`) são criadas pelo
Hibernate (`ddl-auto=update`).

## Páginas (frontend)

| Rota          | Página                                           |
|---------------|--------------------------------------------------|
| `/dashboard`  | Saldo, entradas vs. despesas, dízimos, ofertas por tipo, PIX x dinheiro (com filtro de período) |
| `/membros`    | Cadastro/busca/edição/exclusão de membros (nome, e-mail, CPF, telefone) |
| `/dizimos`    | Lançamento de dízimo por membro (PIX/dinheiro, data, observação) |
| `/ofertas`    | Oferta missionária, Escola Bíblica Dominical, assistência social e alçada (anônima ou de membro) |
| `/despesas`   | Despesas por categoria (energia, água, aluguel etc.) via PIX/dinheiro |

Tudo em **pt-BR / R$**, com CRUD completo (criar, editar, excluir, filtrar).

## API REST (`/api`)

| Método | Rota | Descrição |
|---|---|---|
| POST/PUT/GET/DELETE | `/api/membros` (`?busca=`) | CRUD de membros |
| idem | `/api/dizimos` (`?inicio=&fim=&membroId=`) | CRUD de dízimos |
| idem | `/api/ofertas` (`?inicio=&fim=&membroId=&tipo=`) | CRUD de ofertas |
| idem | `/api/despesas` (`?inicio=&fim=&categoria=`) | CRUD de despesas |
| GET | `/api/resumo?inicio=&fim=` | Totais, saldo, ofertas por tipo, entradas PIX/dinheiro, nº de membros |

Regras aplicadas: CPF com dígitos verificadores válidos e único, e-mail único,
valor > 0, dízimo sempre vinculado a membro existente, ofertas/despesas apenas
em **PIX** ou **DINHEIRO**. Erros retornam JSON com `status`, `erro`/`mensagens`.

Exemplo:

```bash
curl -X POST http://localhost:8080/api/membros -H 'Content-Type: application/json' \
  -d '{"nome":"Maria Oliveira","email":"maria@email.com","cpf":"529.982.247-25","telefone":"(11) 98765-4321","dataNascimento":"1990-05-20"}'

curl -X POST http://localhost:8080/api/ofertas -H 'Content-Type: application/json' \
  -d '{"membroId":1,"tipo":"MISSIONARIA","valor":50.00,"formaPagamento":"PIX","data":"2026-12-06"}'
```

## Em outra máquina (Docker — banco zerado)

O frontend Angular compilado já está dentro do jar
(`igreja-backend/src/main/resources/static`), então **um único container**
roda frontend + backend (porta 8080). Na outra máquina, tendo só o Docker:

```bash
# opção 1 (recomendada): app + MySQL zerado, com um comando
docker compose up --build -d      # ou: ./iniciar.sh
# aplicação em http://localhost:8080

# opção 2: só a imagem da aplicação, contra um MySQL seu já existente
docker build -t igreja-financeiro .
docker run -d -p 8080:8080 \
  -e DB_URL="jdbc:mysql://HOST_DO_MYSQL:3306/igreja_db" \
  -e DB_USERNAME=igreja -e DB_PASSWORD=igreja123 \
  igreja-financeiro
```

O `Dockerfile` (raiz do projeto) usa **Java 21** no build (Maven) e no runtime
(`eclipse-temurin:21-jre-alpine`). Sem dump: o MySQL criado pelo compose começa
**vazio** e o Hibernate cria as tabelas na primeira subida. Parar tudo:
`./parar.sh` (os dados ficam no volume; `docker compose down -v` zera o banco).

## Testes

```bash
cd igreja-backend && mvn test   # testes de domínio + integração (H2, fluxo completo)
cd igreja-frontend && npm run build
```

## Próximos passos sugeridos

Fortalecimento de segurança/autorização (ex.: Spring Security completo/JWT se necessário), relatórios Excel, gráfico mensal,
controle de caixa por forma de pagamento (PIX x dinheiro em cofre/conta) e
perfis de usuário (tesoureiro/pastor).
# financeiro-igreja
