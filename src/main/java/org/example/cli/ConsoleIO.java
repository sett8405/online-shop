package org.example.cli;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import org.example.model.Money;

/**
 * Reads and writes plain console text: prompts, numbers, yes/no answers, numbered option lists
 * and error messages. It knows nothing about the shop (SRP).
 */
public class ConsoleIO {

    private static final String BACK = "0";

    private final Scanner scanner;
    private final PrintStream out;
    private boolean open;

    public ConsoleIO(Scanner scanner, PrintStream out) {
        this.scanner = scanner;
        this.out = out;
        this.open = true;
    }

    /**
     * Returns false once the input has ended.
     */
    public boolean isOpen() {
        return open;
    }

    public void println(String text) {
        out.println(text);
    }

    public void println() {
        out.println();
    }

    public void printError(String message) {
        out.println("Error: " + message);
    }

    /**
     * Reads one trimmed line. When the input ends it returns "0", the code for going back.
     */
    public String readLine(String prompt) {
        out.print(prompt + ": ");
        if (!scanner.hasNextLine()) {
            open = false;
            return BACK;
        }
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (!open) {
                return 0;
            }
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                printError("Please enter a whole number.");
            }
        }
    }

    /**
     * Prints a numbered list of options with "0" for {@code zeroLabel} and reads the choice.
     */
    public int chooseOption(String title, String zeroLabel, List<String> options) {
        out.println();
        out.println("--- " + title + " ---");
        for (int i = 0; i < options.size(); i++) {
            out.println((i + 1) + ". " + options.get(i));
        }
        out.println("0. " + zeroLabel);
        return readInt("Choose");
    }

    public Optional<String> readOptional(String prompt) {
        String text = readLine(prompt);
        return text.isEmpty() ? Optional.empty() : Optional.of(text);
    }

    public String readWithDefault(String prompt, String currentValue) {
        String text = readLine(prompt + " [" + currentValue + "]");
        return text.isEmpty() ? currentValue : text;
    }

    public boolean readYesNo(String prompt) {
        return readLine(prompt + " (y/n)").equalsIgnoreCase("y");
    }

    public Money readMoney(String prompt) {
        return new Money(new BigDecimal(readLine(prompt)));
    }

    public Optional<Money> readOptionalMoney(String prompt) {
        return readOptional(prompt).map(text -> new Money(new BigDecimal(text)));
    }

    public List<String> readImages(String prompt) {
        return splitImages(readLine(prompt));
    }

    public static List<String> splitImages(String text) {
        List<String> images = new ArrayList<>();
        for (String part : text.split(",")) {
            if (!part.isBlank()) {
                images.add(part.trim());
            }
        }
        return images;
    }

    /**
     * Runs one user action and shows a friendly message if a business rule rejects it.
     * {@link NumberFormatException} is an {@link IllegalArgumentException}, so bad numbers are
     * reported here too.
     */
    public void runAction(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            printError(e.getMessage());
        }
    }
}
