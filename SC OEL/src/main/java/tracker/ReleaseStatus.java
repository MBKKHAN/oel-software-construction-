package tracker;

public enum ReleaseStatus {
    PENDING_TESTING("Pending Testing"),
    READY_FOR_REVIEW("Ready for Review"),
    APPROVED("Approved");

    private final String label;

    ReleaseStatus(String label) {
        this.label = label;
    }

    public static ReleaseStatus fromLabel(String value) {
        String cleaned = value == null ? "" : value.trim();
        for (ReleaseStatus s : values()) {
            if (s.label.equalsIgnoreCase(cleaned) || s.name().equalsIgnoreCase(cleaned)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown release status: " + value);
    }

    @Override
    public String toString() {
        return label;
    }
}