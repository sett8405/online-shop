package org.example.cli;

import java.util.ArrayList;
import java.util.List;

/**
 * A numbered console menu built from a table of (label, action) options.
 *
 * <p>Replaces the hand-written {@code switch} of every menu: a new menu item is added with one
 * more {@link #option} call where the menu is built, and the code that shows menus and runs
 * the chosen action does not change (OCP).
 */
public final class Menu {

    private final String title;
    private final String zeroLabel;
    private final ConsoleIO io;
    private final List<String> labels;
    private final List<Runnable> actions;

    private Menu(String title, String zeroLabel, ConsoleIO io) {
        this.title = title;
        this.zeroLabel = zeroLabel;
        this.io = io;
        this.labels = new ArrayList<>();
        this.actions = new ArrayList<>();
    }

    /**
     * A top-level menu; choosing 0 exits the program.
     */
    public static Menu main(String title, ConsoleIO io) {
        return new Menu(title, "Exit", io);
    }

    /**
     * A sub-menu; choosing 0 goes back.
     */
    public static Menu sub(String title, ConsoleIO io) {
        return new Menu(title, "Back", io);
    }

    public Menu option(String label, Runnable action) {
        labels.add(label);
        actions.add(action);
        return this;
    }

    /**
     * Shows the menu once and runs the chosen action.
     *
     * @return false if the user chose 0, true otherwise
     */
    public boolean showOnce() {
        int choice = io.chooseOption(title, zeroLabel, labels);
        if (choice == 0) {
            return false;
        }
        if (choice < 0 || choice > actions.size()) {
            io.printError("Unknown option.");
            return true;
        }
        io.runAction(actions.get(choice - 1));
        return true;
    }

    /**
     * Shows the menu again and again until the user chooses 0 or the input ends.
     */
    public void loop() {
        while (io.isOpen() && showOnce()) {
            // the chosen action has already run
        }
    }
}
