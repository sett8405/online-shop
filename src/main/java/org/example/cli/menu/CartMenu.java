package org.example.cli.menu;

import org.example.cli.ConsoleIO;
import org.example.cli.Menu;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Money;
import org.example.model.Product;
import org.example.service.CartService;
import org.example.service.CatalogService;

/**
 * Console screens for the customer's cart (US15-US19).
 */
public class CartMenu {

    private final ConsoleIO io;
    private final CartService carts;
    private final CatalogService catalog;

    public CartMenu(ConsoleIO io, CartService carts, CatalogService catalog) {
        this.io = io;
        this.carts = carts;
        this.catalog = catalog;
    }

    public void open() {
        Menu.sub("My cart", io)
                .option("View cart", this::showCart)
                .option("Add product", this::addToCart)
                .option("Change quantity", this::changeQuantity)
                .option("Remove product", this::removeFromCart)
                .option("Empty cart", this::emptyCart)
                .loop();
    }

    private void showCart() {
        Cart cart = carts.getCart();
        if (cart.isEmpty()) {
            io.println("Your cart is empty. Total: " + carts.calculateCartTotal());
            return;
        }
        for (CartItem item : cart.items().values()) {
            io.println(describeCartItem(item));
        }
        io.println("Total: " + carts.calculateCartTotal());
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
        String productId = io.readLine("Product id");
        int amount = io.readInt("Quantity");
        carts.addProduct(productId, amount);
        io.println("The product was added to your cart.");
    }

    private void changeQuantity() {
        showCart();
        String productId = io.readLine("Product id");
        int quantity = io.readInt("New quantity");
        carts.changeQuantity(productId, quantity);
        io.println("The quantity was changed.");
    }

    private void removeFromCart() {
        showCart();
        carts.removeProduct(io.readLine("Product id to remove"));
        io.println("The product was removed from your cart.");
    }

    private void emptyCart() {
        if (io.readYesNo("Remove all products from your cart?")) {
            carts.clearCart();
            io.println("Your cart is empty now. Total: " + carts.calculateCartTotal());
        }
    }
}
