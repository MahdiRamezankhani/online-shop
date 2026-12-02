package org.example.service;

import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.SortOption;

import java.util.List;

/**
 * Customer-facing read operations on the product catalog.
 *
 * <p>This port is intentionally narrow: cart and review code can depend on catalog lookups without
 * seeing administrative or inventory operations (ISP).</p>
 */
public interface ProductCatalog {

    List<Product> getActiveProducts();

    Product getProductDetailsForCustomer(String productId);

    Product requireProduct(String productId);

    List<Product> searchProducts(String query);

    List<Product> filterProducts(ProductFilter filter);

    List<Product> sortProducts(List<Product> sourceProducts, SortOption sortOption);

    List<Product> getProductsByCategory(String categoryId);
}
