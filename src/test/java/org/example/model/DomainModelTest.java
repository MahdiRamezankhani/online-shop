package org.example.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainModelTest {

    private static final String PRODUCT_ID = "PRD-1";

    private User newUser() {
        return new User("USR-1", "Ali Rezaei", "ali@example.com", "09120000000",
                "hashed-password", UserRole.CUSTOMER);
    }

    private Address newAddress(String id, String title, boolean defaultAddress) {
        return new Address(id, title, "Ali Rezaei", "09120000000",
                "Iran", "Tehran", "Valiasr St", "1599911111", defaultAddress);
    }

    private Category newCategory() {
        return new Category("CAT-1", "Electronics", "Devices");
    }

    private Product newProduct(String id, double price, int stock) {
        return new Product(id, "Phone", "Acme", "A phone", price, stock, newCategory(), List.of("phone.png"));
    }

    @Test
    void userRequiresAnIdentifierAndAValidEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> new User("USR-1", "Ali", null, null, "hash", UserRole.CUSTOMER));
        assertThrows(IllegalArgumentException.class,
                () -> new User("USR-1", "Ali", "not-an-email", null, "hash", UserRole.CUSTOMER));
        assertThrows(IllegalArgumentException.class,
                () -> new User("", "Ali", "ali@example.com", null, "hash", UserRole.CUSTOMER));

        User user = newUser();
        assertEquals("ali@example.com", user.getEmail());
        assertTrue(user.isActive());
        assertTrue(user.verifyPassword("hashed-password"));
        assertFalse(user.verifyPassword("other"));
    }

    @Test
    void addingADefaultAddressClearsThePreviousDefault() {
        User user = newUser();
        user.addAddress(newAddress("ADR-1", "Home", true));
        user.addAddress(newAddress("ADR-2", "Office", true));

        assertFalse(user.findAddressById("ADR-1").orElseThrow().isDefaultAddress());
        assertTrue(user.findAddressById("ADR-2").orElseThrow().isDefaultAddress());
        assertEquals(2, user.getAddresses().size());

        user.removeAddress("ADR-2");
        assertEquals(1, user.getAddresses().size());
        assertThrows(IllegalArgumentException.class, () -> user.removeAddress("ADR-404"));
    }

    @Test
    void productEnforcesPriceStockAndPurchaseInvariants() {
        Category category = newCategory();
        assertThrows(IllegalArgumentException.class,
                () -> new Product(null, "Phone", "Acme", "d", 10, 1, category, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(PRODUCT_ID, "Phone", "Acme", "d", -1, 1, category, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(PRODUCT_ID, "Phone", "Acme", "d", Double.NaN, 1, category, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(PRODUCT_ID, "Phone", "Acme", "d", 10, -1, category, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(PRODUCT_ID, "Phone", "Acme", "d", 10, 1, null, List.of()));

        Product product = newProduct(PRODUCT_ID, 100.0, 5);
        assertTrue(product.isAvailableForPurchase(5));
        assertFalse(product.isAvailableForPurchase(6));
        assertFalse(product.isAvailableForPurchase(0));

        product.decreaseStockForPurchase(2);
        assertEquals(3, product.getStockQuantity());
        assertEquals(2, product.getSalesCount());
        assertThrows(IllegalArgumentException.class, () -> product.decreaseStockForPurchase(4));

        product.adjustStock(-3);
        assertEquals(0, product.getStockQuantity());
        assertThrows(IllegalArgumentException.class, () -> product.adjustStock(-1));

        product.deactivate();
        assertFalse(product.isActive());
        assertThrows(IllegalStateException.class, () -> product.decreaseStockForPurchase(1));
    }

    @Test
    void cartEnforcesStockAndComputesTotals() {
        Product product = newProduct(PRODUCT_ID, 100.0, 3);
        Cart cart = new Cart("USR-1");

        cart.addItem(product, 2);
        assertEquals(200.0, cart.calculateTotalAmount());
        assertEquals(2, cart.getTotalItemCount());
        assertFalse(cart.isEmpty());

        cart.updateQuantity(PRODUCT_ID, 3);
        assertEquals(300.0, cart.calculateTotalAmount());
        assertThrows(IllegalArgumentException.class, () -> cart.updateQuantity(PRODUCT_ID, 4));
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(product, 1));
        assertThrows(IllegalArgumentException.class, () -> cart.updateQuantity("PRD-404", 1));
        assertThrows(IllegalArgumentException.class, () -> cart.removeItem("PRD-404"));

        cart.removeItem(PRODUCT_ID);
        assertTrue(cart.isEmpty());
        assertEquals(0.0, cart.calculateTotalAmount());
        assertThrows(IllegalArgumentException.class, () -> new Cart(" "));
    }

    @Test
    void orderSnapshotsItemsAndGuardsPaymentTransition() {
        OrderItem item = new OrderItem(PRODUCT_ID, "Phone", 100.0, 2);
        Order order = new Order("ORD-1", "USR-1", List.of(item), newAddress("ADR-1", "Home", true));

        assertEquals(200.0, order.getTotalAmount());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertTrue(order.isPayable());

        order.markAsPaid();
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertFalse(order.isPayable());
        assertThrows(IllegalStateException.class, order::markAsPaid);

        assertThrows(IllegalArgumentException.class,
                () -> new Order("ORD-2", "USR-1", List.of(), newAddress("ADR-1", "Home", true)));
        assertThrows(IllegalArgumentException.class,
                () -> new Order("ORD-2", "USR-1", List.of(item), null));
    }

    @Test
    void orderItemsRejectInvalidSnapshotsAndCompareByValue() {
        assertThrows(IllegalArgumentException.class, () -> new OrderItem("", "Phone", 10, 1));
        assertThrows(IllegalArgumentException.class, () -> new OrderItem(PRODUCT_ID, "", 10, 1));
        assertThrows(IllegalArgumentException.class, () -> new OrderItem(PRODUCT_ID, "Phone", -1, 1));
        assertThrows(IllegalArgumentException.class, () -> new OrderItem(PRODUCT_ID, "Phone", 10, 0));

        OrderItem first = new OrderItem(PRODUCT_ID, "Phone", 10.0, 2);
        OrderItem second = new OrderItem(PRODUCT_ID, "Phone", 10.0, 2);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, new OrderItem(PRODUCT_ID, "Phone", 11.0, 2));
    }

    @Test
    void paymentGuardsTerminalStates() {
        Payment payment = new Payment("PAY-1", "ORD-1", 100.0);
        assertEquals(PaymentStatus.PENDING, payment.getStatus());

        payment.markSuccess("REF-1");
        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
        assertEquals("REF-1", payment.getGatewayReference());
        assertThrows(IllegalStateException.class, () -> payment.markSuccess("REF-2"));
        assertThrows(IllegalStateException.class, () -> payment.markFailed("late failure"));

        Payment failed = new Payment("PAY-2", "ORD-1", 50.0);
        failed.markFailed("declined");
        assertEquals(PaymentStatus.FAILED, failed.getStatus());

        assertThrows(IllegalArgumentException.class, () -> new Payment("", "ORD-1", 10));
        assertThrows(IllegalArgumentException.class, () -> new Payment("PAY-3", "", 10));
        assertThrows(IllegalArgumentException.class, () -> new Payment("PAY-3", "ORD-1", -1));
    }

    @Test
    void reviewValidatesContentAndUpdatesAverageRating() {
        Product product = newProduct(PRODUCT_ID, 100.0, 5);
        assertThrows(IllegalArgumentException.class,
                () -> new Review("REV-1", PRODUCT_ID, "USR-1", "Ali", "ok", 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Review("REV-1", PRODUCT_ID, "USR-1", "Ali", "ok", 6));
        assertThrows(IllegalArgumentException.class,
                () -> new Review("REV-1", PRODUCT_ID, "USR-1", "Ali", "  ", 5));
        assertThrows(IllegalArgumentException.class,
                () -> new Review("REV-1", PRODUCT_ID, "USR-1", "Ali", "x".repeat(501), 5));

        Review review = new Review("REV-1", PRODUCT_ID, "USR-1", "Ali", "Excellent", 5);
        assertTrue(review.isValid());
        product.addReview(review);
        assertEquals(5.0, product.getAverageRating());
        assertThrows(IllegalArgumentException.class, () -> product.addReview(null));
    }

    @Test
    void productFilterComposesAllCriteria() {
        Product matching = newProduct(PRODUCT_ID, 100.0, 5);
        matching.addReview(new Review("REV-1", PRODUCT_ID, "USR-1", "Ali", "Great", 5));
        Product tooExpensive = newProduct("PRD-2", 500.0, 5);

        ProductFilter filter = new ProductFilter("CAT-1", 50.0, 150.0, "Acme", 4, true);
        ProductSpecification specification = filter.toSpecification();

        assertTrue(specification.isSatisfiedBy(matching));
        assertFalse(specification.isSatisfiedBy(tooExpensive));

        ProductFilter sameFilter = new ProductFilter("CAT-1", 50.0, 150.0, "Acme", 4, true);
        assertEquals(filter, sameFilter);
        assertEquals(filter.hashCode(), sameFilter.hashCode());

        assertThrows(IllegalArgumentException.class, () -> new ProductFilter(null, 200.0, 100.0, null, null, false));
        assertThrows(IllegalArgumentException.class, () -> new ProductFilter(null, Double.NaN, null, null, null, false));
        assertThrows(IllegalArgumentException.class, () -> new ProductFilter(null, null, null, null, 0, false));
    }

    @Test
    void sortOptionsOwnTheirComparators() {
        Product cheap = newProduct("PRD-1", 100.0, 5);
        Product expensive = newProduct("PRD-2", 500.0, 5);
        cheap.addReview(new Review("REV-1", "PRD-1", "USR-1", "Ali", "Great", 5));
        expensive.addReview(new Review("REV-2", "PRD-2", "USR-2", "Sara", "Average", 3));

        List<Product> products = new java.util.ArrayList<>(List.of(expensive, cheap));
        products.sort(SortOption.CHEAPEST.comparator());
        assertSame(cheap, products.get(0));

        products.sort(SortOption.MOST_EXPENSIVE.comparator());
        assertSame(expensive, products.get(0));

        products.sort(SortOption.HIGHEST_RATED.comparator());
        assertSame(cheap, products.get(0));
    }

    @Test
    void categorySupportsRenameAndActivationLifecycle() {
        Category category = newCategory();
        assertTrue(category.isActive());

        category.updateDetails("Hardware", "Laptops and phones");
        assertEquals("Hardware", category.getName());
        assertThrows(IllegalArgumentException.class, () -> category.updateDetails(" ", "d"));

        category.deactivate();
        assertFalse(category.isActive());
        category.activate();
        assertTrue(category.isActive());
    }
}
