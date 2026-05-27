package careernavigator.util;

import careernavigator.model.User;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Handles all file-based persistence for Career Navigator.
 * Data directory: data/
 *   users.txt          – one user per line (pipe-delimited)
 *   progress_<uid>.txt – completed items for a user
 *   scores_<uid>.txt   – assessment scores
 */
public class FileManager {

    private static final String DATA_DIR       = "data/";
    private static final String USERS_FILE     = DATA_DIR + "users.txt";
    private static final String PROGRESS_PREFIX = DATA_DIR + "progress_";
    private static final String SCORES_PREFIX   = DATA_DIR + "scores_";

    static {
        new File(DATA_DIR).mkdirs();
    }

    // ── User persistence ─────────────────────────────────────────────────────

    /** Load all users from disk. Returns empty map on first run. */
    public static Map<String, User> loadAllUsers() {
        Map<String, User> map = new LinkedHashMap<>();
        File f = new File(USERS_FILE);
        if (!f.exists()) return map;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    User u = User.fromFileString(line);
                    if (u != null) map.put(u.getUserId(), u);
                }
            }
        } catch (IOException e) {
            System.err.println("[FileManager] Error loading users: " + e.getMessage());
        }
        return map;
    }

    /** Persist all users to disk (overwrites). */
    public static void saveAllUsers(Map<String, User> users) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User u : users.values()) pw.println(u.toFileString());
        } catch (IOException e) {
            System.err.println("[FileManager] Error saving users: " + e.getMessage());
        }
    }

    /** Save or update a single user. */
    public static void saveUser(User user, Map<String, User> allUsers) {
        allUsers.put(user.getUserId(), user);
        saveAllUsers(allUsers);
    }

    // ── Progress persistence ─────────────────────────────────────────────────

    public static List<String> loadProgress(String userId) {
        return loadLines(PROGRESS_PREFIX + userId + ".txt");
    }

    public static void saveProgress(String userId, List<String> completed) {
        saveLines(PROGRESS_PREFIX + userId + ".txt", completed);
    }

    // ── Assessment score persistence ─────────────────────────────────────────

    /** Store format: "Category=Score" one per line. */
    public static Map<String, Integer> loadScores(String userId) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (String line : loadLines(SCORES_PREFIX + userId + ".txt")) {
            String[] parts = line.split("=", 2);
            if (parts.length == 2) {
                try { map.put(parts[0], Integer.parseInt(parts[1])); }
                catch (NumberFormatException ignored) {}
            }
        }
        return map;
    }

    public static void saveScores(String userId, Map<String, Integer> scores) {
        List<String> lines = new ArrayList<>();
        scores.forEach((k, v) -> lines.add(k + "=" + v));
        saveLines(SCORES_PREFIX + userId + ".txt", lines);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static List<String> loadLines(String path) {
        List<String> lines = new ArrayList<>();
        File f = new File(path);
        if (!f.exists()) return lines;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) lines.add(line);
            }
        } catch (IOException e) {
            System.err.println("[FileManager] Error reading " + path + ": " + e.getMessage());
        }
        return lines;
    }

    private static void saveLines(String path, List<String> lines) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            for (String l : lines) pw.println(l);
        } catch (IOException e) {
            System.err.println("[FileManager] Error writing " + path + ": " + e.getMessage());
        }
    }

    /** Generate a simple sequential user ID. */
    public static String generateUserId(Map<String, User> existing) {
        int next = existing.size() + 1;
        return String.format("U%04d", next);
    }
}
