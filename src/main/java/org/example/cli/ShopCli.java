package org.example.cli;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Scanner;
import org.example.model.AddressDetails;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.PaymentAttempt;
import org.example.model.PaymentResult;
import org.example.model.PaymentStatus;
import org.example.model.PhoneNumber;
import org.example.model.Product;
import org.example.model.Rating;
import org.example.model.SavedAddress;
import org.example.model.StockChange;
import org.example.model.UserRole;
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
import org.example.service.PaymentService;
import org.example.service.ProductManagementService;
import org.example.service.ProfileView;
import org.example.service.PublicReviewView;
import org.example.service.ReviewService;
import org.example.service.catalog.BrandFilter;
import org.example.service.catalog.CategoryFilter;
import org.example.service.catalog.InStockFilter;
import org.example.service.catalog.MinimumRatingFilter;
import org.example.service.catalog.PriceRangeFilter;
import org.example.service.catalog.ProductFilter;
import org.example.service.catalog.ProductSortStrategy;


public class ShopCli {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String BACK = "0";

    private Scanner scanner;
    private PrintStream out;
    private AuthenticationService authentication;
    private AccountService accounts;
    private PasswordRecoveryService passwordRecovery;
    private AddressService addresses;
    private CategoryService categories;
    private CatalogService catalog;
    private InventoryService inventory;
    private ProductManagementService productManagement;
    private CartService carts;
    private OrderService orders;
    private OrderManagementService orderManagement;
    private PaymentService payments;
    private ReviewService reviews;
    private List<ProductSortStrategy> sortStrategies;
    private boolean running;

    public ShopCli(Scanner scanner, PrintStream out, AuthenticationService authentication,
                   AccountService accounts, PasswordRecoveryService passwordRecovery,
                   AddressService addresses, CategoryService categories,
                   CatalogService catalog, InventoryService inventory,
                   ProductManagementService productManagement, CartService carts,
                   OrderService orders, OrderManagementService orderManagement,
                   PaymentService payments, ReviewService reviews,
                   List<ProductSortStrategy> sortStrategies) {
        this.scanner = scanner;
        this.out = out;
        this.authentication = authentication;
        this.accounts = accounts;
        this.passwordRecovery = passwordRecovery;
        this.addresses = addresses;
        this.categories = categories;
        this.catalog = catalog;
        this.inventory = inventory;
        this.productManagement = productManagement;
        this.carts = carts;
        this.orders = orders;
        this.orderManagement = orderManagement;
        this.payments = payments;
        this.reviews = reviews;
        this.sortStrategies = List.copyOf(sortStrategies);
    }


    public void run() {
        out.println("=== Welcome to the Online Shop ===");
        running = true;
        while (running) {
            Optional<ProfileView> profile = currentProfile();
            if (profile.isEmpty()) {
                showGuestMenu();
            } else if (profile.get().role() == UserRole.ADMIN) {
                showAdminMenu();
            } else {
                showCustomerMenu();
            }
        }
        out.println("Goodbye!");
    }

    // ------------------------------------------------------------------ main menus

    private void showGuestMenu() {
        int choice = chooseOption("Main menu (guest)",
                "Register", "Log in", "Recover password", "Browse products");
        switch (choice) {
            case 1 -> runAction(this::register);
            case 2 -> runAction(this::login);
            case 3 -> runAction(this::recoverPassword);
            case 4 -> handleCatalog();
            case 0 -> running = false;
            default -> printError("Unknown option.");
        }
    }

    private void showCustomerMenu() {
        int choice = chooseOption("Main menu (customer)", "My account", "My addresses",
                "Browse products", "My cart", "My orders", "Payments", "Reviews and ratings",
                "Log out");
        switch (choice) {
            case 1 -> handleAccount();
            case 2 -> handleAddresses();
            case 3 -> handleCatalog();
            case 4 -> handleCart();
            case 5 -> handleOrders();
            case 6 -> handlePayments();
            case 7 -> handleReviews();
            case 8 -> runAction(this::logout);
            case 0 -> running = false;
            default -> printError("Unknown option.");
        }
    }

