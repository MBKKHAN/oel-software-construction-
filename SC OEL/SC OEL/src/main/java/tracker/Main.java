package tracker;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final ReleaseTracker tracker = new ReleaseTracker();

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println();
            System.out.println("=== Software Release Approval Tracker ===");
            System.out.println("1. Add release");
            System.out.println("2. Record test result (tester)");
            System.out.println("3. Approve release (team lead)");
            System.out.println("4. View all releases");
            System.out.println("5. View releases eligible for approval");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            if (!in.hasNextLine()) {
                return;
            }
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        String v = prompt(in, "Version: ");
                        tracker.addRelease(v);
                        System.out.println("Added " + v.trim() + " (Pending Testing).");
                    }
                    case "2" -> {
                        String v = prompt(in, "Version: ");
                        String r = prompt(in, "Result (P = pass, F = fail): ").toUpperCase();
                        TestResult result = switch (r) {
                            case "P", "PASS" -> TestResult.PASS;
                            case "F", "FAIL" -> TestResult.FAIL;
                            default -> throw new IllegalArgumentException("Enter P or F.");
                        };
                        tracker.recordTest(v, result);
                        System.out.println("Now: " + tracker.findRelease(v).getStatus());
                    }
                    case "3" -> {
                        String v = prompt(in, "Version: ");
                        tracker.approve(v);
                        System.out.println(v.trim() + " approved.");
                    }
                    case "4" -> print(tracker.getAllReleases());
                    case "5" -> print(tracker.getEligibleReleases());
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static String prompt(Scanner in, String label) {
        System.out.print(label);
        return in.hasNextLine() ? in.nextLine() : "";
    }

    private static void print(List<Release> list) {
        if (list.isEmpty()) {
            System.out.println("(none)");
            return;
        }
        System.out.println(String.format("%-10s | %-11s | %s", "Version", "Last Test", "Status"));
        System.out.println("-".repeat(42));
        list.forEach(System.out::println);
    }
}
