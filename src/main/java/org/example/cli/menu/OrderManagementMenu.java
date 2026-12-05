package org.example.cli.menu;

import java.util.ArrayList;
import java.util.List;
import org.example.cli.ConsoleIO;
import org.example.cli.ConsoleViews;
import org.example.cli.Menu;
import org.example.model.OrderStatus;
import org.example.service.OrderManagementService;

/**
 * Console screens for the admin's order management.
 */
public class OrderManagementMenu {

    private final ConsoleIO io;
    private final ConsoleViews views;
    private final OrderManagementService orders;

    public OrderManagementMenu(ConsoleIO io, ConsoleViews views, OrderManagementService orders) {
        this.io = io;
        this.views = views;
        this.orders = orders;
    }

    public void open() {
        Menu.sub("Order management", io)
                .option("All orders", () -> views.printOrderList(orders.getAllOrders()))
                .option("Filter by status", this::filterOrders)
                .loop();
    }

    private void filterOrders() {
        OrderStatus[] statuses = OrderStatus.values();
        List<String> names = new ArrayList<>();
        for (OrderStatus status : statuses) {
            names.add(status.name());
        }
        int choice = io.chooseOption("Status", "Back", names);
        if (choice < 1 || choice > statuses.length) {
            throw new IllegalArgumentException("Unknown status.");
        }
        views.printOrderList(orders.filterOrdersByStatus(statuses[choice - 1]));
    }
}
