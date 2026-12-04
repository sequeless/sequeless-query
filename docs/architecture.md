# Architecture

The Query side uses a hexagonal shape. The host calls `QueryService`, which is the API. `QueryService` calls the ports. The ports are the SPI. Adapters implement the ports.

```mermaid
flowchart LR
    Host["Host"]
    QS["QueryService (api)"]
    FS["FieldSource (port)"]
    SFS["SchemaFieldSource"]
    BP["BrowsePort (spi)"]
    RP["ReadPort (spi)"]
    IP["IndexPreparationPort (spi)"]
    PG["Postgres adapters"]
    MEM["In-memory adapters (query-testkit)"]

    Host --> QS
    QS --> FS
    FS --> SFS
    QS --> BP
    QS --> RP
    QS --> IP
    BP --> PG
    RP --> PG
    IP --> PG
    BP -.-> MEM
    RP -.-> MEM
    IP -.-> MEM
```

The Postgres adapters are `PostgresBrowsePort`, `PostgresReadPort`, and `PostgresIndexPreparation`. They are the production adapters. The dotted lines show the in-memory adapters, which tests use.

## Position in the org

The Query side reads the `sq_object` table that the Command side owns. It takes these modules from other repositories:

- `kernel-identity` and `kernel-values` come from sequeless-kernel.
- `schema-contract` comes from sequeless-ontology.
- `filter-core`, `filter-sql-adapter` and `filter-sql-postgres-adapter` come from sequeless-filter.

## Browse flow

`QueryService.browse` resolves the scope, checks the query against the scope, and then calls `BrowsePort.browse`. The port is not called when the check finds a problem.

```mermaid
sequenceDiagram
    participant Host
    participant QS as DefaultQueryService
    participant FS as FieldSource
    participant PB as PostgresBrowsePort
    participant DB as sq_object

    Host->>QS: browse(request, query)
    QS->>FS: resolve(request)
    FS-->>QS: FieldScope
    QS->>QS: check filter, sorts, and facets against the scope
    alt the check finds problems
        QS-->>Host: InvalidQueryException
    else the query is valid
        QS->>PB: browse(scope, query)
        PB->>PB: rejectUnsupportedShapes(query)
        PB->>DB: count the matching objects
        PB->>DB: select the page of items
        PB->>DB: select the facet buckets, one query per facet
        PB-->>QS: BrowseResult
        QS-->>Host: BrowseResult
    end
```

## Prepare flow

`QueryService.prepare` lists the root classes of the tenant and resolves each root class. It applies the version guard before it calls `IndexPreparationPort`.

```mermaid
sequenceDiagram
    participant Host
    participant QS as DefaultQueryService
    participant FS as FieldSource
    participant IP as IndexPreparationPort

    Host->>QS: prepare(tenant, version)
    QS->>FS: rootClasses(tenant)
    FS-->>QS: list of ClassRef
    QS->>QS: reject a duplicate root class
    loop each root class
        QS->>FS: resolve(request with VersionPolicy Union)
        FS-->>QS: FieldScope
        alt the scope does not list the version
            QS-->>Host: IndexPreparationResult.EMPTY
            Note over QS,IP: the port is not called for this version
        end
    end
    QS->>IP: prepare(tenant, version, rootFields)
    IP-->>QS: IndexPreparationResult
    QS-->>Host: IndexPreparationResult
```

## Read flow

`DefaultQueryService.read` starts the read flow at `query-core/src/main/java/org/sequeless/query/internal/DefaultQueryService.java:88`. The `ReadPort` interface declares `read` at `query-core/src/main/java/org/sequeless/query/spi/ReadPort.java:47`. `PostgresReadPort.read` implements it at `query-postgres-jsonb-adapter/src/main/java/org/sequeless/query/postgres/PostgresReadPort.java:51`.

```mermaid
sequenceDiagram
    participant Host
    participant QueryService
    participant DefaultQueryService
    participant ReadPort
    participant PostgresReadPort

    Host->>QueryService: read(...)
    QueryService->>DefaultQueryService: read
    DefaultQueryService->>ReadPort: read
    ReadPort->>PostgresReadPort: read (one SELECT in a read-only transaction)
    PostgresReadPort-->>DefaultQueryService: Optional of ObjectView (empty when the object is missing)
    DefaultQueryService-->>Host: Optional of ObjectView
```
