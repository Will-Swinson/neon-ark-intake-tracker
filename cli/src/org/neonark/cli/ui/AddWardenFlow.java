package org.neonark.cli.ui;

import java.util.Scanner;
import org.neonark.cli.model.Warden;
import org.neonark.cli.service.WardenService;
import org.neonark.cli.util.Validator;

/**
 * Fully implemented: collects all fields, validates, checks for duplicates,
 * prints a simulated outbound HTTP request, and records the new Warden
 * in memory for the current session (no file writes).
 */
public class AddWardenFlow {

    private final Scanner scanner;
    private final WardenService wardenService;

    public AddWardenFlow(Scanner scanner, WardenService wardenService) {
        this.scanner       = scanner;
        this.wardenService = wardenService;
    }

    public void run() {
        System.out.println();
        System.out.println("  =========================================================");
        System.out.println("  [ 1 ] ADD NEW WARDEN");
        System.out.println("  =========================================================");
        System.out.println("  All required fields must be completed. Optional fields may");
        System.out.println("  be left blank by pressing Enter.\n");

        String firstName   = promptRequired("First Name");
        String lastName    = promptOptional("Last Name (optional — press Enter to skip)");
        String email       = promptEmail();
        String idType      = promptIdentifierType();
        String idValue     = promptIdentifierValue(idType);
        String role        = promptRole();
        String status      = promptEmploymentStatus();
        String clearance   = promptClearanceLevel();
        String startDate   = promptDate("Start Date (YYYY-MM-DD)");
        String endDate     = promptOptionalDate("End / Termination Date (optional, YYYY-MM-DD)");

        // ── Summary ──────────────────────────────────────────────────────────
        System.out.println();
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  REVIEW — New Warden Record");
        System.out.println("  ---------------------------------------------------------");
        System.out.printf("  First Name        : %s%n", firstName);
        System.out.printf("  Last Name         : %s%n", lastName.isEmpty() ? "(none)" : lastName);
        System.out.printf("  Email             : %s%n", email);
        System.out.printf("  Identifier Type   : %s%n", idType);
        System.out.printf("  Identifier Value  : %s%n", idValue);
        System.out.printf("  Role              : %s%n", role);
        System.out.printf("  Employment Status : %s%n", status);
        System.out.printf("  Clearance Level   : %s%n", clearance);
        System.out.printf("  Start Date        : %s%n", startDate);
        System.out.printf("  End Date          : %s%n", endDate.isEmpty() ? "(none)" : endDate);
        System.out.println("  ---------------------------------------------------------");

        System.out.print("\n  Confirm creation? (Y/N): ");
        String confirm = scanner.nextLine().trim();

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("\n  [!] Creation cancelled. No record was created.");
            System.out.println("  Returning to Main Menu.\n");
            return;
        }

        // ── Simulated outbound request ────────────────────────────────────────
        String lastNameJson = lastName.isEmpty() ? "null" : "\"" + lastName + "\"";
        String endDateJson  = endDate.isEmpty()  ? "null" : "\"" + endDate  + "\"";

        System.out.println();
        System.out.println("  =========================================================");
        System.out.println("  SIMULATED OUTBOUND REQUEST");
        System.out.println("  =========================================================");
        System.out.println("  WOULD SEND: POST /api/wardens");
        System.out.println();
        System.out.println("  DESCRIPTION: Register a new Warden in the Neon Ark onboarding");
        System.out.println("               system. Identity uniqueness is enforced by the");
        System.out.println("               combination of identifier type and identifier value.");
        System.out.println("               Email uniqueness is enforced independently. No two");
        System.out.println("               Wardens may share the same email address.");
        System.out.println();
        System.out.println("  PAYLOAD (JSON):");
        System.out.println("  {");
        System.out.printf("    \"firstName\"       : \"%s\",%n",   firstName);
        System.out.printf("    \"lastName\"        : %s,%n",       lastNameJson);
        System.out.printf("    \"email\"           : \"%s\",%n",   email);
        System.out.printf("    \"identifierType\"  : \"%s\",%n",   idType);
        System.out.printf("    \"identifierValue\" : \"%s\",%n",   idValue);
        System.out.printf("    \"role\"            : \"%s\",%n",   role);
        System.out.printf("    \"employmentStatus\": \"%s\",%n",   status);
        System.out.printf("    \"clearanceLevel\"  : \"%s\",%n",   clearance);
        System.out.printf("    \"startDate\"       : \"%s\",%n",   startDate);
        System.out.printf("    \"endDate\"         : %s%n",        endDateJson);
        System.out.println("  }");
        System.out.println("  =========================================================");

        // ── Register in session memory ────────────────────────────────────────
        Warden w = wardenService.addWarden(firstName, lastName, email, idType, idValue,
                role, status, clearance, startDate, endDate);

