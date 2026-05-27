package careernavigator.roadmap;

import careernavigator.model.User;
import careernavigator.recommendation.SkillGapAnalyzer;

import java.util.*;

/**
 * Generates a phased learning roadmap tailored to the user's career goal
 * and current skill gaps.
 */
public class RoadmapGenerator {

    private final User user;
    private final SkillGapAnalyzer gapAnalyzer;

    // ── Roadmap data ─────────────────────────────────────────────────────────

    /** Full phase-based roadmap templates per career. */
    private static final Map<String, List<Phase>> ROADMAPS = new LinkedHashMap<>();

    record Phase(String title, List<String> topics) {}

    static {
        // ── Java Developer ────────────────────────────────────────────────────
        ROADMAPS.put("Java Developer", List.of(
            new Phase("Phase 1 – Core Java Fundamentals",
                List.of("Data Types & Variables","Operators","Control Statements (if/for/while/switch)","Arrays","String Manipulation")),
            new Phase("Phase 2 – Object-Oriented Programming",
                List.of("Classes & Objects","Inheritance","Polymorphism","Abstraction","Encapsulation","Interfaces")),
            new Phase("Phase 3 – Advanced Java Concepts",
                List.of("Exception Handling","Collections Framework (List/Set/Map)","Generics","File I/O","Multithreading")),
            new Phase("Phase 4 – Database Integration",
                List.of("SQL Basics & MySQL","JDBC","Database Design & Normalization","Transactions")),
            new Phase("Phase 5 – Web Fundamentals",
                List.of("Servlets","JSP","HTTP Basics","MVC Pattern")),
            new Phase("Phase 6 – Spring Ecosystem",
                List.of("Spring Core & DI","Spring Boot","Hibernate / JPA","Spring Data JPA")),
            new Phase("Phase 7 – APIs & Tools",
                List.of("REST API Design","JSON Handling","Git & GitHub","Maven / Gradle")),
            new Phase("Phase 8 – Interview Prep",
                List.of("Data Structures & Algorithms","LeetCode Practice","System Design Basics","Mock Interviews"))
        ));

        // ── Full Stack Developer ──────────────────────────────────────────────
        ROADMAPS.put("Full Stack Developer", List.of(
            new Phase("Phase 1 – HTML & CSS",
                List.of("HTML5 Semantics","CSS3 & Flexbox/Grid","Responsive Design","Bootstrap")),
            new Phase("Phase 2 – JavaScript",
                List.of("JavaScript ES6+","DOM Manipulation","Fetch API / AJAX","Async/Await & Promises")),
            new Phase("Phase 3 – Frontend Framework",
                List.of("React.js Fundamentals","Components & Props","State & Hooks","React Router","Redux")),
            new Phase("Phase 4 – Backend Development",
                List.of("Node.js & Express.js","REST API Design","Authentication (JWT)","Middleware")),
            new Phase("Phase 5 – Database",
                List.of("SQL (MySQL / PostgreSQL)","MongoDB","ORM / ODM (Sequelize / Mongoose)")),
            new Phase("Phase 6 – DevOps Basics",
                List.of("Git & GitHub","Docker Basics","CI/CD Pipelines","Deployment (Heroku / Vercel)")),
            new Phase("Phase 7 – Projects & Portfolio",
                List.of("Build 3 full-stack projects","Document on GitHub","Create portfolio website"))
        ));

        // ── Data Scientist ────────────────────────────────────────────────────
        ROADMAPS.put("Data Scientist", List.of(
            new Phase("Phase 1 – Python Fundamentals",
                List.of("Python Syntax","NumPy","Pandas","Matplotlib / Seaborn")),
            new Phase("Phase 2 – Statistics & Math",
                List.of("Descriptive Statistics","Probability","Hypothesis Testing","Linear Algebra")),
            new Phase("Phase 3 – Machine Learning",
                List.of("Supervised Learning","Unsupervised Learning","Model Evaluation","Scikit-Learn")),
            new Phase("Phase 4 – Advanced ML & Deep Learning",
                List.of("Neural Networks","TensorFlow / PyTorch","CNN & RNN","Transfer Learning")),
            new Phase("Phase 5 – Data Engineering",
                List.of("SQL for Data Analysis","Data Cleaning & Wrangling","Feature Engineering","Big Data Basics")),
            new Phase("Phase 6 – Deployment & Tools",
                List.of("Jupyter Notebooks","Git","Flask / FastAPI for ML APIs","Tableau / Power BI"))
        ));

        // ── AI / ML Engineer ─────────────────────────────────────────────────
        ROADMAPS.put("AI / ML Engineer", List.of(
            new Phase("Phase 1 – Python & Math",
                List.of("Python Advanced","Linear Algebra","Calculus","Probability & Statistics")),
            new Phase("Phase 2 – Core ML",
                List.of("Regression & Classification","Clustering","Model Tuning","Scikit-Learn")),
            new Phase("Phase 3 – Deep Learning",
                List.of("Neural Networks","TensorFlow / PyTorch","CNNs","RNNs & LSTMs")),
            new Phase("Phase 4 – Specialisations",
                List.of("NLP (BERT, GPT)","Computer Vision","Reinforcement Learning","GANs")),
            new Phase("Phase 5 – MLOps",
                List.of("Docker","MLflow","Model Monitoring","Cloud ML (AWS SageMaker / GCP Vertex AI)"))
        ));

        // ── Cybersecurity Analyst ─────────────────────────────────────────────
        ROADMAPS.put("Cybersecurity Analyst", List.of(
            new Phase("Phase 1 – Networking Basics",
                List.of("OSI Model","TCP/IP","DNS, DHCP, HTTP","Subnetting")),
            new Phase("Phase 2 – Linux & Scripting",
                List.of("Linux Command Line","Bash Scripting","Python for Security")),
            new Phase("Phase 3 – Security Concepts",
                List.of("Cryptography","Authentication & Access Control","Firewalls & IDS/IPS")),
            new Phase("Phase 4 – Ethical Hacking",
                List.of("Penetration Testing","Kali Linux","Metasploit","Wireshark")),
            new Phase("Phase 5 – Certifications & Practice",
                List.of("CompTIA Security+","CEH","TryHackMe / HackTheBox","CTF Challenges"))
        ));

        // ── Cloud Engineer ────────────────────────────────────────────────────
        ROADMAPS.put("Cloud Engineer", List.of(
            new Phase("Phase 1 – Linux & Networking",
                List.of("Linux Basics","Networking Fundamentals","SSH & Firewalls")),
            new Phase("Phase 2 – Cloud Fundamentals",
                List.of("AWS / Azure / GCP Core Services","IAM & Security","Storage & Databases")),
            new Phase("Phase 3 – Containers & Orchestration",
                List.of("Docker","Kubernetes","Helm Charts")),
            new Phase("Phase 4 – Infrastructure as Code",
                List.of("Terraform","Ansible","CloudFormation")),
            new Phase("Phase 5 – Monitoring & CI/CD",
                List.of("Jenkins","GitHub Actions","Prometheus & Grafana","ELK Stack"))
        ));

        // ── Mobile App Developer ──────────────────────────────────────────────
        ROADMAPS.put("Mobile App Developer", List.of(
            new Phase("Phase 1 – Programming Fundamentals",
                List.of("Java or Kotlin Basics","OOP Concepts","Data Structures")),
            new Phase("Phase 2 – Android Development",
                List.of("Android Studio Setup","Activities & Fragments","Layouts & Views","RecyclerView")),
            new Phase("Phase 3 – Backend Integration",
                List.of("REST APIs","Retrofit","Firebase","SQLite / Room")),
            new Phase("Phase 4 – Cross-Platform (Optional)",
                List.of("Flutter & Dart","React Native","State Management")),
            new Phase("Phase 5 – Publish & Monetise",
                List.of("Play Store Deployment","App Performance","Analytics","In-App Purchases"))
        ));

        // ── DevOps Engineer ───────────────────────────────────────────────────
        ROADMAPS.put("DevOps Engineer", List.of(
            new Phase("Phase 1 – Linux & Scripting",
                List.of("Linux Administration","Bash & Python Scripting","Cron Jobs")),
            new Phase("Phase 2 – Version Control",
                List.of("Git Advanced","GitHub / GitLab","Branching Strategies")),
            new Phase("Phase 3 – CI/CD",
                List.of("Jenkins","GitHub Actions","GitLab CI","Automated Testing")),
            new Phase("Phase 4 – Containers",
                List.of("Docker","Docker Compose","Kubernetes Basics","Helm")),
            new Phase("Phase 5 – Cloud & IaC",
                List.of("AWS / Azure Basics","Terraform","Ansible","Vault")),
            new Phase("Phase 6 – Monitoring",
                List.of("Prometheus","Grafana","ELK Stack","Alerting"))
        ));
    }

