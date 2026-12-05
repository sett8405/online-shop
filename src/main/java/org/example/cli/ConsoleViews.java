package org.example.cli;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.OptionalDouble;
import org.example.model.Category;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.PaymentAttempt;
import org.example.model.PaymentResult;
import org.example.model.PaymentStatus;
import org.example.model.Product;
import org.example.model.SavedAddress;
import org.example.service.PublicReviewView;

/**
 * Turns shop objects into console text. The menus share it, so a change of output format is
 * made in one place.
 */
public class ConsoleViews {

    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ConsoleIO io;

    public ConsoleViews(ConsoleIO io) {
        this.io = io;
    }

    public void printProducts(List<Product> list) {
        if (list.isEmpty()) {
            io.println("No products were found.");
            return;
        }
        for (Product product : list) {
            io.println(product.id() + " | " + product.name() + " | price " + product.price()
                    + " | " + product.brand() + " | stock " + product.stock()
                    + " | rating " + formatRating(product));
        }
    }

    public String formatRating(Product product) {
        OptionalDouble average = product.averageRating();
        if (average.isEmpty()) {
            return "no ratings";
        }
        return String.format("%.1f (%d)", average.getAsDouble(), product.ratings().size());
    }

    public void printCategories(List<Category> categories) {
        if (categories.isEmpty()) {
            io.println("There are no categories.");
        }
        for (Category category : categories) {
            io.println(category.id() + " - " + category.name());
        }
    }

    public void printAddresses(List<SavedAddress> addresses) {
        if (addresses.isEmpty()) {
            io.println("You have no saved addresses.");
            return;
        }
        for (SavedAddress address : addresses) {
            io.println(address.id() + " [" + address.title().orElse("no title") + "] "
                    + address.details());
        }
    }

    public void printOrderList(List<Order> list) {
        if (list.isEmpty()) {
            io.println("No orders were found.");
            return;
        }
        for (Order order : list) {
            io.println(order.id() + " | customer " + order.customerId() + " | "
                    + order.createdAt().format(DATE_FORMAT) + " | " + order.status()
                    + " | total " + order.total());
        }
    }

    public void printOrderDetails(Order order) {
        io.println("Order " + order.id() + " (" + order.status() + "), created "
                + order.createdAt().format(DATE_FORMAT));
        printOrderItems(order);
        io.println("Shipping address: "
                + order.shippingAddress().map(Object::toString).orElse("not chosen yet"));
        order.paidAt().ifPresent(time -> io.println("Paid at: " + time.format(DATE_FORMAT)));
    }

    public void printOrderItems(Order order) {
        for (OrderItem item : order.items()) {
            io.println("  " + item.productName() + " | " + item.quantity() + " x "
                    + item.unitPrice() + " = " + item.subtotal());
        }
        io.println("  Total: " + order.total());
    }

    public void printAttempt(PaymentAttempt attempt) {
        String message = attempt.result().map(PaymentResult::message).orElse("");
        io.println("Payment " + attempt.id() + " for order " + attempt.orderId() + ": "
                + attempt.status() + " (" + attempt.amount() + "). " + message);
        if (attempt.status() == PaymentStatus.CONFIRMED) {
            io.println("Your order is paid. Thank you!");
        } else {
            io.println("Your order is not paid. You can retry from the Payments menu.");
        }
    }

    public void printReviews(List<PublicReviewView> list) {
        if (list.isEmpty()) {
            io.println("No reviews yet.");
            return;
        }
        io.println("Reviews:");
        for (PublicReviewView review : list) {
            io.println("  " + review.publicAuthor() + " ("
                    + review.createdAt().format(DATE_FORMAT) + "): " + review.text());
        }
    }
}
