package org.neonark;

import org.neonark.http.ApiClient;
import org.neonark.http.ApiResponse;
import org.neonark.util.JsonParser;
import org.neonark.util.TablePrinter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Interactive CLI for the Neon Ark Creature Management System.
 *
 * <p>Each numbered menu option maps to exactly one HTTP request against the Spring Boot backend.
 * All I/O is console-based (no file writes, no database access). Input is validated locally
 * before any network call is made.
 *
 * <p>Rule: 1 menu option = 1 HTTP request.
 */
public class NeonArkCli {

    private static final String[] CREATURE_HEADERS = {
        "ID", "NAME", "SPECIES", "DANGER", "CONDITION", "HABITAT", "STATUS", "CREATED"
    };

    private final Scanner    scanner;
    private final ApiClient  api;
    private final String     baseUrl;

    public NeonArkCli(String baseUrl) {
        this.scanner  = new Scanner(System.in);
        this.api      = new ApiClient(baseUrl);
        this.baseUrl  = baseUrl;
    }

    public void run() {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            System.out.println();
            try {
                switch (choice) {
                    case "1": listAllCreatures();      break;
                    case "2": viewCreatureById();      break;
                    case "3": registerCreature();      break;
                    case "4": renameCreature();        break;
                    case "5": removeCreature();        break;
                    case "6": viewObservations();      break;
                    case "7": findByFeedingTime();     break;
                    case "8": viewAllUsers();          break;
                    case "0": running = confirmExit(); break;
                    default:
                        System.out.println("  [!] Invalid option. Enter a number from the menu.");
                }
            } catch (IOException e) {
                System.out.println("  [!] Connection error: " + e.getMessage());
                System.out.println("      Is the backend running at " + baseUrl + "?");
            }
            System.out.println();
        }
    }

    // ── 1. List all creatures ─────────────────────────────────────────────────

    private void listAllCreatures() throws IOException {
        ApiResponse resp = api.get("/api/creatures");
        if (!resp.isSuccess()) { printError(resp); return; }

        List<String> objects = JsonParser.parseArray(resp.body());
        List<String[]> rows  = new ArrayList<>();
        for (String obj : objects) {
            rows.add(creatureRow(obj));
        }
        System.out.println("  LIST ALL CREATURES");
        TablePrinter.print(CREATURE_HEADERS, rows);
    }

    // ── 2. View one creature by ID ────────────────────────────────────────────

    private void viewCreatureById() throws IOException {
        System.out.print("  Enter creature ID: ");
        String idStr = scanner.nextLine().trim();
        if (!isPositiveLong(idStr)) {
            System.out.println("  [!] ID must be a positive number.");
            return;
        }
        ApiResponse resp = api.get("/api/creatures/" + idStr);
        if (resp.isNotFound()) { System.out.println("  [!] No creature found with ID " + idStr + "."); return; }
        if (!resp.isSuccess()) { printError(resp); return; }

        List<String[]> rows = new ArrayList<>();
        rows.add(creatureRow(resp.body()));
        System.out.println("  CREATURE #" + idStr);
        TablePrinter.print(CREATURE_HEADERS, rows);
    }

    // ── 3. Register new creature ──────────────────────────────────────────────

    private void registerCreature() throws IOException {
        System.out.println("  REGISTER NEW CREATURE");
        System.out.println("  ---------------------");

        String name      = promptRequired("Name");
        String species   = promptRequired("Species");
        String danger    = promptEnum("Danger Level (LOW / MEDIUM / HIGH)",
                                      "LOW", "MEDIUM", "HIGH");
        String condition = promptEnum("Condition (STABLE / QUARANTINED / CRITICAL)",
                                      "STABLE", "QUARANTINED", "CRITICAL");
        String habitatId = promptPositiveLong("Habitat ID");
        System.out.print("  Notes (optional, press Enter to skip): ");
        String notes = scanner.nextLine().trim();

        String json = buildCreatureJson(name, species, danger, condition, habitatId, notes);
        ApiResponse resp = api.post("/api/creatures", json);

        if (resp.isSuccess()) {
            String id = JsonParser.getNumber(resp.body(), "id");
            System.out.println("  [OK] Creature registered successfully.");
            System.out.println("       New creature ID: " + id);
            System.out.println("       Name: " + name + " | Species: " + species);
        } else if (resp.isBadRequest()) {
            System.out.println("  [!] Bad request: " + JsonParser.getError(resp.body()));
        } else if (resp.isConflict()) {
            System.out.println("  [!] Conflict: " + JsonParser.getError(resp.body()));
        } else {
            printError(resp);
        }
    }

    // ── 4. Rename creature (CONFIRM required) ─────────────────────────────────

    private void renameCreature() throws IOException {
        System.out.println("  RENAME CREATURE");
        System.out.println("  ---------------");

        String idStr  = promptPositiveLong("Creature ID");
        String newName = promptRequired("New Name");

        System.out.printf("  Are you sure you want to rename creature #%s to \"%s\"? (Y/N): ", idStr, newName);
        if (!confirm()) { System.out.println("  Rename cancelled."); return; }

        String json   = "{\"name\":\"" + escape(newName) + "\"}";
        ApiResponse resp = api.put("/api/creatures/" + idStr + "/name", json);

        if (resp.isSuccess()) {
            String oldName    = JsonParser.getString(resp.body(), "oldName");
            String returnedNew = JsonParser.getString(resp.body(), "newName");
            String habitat    = JsonParser.getString(resp.body(), "habitatName");
            System.out.println("  [OK] Creature renamed successfully.");
            System.out.println("       Old name : " + oldName);
            System.out.println("       New name : " + returnedNew);
            System.out.println("       Habitat  : " + habitat);
        } else if (resp.isNotFound()) {
            System.out.println("  [!] No creature found with ID " + idStr + ".");
        } else if (resp.isConflict()) {
            System.out.println("  [!] Conflict: " + JsonParser.getError(resp.body()));
        } else if (resp.isBadRequest()) {
            System.out.println("  [!] Bad request: " + JsonParser.getError(resp.body()));
        } else {
            printError(resp);
        }
    }

    // ── 5. Remove creature / soft delete (CONFIRM required) ───────────────────

    private void removeCreature() throws IOException {
        System.out.println("  REMOVE CREATURE (soft delete)");
        System.out.println("  -----------------------------");

        String idStr = promptPositiveLong("Creature ID");

        System.out.printf("  Are you sure you want to remove creature #%s?%n", idStr);
        System.out.print("  This sets status to REMOVED. The record is preserved. (Y/N): ");
        if (!confirm()) { System.out.println("  Removal cancelled."); return; }

        ApiResponse resp = api.delete("/api/creatures/" + idStr);

        if (resp.isSuccess()) {
            String name = JsonParser.getString(resp.body(), "name");
            System.out.println("  [OK] Creature removed successfully.");
            System.out.println("       Creature  : " + name + " (ID " + idStr + ")");
            System.out.println("       Status    : REMOVED");
            System.out.println("       Record is preserved — soft delete only.");
        } else if (resp.isNotFound()) {
            System.out.println("  [!] No creature found with ID " + idStr + ".");
        } else if (resp.isConflict()) {
            System.out.println("  [!] Cannot remove: " + JsonParser.getError(resp.body()));
        } else {
            printError(resp);
        }
    }

    // ── 6. View creature observations ─────────────────────────────────────────

    private void viewObservations() throws IOException {
        System.out.println("  VIEW CREATURE OBSERVATIONS");
        System.out.println("  --------------------------");

        String idStr = promptPositiveLong("Creature ID");
        ApiResponse resp = api.get("/api/creatures/" + idStr + "/observations");

        if (resp.isNotFound()) { System.out.println("  [!] No creature found with ID " + idStr + "."); return; }
        if (!resp.isSuccess()) { printError(resp); return; }

        String body = resp.body();
        // Print creature summary
        System.out.println();
        System.out.printf("  Creature  : %s (ID %s)%n", JsonParser.getString(body, "name"), idStr);
        System.out.printf("  Species   : %s%n", JsonParser.getString(body, "species"));
        System.out.printf("  Habitat   : %s%n", JsonParser.getString(body, "habitatName"));
        System.out.printf("  Status    : %s%n", JsonParser.getString(body, "status"));
        System.out.println();

        // Print observations table
        String arrayContent = JsonParser.getArrayContent(body, "observations");
        List<String> obsObjects = JsonParser.splitObjects(arrayContent);

        String[] obsHeaders = {"ID", "AUTHOR", "NOTES", "OBSERVED AT"};
        List<String[]> rows = new ArrayList<>();
        for (String obs : obsObjects) {
            String notes      = JsonParser.getString(obs, "notes");
            String author     = JsonParser.getString(obs, "authorName");
            String observedAt = JsonParser.getString(obs, "observedAt");
            String obsId      = JsonParser.getNumber(obs, "id");
            // Trim timestamp to readable length
            if (observedAt != null && observedAt.length() > 19) observedAt = observedAt.substring(0, 19);
            rows.add(new String[]{ obsId, author, notes, observedAt });
        }

        System.out.println("  OBSERVATIONS (" + rows.size() + " record(s))");
        TablePrinter.print(obsHeaders, rows);
    }

    // ── 7. Find creatures by feeding time ─────────────────────────────────────

    private void findByFeedingTime() throws IOException {
        System.out.println("  FIND CREATURES BY FEEDING TIME");
        System.out.println("  ------------------------------");

        String time = promptTime();
        ApiResponse resp = api.get("/api/feedings?time=" + time);

        if (resp.isBadRequest()) {
            System.out.println("  [!] Bad request: " + JsonParser.getError(resp.body()));
            return;
        }
        if (!resp.isSuccess()) { printError(resp); return; }

        List<String> objects = JsonParser.parseArray(resp.body());

        if (objects.isEmpty()) {
            System.out.printf("  No creatures require feeding at %s.%n", time);
            return;
        }

        String[] headers = {"CREATURE ID", "CREATURE NAME", "HABITAT", "FEED TIME", "FOOD TYPE"};
        List<String[]> rows = new ArrayList<>();
        for (String obj : objects) {
            rows.add(new String[]{
                JsonParser.getNumber(obj, "creatureId"),
                JsonParser.getString(obj, "creatureName"),
                JsonParser.getString(obj, "habitatName"),
                JsonParser.getString(obj, "feedTime"),
                JsonParser.getString(obj, "foodType")
            });
        }

        System.out.printf("  CREATURES TO FEED AT %s%n", time);
        TablePrinter.print(headers, rows);
    }

    // ── 8. View all users (admin) ─────────────────────────────────────────────

    private void viewAllUsers() throws IOException {
        ApiResponse resp = api.get("/api/admin/users");
        if (resp.status() == 401) { System.out.println("  [!] Unauthorized — login required."); return; }
        if (resp.status() == 403) { System.out.println("  [!] Forbidden — admin access only."); return; }
        if (!resp.isSuccess())    { printError(resp); return; }

        List<String> objects = JsonParser.parseArray(resp.body());
        String[] headers = {"ID", "FULL NAME", "EMAIL", "PHONE", "ROLE"};
        List<String[]> rows = new ArrayList<>();
        for (String obj : objects) {
            rows.add(new String[]{
                JsonParser.getNumber(obj, "id"),
                JsonParser.getString(obj,  "fullName"),
                JsonParser.getString(obj,  "email"),
                JsonParser.getString(obj,  "phone"),
                JsonParser.getString(obj,  "role")
            });
        }
        System.out.println("  ALL SYSTEM USERS");
        TablePrinter.print(headers, rows);
    }

    // ── 0. Exit ───────────────────────────────────────────────────────────────

    private boolean confirmExit() {
        System.out.print("  Are you sure you want to exit? (Y/N): ");
        if (confirm()) {
            System.out.println("  Goodbye. Neon Ark CLI shutting down.");
            return false; // stop loop
        }
        System.out.println("  Exit cancelled.");
        return true; // keep running
    }

    // ── Menu / banner ─────────────────────────────────────────────────────────

    private void printBanner() {
        System.out.println();
        System.out.println("  =====================================");
        System.out.println("  NEON ARK CLI SYSTEM");
        System.out.println("  =====================================");
        System.out.printf("  Backend: %s%n", baseUrl);
        System.out.println("  =====================================");
        System.out.println();
    }

    private void printMenu() {
        System.out.println("  =====================================");
        System.out.println("  NEON ARK CLI SYSTEM");
        System.out.println("  =====================================");
        System.out.println("  1. List all creatures");
        System.out.println("  2. View creature by ID");
        System.out.println("  3. Register new creature");
        System.out.println("  4. Rename creature");
        System.out.println("  5. Remove creature");
        System.out.println("  6. View creature observations/notes");
        System.out.println("  7. Find creatures by feeding time");
        System.out.println("  --- Admin Only ---");
        System.out.println("  8. View all system users");
        System.out.println("  0. Exit");
        System.out.println("  ------------------------------------");
        System.out.print("  Select an option: ");
    }

    // ── Input helpers ─────────────────────────────────────────────────────────

    private String promptRequired(String label) {
        while (true) {
            System.out.printf("  %s: ", label);
            String val = scanner.nextLine().trim();
            if (!val.isBlank()) return val;
            System.out.println("  [!] " + label + " is required. Please try again.");
        }
    }

    private String promptEnum(String label, String... options) {
        while (true) {
            System.out.printf("  %s: ", label);
            String val = scanner.nextLine().trim().toUpperCase();
            for (String opt : options) {
                if (opt.equalsIgnoreCase(val)) return opt;
            }
            System.out.println("  [!] Must be one of: " + String.join(", ", options));
        }
    }

    private String promptPositiveLong(String label) {
        while (true) {
            System.out.printf("  %s: ", label);
            String val = scanner.nextLine().trim();
            if (isPositiveLong(val)) return val;
            System.out.println("  [!] " + label + " must be a positive number.");
        }
    }

    private String promptTime() {
        Pattern timePattern = Pattern.compile("^\\d{2}:\\d{2}$");
        while (true) {
            System.out.print("  Feeding time (HH:MM, e.g., 08:00): ");
            String val = scanner.nextLine().trim();
            if (timePattern.matcher(val).matches()) return val;
            System.out.println("  [!] Time must be in HH:MM format (e.g., 08:00).");
        }
    }

    private boolean confirm() {
        String input = scanner.nextLine().trim();
        return input.equalsIgnoreCase("Y");
    }

    private boolean isPositiveLong(String s) {
        try { return Long.parseLong(s) > 0; } catch (NumberFormatException e) { return false; }
    }

    private void printError(ApiResponse resp) {
        System.out.printf("  [!] Server returned HTTP %d: %s%n",
                resp.status(), JsonParser.getError(resp.body()));
    }

    // ── JSON builders ─────────────────────────────────────────────────────────

    private String buildCreatureJson(String name, String species, String danger,
                                     String condition, String habitatId, String notes) {
        String notesField = notes.isBlank() ? "null" : "\"" + escape(notes) + "\"";
        return String.format(
            "{\"name\":\"%s\",\"species\":\"%s\",\"dangerLevel\":\"%s\"," +
            "\"condition\":\"%s\",\"notes\":%s,\"habitatId\":%s}",
            escape(name), escape(species), danger, condition, notesField, habitatId
        );
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // ── Creature row parser ───────────────────────────────────────────────────

    /**
     * Maps a single creature JSON object to a display row for the table.
     * Status is derived from the removedAt field: null = ACTIVE, present = REMOVED.
     * createdAt is truncated to the date portion (YYYY-MM-DD) for readability.
     */
    private String[] creatureRow(String obj) {
        String id        = JsonParser.getNumber(obj, "id");
        String name      = JsonParser.getString(obj, "name");
        String species   = JsonParser.getString(obj, "species");
        String danger    = JsonParser.getString(obj, "dangerLevel");
        String condition = JsonParser.getString(obj, "condition");
        // habitat is a nested object — extract location from nested "habitat" object
        String habitatName = extractHabitatName(obj);
        String removedAt   = JsonParser.getString(obj, "removedAt");
        String status      = (removedAt == null && !JsonParser.isNull(obj, "removedAt")) ? "ACTIVE" : "REMOVED";
        // Actually check: removedAt field absent or null => ACTIVE
        boolean isRemoved  = !JsonParser.isNull(obj, "removedAt") && removedAt != null;
        status = isRemoved ? "REMOVED" : "ACTIVE";
        String createdAt   = JsonParser.getString(obj, "createdAt");
        if (createdAt != null && createdAt.length() > 10) createdAt = createdAt.substring(0, 10);
        return new String[]{ id, name, species, danger, condition, habitatName, status, createdAt };
    }

    /**
     * Extracts the habitat location string from the nested habitat object in a creature JSON.
     * The response shape is: "habitat":{"id":...,"biome":"...","location":"..."}
     * Uses a simple regex rather than a full JSON library to stay dependency-free.
     */
    private String extractHabitatName(String obj) {
        // Match the habitat object block and pull out its location field
        Pattern p = Pattern.compile("\"habitat\"\\s*:\\s*\\{([^}]+)\\}");
        java.util.regex.Matcher m = p.matcher(obj);
        if (!m.find()) return "—";
        String habitatObj = "{" + m.group(1) + "}";
        String location = JsonParser.getString(habitatObj, "location");
        return location != null ? location : "—";
    }

}