    private void showAdminMenu() {
        int choice = chooseOption("Main menu (admin)", "Products and inventory",
                "Order management", "Browse products", "Log out");
        switch (choice) {
            case 1 -> handleProductManagement();
            case 2 -> handleOrderManagement();
            case 3 -> handleCatalog();
            case 4 -> runAction(this::logout);
            case 0 -> running = false;
            default -> printError("Unknown option.");
        }
    }

    // ------------------------------------------------------------------ account (US01-US06)

    private void register() {
        Optional<String> email = readOptional("E-mail (leave empty to skip)");
        Optional<String> phone = readOptional("Mobile number (leave empty to skip)");
        String password = readLine("Password (at least 8 characters)");
        ProfileView profile = accounts.register(email, phone, password);
        out.println("Account " + profile.id() + " was created. You can log in now.");
    }

    private void login() {
        String identifier = readLine("E-mail or mobile number");
        String password = readLine("Password");
        ProfileView profile = authentication.login(identifier, password);
        out.println("Welcome, " + profile.fullName().orElse(profile.id()) + "!");
    }

    private void logout() {
        authentication.logout();
        out.println("You have logged out.");
    }

    private void recoverPassword() {
        String identifier = readLine("Registered e-mail or mobile number");
        String code = passwordRecovery.requestPasswordRecovery(identifier);
        out.println("[Simulated message] Your recovery code is " + code
                + ". It is valid for 5 minutes.");
        String enteredCode = readLine("Recovery code");
        String newPassword = readLine("New password (at least 8 characters)");
        passwordRecovery.resetPassword(identifier, enteredCode, newPassword);
        out.println("Your password was changed. You can log in now.");
    }

    private void handleAccount() {
        while (running) {
            int choice = chooseOption("My account", "View profile", "Edit profile");
            switch (choice) {
                case 1 -> runAction(this::showProfile);
                case 2 -> runAction(this::editProfile);
                case 0 -> {
                    return;
                }
                default -> printError("Unknown option.");
            }
        }
    }

    private void showProfile() {
        ProfileView profile = accounts.getProfile();
        out.println("Id:      " + profile.id());
        out.println("Name:    " + profile.fullName().orElse("-"));
        out.println("E-mail:  " + profile.email().map(Object::toString).orElse("-"));
        out.println("Mobile:  " + profile.phone().map(Object::toString).orElse("-"));
        out.println("Role:    " + profile.role());
    }

    private void editProfile() {
        ProfileView profile = accounts.getProfile();
        out.println("Leave a field empty to keep its current value.");
        String name = readWithDefault("Full name", profile.fullName().orElse(""));
        String email = readWithDefault("E-mail",
                profile.email().map(Object::toString).orElse(""));
        String phone = readWithDefault("Mobile number",
                profile.phone().map(Object::toString).orElse(""));
        accounts.updateProfile(name, Optional.of(email), Optional.of(phone));
        out.println("Your profile was updated.");
    }

    // ------------------------------------------------------------------ addresses (US07)

    private void handleAddresses() {
        while (running) {
            int choice = chooseOption("My addresses",
                    "List addresses", "Add address", "Edit address", "Delete address");
            switch (choice) {
                case 1 -> runAction(this::listAddresses);
                case 2 -> runAction(this::addAddress);
                case 3 -> runAction(this::editAddress);
                case 4 -> runAction(this::deleteAddress);
                case 0 -> {
                    return;
                }
                default -> printError("Unknown option.");
            }
        }
    }

    private void listAddresses() {
        List<SavedAddress> addresses = this.addresses.getAddresses();
        if (addresses.isEmpty()) {
            out.println("You have no saved addresses.");
            return;
        }
        for (SavedAddress address : addresses) {
            out.println(address.id() + " [" + address.title().orElse("no title") + "] "
                    + address.details());
        }
    }

