package org.example.cli;

import org.example.model.Product;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Formats product information for the console.
 */
public final class ProductFormatter {

    private ProductFormatter() {
    }

    public static String formatList(List<Product> products) {
        if (products.isEmpty()) {
            return "No products available to display.";
        }
        return products.stream()
                .map(product -> String.format("[%s] %s | Brand: %s | Price: $%.2f | Stock: %d | Rating: %.1f",
                        product.getId(), product.getName(), product.getBrand(), product.getPrice(),
                        product.getStockQuantity(), product.getAverageRating()))
                .collect(Collectors.joining(System.lineSeparator()));
    }

    public static String formatDetail(Product product) {
        return String.format("ID: %s | Name: %s | Brand: %s | Price: $%.2f | Stock: %d | Category: %s | Avg Rating: %.1f%n"
                        + "Description: %s%nImages: %s",
                product.getId(), product.getName(), product.getBrand(), product.getPrice(),
                product.getStockQuantity(), product.getCategory().getName(), product.getAverageRating(),
                product.getDescription(), product.getImageUrls());
    }
}
