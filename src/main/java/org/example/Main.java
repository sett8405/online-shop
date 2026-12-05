package org.example;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import org.example.cli.ShopCli;
import org.example.infrastructure.InMemoryUserRepository;
import org.example.infrastructure.Sha256PasswordHasher;
import org.example.model.Category;
import org.example.model.Money;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.OrderService;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.SimulatedPaymentGateway;
import org.example.service.UserService;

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
        UserService users = new UserService(new InMemoryUserRepository(),
                new Sha256PasswordHasher());
        CategoryService categories = new CategoryService();
        ProductService products = new ProductService(users, categories);
        CartService carts = new CartService(users, products);
        OrderService orders = new OrderService(users, users, carts, products);
        PaymentService payments =
                new PaymentService(users, orders, new SimulatedPaymentGateway());
        ReviewService reviews = new ReviewService(users, products, orders);

        loadInitialData(users, categories, products);

        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        return new ShopCli(scanner, System.out, users, categories, products, carts, orders,
                payments, reviews);
    }

    private static void loadInitialData(UserService users, CategoryService categories,
                                        ProductService products) {
        users.registerAdmin(Optional.of(ADMIN_EMAIL), Optional.of("09120000000"),
                ADMIN_PASSWORD);
        users.register(Optional.of(CUSTOMER_EMAIL), Optional.of("09121111111"),
                CUSTOMER_PASSWORD);

        categories.addCategory(new Category("CAT-1", "Laptops", true));
        categories.addCategory(new Category("CAT-2", "Mobile phones", true));
        categories.addCategory(new Category("CAT-3", "Books", true));
        categories.addCategory(new Category("CAT-4", "Toys", false));

        users.login(ADMIN_EMAIL, ADMIN_PASSWORD);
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
        users.logout();
    }

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount));
    }
}
