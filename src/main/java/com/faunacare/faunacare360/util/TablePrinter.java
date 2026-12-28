package com.faunacare.faunacare360.util;

import java.util.List;

public final class TablePrinter {
    private TablePrinter() {}

    public static void print(String[] headers, List<String[]> rows) {
        if (headers == null || headers.length == 0) return;

        int cols = headers.length;
        int[] widths = new int[cols];
        for (int i = 0; i < cols; i++) {
            widths[i] = headers[i].length();
        }

        for (String[] row : rows) {
            for (int i = 0; i < cols && i < row.length; i++) {
                if (row[i] != null && row[i].length() > widths[i]) {
                    widths[i] = Math.min(row[i].length(), 40); // Cap width at 40 chars
                }
            }
        }

        StringBuilder lineSep = new StringBuilder(UITheme.GREEN + "#");
        for (int w : widths) {
            lineSep.append("#".repeat(w + 2)).append("#");
        }
        lineSep.append(UITheme.RESET);

        System.out.println(lineSep);
        printRow(headers, widths, true);
        System.out.println(lineSep);

        if (rows.isEmpty()) {
            int totalInner = 0;
            for (int w : widths) totalInner += w + 2;
            totalInner += (cols - 1);
            System.out.println(UITheme.GREEN + "#" + UITheme.RESET + " " + padCenter(UITheme.GRAY + "No records found" + UITheme.RESET, totalInner) + " " + UITheme.GREEN + "#" + UITheme.RESET);
            System.out.println(lineSep);
            return;
        }

        for (String[] row : rows) {
            printRow(row, widths, false);
        }
        System.out.println(lineSep);
    }

    private static void printRow(String[] row, int[] widths, boolean isHeader) {
        StringBuilder sb = new StringBuilder(UITheme.GREEN + "#" + UITheme.RESET);
        for (int i = 0; i < widths.length; i++) {
            String val = (i < row.length && row[i] != null) ? row[i] : "";
            if (val.length() > widths[i]) val = val.substring(0, widths[i] - 3) + "...";
            String formatted = String.format("%-" + widths[i] + "s", val);
            if (isHeader) {
                sb.append(" ").append(UITheme.BOLD_CYAN).append(formatted).append(UITheme.RESET).append(" ");
            } else {
                sb.append(" ").append(UITheme.WHITE).append(formatted).append(UITheme.RESET).append(" ");
            }
            sb.append(UITheme.GREEN).append("#").append(UITheme.RESET);
        }
        System.out.println(sb);
    }

    private static String padCenter(String s, int width) {
        int vLen = UITheme.visibleLength(s);
        int pad = width - vLen;
        if (pad <= 0) return s;
        int left = pad / 2;
        int right = pad - left;
        return " ".repeat(left) + s + " ".repeat(right);
    }
}
