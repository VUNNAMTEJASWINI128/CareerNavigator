package careernavigator.recommendation;

import careernavigator.model.User;
import careernavigator.util.FileManager;

import java.util.*;

/**
 * Analyses a user's skills, interests, and assessment scores to recommend
 * suitable career paths.
 */
public class CareerRecommendationEngine {

    private final User user;

    /**
     * Maps a career role to the skills that support it.
     * The recommendation score is how many of the user's skills match.
     */
    private static final Map<String, List<String>> CAREER_SKILL_MAP = new LinkedHashMap<>();

    static {
        CAREER_SKILL_MAP.put("Java Developer",
            List.of("Java","OOP","Spring Boot","Hibernate","JDBC","Maven","Git","REST API","SQL"));
        CAREER_SKILL_MAP.put("Full Stack Developer",
            List.of("HTML","CSS","JavaScript","React","Node.js","Java","SQL","REST API","Git"));
        CAREER_SKILL_MAP.put("Data Scientist",
            List.of("Python","R","Machine Learning","Deep Learning","Pandas","NumPy","SQL","Statistics","Tableau"));
        CAREER_SKILL_MAP.put("AI / ML Engineer",
            List.of("Python","TensorFlow","PyTorch","Machine Learning","Deep Learning","NLP","OpenCV","NumPy"));
        CAREER_SKILL_MAP.put("Cybersecurity Analyst",
            List.of("Networking","Linux","Ethical Hacking","Wireshark","Cryptography","Python","Firewalls","SIEM"));
        CAREER_SKILL_MAP.put("Cloud Engineer",
            List.of("AWS","Azure","GCP","Linux","Docker","Kubernetes","Terraform","Networking","Python"));
        CAREER_SKILL_MAP.put("Mobile App Developer",
            List.of("Android","Kotlin","Java","Flutter","Dart","iOS","Swift","React Native","Firebase"));
        CAREER_SKILL_MAP.put("DevOps Engineer",
            List.of("Docker","Kubernetes","Jenkins","CI/CD","Linux","Git","Ansible","Terraform","Python"));
        CAREER_SKILL_MAP.put("Backend Developer",
            List.of("Java","Python","Node.js","SQL","REST API","Spring Boot","Express.js","Git","MongoDB"));
        CAREER_SKILL_MAP.put("Database Administrator",
            List.of("SQL","MySQL","Oracle","PostgreSQL","MongoDB","DBMS","Query Optimization","Backup","Indexing"));
    }

    /** Maps domain interests to career roles. */
    private static final Map<String, List<String>> INTEREST_CAREER_MAP = Map.of(
        "Java Development",              List.of("Java Developer","Backend Developer"),
        "Full Stack Development",        List.of("Full Stack Developer","Backend Developer"),
        "Data Science",                  List.of("Data Scientist","AI / ML Engineer"),
        "Artificial Intelligence",       List.of("AI / ML Engineer","Data Scientist"),
        "Cybersecurity",                 List.of("Cybersecurity Analyst"),
        "Cloud Computing",               List.of("Cloud Engineer","DevOps Engineer"),
        "Mobile Application Development",List.of("Mobile App Developer"),
        "DevOps Engineering",            List.of("DevOps Engineer","Cloud Engineer")
    );

    public CareerRecommendationEngine(User user) { this.user = user; }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Returns a ranked list of (careerRole, matchScore) pairs.
     * Score = number of matching skills + 3 bonus for interest match.
     */
    public List<Map.Entry<String, Integer>> recommendCareers() {
        Set<String> userSkillsLower = new HashSet<>();
        for (String s : user.getSkills()) userSkillsLower.add(s.toLowerCase());

        // Build score map
        Map<String, Integer> scoreMap = new LinkedHashMap<>();
        for (var entry : CAREER_SKILL_MAP.entrySet()) {
            int match = 0;
            for (String s : entry.getValue())
                if (userSkillsLower.contains(s.toLowerCase())) match++;
            scoreMap.put(entry.getKey(), match);
        }

        // Boost for matching interests
        for (String interest : user.getInterests()) {
            List<String> roles = INTEREST_CAREER_MAP.getOrDefault(interest, List.of());
            for (String role : roles)
                scoreMap.merge(role, 3, Integer::sum);
        }

        // Boost for explicit career goal
        if (!user.getCareerGoal().isEmpty()) {
            scoreMap.merge(user.getCareerGoal(), 5, Integer::sum);
            // partial match on goal keyword
            for (String role : scoreMap.keySet()) {
                if (role.toLowerCase().contains(user.getCareerGoal().toLowerCase()) && !role.equals(user.getCareerGoal()))
                    scoreMap.merge(role, 2, Integer::sum);
            }
        }

        // Sort descending by score, take top 5 with score > 0
        List<Map.Entry<String, Integer>> ranked = new ArrayList<>(scoreMap.entrySet());
        ranked.sort((a, b) -> b.getValue() - a.getValue());
        ranked.removeIf(e -> e.getValue() == 0);
        return ranked.subList(0, Math.min(5, ranked.size()));
    }

    /** Display recommendations to console. */
    public void displayRecommendations() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║      CAREER RECOMMENDATIONS          ║");
        System.out.println("╚══════════════════════════════════════╝");

        if (user.getSkills().isEmpty() && user.getInterests().isEmpty()) {
            System.out.println("  Please add skills and interests to your profile first.");
            return;
        }

        List<Map.Entry<String, Integer>> recs = recommendCareers();
        if (recs.isEmpty()) {
            System.out.println("  No strong matches found. Please update your skills/interests.");
            return;
        }

        System.out.println("  Based on your profile, recommended careers:\n");
        int rank = 1;
        for (var entry : recs) {
            System.out.printf("  %d. %-35s (match score: %d)%n", rank++, entry.getKey(), entry.getValue());
        }

        System.out.println("\n  Top recommendation: " + recs.get(0).getKey());
        System.out.println("  Tip: Set this as your career goal in your profile to get a personalised roadmap!");
    }

    /** Return the skills required for a given career role. */
    public List<String> getRequiredSkills(String careerRole) {
        for (var entry : CAREER_SKILL_MAP.entrySet())
            if (entry.getKey().equalsIgnoreCase(careerRole)) return entry.getValue();
        return List.of();
    }

    public Map<String, List<String>> getFullCareerSkillMap() { return CAREER_SKILL_MAP; }
}
