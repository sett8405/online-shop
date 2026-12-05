package org.example;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import org.example.cli.ShopCli;
import org.example.infrastructure.InMemoryCartRepository;
import org.example.infrastructure.InMemoryCategoryRepository;
import org.example.infrastructure.InMemoryOrderRepository;
import org.example.infrastructure.InMemoryPaymentAttemptRepository;
import org.example.infrastructure.InMemoryProductRepository;
import org.example.infrastructure.InMemoryUserRepository;
import org.example.infrastructure.Sha256PasswordHasher;
import org.example.infrastructure.SimulatedPaymentGateway;
import org.example.model.Category;
import org.example.model.Money;
import org.example.service.AccountService;
import org.example.service.AddressService;
import org.example.service.AuthenticationService;
import org.example.service.CartService;
import org.example.service.CatalogService;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.OrderManagementService;
import org.example.service.OrderService;
import org.example.service.PasswordRecoveryService;
import org.example.service.PaymentResultVerifier;
import org.example.service.PaymentService;
import org.example.service.ProductManagementService;
import org.example.service.ReviewService;
import org.example.service.catalog.CheapestFirst;
import org.example.service.catalog.HighestRatedFirst;
import org.example.service.catalog.MostExpensiveFirst;
import org.example.service.catalog.MostPopularFirst;
import org.example.service.catalog.NewestFirst;
import org.example.service.catalog.ProductSortStrategy;
import org.example.service.port.CartRepository;
import org.example.service.port.CategoryRepository;
import org.example.service.port.OrderRepository;
import org.example.service.port.PasswordHasher;
import org.example.service.port.PaymentAttemptRepository;
import org.example.service.port.PaymentGateway;
import org.example.service.port.ProductRepository;
import org.example.service.port.UserRepository;

public class Main {

    private static final String ADMIN_EMAIL = "admin@shop.com";
    private static final String ADMIN_PASSWORD = "admin1234";
    private static final String CUSTOMER_EMAIL = "customer@shop.com";
    private static final String CUSTOMER_PASSWORD = "customer123";

    public static void main(String[] args) {
        ShopCli application = buildApplication();
        System.out.println("Demo admin:    " + ADMIN_EMAIL + " / " + ADMIN_PASSWORD);
        System.out.println("Demo customer: " + CUSTOMER_EMAIL + " / " + CUSTOMER_PASSWORD);
        application.run();
    }

    private static ShopCli buildApplication() {
        UserRepository userRepository = new InMemoryUserRepository();
        PasswordHasher hasher = new Sha256PasswordHasher();
        AuthenticationService authentication = new AuthenticationService(userRepository, hasher);
        AccountService accounts = new AccountService(userRepository, hasher, authentication);
        PasswordRecoveryService recovery = new PasswordRecoveryService(userRepository, hasher);
        AddressService addresses = new AddressService(userRepository, authentication);
        ProductRepository productRepository = new InMemoryProductRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categories = new CategoryService(categoryRepository);
        CatalogService catalog = new CatalogService(productRepository, categoryRepository);
        InventoryService inventory = new InventoryService(productRepository, authentication);
        ProductManagementService productManagement =
                new ProductManagementService(productRepository, categoryRepository,
                        authentication);
        CartRepository cartRepository = new InMemoryCartRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        PaymentAttemptRepository attemptRepository = new InMemoryPaymentAttemptRepository();
        PaymentGateway gateway = new SimulatedPaymentGateway();
        CartService carts = new CartService(cartRepository, productRepository, authentication);
        OrderService orders = new OrderService(orderRepository, carts, productRepository,
                inventory, addresses, authentication);
        OrderManagementService orderManagement =
                new OrderManagementService(orderRepository, authentication);
        PaymentResultVerifier verifier = new PaymentResultVerifier(gateway, attemptRepository);
        PaymentService payments = new PaymentService(attemptRepository, orders, gateway,
                verifier, authentication);
        ReviewService reviews = new ReviewService(productRepository, orders, authentication);

        loadInitialData(accounts, authentication, categories, productManagement);

        List<ProductSortStrategy> sortStrategies = List.of(new CheapestFirst(),
                new MostExpensiveFirst(), new NewestFirst(), new MostPopularFirst(),
                new HighestRatedFirst());
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        return new ShopCli(scanner, System.out, authentication, accounts, recovery, addresses,
                categories, catalog, inventory, productManagement, carts, orders,
                orderManagement, payments, reviews, sortStrategies);
    }

    private static void loadInitialData(AccountService accounts,
                                        AuthenticationService authentication,
                                        CategoryService categories,
                                        ProductManagementService products) {
        accounts.registerAdmin(Optional.of(ADMIN_EMAIL), Optional.of("09120000000"),
                ADMIN_PASSWORD);
        accounts.register(Optional.of(CUSTOMER_EMAIL), Optional.of("09121111111"),
                CUSTOMER_PASSWORD);

        categories.addCategory(new Category("CAT-1", "Laptops", true));
        categories.addCategory(new Category("CAT-2", "Mobile phones", true));
        categories.addCategory(new Category("CAT-3", "Books", true));
        categories.addCategory(new Category("CAT-4", "Toys", false));

        authentication.login(ADMIN_EMAIL, ADMIN_PASSWORD);
        products.createProduct("ThinkPad E14", "14 inch business laptop, 16 GB RAM",
                money("45000000"), 5, "Lenovo", List.of("thinkpad-e14.jpg"), "CAT-1");
        products.createProduct("VivoBook 15", "15.6 inch laptop for students",
                money("32000000"), 3, "Asus", List.of("vivobook-15.jpg"), "CAT-1");
        products.createProduct("Galaxy A55", "Android phone, 128 GB",
                money("21000000"), 10, "Samsung", List.of("galaxy-a55.jpg"), "CAT-2");
        products.createProduct("Redmi Note 13", "Android phone, 256 GB",
                money("15500000"), 0, "Xiaomi", List.of(), "CAT-2");
        products.createProduct("Clean Code", "A handbook of agile software craftsmanship",
                money("950000"), 20, "Prentice Hall", List.of(), "CAT-3");
        products.createProduct("Effective Java", "Best practices for the Java platform",
                money("1200000"), 15, "Addison-Wesley", List.of(), "CAT-3");
        authentication.logout();
    }

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount));
    }
}
