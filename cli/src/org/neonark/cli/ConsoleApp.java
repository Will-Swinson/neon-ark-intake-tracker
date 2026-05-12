package org.neonark.cli;

import java.util.Scanner;
import org.neonark.cli.service.WardenService;
import org.neonark.cli.ui.*;

public class ConsoleApp {

    private final Scanner scanner = new Scanner(System.in);
    private final WardenService wardenService;

    public ConsoleApp() {
        this.wardenService = new WardenService();
    }

    public void run() {
        printBanner();

        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    new AddWardenFlow(scanner, wardenService).run();
                    break;
                case "2":
                    new ViewWardensFlow(scanner, wardenService).run();
                    break;
                case "3":
                    new UpdateWardenFlow(scanner).run();
                    break;
                case "4":
                    new CertificationsFlow(scanner).run();
                    break;
                case "5":
                    new DeactivateFlow(scanner).run();
                    break;
                case "6":
                    System.out.println();
                    System.out.println("  Shutting down Neon Ark Admin Console.");
                    System.out.println("  Stay safe, Warden.");
                    System.out.println();
                    running = false;
                    break;
                default:
                    System.out.println("\n  [!] Invalid selection. Please enter a number from 1 to 6.\n");
            }
        }
    }

    private void printBanner() {
        System.out.println();
        System.out.println("  =========================================================");
        System.out.println("  NEON ARK -- ADMIN WARDEN ONBOARDING CONSOLE");
        System.out.println("  =========================================================");
        System.out.println("  Boundary Console  |  Verification Build  |  Read-Only Seed");
        System.out.printf("  Seed Wardens Loaded: %d records from wardens.csv%n",
                wardenService.getSeedCount());
        System.out.println("  =========================================================");
        System.out.println();
    }

    private void printMainMenu() {
        System.out.println("  [ MAIN MENU ]");
        System.out.println("  ---------------------------------------------------------");
        System.out.println("  1. Add New Warden");
        System.out.println("  2. View Wardens");
        System.out.println("  3. Update Warden");
        System.out.println("  4. Manage Certifications");
        System.out.println("  5. Deactivate / Terminate Warden");
        System.out.println("  6. Exit");
        System.out.println("  ---------------------------------------------------------");
        System.out.print("  Select option: ");
    }
}
