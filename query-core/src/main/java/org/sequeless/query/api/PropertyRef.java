package org.sequeless.query.api;

import java.util.Objects;

/**
 * The IRI of a property, as a key of an object view's {@code properties}. A property key is one
 * IRI. A traversal key is never a {@code PropertyRef}: it is the {@code |}-joined encoding.
 *
 * <p>This record is kept on purpose beside the store-core record {@code
 * org.sequeless.spi.object.PropertyRef}. The host bridges the two at the boundary, in {@code
 * ObjectViewMapper} of the prototype's {@code sequeless-app}. The decision is recorded in
 * sequeless-build issue #78, closed as not planned: keep both records.
 *
 * @param iri the property IRI; never {@code null} or blank
 */
public record PropertyRef(String iri) {

    /**
     * Validates {@code iri} is present and not blank.
     *
     * <p>A null IRI throws NullPointerException, where the prototype threw IllegalArgumentException; the null check is the repository's convention.
     *
     * @throws NullPointerException if iri is null
     * @throws IllegalArgumentException if iri is blank
     */
    public PropertyRef {
        Objects.requireNonNull(iri, "iri must not be null");
        if (iri.isBlank()) {
            throw new IllegalArgumentException("iri must not be blank");
        }
    }
}
