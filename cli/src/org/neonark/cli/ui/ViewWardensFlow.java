package org.neonark.cli.ui;

import java.util.*;
import java.util.stream.Collectors;
import org.neonark.cli.model.Warden;
import org.neonark.cli.service.WardenService;
import org.neonark.cli.util.TablePrinter;

/**
 * Option 1 (View All Wardens) is fully implemented — reads and displays
 * the seed CSV plus any session-added Wardens in a formatted table.
 * Options 2-4 are directional (simulated).
 */
public class ViewWardensFlow {

    private static final String[] HEADERS = {
        "ID", "FIRST NAME", "LAST NAME", "EMAIL",
        "ID TYPE", "ID VALUE", "ROLE", "STATUS", "CLEARANCE",
        "START DATE", "END DATE", "CREATED AT"
    };

    private final Scanner scanner;
    private final WardenService wardenService;

    public ViewWardensFlow(Scanner scanner, WardenService wardenService) {
        this.scanner       = scanner;
        this.wardenService = wardenService;
    }

    public void run() {
        boolean active = true;
        while (active) {
            System.out.println();
            System.out.println("  =========================================================");
            System.out.println("  [ 2 ] VIEW WARDENS");
            System.out.println("  =========================================================");
            System.out.println("  1. View All Wardens        [fully implemented]");
            System.out.println("  2. View Warden by ID       [directional]");
            System.out.println("  3. View by Employment Status [directional]");
            System.out.println("  4. View by Role            [directional]");
            System.out.println("  5. Return to Main Menu");
            System.out.println("  ---------------------------------------------------------");
            System.out.print("  Select option: ");

            switch (scanner.nextLine().trim()) {
                case "1": viewAll();      break;
                case "2": viewById();     break;
                case "3": viewByStatus(); break;
                case "4": viewByRole();   break;
                case "5": active = false; break;
                default:
                    System.out.println("\n  [!] Invalid selection. Please enter 1-5.");
            }
        }
    }

    // ── Fully implemented ─────────────────────────────────────────────────────

    private void viewAll() {
        List<Warden> wardens = wardenService.getAllWardens();
        int seed    = wardenService.getSeedCount();
        int session = wardenService.getSessionCount();

        System.out.println();
        System.out.println("  =========================================================");
        System.out.println("  ALL WARDENS — Read-Only Snapshot + Session Records");
        System.out.printf("  Seed file records: %d  |  Session records: %d  |  Total: %d%n",
                seed, session, wardens.size());
        System.out.println("  NOTE: Seed data is read-only. The file has not been modified.");
        System.out.println("  =========================================================");
        System.out.println();

        List<String[]> rows = wardens.stream().map(w -> new String[]{
            String.valueOf(w.getId()),
            w.getFirstName(),
            w.getLastName().isEmpty()  ? "(none)"  : w.getLastName(),
            w.getEmail(),
            w.getIdentifierType(),
            w.getIdentifierValue(),
            w.getRole(),
            w.getEmploymentStatus(),
            w.getClearanceLevel(),
            w.getStartDate(),
            w.getEndDate().isEmpty()   ? "---"     : w.getEndDate(),
            // Show date portion of timestamp only to keep table readable
            w.getCreatedAt().length() > 10 ? w.getCreatedAt().substring(0, 10) : w.getCreatedAt()
        }).collect(Collectors.toList());

        TablePrinter.print(HEADERS, rows);
    }

    // ── Directional (simulated) ───────────────────────────────────────────────

    private void viewById() {
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  ACTION: View Warden by ID  [directional]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  INPUTS REQUIRED:");
        System.out.println("    wardenId  — The unique numeric ID of the Warden");
        System.out.println();
        System.out.println("  VALIDATION THAT WOULD OCCUR:");
        System.out.println("    * wardenId must be a positive integer");
        System.out.println("    * wardenId must reference an existing Warden record");
        System.out.println();
        System.out.println("  WOULD SEND: GET /api/wardens/{id}");
        System.out.println("  DESCRIPTION: Retrieve the complete profile for a single Warden");
        System.out.println("               identified by their unique system ID. Returns all");
        System.out.println("               fields including clearance level and identifier details.");
        System.out.println();
        System.out.println("  EXPECTED RESULT:");
        System.out.println("    -> HTTP 200 OK     — Full Warden record returned");
        System.out.println("    -> HTTP 404 Not Found — No Warden with that ID exists");
        System.out.println("  SUCCESS (simulated)");
    }

    private void viewByStatus() {
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  ACTION: View Wardens by Employment Status  [directional]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  INPUTS REQUIRED:");
        System.out.println("    employmentStatus  — Active | OnLeave | Terminated");
        System.out.println();
        System.out.println("  VALIDATION THAT WOULD OCCUR:");
        System.out.println("    * Value must match a recognized employment status exactly");
        System.out.println("    * Free-text status values are rejected");
        System.out.println();
        System.out.println("  WOULD SEND: GET /api/wardens?status={employmentStatus}");
        System.out.println("  DESCRIPTION: Filter the Warden roster by current employment status.");
        System.out.println("               Returns all Wardens whose status matches the requested");
        System.out.println("               value. All three status tiers (Active, OnLeave,");
        System.out.println("               Terminated) are queryable.");
        System.out.println();
        System.out.println("  EXPECTED RESULT:");
        System.out.println("    -> HTTP 200 OK — Filtered list of Warden records");
        System.out.println("  SUCCESS (simulated)");
    }

    private void viewByRole() {
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  ACTION: View Wardens by Role  [directional]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  INPUTS REQUIRED:");
        System.out.println("    role  — Admin | Field | Rift | Trainer | Astral");
        System.out.println();
        System.out.println("  VALIDATION THAT WOULD OCCUR:");
        System.out.println("    * Value must match a recognized Warden role exactly");
        System.out.println("    * Abbreviated or free-text role values are rejected");
        System.out.println();
        System.out.println("  WOULD SEND: GET /api/wardens?role={role}");
        System.out.println("  DESCRIPTION: Filter the Warden roster by assigned organizational role.");
        System.out.println("               Returns all Wardens currently holding the specified role.");
        System.out.println("               Roles are consistent across all records — no aliases or");
        System.out.println("               abbreviations are accepted by the backend.");
        System.out.println();
        System.out.println("  EXPECTED RESULT:");
        System.out.println("    -> HTTP 200 OK — Filtered list of Warden records");
        System.out.println("  SUCCESS (simulated)");
    }
}
