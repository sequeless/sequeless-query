# sequeless-query

sequeless-query is the Query side of a CQRS split, delivered as Java libraries and a Spring Boot autoconfiguration module. It provides Browse, Read and index preparation over the Field contract.

## Use it

Spring Boot hosts add `query-spring-boot-autoconfig`, which wires the other modules from beans the host defines. Hosts without Spring call `QueryServiceFactory.create`. Adapter authors implement the SPI and test it with `query-testkit`.

```xml
<dependency>
  <groupId>org.sequeless</groupId>
  <artifactId>query-spring-boot-autoconfig</artifactId>
  <version>VERSION</version>
</dependency>
```

The version is listed in [Status](#status). A Spring Boot host must define a `SchemaSource` bean and a `DataSource` bean. See [docs/spring-boot-host.md](docs/spring-boot-host.md) for the wiring and the host duties.

## Modules

The root `pom.xml` is an aggregator. It is not deployed. It lists 7 modules. The dependencies between them are in [docs/modules.md](docs/modules.md).

| Module | Purpose |
|---|---|
| [`query-field`](query-field/) | The Field contract: the `Field`, `FieldScope`, `FieldSource`, and `ConceptSource` types. |
| [`query-field-testfixtures`](query-field-testfixtures/) | Test fixtures, an in-memory `FieldSource`, and contract tests for `FieldSource` implementations. |
| [`query-core`](query-core/) | `QueryService`, the 3 Query ports, and the use cases. |
| [`query-schema-adapter`](query-schema-adapter/) | `SchemaFieldSource`, which builds Fields from the schema contract. |
| [`query-postgres-jsonb-adapter`](query-postgres-jsonb-adapter/) | Postgres adapters for the 3 Query ports, and the Query migrations. |
| [`query-testkit`](query-testkit/) | Contract tests and in-memory references for the 3 Query ports. |
| [`query-spring-boot-autoconfig`](query-spring-boot-autoconfig/) | Spring Boot autoconfiguration that wires the other modules. |

## Public contracts

The API is what hosts call. The SPI is what adapters implement. The Field contract is the vocabulary that both sides share. Details are in [API](docs/api.md), [SPI](docs/spi.md) and [Field contract](docs/field-contract.md).

| Contract | Kind | Source |
|---|---|---|
| `QueryService` | API | `query-core/src/main/java/org/sequeless/query/api/QueryService.java:13` |
| `BrowsePort` | SPI | `query-core/src/main/java/org/sequeless/query/spi/BrowsePort.java:82` |
| `ReadPort` | SPI | `query-core/src/main/java/org/sequeless/query/spi/ReadPort.java:34` |
| `IndexPreparationPort` | SPI | `query-core/src/main/java/org/sequeless/query/spi/IndexPreparationPort.java:53` |
| `FieldSource` | SPI | `query-field/src/main/java/org/sequeless/query/field/spi/FieldSource.java:41` |
| `ConceptSource` | SPI | `query-field/src/main/java/org/sequeless/query/field/spi/ConceptSource.java:27` |
| `VersionPolicy` | API | `query-field/src/main/java/org/sequeless/query/field/api/VersionPolicy.java:22` |

The Query side has no HTTP endpoints and no configuration properties class.

## Status

Every module is pre-1.0. Each module has its own version. release-please sets the versions from Conventional Commit titles, and `.release-please-manifest.json` holds them. The artifacts are published to GitHub Packages at `https://maven.pkg.github.com/sequeless/sequeless-query`.

| Module | Version |
|---|---|
| `query-field` | 0.2.1 |
| `query-field-testfixtures` | 0.4.0 |
| `query-core` | 0.4.0 |
| `query-schema-adapter` | 0.6.0 |
| `query-postgres-jsonb-adapter` | 0.6.0 |
| `query-testkit` | 0.6.0 |
| `query-spring-boot-autoconfig` | 0.10.0 |

## Build and test

The build needs these:

- JDK 25 or later. The devcontainer in `.devcontainer/` provides it.
- The Maven wrapper, `./mvnw`. You do not need a local Maven install.
- A GitHub Packages token with the `read:packages` scope, exported as `GITHUB_PACKAGES_TOKEN`. See [docs/build.md](docs/build.md).
- A container runtime, such as Docker, for the integration tests.

```bash
make verify   # all tests, integration tests and the format check
make test     # unit tests only
```

## Documentation

- Reference pages are in [docs/](docs/):
  - [Architecture](docs/architecture.md): the hexagonal shape and the Browse, Prepare and Read flows.
  - [Modules](docs/modules.md): module dependencies, packages and boundary rules.
  - [API for hosts](docs/api.md): `QueryService`, its methods and value records.
  - [SPI for adapters](docs/spi.md): the Query ports and the duties of an adapter.
  - [Field contract](docs/field-contract.md): fields, scopes, version policies and `FieldSource`.
  - [Concept values](docs/concept-values.md): `ConceptSource` and its records.
  - [Merge conflicts](docs/merge-conflicts.md): how Fields with different definitions resolve.
  - [Spring Boot host](docs/spring-boot-host.md): beans, bean order, transactions and host duties.
  - [Known gaps](docs/known-gaps.md): what the code does not yet do.
  - [Build](docs/build.md): the token setup, the `make` targets and the quality gates.
  - [Direction](docs/direction.md): merged work by theme and open dependency updates.
- **Concepts:** [GLOSSARY.md](GLOSSARY.md) defines the terms of this repository.
- [CONTRIBUTING.md](CONTRIBUTING.md) covers the setup, the workflow and the commit format.

Decisions are recorded in [docs/adr](docs/adr).

## Related repositories

- `sequeless-kernel`: provides `kernel-identity` and `kernel-values`.
- `sequeless-ontology`: provides `schema-contract`, which the schema adapter reads.
- `sequeless-filter`: provides `filter-core`, `filter-sql-adapter` and `filter-sql-postgres-adapter`.
- `sequeless-store`: the Command side, which owns the `sq_object` table that this repository reads.
- `sequeless-build`: provides the parent POM and the reusable CI workflows.

## License

Apache License 2.0. See [LICENSE](LICENSE).
