package org.example;

import org.example.cli.AccountMenu;
import org.example.cli.AdminMenu;
import org.example.cli.CartMenu;
import org.example.cli.CatalogMenu;
import org.example.cli.CheckoutMenu;
import org.example.cli.ConsoleApp;
import org.example.cli.ConsoleIO;
import org.example.cli.OrderMenu;
import org.example.cli.ProfileMenu;
import org.example.cli.ReviewMenu;
import org.example.repository.CartRepository;
import org.example.repository.CategoryRepository;
import org.example.repository.InMemoryCartRepository;
import org.example.repository.InMemoryCategoryRepository;
import org.example.repository.InMemoryOrderRepository;
import org.example.repository.InMemoryPaymentRepository;
import org.example.repository.InMemoryProductRepository;
import org.example.repository.InMemoryUserRepository;
import org.example.repository.OrderRepository;
import org.example.repository.PaymentRepository;
import org.example.repository.ProductRepository;
import org.example.repository.UserRepository;
import org.example.security.PasswordHasher;
import org.example.security.Sha256PasswordHasher;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.CheckoutService;
import org.example.service.InventoryService;
import org.example.service.OrderQueryService;
import org.example.service.PaymentService;
import org.example.service.ProductCatalog;
import org.example.service.ProductCatalogService;
import org.example.service.ProductInventoryService;
import org.example.service.ProductManagement;
import org.example.service.ProductManagementService;
import org.example.service.ReviewService;
import org.example.service.UniqueIdentifierChecker;
import org.example.service.UserService;

import java.io.PrintStream;
import java.util.Scanner;

/**
 * Composition root for the console application.
 *
 * <p>All repositories, gateways and services are constructed and injected here. This keeps
 * dependency wiring out of {@link Main}, the menus and the tests.</p>
 */
public final class ShopApplication {

    private final AuthService authService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ProductCatalog productCatalog;
    private final InventoryService inventoryService;
    private final ProductManagement productManagement;
    private final CartService cartService;
    private final CheckoutService checkoutService;
    private final OrderQueryService orderQueryService;
    private final PaymentService paymentService;
    private final ReviewService reviewService;

    public ShopApplication() {
        UserRepository userRepository = new InMemoryUserRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        ProductRepository productRepository = new InMemoryProductRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        PaymentRepository paymentRepository = new InMemoryPaymentRepository();
        CartRepository cartRepository = new InMemoryCartRepository();

        PasswordHasher passwordHasher = new Sha256PasswordHasher();
        UniqueIdentifierChecker identifierChecker = new UniqueIdentifierChecker(userRepository);

        this.authService = new AuthService(userRepository, passwordHasher, identifierChecker);
        this.userService = new UserService(authService, identifierChecker);
        this.categoryService = new CategoryService(categoryRepository);
        this.productCatalog = new ProductCatalogService(productRepository, categoryService);
        this.inventoryService = new ProductInventoryService(productRepository, authService);
        this.productManagement = new ProductManagementService(productRepository, categoryService, authService);
        this.cartService = new CartService(cartRepository, authService, productCatalog);
        this.checkoutService = new CheckoutService(authService, cartService, orderRepository);
        this.orderQueryService = new OrderQueryService(authService, orderRepository);
        this.paymentService = new PaymentService(authService, orderQueryService, inventoryService, paymentRepository);
        this.reviewService = new ReviewService(authService, productCatalog, orderQueryService);
    }

    public ConsoleApp createConsoleApp(Scanner scanner) {
        return createConsoleApp(scanner, System.out);
    }

    public ConsoleApp createConsoleApp(Scanner scanner, PrintStream out) {
        ConsoleIO io = new ConsoleIO(scanner, out);
        return new ConsoleApp(
                io,
                authService,
                new AccountMenu(authService, io),
                new ProfileMenu(userService, io),
                new CatalogMenu(productCatalog, categoryService, reviewService, io),
                new CartMenu(cartService, io),
                new CheckoutMenu(checkoutService, orderQueryService, userService, paymentService, io),
                new OrderMenu(orderQueryService, io),
                new ReviewMenu(reviewService, io),
                new AdminMenu(productManagement, inventoryService, orderQueryService, io)
        );
    }

    public AuthService authService() {
        return authService;
    }

    public UserService userService() {
        return userService;
    }

    public CategoryService categoryService() {
        return categoryService;
    }

    public ProductCatalog productCatalog() {
        return productCatalog;
    }

    public InventoryService inventoryService() {
        return inventoryService;
    }

    public ProductManagement productManagement() {
        return productManagement;
    }

    public CartService cartService() {
        return cartService;
    }

    public CheckoutService checkoutService() {
        return checkoutService;
    }

    public OrderQueryService orderQueryService() {
        return orderQueryService;
    }

    public PaymentService paymentService() {
        return paymentService;
    }

    public ReviewService reviewService() {
        return reviewService;
    }
}