        System.out.println();
        System.out.println("  RESULT: HTTP 201 Created");
        System.out.printf("  Warden '%s%s' successfully registered (Session ID: %d).%n",
                firstName, lastName.isEmpty() ? "" : " " + lastName, w.getId());
        System.out.println("  NOTE: This record exists in memory for this session only.");
        System.out.println("        The seed file (wardens.csv) has NOT been modified.");
        System.out.println("  SUCCESS (simulated)\n");
    }

    // ── Input helpers ─────────────────────────────────────────────────────────

    private String promptRequired(String label) {
        while (true) {
            System.out.printf("  %s: ", label);
            String val = scanner.nextLine().trim();
            if (!val.isBlank()) return val;
            System.out.println("  [!] " + label + " is required and cannot be blank. Please try again.");
        }
    }

    private String promptOptional(String label) {
        System.out.printf("  %s: ", label);
        return scanner.nextLine().trim();
    }

    private String promptEmail() {
        while (true) {
            System.out.print("  Email Address: ");
            String email = scanner.nextLine().trim();
            if (!Validator.isValidEmail(email)) {
                System.out.println("  [!] That is not a valid email address. It must include '@' and a domain");
                System.out.println("      (e.g., warden.name@neonark.io). Please try again.");
                continue;
            }
            if (wardenService.isEmailDuplicate(email)) {
                System.out.printf("  [!] A Warden with email '%s' already exists in the system.%n", email);
                System.out.println("      Each Warden must have a unique email address. Please try again.");
                continue;
            }
            return email;
        }
    }

    private String promptIdentifierType() {
        System.out.println("  Identifier Type — accepted values: Badge | Passport | Visa");
        while (true) {
            System.out.print("  Identifier Type: ");
            String type = scanner.nextLine().trim();
            if (Validator.isValidIdentifierType(type)) {
                return Validator.normalizeIdentifierType(type);
            }
            System.out.printf("  [!] '%s' is not a recognized identifier type.%n", type);
            System.out.println("      Accepted values: Badge, Passport, Visa. Please try again.");
        }
    }

    private String promptIdentifierValue(String idType) {
        System.out.printf("  Identifier Value (e.g., BADGE-0099, PASS-XX-123, VISA-44400):%n");
        while (true) {
            System.out.print("  Identifier Value: ");
            String value = scanner.nextLine().trim();
            if (value.isBlank()) {
                System.out.println("  [!] Identifier value is required and cannot be blank. Please try again.");
                continue;
            }
            if (wardenService.isIdentifierDuplicate(idType, value)) {
                System.out.printf("  [!] A Warden with %s identifier '%s' already exists.%n", idType, value);
                System.out.println("      Each Warden must have a unique combination of identifier type + value.");
                System.out.println("      Please try again.");
                continue;
            }
            return value;
        }
    }

    private String promptRole() {
        System.out.println("  Role — accepted values: Admin | Field | Rift | Trainer | Astral");
        while (true) {
            System.out.print("  Role: ");
            String role = scanner.nextLine().trim();
            if (Validator.isValidRole(role)) {
                return Validator.normalizeRole(role);
            }
            System.out.printf("  [!] '%s' is not a recognized Warden role.%n", role);
            System.out.println("      Accepted values: Admin, Field, Rift, Trainer, Astral. Please try again.");
        }
    }

    private String promptEmploymentStatus() {
        System.out.println("  Employment Status — accepted values: Active | OnLeave | Terminated");
        while (true) {
            System.out.print("  Employment Status: ");
            String status = scanner.nextLine().trim();
            if (Validator.isValidEmploymentStatus(status)) {
                return Validator.normalizeEmploymentStatus(status);
            }
            System.out.printf("  [!] '%s' is not a recognized employment status.%n", status);
            System.out.println("      Accepted values: Active, OnLeave, Terminated. Please try again.");
        }
    }

    private String promptClearanceLevel() {
        System.out.println("  Clearance Level — accepted values: Alpha | Omega | Eclipse");
        while (true) {
            System.out.print("  Clearance Level: ");
            String level = scanner.nextLine().trim();
            if (Validator.isValidClearanceLevel(level)) {
                return Validator.normalizeClearanceLevel(level);
            }
            System.out.printf("  [!] '%s' is not a recognized clearance level.%n", level);
            System.out.println("      Accepted values: Alpha, Omega, Eclipse. Please try again.");
        }
    }

    private String promptDate(String label) {
        while (true) {
            System.out.printf("  %s: ", label);
            String date = scanner.nextLine().trim();
            if (date.isBlank()) {
                System.out.println("  [!] Start date is required. Please enter a date in YYYY-MM-DD format.");
                continue;
            }
            if (!Validator.isValidDate(date)) {
                System.out.printf("  [!] '%s' is not a valid date format.%n", date);
                System.out.println("      Dates must use YYYY-MM-DD format (e.g., 2024-06-15). Please try again.");
                continue;
            }
            return date;
        }
    }

    private String promptOptionalDate(String label) {
        while (true) {
            System.out.printf("  %s: ", label);
            String date = scanner.nextLine().trim();
            if (date.isBlank()) return "";
            if (!Validator.isValidDate(date)) {
                System.out.printf("  [!] '%s' is not a valid date format.%n", date);
                System.out.println("      Dates must use YYYY-MM-DD format, or press Enter to leave blank.");
                continue;
            }
            return date;
        }
    }
}
