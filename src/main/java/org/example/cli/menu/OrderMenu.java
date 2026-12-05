package org.example.cli.menu;

import java.util.List;
import org.example.cli.ConsoleIO;
import org.example.cli.ConsoleViews;
import org.example.cli.Menu;
import org.example.model.Order;
import org.example.model.SavedAddress;
import org.example.service.AddressService;
import org.example.service.OrderService;
import org.example.service.PaymentService;

/**
 * Console screens for the customer's orders (US20-US22, US26-US27), including checkout.
 */
public class OrderMenu {

    private final ConsoleIO io;
    private final ConsoleViews views;
    private final OrderService orders;
    private final AddressService addresses;
    private final PaymentService payments;

    public OrderMenu(ConsoleIO io, ConsoleViews views, OrderService orders,
                     AddressService addresses, PaymentService payments) {
        this.io = io;
        this.views = views;
        this.orders = orders;
        this.addresses = addresses;
        this.payments = payments;
    }

    public void open() {
        Menu.sub("My orders", io)
                .option("Checkout cart", this::checkout)
                .option("Choose shipping address for an order",
                        () -> chooseShippingAddress(io.readLine("Order id")))
                .option("Order history", () -> views.printOrderList(orders.getOrderHistory()))
                .option("Order details", () -> views.printOrderDetails(
                        orders.getOrderDetails(io.readLine("Order id"))))
                .loop();
    }

    private void checkout() {
        Order order = orders.startCheckout();
        io.println("Order " + order.id() + " was created:");
        views.printOrderItems(order);
        if (!chooseShippingAddress(order.id())) {
            return;
        }
        io.println("Final amount to pay: " + orders.getFinalAmount(order.id()));
        if (io.readYesNo("Pay now?")) {
            views.printAttempt(payments.payOrder(order.id()));
        } else {
            io.println("You can pay later from the Payments menu.");
        }
    }

    private boolean chooseShippingAddress(String orderId) {
        List<SavedAddress> saved = addresses.getAddresses();
        if (saved.isEmpty()) {
            io.println("You have no saved address. Add one in 'My addresses', then choose it"
                    + " for order " + orderId + " in 'My orders'.");
            return false;
        }
        views.printAddresses(saved);
        orders.selectShippingAddress(orderId, io.readLine("Address id"));
        io.println("The shipping address of order " + orderId + " was set.");
        return true;
    }
}
