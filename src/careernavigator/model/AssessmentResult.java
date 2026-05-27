package careernavigator.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Holds the result of a skill assessment session for a user.
 */
public class AssessmentResult {

    private String userId;
    /** Maps category name → percentage score (0–100). */
    private Map<String, Integer> scores;

    public AssessmentResult(String userId) {
        this.userId = userId;
        this.scores = new HashMap<>();
    }

    public String getUserId() { return userId; }
    public Map<String, Integer> getScores() { return scores; }

    public void addScore(String category, int score) {
        scores.put(category, score);
    }

    public int getScore(String category) {
        return scores.getOrDefault(category, 0);
    }

    /** Average across all attempted categories. */
    public double getOverallAverage() {
        if (scores.isEmpty()) return 0;
        return scores.values().stream()
                     .mapToInt(Integer::intValue)
                     .average()
                     .orElse(0);
    }

    /** Placement-readiness score out of 100 (weighted average × 0.7 + certifications × 0.3). */
    public int computePlacementScore(int certCount, int projectCount) {
        double base  = getOverallAverage() * 0.6;
        double certs = Math.min(certCount  * 5, 20);   // up to 20 pts
        double projs = Math.min(projectCount * 4, 20); // up to 20 pts
        return (int) Math.round(base + certs + projs);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Assessment Results for " + userId + ":\n");
        scores.forEach((k, v) -> sb.append(String.format("  %-30s : %3d%%\n", k, v)));
        sb.append(String.format("  %-30s : %.1f%%\n", "OVERALL AVERAGE", getOverallAverage()));
        return sb.toString();
    }
}
