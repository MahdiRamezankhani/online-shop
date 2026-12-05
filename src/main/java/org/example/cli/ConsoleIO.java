package org.example.cli;

import java.io.PrintStream;
import java.util.Scanner;

/**
 * Thin console adapter: reads lines and writes formatted text.
 *
 * <p>Menu classes contain presentation flow only; all input parsing details live here.</p>
 */
public class ConsoleIO {

    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleIO(Scanner scanner) {
        this(scanner, System.out);
    }

    public ConsoleIO(Scanner scanner, PrintStream out) {
        this.scanner = scanner;
        this.out = out;
    }

    public void println(String message) {
        out.println(message);
    }

    public void println() {
        out.println();
    }

    public void printf(String format, Object... args) {
        out.printf(format, args);
    }

    public void print(String text) {
        out.print(text);
    }

    public String readLine() {
        return scanner.nextLine();
    }

    public String readLine(String prompt) {
        out.print(prompt);
        return scanner.nextLine();
    }

    public String readTrimmed() {
        return scanner.nextLine().trim();
    }

    public String readTrimmed(String prompt) {
        out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        String raw = readTrimmed(prompt);
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Please enter a valid integer: '" + raw + "'.");
        }
    }

    public double readDouble(String prompt) {
        String raw = readTrimmed(prompt);
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Please enter a valid number: '" + raw + "'.");
        }
    }

    public boolean readYesNo(String prompt) {
        return "y".equalsIgnoreCase(readTrimmed(prompt));
    }
}
