package org.example.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.Quantity;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.ProductRepository;

/**
 * Manages the cart of the logged-in customer. Each customer has at most one cart.
 * Adding to the cart does not reserve stock.
 */
public class CartService {

    private final Map<String, Cart> carts;
    private final CurrentUserProvider currentUser;
    private final ProductRepository products;

    public CartService(CurrentUserProvider currentUser, ProductRepository products) {
        this.carts = new LinkedHashMap<>();
        this.currentUser = currentUser;
        this.products = products;
    }

    /**
     * Returns a copy of the logged-in customer's cart. An empty cart is created the first time.
     */
    public Cart getCart() {
        return copyOf(cartOfCurrentCustomer());
    }

    /**
     * Returns the cart total using the current product prices. An empty cart totals zero.
     */
    public Money calculateCartTotal() {
        Money total = new Money(BigDecimal.ZERO);
        for (CartItem item : cartOfCurrentCustomer().items().values()) {
            Product product = products.getById(item.productId());
            total = total.add(product.price().multiply(item.quantity().value()));
        }
        return total;
    }

    /**
     * Adds {@code amount} of a product. If it is already in the cart its quantity increases.
     *
     * @throws IllegalArgumentException if the amount is not positive or the product is unknown
     * @throws IllegalStateException    if the product is inactive or the stock is not enough
     */
    public void addProduct(String productId, int amount) {
        Cart cart = cartOfCurrentCustomer();
        Quantity quantity = new Quantity(amount);
        Product product = products.getById(productId);
        Quantity finalQuantity = new Quantity(totalQuantity(cart.quantityOf(productId), amount));
        requireAvailable(product, finalQuantity);
        cart.add(productId, quantity);
    }

    /**
     * Sets the quantity of a product that is already in the cart.
     *
     * @throws IllegalArgumentException if the product is not in the cart or the quantity
     *                                  is not positive
     * @throws IllegalStateException    if the stock is not enough
     */
    public void changeQuantity(String productId, int quantity) {
        Cart cart = cartOfCurrentCustomer();
        Quantity newQuantity = new Quantity(quantity);
        if (cart.quantityOf(productId) == 0) {
            throw new IllegalArgumentException("Product is not in the cart: " + productId);
        }
        requireAvailable(products.getById(productId), newQuantity);
        cart.changeQuantity(productId, newQuantity);
    }

    public void removeProduct(String productId) {
        cartOfCurrentCustomer().remove(productId);
    }

    public void clearCart() {
        cartOfCurrentCustomer().clear();
    }

    private Cart cartOfCurrentCustomer() {
        String customerId = currentUser.requireCustomerId();
        Cart cart = carts.get(customerId);
        if (cart == null) {
            cart = new Cart("C-" + (carts.size() + 1), customerId);
            carts.put(customerId, cart);
        }
        return cart;
    }

    private static int totalQuantity(int inCart, int added) {
        try {
            return Math.addExact(inCart, added);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Quantity is too large.", e);
        }
    }

    private static void requireAvailable(Product product, Quantity quantity) {
        if (!product.active()) {
            throw new IllegalStateException("Product is not available: " + product.name());
        }
        if (!product.canFulfill(quantity)) {
            throw new IllegalStateException("Not enough stock for " + product.name()
                    + ": only " + product.stock() + " left.");
        }
    }

    private static Cart copyOf(Cart cart) {
        Cart copy = new Cart(cart.id(), cart.ownerId());
        for (CartItem item : cart.items().values()) {
            copy.add(item.productId(), item.quantity());
        }
        return copy;
    }
}
