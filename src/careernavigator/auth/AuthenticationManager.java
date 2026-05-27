package careernavigator.auth;

import careernavigator.model.User;
import careernavigator.util.FileManager;

import java.util.Map;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Handles user registration, login, and basic authentication logic.
 */
public class AuthenticationManager {

    private final Map<String, User> users;
    private final Scanner scanner;
    private User currentUser;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    public AuthenticationManager(Scanner scanner) {
        this.scanner = scanner;
        this.users   = FileManager.loadAllUsers();
        this.currentUser = null;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    public User getCurrentUser() { return currentUser; }
    public Map<String, User> getAllUsers() { return users; }

    /**
     * Walks the user through registration.
     * @return the newly-created User, or null on failure.
     */
    public User register() {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║       USER REGISTRATION      ║");
        System.out.println("╚══════════════════════════════╝");

        String name = prompt("Full Name");
        if (name.isEmpty()) { System.out.println("Name cannot be empty."); return null; }

        String email = prompt("Email Address");
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            System.out.println("Invalid email format."); return null;
        }
        if (emailExists(email)) {
            System.out.println("An account with this email already exists."); return null;
        }

        String password = promptPassword("Password (min 6 chars)");
        if (password.length() < 6) {
            System.out.println("Password too short."); return null;
        }
        String confirm = promptPassword("Confirm Password");
        if (!password.equals(confirm)) {
            System.out.println("Passwords do not match."); return null;
        }

        String department  = prompt("Department (e.g. Computer Science)");
        String academicYear = prompt("Academic Year (e.g. 3rd Year / Fresher)");

        String userId = FileManager.generateUserId(users);
        User newUser  = new User(userId, name, email, password, department, academicYear);
        FileManager.saveUser(newUser, users);

        System.out.println("\n✔ Registration successful! Your User ID: " + userId);
        return newUser;
    }

    /**
     * Logs in an existing user.
     * @return the authenticated User, or null on failure.
     */
    public User login() {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║          USER LOGIN          ║");
        System.out.println("╚══════════════════════════════╝");

        String email    = prompt("Email Address");
        String password = promptPassword("Password");

        for (User u : users.values()) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getPassword().equals(password)) {
                currentUser = u;
                System.out.println("\n✔ Welcome back, " + u.getName() + "! (ID: " + u.getUserId() + ")");
                return u;
            }
        }
        System.out.println("\n✘ Invalid email or password.");
        return null;
    }

    public void logout() {
        System.out.println("Goodbye, " + (currentUser != null ? currentUser.getName() : "User") + "!");
        currentUser = null;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private boolean emailExists(String email) {
        return users.values().stream()
                    .anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }

    private String prompt(String label) {
        System.out.print("  " + label + ": ");
        return scanner.nextLine().trim();
    }

    private String promptPassword(String label) {
        // In a real app use Console.readPassword(); Scanner used here for portability.
        System.out.print("  " + label + ": ");
        return scanner.nextLine().trim();
    }
}
