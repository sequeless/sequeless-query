package org.sequeless.query.schema;

import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.sequeless.query.schema.SchemaFixtures.OTHER_TENANT;
import static org.sequeless.query.schema.SchemaFixtures.TENANT;
import static org.sequeless.query.schema.SchemaFixtures.attribute;
import static org.sequeless.query.schema.SchemaFixtures.classRef;
import static org.sequeless.query.schema.SchemaFixtures.concreteType;
import static org.sequeless.query.schema.SchemaFixtures.idOf;
import static org.sequeless.query.schema.SchemaFixtures.iri;
import static org.sequeless.query.schema.SchemaFixtures.label;
import static org.sequeless.query.schema.SchemaFixtures.path;
import static org.sequeless.query.schema.SchemaFixtures.relationship;
import static org.sequeless.query.schema.SchemaFixtures.request;
import static org.sequeless.query.schema.SchemaFixtures.schema;
import static org.sequeless.query.schema.SchemaFixtures.segment;
import static org.sequeless.query.schema.SchemaFixtures.subtype;
import static org.sequeless.query.schema.SchemaFixtures.type;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.sequeless.ontology.schema.api.AttributeDefinition;
import org.sequeless.ontology.schema.api.Datatype;
import org.sequeless.ontology.schema.api.DisplayHints;
import org.sequeless.ontology.schema.api.PropertyDefinition;
import org.sequeless.ontology.schema.api.Schema;
import org.sequeless.query.field.api.Capabilities;
import org.sequeless.query.field.api.Cardinality;
import org.sequeless.query.field.api.Field;
import org.sequeless.query.field.api.FieldErrorCode;
import org.sequeless.query.field.api.FieldResolutionException;
import org.sequeless.query.field.api.FieldScope;
import org.sequeless.query.field.api.FieldScopeRequest;
import org.sequeless.query.field.api.FieldType;
import org.sequeless.query.field.api.InferenceSupport;
import org.sequeless.query.field.api.LocalizedText;
import org.sequeless.query.field.api.OntologyVersionRef;
import org.sequeless.query.field.api.OperatorRestriction;
import org.sequeless.query.field.api.Relationship;
import org.sequeless.query.field.api.StampMode;
import org.sequeless.query.field.api.StateField;
import org.sequeless.query.field.api.TraversalConfig;
import org.sequeless.query.field.api.VersionPolicy;
import org.sequeless.query.field.spi.FieldSource;

class SchemaFieldSourceTest {

    private static final String XSD_STRING = "http://www.w3.org/2001/XMLSchema#string";
    private static final OntologyVersionRef V1 = new OntologyVersionRef(1);
    private static final OntologyVersionRef V2 = new OntologyVersionRef(2);
    private static final OntologyVersionRef V3 = new OntologyVersionRef(3);

    @Test
    void attributeMapsToItsFieldTypeAndCapabilities() {
        FieldScope scope = resolve(
                schema(
                        1,
                        concreteType(
                                "Person",
                                attribute("name", Datatype.STRING, true, true),
                                attribute("age", Datatype.INTEGER, false, false))),
                "Person");

        assertThat(propertyFields(scope)).hasSize(2);
        Field name = propertyFields(scope).get(0);
        assertThat(name.path()).isEqualTo(path(segment("name", null)));
        assertThat(name.type()).isEqualTo(FieldType.STRING);
        assertThat(name.nativeDatatypeIri()).isEqualTo(XSD_STRING);
        assertThat(name.cardinality()).isEqualTo(Cardinality.MANY);
        assertThat(name.capabilities()).isEqualTo(new Capabilities(true, true, true, false));
        assertThat(name.label()).isEqualTo(new LocalizedText("name label", "und"));
        assertThat(name.description()).isEqualTo(new LocalizedText("", "und"));
        assertThat(name.conceptScheme()).isEmpty();
        assertThat(name.restriction()).isEqualTo(OperatorRestriction.unrestricted());
        assertThat(name.inference()).isEqualTo(InferenceSupport.MAY_BE_INFERRED);
        assertThat(name.definedInVersions()).containsExactly(V1);
        assertThat(name.conflict()).isEmpty();

        Field age = propertyFields(scope).get(1);
        assertThat(age.type()).isEqualTo(FieldType.INTEGER);
        assertThat(age.capabilities()).isEqualTo(new Capabilities(true, false, false, false));
    }

    @Test
    void sortableOnlyWhenCardinalityMaxIsExactlyOne() {
        // Prototype cut-over: sortable when the cardinality max is present and equals 1.
        // Zero, unbounded and ranges above one stay unsortable.
        FieldScope scope = resolve(
                schema(
                        1,
                        concreteType(
                                "Person",
                                attribute(
                                        "atMostOne",
                                        Datatype.INTEGER,
                                        org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                        true,
                                        true),
                                attribute(
                                        "exactlyOne",
                                        Datatype.INTEGER,
                                        org.sequeless.ontology.schema.api.Cardinality.exactly(1),
                                        true,
                                        true),
                                attribute(
                                        "exactlyZero",
                                        Datatype.INTEGER,
                                        org.sequeless.ontology.schema.api.Cardinality.exactly(0),
                                        true,
                                        true),
                                attribute(
                                        "upToFive",
                                        Datatype.INTEGER,
                                        org.sequeless.ontology.schema.api.Cardinality.range(0, 5),
                                        true,
                                        true),
                                attribute(
                                        "unbounded",
                                        Datatype.INTEGER,
                                        org.sequeless.ontology.schema.api.Cardinality.optional(),
                                        true,
                                        true))),
                "Person");

        assertThat(propertyFields(scope))
                .extracting(field -> field.capabilities().sortable())
                .containsExactly(true, true, false, false, false);
    }

    @Test
    void aSortHintFalseOnASingleValuedPropertyMakesItUnsortable() {
        FieldScope scope = resolve(schema(1, concreteType("Person", hintedAttribute("status", true, false))), "Person");

        assertThat(facetNamed(scope, "status").capabilities().sortable()).isFalse();
    }

    @Test
    void aSortHintTrueOnAMultiValuedPropertyMakesItSortable() {
        FieldScope scope = resolve(schema(1, concreteType("Person", hintedAttribute("tags", false, true))), "Person");

        assertThat(facetNamed(scope, "tags").capabilities().sortable()).isTrue();
    }

