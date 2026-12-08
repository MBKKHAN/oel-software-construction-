package tracker;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String LOG_FILE = "releases.txt";
    private static final ReleaseTracker tracker = new ReleaseTracker();

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println();
            System.out.println("Build & Release Gate");
            System.out.println("1. Create build entry");
            System.out.println("2. Submit QA check outcome");
            System.out.println("3. Give release sign-off");
            System.out.println("4. Display all builds");
            System.out.println("5. Display sign-off ready builds");
            System.out.println("6. Save & load build log (releases.txt)");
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
                    case "6" -> handleFileLog(in);
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException | IllegalStateException | IOException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void handleFileLog(Scanner in) throws IOException {
        System.out.print("Type S to save or L to read from " + LOG_FILE + ": ");
        String action = in.hasNextLine() ? in.nextLine().trim().toUpperCase() : "";
        if ("S".equals(action)) {
            List<String> lines = new ArrayList<>();
            for (Release r : tracker.getAllReleases()) {
                lines.add(r.toString());
            }
            writeReleasesToStream(LOG_FILE, lines);
            System.out.println("Saved " + lines.size() + " entry(ies) to " + LOG_FILE + ".");
        } else if ("L".equals(action)) {
            List<String> lines = readReleasesFromStream(LOG_FILE);
            if (lines.isEmpty()) {
                System.out.println("No entries found in " + LOG_FILE + ".");
                return;
            }
            int count = 0;
            for (String line : lines) {
                String[] parts = line.split("\\|");
                if (parts.length < 3) {
                    System.out.println("Skipping malformed line: " + line);
                    continue;
                }
                String version = parts[0].trim();
                TestResult result = TestResult.fromLabel(parts[1]);
                ReleaseStatus status = ReleaseStatus.fromLabel(parts[2]);

                Release rel;
                try {
                    rel = tracker.findRelease(version);
                } catch (IllegalArgumentException ex) {
                    rel = tracker.addRelease(version);
                }
                rel.restoreState(result, status);
                count++;
            }
            System.out.println("Loaded " + count + " release(s) from " + LOG_FILE + ".");
        } else {
            System.out.println("Enter S to save or L to read.");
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

    public static void writeReleasesToStream(String filePath, List<String> lines) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public static List<String> readReleasesFromStream(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return lines;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line.trim());
                }
            }
        }
        return lines;
    }
}