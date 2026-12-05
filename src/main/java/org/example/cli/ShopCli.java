package org.example.cli;

import java.util.Map;
import java.util.Optional;
import org.example.model.UserRole;
import org.example.service.AuthenticationService;
import org.example.service.ProfileView;

/**
 * The main loop of the console application. On each turn it shows the main menu that fits
 * the logged-in user's role. The menus themselves are built outside (in
 * {@link ShopCliFactory}), so supporting a new role means registering one more menu, not
 * changing this loop (OCP).
 */
public class ShopCli {

    private final ConsoleIO io;
    private final AuthenticationService authentication;
    private final Menu guestMenu;
    private final Map<UserRole, Menu> roleMenus;

    public ShopCli(ConsoleIO io, AuthenticationService authentication, Menu guestMenu,
                   Map<UserRole, Menu> roleMenus) {
        this.io = io;
        this.authentication = authentication;
        this.guestMenu = guestMenu;
        this.roleMenus = Map.copyOf(roleMenus);
    }

    public void run() {
        io.println("=== Welcome to the Online Shop ===");
        boolean running = true;
        while (running && io.isOpen()) {
            running = currentMenu().showOnce();
        }
        io.println("Goodbye!");
    }

    private Menu currentMenu() {
        Optional<ProfileView> profile = authentication.currentProfile();
        if (profile.isEmpty()) {
            return guestMenu;
        }
        Menu menu = roleMenus.get(profile.get().role());
        if (menu == null) {
            throw new IllegalStateException("No menu for role " + profile.get().role());
        }
        return menu;
    }
}
