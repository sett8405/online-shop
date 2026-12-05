package org.example;

import java.nio.charset.StandardCharsets;
import java.util.List;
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

        DemoData.load(accounts, authentication, categories, productManagement);

        List<ProductSortStrategy> sortStrategies = List.of(new CheapestFirst(),
                new MostExpensiveFirst(), new NewestFirst(), new MostPopularFirst(),
                new HighestRatedFirst());
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        return new ShopCli(scanner, System.out, authentication, accounts, recovery, addresses,
                categories, catalog, inventory, productManagement, carts, orders,
                orderManagement, payments, reviews, sortStrategies);
    }
}
