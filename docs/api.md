# API for hosts

The API is in the package `org.sequeless.query.api` of `query-core`. `QueryService` is the entry point. `DefaultQueryService` implements it.

The Query side has no HTTP endpoints and no configuration properties class.

## QueryService methods

| Method | Returns | What it does | Throws |
|---|---|---|---|
| `browse(FieldScopeRequest request, BrowseQuery query)` | `BrowseResult` | Resolves the scope, checks the query against the scope, and runs the browse. | `InvalidQueryException` (the port is not called), `FieldResolutionException`, `NullPointerException` |
| `read(Scope scope, ReadRequest request)` | `Optional<ObjectView>` | Reads one object by identifier. The result is empty when the object does not exist, is soft-deleted, or belongs to another tenant. | `NullPointerException` |
| `prepare(TenantId tenant, OntologyVersionRef version)` | `IndexPreparationResult` | Prepares the index structures for the root classes of the tenant. Returns `IndexPreparationResult.EMPTY`, without a port call, when the version is superseded. | `IllegalArgumentException` (duplicate root class), `IllegalStateException` (resolved root differs from the listed root), `FieldResolutionException`, `NullPointerException` |

## Value records

| Record | What it holds | Rules |
|---|---|---|
| `BrowseQuery` | `Optional<FilterNode> filter`, `Optional<String> text`, `List<Sort> sorts`, `Page page`, `List<FieldPath> facets` | The `sorts` and `facets` lists are copied. No component is `null`. |
| `BrowseResult` | `List<ObjectView> items`, `long total`, `Map<FieldPath, List<FacetBucket>> facets` | The `total` counts all matching objects, not only the page. The `total` must not be negative. The `items` and `facets` are copied. |
| `ObjectView` | `ObjectId id`, `TypeRef type`, `TenantId tenant`, `long version`, `Optional<String> state`, `Map<PropertyRef, Value> properties`, `Audit audit`, `boolean deleted` | Reference components must not be null. `version` must be 1 or greater. |
| `ReadRequest` | `ObjectId id` | The `id` must not be null. |
| `Page` | `int number`, `int size` | The `number` is 0-based and must not be negative. The `size` must be from 1 to 500. |
| `Sort` | `FieldPath path`, `Direction direction` | `Direction` is `ASC` or `DESC`. No component is `null`. |
| `FacetBucket` | `String value`, `long count` | The `value` must not be null. The `count` must not be negative. |
| `Audit` | `Instant createdAt`, `String createdBy`, `Instant updatedAt`, `String updatedBy` | No component is `null`. |
| `PropertyRef`, `TypeRef` | An `iri` string | The `iri` must not be null or blank. |
| `IndexPreparationResult` | `List<FieldPath> newlyRegistered` | The constant `EMPTY` has an empty list. |

`InvalidQueryException` extends `RuntimeException`. Its method `problems()` returns the list of problems as strings. The public helpers `FieldKey` and `FieldRegistries.of(FieldScope)` are also in the package `api`. The Postgres adapter calls `FieldRegistries.of`.

## Creating the service without Spring

A host that does not use Spring calls `QueryServiceFactory.create(FieldSource, BrowsePort, ReadPort, IndexPreparationPort)` to get a `QueryService`.
