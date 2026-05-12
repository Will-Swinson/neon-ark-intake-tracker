package org.neonark.cli.ui;

import java.util.Scanner;

/**
 * All options are directional (simulated).
 */
public class CertificationsFlow {

    private final Scanner scanner;

    public CertificationsFlow(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run() {
        boolean active = true;
        while (active) {
            System.out.println();
            System.out.println("  =========================================================");
            System.out.println("  [ 4 ] MANAGE CERTIFICATIONS");
            System.out.println("  =========================================================");
            System.out.println("  1. View Warden Certifications     [directional]");
            System.out.println("  2. Add Certification to Warden    [directional]");
            System.out.println("  3. Remove Certification from Warden [directional]");
            System.out.println("  4. Return to Main Menu");
            System.out.println("  ---------------------------------------------------------");
            System.out.print("  Select option: ");

            switch (scanner.nextLine().trim()) {
                case "1": simulateView();   break;
                case "2": simulateAdd();    break;
                case "3": simulateRemove(); break;
                case "4": active = false;   break;
                default:
                    System.out.println("\n  [!] Invalid selection. Please enter 1-4.");
            }
        }
    }

    private void simulateView() {
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  ACTION: View Warden Certifications  [directional]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  INPUTS REQUIRED:");
        System.out.println("    wardenId  — The unique ID of the Warden");
        System.out.println();
        System.out.println("  VALIDATION THAT WOULD OCCUR:");
        System.out.println("    * wardenId must reference an existing Warden");
        System.out.println();
        System.out.println("  WOULD SEND: GET /api/wardens/{id}/certifications");
        System.out.println("  DESCRIPTION: Retrieve all certifications currently linked to the");
        System.out.println("               specified Warden. Returns the certification name and");
        System.out.println("               the date it was awarded. Certifications are stored in");
        System.out.println("               a junction table (warden_certifications) so multiple");
        System.out.println("               Wardens may hold the same certification independently.");
        System.out.println();
        System.out.println("  EXPECTED RESULT:");
        System.out.println("    -> HTTP 200 OK — List of certification records");
        System.out.println("    Example certification types recognized by the system:");
        System.out.println("      * Creature Handling Level 1");
        System.out.println("      * Creature Handling Level 2");
        System.out.println("      * Hazardous Environment Operations");
        System.out.println("      * Emergency Containment Response");
        System.out.println("      * Rift Navigation");
        System.out.println("  SUCCESS (simulated)");
    }

    private void simulateAdd() {
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  ACTION: Add Certification to Warden  [directional]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  INPUTS REQUIRED:");
        System.out.println("    wardenId          — The unique ID of the Warden");
        System.out.println("    certificationName — Name of the certification to add");
        System.out.println("    awardedAt         — Date the certification was earned (YYYY-MM-DD)");
        System.out.println();
        System.out.println("  VALIDATION THAT WOULD OCCUR:");
        System.out.println("    * wardenId must reference an existing Warden");
        System.out.println("    * certificationName must match a recognized certification on record");
        System.out.println("    * The Warden must not already hold this certification");
        System.out.println("    * awardedAt must be in YYYY-MM-DD format");
        System.out.println("    * awardedAt cannot be a future date beyond today");
        System.out.println();
        System.out.println("  WOULD SEND: POST /api/wardens/{id}/certifications");
        System.out.println("  DESCRIPTION: Create a new certification record and associate it with");
        System.out.println("               the specified Warden. The Warden ID is supplied as a path");
        System.out.println("               parameter to clearly indicate ownership. The certification");
        System.out.println("               must already exist in the certifications table — this action");
        System.out.println("               creates the link, not the certification type itself.");
        System.out.println("  PAYLOAD (JSON):");
        System.out.println("  {");
        System.out.println("    \"name\"      : \"Rift Navigation\",");
        System.out.println("    \"awardedAt\" : \"2026-05-12\"");
        System.out.println("  }");
        System.out.println();
        System.out.println("  EXPECTED RESULT:");
        System.out.println("    -> HTTP 201 Created — Certification linked to Warden");
        System.out.println("  SUCCESS (simulated)");
    }

    private void simulateRemove() {
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  ACTION: Remove Certification from Warden  [directional]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  INPUTS REQUIRED:");
        System.out.println("    wardenId        — The unique ID of the Warden");
        System.out.println("    certificationId — The ID of the certification to remove");
        System.out.println();
        System.out.println("  VALIDATION THAT WOULD OCCUR:");
        System.out.println("    * wardenId must reference an existing Warden");
        System.out.println("    * certificationId must reference a certification currently held by this Warden");
        System.out.println("    * The warden_certifications junction record must exist");
        System.out.println();
        System.out.println("  WOULD SEND: DELETE /api/wardens/{id}/certifications/{certId}");
        System.out.println("  DESCRIPTION: Remove the association between a Warden and a certification.");
        System.out.println("               This deletes the row from the warden_certifications junction");
        System.out.println("               table only. The certification type itself is not affected.");
        System.out.println("               Other Wardens who hold this certification are unaffected.");
        System.out.println();
        System.out.println("  EXPECTED RESULT:");
        System.out.println("    -> HTTP 200 OK — Certification removed from Warden");
        System.out.println("  SUCCESS (simulated)");
    }
}