    @Test
    void aPropertyWithNoSortHintUsesTheCardinalityDefault() {
        // No hint: sortable exactly when the cardinality max is 1, so an unbounded property stays unsortable.
        FieldScope scope = resolve(
                schema(
                        1,
                        concreteType(
                                "Person",
                                attribute(
                                        "single",
                                        Datatype.INTEGER,
                                        org.sequeless.ontology.schema.api.Cardinality.exactly(1),
                                        true,
                                        false),
                                attribute(
                                        "many",
                                        Datatype.INTEGER,
                                        org.sequeless.ontology.schema.api.Cardinality.optional(),
                                        true,
                                        false))),
                "Person");

        assertThat(facetNamed(scope, "single").capabilities().sortable()).isTrue();
        assertThat(facetNamed(scope, "many").capabilities().sortable()).isFalse();
    }

    @Test
    void subtypesThatDisagreeOnTheSortHintAreUnsortableInEitherOrder() {
        // Both definitions share exactly(1), so the default would say sortable. One hint says yes and the other no.
        // The Field is sortable only when every definition allows it, whichever definition comes first.
        assertThat(facetNamed(sortHintConflict(true, false), "status")
                        .capabilities()
                        .sortable())
                .isFalse();
        assertThat(facetNamed(sortHintConflict(false, true), "status")
                        .capabilities()
                        .sortable())
                .isFalse();
    }

    @Test
    void subtypesThatAgreeOnTheSortHintKeepThatAnswer() {
        assertThat(facetNamed(sortHintConflict(true, true), "status")
                        .capabilities()
                        .sortable())
                .isTrue();
        assertThat(facetNamed(sortHintConflict(false, false), "status")
                        .capabilities()
                        .sortable())
                .isFalse();
    }

    @Test
    void aFilterableHintFalseMakesTheAttributeUnfilterable() {
        FieldScope scope = resolve(schema(1, concreteType("Person", filterableAttribute("status", false))), "Person");

        assertThat(facetNamed(scope, "status").capabilities().filterable()).isFalse();
    }

    @Test
    void describeOfAFilterableHintFalseAttributeThrowsPathNotFilterable() {
        FieldSource source = source(schema(1, concreteType("Person", filterableAttribute("status", false))));

        assertCode(
                () -> source.describe(request("Person"), path(segment("status", null))),
                FieldErrorCode.PATH_NOT_FILTERABLE);
    }

    @Test
    void subtypesThatDisagreeOnTheFilterableHintAreUnfilterableInEitherOrder() {
        // Both definitions are the same single-valued INTEGER. One hint says yes and the other no.
        // The Field is filterable only when every definition allows it, whichever definition comes first.
        assertThat(facetNamed(filterableConflict(false, true), "status")
                        .capabilities()
                        .filterable())
                .isFalse();
        assertThat(facetNamed(filterableConflict(true, false), "status")
                        .capabilities()
                        .filterable())
                .isFalse();
    }

    @Test
    void subtypesThatBothAllowFilteringAreFilterable() {
        assertThat(facetNamed(filterableConflict(true, true), "status")
                        .capabilities()
                        .filterable())
                .isTrue();
    }

    @Test
    void relationshipIsAnObjectReferenceWithATargetClassAndYieldsARelationshipRecord() {
        FieldScope scope = resolve(
                schema(
                        1,
                        concreteType("Person", relationship("employer", "Company")),
                        concreteType("Company", attribute("legalName", Datatype.STRING, true, true))),
                "Person");

        Field employer = propertyFields(scope).get(0);
        assertThat(employer.type()).isEqualTo(FieldType.OBJECT_REF);
        assertThat(employer.nativeDatatypeIri()).isNull();
        assertThat(employer.path()).isEqualTo(path(segment("employer", "Company")));
        assertThat(employer.path().segments().get(0).targetClass()).isEqualTo(classRef("Company"));
        assertThat(scope.relationships())
                .containsExactly(new Relationship(
                        idOf(iri("employer")),
                        iri("employer"),
                        "employer",
                        new LocalizedText("employer label", "und"),
                        classRef("Company"),
                        Cardinality.MANY,
                        Set.of(V1)));
    }

    @Test
    void everyDatatypeConstantMapsToItsFieldType() {
        Map<Datatype, FieldType> expected = Map.ofEntries(
                entry(Datatype.STRING, FieldType.STRING),
                entry(Datatype.BOOLEAN, FieldType.BOOLEAN),
                entry(Datatype.INTEGER, FieldType.INTEGER),
                entry(Datatype.LONG, FieldType.INTEGER),
                entry(Datatype.DECIMAL, FieldType.DECIMAL),
                entry(Datatype.DOUBLE, FieldType.DECIMAL),
                entry(Datatype.DATE, FieldType.DATE),
                entry(Datatype.TIME, FieldType.TIME),
                entry(Datatype.DATE_TIME, FieldType.DATETIME),
                entry(Datatype.DURATION, FieldType.DURATION),
                entry(Datatype.ANY_URI, FieldType.IRI_REF));
        assertThat(expected).containsOnlyKeys(Datatype.values());

        Datatype[] datatypes = Datatype.values();
        PropertyDefinition[] attributes = Arrays.stream(datatypes)
                .map(datatype -> attribute(datatype.name().toLowerCase(Locale.ROOT), datatype, true, true))
                .toArray(PropertyDefinition[]::new);
        FieldScope scope = resolve(schema(1, concreteType("Person", attributes)), "Person");

        assertThat(propertyFields(scope)).hasSize(datatypes.length);
        for (int i = 0; i < datatypes.length; i++) {
            assertThat(propertyFields(scope).get(i).type())
                    .as(datatypes[i].name())
                    .isEqualTo(expected.get(datatypes[i]));
        }
    }

