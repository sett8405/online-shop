package org.example.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.example.model.AddressDetails;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.Product;
import org.example.model.SavedAddress;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.CustomerAddressBook;
import org.example.service.port.ProductRepository;
import org.example.service.port.StockRecorder;

/**
 * Manages checkout, the shipping address, order history and order management by the admin.
 * Orders are stored in memory. Every order returned to the caller is an independent copy.
 */
public class OrderService {

    private final Map<String, Order> orders;
    private final CurrentUserProvider currentUser;
    private final CustomerAddressBook addressBook;
    private final CartService carts;
    private final ProductRepository products;
    private final StockRecorder stock;

    public OrderService(CurrentUserProvider currentUser, CustomerAddressBook addressBook,
                        CartService carts, ProductRepository products, StockRecorder stock) {
        this.orders = new LinkedHashMap<>();
        this.currentUser = currentUser;
        this.addressBook = addressBook;
        this.carts = carts;
        this.products = products;
        this.stock = stock;
    }

    /**
     * Creates a DRAFT order from the logged-in customer's cart. Item prices are fixed at the
     * current system prices. The cart itself does not change.
     *
     * @throws IllegalStateException if the cart is empty, or a product is inactive or does not
     *                               have enough stock
     */
    public Order startCheckout() {
        String customerId = currentUser.requireCustomerId();
        Cart cart = carts.getCart();
        if (cart.isEmpty()) {
            throw new IllegalStateException("Your cart is empty.");
        }
        List<OrderItem> items = new ArrayList<>();
        for (CartItem cartItem : cart.items().values()) {
            Product product = products.getById(cartItem.productId());
            if (!product.canFulfill(cartItem.quantity())) {
                throw new IllegalStateException(product.name()
                        + " is not available in the requested quantity.");
            }
            items.add(new OrderItem(product.id(), product.name(), product.price(),
                    cartItem.quantity()));
        }
        String id = "O-" + (orders.size() + 1);
        Order order = new Order(id, customerId, items, LocalDateTime.now());
        orders.put(id, order);
        return copyOf(order);
    }

    /**
     * Sets one of the logged-in customer's saved addresses as the shipping address of an order.
     * The order keeps its own copy of the address.
     *
     * @throws IllegalArgumentException if the order or the address does not belong to the customer
     * @throws IllegalStateException    if the order is already paid
     */
    public void selectShippingAddress(String orderId, String addressId) {
        Order order = getOwnedOrder(orderId);
        AddressDetails address = null;
        for (SavedAddress savedAddress : addressBook.getAddresses()) {
            if (savedAddress.id().equals(addressId)) {
                address = savedAddress.details();
            }
        }
        if (address == null) {
            throw new IllegalArgumentException("Address not found: " + addressId);
        }
        order.assignAddress(address);
    }

    public Money getFinalAmount(String orderId) {
        return getOwnedOrder(orderId).total();
    }

    /**
     * Returns copies of the logged-in customer's orders.
     */
    public List<Order> getOrderHistory() {
        String customerId = currentUser.requireCustomerId();
        List<Order> result = new ArrayList<>();
        for (Order order : orders.values()) {
            if (order.customerId().equals(customerId)) {
                result.add(copyOf(order));
            }
        }
        return result;
    }

    /**
     * Returns a copy of one of the logged-in customer's orders.
     *
     * @throws IllegalArgumentException if the order does not belong to the customer
     */
    public Order getOrderDetails(String orderId) {
        return copyOf(getOwnedOrder(orderId));
    }

    /**
     * Returns copies of all orders. Admin only.
     */
    public List<Order> getAllOrders() {
        currentUser.requireAdminId();
        List<Order> result = new ArrayList<>();
        for (Order order : orders.values()) {
            result.add(copyOf(order));
        }
        return result;
    }

    /**
     * Returns copies of the orders with {@code status}. Admin only.
     */
    public List<Order> filterOrdersByStatus(OrderStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Order status is required.");
        }
        List<Order> result = new ArrayList<>();
        for (Order order : getAllOrders()) {
            if (order.status() == status) {
                result.add(order);
            }
        }
        return result;
    }

    /**
     * Returns true if the customer has a paid order that contains the product.
     */
    public boolean hasPurchased(String customerId, String productId) {
        for (Order order : orders.values()) {
            if (order.customerId().equals(customerId) && order.status() == OrderStatus.PAID
                    && order.containsProduct(productId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Marks an order as paid and decreases the stock of its products exactly once.
     * The stock is checked again first, so nothing changes if a product is no longer available.
     * Called only by {@link PaymentService}.
     *
     * @throws IllegalStateException if the order is not payable or the stock is not enough
     */
    void completePayment(String orderId, String paymentId, Money amount) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        for (OrderItem item : order.items()) {
            if (!products.getById(item.productId()).canFulfill(item.quantity())) {
                throw new IllegalStateException(item.productName()
                        + " is no longer available in the ordered quantity.");
            }
        }
        order.markPaid(paymentId, amount, LocalDateTime.now());
        for (OrderItem item : order.items()) {
            stock.recordSale(item.productId(), item.quantity(), order.customerId());
        }
    }

    private Order getOwnedOrder(String orderId) {
        String customerId = currentUser.requireCustomerId();
        Order order = orders.get(orderId);
        if (order == null || !order.customerId().equals(customerId)) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        return order;
    }

    private static Order copyOf(Order order) {
        Order copy = new Order(order.id(), order.customerId(), order.items(), order.createdAt());
        order.shippingAddress().ifPresent(copy::assignAddress);
        if (order.status() == OrderStatus.PAID) {
            copy.markPaid(order.confirmedPaymentId().get(), order.total(), order.paidAt().get());
        }
        return copy;
    }
}
