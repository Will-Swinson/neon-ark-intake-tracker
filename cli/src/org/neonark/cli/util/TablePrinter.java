package org.neonark.cli.util;

import java.util.List;

public class TablePrinter {

    public static void print(String[] headers, List<String[]> rows) {
        int[] widths = computeWidths(headers, rows);
        String separator = buildSeparator(widths);

        System.out.println(separator);
        System.out.println(buildRow(headers, widths));
        System.out.println(separator);

        if (rows.isEmpty()) {
            System.out.println("  | (no records found)" + " ".repeat(totalWidth(widths) - 21) + "|");
        } else {
            for (String[] row : rows) {
                System.out.println(buildRow(row, widths));
            }
        }

        System.out.println(separator);
        System.out.printf("  Total records: %d%n%n", rows.size());
    }

    private static int[] computeWidths(String[] headers, List<String[]> rows) {
        int[] widths = new int[headers.length];
        for (int i = 0; i < headers.length; i++) {
            widths[i] = headers[i].length();
        }
        for (String[] row : rows) {
            for (int i = 0; i < Math.min(row.length, widths.length); i++) {
                if (row[i] != null && row[i].length() > widths[i]) {
                    widths[i] = row[i].length();
                }
            }
        }
        return widths;
    }

    private static int totalWidth(int[] widths) {
        int total = 1; // leading +
        for (int w : widths) total += w + 3; // " content |"
        return total;
    }

    private static String buildSeparator(int[] widths) {
        StringBuilder sb = new StringBuilder("  +");
        for (int w : widths) {
            sb.append("-".repeat(w + 2)).append("+");
        }
        return sb.toString();
    }

    private static String buildRow(String[] cells, int[] widths) {
        StringBuilder sb = new StringBuilder("  |");
        for (int i = 0; i < widths.length; i++) {
            String cell = (i < cells.length && cells[i] != null) ? cells[i] : "";
            sb.append(" ").append(pad(cell, widths[i])).append(" |");
        }
        return sb.toString();
    }

    private static String pad(String s, int width) {
        if (s.length() >= width) return s;
        return s + " ".repeat(width - s.length());
    }
}
