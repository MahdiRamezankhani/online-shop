package org.example.model;

/**
 * Factory for the primitive product specifications used by {@link ProductFilter}.
 */
public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static ProductSpecification alwaysTrue() {
        return product -> true;
    }

    public static ProductSpecification category(String categoryId) {
        return product -> product.getCategory() != null
                && product.getCategory().getId().equals(categoryId);
    }

    public static ProductSpecification minPrice(double minPrice) {
        return product -> product.getPrice() >= minPrice;
    }

    public static ProductSpecification maxPrice(double maxPrice) {
        return product -> product.getPrice() <= maxPrice;
    }

    public static ProductSpecification brand(String brand) {
        String normalized = brand.trim();
        return product -> product.getBrand().equalsIgnoreCase(normalized);
    }

    public static ProductSpecification minRating(int minRating) {
        return product -> product.getAverageRating() >= minRating;
    }

    public static ProductSpecification inStock() {
        return product -> product.getStockQuantity() > 0;
    }
}