    private void addAddress() {
        AddressDetails details = readAddressDetails();
        Optional<String> title = readOptional("Title, e.g. Home (optional)");
        boolean makeDefault = readYesNo("Make this the default address?");
        SavedAddress address = addresses.addAddress(details, title, makeDefault);
        out.println("Address " + address.id() + " was saved.");
    }

    private void editAddress() {
        listAddresses();
        String id = readLine("Address id to edit");
        AddressDetails details = readAddressDetails();
        Optional<String> title = readOptional("Title (optional)");
        boolean makeDefault = readYesNo("Make this the default address?");
        addresses.updateAddress(id, details, title, makeDefault);
        out.println("Address " + id + " was updated.");
    }

    private void deleteAddress() {
        listAddresses();
        String id = readLine("Address id to delete");
        addresses.deleteAddress(id);
        out.println("Address " + id + " was deleted.");
    }

    private AddressDetails readAddressDetails() {
        String recipientName = readLine("Recipient name");
        PhoneNumber phone = new PhoneNumber(readLine("Recipient phone number"));
        String country = readLine("Country");
        String city = readLine("City");
        String addressLine = readLine("Address");
        String postalCode = readLine("Postal code (10 digits)");
        return new AddressDetails(recipientName, phone, country, city, addressLine, postalCode);
    }

    // ------------------------------------------------------------------ catalog (US08-US14)

    private void handleCatalog() {
        while (running) {
            int choice = chooseOption("Products", "All products", "Product details",
                    "Search", "Filter", "Sort", "Categories", "Products of a category");
            switch (choice) {
                case 1 -> runAction(() -> printProducts(catalog.getActiveProducts()));
                case 2 -> runAction(this::showProductDetails);
                case 3 -> runAction(this::searchProducts);
                case 4 -> runAction(this::filterProducts);
                case 5 -> runAction(this::sortProducts);
                case 6 -> runAction(this::showCategories);
                case 7 -> runAction(this::showCategoryProducts);
                case 0 -> {
                    return;
                }
                default -> printError("Unknown option.");
            }
        }
    }

    private void showProductDetails() {
        Product product = catalog.getProductDetails(readLine("Product id"));
        out.println("Id:          " + product.id());
        out.println("Name:        " + product.name());
        out.println("Description: " + product.description());
        out.println("Price:       " + product.price());
        out.println("Brand:       " + product.brand());
        out.println("Category:    " + categories.getCategory(product.categoryId()).name());
        out.println("Images:      " + (product.images().isEmpty()
                ? "-" : String.join(", ", product.images())));
        out.println("Stock:       " + (product.stock() > 0 ? product.stock() : "Out of stock"));
        out.println("Rating:      " + formatRating(product));
        printReviews(product.id());
    }

    private void searchProducts() {
        List<Product> found = catalog.searchProducts(readLine("Search text"));
        printProducts(found);
    }

    private void filterProducts() {
        out.println("Leave a filter empty to ignore it.");
        Optional<String> categoryId = readOptional("Category id");
        Optional<Money> minPrice = readOptionalMoney("Minimum price");
        Optional<Money> maxPrice = readOptionalMoney("Maximum price");
        Optional<String> brand = readOptional("Brand");
        Optional<Rating> minRating = readOptional("Minimum rating (1-5)")
                .map(text -> new Rating(Integer.parseInt(text)));
        boolean onlyInStock = readYesNo("Only products in stock?");

        List<ProductFilter> filters = new ArrayList<>();
        categoryId.ifPresent(id -> filters.add(new CategoryFilter(categories.getCategory(id))));
        if (minPrice.isPresent() || maxPrice.isPresent()) {
            filters.add(new PriceRangeFilter(minPrice, maxPrice));
        }
        brand.ifPresent(name -> filters.add(new BrandFilter(name)));
        minRating.ifPresent(rating -> filters.add(new MinimumRatingFilter(rating)));
        if (onlyInStock) {
            filters.add(new InStockFilter());
        }
        printProducts(catalog.filterProducts(filters));
    }

