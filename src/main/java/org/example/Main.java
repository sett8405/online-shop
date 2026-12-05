package org.example;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import org.example.cli.ConsoleIO;
import org.example.cli.ShopCli;
import org.example.cli.ShopCliFactory;
import org.example.cli.ShopServices;
import org.example.infrastructure.InMemoryCartRepository;
import org.example.infrastructure.InMemoryCategoryRepository;
import org.example.infrastructure.InMemoryOrderRepository;
import org.example.infrastructure.InMemoryPaymentAttemptRepository;
import org.example.infrastructure.InMemoryProductRepository;
import org.example.infrastructure.InMemoryUserRepository;
import org.example.infrastructure.Sha256PasswordHasher;
import org.example.infrastructure.SimulatedPaymentGateway;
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

/**
 * Entry point and composition root: the only place that knows the concrete classes. It builds
 * the in-memory infrastructure, gives it to the services through their interfaces (DIP),
 * loads the demo data and starts the console application.
 */
public class Main {

    public static void main(String[] args) {
        ShopCli application = buildApplication();
        System.out.println("Demo admin:    " + DemoData.ADMIN_EMAIL + " / "
                + DemoData.ADMIN_PASSWORD);
        System.out.println("Demo customer: " + DemoData.CUSTOMER_EMAIL + " / "
                + DemoData.CUSTOMER_PASSWORD);
        application.run();
    }

    private static ShopCli buildApplication() {
        UserRepository userRepository = new InMemoryUserRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        ProductRepository productRepository = new InMemoryProductRepository();
        CartRepository cartRepository = new InMemoryCartRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        PaymentAttemptRepository attemptRepository = new InMemoryPaymentAttemptRepository();
        PasswordHasher hasher = new Sha256PasswordHasher();
        PaymentGateway gateway = new SimulatedPaymentGateway();

        AuthenticationService authentication = new AuthenticationService(userRepository, hasher);
        AccountService accounts = new AccountService(userRepository, hasher, authentication);
        PasswordRecoveryService recovery = new PasswordRecoveryService(userRepository, hasher);
        AddressService addresses = new AddressService(userRepository, authentication);
        CategoryService categories = new CategoryService(categoryRepository);
        CatalogService catalog = new CatalogService(productRepository, categoryRepository);
        InventoryService inventory = new InventoryService(productRepository, authentication);
        ProductManagementService productManagement =
                new ProductManagementService(productRepository, categoryRepository,
                        authentication);
        CartService carts = new CartService(cartRepository, productRepository, authentication);
        OrderService orders = new OrderService(orderRepository, carts, productRepository,
                inventory, addresses, authentication);
        OrderManagementService orderManagement =
                new OrderManagementService(orderRepository, authentication);
        PaymentResultVerifier verifier = new PaymentResultVerifier(gateway, attemptRepository);
        PaymentService payments = new PaymentService(attemptRepository, orders, gateway,
                verifier, authentication);
        ReviewService reviews = new ReviewService(productRepository, orders, authentication);

        DemoData.load(accounts, authentication, categories, productManagement);

        List<ProductSortStrategy> sortStrategies = List.of(new CheapestFirst(),
                new MostExpensiveFirst(), new NewestFirst(), new MostPopularFirst(),
                new HighestRatedFirst());
        ShopServices services = new ShopServices(authentication, accounts, recovery, addresses,
                categories, catalog, carts, orders, payments, reviews, inventory,
                productManagement, orderManagement);
        ConsoleIO io = new ConsoleIO(new Scanner(System.in, StandardCharsets.UTF_8), System.out);
        return ShopCliFactory.create(io, services, sortStrategies);
    }
}