    @Test
    void cardinalityMapsAtMostOneValueToSingleAndAnythingElseToMany() {
        FieldScope scope = resolve(
                schema(
                        1,
                        concreteType(
                                "Person",
                                attribute(
                                        "optional",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.optional(),
                                        true,
                                        true),
                                attribute(
                                        "required",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.required(),
                                        true,
                                        true),
                                attribute(
                                        "exactlyOne",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.exactly(1),
                                        true,
                                        true),
                                attribute(
                                        "atMostOne",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                        true,
                                        true),
                                attribute(
                                        "range",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.range(0, 5),
                                        true,
                                        true),
                                attribute(
                                        "exactlyZero",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.exactly(0),
                                        true,
                                        true),
                                attribute(
                                        "atMostTwo",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.atMost(2),
                                        true,
                                        true))),
                "Person");

        assertThat(propertyFields(scope))
                .extracting(Field::cardinality)
                .containsExactly(
                        Cardinality.MANY,
                        Cardinality.MANY,
                        Cardinality.SINGLE,
                        Cardinality.SINGLE,
                        Cardinality.MANY,
                        Cardinality.SINGLE,
                        Cardinality.MANY);
    }

    @Test
    void concreteRootCoversItselfAndItsConcreteSubtypesOnly() {
        FieldScope scope = resolve(
                schema(
                        1,
                        concreteType("Root"),
                        subtype("ConcreteSub", false, "Root"),
                        subtype("AbstractSub", true, "Root")),
                "Root");

        assertThat(scope.concreteTypes()).containsExactlyInAnyOrder(classRef("Root"), classRef("ConcreteSub"));
    }

    @Test
    void abstractRootWithNoConcreteSubtypesHasAnEmptyConcreteSet() {
        FieldScope scope =
                resolve(schema(1, type("Root", true, List.of()), subtype("AbstractSub", true, "Root")), "Root");

        assertThat(scope.concreteTypes()).isEmpty();
        assertThat(scope.stamp()).isNotBlank();
    }

    @Test
    void abstractRootCoversConcreteSubtypesReachedThroughAbstractOnes() {
        FieldScope scope = resolve(
                schema(1, type("Root", true, List.of()), subtype("Mid", true, "Root"), subtype("Leaf", false, "Mid")),
                "Root");

        assertThat(scope.concreteTypes()).containsExactly(classRef("Leaf"));
    }

