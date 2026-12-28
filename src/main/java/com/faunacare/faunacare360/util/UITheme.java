package com.faunacare.faunacare360.util;

import java.util.regex.Pattern;

/**
 * Enterprise Solid-Frame TUI Theme and Box Renderer for FaunaCare 360.
 * Uses a 100% solid, gapless, universal ASCII block frame (#) to guarantee
 * that no gaps appear in any font, and that no Greek character corruption
 * (such as Greek or mangled symbols) ever occurs in any Windows terminal or PowerShell session.
 */
public final class UITheme {

    // --- ANSI Color & Formatting Constants ---
    public static final String RESET        = "\u001B[0m";
    public static final String BOLD         = "\u001B[1m";
    public static final String DIM          = "\u001B[2m";

    // Nature / Clinical Palette
    public static final String GREEN        = "\u001B[32m";
    public static final String BOLD_GREEN   = "\u001B[1;32m";
    public static final String CYAN         = "\u001B[36m";
    public static final String BOLD_CYAN    = "\u001B[1;36m";
    public static final String YELLOW       = "\u001B[33m";
    public static final String BOLD_YELLOW  = "\u001B[1;33m";
    public static final String WHITE        = "\u001B[1;37m";
    public static final String GRAY         = "\u001B[90m";
    public static final String RED          = "\u001B[31m";
    public static final String BOLD_RED     = "\u001B[1;31m";

    public static final int DEFAULT_WIDTH = 72;
    private static final Pattern ANSI_REGEX = Pattern.compile("\u001B\\[[;\\d]*m");

    private UITheme() {}

    /**
     * Calculates visible string length ignoring ANSI escape codes.
     */
    public static int visibleLength(String s) {
        if (s == null) return 0;
        return ANSI_REGEX.matcher(s).replaceAll("").length();
    }

    // --- Solid Gapless Box Borders (# Frame) ---

    public static void printTop(int width) {
        System.out.println(GREEN + "#".repeat(width) + RESET);
    }

    public static void printBottom(int width) {
        System.out.println(GREEN + "#".repeat(width) + RESET);
    }

    public static void printMid(int width) {
        System.out.println(GREEN + "#".repeat(width) + RESET);
    }

    public static void printEmpty(int width) {
        System.out.println(GREEN + "#" + RESET + " ".repeat(width - 2) + GREEN + "#" + RESET);
    }

    public static void printCenter(int width, String content) {
        int inner = width - 2;
        int vLen = visibleLength(content);
        int pad = Math.max(0, inner - vLen);
        int left = pad / 2;
        int right = pad - left;
        System.out.println(GREEN + "#" + RESET + " ".repeat(left) + content + " ".repeat(right) + GREEN + "#" + RESET);
    }

    public static void printLeft(int width, String content, int leftIndent) {
        int inner = width - 2;
        int vLen = visibleLength(content);
        int rightPad = Math.max(0, inner - leftIndent - vLen);
        System.out.println(GREEN + "#" + RESET + " ".repeat(leftIndent) + content + " ".repeat(rightPad) + GREEN + "#" + RESET);
    }

    public static void printMenuOption(int width, String key, String label, String desc) {
        int inner = width - 2;
        int leftIndent = 4;
        String keyStr = BOLD_YELLOW + key + RESET;
        String labelStr = WHITE + label + RESET;
        String descStr = GRAY + desc + RESET;

        int keyLen = visibleLength(key);
        int labelLen = visibleLength(label);
        int descLen = visibleLength(desc);

        int col1Target = 35;
        int col1Current = keyLen + 1 + labelLen;
        int col1Pad = Math.max(1, col1Target - col1Current);

        String col1 = keyStr + " " + labelStr + " ".repeat(col1Pad);
        int col1Visible = keyLen + 1 + labelLen + col1Pad;

        int remaining = inner - leftIndent - col1Visible - descLen;
        int rightPad = Math.max(0, remaining);

        String line = " ".repeat(leftIndent) + col1 + descStr + " ".repeat(rightPad);
        int actualLen = visibleLength(line);
        if (actualLen < inner) {
            line += " ".repeat(inner - actualLen);
        }
        System.out.println(GREEN + "#" + RESET + line + GREEN + "#" + RESET);
    }

