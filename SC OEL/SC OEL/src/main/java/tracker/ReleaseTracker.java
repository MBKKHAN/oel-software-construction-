package tracker;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReleaseTracker {

    private final Map<String, Release> releases = new LinkedHashMap<>();

    public Release addRelease(String version) {
        Release release = new Release(version);
        if (releases.containsKey(release.getVersion())) {
            throw new IllegalArgumentException("Release " + release.getVersion() + " already exists.");
        }
        releases.put(release.getVersion(), release);
        return release;
    }

    public Release findRelease(String version) {
        Release release = (version == null) ? null : releases.get(version.trim());
        if (release == null) {
            throw new IllegalArgumentException("No release with version " + version + ".");
        }
        return release;
    }

    public void recordTest(String version, TestResult result) {
        findRelease(version).recordTest(result);
    }

    public void approve(String version) {
        findRelease(version).approve();
    }

    public List<Release> getAllReleases() {
        return new ArrayList<>(releases.values());
    }

    public List<Release> getEligibleReleases() {
        return releases.values().stream()
                .filter(Release::isEligibleForApproval)
                .toList();
    }
}
