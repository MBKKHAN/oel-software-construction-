package tracker;

public enum TestResult {
    NOT_TESTED("Not Tested"),
    PASS("Pass"),
    FAIL("Fail");

    private final String label;

    TestResult(String label) {
        this.label = label;
    }

    public static TestResult fromLabel(String value) {
        String cleaned = value == null ? "" : value.trim();
        for (TestResult r : values()) {
            if (r.label.equalsIgnoreCase(cleaned) || r.name().equalsIgnoreCase(cleaned)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Unknown test result: " + value);
    }

    @Override
    public String toString() {
        return label;
    }
}