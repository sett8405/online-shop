package org.example.cli;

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
import org.example.service.ReviewService;

/**
 * The application services that the console menus use, built by {@code Main}.
 */
public record ShopServices(
        AuthenticationService authentication,
        AccountService accounts,
        PasswordRecoveryService passwordRecovery,
        AddressService addresses,
        CategoryService categories,
        CatalogService catalog,
        CartService carts,
        OrderService orders,
        PaymentService payments,
        ReviewService reviews,
        InventoryService inventory,
        ProductManagementService productManagement,
        OrderManagementService orderManagement) {
}
