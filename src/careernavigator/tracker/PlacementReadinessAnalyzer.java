package careernavigator.tracker;

import careernavigator.model.User;
import careernavigator.recommendation.SkillGapAnalyzer;
import careernavigator.util.FileManager;

import java.util.*;

/**
 * Evaluates a user's overall readiness for job placement, producing a score
 * out of 100 and actionable suggestions.
 */
public class PlacementReadinessAnalyzer {

    private final User user;
    private final SkillGapAnalyzer gapAnalyzer;

    public PlacementReadinessAnalyzer(User user, SkillGapAnalyzer gapAnalyzer) {
        this.user        = user;
        this.gapAnalyzer = gapAnalyzer;
    }

    /** Compute and display placement readiness. */
    public void analyze() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║    PLACEMENT READINESS ANALYZER      ║");
        System.out.println("╚══════════════════════════════════════╝");

        int score = 0;
        List<String> suggestions = new ArrayList<>();
        List<String> strengths   = new ArrayList<>();

        // ── 1. Skills (max 30 pts) ────────────────────────────────────────────
        int skillCount = user.getSkills().size();
        int skillPts   = Math.min(skillCount * 3, 30);
        score += skillPts;
        if (skillCount >= 8) strengths.add("Good skill breadth (" + skillCount + " skills)");
        else suggestions.add("Add more skills to your profile (currently " + skillCount + "; aim for 8+)");

        // ── 2. Skill coverage of career goal (max 25 pts) ────────────────────
        String goal = user.getCareerGoal();
        if (goal != null && !goal.isEmpty()) {
            List<String> missing = gapAnalyzer.getMissingSkills(goal);
            List<String> matched = gapAnalyzer.getMatchedSkills(goal);
            int total = matched.size() + missing.size();
            double coverage = total > 0 ? matched.size() * 1.0 / total : 0;
            int coveragePts = (int) Math.round(coverage * 25);
            score += coveragePts;
            if (coverage >= 0.7) strengths.add("Strong skill coverage for " + goal + " (" + (int)(coverage*100) + "%)");
            else suggestions.add("Learn remaining skills for " + goal + ": " + String.join(", ", missing.subList(0, Math.min(3, missing.size()))));
        } else {
            suggestions.add("Set a career goal in your profile.");
        }

        // ── 3. Certifications (max 20 pts) ────────────────────────────────────
        int certCount = user.getCertifications().size();
        int certPts   = Math.min(certCount * 5, 20);
        score += certPts;
        if (certCount >= 2) strengths.add("Has " + certCount + " certification(s)");
        else suggestions.add("Earn at least 2 relevant certifications (currently " + certCount + ")");

        // ── 4. Assessment scores (max 15 pts) ────────────────────────────────
        Map<String, Integer> scores = FileManager.loadScores(user.getUserId());
        int avgScore = 0;
        if (!scores.isEmpty()) {
            avgScore = (int) scores.values().stream().mapToInt(i -> i).average().orElse(0);
            int scorePts = (int) Math.round(avgScore / 100.0 * 15);
            score += scorePts;
            if (avgScore >= 70) strengths.add("Assessment average: " + avgScore + "%");
            else suggestions.add("Improve assessment scores (current avg: " + avgScore + "%, target: 70%+)");
            // DSA-specific advice
            int dsa = scores.getOrDefault("Data Structures & Algorithms", 0);
            if (dsa < 60) suggestions.add("Improve Data Structures & Algorithms (scored " + dsa + "%) – critical for interviews");
        } else {
            suggestions.add("Complete skill assessments to strengthen your profile.");
        }

        // ── 5. Profile completeness (max 10 pts) ─────────────────────────────
        int completeness = 0;
        if (!user.getName().isEmpty()) completeness++;
        if (!user.getEmail().isEmpty()) completeness++;
        if (!user.getDepartment().isEmpty()) completeness++;
        if (!user.getAcademicYear().isEmpty()) completeness++;
        if (!user.getCareerGoal().isEmpty()) completeness++;
        if (!user.getSkills().isEmpty()) completeness++;
        if (!user.getInterests().isEmpty()) completeness++;
        if (!user.getCertifications().isEmpty()) completeness++;
        int profilePts = (int) Math.round(completeness / 8.0 * 10);
        score += profilePts;
        if (completeness == 8) strengths.add("Profile 100% complete");
        else suggestions.add("Complete your profile (interests, certifications, career goal)");

        // Cap at 100
        score = Math.min(score, 100);
        user.setPlacementScore(score);
        Map<String, User> all = FileManager.loadAllUsers();
        FileManager.saveUser(user, all);

        // ── Output ────────────────────────────────────────────────────────────
        System.out.println("  User: " + user.getName());
        System.out.println("  Goal: " + (goal != null && !goal.isEmpty() ? goal : "(not set)"));
        System.out.println();
        System.out.println("  ┌─ Placement Readiness Score ─┐");
        System.out.printf ("  │   %3d / 100                  │%n", score);
        System.out.println("  └─────────────────────────────┘");
        printBar(score);
        System.out.println("  Grade: " + grade(score));

        System.out.println("\n  ✔ Strengths:");
        if (strengths.isEmpty()) System.out.println("    Keep building your profile!");
        else for (String s : strengths) System.out.println("    • " + s);

        System.out.println("\n  ⚡ Improvement Areas:");
        if (suggestions.isEmpty()) System.out.println("    Excellent! You're well-prepared.");
        else for (String s : suggestions) System.out.println("    • " + s);

        System.out.println("\n  ── Score Breakdown ──────────────────────────────");
        System.out.printf("    Skills (×3, max 30)        : %2d pts%n", Math.min(skillCount * 3, 30));
        System.out.printf("    Skill coverage of goal     : up to 25 pts%n");
        System.out.printf("    Certifications (×5, max 20): %2d pts%n", certPts);
        System.out.printf("    Assessment avg %3d%%        : up to 15 pts%n", avgScore);
        System.out.printf("    Profile completeness       : %2d pts%n", profilePts);
    }

    private String grade(int score) {
        if (score >= 85) return "A – Highly Job-Ready 🎉";
        if (score >= 70) return "B – Good – minor gaps to fill";
        if (score >= 55) return "C – Average – active improvement needed";
        if (score >= 40) return "D – Below Average – significant work required";
        return "E – Just starting – follow the roadmap";
    }

    private void printBar(int score) {
        int filled = score / 5;
        System.out.print("  [");
        for (int i = 0; i < 20; i++) {
            if (i < filled) System.out.print(score >= 70 ? "█" : "▓");
            else System.out.print("░");
        }
        System.out.printf("] %d%%%n%n", score);
    }
}
