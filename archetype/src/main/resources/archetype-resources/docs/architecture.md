#set( $symbol_pound = '#' )
# Architecture

This is a Spring Boot implementation of Onion Architecture plus Domain-Driven Design,
ported from `nestJS-onion-ddd-template`. Its defining trait among the five Java
templates in this family: **it is the only one that explicitly splits "Domain
Service" (pure business invariants) from "Application Service" (process
orchestration + DTO conversion)**. `java-clean-arch-template` has only a flat
use-case layer, and `java-hex-arch-template`/`java-modular-monolith-template` have
only a single `@Service` per domain; see the spec's "與其他模板的關鍵差異" section for
the full comparison.

${symbol_pound}${symbol_pound} Package map

```
${package}/
├── OnionDddApplication.java
├── application/
│   └── service/UserApplicationService.java   orchestration + DTO conversion only
├── domain/
│   ├── repository/UserRepository.java        interface; implemented in infrastructure
│   ├── model/
│   │   ├── entity/User.java                  plain POJO, no JPA annotations
│   │   ├── vo/UserValueObject.java            whitelist constructor: username/email/password
│   │   ├── request/UserRequestModel.java
│   │   ├── response/UserResponseModel.java
│   │   └── UserMapper.java                    hand-written converter between the four
│   └── service/UserDomainService.java         business invariants ("username already taken")
├── infrastructure/
│   ├── repository/
│   │   ├── UserJpaEntity.java                  @Entity, separate from domain.model.entity.User
│   │   ├── UserJpaRepository.java              extends JpaRepository
│   │   ├── UserEntityMapper.java               domain <-> JPA entity mapper
│   │   └── UserRepositoryImpl.java             implements domain.repository.UserRepository
│   └── config/datasource/
│       ├── DataSourceFactory.java               shared DataSource-building helper
│       ├── H2DataSourceConfig.java              @Profile("h2")
│       ├── PostgresDataSourceConfig.java        @Profile("postgres")
│       └── MysqlDataSourceConfig.java           @Profile("mysql")
├── interfaces/
│   └── user/
│       ├── UserController.java
│       └── UserModuleConfig.java                wires UserEntityMapper as a bean
├── config/
│   └── AppConfig.java                           @ConfigurationProperties(prefix = "app")
└── shared/                                      intentionally empty (see package-info)
```

The dependency direction Onion Architecture requires: `application` depends on
`domain` (specifically, on `domain.repository.UserRepository` and
`domain.service.UserDomainService`); `infrastructure` depends on `domain` and
implements its repository interface; `domain` depends on nothing else in this
codebase. `UserController` and `UserModuleConfig` sit under `interfaces/user/` rather
than at the domain's package root, matching the NestJS template's own
`interfaces/user/user.controller.ts` + `user.module.ts` placement.

${symbol_pound}${symbol_pound} Core patterns

${symbol_pound}${symbol_pound}${symbol_pound} Domain Service vs. Application Service

`domain/service/UserDomainService.java` holds exactly one method,
`registerUser(User)`, and exactly one rule: a username can't be registered twice.
`application/service/UserApplicationService.java` holds `createUser`, `getUserById`,
`getAllUsers` — none of which re-implement that rule; `createUser` converts the
incoming `UserRequestModel` to a `User`, hands it to `UserDomainService.registerUser`,
and converts the result back to a `UserResponseModel`.

