package careernavigator.assessment;

import careernavigator.model.AssessmentResult;
import careernavigator.model.User;
import careernavigator.util.FileManager;

import java.util.*;

/**
 * Conducts multiple-choice skill assessments across several categories.
 * Each category has 5 questions worth 20 points each (total 100 per category).
 */
public class SkillAssessment {

    private final User user;
    private final Scanner scanner;
    private AssessmentResult lastResult;

    // ── Question bank ────────────────────────────────────────────────────────

    /** Inner record for a single MCQ. */
    private record Question(String text, String[] options, int answerIndex) {}

    private static final Map<String, List<Question>> QUESTION_BANK = new LinkedHashMap<>();

    static {
        // ── Java ─────────────────────────────────────────────────────────────
        QUESTION_BANK.put("Java", List.of(
            new Question("Which keyword is used to prevent a class from being subclassed?",
                new String[]{"static","abstract","final","sealed"}, 2),
            new Question("What is the default value of an int instance variable in Java?",
                new String[]{"null","0","-1","undefined"}, 1),
            new Question("Which collection maintains insertion order and allows duplicates?",
                new String[]{"HashSet","TreeSet","ArrayList","HashMap"}, 2),
            new Question("What does the 'super' keyword refer to?",
                new String[]{"The current class","The parent class","An interface","A static method"}, 1),
            new Question("Which exception is thrown when you divide an integer by zero?",
                new String[]{"NullPointerException","ArithmeticException","NumberFormatException","StackOverflowError"}, 1)
        ));

        // ── SQL ──────────────────────────────────────────────────────────────
        QUESTION_BANK.put("SQL", List.of(
            new Question("Which SQL clause filters rows AFTER grouping?",
                new String[]{"WHERE","HAVING","FILTER","GROUP FILTER"}, 1),
            new Question("What does a PRIMARY KEY constraint enforce?",
                new String[]{"Uniqueness only","Not null only","Uniqueness + not null","Foreign reference"}, 2),
            new Question("Which JOIN returns all rows from both tables, filling NULLs where no match?",
                new String[]{"INNER JOIN","LEFT JOIN","FULL OUTER JOIN","CROSS JOIN"}, 2),
            new Question("What is the correct order of SQL clauses?",
                new String[]{"SELECT FROM WHERE GROUP HAVING ORDER",
                             "FROM SELECT WHERE HAVING GROUP ORDER",
                             "SELECT WHERE FROM GROUP HAVING ORDER",
                             "FROM WHERE SELECT GROUP HAVING ORDER"}, 0),
            new Question("Which aggregate function counts non-NULL values?",
                new String[]{"SUM","AVG","COUNT","TOTAL"}, 2)
        ));

        // ── Data Structures ──────────────────────────────────────────────────
        QUESTION_BANK.put("Data Structures & Algorithms", List.of(
            new Question("What is the time complexity of binary search on a sorted array?",
                new String[]{"O(n)","O(n log n)","O(log n)","O(1)"}, 2),
            new Question("Which data structure uses LIFO (Last In First Out)?",
                new String[]{"Queue","Stack","Deque","LinkedList"}, 1),
            new Question("What is the worst-case time complexity of QuickSort?",
                new String[]{"O(n log n)","O(n)","O(n²)","O(log n)"}, 2),
            new Question("A Binary Search Tree with n nodes has a minimum height of?",
                new String[]{"n","n/2","log₂n","√n"}, 2),
            new Question("Which traversal visits nodes in Left-Root-Right order?",
                new String[]{"Pre-order","Post-order","In-order","Level-order"}, 2)
        ));

        // ── OOP ──────────────────────────────────────────────────────────────
        QUESTION_BANK.put("Object-Oriented Programming", List.of(
            new Question("Which OOP principle hides internal implementation details?",
                new String[]{"Inheritance","Polymorphism","Encapsulation","Abstraction"}, 2),
            new Question("Method overriding is an example of which OOP concept?",
                new String[]{"Encapsulation","Run-time polymorphism","Compile-time polymorphism","Inheritance"}, 1),
            new Question("Which Java keyword is used to achieve abstraction via a class blueprint?",
                new String[]{"interface","abstract","extends","implements"}, 1),
            new Question("What does 'IS-A' relationship represent?",
                new String[]{"Composition","Aggregation","Inheritance","Association"}, 2),
            new Question("A class that cannot be instantiated directly is called?",
                new String[]{"Final class","Static class","Abstract class","Sealed class"}, 2)
        ));

        // ── Aptitude ─────────────────────────────────────────────────────────
        QUESTION_BANK.put("Aptitude", List.of(
            new Question("If 2x + 3 = 11, what is x?",
                new String[]{"3","4","5","6"}, 1),
            new Question("A train 150 m long passes a pole in 10 s. What is its speed in km/h?",
                new String[]{"54","45","60","72"}, 0),
            new Question("What is 15% of 240?",
                new String[]{"36","34","40","30"}, 0),
            new Question("If the ratio of A:B is 3:4 and B:C is 2:3, what is A:C?",
                new String[]{"1:2","3:8","9:16","1:4"}, 0),
            new Question("Complete the series: 2, 6, 12, 20, 30, ?",
                new String[]{"40","42","44","48"}, 1)
        ));

        // ── DBMS ─────────────────────────────────────────────────────────────
        QUESTION_BANK.put("Database Management Systems", List.of(
            new Question("What does ACID stand for in database transactions?",
                new String[]{"Accuracy Consistency Isolation Durability",
                             "Atomicity Consistency Isolation Durability",
                             "Atomicity Concurrency Isolation Durability",
                             "Atomicity Consistency Integrity Durability"}, 1),
            new Question("Which normal form eliminates partial dependencies?",
                new String[]{"1NF","2NF","3NF","BCNF"}, 1),
            new Question("What is a foreign key?",
                new String[]{"A primary key in the same table",
                             "A key that references a primary key in another table",
                             "A unique key with NULL allowed",
                             "A composite key"}, 1),
            new Question("Which command is used to remove all rows from a table without logging individual row deletions?",
                new String[]{"DELETE","DROP","TRUNCATE","REMOVE"}, 2),
            new Question("An ER diagram is used to represent?",
                new String[]{"Code structure","Database schema","Network topology","UI design"}, 1)
        ));
    }

