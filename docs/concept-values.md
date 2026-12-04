# Concept values

A Field can take its values from a concept scheme. A concept scheme is a shared vocabulary of concepts. A host picker lists these concepts so that a user can choose a filter value.

`ConceptSource` is a separate port. A concept scheme publishes on its own schedule. A new concept can become filterable without an ontology release. If a Field held the values, it would cache a stale snapshot of the vocabulary.

`ConceptSource` is in the package `org.sequeless.query.field.spi`. It takes no `TenantId`, because a concept scheme is not tenant-owned schema.

| Method | Returns | Purpose |
|---|---|---|
| `concepts(String schemeId, ConceptQuery query)` | `List<Concept>` | Lists the concepts of the scheme that match the query. |
| `concept(String schemeId, String conceptIri)` | `Optional<Concept>` | Reads 1 concept by IRI. The result is empty when the scheme does not contain the IRI. |

Both methods throw `FieldResolutionException` with the code `SCHEME_UNAVAILABLE` only. The 3 value records are in the package `org.sequeless.query.field.api`:

| Type | Components | What each component does |
|---|---|---|
| `ConceptQuery` | `String partialText` | Matches the preferred and alternative labels. A `null` value means no text filter. |
| | `Optional<String> parentIri` | A present value lists the children of that concept. This is tree mode. |
| | `Optional<Locale> locale` | Selects the labels. |
| | `int limit` | Caps the result, so a picker always pages. |
| `Concept` | `String iri` | Identifies the concept. |
| | `LocalizedText prefLabel` | Holds the preferred label. |
| | `List<LocalizedText> altLabels` | Holds the alternative labels. |
| | `Optional<String> broaderIri` | Names the parent concept. It is empty for a top-level concept or a flat scheme. |
| | `boolean hasNarrower` | Lets a tree picker draw an expand arrow without another query. |
| `ConceptSchemeRef` | `String schemeId` | Identifies the scheme. It is stable and not pinned to a version. |
| | `String slug` | Names the scheme. |
| | `boolean hierarchical` | Enables subtree operators, such as "is under", on the facet. |

`Field.conceptScheme()` returns `Optional<ConceptSchemeRef>`.

```mermaid
classDiagram
    class ConceptSource {
        <<interface>>
        concepts(String schemeId, ConceptQuery query) List~Concept~
        concept(String schemeId, String conceptIri) Optional~Concept~
    }
    class ConceptQuery {
        String partialText
        Optional~String~ parentIri
        Optional~Locale~ locale
        int limit
    }
    class Concept {
        String iri
        LocalizedText prefLabel
        List~LocalizedText~ altLabels
        Optional~String~ broaderIri
        boolean hasNarrower
    }
    class ConceptSchemeRef {
        String schemeId
        String slug
        boolean hierarchical
    }
    class Field {
        Optional~ConceptSchemeRef~ conceptScheme
    }

    Field --> ConceptSchemeRef : conceptScheme
    ConceptSource --> Concept : returns
    ConceptSource --> ConceptQuery : takes
    note for ConceptSource "No production implementation exists. InMemoryConceptSource is a test fixture."
```

Status: no production `ConceptSource` exists. Only `InMemoryConceptSource` in `query-field-testfixtures` implements it. `ConceptSourceContractTest` in the same module tests it.
