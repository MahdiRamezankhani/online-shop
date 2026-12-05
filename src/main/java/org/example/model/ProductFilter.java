package org.example.model;

import java.util.Objects;

/**
 * Immutable multi-criteria product filter supplied by the presentation layer.
 *
 * <p>The filter is translated into a composed {@link ProductSpecification}, so the catalog service
 * only evaluates a predicate and never enumerates filter fields itself.</p>
 */
public final class ProductFilter {
    private final String categoryId;
    private final Double minPrice;
    private final Double maxPrice;
    private final String brand;
    private final Integer minRating;
    private final boolean onlyInStock;

    public ProductFilter(String categoryId, Double minPrice, Double maxPrice,
                         String brand, Integer minRating, boolean onlyInStock) {
        if (minPrice != null && (!Double.isFinite(minPrice) || minPrice < 0)) {
            throw new IllegalArgumentException("Minimum price must be a finite, non-negative value.");
        }
        if (maxPrice != null && (!Double.isFinite(maxPrice) || maxPrice < 0)) {
            throw new IllegalArgumentException("Maximum price must be a finite, non-negative value.");
        }
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new IllegalArgumentException("Minimum price cannot be greater than maximum price.");
        }
        if (minRating != null && (minRating < 1 || minRating > 5)) {
            throw new IllegalArgumentException("Filter rating must be between 1 and 5.");
        }
        this.categoryId = categoryId;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.brand = brand;
        this.minRating = minRating;
        this.onlyInStock = onlyInStock;
    }

    public ProductSpecification toSpecification() {
        ProductSpecification specification = ProductSpecifications.alwaysTrue();
        if (categoryId != null && !categoryId.isBlank()) {
            specification = specification.and(ProductSpecifications.category(categoryId));
        }
        if (minPrice != null) {
            specification = specification.and(ProductSpecifications.minPrice(minPrice));
        }
        if (maxPrice != null) {
            specification = specification.and(ProductSpecifications.maxPrice(maxPrice));
        }
        if (brand != null && !brand.isBlank()) {
            specification = specification.and(ProductSpecifications.brand(brand));
        }
        if (minRating != null) {
            specification = specification.and(ProductSpecifications.minRating(minRating));
        }
        if (onlyInStock) {
            specification = specification.and(ProductSpecifications.inStock());
        }
        return specification;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public Double getMinPrice() {
        return minPrice;
    }

    public Double getMaxPrice() {
        return maxPrice;
    }

    public String getBrand() {
        return brand;
    }

    public Integer getMinRating() {
        return minRating;
    }

    public boolean isOnlyInStock() {
        return onlyInStock;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProductFilter that)) {
            return false;
        }
        return onlyInStock == that.onlyInStock
                && Objects.equals(categoryId, that.categoryId)
                && Objects.equals(minPrice, that.minPrice)
                && Objects.equals(maxPrice, that.maxPrice)
                && Objects.equals(brand, that.brand)
                && Objects.equals(minRating, that.minRating);
    }

    @Override
    public int hashCode() {
        return Objects.hash(categoryId, minPrice, maxPrice, brand, minRating, onlyInStock);
    }
}