    private void sortProducts() {
        String[] names = new String[sortStrategies.size()];
        for (int i = 0; i < names.length; i++) {
            names[i] = sortStrategies.get(i).name();
        }
        int choice = chooseOption("Sort by", names);
        if (choice < 1 || choice > sortStrategies.size()) {
            throw new IllegalArgumentException("Unknown sort option.");
        }
        printProducts(catalog.sortProducts(sortStrategies.get(choice - 1)));
    }

    private void showCategories() {
        List<Category> active = categories.getActiveCategories();
        if (active.isEmpty()) {
            out.println("There are no categories.");
        }
        for (Category category : active) {
            out.println(category.id() + " - " + category.name());
        }
    }

    private void showCategoryProducts() {
        showCategories();
        printProducts(catalog.getProductsByCategory(readLine("Category id")));
    }

    private void printProducts(List<Product> list) {
        if (list.isEmpty()) {
            out.println("No products were found.");
            return;
        }
        for (Product product : list) {
            out.println(product.id() + " | " + product.name() + " | price " + product.price()
                    + " | " + product.brand() + " | stock " + product.stock()
                    + " | rating " + formatRating(product));
        }
    }

    private String formatRating(Product product) {
        OptionalDouble average = product.averageRating();
        if (average.isEmpty()) {
            return "no ratings";
        }
        return String.format("%.1f (%d)", average.getAsDouble(), product.ratings().size());
    }

    // ------------------------------------------------------------------ cart (US15-US19)

    private void handleCart() {
        while (running) {
            int choice = chooseOption("My cart", "View cart", "Add product", "Change quantity",
                    "Remove product", "Empty cart");
            switch (choice) {
                case 1 -> runAction(this::showCart);
                case 2 -> runAction(this::addToCart);
                case 3 -> runAction(this::changeCartQuantity);
                case 4 -> runAction(this::removeFromCart);
                case 5 -> runAction(this::emptyCart);
                case 0 -> {
                    return;
                }
                default -> printError("Unknown option.");
            }
        }
    }

    private void showCart() {
        Cart cart = carts.getCart();
        if (cart.isEmpty()) {
            out.println("Your cart is empty. Total: " + carts.calculateCartTotal());
            return;
        }
        for (CartItem item : cart.items().values()) {
            out.println(describeCartItem(item));
        }
        out.println("Total: " + carts.calculateCartTotal());
    }

    private String describeCartItem(CartItem item) {
        try {
            Product product = catalog.getProductDetails(item.productId());
            Money subtotal = product.price().multiply(item.quantity().value());
            return item.productId() + " | " + product.name() + " | " + item.quantity()
                    + " x " + product.price() + " = " + subtotal;
        } catch (IllegalArgumentException e) {
            return item.productId() + " | (no longer available) | quantity " + item.quantity();
        }
    }

    private void addToCart() {
        String productId = readLine("Product id");
        int amount = readInt("Quantity");
        carts.addProduct(productId, amount);
        out.println("The product was added to your cart.");
    }

    private void changeCartQuantity() {
        showCart();
        String productId = readLine("Product id");
        int quantity = readInt("New quantity");
        carts.changeQuantity(productId, quantity);
        out.println("The quantity was changed.");
    }

    private void removeFromCart() {
        showCart();
        carts.removeProduct(readLine("Product id to remove"));
        out.println("The product was removed from your cart.");
    }

    private void emptyCart() {
        if (readYesNo("Remove all products from your cart?")) {
            carts.clearCart();
            out.println("Your cart is empty now. Total: " + carts.calculateCartTotal());
        }
    }

    // ------------------------------------------------------------------ orders (US20-US22, 26-27)

    private void handleOrders() {
        while (running) {
            int choice = chooseOption("My orders", "Checkout cart",
                    "Choose shipping address for an order", "Order history", "Order details");
            switch (choice) {
                case 1 -> runAction(this::checkout);
                case 2 -> runAction(() -> chooseShippingAddress(readLine("Order id")));
                case 3 -> runAction(this::showOrderHistory);
                case 4 -> runAction(() -> printOrderDetails(
                        orders.getOrderDetails(readLine("Order id"))));
                case 0 -> {
                    return;
                }
                default -> printError("Unknown option.");
            }
        }
    }

