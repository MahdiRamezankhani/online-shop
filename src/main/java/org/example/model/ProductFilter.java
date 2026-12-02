package org.example.model;

public final class ProductFilter {
    private final String categoryId;
    private final Double minPrice;
    private final Double maxPrice;
    private final String brand;
    private final Integer minRating;
    private final boolean onlyInStock;

    public ProductFilter(String categoryId, Double minPrice, Double maxPrice,
                         String brand, Integer minRating, boolean onlyInStock) {
        if (minPrice != null && minPrice < 0) {
            throw new IllegalArgumentException("Minimum price cannot be negative.");
        }
        if (maxPrice != null && maxPrice < 0) {
            throw new IllegalArgumentException("Maximum price cannot be negative.");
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
}
