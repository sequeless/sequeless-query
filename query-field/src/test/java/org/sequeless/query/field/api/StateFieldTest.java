package org.sequeless.query.field.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class StateFieldTest {

    private static final OntologyVersionRef V1 = new OntologyVersionRef(1);

    @Test
    void keyEqualsTheEncodedPathOfTheStateField() {
        String encoded =
                StateField.PATH.segments().stream().map(PathSegment::iri).collect(Collectors.joining("|"));

        assertThat(StateField.KEY).isEqualTo(encoded);
        assertThat(StateField.KEY).isEqualTo(StateField.IRI);
    }

    @Test
    void pathHasOneSegmentWithNoTargetClass() {
        assertThat(StateField.PATH.segments()).hasSize(1);
        PathSegment segment = StateField.PATH.segments().get(0);

        assertThat(segment.propertyId())
                .isEqualTo(UUID.nameUUIDFromBytes(StateField.IRI.getBytes(StandardCharsets.UTF_8)));
        assertThat(segment.iri()).isEqualTo(StateField.IRI);
        assertThat(segment.slug()).isEqualTo("state");
        assertThat(segment.targetClass()).isNull();
    }

    @Test
    void fieldIsFilterableFacetableAndSortableButNotSearchable() {
        Field field = StateField.field(Set.of(V1));

        assertThat(field.capabilities()).isEqualTo(new Capabilities(true, true, false, true));
        assertThat(field.capabilities().filterable()).isTrue();
        assertThat(field.capabilities().facetable()).isTrue();
        assertThat(field.capabilities().searchable()).isFalse();
        assertThat(field.capabilities().sortable()).isTrue();
    }

    @Test
    void fieldIsAStringWithSingleCardinality() {
        Field field = StateField.field(Set.of(V1));

        assertThat(field.path()).isEqualTo(StateField.PATH);
        assertThat(field.type()).isEqualTo(FieldType.STRING);
        assertThat(field.cardinality()).isEqualTo(Cardinality.SINGLE);
        assertThat(field.nativeDatatypeIri()).isNull();
        assertThat(field.label()).isEqualTo(new LocalizedText("State", "en"));
        assertThat(field.conceptScheme()).isEmpty();
        assertThat(field.restriction()).isEqualTo(OperatorRestriction.unrestricted());
        assertThat(field.inference()).isEqualTo(InferenceSupport.ASSERTED_ONLY);
        assertThat(field.definedInVersions()).containsExactly(V1);
        assertThat(field.conflict()).isEmpty();
    }

    @Test
    void fieldRejectsAnEmptyVersionSet() {
        assertThatThrownBy(() -> StateField.field(Set.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("definedInVersions");
    }

    @Test
    void isStateIsFalseForAPropertyPath() {
        UUID statusId = UUID.nameUUIDFromBytes("urn:ont:property:Task.status".getBytes(StandardCharsets.UTF_8));
        FieldPath statusPath =
                new FieldPath(List.of(new PathSegment(statusId, "urn:ont:property:Task.status", "status", null)));

        assertThat(StateField.isState(StateField.PATH)).isTrue();
        assertThat(StateField.isState(statusPath)).isFalse();
    }
}
