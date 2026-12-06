# Contributing to java-onion-arch-ddd-template

Thanks for your interest in contributing. This project is a template, so
contributions should keep its core goal in mind: it is the one template in
this family that **explicitly splits "Domain Service" (pure business
invariants) from "Application Service" (process orchestration + DTO
mapping)**. See `specs/future/spec_initial.md` for the design rationale
before proposing architectural changes.

## Code of Conduct

This project follows the [Code of Conduct](CODE_OF_CONDUCT.md). By
participating, you agree to uphold it.

## How to Contribute

### Reporting Bugs

Open an issue with:

- A clear, descriptive title
- Steps to reproduce
- Expected vs. actual behavior
- Environment details (Java version, build profile used: `h2`/`mysql`/`postgres`)

### Suggesting Enhancements

Open an issue describing the use case. Proposals that collapse the
`UserDomainService` / `UserApplicationService` split back into one flat
`@Service` are likely out of scope — that's what the
`java-hex-arch-template`/`java-modular-monolith-template` siblings already
are.

### Pull Requests — the Domain Service vs Application Service checklist

Before adding logic to either service, ask: **"would this rule still hold if
the delivery mechanism changed from REST to a CLI or a scheduled job?"**

- **Yes** → it's a business invariant. It belongs in `UserDomainService`
  (`domain/service/`), expressed against the `UserRepository` interface only.
  Example: "a username can't be registered twice."
- **No, it's specific to this use case's request/response shape or the order
  operations happen in** → it belongs in `UserApplicationService`
  (`application/service/`). Example: converting a `UserRequestModel` into a
  `User` entity, or mapping a `User` back into a `UserResponseModel`.

Reviewers should push back on PRs that add `if`/validation branches to
`UserApplicationService` that look like business rules rather than
orchestration — that's exactly the drift this template's layering exists to
prevent (spec section 3.1, and section 8's first backlog item: turning this
into a durable review checklist).

Other conventions to keep:

- Keep the domain Entity (`domain/model/entity/User.java`, a plain POJO) and
  the JPA entity (`infrastructure/repository/UserJpaEntity.java`) separate;
  map between them with `infrastructure/repository/UserEntityMapper.java`.
- `domain/repository/UserRepository.java` defines the contract;
  `infrastructure/repository/UserRepositoryImpl.java` implements it. Don't
  let `application` or `domain` depend on `infrastructure` types directly.
- Add or update tests:
  - Mockito unit test for `UserDomainService`, mocking `UserRepository`, no
    Spring context
  - Mockito unit test for `UserApplicationService`, mocking both
    `UserRepository` and `UserDomainService`
  - A persistence test (`@DataJpaTest`) if you touch `UserRepositoryImpl`
  - A smoke/e2e test if you add a new endpoint
  - If you touch `infrastructure/config/datasource`, add/update the relevant
    Testcontainers integration test
- Make sure the build passes:
  ```bash
  mvn verify
  ```
  (Testcontainers-based tests require a local Docker daemon.)

### Commit Messages

Use clear, imperative commit messages (e.g. `Add email uniqueness check to UserDomainService`,
not `fixed stuff`).

## Development Setup

```bash
mvn spring-boot:run                      # runs with the h2 profile (default)
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

See `README.md` for full setup instructions, including Docker Compose usage.

## Questions

Reach out to the maintainer, Ta-Wei Lin, via
[LinkedIn](https://www.linkedin.com/in/da-wei-lin-689a35107/).
