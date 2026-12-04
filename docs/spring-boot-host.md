# Spring Boot host

The module `query-spring-boot-autoconfig` wires the Query side into a Spring Boot host. Add the dependency shown in the README, and set the version from the Status section.

The other modules arrive as transitive dependencies. The host must define these 2 beans:

- A `SchemaSource` bean, from the package `org.sequeless.ontology.schema.spi`.
- A `DataSource` bean. Spring Boot `DataSourceAutoConfiguration` can create it.

The autoconfiguration provides these 5 beans:

| Bean method | Bean type | Created by |
|---|---|---|
| `fieldSource` | `FieldSource` | `SchemaFieldSource`, over the `SchemaSource` bean |
| `browsePort` | `BrowsePort` | `PostgresBrowsePort`, over the `DataSource` bean |
| `readPort` | `ReadPort` | `PostgresReadPort`, over the `DataSource` bean |
| `indexPreparationPort` | `IndexPreparationPort` | `PostgresIndexPreparation`, over the `DataSource` bean |
| `queryService` | `QueryService` | `QueryServiceFactory.create` |

The autoconfiguration skips a bean when the host defines a bean of the same type. The module has no configuration properties.

- `QueryAutoConfiguration` registers no bean unless the host defines a `SchemaSource` bean and a `DataSource` bean.
- `QueryServiceAutoConfiguration` registers `queryService` only when a `SchemaSource` bean and the 4 other Query beans exist.

The wiring below follows `query-spring-boot-autoconfig/src/main/java/org/sequeless/query/autoconfig/QueryAutoConfiguration.java:42-88` and `QueryServiceAutoConfiguration.java:25-37`.

```mermaid
flowchart TD
    DSAC["DataSourceAutoConfiguration"]
    QAC["QueryAutoConfiguration<br/>conditional on SchemaSource and DataSource"]
    FS["FieldSource<br/>conditional on missing bean"]
    BP["BrowsePort<br/>conditional on missing bean"]
    RP["ReadPort<br/>conditional on missing bean"]
    IP["IndexPreparationPort<br/>conditional on missing bean"]
    QSAC["QueryServiceAutoConfiguration<br/>conditional on the five beans, after QueryAutoConfiguration"]
    QS["QueryService"]

    DSAC --> QAC
    QAC --> FS
    QAC --> BP
    QAC --> RP
    QAC --> IP
    FS --> QSAC
    BP --> QSAC
    RP --> QSAC
    IP --> QSAC
    QSAC --> QS
```

## Bean order

The `SchemaSource` bean must come from a regular configuration class. An autoconfiguration may also supply it. In that case, the autoconfiguration must declare `before = QueryAutoConfiguration.class`. Otherwise, Spring does not register the Query beans and reports no error.

`QueryServiceAutoConfiguration` runs after `QueryAutoConfiguration`, so the ports are registered before its condition is evaluated.

## Transactions

The adapters use the host's `PlatformTransactionManager` bean when the host defines that bean type. Otherwise, they use a `DataSourceTransactionManager` over the same `DataSource`. A host with several transaction managers and no primary bean fails at startup.

## Host duties

The host has 2 duties. The autoconfiguration does not perform them.

**1. Run the Query migrations.** Call `PostgresMigrations.migrate(dataSource)` before the host uses the Query side. The class is in the package `org.sequeless.query.postgres`.

```java
PostgresMigrations.migrate(dataSource);
```

The Query migrations use their own history table, `flyway_schema_history_query`. The Command migrations must already be applied to the same database. The second Query migration indexes the `search_vector` column of `sq_object`.

**2. Call `QueryService.prepare` after each ontology version becomes active.** The method takes a `TenantId` and an `OntologyVersionRef`. When a newer ontology version supersedes that version, `prepare` returns `IndexPreparationResult.EMPTY` and does not call `IndexPreparationPort`.

A host that does not use Spring calls `QueryServiceFactory.create` with a `FieldSource` and the 3 Query ports. See [api.md](api.md#creating-the-service-without-spring).
