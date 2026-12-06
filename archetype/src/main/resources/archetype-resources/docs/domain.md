#set( $symbol_pound = '#' )
# Reference Domain

This template ships with one working domain, **User**, so that cloning the repo gives
you something that runs end to end, not just folders. It is not a real product's
domain model. Read how it's built, then replace it with whatever your actual business
tracks.

${symbol_pound}${symbol_pound} Why only one domain

Unlike `java-hex-arch-template` (which ships `User` and `Product`, with `Product`
calling `User` to demonstrate cross-domain collaboration), this template ships only
`User`. Spec section 7 names this explicitly as a limitation: there's no worked
example here of how two Domain Services collaborate across an aggregate boundary
(e.g. an order-placement rule that needs to check a user's credit limit, which would
need either a direct call from `OrderDomainService` into `UserDomainService`, or a
Domain Event). Building a second domain and deciding how its Domain Service talks to
`UserDomainService` is deliberately left as backlog (spec section 8, item 2).

${symbol_pound}${symbol_pound} User

A `User` is an account with a username, a password, and an email — the demo schema
from spec section 4:

```sql
CREATE TABLE "user" (
  "id" INTEGER PRIMARY KEY AUTOINCREMENT,
  "username" TEXT NOT NULL,
  "password" TEXT NOT NULL,
  "email" TEXT NOT NULL
);
```

Invariants:

- **`username` must be unique** (`UserJpaEntity`'s `@Column(unique = true)`, enforced
  again at the Domain Service level: `UserDomainService.registerUser` throws
  `IllegalStateException("User name already taken.")` if
  `UserRepository.findUser(user)` already returns a match). This dual enforcement — DB
  constraint plus explicit Domain Service check — is deliberate: the Domain Service
  check is what makes the invariant visible as business logic you can unit-test with
  Mockito and no database at all (`UserDomainServiceTest`), while the DB constraint is
  the last line of defense against a race between two concurrent registrations.
- `username`, `password`, `email` are all required
  (`@NotBlank`/`@Email` on `UserRequestModel`).

What's deliberately absent, same reasoning as the other templates in this family:

- **No real credential handling.** `password` is stored as plain text with no
  hashing, no login endpoint, no session/token issuance. This column exists only to
  mirror the NestJS reference template's demo schema (spec section 4); see
  `SECURITY.md`'s Scope Notes before treating this as a real account system.
- **No roles or permissions.**
- **No soft delete, audit trail, or versioning.** There's no delete endpoint at all in
  this template's `UserController`; the NestJS reference's own `UserController` only
  exposes a single `GET` (`findAll`), so `UserApplicationService.createUser`/`getUserById`/
  `getAllUsers` are already a superset of what's demonstrated there.

${symbol_pound}${symbol_pound} The Value Object's whitelist, and why the Response Model differs from the reference

The NestJS reference's `UserResponseModel` carries `username`/`password`/`email` and
has no `id` field at all — client code is expected to already know the id of whatever
it just created or looked up. This Java port deliberately changes that shape:
`UserResponseModel` carries `id`/`username`/`email` and drops `password`. Two reasons:

1. `GET /api/users/{id}` is far more useful if the response actually says which user
   it is.
2. Echoing a `password` field back in a JSON response is a bad habit worth not
   modeling, even in a demo template whose domain intentionally has no real
   authentication layer.

The Value Object (`UserValueObject`) still demonstrates the reference's whitelist
idea faithfully: its constructor only accepts `username`/`email`/`password`, with no
way to carry an `id` through it, mirroring `plainToInstance(UserValueObject, source, {
excludeExtraneousValues: true })`. `UserMapper.toDomain(UserRequestModel)` routes
through it on the way to building a `User` entity, so the whitelist step is exercised
on every `createUser` call, not left as dead code.

${symbol_pound}${symbol_pound} What to do with this

If you're adopting this template for an actual system, don't extend `User` to fit your
domain. Delete it once you understand the pattern (mechanical steps in
[`architecture.md`](./architecture.md#adding-a-new-domain)) and build your own domain
from scratch, with your own explicit answer to "which rules go in the Domain Service,
and which go in the Application Service?" written down the way
[`CONTRIBUTING.md`](../CONTRIBUTING.md) writes down `User`'s.