    private void checkout() {
        Order order = orders.startCheckout();
        out.println("Order " + order.id() + " was created:");
        printOrderItems(order);
        if (!chooseShippingAddress(order.id())) {
            return;
        }
        out.println("Final amount to pay: " + orders.getFinalAmount(order.id()));
        if (readYesNo("Pay now?")) {
            printAttempt(payments.payOrder(order.id()));
        } else {
            out.println("You can pay later from the Payments menu.");
        }
    }


    private boolean chooseShippingAddress(String orderId) {
        List<SavedAddress> addresses = this.addresses.getAddresses();
        if (addresses.isEmpty()) {
            out.println("You have no saved address. Add one in 'My addresses', then choose it"
                    + " for order " + orderId + " in 'My orders'.");
            return false;
        }
        listAddresses();
        orders.selectShippingAddress(orderId, readLine("Address id"));
        out.println("The shipping address of order " + orderId + " was set.");
        return true;
    }

    private void showOrderHistory() {
        printOrderList(orders.getOrderHistory());
    }

    private void printOrderList(List<Order> list) {
        if (list.isEmpty()) {
            out.println("No orders were found.");
            return;
        }
        for (Order order : list) {
            out.println(order.id() + " | customer " + order.customerId() + " | "
                    + order.createdAt().format(DATE_FORMAT) + " | " + order.status()
                    + " | total " + order.total());
        }
    }

    private void printOrderDetails(Order order) {
        out.println("Order " + order.id() + " (" + order.status() + "), created "
                + order.createdAt().format(DATE_FORMAT));
        printOrderItems(order);
        out.println("Shipping address: "
                + order.shippingAddress().map(Object::toString).orElse("not chosen yet"));
        order.paidAt().ifPresent(time -> out.println("Paid at: " + time.format(DATE_FORMAT)));
    }

    private void printOrderItems(Order order) {
        for (OrderItem item : order.items()) {
            out.println("  " + item.productName() + " | " + item.quantity() + " x "
                    + item.unitPrice() + " = " + item.subtotal());
        }
        out.println("  Total: " + order.total());
    }

    // ------------------------------------------------------------------ payments (US23-US25)

    private void handlePayments() {
        while (running) {
            int choice = chooseOption("Payments", "Pay an order", "Retry a failed payment",
                    "Payment attempts of an order");
            switch (choice) {
                case 1 -> runAction(() -> printAttempt(payments.payOrder(readLine("Order id"))));
                case 2 -> runAction(
                        () -> printAttempt(payments.retryPayment(readLine("Order id"))));
                case 3 -> runAction(this::showPaymentAttempts);
                case 0 -> {
                    return;
                }
                default -> printError("Unknown option.");
            }
        }
    }

    private void printAttempt(PaymentAttempt attempt) {
        String message = attempt.result().map(PaymentResult::message).orElse("");
        out.println("Payment " + attempt.id() + " for order " + attempt.orderId() + ": "
                + attempt.status() + " (" + attempt.amount() + "). " + message);
        if (attempt.status() == PaymentStatus.CONFIRMED) {
            out.println("Your order is paid. Thank you!");
        } else {
            out.println("Your order is not paid. You can retry from the Payments menu.");
        }
    }

    private void showPaymentAttempts() {
        List<PaymentAttempt> attempts = payments.getPaymentsOfOrder(readLine("Order id"));
        if (attempts.isEmpty()) {
            out.println("This order has no payment attempts.");
        }
        for (PaymentAttempt attempt : attempts) {
            out.println(attempt.id() + " | " + attempt.createdAt().format(DATE_FORMAT) + " | "
                    + attempt.amount() + " | " + attempt.status());
        }
    }

