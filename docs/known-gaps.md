# Known gaps

- `FieldSource.expand` and `FieldSource.describe` have no production caller. Only tests and test fixtures call them. `DefaultQueryService` calls `resolve` and `rootClasses`.
- `SchemaFieldSource` does not raise `EDGE_NOT_WALKABLE`, `PRINCIPAL_DENIED`, `EMPTY_INTERSECTION`, or `SCHEME_UNAVAILABLE`. The in-memory fixtures raise `EDGE_NOT_WALKABLE`, `PRINCIPAL_DENIED`, and `EMPTY_INTERSECTION`. Only the in-memory concept source raises `SCHEME_UNAVAILABLE`.
- `ConceptSource` has no production implementation and no bean. Only test code uses it.
- No production `FieldSource` creates a `FieldConflict`. Only the in-memory fixture does.
- Each Query port has 2 implementations. Use the Postgres adapters for production. Use the in-memory classes of `query-testkit` for tests.
