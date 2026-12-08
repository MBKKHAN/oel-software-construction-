package tracker;

public enum ReleaseStatus {
    PENDING_TESTING("Pending Testing"),
    READY_FOR_REVIEW("Ready for Review"),
    APPROVED("Approved");

    private final String label;

    ReleaseStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
