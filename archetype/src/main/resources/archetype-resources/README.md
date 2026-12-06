#set( $symbol_pound = '#' )
# ${artifactId}

A Spring Boot starting point for new projects: **Onion Architecture blended with
Domain-Driven Design**, where each domain's business rules are explicitly split into
two services instead of one. `UserDomainService` holds invariants that would still
hold true no matter the delivery mechanism (e.g. "a username can't be registered
twice"); `UserApplicationService` holds everything else — process orchestration and
DTO conversion. Java counterpart to a NestJS onion-ddd template; see
`specs/future/spec_initial.md` for the design rationale.

Good fit for projects where the business rules themselves have real complexity and
the team wants an explicit place ("is this a Domain Service rule or an Application
Service rule?") to put that complexity, rather than letting it accumulate inside one
flat `@Service`.

${symbol_pound}${symbol_pound} Design Principles

- **Domain Service vs. Application Service, as two distinct layers.** This is the one
  thing this template does differently from every other template in this family:
  `java-clean-arch-template` has only a flat use-case layer, and
  `java-hex-arch-template`/`java-modular-monolith-template` have only a single
  `@Service` per domain. The test for which layer a rule belongs in: would it still
  hold if the delivery mechanism changed from REST to a CLI or scheduled job? Yes →
  `domain/service/UserDomainService.java`. No → `application/service/UserApplicationService.java`.
- **Repository interface + Spring type-based injection.** `domain/repository/UserRepository.java`
  defines the contract; `infrastructure/repository/UserRepositoryImpl.java` implements
  it and is injected into both services by type — no manual DI token, unlike the
  NestJS template's `@Inject('IUserRepositoryPort')`.
- **Four-way model separation.** Entity (`domain/model/entity/User.java`, a plain
  POJO), Value Object (`domain/model/vo/UserValueObject.java`, a whitelist
  constructor), Request Model, and Response Model are four distinct classes, converted
  between by a single hand-written `UserMapper`.
- **Domain entity vs. JPA entity.** `domain/model/entity/User.java` carries no
  persistence annotations; `infrastructure/repository/UserJpaEntity.java` does. A
  dedicated `UserEntityMapper` converts between them, so JPA never leaks into the
  domain layer — an explicit fix over the NestJS reference template, where the TypeORM
  decorators sit directly on the domain entity.

${symbol_pound}${symbol_pound} Project Structure

```
${package}/
├── OnionDddApplication.java
├── application/service/UserApplicationService.java   orchestration + DTO conversion only
├── domain/
│   ├── repository/UserRepository.java                 interface
│   ├── model/{entity,vo,request,response}/             Entity / VO / Request / Response
│   └── service/UserDomainService.java                  business invariants
├── infrastructure/
│   ├── repository/{UserJpaEntity,UserJpaRepository,UserEntityMapper,UserRepositoryImpl}.java
│   └── config/datasource/{DataSourceFactory,H2DataSourceConfig,PostgresDataSourceConfig,MysqlDataSourceConfig}.java
├── interfaces/user/{UserController,UserModuleConfig}.java
├── config/AppConfig.java
└── shared/                                              intentionally empty, see package-info
```

See [`docs/architecture.md`](docs/architecture.md) for the full package map and
design-pattern rationale, and [`docs/domain.md`](docs/domain.md) for the User domain
model.

${symbol_pound}${symbol_pound} Creating a New Project From This Template

Two ways to do this: a shell script, or a standard Maven archetype.

**Shell script** (more thorough renaming: PascalCase class name, DB name in
Docker Compose too):

```bash
scripts/new-project.sh <target-dir> <new-package> <new-artifact-id>

# example
scripts/new-project.sh ../billing-service com.acme.billing billing-service
```

Pass `--dry-run` to preview the changes first. The generated project drops
`specs/`, `scripts/`, and `archetype/` (template-authoring-only) but keeps
`.github/` (CI, CodeQL, Dependabot) and `docs/`.

**Maven archetype** (standard `mvn archetype:generate` workflow; install it
locally once, then generate):

```bash
cd archetype && mvn install && cd ..

mvn archetype:generate \
  -DarchetypeGroupId=com.davidskyspace \
  -DarchetypeArtifactId=java-onion-arch-ddd-archetype \
  -DarchetypeVersion=0.0.1-SNAPSHOT \
  -DgroupId=com.acme.billing \
  -DartifactId=billing-service \
  -Dversion=0.0.1-SNAPSHOT \
  -Dpackage=com.acme.billing \
  -DinteractiveMode=false
```

${symbol_pound}${symbol_pound} Documentation

See [`docs/`](docs/) for the architecture deep-dive, domain model, and operational
runbook as the project grows.

${symbol_pound}${symbol_pound} Requirements

- Java 21
- Maven 3.9+
- Docker (only needed for the MySQL/PostgreSQL profiles and their
  Testcontainers-based integration tests)

${symbol_pound}${symbol_pound} Running the App

Default profile is `h2` (in-memory, zero setup):

```bash
mvn spring-boot:run
```

Other profiles:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

For `mysql`/`postgres`, provide connection details via env vars (`DB_HOST`,
`DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`) or just use the matching
Docker Compose file below, which wires a local database for you.

Once running (default port `3000`, override with `SERVER_PORT`):

- API base: http://localhost:3000/api
- H2 console (h2 profile only): http://localhost:3000/h2-console

${symbol_pound}${symbol_pound} Running with Docker Compose

```bash
docker compose -f docker-compose.h2.yml up           # app only, embedded H2
docker compose -f docker-compose.mysql.yml up         # app + MySQL
docker compose -f docker-compose.postgresql.yml up    # app + PostgreSQL
```

${symbol_pound}${symbol_pound} API Overview

| Method | Path             | Description                                        |
| ------ | ---------------- | --------------------------------------------------- |
| POST   | /api/users       | Register a user (409 if the username is taken)      |
| GET    | /api/users/{id}  | Get a user (404 if missing)                          |
| GET    | /api/users       | List users                                           |

```bash
curl -X POST localhost:3000/api/users \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice","password":"secret","email":"alice@example.com"}'

curl localhost:3000/api/users/1
curl localhost:3000/api/users
```

${symbol_pound}${symbol_pound} Testing

```bash
mvn test       # unit tests + e2e tests (h2 profile)
mvn verify     # also runs Testcontainers integration tests for mysql/postgres (needs Docker)
```

- `OnionDddApplicationTests`: Spring context smoke test.
- `UserDomainServiceTest`: Mockito unit test against `UserRepository`, no Spring
  context — proves the "username already taken" invariant.
- `UserApplicationServiceTest`: Mockito unit test against both `UserRepository` and
  `UserDomainService`, no Spring context — proves orchestration/DTO mapping, and that
  the invariant is delegated rather than duplicated.
- `UserRepositoryImplTest`: `@DataJpaTest` persistence test for `UserRepositoryImpl`.
- `UserControllerE2ETest`: `@SpringBootTest` end-to-end test over the full
  controller → application service → domain service → repository chain.
- `PostgresDataSourceIntegrationTest` / `MysqlDataSourceIntegrationTest`: spin up real
  PostgreSQL/MySQL containers via Testcontainers and verify the matching
  `XxxDataSourceConfig` actually connects and persists data. Tagged `integration` and
  excluded from `mvn test`; run with `mvn test -Dgroups=integration`.

${symbol_pound}${symbol_pound} License

[MIT](LICENSE) © 2026 Ta-Wei Lin

See [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md), [CONTRIBUTING.md](CONTRIBUTING.md),
and [SECURITY.md](SECURITY.md) for community and security policies.

Contact: [Ta-Wei Lin — LinkedIn](https://www.linkedin.com/in/da-wei-lin-689a35107/)
