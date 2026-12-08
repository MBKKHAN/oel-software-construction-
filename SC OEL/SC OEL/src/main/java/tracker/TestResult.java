package tracker;

public enum TestResult {
    NOT_TESTED("Not Tested"),
    PASS("Pass"),
    FAIL("Fail");

    private final String label;

    TestResult(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
