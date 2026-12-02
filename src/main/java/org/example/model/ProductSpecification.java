package org.example.model;

import java.util.Objects;

/**
 * A composable predicate over {@link Product} instances.
 *
 * <p>Specifications are the extension point for catalog filtering: new criteria are added as new
 * implementations (or factories) without touching the catalog service (OCP).</p>
 */
@FunctionalInterface
public interface ProductSpecification {

    boolean isSatisfiedBy(Product product);

    default ProductSpecification and(ProductSpecification other) {
        Objects.requireNonNull(other, "Other specification cannot be null.");
        return product -> this.isSatisfiedBy(product) && other.isSatisfiedBy(product);
    }
}
