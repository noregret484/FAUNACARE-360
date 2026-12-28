package com.faunacare.faunacare360.util;

import jline.console.ConsoleReader;
import com.faunacare.faunacare360.exception.InputAbortedException;

import java.io.Console;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public final class ConsoleIO {
    private static final ConsoleReader consoleReader = createConsoleReader();
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private ConsoleIO() {}

    private static ConsoleReader createConsoleReader() {
        try {
            return new ConsoleReader();
        } catch (IOException e) {
            throw new IllegalStateException("Unable to initialize console input.", e);
        }
    }

    private static String readLine() {
        try {
            return consoleReader.readLine();
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read console input.", e);
        }
    }

    public static String readString(String prompt, boolean required) {
        while (true) {
            String promptText = "  " + UITheme.BOLD_CYAN + ">> " + UITheme.WHITE + prompt + " " + UITheme.GRAY + "(0 to exit)" + UITheme.WHITE + ": " + UITheme.RESET;
            String input = rawReadLine(promptText).trim();
            if ("0".equals(input) || "exit".equalsIgnoreCase(input)) {
                throw new InputAbortedException("User cancelled operation.");
            }
            if (!required || !input.isEmpty()) {
                return input;
            }
            UITheme.printWarning("Value cannot be empty. Please enter a valid string.");
        }
    }

    public static String readName(String prompt, boolean required) {
        while (true) {
            String promptText = "  " + UITheme.BOLD_CYAN + ">> " + UITheme.WHITE + prompt + " " + UITheme.GRAY + "(letters only, no numbers, 0 to exit)" + UITheme.WHITE + ": " + UITheme.RESET;
            String input = rawReadLine(promptText).trim();
            if ("0".equals(input) || "exit".equalsIgnoreCase(input)) {
                throw new InputAbortedException("User cancelled operation.");
            }
            if (!required && input.isEmpty()) {
                return input;
            }
            if (input.isEmpty()) {
                UITheme.printWarning("Name cannot be empty.");
                continue;
            }
            if (input.matches(".*\\d.*")) {
                UITheme.printWarning("Name cannot contain numbers (e.g., '.123'). Please enter letters only.");
                continue;
            }
            if (!input.matches("^[a-zA-Z]+([ '-][a-zA-Z]+)*$")) {
                UITheme.printWarning("Name cannot contain special characters (like . , @ # $ % etc.). Letters only.");
                continue;
            }
            if (input.length() < 2 || input.length() > 60) {
                UITheme.printWarning("Name must be between 2 and 60 characters.");
                continue;
            }
            return input;
        }
    }

    public static String readUsername(String prompt) {
        while (true) {
            String promptText = "  " + UITheme.BOLD_CYAN + ">> " + UITheme.WHITE + prompt + " " + UITheme.GRAY + "(letters only, no numbers, 0 to exit)" + UITheme.WHITE + ": " + UITheme.RESET;
            String input = rawReadLine(promptText).trim();
            if ("0".equals(input) || "exit".equalsIgnoreCase(input)) {
                throw new InputAbortedException("User cancelled operation.");
            }
            if (input.matches(".*\\d.*")) {
                UITheme.printWarning("You cannot enter a username with numbers (e.g., 'rajeev123'). Please enter again.");
                continue;
            }
            if (input.length() < 3 || input.length() > 30) {
                UITheme.printWarning("Username must be between 3 and 30 characters.");
                continue;
            }
            if (!input.matches("^[a-zA-Z][a-zA-Z._-]{1,28}[a-zA-Z]$")) {
                UITheme.printWarning("Username must start and end with a letter, and contain only letters, dots, underscores, or hyphens.");
                continue;
            }
            return input;
        }
    }

    public static String readEmail(String prompt) {
        while (true) {
            String promptText = "  " + UITheme.BOLD_CYAN + ">> " + UITheme.WHITE + prompt + " " + UITheme.GRAY + "(e.g. user@domain.com, 0 to exit)" + UITheme.WHITE + ": " + UITheme.RESET;
            String email = rawReadLine(promptText).trim();
            if ("0".equals(email) || "exit".equalsIgnoreCase(email)) {
                throw new InputAbortedException("User cancelled operation.");
            }
            if (email.length() <= 100 && email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) return email;
            UITheme.printWarning("Enter a valid email address (maximum 100 characters).");
        }
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            String promptText = UITheme.formatPrompt(prompt, min, max);
            String input = rawReadLine(promptText).trim();
            if ("exit".equalsIgnoreCase(input) || (min > 0 && "0".equals(input))) {
                throw new InputAbortedException("User cancelled operation.");
            }
            try {
                int val = Integer.parseInt(input);
                if (val >= min && val <= max) return val;
                UITheme.printWarning("Value must be between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                UITheme.printWarning("Invalid number format. Please enter an integer.");
            }
        }
    }

    public static BigDecimal readBigDecimal(String prompt, BigDecimal min) {
        while (true) {
            String promptText = "  " + UITheme.BOLD_CYAN + ">> " + UITheme.WHITE + prompt + " " + UITheme.GRAY + "(0 or 'exit' to return)" + UITheme.WHITE + ": " + UITheme.RESET;
            String input = rawReadLine(promptText).trim();
            if ("0".equals(input) || "exit".equalsIgnoreCase(input)) {
                throw new InputAbortedException("User cancelled operation.");
            }
            try {
                BigDecimal val = new BigDecimal(input);
                if (val.compareTo(min) >= 0) return val;
                UITheme.printWarning("Value cannot be less than " + min + ".");
            } catch (Exception e) {
                UITheme.printWarning("Invalid decimal number format.");
            }
        }
    }

    public static LocalDate readDate(String prompt, boolean allowPast) {
        while (true) {
            String promptText = "  " + UITheme.BOLD_CYAN + ">> " + UITheme.WHITE + prompt + " " + UITheme.GRAY + "(YYYY-MM-DD, 0 to return)" + UITheme.WHITE + ": " + UITheme.RESET;
            String input = rawReadLine(promptText).trim();
            if ("0".equals(input) || "exit".equalsIgnoreCase(input)) {
                throw new InputAbortedException("User cancelled operation.");
            }
            try {
                LocalDate date = LocalDate.parse(input, DATE_FMT);
                if (!allowPast && date.isBefore(LocalDate.now())) {
                    UITheme.printWarning("Date cannot be in the past.");
                    continue;
                }
                if (allowPast && date.isAfter(LocalDate.now())) {
                    UITheme.printWarning("Date cannot be in the future.");
                    continue;
                }
                return date;
            } catch (Exception e) {
                UITheme.printWarning("Invalid date format. Use YYYY-MM-DD.");
            }
        }
    }

    public static boolean readConfirmation(String prompt) {
        String promptText = "  " + UITheme.BOLD_CYAN + ">> " + UITheme.WHITE + prompt + " " + UITheme.BOLD_YELLOW + "(y/N, 0 to return)" + UITheme.WHITE + ": " + UITheme.RESET;
        String res = rawReadLine(promptText).trim().toLowerCase();
        if ("0".equals(res) || "exit".equalsIgnoreCase(res)) {
            throw new InputAbortedException("User cancelled operation.");
        }
        return res.equals("y") || res.equals("yes");
    }

    public static String readPassword(String prompt) {
        String promptText = "  " + UITheme.BOLD_CYAN + ">> " + UITheme.WHITE + prompt + " " + UITheme.GRAY + "[0/exit to return]" + UITheme.WHITE + ": " + UITheme.RESET;
        String password = null;

        try {
            password = rawReadLine(promptText, '*');
        } catch (Exception e) {
            Console console = System.console();
            if (console != null) {
                char[] chars = console.readPassword("%s", promptText);
                if (chars != null) {
                    password = new String(chars);
                }
            }
        }

        if (password == null) {
            throw new InputAbortedException("User cancelled password entry.");
        }
        String trimmed = password.trim();
        if ("0".equals(trimmed) || "exit".equalsIgnoreCase(trimmed)) {
            throw new InputAbortedException("User cancelled password entry.");
        }
        return password;
    }

    public static void pause() {
        System.out.println("\n  " + UITheme.GRAY + "Press [Enter] to continue..." + UITheme.RESET);
        readLine();
    }

    private static String rawReadLine(String prompt) {
        try {
            String input = consoleReader.readLine(prompt);
            return input;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read console input.", e);
        }
    }

    private static String rawReadLine(String prompt, char mask) {
        try {
            String input = consoleReader.readLine(prompt, Character.valueOf(mask));
            return input;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read console input.", e);
        }
    }
}
