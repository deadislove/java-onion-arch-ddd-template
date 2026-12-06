# Security Policy

## Supported Versions

This is a template project, actively maintained on its `main` branch only.
There are no versioned releases with separate long-term support.

| Branch | Supported          |
| ------ | ------------------ |
| main   | :white_check_mark: |

## Reporting a Vulnerability

If you discover a security vulnerability in this template (for example, in
the Domain Service's "username already taken" check, the Repository
implementation, or the database configuration code), please report it
privately rather than opening a public issue.

Contact the maintainer, Ta-Wei Lin, via
[LinkedIn](https://www.linkedin.com/in/da-wei-lin-689a35107/) with:

- A description of the vulnerability and its potential impact
- Steps to reproduce, or a minimal proof of concept
- The affected file(s)/profile(s) (`h2` / `mysql` / `postgres`), if relevant

You can expect an initial response within a few days. Once a fix is
confirmed, a patch will be released and, with your consent, you'll be
credited in the release notes.

## Scope Notes

As a starter template, this project intentionally ships without:

- **Authentication/authorization (Spring Security).** The demo `User`
  domain stores a `password` column but does no hashing, no login endpoint,
  and no session/token handling. Do not deploy it as-is to handle real user
  credentials.
- **A unified response envelope / global exception handler
  (`@RestControllerAdvice`).** Error responses come from controller-local
  `@ExceptionHandler` methods and Spring's default `ResponseStatusException`
  handling, not a centralized security-reviewed boundary.
- **API documentation (`springdoc-openapi`).**

See `specs/future/spec_initial.md` section 8 for the full backlog this
template intentionally leaves open.