    // ── Constructor ───────────────────────────────────────────────────────────

    public RoadmapGenerator(User user, SkillGapAnalyzer gapAnalyzer) {
        this.user        = user;
        this.gapAnalyzer = gapAnalyzer;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /** Print full roadmap for the user's career goal. */
    public void generateRoadmap() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║     PERSONALISED LEARNING ROADMAP    ║");
        System.out.println("╚══════════════════════════════════════╝");

        String goal = user.getCareerGoal();
        if (goal == null || goal.isEmpty()) {
            System.out.println("  No career goal set. Please set one in your profile.");
            return;
        }

        // Try exact match first, then partial
        List<Phase> phases = findRoadmap(goal);
        if (phases == null) {
            System.out.println("  No roadmap template found for: " + goal);
            System.out.println("  Available templates: " + ROADMAPS.keySet());
            return;
        }

        List<String> missing = gapAnalyzer.getMissingSkills(goal);
        System.out.println("  Career Goal : " + goal);
        System.out.println("  Focus areas (your skill gaps): " +
            (missing.isEmpty() ? "none – all skills covered!" : String.join(", ", missing)));
        System.out.println();

        for (Phase phase : phases) {
            System.out.println("  ┌─ " + phase.title());
            for (String topic : phase.topics()) {
                boolean isMissing = isMissing(topic, missing);
                String marker = isMissing ? " ← learn this" : " ✔";
                System.out.println("  │  • " + topic + marker);
            }
            System.out.println("  └─────────────────────────────────────────");
        }

        System.out.println("\n  Estimated completion: 6–12 months (self-paced)");
        System.out.println("  ✔ marked = skill you already have  ← = needs to be learned");
    }

    /** Print roadmap for an arbitrary role. */
    public void generateRoadmapForRole(String role) {
        List<Phase> phases = findRoadmap(role);
        if (phases == null) {
            System.out.println("  No roadmap template for: " + role);
            return;
        }
        System.out.println("\n  Roadmap for " + role + ":");
        for (Phase phase : phases) {
            System.out.println("  ── " + phase.title());
            for (String topic : phase.topics())
                System.out.println("     • " + topic);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private List<Phase> findRoadmap(String goal) {
        if (ROADMAPS.containsKey(goal)) return ROADMAPS.get(goal);
        for (var entry : ROADMAPS.entrySet())
            if (entry.getKey().toLowerCase().contains(goal.toLowerCase()))
                return entry.getValue();
        return null;
    }

    private boolean isMissing(String topic, List<String> missing) {
        String topicLower = topic.toLowerCase();
        for (String m : missing)
            if (topicLower.contains(m.toLowerCase()) || m.toLowerCase().contains(topicLower))
                return true;
        return false;
    }
}