    // ------------------------------------------------------------------ reviews (US30-US32)

    private void handleReviews() {
        while (running) {
            int choice = chooseOption("Reviews and ratings", "Write a review",
                    "Rate a product", "Show reviews of a product");
            switch (choice) {
                case 1 -> runAction(this::submitReview);
                case 2 -> runAction(this::rateProduct);
                case 3 -> runAction(() -> printReviews(readLine("Product id")));
                case 0 -> {
                    return;
                }
                default -> printError("Unknown option.");
            }
        }
    }

    private void submitReview() {
        String productId = readLine("Product id");
        String text = readLine("Your review");
        reviews.submitReview(productId, text);
        out.println("Your review was saved.");
    }

    private void rateProduct() {
        String productId = readLine("Product id");
        int score = readInt("Rating (1-5)");
        reviews.rateProduct(productId, score);
        out.println("Your rating was saved.");
    }

    private void printReviews(String productId) {
        List<PublicReviewView> list = reviews.getReviews(productId);
        if (list.isEmpty()) {
            out.println("No reviews yet.");
            return;
        }
        out.println("Reviews:");
        for (PublicReviewView review : list) {
            out.println("  " + review.publicAuthor() + " ("
                    + review.createdAt().format(DATE_FORMAT) + "): " + review.text());
        }
    }

    // ------------------------------------------------------------------ admin (US28-US29, 33-36)

    private void handleProductManagement() {
        while (running) {
            int choice = chooseOption("Products and inventory", "Inventory", "Create product",
                    "Edit product", "Deactivate product", "Increase stock", "Decrease stock",
                    "Stock history of a product");
            switch (choice) {
                case 1 -> runAction(this::showInventory);
                case 2 -> runAction(this::createProduct);
                case 3 -> runAction(this::editProduct);
                case 4 -> runAction(this::deactivateProduct);
                case 5 -> runAction(() -> changeStock(true));
                case 6 -> runAction(() -> changeStock(false));
                case 7 -> runAction(this::showStockHistory);
                case 0 -> {
                    return;
                }
                default -> printError("Unknown option.");
            }
        }
    }

    private void showInventory() {
        for (Product product : inventory.getInventory()) {
            out.println(product.id() + " | " + product.name() + " | stock " + product.stock()
                    + " | " + (product.active() ? "active" : "inactive"));
        }
    }

    private void createProduct() {
        String name = readLine("Name");
        String description = readLine("Description");
        Money price = readMoney("Price");
        int stock = readInt("Stock");
        String brand = readLine("Brand");
        List<String> images = readImages("Image addresses, separated by commas (optional)");
        showCategories();
        String categoryId = readLine("Category id");
        Product product = productManagement.createProduct(name, description, price, stock,
                brand, images, categoryId);
        out.println("Product " + product.id() + " was created.");
    }

    private void editProduct() {
        Product current = findInInventory(readLine("Product id"));
        out.println("Leave a field empty to keep its current value.");
        String name = readWithDefault("Name", current.name());
        String description = readWithDefault("Description", current.description());
        String priceText = readWithDefault("Price", current.price().toString());
        String stockText = readWithDefault("Stock", String.valueOf(current.stock()));
        String brand = readWithDefault("Brand", current.brand());
        String imagesText = readWithDefault("Images (comma separated)",
                String.join(",", current.images()));
        String categoryId = readWithDefault("Category id", current.categoryId());
        productManagement.editProduct(current.id(), name, description,
                new Money(new BigDecimal(priceText)), Integer.parseInt(stockText), brand,
                splitImages(imagesText), categoryId);
        out.println("Product " + current.id() + " was updated.");
    }

    private void deactivateProduct() {
        String id = readLine("Product id");
        if (readYesNo("Deactivate product " + id + "?")) {
            productManagement.deactivateProduct(id);
            out.println("Product " + id + " is inactive now.");
        }
    }

