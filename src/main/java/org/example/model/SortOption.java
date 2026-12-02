package org.example.model;

import java.util.Comparator;

/**
 * Supported product sort orders.
 *
 * <p>Each constant owns the comparator that implements it. Adding a new sort order only requires
 * adding a constant here; {@code ProductCatalogService} never needs to change (OCP).</p>
 */
public enum SortOption {
    CHEAPEST(Comparator.comparingDouble(Product::getPrice)),
    MOST_EXPENSIVE(Comparator.comparingDouble(Product::getPrice).reversed()),
    NEWEST(Comparator.comparing((Product product) -> product.getCreatedAt()).reversed()),
    MOST_POPULAR(Comparator.comparingInt(Product::getSalesCount).reversed()),
    HIGHEST_RATED(Comparator.comparingDouble(Product::getAverageRating).reversed());

    private final Comparator<Product> comparator;

    SortOption(Comparator<Product> comparator) {
        this.comparator = comparator;
    }

    public Comparator<Product> comparator() {
        return comparator;
    }
}
