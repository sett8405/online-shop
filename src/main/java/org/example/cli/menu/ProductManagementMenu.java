package org.example.cli.menu;

import java.math.BigDecimal;
import java.util.List;
import org.example.cli.ConsoleIO;
import org.example.cli.ConsoleViews;
import org.example.cli.Menu;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.StockChange;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.ProductManagementService;

/**
 * Console screens for the admin's product and inventory management (US28-US29, US33-US36).
 */
public class ProductManagementMenu {

    private final ConsoleIO io;
    private final ConsoleViews views;
    private final InventoryService inventory;
    private final ProductManagementService management;
    private final CategoryService categories;

    public ProductManagementMenu(ConsoleIO io, ConsoleViews views, InventoryService inventory,
                                 ProductManagementService management,
                                 CategoryService categories) {
        this.io = io;
        this.views = views;
        this.inventory = inventory;
        this.management = management;
        this.categories = categories;
    }

    public void open() {
        Menu.sub("Products and inventory", io)
                .option("Inventory", this::showInventory)
                .option("Create product", this::createProduct)
                .option("Edit product", this::editProduct)
                .option("Deactivate product", this::deactivateProduct)
                .option("Increase stock", () -> changeStock(true))
                .option("Decrease stock", () -> changeStock(false))
                .option("Stock history of a product", this::showStockHistory)
                .loop();
    }

    private void showInventory() {
        for (Product product : inventory.getInventory()) {
            io.println(product.id() + " | " + product.name() + " | stock " + product.stock()
                    + " | " + (product.active() ? "active" : "inactive"));
        }
    }

    private void createProduct() {
        String name = io.readLine("Name");
        String description = io.readLine("Description");
        Money price = io.readMoney("Price");
        int stock = io.readInt("Stock");
        String brand = io.readLine("Brand");
        List<String> images = io.readImages("Image addresses, separated by commas (optional)");
        views.printCategories(categories.getActiveCategories());
        String categoryId = io.readLine("Category id");
        Product product = management.createProduct(name, description, price, stock, brand,
                images, categoryId);
        io.println("Product " + product.id() + " was created.");
    }

    private void editProduct() {
        Product current = findInInventory(io.readLine("Product id"));
        io.println("Leave a field empty to keep its current value.");
        String name = io.readWithDefault("Name", current.name());
        String description = io.readWithDefault("Description", current.description());
        String priceText = io.readWithDefault("Price", current.price().toString());
        String stockText = io.readWithDefault("Stock", String.valueOf(current.stock()));
        String brand = io.readWithDefault("Brand", current.brand());
        String imagesText = io.readWithDefault("Images (comma separated)",
                String.join(",", current.images()));
        String categoryId = io.readWithDefault("Category id", current.categoryId());
        management.editProduct(current.id(), name, description,
                new Money(new BigDecimal(priceText)), Integer.parseInt(stockText), brand,
                ConsoleIO.splitImages(imagesText), categoryId);
        io.println("Product " + current.id() + " was updated.");
    }

    private void deactivateProduct() {
        String id = io.readLine("Product id");
        if (io.readYesNo("Deactivate product " + id + "?")) {
            management.deactivateProduct(id);
            io.println("Product " + id + " is inactive now.");
        }
    }

    private void changeStock(boolean increase) {
        String productId = io.readLine("Product id");
        int amount = io.readInt("Amount");
        if (amount <= 0) {
            throw new IllegalArgumentException("The amount must be a positive number.");
        }
        StockChange change = inventory.changeStock(productId, increase ? amount : -amount);
        io.println("Stock changed from " + change.before() + " to " + change.after() + ".");
    }

    private void showStockHistory() {
        Product product = findInInventory(io.readLine("Product id"));
        List<StockChange> history = product.stockHistory();
        if (history.isEmpty()) {
            io.println("No stock changes yet. Current stock: " + product.stock());
            return;
        }
        for (StockChange change : history) {
            io.println(change.changedAt().format(ConsoleViews.DATE_FORMAT) + " | "
                    + change.type() + " " + change.amount() + " | " + change.before() + " -> "
                    + change.after() + " | by " + change.actorId());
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
}
