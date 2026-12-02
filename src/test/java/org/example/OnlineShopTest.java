package org.example;

import org.example.cli.UserFormatter;
import org.example.model.Address;
import org.example.model.Category;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Payment;
import org.example.model.PaymentStatus;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.Review;
import org.example.model.SortOption;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.security.PasswordHasher;
import org.example.security.Sha256PasswordHasher;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.CheckoutService;
import org.example.service.InventoryService;
import org.example.service.OrderQueryService;
import org.example.service.PaymentAuthorization;
import org.example.service.PaymentService;
import org.example.service.ProductCatalog;
import org.example.service.ProductManagement;
import org.example.service.ReviewService;
import org.example.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OnlineShopTest {
    private ShopApplication app;
    private AuthService authService;
    private UserService userService;
    private CategoryService categoryService;
    private ProductCatalog productCatalog;
    private ProductManagement productManagement;
    private InventoryService inventoryService;
    private CartService cartService;
    private CheckoutService checkoutService;
    private OrderQueryService orderQueryService;
    private PaymentService paymentService;
    private ReviewService reviewService;

    private Category laptopCategory;
    private Product laptopProduct;

    @BeforeEach
    void setUp() {
        app = new ShopApplication();
        authService = app.authService();
        userService = app.userService();
        categoryService = app.categoryService();
        productCatalog = app.productCatalog();
        productManagement = app.productManagement();
        inventoryService = app.inventoryService();
        cartService = app.cartService();
        checkoutService = app.checkoutService();
        orderQueryService = app.orderQueryService();
        paymentService = app.paymentService();
        reviewService = app.reviewService();

        authService.register("Admin User", "admin@shop.test", "09120000001", "adminPass", UserRole.ADMIN);
        authService.login("admin@shop.test", "adminPass");

        laptopCategory = categoryService.createCategory("Laptops", "Portable computers");
        laptopProduct = productManagement.createProduct(
                "ThinkPad X1 Carbon",
                "Lenovo",
                "Business ultrabook",
                1200.00,
                5,
                laptopCategory.getId(),
                List.of("thinkpad.png")
        );
        authService.logout();
    }

    @Test
    void testUserRegistrationLoginAndProfileManagement() {
        User customer = authService.register("Ali Rezaei", "ali@shop.test", "09120000002", "secret123", UserRole.CUSTOMER);
        assertNotNull(customer.getId());
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("Duplicate", "ali@shop.test", "09120000003", "pass", UserRole.CUSTOMER));

        authService.login("ali@shop.test", "secret123");
        String profile = UserFormatter.formatProfile(userService.getProfile());
        assertTrue(profile.contains("Ali Rezaei"));
        assertFalse(profile.contains("secret123"));

        Address address = userService.addAddress("Home", "Ali Rezaei", "09120000002",
                "Iran", "Tehran", "Valiasr St", "1599911111", true);
        assertEquals(1, userService.getUserAddresses().size());
        assertTrue(address.isDefaultAddress());
    }

    @Test
    void testProductSearchFilterAndSort() {
        List<Product> found = productCatalog.searchProducts("ThinkPad");
        assertEquals(1, found.size());

        ProductFilter filter = new ProductFilter(laptopCategory.getId(), 1000.0, 1500.0, "Lenovo", null, true);
        assertEquals(1, productCatalog.filterProducts(filter).size());

        List<Product> sorted = productCatalog.sortProducts(productCatalog.getActiveProducts(), SortOption.CHEAPEST);
        assertEquals(1, sorted.size());
    }

    @Test
    void testEndToEndCartCheckoutPaymentAndReviewFlow() {
        authService.register("Sara Ahmadi", "sara@shop.test", "09120000004", "pass123", UserRole.CUSTOMER);
        authService.login("sara@shop.test", "pass123");

        Address address = userService.addAddress("Office", "Sara Ahmadi", "09120000004",
                "Iran", "Tehran", "Hafez Ave", "1591634311", true);

        cartService.addToCart(laptopProduct.getId(), 2);
        assertEquals(2400.00, cartService.getMyCart().calculateTotalAmount());

        Order order = checkoutService.placeOrder(address.getId());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertTrue(cartService.getMyCart().isEmpty());

        Payment failedPayment = paymentService.processOrderPayment(order.getId(), false);
        assertEquals(PaymentStatus.FAILED, failedPayment.getStatus());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertEquals(5, laptopProduct.getStockQuantity());

        Payment successPayment = paymentService.processOrderPayment(order.getId(), true);
        assertEquals(PaymentStatus.SUCCESS, successPayment.getStatus());
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(3, laptopProduct.getStockQuantity());

        Review review = reviewService.addReviewAndRating(laptopProduct.getId(), "Excellent build quality!", 5);
        assertEquals(5, review.getRating());
        assertEquals(5.0, laptopProduct.getAverageRating());
    }

    @Test
    void testDeactivatedProductPreservesOrderHistory() {
        authService.register("Buyer", "buyer@shop.test", "09120000005", "pass123", UserRole.CUSTOMER);
        authService.login("buyer@shop.test", "pass123");
        Address address = userService.addAddress("Home", "Buyer", "09120000005",
                "Iran", "Tehran", "Azadi St", "1311111111", true);

        cartService.addToCart(laptopProduct.getId(), 1);
        Order order = checkoutService.placeOrder(address.getId());
        paymentService.processOrderPayment(order.getId(), true);
        authService.logout();

        authService.login("admin@shop.test", "adminPass");
        productManagement.deactivateProduct(laptopProduct.getId());
        assertFalse(laptopProduct.isActive());
        authService.logout();

        authService.login("buyer@shop.test", "pass123");
        Order historicalOrder = orderQueryService.getMyOrderDetails(order.getId());
        assertEquals(1, historicalOrder.getItems().size());
        assertEquals("ThinkPad X1 Carbon", historicalOrder.getItems().get(0).getProductName());
    }

    @Test
    void testPasswordHasherIsDeterministicAndDoesNotExposeRawPassword() {
        PasswordHasher hasher = new Sha256PasswordHasher();
        String first = hasher.hash("secret123");
        String second = hasher.hash("secret123");

        assertEquals(first, second);
        assertEquals(64, first.length());
        assertNotEquals(first, hasher.hash("secret124"));
        assertFalse(first.contains("secret123"));
        assertThrows(IllegalArgumentException.class, () -> hasher.hash("  "));
    }

    @Test
    void testPaymentCanUseAnyGatewayImplementation() {
        authService.register("Gateway Tester", "gateway@shop.test", "09120000006", "pass123", UserRole.CUSTOMER);
        authService.login("gateway@shop.test", "pass123");
        Address address = userService.addAddress("Home", "Gateway Tester", "09120000006",
                "Iran", "Tehran", "Enghelab St", "1411111111", true);
        cartService.addToCart(laptopProduct.getId(), 1);
        Order order = checkoutService.placeOrder(address.getId());

        Payment payment = paymentService.processOrderPayment(order.getId(),
                (orderId, amount) -> PaymentAuthorization.approved(amount, "REF-CUSTOM-GATEWAY"));

        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
        assertEquals("REF-CUSTOM-GATEWAY", payment.getGatewayReference());
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(4, inventoryService.requireProduct(laptopProduct.getId()).getStockQuantity());
    }
}