    public static void printRow(int width, String leftContent, String rightContent) {
        int inner = width - 2;
        int leftPad = 4;
        int rightMargin = 4;
        int vLeft = visibleLength(leftContent);
        int vRight = visibleLength(rightContent);

        int space = inner - leftPad - vLeft - vRight - rightMargin;
        if (space < 1) space = 1;

        String line = " ".repeat(leftPad) + leftContent + " ".repeat(space) + rightContent + " ".repeat(rightMargin);
        int curVLen = visibleLength(line);
        if (curVLen < inner) {
            line += " ".repeat(inner - curVLen);
        }
        System.out.println(GREEN + "#" + RESET + line + GREEN + "#" + RESET);
    }

    public static void printTwoCol(int width, String col1, String col2) {
        int inner = width - 2;
        int leftPad = 3;
        int half = (inner - leftPad) / 2;
        int v1 = visibleLength(col1);
        int v2 = visibleLength(col2);

        String part1 = col1 + " ".repeat(Math.max(1, half - v1));
        String part2 = col2 + " ".repeat(Math.max(0, inner - leftPad - visibleLength(part1) - v2));

        String line = " ".repeat(leftPad) + part1 + part2;
        int curVLen = visibleLength(line);
        if (curVLen < inner) {
            line += " ".repeat(inner - curVLen);
        }
        System.out.println(GREEN + "#" + RESET + line + GREEN + "#" + RESET);
    }

    // --- Pre-packaged Screen Builders ---

    /**
     * Renders the complete, solid gapless Main Role Selection UI.
     */
    public static void printMainMenu() {
        int width = DEFAULT_WIDTH;

        System.out.println();
        printTop(width);
        printEmpty(width);
        printCenter(width, BOLD_GREEN + "FAUNACARE 360" + RESET);
        printCenter(width, GRAY + "ZOO ANIMAL HEALTH, WELFARE & OPERATIONS SYSTEM" + RESET);
        printEmpty(width);
        printMid(width);
        printCenter(width, BOLD_CYAN + "SELECT YOUR ROLE" + RESET);
        printMid(width);
        printEmpty(width);

        printMenuOption(width, "[1]", "Administrator", "Zoological Ops & Governance");
        printMenuOption(width, "[2]", "Veterinary Specialist", "Clinical Triage, Exams & Rx");
        printMenuOption(width, "[3]", "Animal Caretaker / Zookeeper", "Husbandry, Diets & Care Logs");
        printMenuOption(width, "[4]", "AI Clinical Assistant", "Autonomous RAG Co-Pilot");
        printEmpty(width);
        printMenuOption(width, "[0]", "Exit Application", "Shut Down System Cleanly");

        printEmpty(width);
        printMid(width);
        printCenter(width, GRAY + "System Status: Online  *  Security: Active  *  Java 21" + RESET);
        printBottom(width);
        System.out.println();
    }

    /**
     * Renders a solid closed-box card for authentication login.
     */
    public static void printLoginCard(String roleLabel) {
        int width = DEFAULT_WIDTH;

        System.out.println();
        printTop(width);
        printEmpty(width);
        printCenter(width, BOLD_CYAN + "SECURE ROLE AUTHENTICATION" + RESET);
        printCenter(width, GRAY + "FaunaCare 360 Enterprise Access Gateway" + RESET);
        printEmpty(width);
        printMid(width);
        printLeft(width, WHITE + "Selected Role  : " + BOLD_GREEN + roleLabel.toUpperCase() + RESET, 4);
        printLeft(width, GRAY + "Security Policy: Bcrypt Hash & Audit Trail Enabled" + RESET, 4);
        printEmpty(width);
        printBottom(width);
        System.out.println();
    }

    public static String formatPrompt(String prompt, int min, int max) {
        String range = (min <= 0) ? "[" + min + "-" + max + "]" : "[" + min + "-" + max + ", 0 to return]";
        return "  " + BOLD_CYAN + ">> " + WHITE + prompt + " " + BOLD_YELLOW + range + WHITE + ": " + RESET;
    }

    public static String formatInputPrompt(String prompt) {
        return "  " + BOLD_CYAN + ">> " + WHITE + prompt + ": " + RESET;
    }

    public static void printSuccess(String msg) {
        System.out.println("  " + BOLD_GREEN + "[OK] " + WHITE + msg + RESET);
    }

    public static void printError(String msg) {
        System.out.println("  " + BOLD_RED + "[!] " + msg + RESET);
    }

    public static void printWarning(String msg) {
        System.out.println("  " + BOLD_YELLOW + "[!] " + msg + RESET);
    }

    public static void printInfo(String msg) {
        System.out.println("  " + BOLD_CYAN + "[*] " + msg + RESET);
    }
}
