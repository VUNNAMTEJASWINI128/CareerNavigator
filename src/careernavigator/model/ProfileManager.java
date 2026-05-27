package careernavigator.model;

import careernavigator.util.FileManager;

import java.util.*;

/**
 * Manages viewing and editing a user's profile:
 * skills, interests, career goal, and certifications.
 */
public class ProfileManager {

    private final User user;
    private final Map<String, User> allUsers;
    private final Scanner scanner;

    // Supported domains users can choose as interests / career goals
    public static final List<String> DOMAINS = List.of(
        "Java Development",
        "Full Stack Development",
        "Data Science",
        "Artificial Intelligence",
        "Cybersecurity",
        "Cloud Computing",
        "Mobile Application Development",
        "DevOps Engineering"
    );

    public ProfileManager(User user, Map<String, User> allUsers, Scanner scanner) {
        this.user     = user;
        this.allUsers = allUsers;
        this.scanner  = scanner;
    }

    // ── Display ───────────────────────────────────────────────────────────────

    public void displayProfile() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║           USER PROFILE               ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.printf("  Name         : %s%n", user.getName());
        System.out.printf("  User ID      : %s%n", user.getUserId());
        System.out.printf("  Email        : %s%n", user.getEmail());
        System.out.printf("  Department   : %s%n", user.getDepartment());
        System.out.printf("  Academic Year: %s%n", user.getAcademicYear());
        System.out.printf("  Career Goal  : %s%n",
            user.getCareerGoal().isEmpty() ? "(not set)" : user.getCareerGoal());
        System.out.printf("  Skills       : %s%n",
            user.getSkills().isEmpty() ? "(none)" : String.join(", ", user.getSkills()));
        System.out.printf("  Interests    : %s%n",
            user.getInterests().isEmpty() ? "(none)" : String.join(", ", user.getInterests()));
        System.out.printf("  Certifications: %s%n",
            user.getCertifications().isEmpty() ? "(none)" : String.join(", ", user.getCertifications()));
        System.out.printf("  Placement Score: %d/100%n", user.getPlacementScore());
    }

    // ── Edit menu ─────────────────────────────────────────────────────────────

    public void editProfile() {
        boolean editing = true;
        while (editing) {
            System.out.println("\n── Edit Profile ──────────────────────");
            System.out.println("  1. Add Skill");
            System.out.println("  2. Remove Skill");
            System.out.println("  3. Add Interest");
            System.out.println("  4. Add Certification");
            System.out.println("  5. Set Career Goal");
            System.out.println("  6. Update Name / Department / Year");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> addSkill();
                case "2" -> removeSkill();
                case "3" -> addInterest();
                case "4" -> addCertification();
                case "5" -> setCareerGoal();
                case "6" -> updateBasicInfo();
                case "0" -> editing = false;
                default  -> System.out.println("  Invalid choice.");
            }
            FileManager.saveUser(user, allUsers);
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private void addSkill() {
        System.out.print("  Enter skill to add: ");
        String skill = scanner.nextLine().trim();
        if (!skill.isEmpty()) {
            user.addSkill(skill);
            System.out.println("  ✔ Skill added: " + skill);
        }
    }

    private void removeSkill() {
        if (user.getSkills().isEmpty()) { System.out.println("  No skills to remove."); return; }
        System.out.println("  Current skills: " + user.getSkills());
        System.out.print("  Enter skill to remove: ");
        String skill = scanner.nextLine().trim();
        user.removeSkill(skill);
        System.out.println("  ✔ Skill removed (if it existed): " + skill);
    }

    private void addInterest() {
        System.out.println("  Available domains:");
        for (int i = 0; i < DOMAINS.size(); i++)
            System.out.printf("    %d. %s%n", i + 1, DOMAINS.get(i));
        System.out.print("  Select number (or type custom): ");
        String input = scanner.nextLine().trim();
        String interest;
        try {
            int idx = Integer.parseInt(input) - 1;
            interest = (idx >= 0 && idx < DOMAINS.size()) ? DOMAINS.get(idx) : input;
        } catch (NumberFormatException e) { interest = input; }
        if (!interest.isEmpty()) { user.addInterest(interest); System.out.println("  ✔ Interest added: " + interest); }
    }

    private void addCertification() {
        System.out.print("  Enter certification name: ");
        String cert = scanner.nextLine().trim();
        if (!cert.isEmpty()) { user.addCertification(cert); System.out.println("  ✔ Certification added: " + cert); }
    }

    private void setCareerGoal() {
        System.out.println("  Available domains:");
        for (int i = 0; i < DOMAINS.size(); i++)
            System.out.printf("    %d. %s%n", i + 1, DOMAINS.get(i));
        System.out.print("  Select number (or type custom): ");
        String input = scanner.nextLine().trim();
        String goal;
        try {
            int idx = Integer.parseInt(input) - 1;
            goal = (idx >= 0 && idx < DOMAINS.size()) ? DOMAINS.get(idx) : input;
        } catch (NumberFormatException e) { goal = input; }
        user.setCareerGoal(goal);
        System.out.println("  ✔ Career goal set to: " + goal);
    }

    private void updateBasicInfo() {
        System.out.print("  New name (Enter to keep '" + user.getName() + "'): ");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) user.setName(name);

        System.out.print("  New department (Enter to keep '" + user.getDepartment() + "'): ");
        String dept = scanner.nextLine().trim();
        if (!dept.isEmpty()) user.setDepartment(dept);

        System.out.print("  New academic year (Enter to keep '" + user.getAcademicYear() + "'): ");
        String year = scanner.nextLine().trim();
        if (!year.isEmpty()) user.setAcademicYear(year);

        System.out.println("  ✔ Profile updated.");
    }
}
