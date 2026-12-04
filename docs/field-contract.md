# Field contract

The Field contract is in `query-field`. A caller sends a `FieldScopeRequest` to a `FieldSource`. The `FieldSource` returns a `FieldScope`.

- `FieldScopeRequest` holds `TenantId tenantId`, `ClassRef root`, `VersionPolicy versionPolicy`, `TraversalConfig traversal`, `Optional<Principal> principal`, and `Optional<Locale> locale`.
- `FieldScope` holds the root class, the `Field` list (`facets`), the `Relationship` list, a `stamp`, the `ontologyVersions`, the `concreteTypes`, and the request that created it.
- `Field` describes one queryable property. It has a `FieldPath`, a `FieldType`, a `Cardinality`, `Capabilities`, labels, and a set `definedInVersions`. The set `definedInVersions` must not be empty.
- `FieldPath` is a list of `PathSegment` records. A path with more than 1 segment traverses relationships. The method `isTraversing` tests this.
- `Relationship` describes an edge that a caller can follow. It names the target `ClassRef` and the versions that define the edge.

```mermaid
classDiagram
    class FieldScopeRequest {
        TenantId tenantId
        ClassRef root
        VersionPolicy versionPolicy
        TraversalConfig traversal
    }
    class FieldScope {
        ClassRef root
        List~Field~ facets
        List~Relationship~ relationships
        String stamp
        FieldScopeRequest request
    }
    class Field {
        FieldPath path
        FieldType type
        Capabilities capabilities
        Set~OntologyVersionRef~ definedInVersions
    }
    class Relationship {
        ClassRef targetClass
        Cardinality cardinality
    }
    class FieldPath {
        List~PathSegment~ segments
    }
    class ClassRef {
        UUID id
        String slug
        String iri
    }

    FieldScope --> FieldScopeRequest : request
    FieldScope --> ClassRef : root
    FieldScope "1" o-- "*" Field : facets
    FieldScope "1" o-- "*" Relationship : relationships
    FieldScopeRequest --> ClassRef : root
    Field --> FieldPath : path
    Relationship --> ClassRef : targetClass
    FieldPath --> ClassRef : segment targetClass
```

## Version policies

The `VersionPolicy` of the request decides how `FieldSource` reconciles ontology versions:

- `Union` merges the Fields of all versions in scope. It matches Fields by property identifier, not by slug. The documentation calls it the default, but no code selects it implicitly. Each request must name a VersionPolicy.
- `Pinned(OntologyVersionRef version)` resolves against exactly 1 version. `SchemaFieldSource` raises `VERSION_NOT_FOUND` when that version is not active. It raises `UNKNOWN_PATH` when a path names a missing property.
- `Intersection` keeps only the Fields that every version defines. The documentation says it fails with `EMPTY_INTERSECTION` when no Field remains. No production `FieldSource` enforces this rule. `SchemaFieldSource` resolves `Intersection` like `Union`.

## FieldSource

`FieldSource` has 4 methods and no default methods:

| Method | Returns | Question it answers |
|---|---|---|
| `resolve(FieldScopeRequest request)` | `FieldScope` | Which Fields and relationships does the root class have? |
| `expand(FieldScope scope, FieldPath relationship)` | `FieldScope` | Which Fields does the scope have after it follows 1 relationship? |
| `describe(FieldScopeRequest request, FieldPath path)` | `Field` | What is the Field at 1 path? |
| `rootClasses(TenantId tenant)` | `List<ClassRef>` | Which root classes does the tenant have? |

Each method answers a different question.

Every `FieldSource` error is a `FieldResolutionException` that carries a `FieldErrorCode`. The enum has 12 constants:

- `UNKNOWN_TENANT`
- `UNKNOWN_CLASS`
- `UNKNOWN_PATH`
- `PATH_NOT_FILTERABLE`
- `CLASS_NOT_REACHABLE`
- `EDGE_NOT_WALKABLE`
- `DEPTH_EXCEEDED`
- `CYCLE_DETECTED`
- `VERSION_NOT_FOUND`
- `EMPTY_INTERSECTION`
- `PRINCIPAL_DENIED`
- `SCHEME_UNAVAILABLE`

`ConceptSource` has the methods `concepts` and `concept`. It throws only `SCHEME_UNAVAILABLE`. See [concept-values.md](concept-values.md).

## Merge conflicts

Fields from several versions can disagree. See [merge-conflicts.md](merge-conflicts.md).

## Contract tests

The `query-field-testfixtures` module provides `FieldSourceContractTest` and `ConceptSourceContractTest`. A `FieldSource` implementation extends them to check its behavior.
