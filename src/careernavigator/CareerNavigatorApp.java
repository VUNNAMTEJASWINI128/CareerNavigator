package careernavigator;

import careernavigator.assessment.SkillAssessment;
import careernavigator.auth.AuthenticationManager;
import careernavigator.model.ProfileManager;
import careernavigator.model.User;
import careernavigator.recommendation.*;
import careernavigator.roadmap.RoadmapGenerator;
import careernavigator.tracker.PlacementReadinessAnalyzer;
import careernavigator.tracker.ProgressTracker;

import java.util.Scanner;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║              CAREER NAVIGATOR – Main Application             ║
 * ║   AI-Powered Career Guidance System for Students             ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Entry point. Controls the top-level menu flow.
 * Run: javac -d out src/careernavigator/**\/*.java && java -cp out careernavigator.CareerNavigatorApp
 */
public class CareerNavigatorApp {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static AuthenticationManager authManager;
    private static User currentUser;

    public static void main(String[] args) {
        authManager = new AuthenticationManager(SCANNER);
        printBanner();
        mainLoop();
        System.out.println("\nThank you for using Career Navigator. Good luck! 🚀");
        SCANNER.close();
    }

    // ── Menus ─────────────────────────────────────────────────────────────────

    private static void mainLoop() {
        boolean running = true;
        while (running) {
            System.out.println("\n════════════════════════════════════════");
            System.out.println("  CAREER NAVIGATOR – Main Menu");
            System.out.println("════════════════════════════════════════");
            System.out.println("  1. Register");
            System.out.println("  2. Login");
            System.out.println("  0. Exit");
            System.out.print("  Choice: ");

            switch (SCANNER.nextLine().trim()) {
                case "1" -> authManager.register();
                case "2" -> {
                    currentUser = authManager.login();
                    if (currentUser != null) userDashboard();
                }
                case "0" -> running = false;
                default  -> System.out.println("  Invalid choice.");
            }
        }
    }

    private static void userDashboard() {
        // Build module instances for this session
        CareerRecommendationEngine engine = new CareerRecommendationEngine(currentUser);
        SkillGapAnalyzer           gap    = new SkillGapAnalyzer(currentUser, engine);
        RoadmapGenerator           roadmap = new RoadmapGenerator(currentUser, gap);
        ProjectRecommendation      projects = new ProjectRecommendation(currentUser);
        CertificationRecommendation certs  = new CertificationRecommendation(currentUser);
        SkillAssessment            assess  = new SkillAssessment(currentUser, SCANNER);
        ProgressTracker            tracker = new ProgressTracker(currentUser, gap, SCANNER);
        PlacementReadinessAnalyzer placement = new PlacementReadinessAnalyzer(currentUser, gap);
        ProfileManager             profile  = new ProfileManager(currentUser, authManager.getAllUsers(), SCANNER);

        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n════════════════════════════════════════");
            System.out.println("  Welcome, " + currentUser.getName() + " | Goal: "
                + (currentUser.getCareerGoal().isEmpty() ? "(not set)" : currentUser.getCareerGoal()));
            System.out.println("════════════════════════════════════════");
            System.out.println("  1.  View / Edit Profile");
            System.out.println("  2.  Skill Assessment");
            System.out.println("  3.  Career Recommendations");
            System.out.println("  4.  Skill Gap Analysis");
            System.out.println("  5.  Learning Roadmap");
            System.out.println("  6.  Project Recommendations");
            System.out.println("  7.  Certification Recommendations");
            System.out.println("  8.  Progress Tracker");
            System.out.println("  9.  Placement Readiness Analyzer");
            System.out.println("  0.  Logout");
            System.out.print("  Choice: ");

            switch (SCANNER.nextLine().trim()) {
                case "1" -> { profile.displayProfile(); profile.editProfile(); }
                case "2" -> assess.startAssessment();
                case "3" -> engine.displayRecommendations();
                case "4" -> gap.displayGapAnalysis();
                case "5" -> roadmap.generateRoadmap();
                case "6" -> projects.displayRecommendations();
                case "7" -> certs.displayRecommendations();
                case "8" -> tracker.showMenu();
                case "9" -> placement.analyze();
                case "0" -> { authManager.logout(); loggedIn = false; }
                default  -> System.out.println("  Invalid choice.");
            }
        }
        currentUser = null;
    }

    // ── Banner ────────────────────────────────────────────────────────────────

    private static void printBanner() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                                                          ║");
        System.out.println("║   ██████╗ █████╗ ██████╗ ███████╗███████╗██████╗        ║");
        System.out.println("║  ██╔════╝██╔══██╗██╔══██╗██╔════╝██╔════╝██╔══██╗       ║");
        System.out.println("║  ██║     ███████║██████╔╝█████╗  █████╗  ██████╔╝       ║");
        System.out.println("║  ██║     ██╔══██║██╔══██╗██╔══╝  ██╔══╝  ██╔══██╗       ║");
        System.out.println("║  ╚██████╗██║  ██║██║  ██║███████╗███████╗██║  ██║       ║");
        System.out.println("║   ╚═════╝╚═╝  ╚═╝╚═╝  ╚═╝╚══════╝╚══════╝╚═╝  ╚═╝       ║");
        System.out.println("║                                                          ║");
        System.out.println("║         N A V I G A T O R                                ║");
        System.out.println("║   AI-Powered Career Guidance for Students                ║");
        System.out.println("║                                                          ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.println("  Version 1.0  |  Java SE 17+");
        System.out.println();
    }
}