    @Test
    void reachTerminatesOnCyclicSuperTypesAndCollectsOnlyTheConcreteTypesReached() {
        FieldSource source = source(schema(
                1,
                type("A", false, List.of("B")),
                type("B", false, List.of("A")),
                type("C", false, List.of("A")),
                concreteType("Unrelated")));

        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> {
            assertThat(source.resolve(request("A")).concreteTypes())
                    .containsExactlyInAnyOrder(classRef("A"), classRef("B"), classRef("C"));
            // Unrelated reaches no type of the A/B cycle, so its walk must visit the cycle and stop.
            assertThat(source.resolve(request("Unrelated")).concreteTypes()).containsExactly(classRef("Unrelated"));
        });
    }

    @Test
    void rootClassesIncludeAbstractTypesAndAreSortedByIri() {
        FieldSource source =
                source(schema(1, concreteType("Zeta"), type("Alpha", true, List.of()), concreteType("Mid")));

        assertThat(source.rootClasses(TENANT)).containsExactly(classRef("Alpha"), classRef("Mid"), classRef("Zeta"));
    }

    @Test
    void stampIsTheVersionAndConcreteTypesInTheVersionOnlyForm() {
        FieldScope scope = resolve(schema(7, concreteType("Person")), "Person");

        assertThat(scope.stamp()).isEqualTo("7|concreteTypes:" + iri("Person"));
        assertThat(scope.ontologyVersions()).containsExactly(new OntologyVersionRef(7));
    }

    @Test
    void unknownRootThrowsUnknownClass() {
        FieldSource source = source(schema(1, concreteType("Person")));

        assertCode(() -> source.resolve(request("Missing")), FieldErrorCode.UNKNOWN_CLASS);
    }

    @Test
    void pinnedToAnotherVersionThrowsVersionNotFound() {
        FieldSource source = source(schema(2, concreteType("Person")));
        FieldScopeRequest request = request(TENANT, "Person", new VersionPolicy.Pinned(V1), TraversalConfig.defaults());

        assertCode(() -> source.resolve(request), FieldErrorCode.VERSION_NOT_FOUND);
    }

    @Test
    void pinnedToTheActiveVersionResolves() {
        FieldSource source = source(schema(2, concreteType("Person")));
        FieldScopeRequest request = request(TENANT, "Person", new VersionPolicy.Pinned(V2), TraversalConfig.defaults());

        assertThat(source.resolve(request).ontologyVersions()).containsExactly(V2);
    }

    @Test
    void unionAndIntersectionBothResolveAgainstTheActiveSchema() {
        FieldSource source = source(schema(3, concreteType("Person", attribute("name", Datatype.STRING, true, true))));

        for (VersionPolicy policy : List.of(new VersionPolicy.Union(), new VersionPolicy.Intersection())) {
            FieldScope scope = source.resolve(request(TENANT, "Person", policy, TraversalConfig.defaults()));

            assertThat(scope.ontologyVersions()).as(policy.toString()).containsExactly(V3);
            assertThat(propertyFields(scope)).hasSize(1);
            assertThat(propertyFields(scope).get(0).definedInVersions()).containsExactly(V3);
        }
    }

    @Test
    void everyRootScopeEndsWithTheStateField() {
        Field state = StateField.field(Set.of(V1));

        FieldScope person =
                resolve(schema(1, concreteType("Person", attribute("name", Datatype.STRING, true, true))), "Person");
        FieldScope place = resolve(schema(1, concreteType("Place")), "Place");

        assertThat(person.facets()).hasSize(2).endsWith(state);
        assertThat(place.facets()).containsExactly(state);
    }

    @Test
    void aPropertyWithTheStateIriSuppressesTheStateField() {
        AttributeDefinition ownState = new AttributeDefinition(
                StateField.IRI,
                label("state"),
                org.sequeless.ontology.schema.api.Cardinality.optional(),
                true,
                false,
                false,
                false,
                false,
                DisplayHints.none(),
                Datatype.STRING);

        FieldScope scope = resolve(schema(1, concreteType("Task", ownState)), "Task");

        assertThat(scope.facets()).hasSize(1);
        assertThat(scope.facets().get(0).nativeDatatypeIri()).isEqualTo(XSD_STRING);
        assertThat(scope.facets()).doesNotContain(StateField.field(Set.of(V1)));
    }

    @Test
    void describeOfTheStatePathReturnsTheStateField() {
        FieldSource source = source(schema(1, concreteType("Person", attribute("name", Datatype.STRING, true, true))));

        Field field = source.describe(request("Person"), StateField.PATH);

        assertThat(field).isEqualTo(StateField.field(Set.of(V1)));
    }

    @Test
    void describeAnUnknownPathThrowsUnknownPath() {
        FieldSource source = source(schema(1, concreteType("Person", attribute("name", Datatype.STRING, true, true))));

        assertCode(
                () -> source.describe(request("Person"), path(segment("missing", null))), FieldErrorCode.UNKNOWN_PATH);
    }

    @Test
    void describeFollowsRelationshipsToTheTerminalField() {
        FieldSource source = source(schema(
                1,
                concreteType("Person", relationship("employer", "Company")),
                concreteType("Company", attribute("legalName", Datatype.STRING, true, true))));

        Field field =
                source.describe(request("Person"), path(segment("employer", "Company"), segment("legalName", null)));

        assertThat(field.path().asSlugPath()).isEqualTo("employer.legalName");
        assertThat(field.type()).isEqualTo(FieldType.STRING);
    }

    @Test
    void describeThroughAMissingOrScalarSegmentThrowsClassNotReachable() {
        FieldSource source = source(schema(
                1,
                concreteType(
                        "Person", attribute("name", Datatype.STRING, true, true), relationship("employer", "Company")),
                concreteType("Company", attribute("legalName", Datatype.STRING, true, true))));

        assertCode(
                () -> source.describe(
                        request("Person"), path(segment("missing", "Company"), segment("legalName", null))),
                FieldErrorCode.CLASS_NOT_REACHABLE);
        assertCode(
                () -> source.describe(request("Person"), path(segment("name", "Company"), segment("legalName", null))),
                FieldErrorCode.CLASS_NOT_REACHABLE);
    }

    @Test
    void describeOfOneSegmentPathSucceedsUnderMaxDepthOne() {
        FieldSource source = source(schema(1, concreteType("Person", attribute("name", Datatype.STRING, true, true))));

        Field field = source.describe(depthOneRequest(), path(segment("name", null)));

        assertThat(field.type()).isEqualTo(FieldType.STRING);
    }

    @Test
    void describeTerminalHopIsNotCheckedAgainstMaxDepth() {
        FieldSource source = source(schema(
                1,
                concreteType("Person", relationship("employer", "Company")),
                concreteType("Company", attribute("legalName", Datatype.STRING, true, true))));

        Field field =
                source.describe(depthOneRequest(), path(segment("employer", "Company"), segment("legalName", null)));

        assertThat(field.path().asSlugPath()).isEqualTo("employer.legalName");
    }

    @Test
    void describeRejectsANonTerminalHopBeyondMaxDepth() {
        FieldSource source = source(schema(
                1,
                concreteType("Person", relationship("employer", "Company")),
                concreteType("Company", relationship("headquarters", "Place")),
                concreteType("Place", attribute("name", Datatype.STRING, true, true))));

        assertCode(
                () -> source.describe(
                        depthOneRequest(),
                        path(segment("employer", "Company"), segment("headquarters", "Place"), segment("name", null))),
                FieldErrorCode.DEPTH_EXCEEDED);
    }

    @Test
    void describeOfASelfReferencingRelationshipAsTheTerminalSegmentIsNotACycle() {
        FieldSource source = source(schema(1, concreteType("Person", relationship("friend", "Person"))));

        Field field = source.describe(request("Person"), path(segment("friend", "Person")));

        assertThat(field.type()).isEqualTo(FieldType.OBJECT_REF);
    }

    @Test
    void expandAddsTheTargetsFieldsUnderExtendedPathsAndKeepsEverythingElse() {
        FieldSource source = source(schema(
                1,
                concreteType(
                        "Person", attribute("name", Datatype.STRING, true, true), relationship("employer", "Company")),
                concreteType(
                        "Company",
                        attribute("legalName", Datatype.STRING, true, true),
                        relationship("headquarters", "Place")),
                concreteType("Place")));
        FieldScope root = source.resolve(request("Person"));

        FieldScope expanded = source.expand(root, path(segment("employer", "Company")));

        // Company has two properties, so expansion adds two Fields after the root's own.
        assertThat(propertyFields(expanded)).hasSize(propertyFields(root).size() + 2);
        assertThat(propertyFields(expanded).subList(0, propertyFields(root).size()))
                .isEqualTo(propertyFields(root));
        Field legalName = propertyFields(expanded).get(propertyFields(root).size());
        assertThat(legalName.path().asSlugPath()).isEqualTo("employer.legalName");
        assertThat(legalName.type()).isEqualTo(FieldType.STRING);
        Field headquarters = propertyFields(expanded).get(propertyFields(root).size() + 1);
        assertThat(headquarters.path().asSlugPath()).isEqualTo("employer.headquarters");
        assertThat(headquarters.type()).isEqualTo(FieldType.OBJECT_REF);
        assertThat(expanded.relationships()).hasSize(root.relationships().size() + 1);
        assertThat(expanded.relationships()
                        .get(expanded.relationships().size() - 1)
                        .slug())
                .isEqualTo("headquarters");
        assertThat(expanded.stamp()).isEqualTo(root.stamp());
        assertThat(expanded.request()).isEqualTo(root.request());
        assertThat(expanded.concreteTypes()).isEqualTo(root.concreteTypes());
    }

    @Test
    void expandKeepsTheStateField() {
        FieldSource source = source(schema(
                1,
                concreteType(
                        "Person", attribute("name", Datatype.STRING, true, true), relationship("employer", "Company")),
                concreteType("Company", attribute("legalName", Datatype.STRING, true, true))));
        FieldScope root = source.resolve(request("Person"));
        Field state = StateField.field(Set.of(V1));

        FieldScope expanded = source.expand(root, path(segment("employer", "Company")));

        assertThat(expanded.facets()).contains(state);
        assertThat(expanded.facets().indexOf(state)).isEqualTo(root.facets().indexOf(state));
        // The Fields expand adds are appended after the state Field, which keeps its place from resolve.
        assertThat(expanded.facets().indexOf(facetNamed(expanded, "employer.legalName")))
                .isGreaterThan(expanded.facets().indexOf(state));
    }

    @Test
    void expandRejectsARevisitWhenClassesMayNotBeRevisited() {
        FieldSource source = source(schema(1, concreteType("Person", relationship("friend", "Person"))));
        FieldScope scope = source.resolve(request("Person"));

        assertCode(() -> source.expand(scope, path(segment("friend", "Person"))), FieldErrorCode.CYCLE_DETECTED);
    }

    @Test
    void expandRejectsAPathDeeperThanMaxDepth() {
        FieldSource source = source(schema(
                1,
                concreteType("Person", relationship("employer", "Company")),
                concreteType("Company", relationship("owner", "Person"))));
        TraversalConfig maxDepthOne = new TraversalConfig(OptionalInt.of(1), false, StampMode.VERSION_ONLY, false);
        FieldScope scope = source.resolve(request(TENANT, "Person", new VersionPolicy.Union(), maxDepthOne));

        assertCode(
                () -> source.expand(scope, path(segment("employer", "Company"), segment("owner", "Person"))),
                FieldErrorCode.DEPTH_EXCEEDED);
    }

    @Test
    void expandRejectsAScalarOrLiteralSegmentAsUnknownPath() {
        FieldSource source = source(schema(
                1,
                concreteType(
                        "Person", attribute("name", Datatype.STRING, true, true), relationship("employer", "Company")),
                concreteType("Company")));
        FieldScope scope = source.resolve(request("Person"));

        assertCode(() -> source.expand(scope, path(segment("name", null))), FieldErrorCode.UNKNOWN_PATH);
        assertCode(() -> source.expand(scope, path(segment("employer", null))), FieldErrorCode.UNKNOWN_PATH);
    }

    @Test
    void expandRejectsAPinnedVersionThatIsNoLongerActive() {
        AtomicReference<Schema> active = new AtomicReference<>(
                schema(1, concreteType("Person", relationship("employer", "Company")), concreteType("Company")));
        FieldSource source = new SchemaFieldSource(tenant -> active.get());
        FieldScope scope =
                source.resolve(request(TENANT, "Person", new VersionPolicy.Pinned(V1), TraversalConfig.defaults()));

        active.set(schema(2, concreteType("Person", relationship("employer", "Company")), concreteType("Company")));

        assertCode(() -> source.expand(scope, path(segment("employer", "Company"))), FieldErrorCode.VERSION_NOT_FOUND);
    }

    @Test
    void theRequestsTenantSelectsTheSchemaRead() {
        FieldSource source = new SchemaFieldSource(new FakeSchemaSource(Map.of(
                TENANT, schema(1, concreteType("Person")),
                OTHER_TENANT, schema(2, concreteType("Robot")))));

        assertThat(source.rootClasses(OTHER_TENANT)).containsExactly(classRef("Robot"));
        FieldScope scope =
                source.resolve(request(OTHER_TENANT, "Robot", new VersionPolicy.Union(), TraversalConfig.defaults()));
        assertThat(scope.ontologyVersions()).containsExactly(new OntologyVersionRef(2));
    }

    @Test
    void rejectsANullSchemaSource() {
        assertThatNullPointerException().isThrownBy(() -> new SchemaFieldSource(null));
    }

    @Test
    void anAbstractRootCoversTheSortablePropertyOfItsConcreteSubtype() {
        // A property declared only by a subtype is part of the root's scope, and the Q-sort rule applies.
        FieldScope scope = resolve(
                schema(
                        1,
                        type("Work", true, List.of()),
                        type(
                                "Task",
                                false,
                                List.of("Work"),
                                attribute(
                                        "priority",
                                        Datatype.INTEGER,
                                        org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                        true,
                                        true))),
                "Work");

        Field priority = facetNamed(scope, "priority");
        assertThat(priority.type()).isEqualTo(FieldType.INTEGER);
        assertThat(priority.cardinality()).isEqualTo(Cardinality.SINGLE);
        assertThat(priority.capabilities().sortable()).isTrue();
        assertThat(priority.capabilities()).isEqualTo(new Capabilities(true, true, true, true));
        assertThat(priority.conflict()).isEmpty();
        assertThat(scope.concreteTypes()).containsExactly(classRef("Task"));
    }

    @Test
    void theUnionReachesPropertiesAndRelationshipsOfAbstractIntermediateSubtypes() {
        FieldScope scope = resolve(
                schema(
                        1,
                        type("Work", true, List.of()),
                        type("Mid", true, List.of("Work"), attribute("owner", Datatype.STRING, true, true)),
                        type("Leaf", false, List.of("Mid"), relationship("assignee", "Person")),
                        concreteType("Person")),
                "Work");

        assertThat(propertyFields(scope))
                .extracting(field -> field.path().asSlugPath())
                .containsExactlyInAnyOrder("owner", "assignee");
        assertThat(scope.relationships()).extracting(Relationship::slug).containsExactly("assignee");
        assertThat(scope.relationships().get(0).targetClass()).isEqualTo(classRef("Person"));
        assertThat(scope.concreteTypes()).containsExactly(classRef("Leaf"));
    }

    @Test
    void aRootsOwnCopyWinsOverASubtypeCopyWithDifferentFlags() {
        // Root wins: the root declares "status" and a subtype redeclares it with other flags. The root's
        // copy alone is the scope's Field, so the subtype's facet=false does not withhold facet and the root's
        // searchable=false stands. A conjunction over both copies would give (facet false, search false), and
        // first-wins or last-wins would give the other copy's flags; each of those fails this test.
        FieldScope scope = resolve(
                schema(
                        1,
                        type(
                                "Work",
                                true,
                                List.of(),
                                attribute(
                                        "status",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                        true,
                                        false)),
                        type(
                                "Task",
                                false,
                                List.of("Work"),
                                attribute(
                                        "status",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                        false,
                                        true))),
                "Work");

        assertThat(propertyFields(scope)).hasSize(1);
        assertThat(facetNamed(scope, "status").capabilities()).isEqualTo(new Capabilities(true, true, false, true));
    }

    @Test
    void aRootsOwnPropertyStaysSortableWhenASubtypeNarrowsItsCardinality() {
        // Root wins: the root declares "title" as single-valued; a subtype narrows it
        // to exactly one. The root's copy is the Field, so it stays sortable and is not a conflict. Against the
        // any-copy rule, the two cardinalities disagree and the Field would be the unusable conflict Field.
        FieldScope scope = resolve(
                schema(
                        1,
                        type(
                                "Work",
                                true,
                                List.of(),
                                attribute(
                                        "title",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                        true,
                                        true)),
                        type(
                                "Task",
                                false,
                                List.of("Work"),
                                attribute(
                                        "title",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.exactly(1),
                                        true,
                                        true))),
                "Work");

        assertThat(propertyFields(scope)).hasSize(1);
        Field title = facetNamed(scope, "title");
        assertThat(title.capabilities()).isEqualTo(new Capabilities(true, true, true, true));
        assertThat(title.cardinality()).isEqualTo(Cardinality.SINGLE);
        assertThat(title.type()).isEqualTo(FieldType.STRING);
    }

    @Test
    void aRootsOwnRelationshipWinsOverASubtypeRelationshipWithAnotherTarget() {
        FieldSource source = source(schema(
                1,
                type("Work", true, List.of(), relationship("owner", "Person")),
                type("Task", false, List.of("Work"), relationship("owner", "Company")),
                concreteType("Person", attribute("name", Datatype.STRING, true, true)),
                concreteType("Company")));
        FieldScope scope = source.resolve(request("Work"));

        assertThat(scope.relationships()).extracting(Relationship::slug).containsExactly("owner");
        assertThat(scope.relationships().get(0).targetClass()).isEqualTo(classRef("Person"));
        assertThat(facetNamed(scope, "owner").capabilities().filterable()).isTrue();
        FieldScope expanded = source.expand(scope, path(segment("owner", "Person")));
        assertThat(facetNamed(expanded, "owner.name").type()).isEqualTo(FieldType.STRING);
    }

    @Test
    void siblingsWithIdenticalDefinitionsOfAnAbsentPropertyShareOneUsableField() {
        FieldScope scope = resolve(
                schema(
                        1,
                        type("Work", true, List.of()),
                        type(
                                "A",
                                false,
                                List.of("Work"),
                                attribute(
                                        "status",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                        true,
                                        true)),
                        type(
                                "B",
                                false,
                                List.of("Work"),
                                attribute(
                                        "status",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                        true,
                                        true))),
                "Work");

        assertThat(propertyFields(scope)).hasSize(1);
        Field status = facetNamed(scope, "status");
        assertThat(status.capabilities()).isEqualTo(new Capabilities(true, true, true, true));
        assertThat(status.conflict()).isEmpty();
    }

    @Test
    void subtypesThatDifferOnlyInTheirMinimumCardinalityAreAConflict() {
        // exactly(1) and atMost(1) share max 1, so a rule that compared only max would call the property sortable.
        FieldScope scope = resolve(
                schema(
                        1,
                        type("Work", true, List.of()),
                        type(
                                "A",
                                false,
                                List.of("Work"),
                                attribute(
                                        "status",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.exactly(1),
                                        true,
                                        true)),
                        type(
                                "B",
                                false,
                                List.of("Work"),
                                attribute(
                                        "status",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                        true,
                                        true))),
                "Work");

        assertThat(propertyFields(scope)).hasSize(1);
        Field status = facetNamed(scope, "status");
        assertThat(status.capabilities()).isEqualTo(new Capabilities(false, false, false, false));
        assertThat(status.type()).isEqualTo(FieldType.UNKNOWN);
        assertThat(status.cardinality()).isEqualTo(Cardinality.MANY);
        assertThat(status.path().segments().get(0).targetClass()).isNull();
    }

    @Test
    void relationshipsSharingATargetButNotACardinalityAreNotWalkable() {
        FieldSource source = source(schema(
                1,
                type("Work", true, List.of()),
                type("A", false, List.of("Work"), relationship("owner", "Person")),
                type(
                        "B",
                        false,
                        List.of("Work"),
                        relationship("owner", "Person", org.sequeless.ontology.schema.api.Cardinality.atMost(1))),
                concreteType("Person")));
        FieldScope scope = source.resolve(request("Work"));

        assertThat(scope.relationships()).isEmpty();
        assertThat(facetNamed(scope, "owner").capabilities()).isEqualTo(new Capabilities(false, false, false, false));
        assertCode(() -> source.expand(scope, path(segment("owner", "Person"))), FieldErrorCode.CLASS_NOT_REACHABLE);
    }

    @Test
    void aConcreteRootCoversItsOwnPropertiesAndTheUnionWithItsConcreteSubtype() {
        FieldScope scope = resolve(
                schema(
                        1,
                        concreteType("Person", attribute("name", Datatype.STRING, true, true)),
                        type("Student", false, List.of("Person"), attribute("school", Datatype.STRING, true, true))),
                "Person");

        assertThat(propertyFields(scope))
                .extracting(field -> field.path().asSlugPath())
                .containsExactlyInAnyOrder("name", "school");
        assertThat(scope.concreteTypes()).containsExactlyInAnyOrder(classRef("Person"), classRef("Student"));
    }

    @Test
    void describeOfASingleTypeRelationshipKeepsTheCallersPath() {
        // origin/main returns the caller's path; the schema's canonical path would carry the target class.
        FieldSource source = source(schema(1, concreteType("Person", relationship("friend", "Person"))));

        Field field = source.describe(request("Person"), path(segment("friend", null)));

        assertThat(field.path()).isEqualTo(path(segment("friend", null)));
        assertThat(field.path().segments().get(0).targetClass()).isNull();
    }

    @Test
    void subtypesThatDisagreeOnCardinalityGiveAnUnusableFieldAndPickNoneOfTheirDefinitions() {
        // Conflict rule: A says atMost(1) (sortable), B says unbounded. Neither wins.
        FieldScope scope = resolve(
                schema(
                        1,
                        type("Work", true, List.of()),
                        type(
                                "A",
                                false,
                                List.of("Work"),
                                attribute(
                                        "status",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                        true,
                                        true)),
                        type(
                                "B",
                                false,
                                List.of("Work"),
                                attribute(
                                        "status",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.optional(),
                                        true,
                                        true))),
                "Work");

        assertThat(propertyFields(scope)).hasSize(1);
        Field status = facetNamed(scope, "status");
        assertThat(status.capabilities()).isEqualTo(new Capabilities(false, false, false, false));
        assertThat(status.capabilities().sortable()).isFalse();
        assertThat(status.type()).isEqualTo(FieldType.UNKNOWN);
        assertThat(status.cardinality()).isEqualTo(Cardinality.MANY);
        assertThat(status.nativeDatatypeIri()).isNull();
        assertThat(status.path().segments().get(0).targetClass()).isNull();
        assertThat(status.conflict()).isEmpty();
    }

    @Test
    void subtypesThatDisagreeOnDatatypeGiveAnUnusableFieldEvenWhenCardinalityAgrees() {
        FieldScope scope = resolve(
                schema(
                        1,
                        type("Work", true, List.of()),
                        type(
                                "A",
                                false,
                                List.of("Work"),
                                attribute(
                                        "code",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                        true,
                                        true)),
                        type(
                                "B",
                                false,
                                List.of("Work"),
                                attribute(
                                        "code",
                                        Datatype.INTEGER,
                                        org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                        true,
                                        true))),
                "Work");

        Field code = facetNamed(scope, "code");
        assertThat(code.capabilities()).isEqualTo(new Capabilities(false, false, false, false));
        assertThat(code.type()).isEqualTo(FieldType.UNKNOWN);
    }

    @Test
    void anAttributeAndARelationshipSharingAnIriConflictAndTheRelationshipIsNotWalkable() {
        FieldScope scope = resolve(
                schema(
                        1,
                        type("Work", true, List.of()),
                        type(
                                "A",
                                false,
                                List.of("Work"),
                                attribute(
                                        "owner",
                                        Datatype.STRING,
                                        org.sequeless.ontology.schema.api.Cardinality.optional(),
                                        true,
                                        true)),
                        type("B", false, List.of("Work"), relationship("owner", "Person")),
                        concreteType("Person")),
                "Work");

        assertThat(propertyFields(scope)).hasSize(1);
        assertThat(facetNamed(scope, "owner").capabilities()).isEqualTo(new Capabilities(false, false, false, false));
        assertThat(scope.relationships()).isEmpty();
    }

    @Test
    void relationshipsWithDifferentTargetsConflictAndNeitherTargetIsWalked() {
        FieldScope scope = resolve(
                schema(
                        1,
                        type("Work", true, List.of()),
                        type("A", false, List.of("Work"), relationship("owner", "Person")),
                        type("B", false, List.of("Work"), relationship("owner", "Company")),
                        concreteType("Person"),
                        concreteType("Company")),
                "Work");

        assertThat(propertyFields(scope)).hasSize(1);
        Field owner = facetNamed(scope, "owner");
        assertThat(owner.capabilities()).isEqualTo(new Capabilities(false, false, false, false));
        assertThat(owner.path().segments().get(0).targetClass()).isNull();
        assertThat(scope.relationships()).isEmpty();
    }

    @Test
    void describeOfASubtypeOnlyPropertyRootedAtAnAbstractSupertypeReturnsItsField() {
        FieldSource source = source(schema(
                1,
                type("Work", true, List.of()),
                type(
                        "Task",
                        false,
                        List.of("Work"),
                        attribute(
                                "priority",
                                Datatype.INTEGER,
                                org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                true,
                                true))));

        Field field = source.describe(request("Work"), path(segment("priority", null)));

        assertThat(field.type()).isEqualTo(FieldType.INTEGER);
        assertThat(field.capabilities()).isEqualTo(new Capabilities(true, true, true, true));
    }

    @Test
    void describeAndResolveReturnEqualFieldsForAnAgreeingPropertyAndForASubtypeOnlyProperty() {
        FieldSource source = source(schema(
                1,
                type(
                        "Work",
                        true,
                        List.of(),
                        attribute(
                                "status",
                                Datatype.STRING,
                                org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                true,
                                true)),
                type(
                        "Task",
                        false,
                        List.of("Work"),
                        attribute(
                                "status",
                                Datatype.STRING,
                                org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                true,
                                true),
                        attribute(
                                "priority",
                                Datatype.INTEGER,
                                org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                true,
                                true))));
        FieldScope scope = source.resolve(request("Work"));

        assertThat(source.describe(request("Work"), path(segment("status", null))))
                .isEqualTo(facetNamed(scope, "status"));
        assertThat(source.describe(request("Work"), path(segment("priority", null))))
                .isEqualTo(facetNamed(scope, "priority"));
    }

    @Test
    void describeWalksASubtypeOnlyRelationshipAtTheRootHop() {
        FieldSource source = source(schema(
                1,
                type("Work", true, List.of()),
                type("Task", false, List.of("Work"), relationship("assignee", "Person")),
                concreteType("Person", attribute("name", Datatype.STRING, true, true))));

        Field field = source.describe(request("Work"), path(segment("assignee", "Person"), segment("name", null)));

        assertThat(field.path().asSlugPath()).isEqualTo("assignee.name");
        assertThat(field.type()).isEqualTo(FieldType.STRING);
    }

    @Test
    void describeOfADisagreeingPropertyIsRefusedAndPicksNoDefinition() {
        // Same conflict as subtypesThatDisagreeOnCardinality...: describe must not hand back either definition.
        FieldSource source = source(schema(
                1,
                type("Work", true, List.of()),
                type(
                        "A",
                        false,
                        List.of("Work"),
                        attribute(
                                "status",
                                Datatype.STRING,
                                org.sequeless.ontology.schema.api.Cardinality.atMost(1),
                                true,
                                true)),
                type(
                        "B",
                        false,
                        List.of("Work"),
                        attribute(
                                "status",
                                Datatype.STRING,
                                org.sequeless.ontology.schema.api.Cardinality.optional(),
                                true,
                                true))));

        assertCode(
                () -> source.describe(request("Work"), path(segment("status", null))),
                FieldErrorCode.PATH_NOT_FILTERABLE);
    }

    @Test
    void aDisagreeingRelationshipIsNotWalkedAtTheRootHop() {
        FieldSource source = source(schema(
                1,
                type("Work", true, List.of()),
                type("A", false, List.of("Work"), relationship("owner", "Person")),
                type("B", false, List.of("Work"), relationship("owner", "Company")),
                concreteType("Person", attribute("name", Datatype.STRING, true, true)),
                concreteType("Company", attribute("name", Datatype.STRING, true, true))));

        assertCode(
                () -> source.describe(request("Work"), path(segment("owner", "Person"), segment("name", null))),
                FieldErrorCode.CLASS_NOT_REACHABLE);
    }

    @Test
    void expandFromAnAbstractRootWalksASubtypeOnlyRelationship() {
        FieldSource source = source(schema(
                1,
                type("Work", true, List.of()),
                type("Task", false, List.of("Work"), relationship("assignee", "Person")),
                concreteType("Person", attribute("name", Datatype.STRING, true, true))));
        FieldScope root = source.resolve(request("Work"));

        FieldScope expanded = source.expand(root, path(segment("assignee", "Person")));

        assertThat(propertyFields(expanded)).hasSize(propertyFields(root).size() + 1);
        assertThat(facetNamed(expanded, "assignee.name").type()).isEqualTo(FieldType.STRING);
    }

    @Test
    void expandThroughADisagreeingRelationshipAtTheRootHopIsRefusedAndPicksNoTarget() {
        FieldSource source = source(schema(
                1,
                type("Work", true, List.of()),
                type("A", false, List.of("Work"), relationship("owner", "Person")),
                type("B", false, List.of("Work"), relationship("owner", "Company")),
                concreteType("Person", attribute("name", Datatype.STRING, true, true)),
                concreteType("Company", attribute("name", Datatype.STRING, true, true))));
        FieldScope root = source.resolve(request("Work"));

        assertCode(() -> source.expand(root, path(segment("owner", "Person"))), FieldErrorCode.CLASS_NOT_REACHABLE);
        assertCode(() -> source.expand(root, path(segment("owner", "Company"))), FieldErrorCode.CLASS_NOT_REACHABLE);
    }

    @Test
    void expandFromTheRootRefusesACallerTargetThatDiffersFromTheEdgeTargetAndWalksNothing() {
        FieldSource source = source(schema(
                1,
                type("Work", true, List.of(), relationship("owner", "Person")),
                concreteType("Person", attribute("name", Datatype.STRING, true, true)),
                concreteType("Company", attribute("legalName", Datatype.STRING, true, true))));
        FieldScope root = source.resolve(request("Work"));

        // The edge goes to Person. A caller naming Company is refused; without the comparison the walk would enter
        // Person and return a scope, and this assertion would fail.
        assertCode(() -> source.expand(root, path(segment("owner", "Company"))), FieldErrorCode.CLASS_NOT_REACHABLE);
        // The matching target still walks.
        FieldScope expanded = source.expand(root, path(segment("owner", "Person")));
        assertThat(facetNamed(expanded, "owner.name").type()).isEqualTo(FieldType.STRING);
    }

    @Test
    void describeOfARootHopRefusesACallerTargetThatDiffersFromTheEdgeTarget() {
        FieldSource source = source(schema(
                1,
                type("Work", true, List.of(), relationship("owner", "Person")),
                concreteType("Person", attribute("name", Datatype.STRING, true, true)),
                concreteType("Company", attribute("legalName", Datatype.STRING, true, true))));

        assertCode(
                () -> source.describe(request("Work"), path(segment("owner", "Company"), segment("name", null))),
                FieldErrorCode.CLASS_NOT_REACHABLE);
        Field field = source.describe(request("Work"), path(segment("owner", "Person"), segment("name", null)));
        assertThat(field.path().asSlugPath()).isEqualTo("owner.name");
    }

    private static FieldSource source(Schema schema) {
        return new SchemaFieldSource(new FakeSchemaSource(Map.of(TENANT, schema)));
    }

    private static Field facetNamed(FieldScope scope, String slug) {
        return scope.facets().stream()
                .filter(field -> field.path().asSlugPath().equals(slug))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no facet named " + slug + " in " + scope.facets()));
    }

    /** The facets of a scope without the state Field, for assertions about the root's properties. */
    private static List<Field> propertyFields(FieldScope scope) {
        return scope.facets().stream()
                .filter(field -> !StateField.isState(field.path()))
                .toList();
    }

    /** A request for {@code Person} that may hop once, with the revisit guard on, so only depth is in play. */
    private static FieldScopeRequest depthOneRequest() {
        return request(
                TENANT,
                "Person",
                new VersionPolicy.Union(),
                new TraversalConfig(OptionalInt.of(1), true, StampMode.VERSION_ONLY, false));
    }

    private static FieldScope resolve(Schema schema, String rootLocalName) {
        return source(schema).resolve(request(rootLocalName));
    }

    /** A facet of the given cardinality (single-valued or unbounded) with an explicit {@code sq:sortable} hint. */
    private static AttributeDefinition hintedAttribute(String localName, boolean singleValued, boolean sortable) {
        org.sequeless.ontology.schema.api.Cardinality cardinality = singleValued
                ? org.sequeless.ontology.schema.api.Cardinality.exactly(1)
                : org.sequeless.ontology.schema.api.Cardinality.optional();
        return new AttributeDefinition(
                iri(localName),
                label(localName),
                cardinality,
                true,
                false,
                false,
                false,
                false,
                DisplayHints.none(),
                Datatype.INTEGER,
                true,
                sortable);
    }

    /** Two agreeing subtypes of {@code Work} that both declare {@code status}, each with its own sort hint. */
    private static FieldScope sortHintConflict(boolean hintA, boolean hintB) {
        return resolve(
                schema(
                        1,
                        type("Work", true, List.of()),
                        type("A", false, List.of("Work"), hintedAttribute("status", true, hintA)),
                        type("B", false, List.of("Work"), hintedAttribute("status", true, hintB))),
                "Work");
    }

    /** A single-valued facet with an explicit {@code sq:filterable} hint and an asserted {@code sq:sortable} false. */
    private static AttributeDefinition filterableAttribute(String localName, boolean filterable) {
        return new AttributeDefinition(
                iri(localName),
                label(localName),
                org.sequeless.ontology.schema.api.Cardinality.exactly(1),
                true,
                false,
                false,
                false,
                false,
                DisplayHints.none(),
                Datatype.INTEGER,
                filterable,
                false);
    }

    /** Two agreeing subtypes of {@code Work} that both declare {@code status}, each with its own filter hint. */
    private static FieldScope filterableConflict(boolean hintA, boolean hintB) {
        return resolve(
                schema(
                        1,
                        type("Work", true, List.of()),
                        type("A", false, List.of("Work"), filterableAttribute("status", hintA)),
                        type("B", false, List.of("Work"), filterableAttribute("status", hintB))),
                "Work");
    }

    private static void assertCode(ThrowingCallable call, FieldErrorCode code) {
        assertThatThrownBy(call)
                .isInstanceOfSatisfying(
                        FieldResolutionException.class,
                        error -> assertThat(error.code()).isEqualTo(code));
    }
}
