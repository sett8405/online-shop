package org.example.cli.menu;

import java.util.List;
import org.example.cli.ConsoleIO;
import org.example.cli.ConsoleViews;
import org.example.cli.Menu;
import org.example.model.PaymentAttempt;
import org.example.service.PaymentService;

/**
 * Console screens for payments (US23-US25).
 */
public class PaymentMenu {

    private final ConsoleIO io;
    private final ConsoleViews views;
    private final PaymentService payments;

    public PaymentMenu(ConsoleIO io, ConsoleViews views, PaymentService payments) {
        this.io = io;
        this.views = views;
        this.payments = payments;
    }

    public void open() {
        Menu.sub("Payments", io)
                .option("Pay an order",
                        () -> views.printAttempt(payments.payOrder(io.readLine("Order id"))))
                .option("Retry a failed payment",
                        () -> views.printAttempt(payments.retryPayment(io.readLine("Order id"))))
                .option("Payment attempts of an order", this::showPaymentAttempts)
                .loop();
    }

    private void showPaymentAttempts() {
        List<PaymentAttempt> attempts = payments.getPaymentsOfOrder(io.readLine("Order id"));
        if (attempts.isEmpty()) {
            io.println("This order has no payment attempts.");
        }
        for (PaymentAttempt attempt : attempts) {
            io.println(attempt.id() + " | " + attempt.createdAt().format(ConsoleViews.DATE_FORMAT)
                    + " | " + attempt.amount() + " | " + attempt.status());
        }
    }
}
