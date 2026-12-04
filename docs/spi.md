# SPI for adapters

The Query ports are in the package `org.sequeless.query.spi` of `query-core`. The `FieldSource` port is in the package `org.sequeless.query.field.spi` of `query-field`.

The Query side has 3 ports: `BrowsePort`, `ReadPort`, and `IndexPreparationPort`.

| Port | Production implementation | Test implementation |
|---|---|---|
| `BrowsePort` | `PostgresBrowsePort` | `InMemoryBrowsePort` |
| `ReadPort` | `PostgresReadPort` | `InMemoryReadPort` |
| `IndexPreparationPort` | `PostgresIndexPreparation` | `InMemoryIndexPreparationPort`, which also has `awaitPrepared()` |
| `FieldSource` | `SchemaFieldSource` | `InMemoryFieldSource` |
| `ConceptSource` | None | `InMemoryConceptSource` |

The Postgres adapters are in `query-postgres-jsonb-adapter`. The in-memory Query adapters are in `query-testkit`. `SchemaFieldSource` is in `query-schema-adapter`. `InMemoryFieldSource` and `InMemoryConceptSource` are in `query-field-testfixtures`.

Each Query port has 2 implementations. Use the Postgres adapters for production. Use the in-memory classes of `query-testkit` for tests.

## Obligations

Each port puts these obligations on an adapter:

- `BrowsePort.browse(FieldScope scope, BrowseQuery query)`:
  - The adapter must throw `NullPointerException` for a `null` argument.
  - The adapter must take the tenant from `scope.request().tenantId()`.
  - The adapter must not return soft-deleted objects.
  - The adapter must throw `InvalidQueryException` for a filter node other than `AndFilter`, `OrFilter`, or `FieldFilter`.
  - The adapter must throw `InvalidQueryException` for a traversal path in a filter, sort, or facet.
  - The adapter must throw `InvalidQueryException` for the `like` and `not like` operators.
  - A page past the last page returns empty items and the correct total. It does not throw.
- `ReadPort.read(Scope scope, ReadRequest request)`:
  - The adapter must throw `NullPointerException` for a `null` argument.
  - The adapter must return an empty result for a missing, soft-deleted, or other-tenant object.
- `IndexPreparationPort.prepare(TenantId tenant, OntologyVersionRef version, Map<ClassRef, List<Field>> rootFields)`:
  - The adapter must throw `NullPointerException` for a `null` argument. It must also throw it for a `null` map key or value.
  - The call must be idempotent. A repeat call with the same version returns an empty `newlyRegistered`.
  - The adapter must not check the version against the Fields.

## Contract tests

The `BrowseContract`, `ReadContract`, and `IndexPreparationContract` classes in `query-testkit` test these obligations. An adapter extends a contract and supplies its environment.

The `query-field-testfixtures` module provides `FieldSourceContractTest` and `ConceptSourceContractTest`. A `FieldSource` implementation extends them to check its behavior. See [field-contract.md](field-contract.md).
