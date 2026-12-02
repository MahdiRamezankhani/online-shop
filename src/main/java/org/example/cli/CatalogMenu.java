package org.example.cli;

import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.SortOption;
import org.example.service.CategoryService;
import org.example.service.ProductCatalog;
import org.example.service.ReviewService;

import java.util.List;

/**
 * Product browsing, search, filtering and sorting menu.
 */
public class CatalogMenu {

    private final ProductCatalog productCatalog;
    private final CategoryService categoryService;
    private final ReviewService reviewService;
    private final ConsoleIO io;

    public CatalogMenu(ProductCatalog productCatalog, CategoryService categoryService,
                       ReviewService reviewService, ConsoleIO io) {
        this.productCatalog = productCatalog;
        this.categoryService = categoryService;
        this.reviewService = reviewService;
        this.io = io;
    }

    public void show() {
        io.println("1. View Products  2. Product Details  3. Search  4. Filter  5. Sort  6. View Categories  7. Products by Category");
        String sub = io.readTrimmed();
        switch (sub) {
            case "1" -> io.println(ProductFormatter.formatList(productCatalog.getActiveProducts()));
            case "2" -> showProductDetails();
            case "3" -> search();
            case "4" -> filter();
            case "5" -> sort();
            case "6" -> categoryService.getActiveCategories()
                    .forEach(category -> io.printf("[%s] %s - %s%n",
                            category.getId(), category.getName(), category.getDescription()));
            case "7" -> showProductsByCategory();
            default -> io.println("Invalid sub-option.");
        }
    }

    private void showProductDetails() {
        String productId = io.readTrimmed("Product ID: ");
        Product product = productCatalog.getProductDetailsForCustomer(productId);
        io.println(ProductFormatter.formatDetail(product));
        List<String> reviews = reviewService.getPublicReviewsForProduct(product.getId());
        if (!reviews.isEmpty()) {
            io.println("Customer Reviews:");
            reviews.forEach(review -> io.println("  * " + review));
        }
    }

    private void search() {
        String query = io.readLine("Search query (max 100 chars): ");
        List<Product> results = productCatalog.searchProducts(query);
        if (results.isEmpty()) {
            io.println("No matching products found.");
        } else {
            io.println(ProductFormatter.formatList(results));
        }
    }

    private void filter() {
        String categoryId = io.readTrimmed("Category ID (or leave blank): ");
        String minPriceText = io.readTrimmed("Min Price (or leave blank): ");
        String maxPriceText = io.readTrimmed("Max Price (or leave blank): ");
        String brand = io.readTrimmed("Brand (or leave blank): ");
        String minRatingText = io.readTrimmed("Min Rating 1-5 (or leave blank): ");
        boolean onlyInStock = io.readYesNo("Only in-stock products? (y/n): ");

        Double minPrice = minPriceText.isEmpty() ? null : Double.parseDouble(minPriceText);
        Double maxPrice = maxPriceText.isEmpty() ? null : Double.parseDouble(maxPriceText);
        Integer minRating = minRatingText.isEmpty() ? null : Integer.parseInt(minRatingText);
        ProductFilter filter = new ProductFilter(
                categoryId.isEmpty() ? null : categoryId,
                minPrice,
                maxPrice,
                brand.isEmpty() ? null : brand,
                minRating,
                onlyInStock
        );
        io.println(ProductFormatter.formatList(productCatalog.filterProducts(filter)));
    }

    private void sort() {
        io.println("Sort by: 1.CHEAPEST  2.MOST_EXPENSIVE  3.NEWEST  4.MOST_POPULAR  5.HIGHEST_RATED");
        int index = io.readInt("") - 1;
        if (index < 0 || index >= SortOption.values().length) {
            throw new IllegalArgumentException("Selected sort option is not valid.");
        }
        SortOption option = SortOption.values()[index];
        io.println(ProductFormatter.formatList(
                productCatalog.sortProducts(productCatalog.getActiveProducts(), option)));
    }

    private void showProductsByCategory() {
        String categoryId = io.readTrimmed("Category ID: ");
        List<Product> products = productCatalog.getProductsByCategory(categoryId);
        if (products.isEmpty()) {
            io.println("No active products found in this category.");
        } else {
            io.println(ProductFormatter.formatList(products));
        }
    }
}
