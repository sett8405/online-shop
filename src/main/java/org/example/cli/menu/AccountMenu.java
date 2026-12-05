package org.example.cli.menu;

import java.util.Optional;
import org.example.cli.ConsoleIO;
import org.example.cli.Menu;
import org.example.service.AccountService;
import org.example.service.AuthenticationService;
import org.example.service.PasswordRecoveryService;
import org.example.service.ProfileView;

/**
 * Console screens for accounts (US01-US06): register, log in, log out, password recovery and
 * the "My account" menu.
 */
public class AccountMenu {

    private final ConsoleIO io;
    private final AccountService accounts;
    private final AuthenticationService authentication;
    private final PasswordRecoveryService recovery;

    public AccountMenu(ConsoleIO io, AccountService accounts,
                       AuthenticationService authentication, PasswordRecoveryService recovery) {
        this.io = io;
        this.accounts = accounts;
        this.authentication = authentication;
        this.recovery = recovery;
    }

    public void open() {
        Menu.sub("My account", io)
                .option("View profile", this::showProfile)
                .option("Edit profile", this::editProfile)
                .loop();
    }

    public void register() {
        Optional<String> email = io.readOptional("E-mail (leave empty to skip)");
        Optional<String> phone = io.readOptional("Mobile number (leave empty to skip)");
        String password = io.readLine("Password (at least 8 characters)");
        ProfileView profile = accounts.register(email, phone, password);
        io.println("Account " + profile.id() + " was created. You can log in now.");
    }

    public void login() {
        String identifier = io.readLine("E-mail or mobile number");
        String password = io.readLine("Password");
        ProfileView profile = authentication.login(identifier, password);
        io.println("Welcome, " + profile.fullName().orElse(profile.id()) + "!");
    }

    public void logout() {
        authentication.logout();
        io.println("You have logged out.");
    }

    public void recoverPassword() {
        String identifier = io.readLine("Registered e-mail or mobile number");
        String code = recovery.requestPasswordRecovery(identifier);
        io.println("[Simulated message] Your recovery code is " + code
                + ". It is valid for 5 minutes.");
        String enteredCode = io.readLine("Recovery code");
        String newPassword = io.readLine("New password (at least 8 characters)");
        recovery.resetPassword(identifier, enteredCode, newPassword);
        io.println("Your password was changed. You can log in now.");
    }

    private void showProfile() {
        ProfileView profile = accounts.getProfile();
        io.println("Id:      " + profile.id());
        io.println("Name:    " + profile.fullName().orElse("-"));
        io.println("E-mail:  " + profile.email().map(Object::toString).orElse("-"));
        io.println("Mobile:  " + profile.phone().map(Object::toString).orElse("-"));
        io.println("Role:    " + profile.role());
    }

    private void editProfile() {
        ProfileView profile = accounts.getProfile();
        io.println("Leave a field empty to keep its current value.");
        String name = io.readWithDefault("Full name", profile.fullName().orElse(""));
        String email = io.readWithDefault("E-mail",
                profile.email().map(Object::toString).orElse(""));
        String phone = io.readWithDefault("Mobile number",
                profile.phone().map(Object::toString).orElse(""));
        accounts.updateProfile(name, Optional.of(email), Optional.of(phone));
        io.println("Your profile was updated.");
    }
}