The test for which service a new rule belongs in (spec section 3.1): **"would this
rule still hold if the delivery mechanism changed from REST to a CLI or a scheduled
job?"** Yes → `UserDomainService`. No, it's specific to this use case's request/response
shape or call order → `UserApplicationService`. Nothing enforces this split
mechanically — both classes are plain `@Component`/`@Service` beans Spring treats
identically — which is exactly why `CONTRIBUTING.md` writes the test down as a review
checklist (spec section 8's first backlog item).

${symbol_pound}${symbol_pound}${symbol_pound} Repository interface + Spring type-based injection

`domain/repository/UserRepository.java` is the interface; `UserDomainService` and
`UserApplicationService` both depend on it, never on `UserRepositoryImpl` or
`UserJpaRepository` directly. The NestJS template needs a manual DI token
(`user_interface`, a plain string) bound in `UserModule` via `{ provide: user_interface,
useClass: UserRepo }`; Spring resolves `UserRepository` by type instead; declaring a
constructor parameter of that type is enough, since `UserRepositoryImpl` is the only
bean implementing it. This is the one place the Java port is simpler than the NestJS
original (spec section 3.2).

${symbol_pound}${symbol_pound}${symbol_pound} Four-way model separation: Entity / VO / Request / Response

- `domain/model/entity/User.java` — the business Entity. Plain POJO.
- `domain/model/vo/UserValueObject.java` — Value Object. Its constructor only accepts
  `username`/`email`/`password`; there's no way to put an `id` on one. Equivalent to
  the NestJS template's `plainToInstance(UserValueObject, source, { excludeExtraneousValues:
  true })`, done the Java way: a constructor that doesn't accept the field you want
  excluded, rather than an annotation that filters it at runtime.
- `domain/model/request/UserRequestModel.java` — controller input, with Bean Validation
  annotations.
- `domain/model/response/UserResponseModel.java` — controller output. Deliberately
  drops `password` (never echo credentials back to a client) and adds `id` (so
  `GET /api/users/{id}` is addressable) — a considered deviation from the NestJS
  reference's literal field set; see `docs/domain.md`.

`domain/model/UserMapper.java` hand-converts between all four. MapStruct is listed as
a future replacement (spec section 8); this keeps the template dependency-light for
now, the same tradeoff `java-hex-arch-template`'s `UserEntityMapper` makes.

${symbol_pound}${symbol_pound}${symbol_pound} Dual entities: domain vs. JPA

`domain/model/entity/User.java` has no `jakarta.persistence.*` import.
`infrastructure/repository/UserJpaEntity.java` carries `@Entity`/`@Table`/`@Column`
and maps to the `user` table from spec section 4. `infrastructure/repository/UserEntityMapper.java`
is the only class that imports both. This is the Java port's explicit fix for a flaw
spec section 7 calls out in the original NestJS template, where the TypeORM
`@Entity`/`@Column` decorators sit directly on the domain entity
(`domain/Models/Entities/user.entity.ts`).

${symbol_pound}${symbol_pound}${symbol_pound} `DataSourceFactory`: profile-to-datasource mapping, one class per profile

Unlike `java-hex-arch-template`'s single `DataSourceFactory.java` with three
`@Profile`-scoped `@Bean` methods in one file, this template follows spec section 2's
package layout literally: `DataSourceFactory.java` holds only the shared
`DataSource`-building helper (driver class name + JDBC URL/credentials ->
`DataSource`), and `H2DataSourceConfig`/`PostgresDataSourceConfig`/`MysqlDataSourceConfig`
each declare their own `@Profile("h2"|"postgres"|"mysql")` `@Bean` calling into it. This
mirrors the NestJS template's one-class-per-database shape
(`sqlite.database.ts`/`postgresql.database.ts`/`mysql.database.ts`) more closely than
the hex-arch sibling does.

${symbol_pound}${symbol_pound}${symbol_pound} `UserModuleConfig`: the closest thing to a NestJS `@Module`

Spring has no `@Module` construct with explicit `providers`. `UserModuleConfig` is a
`@Configuration` class standing in for `interfaces/user/user.module.ts`. It doesn't
re-declare `UserController`/`UserApplicationService`/`UserDomainService`/
`UserRepositoryImpl` as beans — component scanning already registered those via
`@RestController`/`@Service`/`@Component`/`@Repository` — but it does wire the plain
`UserEntityMapper` collaborator scanning wouldn't otherwise pick up.

${symbol_pound}${symbol_pound} Testing strategy

| Layer | Example | What it proves |
|---|---|---|
| Domain Service unit test | `UserDomainServiceTest` | The "username already taken" invariant holds, mocking only `UserRepository`. No Spring context at all. |
| Application Service unit test | `UserApplicationServiceTest` | Orchestration + DTO mapping are correct, mocking both `UserRepository` and `UserDomainService` — proving the Application Service delegates the invariant rather than re-checking it. |
| Persistence integration test | `UserRepositoryImplTest` | `UserRepositoryImpl`'s JPA mapping/queries work, using `@DataJpaTest` against embedded H2. |
| End-to-end test | `UserControllerE2ETest` | A real HTTP request round-trips through the whole stack via `@SpringBootTest(webEnvironment = RANDOM_PORT)` and `TestRestTemplate`. |
| Testcontainers integration test | `PostgresDataSourceIntegrationTest`, `MysqlDataSourceIntegrationTest` | The `postgres`/`mysql` `DataSource` beans actually connect and persist against real containers. Tagged `@Tag("integration")` and excluded from the default `mvn test` run (`maven-surefire-plugin`'s `excludedGroups=integration`); run with `mvn test -Dgroups=integration`. |

${symbol_pound}${symbol_pound} Adding a new domain

Spec section 7 flags this template's current limitation explicitly: there is only one
domain (`User`), so there's no worked example of how two Domain Services collaborate
across an aggregate boundary (spec section 8's second backlog item, e.g. a `Product`
domain whose own Domain Service needs to check a `User`'s credit limit). To add a
second domain (call it `Order`) following the same shape:

1. `domain/model/entity/Order.java`, `domain/model/vo/OrderValueObject.java`,
   `domain/model/request/OrderRequestModel.java`, `domain/model/response/OrderResponseModel.java`,
   `domain/model/OrderMapper.java`.
2. `domain/repository/OrderRepository.java` (the interface) and
   `domain/service/OrderDomainService.java` (the invariants — decide up front which
   rules belong here vs. in the Application Service).
3. `infrastructure/repository/OrderJpaEntity.java`, `OrderJpaRepository.java`,
   `OrderEntityMapper.java`, `OrderRepositoryImpl.java`.
4. `application/service/OrderApplicationService.java`.
5. `interfaces/order/OrderController.java`, `interfaces/order/OrderModuleConfig.java`.
6. If `Order` needs to read from `User`, decide explicitly whether that goes through
   `UserDomainService` directly (tight coupling, same risk `java-hex-arch-template`'s
   `ProductService -> UserService` call accepts) or through a Domain Event — the spec
   doesn't prescribe one over the other for this template, which is why it's flagged as
   a backlog item rather than already decided.
