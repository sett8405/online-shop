package org.example.cli;

import java.util.List;
import java.util.Map;
import org.example.cli.menu.AccountMenu;
import org.example.cli.menu.AddressMenu;
import org.example.cli.menu.CartMenu;
import org.example.cli.menu.CatalogMenu;
import org.example.cli.menu.OrderManagementMenu;
import org.example.cli.menu.OrderMenu;
import org.example.cli.menu.PaymentMenu;
import org.example.cli.menu.ProductManagementMenu;
import org.example.cli.menu.ReviewMenu;
import org.example.model.UserRole;
import org.example.service.catalog.ProductSortStrategy;

/**
 * Builds the console application: the feature menus and the three main menus (guest,
 * customer, admin). The items of each main menu are listed here as data.
 */
public final class ShopCliFactory {

    private ShopCliFactory() {
    }

    public static ShopCli create(ConsoleIO io, ShopServices s,
                                 List<ProductSortStrategy> sortStrategies) {
        ConsoleViews views = new ConsoleViews(io);
        AccountMenu account = new AccountMenu(io, s.accounts(), s.authentication(),
                s.passwordRecovery());
        AddressMenu addresses = new AddressMenu(io, views, s.addresses());
        CatalogMenu catalog = new CatalogMenu(io, views, s.catalog(), s.categories(),
                s.reviews(), sortStrategies);
        CartMenu cart = new CartMenu(io, s.carts(), s.catalog());
        OrderMenu orders = new OrderMenu(io, views, s.orders(), s.addresses(), s.payments());
        PaymentMenu payments = new PaymentMenu(io, views, s.payments());
        ReviewMenu reviews = new ReviewMenu(io, views, s.reviews());
        ProductManagementMenu productManagement = new ProductManagementMenu(io, views,
                s.inventory(), s.productManagement(), s.categories());
        OrderManagementMenu orderManagement =
                new OrderManagementMenu(io, views, s.orderManagement());

        Menu guest = Menu.main("Main menu (guest)", io)
                .option("Register", account::register)
                .option("Log in", account::login)
                .option("Recover password", account::recoverPassword)
                .option("Browse products", catalog::open);

        Menu customer = Menu.main("Main menu (customer)", io)
                .option("My account", account::open)
                .option("My addresses", addresses::open)
                .option("Browse products", catalog::open)
                .option("My cart", cart::open)
                .option("My orders", orders::open)
                .option("Payments", payments::open)
                .option("Reviews and ratings", reviews::open)
                .option("Log out", account::logout);

        Menu admin = Menu.main("Main menu (admin)", io)
                .option("Products and inventory", productManagement::open)
                .option("Order management", orderManagement::open)
                .option("Browse products", catalog::open)
                .option("Log out", account::logout);

        return new ShopCli(io, s.authentication(), guest,
                Map.of(UserRole.CUSTOMER, customer, UserRole.ADMIN, admin));
    }
}
