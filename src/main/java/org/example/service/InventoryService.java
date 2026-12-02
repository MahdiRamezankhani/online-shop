package org.example.service;

import org.example.model.Product;

import java.util.List;

/**
 * Stock operations required by administration and checkout.
 */
public interface InventoryService {

    Product requireProduct(String productId);

    List<Product> getInventoryForAdmin();

    void adjustStockByAdmin(String productId, int delta);

    void decreaseStockForPurchase(String productId, int quantity);
}
