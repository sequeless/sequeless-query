# Modules

The root `pom.xml` aggregates 7 modules. Each module has its own `pom.xml`. The root POM is not deployed.

## Dependencies

The modules depend on each other as follows:

- `query-field` depends on kernel-identity only.
- `query-field-testfixtures` depends on `query-field`.
- `query-core` depends on `query-field`.
- `query-schema-adapter` depends on `query-field` and schema-contract.
- `query-testkit` depends on `query-core`, `query-field`, and `query-field-testfixtures`.
- `query-postgres-jsonb-adapter` depends on `query-core` and `query-field`. It uses `query-testkit` in test scope.
- `query-spring-boot-autoconfig` depends on `query-core`, `query-field`, `query-schema-adapter`, `query-postgres-jsonb-adapter`, and schema-contract.

```mermaid
flowchart TD
    KI["kernel-identity"]
    SC["schema-contract"]
    QF["query-field"]
    QFT["query-field-testfixtures"]
    QC["query-core"]
    QSA["query-schema-adapter"]
    QT["query-testkit"]
    QPG["query-postgres-jsonb-adapter"]
    QAC["query-spring-boot-autoconfig"]

    QF --> KI
    QFT --> QF
    QC --> QF
    QSA --> QF
    QSA --> SC
    QT --> QC
    QT --> QF
    QT --> QFT
    QPG --> QC
    QPG --> QF
    QPG -.->|"test scope"| QT
    QAC --> QC
    QAC --> QF
    QAC --> QSA
    QAC --> QPG
    QAC --> SC
```

Modules from outside this repository are kernel-identity, kernel-values, filter-core, filter-sql-adapter, filter-sql-postgres-adapter, and schema-contract.

## Packages

The modules `query-core` and `query-field` use 3 packages:

```text
query-core/src/main/java/org/sequeless/query/
    api/        published types, all public
    spi/        driven ports, all public
    internal/   implementation detail, not published
```

The other modules use 1 package each. For example, `query-postgres-jsonb-adapter` uses `org.sequeless.query.postgres`.

## Boundary rules

The boundary rules are:

- `api` and `spi` must not depend on `internal`. The only exception is `QueryServiceFactory`, which is in `api` and builds the service from `internal`.
- `query-spring-boot-autoconfig` must not depend on `org.sequeless.query.internal`. It uses `QueryServiceFactory` instead.

ArchUnit enforces the rules. Each of the 7 modules has a `BoundaryRulesTest` class under `src/test/java`. These rules apply:

- `query-core` does not depend on Spring or on the ontology schema contract. Its `api` and `spi` types are public.
- `query-field` depends only on the JDK, itself, and kernel-identity.

The modules `query-schema-adapter` and `query-field-testfixtures` import the `org.sequeless.query.field.internal` package, so it is not a stable boundary.

The Maven Enforcer rules that apply to the modules are in [build.md](build.md).
