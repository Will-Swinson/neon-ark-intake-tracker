package org.neonark.util;

import java.util.List;

/**
 * Renders data as a fixed-width ASCII table to stdout.
 * Column widths are computed dynamically from header and cell content,
 * so the table always fits its data without truncation or manual sizing.
 */
public class TablePrinter {

    public static void print(String[] headers, List<String[]> rows) {
        int[] widths = computeWidths(headers, rows);
        String sep = separator(widths);
        System.out.println(sep);
        System.out.println(row(headers, widths));
        System.out.println(sep);
        if (rows.isEmpty()) {
            System.out.println("  (no records)");
        } else {
            for (String[] r : rows) System.out.println(row(r, widths));
        }
        System.out.println(sep);
        System.out.printf("  %d record(s)%n%n", rows.size());
    }

    public static void printSingle(String[] headers, String[] values) {
        int labelWidth = 0;
        for (String h : headers) labelWidth = Math.max(labelWidth, h.length());
        System.out.println();
        for (int i = 0; i < headers.length; i++) {
            System.out.printf("  %-" + labelWidth + "s  :  %s%n",
                    headers[i], i < values.length && values[i] != null ? values[i] : "");
        }
        System.out.println();
    }

    private static int[] computeWidths(String[] headers, List<String[]> rows) {
        int[] w = new int[headers.length];
        for (int i = 0; i < headers.length; i++) w[i] = headers[i].length();
        for (String[] r : rows) {
            for (int i = 0; i < Math.min(r.length, w.length); i++) {
                if (r[i] != null && r[i].length() > w[i]) w[i] = r[i].length();
            }
        }
        return w;
    }

    private static String separator(int[] widths) {
        StringBuilder sb = new StringBuilder("  +");
        for (int w : widths) sb.append("-".repeat(w + 2)).append("+");
        return sb.toString();
    }

    private static String row(String[] cells, int[] widths) {
        StringBuilder sb = new StringBuilder("  |");
        for (int i = 0; i < widths.length; i++) {
            String cell = (i < cells.length && cells[i] != null) ? cells[i] : "";
            int pad = widths[i] - cell.length();
            sb.append(" ").append(cell).append(pad > 0 ? " ".repeat(pad) : "").append(" |");
        }
        return sb.toString();
    }
}
