package org.sequeless.query.field.api;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * The lifecycle state of an object, as a {@link Field} in the scope of a root class.
 *
 * <p>The state Field is not a property of the ontology. Its values are state IRIs, as stored in the state column of
 * the object row, and it is filterable, facetable and sortable, but not searchable. Every root scope carries it unless
 * a property already uses {@link #IRI}; types with no state machine have no state value.
 *
 * <p>The IRI is also the registry key: a one-segment path encodes to its own IRI.
 */
public final class StateField {

    /** The IRI of the state Field, which is also the key it is registered under. */
    public static final String IRI = "https://sequeless.dev/ns/query#state";

    /** The registry key of the state Field, the encoded form of {@link #PATH}. */
    public static final String KEY = IRI;

    /** The one-segment path of the state Field, with no target class. */
    public static final FieldPath PATH = new FieldPath(
            List.of(new PathSegment(UUID.nameUUIDFromBytes(IRI.getBytes(StandardCharsets.UTF_8)), IRI, "state", null)));

    private StateField() {}

    /**
     * Whether {@code path} is the path of the state Field.
     *
     * @param path the path to test; never {@code null}
     * @return {@code true} when {@code path} equals {@link #PATH}
     */
    public static boolean isState(FieldPath path) {
        return path.equals(PATH);
    }

    /**
     * Builds the state Field as defined in the given ontology versions.
     *
     * @param versions the ontology versions that define the state Field; never {@code null} and never empty
     * @return the state Field
     * @throws IllegalArgumentException if {@code versions} is empty
     */
    public static Field field(Set<OntologyVersionRef> versions) {
        return new Field(
                PATH,
                FieldType.STRING,
                null,
                Cardinality.SINGLE,
                new Capabilities(true, true, false, true),
                new LocalizedText("State", "en"),
                new LocalizedText("The lifecycle state of the object, as a state IRI.", "en"),
                Optional.empty(),
                OperatorRestriction.unrestricted(),
                InferenceSupport.ASSERTED_ONLY,
                versions,
                Optional.empty());
    }
}
