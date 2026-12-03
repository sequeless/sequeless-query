# Glossary

This glossary defines the terms that sequeless-query uses.

| Term | Meaning |
|---|---|
| Host | The application that uses this library. |
| Query side | The read side of Sequeless that provides Browse, Read and index preparation. |
| Command side | The write side of Sequeless that owns the `sq_object` table, which the Query side reads. |
| Field | A property that a caller can query from a root class. |
| Capabilities | Four independent flags on a Field: filterable, facetable, searchable and sortable (query-field/src/main/java/org/sequeless/query/field/api/Capabilities.java:38). |
| Field contract | The vocabulary of the query-field module for filter, facet, search and sort. |
| FieldSource | The port that resolves a FieldScopeRequest into a FieldScope (query-field/src/main/java/org/sequeless/query/field/spi/FieldSource.java:41). |
| FieldScopeRequest | The input to FieldSource that names the tenant, the root, the VersionPolicy, the traversal, an optional Principal and an optional Locale (FieldScopeRequest.java:33). |
| FieldScope | The result of FieldSource that holds the root, facets, relationships, stamp, ontology versions and concrete types (FieldScope.java:40). |
| VersionPolicy | A sealed interface with three variants: Union (the default), Pinned with an OntologyVersionRef and Intersection (query-field/src/main/java/org/sequeless/query/field/api/VersionPolicy.java:22). |
| OntologyVersionRef | An integer version number of an ontology. |
| Browse | A query over stored objects that filters, sorts, pages and counts facet buckets (query-core BrowsePort.java:82). |
| Read | A lookup of one stored object by identifier that returns an empty result when the object is missing (query-core ReadPort.java:34). |
| Index preparation | The creation of index structures for Browse, which the host triggers by calling QueryService.prepare (query-core IndexPreparationPort.java:53). |
| Principal | The identity of the requester, from org.sequeless.kernel.identity.Principal. |
| Concept scheme | A shared vocabulary of concepts that a Field can name, which ConceptSource reads (query-field ConceptSource.java:27). |
| Merge conflict | A disagreement on the type or cardinality of one property between ontology versions, which a Field carries as a FieldConflict (query-field FieldConflict.java:34). |
| Port | An interface that connects the core to other code; the three Query ports are BrowsePort, ReadPort and IndexPreparationPort. |
| Adapter | A class that implements a port. |
