package org.example.service;

import org.example.ShopApplication;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServiceBusinessRulesTest {

    private static final String ADMIN_EMAIL = "admin@shop.test";
    private static final String ADMIN_PASSWORD = "adminPass";
    private static final String CUSTOMER_EMAIL = "customer@shop.test";
    private static final String CUSTOMER_PASSWORD = "customerPass";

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

    private Category category;
    private Product product;
    private Product secondProduct;
    private Address customerAddress;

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

        authService.register("System Admin", ADMIN_EMAIL, "09120000000",
                ADMIN_PASSWORD, UserRole.ADMIN);
        authService.login(ADMIN_EMAIL, ADMIN_PASSWORD);

        category = categoryService.createCategory("Electronics", "Devices");
        product = productManagement.createProduct(
                "ThinkPad X1 Carbon", "Lenovo", "Business ultrabook",
                1200.00, 5, category.getId(), List.of("thinkpad.png"));
        secondProduct = productManagement.createProduct(
                "Galaxy Tab", "Samsung", "Android tablet",
                400.00, 5, category.getId(), List.of("tab.png"));

        authService.register("Sara Ahmadi", CUSTOMER_EMAIL, "09120000001",
                CUSTOMER_PASSWORD, UserRole.CUSTOMER);
        authService.login(CUSTOMER_EMAIL, CUSTOMER_PASSWORD);
        customerAddress = userService.addAddress("Home", "Sara Ahmadi", "09120000001",
                "Iran", "Tehran", "Valiasr St", "1599911111", true);
    }

    private void loginAsAdmin() {
        authService.login(ADMIN_EMAIL, ADMIN_PASSWORD);
    }

    private void loginAsCustomer() {
        authService.login(CUSTOMER_EMAIL, CUSTOMER_PASSWORD);
    }

    private Order placeSingleItemOrder(int quantity) {
        cartService.addToCart(product.getId(), quantity);
        return checkoutService.placeOrder(customerAddress.getId());
    }

    @Test
    void registrationRejectsDuplicateEmailAndPhone() {
        assertThrows(IllegalArgumentException.class, () -> authService.register(
                "Duplicate Email", CUSTOMER_EMAIL, "09120000003", "pass123", UserRole.CUSTOMER));
        assertThrows(IllegalArgumentException.class, () -> authService.register(
                "Duplicate Phone", "duplicate@shop.test", "09120000001",
                "pass123", UserRole.CUSTOMER));
    }

    @Test
    void loginRecoveryAndDeactivationFollowTheAccountRules() {
        authService.logout();
        assertThrows(IllegalArgumentException.class,
                () -> authService.login(CUSTOMER_EMAIL, "wrong-password"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.login("missing@example.com", "pass"));

        authService.login(CUSTOMER_EMAIL, CUSTOMER_PASSWORD);
        authService.recoverPassword(CUSTOMER_EMAIL, "newPassword");
        authService.logout();
        assertThrows(IllegalArgumentException.class,
                () -> authService.login(CUSTOMER_EMAIL, CUSTOMER_PASSWORD));
        authService.login(CUSTOMER_EMAIL, "newPassword");
        authService.logout();

        authService.login(ADMIN_EMAIL, ADMIN_PASSWORD);
        User customer = authService.register("Deactivated", "deactivated@shop.test",
                "09120000004", "pass123", UserRole.CUSTOMER);
        customer.deactivate();
        assertThrows(IllegalStateException.class,
                () -> authService.login("deactivated@shop.test", "pass123"));
    }

    @Test
    void administrativeServicesRequireAnAdminSession() {
        assertThrows(IllegalStateException.class,
                () -> inventoryService.getInventoryForAdmin());
        assertThrows(IllegalStateException.class,
                () -> inventoryService.adjustStockByAdmin(product.getId(), 1));
        assertThrows(IllegalStateException.class,
                () -> productManagement.createProduct("X", "Y", "Z", 10, 1, category.getId(), List.of()));
        assertThrows(IllegalStateException.class,
                () -> orderQueryService.getAllOrdersForAdmin(null));

        loginAsAdmin();
        assertNotNull(inventoryService.getInventoryForAdmin());
        assertNotNull(orderQueryService.getAllOrdersForAdmin(null));
    }

    @Test
    void profileUpdatesKeepIdentifiersUnique() {
        authService.register("Other", "other@shop.test", "09120000005",
                "pass123", UserRole.CUSTOMER);

        assertThrows(IllegalArgumentException.class,
                () -> userService.updateProfile("Sara Ahmadi", "other@shop.test",
                        "09120000001"));

        userService.updateProfile("Sara A.", CUSTOMER_EMAIL, "09120000001");
        assertEquals("Sara A.", userService.getProfile().getFullName());

        Address second = userService.addAddress("Office", "Sara A.", "09120000001",
                "Iran", "Tehran", "Hafez Ave", "1591634311", true);
        assertTrue(second.isDefaultAddress());
        assertFalse(userService.getUserAddresses().stream()
                .filter(address -> address.getId().equals(customerAddress.getId()))
                .findFirst().orElseThrow().isDefaultAddress());
    }

    @Test
    void cartRejectsInvalidQuantitiesAndStockOverflow() {
        cartService.addToCart(product.getId(), 5);
        assertThrows(IllegalArgumentException.class, () -> cartService.addToCart(product.getId(), 1));
        assertThrows(IllegalArgumentException.class,
                () -> cartService.updateQuantity(product.getId(), 6));
        assertThrows(IllegalArgumentException.class,
                () -> cartService.updateQuantity(product.getId(), 0));
        assertThrows(IllegalArgumentException.class,
                () -> cartService.updateQuantity("PRD-404", 1));
        assertThrows(IllegalArgumentException.class,
                () -> cartService.removeFromCart("PRD-404"));
    }

    @Test
    void checkoutRequiresANonEmptyCartAndTheCustomersOwnAddress() {
        assertThrows(IllegalStateException.class, () -> checkoutService.previewCheckoutTotal());
        assertThrows(IllegalStateException.class, () -> checkoutService.placeOrder(customerAddress.getId()));

        authService.register("Other", "other2@shop.test", "09120000006",
                "pass123", UserRole.CUSTOMER);
        authService.login("other2@shop.test", "pass123");
        Address foreignAddress = userService.addAddress("Home", "Other", "09120000006",
                "Iran", "Tehran", "Azadi St", "1311111111", true);

        loginAsCustomer();
        cartService.addToCart(product.getId(), 1);
        assertThrows(IllegalArgumentException.class,
                () -> checkoutService.placeOrder(foreignAddress.getId()));
    }

    @Test
    void checkoutCreatesAnImmutableSnapshotAndClearsTheCart() {
        cartService.addToCart(product.getId(), 2);
        assertEquals(2400.00, checkoutService.previewCheckoutTotal());

        Order order = checkoutService.placeOrder(customerAddress.getId());
        assertEquals(2400.00, order.getTotalAmount());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertEquals(1, order.getItems().size());
        assertEquals("ThinkPad X1 Carbon", order.getItems().get(0).getProductName());
        assertTrue(cartService.getMyCart().isEmpty());

        loginAsAdmin();
        productManagement.updateProduct(product.getId(), "Renamed", "Lenovo", "Changed",
                9999.00, 5, category.getId());
        loginAsCustomer();
        assertEquals(2400.00, orderQueryService.getMyOrderDetails(order.getId()).getTotalAmount());
        assertEquals("ThinkPad X1 Carbon",
                orderQueryService.getMyOrderDetails(order.getId()).getItems().get(0).getProductName());
    }

    @Test
    void declinedPaymentKeepsTheOrderPendingAndSuccessfulPaymentDeductsStock() {
        Order order = placeSingleItemOrder(2);

        Payment declined = paymentService.processOrderPayment(order.getId(), false);
        assertEquals(PaymentStatus.FAILED, declined.getStatus());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertEquals(5, product.getStockQuantity());

        Payment success = paymentService.processOrderPayment(order.getId(), true);
        assertEquals(PaymentStatus.SUCCESS, success.getStatus());
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(3, product.getStockQuantity());
    }

    @Test
    void anOrderCannotBePaidTwice() {
        Order order = placeSingleItemOrder(1);
        paymentService.processOrderPayment(order.getId(), true);

        assertThrows(IllegalStateException.class,
                () -> paymentService.processOrderPayment(order.getId(), true));
        assertEquals(4, product.getStockQuantity());
    }

    @Test
    void aGatewayAmountMismatchFailsThePaymentWithoutTouchingStock() {
        Order order = placeSingleItemOrder(2);

        assertThrows(IllegalStateException.class, () -> paymentService.processOrderPayment(
                order.getId(), (orderId, amount) -> PaymentAuthorization.approved(amount + 1, "REF-WRONG")));

        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertEquals(5, product.getStockQuantity());
    }

    @Test
    void stockIsValidatedForEveryItemBeforeAnyDeduction() {
        cartService.addToCart(product.getId(), 2);
        cartService.addToCart(secondProduct.getId(), 2);
        Order order = checkoutService.placeOrder(customerAddress.getId());

        loginAsAdmin();
        inventoryService.adjustStockByAdmin(secondProduct.getId(), -5);
        loginAsCustomer();

        assertThrows(IllegalStateException.class,
                () -> paymentService.processOrderPayment(order.getId(), true));

        assertEquals(5, product.getStockQuantity());
        assertEquals(0, secondProduct.getStockQuantity());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
    }

    @Test
    void reviewsRequireAPaidPurchaseAndRespectValidationRules() {
        assertThrows(IllegalStateException.class,
                () -> reviewService.addReviewAndRating(product.getId(), "Not bought", 5));

        Order order = placeSingleItemOrder(1);
        paymentService.processOrderPayment(order.getId(), true);

        assertThrows(IllegalArgumentException.class,
                () -> reviewService.addReviewAndRating(product.getId(), "Great", 0));
        assertThrows(IllegalArgumentException.class,
                () -> reviewService.addReviewAndRating(product.getId(), " ", 5));

        Review review = reviewService.addReviewAndRating(product.getId(), "Great", 5);
        assertEquals(5, review.getRating());
        assertEquals(5.0, product.getAverageRating());
        assertEquals(1, reviewService.getPublicReviewsForProduct(product.getId()).size());
    }

    @Test
    void inventoryStockCannotBecomeNegative() {
        loginAsAdmin();
        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.adjustStockByAdmin(product.getId(), -6));
        inventoryService.adjustStockByAdmin(product.getId(), -5);
        assertEquals(0, product.getStockQuantity());
    }

    @Test
    void catalogHidesInactiveProductsAndValidatesInputs() {
        assertThrows(IllegalArgumentException.class, () -> productCatalog.searchProducts(" "));
        assertThrows(IllegalArgumentException.class,
                () -> productCatalog.searchProducts("x".repeat(101)));
        assertThrows(IllegalArgumentException.class,
                () -> productCatalog.filterProducts(new ProductFilter("CAT-404", null, null, null, null, false)));
        assertThrows(IllegalArgumentException.class,
                () -> productCatalog.sortProducts(productCatalog.getActiveProducts(), null));

        assertEquals(2, productCatalog.getActiveProducts().size());

        loginAsAdmin();
        productManagement.deactivateProduct(product.getId());
        loginAsCustomer();

        assertEquals(1, productCatalog.getActiveProducts().size());
        assertThrows(IllegalStateException.class,
                () -> productCatalog.getProductDetailsForCustomer(product.getId()));
        assertTrue(productCatalog.searchProducts("ThinkPad").isEmpty());
        assertTrue(productCatalog.sortProducts(
                productCatalog.getActiveProducts(), SortOption.CHEAPEST).size() == 1);
    }

    @Test
    void orderQueriesEnforceOwnershipForCustomers() {
        Order order = placeSingleItemOrder(1);

        authService.register("Other", "other3@shop.test", "09120000007",
                "pass123", UserRole.CUSTOMER);
        authService.login("other3@shop.test", "pass123");
        assertTrue(orderQueryService.getMyOrders().isEmpty());
        assertThrows(IllegalStateException.class,
                () -> orderQueryService.getMyOrderDetails(order.getId()));

        loginAsAdmin();
        assertEquals(1, orderQueryService.getAllOrdersForAdmin(null).size());
        assertEquals(1, orderQueryService.getAllOrdersForAdmin(OrderStatus.PENDING_PAYMENT).size());
        assertTrue(orderQueryService.getAllOrdersForAdmin(OrderStatus.PAID).isEmpty());
    }
}
