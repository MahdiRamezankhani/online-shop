package org.example;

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
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.OrderService;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OnlineShopTest {
    private AuthService authService;
    private UserService userService;
    private CategoryService categoryService;
    private ProductService productService;
    private CartService cartService;
    private OrderService orderService;
    private PaymentService paymentService;
    private ReviewService reviewService;

    private Category laptopCategory;
    private Product laptopProduct;

    @BeforeEach
    void setUp() {
        authService = new AuthService();
        userService = new UserService(authService);
        categoryService = new CategoryService();
        productService = new ProductService(categoryService, authService);
        cartService = new CartService(authService, productService);
        orderService = new OrderService(authService, cartService);
        paymentService = new PaymentService(authService, orderService, productService);
        reviewService = new ReviewService(authService, productService, orderService);

        authService.register("Admin User", "admin@shop.com", "09120000001", "adminPass", UserRole.ADMIN);
        authService.login("admin@shop.com", "adminPass");

        laptopCategory = categoryService.createCategory("Laptops", "Portable computers");
        laptopProduct = productService.createProduct(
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
        User customer = authService.register("Ali Rezaei", "ali@example.com", "09121112233", "secret123", UserRole.CUSTOMER);
        assertNotNull(customer.getId());
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("Duplicate", "ali@example.com", "09129998877", "pass", UserRole.CUSTOMER));

        authService.login("ali@example.com", "secret123");
        String profile = userService.viewProfile();
        assertTrue(profile.contains("Ali Rezaei"));
        assertFalse(profile.contains("secret123"));

        Address address = userService.addAddress("Home", "Ali Rezaei", "09121112233",
                "Iran", "Tehran", "Valiasr St", "1599911111", true);
        assertEquals(1, userService.getUserAddresses().size());
        assertTrue(address.isDefaultAddress());
    }

    @Test
    void testProductSearchFilterAndSort() {
        List<Product> found = productService.searchProducts("ThinkPad");
        assertEquals(1, found.size());

        ProductFilter filter = new ProductFilter(laptopCategory.getId(), 1000.0, 1500.0, "Lenovo", null, true);
        assertEquals(1, productService.filterProducts(filter).size());

        List<Product> sorted = productService.sortProducts(productService.getActiveProducts(), SortOption.CHEAPEST);
        assertEquals(1, sorted.size());
    }

    @Test
    void testEndToEndCartCheckoutPaymentAndReviewFlow() {
        authService.register("Sara Ahmadi", "sara@example.com", "09123334455", "pass123", UserRole.CUSTOMER);
        authService.login("sara@example.com", "pass123");

        Address addr = userService.addAddress("Office", "Sara Ahmadi", "09123334455",
                "Iran", "Tehran", "Hafez Ave", "1591634311", true);

        cartService.addToCart(laptopProduct.getId(), 2);
        assertEquals(2400.00, cartService.getMyCart().calculateTotalAmount());

        Order order = orderService.placeOrder(addr.getId());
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
        authService.register("Buyer", "buyer@example.com", "09125556677", "pass123", UserRole.CUSTOMER);
        authService.login("buyer@example.com", "pass123");
        Address addr = userService.addAddress("Home", "Buyer", "09125556677",
                "Iran", "Tehran", "Azadi St", "1311111111", true);

        cartService.addToCart(laptopProduct.getId(), 1);
        Order order = orderService.placeOrder(addr.getId());
        paymentService.processOrderPayment(order.getId(), true);
        authService.logout();

        authService.login("admin@shop.com", "adminPass");
        productService.deactivateProduct(laptopProduct.getId());
        assertFalse(laptopProduct.isActive());
        authService.logout();

        authService.login("buyer@example.com", "pass123");
        Order historicalOrder = orderService.getMyOrderDetails(order.getId());
        assertEquals(1, historicalOrder.getItems().size());
        assertEquals("ThinkPad X1 Carbon", historicalOrder.getItems().get(0).getProductName());
    }
}
