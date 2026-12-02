package org.example.cli;

import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.service.CartService;

/**
 * Shopping-cart menu.
 */
public class CartMenu {

    private final CartService cartService;
    private final ConsoleIO io;

    public CartMenu(CartService cartService, ConsoleIO io) {
        this.cartService = cartService;
        this.io = io;
    }

    public void show() {
        io.println("1. View Cart  2. Add Item  3. Change Quantity  4. Remove Item  5. Clear Cart");
        String sub = io.readTrimmed();
        switch (sub) {
            case "1" -> viewCart();
            case "2" -> addItem();
            case "3" -> updateQuantity();
            case "4" -> removeItem();
            case "5" -> clearCart();
            default -> io.println("Invalid sub-option.");
        }
    }

    private void viewCart() {
        Cart cart = cartService.getMyCart();
        if (cart.isEmpty()) {
            io.println("Your shopping cart is empty.");
            return;
        }
        for (CartItem item : cart.getItems()) {
            io.printf("- [%s] %s | Qty: %d | Unit Price: $%.2f | Subtotal: $%.2f%n",
                    item.getProduct().getId(), item.getProduct().getName(),
                    item.getQuantity(), item.getProduct().getPrice(), item.getSubtotal());
        }
        io.printf("Total Cart Amount: $%.2f%n", cart.calculateTotalAmount());
    }

    private void addItem() {
        String productId = io.readTrimmed("Product ID: ");
        int quantity = io.readInt("Quantity: ");
        cartService.addToCart(productId, quantity);
        io.println("Product added to shopping cart.");
    }

    private void updateQuantity() {
        String productId = io.readTrimmed("Product ID: ");
        int quantity = io.readInt("New Quantity: ");
        cartService.updateQuantity(productId, quantity);
        io.println("Cart item quantity updated.");
    }

    private void removeItem() {
        String productId = io.readTrimmed("Product ID: ");
        cartService.removeFromCart(productId);
        io.println("Product removed from shopping cart.");
    }

    private void clearCart() {
        cartService.clearMyCart();
        io.println("Shopping cart cleared. Total items: 0, Total amount: $0.00");
    }
}
