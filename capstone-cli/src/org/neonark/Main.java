package org.neonark;

/**
 * Entry point for the Neon Ark CLI.
 * Accepts an optional base URL argument (default: http://localhost:8080).
 * Usage: java -cp bin org.neonark.Main [baseUrl]
 */
public class Main {
    public static void main(String[] args) {
        String baseUrl = args.length > 0 ? args[0] : "http://localhost:8080";
        new NeonArkCli(baseUrl).run();
    }
}
