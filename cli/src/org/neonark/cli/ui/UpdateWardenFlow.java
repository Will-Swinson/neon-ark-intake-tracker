package org.neonark.cli.ui;

import java.util.Scanner;

/**
 * All options are directional (simulated).
 * Each action explains what it would do, what it would validate,
 * and what request it would send — without performing any real update.
 */
public class UpdateWardenFlow {

    private final Scanner scanner;

    public UpdateWardenFlow(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run() {
        boolean active = true;
        while (active) {
            System.out.println();
            System.out.println("  =========================================================");
            System.out.println("  [ 3 ] UPDATE WARDEN");
            System.out.println("  =========================================================");
            System.out.println("  1. Update Role              [directional]");
            System.out.println("  2. Update Employment Status [directional]");
            System.out.println("  3. Update Clearance Level   [directional]");
            System.out.println("  4. Update Email Address     [directional]");
            System.out.println("  5. Return to Main Menu");
            System.out.println("  ---------------------------------------------------------");
            System.out.print("  Select option: ");

            switch (scanner.nextLine().trim()) {
                case "1": simulateUpdateRole();      break;
                case "2": simulateUpdateStatus();    break;
                case "3": simulateUpdateClearance(); break;
                case "4": simulateUpdateEmail();     break;
                case "5": active = false;            break;
                default:
                    System.out.println("\n  [!] Invalid selection. Please enter 1-5.");
            }
        }
    }

    private void simulateUpdateRole() {
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  ACTION: Update Warden Role  [directional]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  INPUTS REQUIRED:");
        System.out.println("    wardenId  — The unique ID of the Warden to update");
        System.out.println("    newRole   — The new role to assign");
        System.out.println("              (Admin | Field | Rift | Trainer | Astral)");
        System.out.println();
        System.out.println("  VALIDATION THAT WOULD OCCUR:");
        System.out.println("    * wardenId must reference an existing Warden");
        System.out.println("    * newRole must be one of the five recognized role values");
        System.out.println("    * newRole must differ from the Warden's current role");
        System.out.println();
        System.out.println("  WOULD SEND: PUT /api/wardens/{id}/role");
        System.out.println("  DESCRIPTION: Reassign the Warden's organizational role. Role");
        System.out.println("               transitions must use valid enumerated values only.");
        System.out.println("               Free-text or abbreviated role names are rejected.");
        System.out.println("  PAYLOAD (JSON):");
        System.out.println("  {");
        System.out.println("    \"role\": \"Field\"");
        System.out.println("  }");
        System.out.println();
        System.out.println("  EXPECTED RESULT:");
        System.out.println("    -> HTTP 200 OK — Warden record updated with new role");
        System.out.println("  SUCCESS (simulated)");
    }

    private void simulateUpdateStatus() {
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  ACTION: Update Employment Status  [directional]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  INPUTS REQUIRED:");
        System.out.println("    wardenId   — The unique ID of the Warden");
        System.out.println("    newStatus  — The updated employment status");
        System.out.println("               (Active | OnLeave | Terminated)");
        System.out.println("    endDate    — Required only when transitioning to Terminated");
        System.out.println("               (YYYY-MM-DD)");
        System.out.println();
        System.out.println("  VALIDATION THAT WOULD OCCUR:");
        System.out.println("    * wardenId must reference an existing Warden");
        System.out.println("    * newStatus must be a recognized employment status value");
        System.out.println("    * If newStatus is 'Terminated', endDate is required");
        System.out.println("    * endDate must be on or after the Warden's start_date");
        System.out.println();
        System.out.println("  WOULD SEND: PUT /api/wardens/{id}/status");
        System.out.println("  DESCRIPTION: Update the employment relationship status of the");
        System.out.println("               Warden. Status history is preserved; this is not");
        System.out.println("               a destructive overwrite — the Warden record remains.");
        System.out.println("  PAYLOAD (JSON):");
        System.out.println("  {");
        System.out.println("    \"employmentStatus\": \"OnLeave\",");
        System.out.println("    \"endDate\": null");
        System.out.println("  }");
        System.out.println();
        System.out.println("  EXPECTED RESULT:");
        System.out.println("    -> HTTP 200 OK — Employment status updated");
        System.out.println("  SUCCESS (simulated)");
    }

    private void simulateUpdateClearance() {
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  ACTION: Update Clearance Level  [directional]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  INPUTS REQUIRED:");
        System.out.println("    wardenId      — The unique ID of the Warden");
        System.out.println("    newClearance  — The new clearance level to assign");
        System.out.println("                  (Alpha | Omega | Eclipse)");
        System.out.println();
        System.out.println("  VALIDATION THAT WOULD OCCUR:");
        System.out.println("    * wardenId must reference an existing Warden");
        System.out.println("    * newClearance must be a recognized clearance level value");
        System.out.println("    * newClearance must differ from the Warden's current level");
        System.out.println();
        System.out.println("  WOULD SEND: PUT /api/wardens/{id}/clearance");
        System.out.println("  DESCRIPTION: Adjust the authorized access clearance level for a");
        System.out.println("               Warden. Clearance levels are shared references across");
        System.out.println("               the organization — free-text values are not accepted.");
        System.out.println("  PAYLOAD (JSON):");
        System.out.println("  {");
        System.out.println("    \"clearanceLevel\": \"Omega\"");
        System.out.println("  }");
        System.out.println();
        System.out.println("  EXPECTED RESULT:");
        System.out.println("    -> HTTP 200 OK — Clearance level updated");
        System.out.println("  SUCCESS (simulated)");
    }

    private void simulateUpdateEmail() {
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  ACTION: Update Email Address  [directional]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  INPUTS REQUIRED:");
        System.out.println("    wardenId  — The unique ID of the Warden");
        System.out.println("    newEmail  — The updated email address");
        System.out.println();
        System.out.println("  VALIDATION THAT WOULD OCCUR:");
        System.out.println("    * wardenId must reference an existing Warden");
        System.out.println("    * newEmail must match a valid email format (name@domain.tld)");
        System.out.println("    * newEmail must be unique — no other Warden may hold this address");
        System.out.println();
        System.out.println("  WOULD SEND: PUT /api/wardens/{id}/email");
        System.out.println("  DESCRIPTION: Update the primary contact email for the Warden.");
        System.out.println("               Email addresses function as a uniqueness key in the");
        System.out.println("               system and must remain distinct across all records.");
        System.out.println("  PAYLOAD (JSON):");
        System.out.println("  {");
        System.out.println("    \"email\": \"updated.name@neonark.io\"");
        System.out.println("  }");
        System.out.println();
        System.out.println("  EXPECTED RESULT:");
        System.out.println("    -> HTTP 200 OK — Email address updated");
        System.out.println("  SUCCESS (simulated)");
    }
}
