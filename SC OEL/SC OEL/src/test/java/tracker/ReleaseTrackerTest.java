package tracker;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReleaseTrackerTest {

    private ReleaseTracker tracker;

    @BeforeEach
    void setUp() {
        tracker = new ReleaseTracker();
        tracker.addRelease("v1.0");
    }

    // ---------- Required checks ----------

    @Test
    @DisplayName("Approval attempt before a pass is rejected")
    void approveBeforePassIsRejected() {
        assertThrows(IllegalStateException.class, () -> tracker.approve("v1.0"));
        Release r = tracker.findRelease("v1.0");
        assertEquals(ReleaseStatus.PENDING_TESTING, r.getStatus());
        assertEquals(TestResult.NOT_TESTED, r.getLatestResult());
    }

    @Test
    @DisplayName("Approval after a pass succeeds")
    void approveAfterPassSucceeds() {
        tracker.recordTest("v1.0", TestResult.PASS);
        assertEquals(ReleaseStatus.READY_FOR_REVIEW, tracker.findRelease("v1.0").getStatus());

        tracker.approve("v1.0");
        assertEquals(ReleaseStatus.APPROVED, tracker.findRelease("v1.0").getStatus());
    }

    @Test
    @DisplayName("Failed test after approval revokes approval and requires pass + re-approval")
    void failAfterApprovalRevokesApproval() {
        tracker.recordTest("v1.0", TestResult.PASS);
        tracker.approve("v1.0");

        tracker.recordTest("v1.0", TestResult.FAIL);
        Release r = tracker.findRelease("v1.0");
        assertEquals(ReleaseStatus.PENDING_TESTING, r.getStatus());
        assertEquals(TestResult.FAIL, r.getLatestResult());
        assertFalse(tracker.getEligibleReleases().contains(r));

        // Cannot be re-approved until it passes again
        assertThrows(IllegalStateException.class, () -> tracker.approve("v1.0"));

        tracker.recordTest("v1.0", TestResult.PASS);
        tracker.approve("v1.0");
        assertEquals(ReleaseStatus.APPROVED, r.getStatus());
    }

    // ---------- Supporting checks ----------

    @Test
    @DisplayName("New release starts at Pending Testing")
    void newReleaseStartsPending() {
        Release r = tracker.findRelease("v1.0");
        assertEquals(ReleaseStatus.PENDING_TESTING, r.getStatus());
        assertEquals(TestResult.NOT_TESTED, r.getLatestResult());
    }

    @Test
    @DisplayName("Failed test before approval keeps release out of approval")
    void failBeforeApproval() {
        tracker.recordTest("v1.0", TestResult.FAIL);
        assertEquals(ReleaseStatus.PENDING_TESTING, tracker.findRelease("v1.0").getStatus());
        assertThrows(IllegalStateException.class, () -> tracker.approve("v1.0"));
    }

    @Test
    @DisplayName("Approving an already approved release is rejected")
    void doubleApprovalRejected() {
        tracker.recordTest("v1.0", TestResult.PASS);
        tracker.approve("v1.0");
        assertThrows(IllegalStateException.class, () -> tracker.approve("v1.0"));
    }

    @Test
    @DisplayName("Eligible list contains only Ready for Review releases")
    void eligibleListFiltersCorrectly() {
        tracker.addRelease("v1.1");
        tracker.addRelease("v1.2");
        tracker.recordTest("v1.1", TestResult.PASS);
        tracker.recordTest("v1.2", TestResult.FAIL);

        assertEquals(1, tracker.getEligibleReleases().size());
        assertEquals("v1.1", tracker.getEligibleReleases().get(0).getVersion());
        assertEquals(3, tracker.getAllReleases().size());
    }

    @Test
    @DisplayName("Duplicate, blank and unknown versions are rejected")
    void invalidInputRejected() {
        assertThrows(IllegalArgumentException.class, () -> tracker.addRelease("v1.0"));
        assertThrows(IllegalArgumentException.class, () -> tracker.addRelease("  "));
        assertThrows(IllegalArgumentException.class, () -> tracker.findRelease("v9.9"));
    }
}
