---
sessionId: session-261223-191937-1bgu
---

# Requirements

### Goal
Fix binding of `bifrost.registered-services` so Spring Boot loads the YAML sequence as a Java collection and route registration starts without a scalar-placeholder resolution error.

### Scope
- Replace the `@Value` injection of the aggregate collection property in `BifrostApplication` with typed configuration-properties binding.
- Preserve the existing `application-dev.yaml` list and its values (`heimdall`, `flash`, `brook`), and preserve the route filter's membership-check behavior.
- Do not revisit the completed string-constants refactor or alter unrelated gateway routes, YAML, or Lua resources.

# Technical Design

### Current Implementation
`src/main/resources/application-dev.yaml` declares `bifrost.registered-services` as a YAML sequence. `BifrostApplication.registerAllRoutes` currently injects `${bifrost.registered-services}` using `@Value` into a `Set<String>`, which expects one scalar property and fails because the YAML sequence is represented as indexed collection entries. `buildPublicHeimdallRoutes` consumes that collection to reject unknown service names.

### Key Decision
Add a `BifrostProperties` class under `io.ssaisriharsha.bifrost` annotated with `@ConfigurationProperties(prefix = "bifrost")`, exposing `registeredServices` as a collection (prefer `List<String>` to reflect the YAML sequence). Register it explicitly with `@EnableConfigurationProperties(BifrostProperties.class)` on `BifrostApplication`.

### Proposed Changes
- Inject `BifrostProperties` into the `registerAllRoutes` bean method and pass its bound `registeredServices` into `buildPublicHeimdallRoutes` instead of resolving the aggregate property with `@Value`.
- Keep the current YAML structure and service-name validation logic unchanged.
- Add a regression test that loads the `dev` configuration and asserts the exact three service names are bound without a system-property override.

# Testing

### Validation Approach
- Verify the configuration-properties bean binds `heimdall`, `flash`, and `brook` from `application-dev.yaml`.
- Verify route registration receives the bound collection and the service allowlist continues to accept configured names and reject an unconfigured name.
- Run the focused regression test and `./mvnw test`; distinguish any pre-existing application-context/router failure from the former unresolved-placeholder failure.

# Delivery Steps

### ✓ Step 1: Bind registered services through typed configuration properties
`bifrost.registered-services` is bound from its YAML sequence and supplied to the public Heimdall route builder as a Java collection.
- Add `src/main/java/io/ssaisriharsha/bifrost/BifrostProperties.java` with `@ConfigurationProperties(prefix = "bifrost")` and a bindable `List<String> registeredServices` property.
- Enable the properties class from `BifrostApplication` with `@EnableConfigurationProperties`.
- Replace `@Value` on `registerAllRoutes` with `BifrostProperties` injection and pass its list to `buildPublicHeimdallRoutes`.
- Keep `application-dev.yaml` and the existing valid-service membership check unchanged.

### ✓ Step 2: Add binding and route-allowlist regression coverage
Tests prove the profile's YAML sequence binds correctly and the route allowlist behavior remains intact.
- Add a focused test that loads the `dev` profile/configuration and asserts the bound values are `heimdall`, `flash`, and `brook`, with no command-line or system-property override.
- Exercise or verify the public route filter accepts a configured service and rejects an unknown service.
- Run the focused test and `./mvnw test`, noting separately any known unrelated router/context startup failure.