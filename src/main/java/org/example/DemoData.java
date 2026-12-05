package org.example;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.example.model.Category;
import org.example.model.Money;
import org.example.service.AccountService;
import org.example.service.AuthenticationService;
import org.example.service.CategoryService;
import org.example.service.ProductManagementService;

/**
 * Creates the demo accounts, categories and products shown when the program starts.
 */
final class DemoData {

    static final String ADMIN_EMAIL = "admin@shop.com";
    static final String ADMIN_PASSWORD = "admin1234";
    static final String CUSTOMER_EMAIL = "customer@shop.com";
    static final String CUSTOMER_PASSWORD = "customer123";

    private DemoData() {
    }

    static void load(AccountService accounts, AuthenticationService authentication,
                     CategoryService categories, ProductManagementService products) {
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
