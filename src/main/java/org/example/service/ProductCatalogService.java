package org.example.service;

import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.ProductSpecification;
import org.example.model.SortOption;
import org.example.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Read-side product catalog: browsing, search, filtering and sorting.
 *
 * <p>Mutation concerns (creation, editing, stock) live in dedicated services. Filtering delegates
 * to a composed {@link ProductSpecification}; sorting delegates to {@link SortOption#comparator()}.
 * Both extension points remove the need to modify this class for new criteria or sort orders.</p>
 */
public class ProductCatalogService implements ProductCatalog {

    private static final int MAX_SEARCH_LENGTH = 100;

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductCatalogService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    @Override
    public List<Product> getActiveProducts() {
        return productRepository.findAll().stream()
                .filter(Product::isActive)
                .collect(Collectors.toList());
    }

    @Override
    public Product getProductDetailsForCustomer(String productId) {
        Product product = requireProduct(productId);
        if (!product.isActive()) {
            throw new IllegalStateException("This product is currently inactive and cannot be purchased.");
        }
        return product;
    }

    @Override
    public Product requireProduct(String productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product does not exist with ID: " + productId));
    }

    @Override
    public List<Product> searchProducts(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search query cannot be empty.");
        }
        if (query.trim().length() > MAX_SEARCH_LENGTH) {
            throw new IllegalArgumentException("Search query cannot exceed " + MAX_SEARCH_LENGTH + " characters.");
        }
        String normalized = query.trim().toLowerCase();
        return getActiveProducts().stream()
                .filter(product -> product.getName().toLowerCase().contains(normalized)
                        || product.getDescription().toLowerCase().contains(normalized)
                        || product.getBrand().toLowerCase().contains(normalized))
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> filterProducts(ProductFilter filter) {
        if (filter.getCategoryId() != null && !filter.getCategoryId().isBlank()) {
            categoryService.getCategoryById(filter.getCategoryId());
        }
        ProductSpecification specification = filter.toSpecification();
        return getActiveProducts().stream()
                .filter(specification::isSatisfiedBy)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> sortProducts(List<Product> sourceProducts, SortOption sortOption) {
        if (sortOption == null) {
            throw new IllegalArgumentException("Invalid sort option.");
        }
        List<Product> sorted = new ArrayList<>(sourceProducts);
        sorted.sort(sortOption.comparator());
        return sorted;
    }

    @Override
    public List<Product> getProductsByCategory(String categoryId) {
        categoryService.getCategoryById(categoryId);
        return getActiveProducts().stream()
                .filter(product -> product.getCategory().getId().equals(categoryId))
                .collect(Collectors.toList());
    }
}
