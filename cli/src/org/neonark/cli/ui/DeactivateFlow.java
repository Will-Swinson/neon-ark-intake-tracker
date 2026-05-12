package org.neonark.cli.ui;

import java.util.Scanner;

/**
 * All options are directional (simulated).
 */
public class DeactivateFlow {

    private final Scanner scanner;

    public DeactivateFlow(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run() {
        boolean active = true;
        while (active) {
            System.out.println();
            System.out.println("  =========================================================");
            System.out.println("  [ 5 ] DEACTIVATE / TERMINATE WARDEN");
            System.out.println("  =========================================================");
            System.out.println("  1. Place Warden on Leave  [directional]");
            System.out.println("  2. Terminate Warden       [directional]");
            System.out.println("  3. Reactivate Warden      [directional]");
            System.out.println("  4. Return to Main Menu");
            System.out.println("  ---------------------------------------------------------");
            System.out.print("  Select option: ");

            switch (scanner.nextLine().trim()) {
                case "1": simulatePlaceOnLeave();  break;
                case "2": simulateTerminate();     break;
                case "3": simulateReactivate();    break;
                case "4": active = false;          break;
                default:
                    System.out.println("\n  [!] Invalid selection. Please enter 1-4.");
            }
        }
    }

    private void simulatePlaceOnLeave() {
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  ACTION: Place Warden on Leave  [directional]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  INPUTS REQUIRED:");
        System.out.println("    wardenId  — The unique ID of the Warden");
        System.out.println();
        System.out.println("  VALIDATION THAT WOULD OCCUR:");
        System.out.println("    * wardenId must reference an existing Warden");
        System.out.println("    * Warden's current status must be 'Active'");
        System.out.println("      (cannot place an already OnLeave or Terminated Warden on leave)");
        System.out.println();
        System.out.println("  WOULD SEND: PUT /api/wardens/{id}/status");
        System.out.println("  DESCRIPTION: Transition an Active Warden to OnLeave status.");
        System.out.println("               The Warden remains in the system and all records");
        System.out.println("               are preserved. The Warden is removed from active");
        System.out.println("               operational rosters while on leave.");
        System.out.println("  PAYLOAD (JSON):");
        System.out.println("  {");
        System.out.println("    \"employmentStatus\": \"OnLeave\"");
        System.out.println("  }");
        System.out.println();
        System.out.println("  EXPECTED RESULT:");
        System.out.println("    -> HTTP 200 OK — Warden status updated to OnLeave");
        System.out.println("  SUCCESS (simulated)");
    }

    private void simulateTerminate() {
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  ACTION: Terminate Warden  [directional]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  INPUTS REQUIRED:");
        System.out.println("    wardenId  — The unique ID of the Warden");
        System.out.println("    endDate   — The official termination date (YYYY-MM-DD, required)");
        System.out.println();
        System.out.println("  VALIDATION THAT WOULD OCCUR:");
        System.out.println("    * wardenId must reference an existing Warden");
        System.out.println("    * Warden must not already be Terminated");
        System.out.println("    * endDate is required — termination without a recorded date is not allowed");
        System.out.println("    * endDate must be in YYYY-MM-DD format");
        System.out.println("    * endDate must be on or after the Warden's start_date");
        System.out.println();
        System.out.println("  WOULD SEND: PUT /api/wardens/{id}/status");
        System.out.println("  DESCRIPTION: Formally record the end of a Warden's employment.");
        System.out.println("               The Warden record is NEVER deleted — employment history");
        System.out.println("               is preserved permanently. The end_date field is set to");
        System.out.println("               mark the official separation date.");
        System.out.println("  PAYLOAD (JSON):");
        System.out.println("  {");
        System.out.println("    \"employmentStatus\": \"Terminated\",");
        System.out.println("    \"endDate\": \"2026-05-12\"");
        System.out.println("  }");
        System.out.println();
        System.out.println("  EXPECTED RESULT:");
        System.out.println("    -> HTTP 200 OK — Warden terminated with end date recorded");
        System.out.println("  SUCCESS (simulated)");
    }

    private void simulateReactivate() {
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  ACTION: Reactivate Warden  [directional]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  INPUTS REQUIRED:");
        System.out.println("    wardenId  — The unique ID of the Warden");
        System.out.println();
        System.out.println("  VALIDATION THAT WOULD OCCUR:");
        System.out.println("    * wardenId must reference an existing Warden");
        System.out.println("    * Warden's current status must be 'OnLeave'");
        System.out.println("      (Terminated Wardens cannot be reactivated through this action)");
        System.out.println();
        System.out.println("  WOULD SEND: PUT /api/wardens/{id}/status");
        System.out.println("  DESCRIPTION: Return an OnLeave Warden to Active status. This clears");
        System.out.println("               the leave designation and restores the Warden to active");
        System.out.println("               operational eligibility. The end_date field is not set,");
        System.out.println("               as the Warden's tenure with Neon Ark is continuing.");
        System.out.println("  PAYLOAD (JSON):");
        System.out.println("  {");
        System.out.println("    \"employmentStatus\": \"Active\"");
        System.out.println("  }");
        System.out.println();
        System.out.println("  EXPECTED RESULT:");
        System.out.println("    -> HTTP 200 OK — Warden status restored to Active");
        System.out.println("  SUCCESS (simulated)");
    }
}
