package careernavigator.recommendation;

import careernavigator.model.User;

import java.util.*;

/**
 * Identifies the gap between a user's current skills and those required for
 * their chosen (or recommended) career role.
 */
public class SkillGapAnalyzer {

    private final User user;
    private final CareerRecommendationEngine engine;

    public SkillGapAnalyzer(User user, CareerRecommendationEngine engine) {
        this.user   = user;
        this.engine = engine;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Returns the list of skills the user lacks for the given career role.
     */
    public List<String> getMissingSkills(String careerRole) {
        List<String> required = engine.getRequiredSkills(careerRole);
        Set<String> userSkillsLower = new HashSet<>();
        for (String s : user.getSkills()) userSkillsLower.add(s.toLowerCase());

        List<String> missing = new ArrayList<>();
        for (String s : required)
            if (!userSkillsLower.contains(s.toLowerCase())) missing.add(s);
        return missing;
    }

    /**
     * Returns skills the user already has that are relevant to the role.
     */
    public List<String> getMatchedSkills(String careerRole) {
        List<String> required = engine.getRequiredSkills(careerRole);
        Set<String> userSkillsLower = new HashSet<>();
        for (String s : user.getSkills()) userSkillsLower.add(s.toLowerCase());

        List<String> matched = new ArrayList<>();
        for (String s : required)
            if (userSkillsLower.contains(s.toLowerCase())) matched.add(s);
        return matched;
    }

    /** Display full gap analysis for the user's career goal. */
    public void displayGapAnalysis() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║        SKILL GAP ANALYSIS            ║");
        System.out.println("╚══════════════════════════════════════╝");

        String goal = user.getCareerGoal();
        if (goal == null || goal.isEmpty()) {
            System.out.println("  No career goal set. Please set one in your profile.");
            return;
        }

        List<String> required = engine.getRequiredSkills(goal);
        if (required.isEmpty()) {
            System.out.println("  No skill data available for: " + goal);
            System.out.println("  Try selecting from the standard career list.");
            return;
        }

        List<String> matched = getMatchedSkills(goal);
        List<String> missing = getMissingSkills(goal);

        int total   = required.size();
        int have    = matched.size();
        double pct  = (total > 0) ? (have * 100.0 / total) : 0;

        System.out.println("  Target Career : " + goal);
        System.out.printf ("  Skill Coverage: %d/%d (%.0f%%)%n%n", have, total, pct);

        System.out.println("  ✔ Skills You Have:");
        if (matched.isEmpty()) System.out.println("    (none yet)");
        else for (String s : matched) System.out.println("    • " + s);

        System.out.println("\n  ✘ Missing Skills (to learn):");
        if (missing.isEmpty()) System.out.println("    🎉 You have all required skills!");
        else for (String s : missing) System.out.println("    • " + s);

        System.out.println("\n  Priority Learning Order:");
        for (int i = 0; i < missing.size(); i++)
            System.out.printf("    %d. %s%n", i + 1, missing.get(i));
    }

    /** Gap analysis for an arbitrary role (interactive). */
    public void analyzeForRole(String role, Scanner scanner) {
        List<String> required = engine.getRequiredSkills(role);
        if (required.isEmpty()) {
            System.out.println("  No data for role: " + role);
            return;
        }
        List<String> matched = getMatchedSkills(role);
        List<String> missing = getMissingSkills(role);

        System.out.printf("%n  Gap Analysis for '%s':%n", role);
        System.out.printf("  Coverage: %d/%d skills%n", matched.size(), required.size());
        System.out.println("  You have: " + (matched.isEmpty() ? "none" : String.join(", ", matched)));
        System.out.println("  Missing : " + (missing.isEmpty() ? "none 🎉" : String.join(", ", missing)));
    }
}