    private void changeStock(boolean increase) {
        String productId = readLine("Product id");
        int amount = readInt("Amount");
        if (amount <= 0) {
            throw new IllegalArgumentException("The amount must be a positive number.");
        }
        StockChange change = inventory.changeStock(productId, increase ? amount : -amount);
        out.println("Stock changed from " + change.before() + " to " + change.after() + ".");
    }

    private void showStockHistory() {
        Product product = findInInventory(readLine("Product id"));
        List<StockChange> history = product.stockHistory();
        if (history.isEmpty()) {
            out.println("No stock changes yet. Current stock: " + product.stock());
            return;
        }
        for (StockChange change : history) {
            out.println(change.changedAt().format(DATE_FORMAT) + " | " + change.type() + " "
                    + change.amount() + " | " + change.before() + " -> " + change.after()
                    + " | by " + change.actorId());
        }
    }

    private Product findInInventory(String productId) {
        for (Product product : inventory.getInventory()) {
            if (product.id().equals(productId)) {
                return product;
            }
        }
        throw new IllegalArgumentException("Product not found: " + productId);
    }

    private void handleOrderManagement() {
        while (running) {
            int choice = chooseOption("Order management", "All orders", "Filter by status");
            switch (choice) {
                case 1 -> runAction(() -> printOrderList(orderManagement.getAllOrders()));
                case 2 -> runAction(this::filterOrders);
                case 0 -> {
                    return;
                }
                default -> printError("Unknown option.");
            }
        }
    }

    private void filterOrders() {
        OrderStatus[] statuses = OrderStatus.values();
        String[] names = new String[statuses.length];
        for (int i = 0; i < statuses.length; i++) {
            names[i] = statuses[i].name();
        }
        int choice = chooseOption("Status", names);
        if (choice < 1 || choice > statuses.length) {
            throw new IllegalArgumentException("Unknown status.");
        }
        printOrderList(orderManagement.filterOrdersByStatus(statuses[choice - 1]));
    }

    // ------------------------------------------------------------------ input helpers

    private String readLine(String prompt) {
        out.print(prompt + ": ");
        if (!scanner.hasNextLine()) {
            running = false;
            return BACK;
        }
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (!running) {
                return 0;
            }
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                printError("Please enter a whole number.");
            }
        }
    }

    private void printError(String message) {
        out.println("Error: " + message);
    }

    private int chooseOption(String title, String... options) {
        out.println();
        out.println("--- " + title + " ---");
        for (int i = 0; i < options.length; i++) {
            out.println((i + 1) + ". " + options[i]);
        }
        out.println("0. " + (title.startsWith("Main menu") ? "Exit" : "Back"));
        return readInt("Choose");
    }

    private Optional<String> readOptional(String prompt) {
        String text = readLine(prompt);
        return text.isEmpty() ? Optional.empty() : Optional.of(text);
    }

    private String readWithDefault(String prompt, String currentValue) {
        String text = readLine(prompt + " [" + currentValue + "]");
        return text.isEmpty() ? currentValue : text;
    }

    private boolean readYesNo(String prompt) {
        return readLine(prompt + " (y/n)").equalsIgnoreCase("y");
    }

    private Money readMoney(String prompt) {
        return new Money(new BigDecimal(readLine(prompt)));
    }

    private Optional<Money> readOptionalMoney(String prompt) {
        return readOptional(prompt).map(text -> new Money(new BigDecimal(text)));
    }

    private List<String> readImages(String prompt) {
        return splitImages(readLine(prompt));
    }

    private static List<String> splitImages(String text) {
        List<String> images = new ArrayList<>();
        for (String part : text.split(",")) {
            if (!part.isBlank()) {
                images.add(part.trim());
            }
        }
        return images;
    }

    /**
     * Runs one user action and shows a friendly message if a business rule rejects it.
     * {@link NumberFormatException} is an {@link IllegalArgumentException}, so bad numbers are
     * reported here too.
     */
    private void runAction(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            printError(e.getMessage());
        }
    }

    private Optional<ProfileView> currentProfile() {
        return authentication.currentProfile();
    }
}
