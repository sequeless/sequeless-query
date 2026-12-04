# Merge conflicts

A merge conflict occurs when 2 or more versions in scope define the same property with a different `FieldType` or `Cardinality`. The same property means the same UUID.

The Field is kept and marked. The resolution does not drop the Field and does not fail. The Field gets the widest common type. Two different types give `STRING`, and any `UNKNOWN` type gives `UNKNOWN`. Two different cardinalities give `MANY`. The query still runs over records from every version.

A consumer should offer only the operators that are valid for every definition. For example, `issuedAt` is `STRING` in v1 and `DATETIME` in v2. The consumer offers `is`, `is not`, `is in`, `exists`, and `does not exist`. It does not offer `>` or `between`.

`Field.conflict()` returns `Optional<FieldConflict>`. The records are in the package `org.sequeless.query.field.api`:

| Type | Components | What each component does |
|---|---|---|
| `FieldConflict` | `List<ConflictingDefinition> definitions` | Lists every definition of the group, from the oldest to the newest version. |
| | `String reason` | Explains what changed, for example "datatype changed between versions". |
| `ConflictingDefinition` | `OntologyVersionRef version` | Names the version that holds the definition. |
| | `FieldType type` | Holds the type in that version. |
| | `Cardinality cardinality` | Holds the cardinality in that version. |

```mermaid
classDiagram
    class Field {
        Optional~FieldConflict~ conflict
    }
    class FieldConflict {
        List~ConflictingDefinition~ definitions
        String reason
    }
    class ConflictingDefinition {
        OntologyVersionRef version
        FieldType type
        Cardinality cardinality
    }

    Field --> FieldConflict : conflict
    FieldConflict "1" o-- "*" ConflictingDefinition : definitions
```

`FieldMerger` creates both records. It is in the package `org.sequeless.query.field.internal`. Only the test fixtures use it: `InMemoryFieldSource`, `PropertyFixture`, and `RelationshipFixture`. No production `FieldSource` creates a `FieldConflict`. `SchemaFieldSource` does not use `FieldMerger`.
