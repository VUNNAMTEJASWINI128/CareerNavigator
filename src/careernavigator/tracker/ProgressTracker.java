package careernavigator.tracker;

import careernavigator.model.User;
import careernavigator.recommendation.SkillGapAnalyzer;
import careernavigator.util.FileManager;

import java.util.*;

/**
 * Tracks which skills, courses, projects, and certifications a user has completed.
 */
public class ProgressTracker {

    private final User user;
    private final SkillGapAnalyzer gapAnalyzer;
    private final Scanner scanner;

    /** All items the user has marked as complete. */
    private final List<String> completed;

    public ProgressTracker(User user, SkillGapAnalyzer gapAnalyzer, Scanner scanner) {
        this.user        = user;
        this.gapAnalyzer = gapAnalyzer;
        this.scanner     = scanner;
        this.completed   = FileManager.loadProgress(user.getUserId());
    }

    // ── Public API ────────────────────────────────────────────────────────────

    public void showMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║         PROGRESS TRACKER             ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.println("  1. View My Progress");
            System.out.println("  2. Mark Item as Complete");
            System.out.println("  3. Remove Completed Item");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> displayProgress();
                case "2" -> markComplete();
                case "3" -> removeCompleted();
                case "0" -> running = false;
                default  -> System.out.println("  Invalid choice.");
            }
        }
    }

    // ── Display ───────────────────────────────────────────────────────────────

    public void displayProgress() {
        System.out.println("\n── Progress Report ───────────────────────────────");
        System.out.println("  User    : " + user.getName());
        System.out.println("  Goal    : " + (user.getCareerGoal().isEmpty() ? "(not set)" : user.getCareerGoal()));
        System.out.println();

        // Skills
        List<String> userSkills = user.getSkills();
        System.out.println("  ── Skills in Profile: " + userSkills.size());
        for (String s : userSkills) System.out.println("    ✔ " + s);

        // Certifications
        List<String> certs = user.getCertifications();
        System.out.println("\n  ── Certifications Earned: " + certs.size());
        for (String c : certs) System.out.println("    ✔ " + c);

        // Completed learning items
        System.out.println("\n  ── Completed Learning Items: " + completed.size());
        for (String item : completed) System.out.println("    ✔ " + item);

        // Gap analysis
        String goal = user.getCareerGoal();
        if (goal != null && !goal.isEmpty()) {
            List<String> missing = gapAnalyzer.getMissingSkills(goal);
            System.out.println("\n  ── Pending Skills for " + goal + ": " + missing.size());
            for (String m : missing) System.out.println("    ○ " + m);

            // Compute % progress
            int total = gapAnalyzer.getMatchedSkills(goal).size() + missing.size();
            int done  = gapAnalyzer.getMatchedSkills(goal).size();
            double pct = total > 0 ? (done * 100.0 / total) : 0;
            System.out.printf("%n  ── Overall Skill Coverage: %d/%d (%.0f%%)%n", done, total, pct);
            printProgressBar(pct);
        }
    }

    // ── Mutations ─────────────────────────────────────────────────────────────

    private void markComplete() {
        System.out.print("  Enter item to mark complete (e.g. 'Spring Boot', 'Project: E-Commerce'): ");
        String item = scanner.nextLine().trim();
        if (!item.isEmpty() && !completed.contains(item)) {
            completed.add(item);
            FileManager.saveProgress(user.getUserId(), completed);
            // Also add as a skill if it looks like a skill name
            user.addSkill(item);
            Map<String, User> all = FileManager.loadAllUsers();
            FileManager.saveUser(user, all);
            System.out.println("  ✔ Marked as complete: " + item);
        } else {
            System.out.println("  Already completed or empty.");
        }
    }

    private void removeCompleted() {
        if (completed.isEmpty()) { System.out.println("  Nothing to remove."); return; }
        System.out.println("  Completed items:");
        for (int i = 0; i < completed.size(); i++)
            System.out.printf("    %d. %s%n", i + 1, completed.get(i));
        System.out.print("  Enter number to remove: ");
        try {
            int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (idx >= 0 && idx < completed.size()) {
                String removed = completed.remove(idx);
                FileManager.saveProgress(user.getUserId(), completed);
                System.out.println("  ✔ Removed: " + removed);
            }
        } catch (NumberFormatException e) { System.out.println("  Invalid number."); }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void printProgressBar(double pct) {
        int filled = (int) (pct / 5); // 20-block bar
        System.out.print("  [");
        for (int i = 0; i < 20; i++) System.out.print(i < filled ? "█" : "░");
        System.out.printf("] %.0f%%%n", pct);
    }
}
