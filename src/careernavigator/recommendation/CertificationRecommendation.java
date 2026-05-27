package careernavigator.recommendation;

import careernavigator.model.User;

import java.util.*;

/**
 * Recommends industry-recognised certifications based on the user's career goal.
 */
public class CertificationRecommendation {

    private final User user;

    record Certification(String name, String provider, String level, String url) {}

    private static final Map<String, List<Certification>> CERT_MAP = new LinkedHashMap<>();

    static {
        CERT_MAP.put("Java Developer", List.of(
            new Certification("Oracle Certified Associate Java SE Programmer (OCAJP)",
                "Oracle","Beginner","https://education.oracle.com"),
            new Certification("Oracle Certified Professional Java SE Programmer (OCPJP)",
                "Oracle","Intermediate","https://education.oracle.com"),
            new Certification("Spring Professional Certification",
                "VMware","Intermediate","https://spring.io/training"),
            new Certification("Git & GitHub Certification",
                "GitHub / Coursera","Beginner","https://www.coursera.org"),
            new Certification("SQL Certification (HackerRank)",
                "HackerRank","Beginner","https://www.hackerrank.com/skills-verification")
        ));

        CERT_MAP.put("Full Stack Developer", List.of(
            new Certification("Meta Front-End Developer Certificate",
                "Meta / Coursera","Beginner-Intermediate","https://www.coursera.org"),
            new Certification("Meta Back-End Developer Certificate",
                "Meta / Coursera","Beginner-Intermediate","https://www.coursera.org"),
            new Certification("MongoDB Associate Developer",
                "MongoDB University","Intermediate","https://university.mongodb.com"),
            new Certification("AWS Certified Cloud Practitioner",
                "Amazon Web Services","Beginner","https://aws.amazon.com/certification")
        ));

        CERT_MAP.put("Data Scientist", List.of(
            new Certification("IBM Data Science Professional Certificate",
                "IBM / Coursera","Beginner-Intermediate","https://www.coursera.org"),
            new Certification("Google Data Analytics Certificate",
                "Google / Coursera","Beginner","https://grow.google/certificates/data-analytics"),
            new Certification("Microsoft Certified: Azure Data Scientist Associate",
                "Microsoft","Intermediate","https://learn.microsoft.com"),
            new Certification("TensorFlow Developer Certificate",
                "Google","Intermediate","https://www.tensorflow.org/certificate")
        ));

        CERT_MAP.put("AI / ML Engineer", List.of(
            new Certification("TensorFlow Developer Certificate",
                "Google","Intermediate","https://www.tensorflow.org/certificate"),
            new Certification("AWS Certified Machine Learning – Specialty",
                "Amazon Web Services","Advanced","https://aws.amazon.com/certification"),
            new Certification("Deep Learning Specialisation",
                "deeplearning.ai / Coursera","Intermediate","https://www.coursera.org"),
            new Certification("Hugging Face NLP Certificate",
                "Hugging Face","Intermediate","https://huggingface.co/learn")
        ));

        CERT_MAP.put("Cybersecurity Analyst", List.of(
            new Certification("CompTIA Security+",
                "CompTIA","Entry-level","https://www.comptia.org"),
            new Certification("Certified Ethical Hacker (CEH)",
                "EC-Council","Intermediate","https://www.eccouncil.org"),
            new Certification("CompTIA Network+",
                "CompTIA","Entry-level","https://www.comptia.org"),
            new Certification("Certified Information Systems Security Professional (CISSP)",
                "ISC²","Advanced","https://www.isc2.org")
        ));

        CERT_MAP.put("Cloud Engineer", List.of(
            new Certification("AWS Certified Cloud Practitioner",
                "Amazon Web Services","Beginner","https://aws.amazon.com/certification"),
            new Certification("AWS Certified Solutions Architect – Associate",
                "Amazon Web Services","Intermediate","https://aws.amazon.com/certification"),
            new Certification("Google Associate Cloud Engineer",
                "Google Cloud","Intermediate","https://cloud.google.com/certification"),
            new Certification("Microsoft Azure Fundamentals (AZ-900)",
                "Microsoft","Beginner","https://learn.microsoft.com"),
            new Certification("Certified Kubernetes Administrator (CKA)",
                "CNCF / Linux Foundation","Advanced","https://training.linuxfoundation.org")
        ));

        CERT_MAP.put("Mobile App Developer", List.of(
            new Certification("Associate Android Developer",
                "Google","Intermediate","https://developers.google.com/certification"),
            new Certification("Flutter Certification (Udemy / Coursera)",
                "Community","Beginner-Intermediate","https://www.udemy.com"),
            new Certification("Oracle Certified Java Programmer",
                "Oracle","Intermediate","https://education.oracle.com")
        ));

        CERT_MAP.put("DevOps Engineer", List.of(
            new Certification("AWS Certified DevOps Engineer – Professional",
                "Amazon Web Services","Advanced","https://aws.amazon.com/certification"),
            new Certification("Certified Kubernetes Administrator (CKA)",
                "CNCF / Linux Foundation","Intermediate","https://training.linuxfoundation.org"),
            new Certification("HashiCorp Certified: Terraform Associate",
                "HashiCorp","Intermediate","https://developer.hashicorp.com/certifications"),
            new Certification("Docker Certified Associate (DCA)",
                "Docker","Intermediate","https://training.mirantis.com")
        ));

        // Aliases
        CERT_MAP.put("Backend Developer", CERT_MAP.get("Java Developer"));
    }

    public CertificationRecommendation(User user) { this.user = user; }

    public void displayRecommendations() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║   CERTIFICATION RECOMMENDATIONS      ║");
        System.out.println("╚══════════════════════════════════════╝");

        String goal = user.getCareerGoal();
        if (goal == null || goal.isEmpty()) {
            System.out.println("  Please set a career goal first.");
            return;
        }

        List<Certification> certs = findCerts(goal);
        if (certs == null || certs.isEmpty()) {
            System.out.println("  No certification data for: " + goal);
            return;
        }

        Set<String> earned = new HashSet<>();
        for (String c : user.getCertifications()) earned.add(c.toLowerCase());

        System.out.println("  Certifications for: " + goal + "\n");
        for (int i = 0; i < certs.size(); i++) {
            Certification c = certs.get(i);
            boolean done = earned.stream().anyMatch(e -> e.contains(c.name().toLowerCase().substring(0, Math.min(10, c.name().length()))));
            String status = done ? " ✔ (earned)" : "";
            System.out.printf("  %d. %s%s%n", i + 1, c.name(), status);
            System.out.printf("     Provider: %-30s Level: %s%n", c.provider(), c.level());
            System.out.println("     URL: " + c.url());
            System.out.println();
        }
    }

    private List<Certification> findCerts(String goal) {
        if (CERT_MAP.containsKey(goal)) return CERT_MAP.get(goal);
        for (var entry : CERT_MAP.entrySet())
            if (entry.getKey().toLowerCase().contains(goal.toLowerCase()))
                return entry.getValue();
        return null;
    }
}