    // ── Constructor ───────────────────────────────────────────────────────────

    public SkillAssessment(User user, Scanner scanner) {
        this.user    = user;
        this.scanner = scanner;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    public AssessmentResult getLastResult() { return lastResult; }

    /** Display the main assessment menu. */
    public void startAssessment() {
        boolean running = true;
        while (running) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║         SKILL ASSESSMENT             ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.println("  Available categories:");
            List<String> categories = new ArrayList<>(QUESTION_BANK.keySet());
            for (int i = 0; i < categories.size(); i++)
                System.out.printf("    %d. %s%n", i + 1, categories.get(i));
            System.out.println("    " + (categories.size() + 1) + ". Take ALL categories");
            System.out.println("    " + (categories.size() + 2) + ". View Past Scores");
            System.out.println("    0. Back to Menu");
            System.out.print("  Choice: ");

            String input = scanner.nextLine().trim();
            if (input.equals("0")) { running = false; continue; }

            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= categories.size()) {
                    conductTest(categories.get(choice - 1));
                } else if (choice == categories.size() + 1) {
                    for (String cat : categories) conductTest(cat);
                    displaySummary();
                } else if (choice == categories.size() + 2) {
                    displayPastScores();
                } else {
                    System.out.println("  Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a number.");
            }
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private void conductTest(String category) {
        List<Question> questions = QUESTION_BANK.get(category);
        if (questions == null) return;

        System.out.println("\n── " + category + " Assessment (" + questions.size() + " questions) ──");

        int correct = 0;
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            System.out.printf("%n  Q%d. %s%n", i + 1, q.text());
            for (int j = 0; j < q.options().length; j++)
                System.out.printf("    %c) %s%n", 'A' + j, q.options()[j]);
            System.out.print("  Your answer (A/B/C/D): ");
            String ans = scanner.nextLine().trim().toUpperCase();
            if (!ans.isEmpty() && (ans.charAt(0) - 'A') == q.answerIndex()) {
                System.out.println("  ✔ Correct!");
                correct++;
            } else {
                System.out.printf("  ✘ Wrong. Correct answer: %c) %s%n",
                    'A' + q.answerIndex(), q.options()[q.answerIndex()]);
            }
        }

        int score = (int) Math.round((correct * 100.0) / questions.size());
        System.out.printf("%n  ── Result: %d/%d correct → %d%%%n", correct, questions.size(), score);

        // Persist score
        Map<String, Integer> saved = FileManager.loadScores(user.getUserId());
        saved.put(category, score);
        FileManager.saveScores(user.getUserId(), saved);

        if (lastResult == null) lastResult = new AssessmentResult(user.getUserId());
        lastResult.addScore(category, score);
    }

    private void displaySummary() {
        if (lastResult == null) { System.out.println("  No results yet."); return; }
        System.out.println("\n" + lastResult);
    }

    private void displayPastScores() {
        Map<String, Integer> saved = FileManager.loadScores(user.getUserId());
        if (saved.isEmpty()) { System.out.println("  No past scores found."); return; }
        System.out.println("\n── Past Assessment Scores ──");
        saved.forEach((k, v) -> System.out.printf("  %-35s : %3d%%%n", k, v));
        double avg = saved.values().stream().mapToInt(i -> i).average().orElse(0);
        System.out.printf("  %-35s : %.1f%%%n", "OVERALL AVERAGE", avg);
    }
}
