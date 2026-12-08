package tracker;

public class Release {

    private final String version;
    private TestResult latestResult = TestResult.NOT_TESTED;
    private ReleaseStatus status = ReleaseStatus.PENDING_TESTING;

    public Release(String version) {
        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("Version must not be empty.");
        }
        this.version = version.trim();
    }

    public void recordTest(TestResult result) {
        if (result == null || result == TestResult.NOT_TESTED) {
            throw new IllegalArgumentException("Test result must be PASS or FAIL.");
        }
        latestResult = result;
        status = (result == TestResult.PASS)
                ? ReleaseStatus.READY_FOR_REVIEW
                : ReleaseStatus.PENDING_TESTING;
    }

    public boolean isEligibleForApproval() {
        return status == ReleaseStatus.READY_FOR_REVIEW;
    }

    public void approve() {
        if (!isEligibleForApproval()) {
            throw new IllegalStateException("Release " + version
                    + " cannot be approved: status is " + status
                    + ", latest test result is " + latestResult
                    + ". A passing test is required first.");
        }
        status = ReleaseStatus.APPROVED;
    }

    public void restoreState(TestResult savedResult, ReleaseStatus savedStatus) {
        if (savedResult == null || savedStatus == null) {
            throw new IllegalArgumentException("Saved test result and status must not be null.");
        }
        if (savedStatus == ReleaseStatus.APPROVED && savedResult != TestResult.PASS) {
            throw new IllegalStateException("Invalid saved state for " + version
                    + ": APPROVED requires PASS test result.");
        }
        if (savedStatus == ReleaseStatus.READY_FOR_REVIEW && savedResult != TestResult.PASS) {
            throw new IllegalStateException("Invalid saved state for " + version
                    + ": READY_FOR_REVIEW requires PASS test result.");
        }
        this.latestResult = savedResult;
        this.status = savedStatus;
    }

    public String getVersion() {
        return version;
    }

    public TestResult getLatestResult() {
        return latestResult;
    }

    public ReleaseStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return String.format("%-10s | %-11s | %s", version, latestResult, status);
    }
}