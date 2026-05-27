package careernavigator.recommendation;

import careernavigator.model.User;

import java.util.*;

/**
 * Recommends real-world projects aligned with the user's career goal.
 */
public class ProjectRecommendation {

    private final User user;

    /** Career → list of projects (title, description, skills practised). */
    private static final Map<String, List<Project>> PROJECT_MAP = new LinkedHashMap<>();

    record Project(String title, String description, List<String> skills) {}

    static {
        PROJECT_MAP.put("Java Developer", List.of(
            new Project("Expense Tracker",
                "CLI or GUI app to record daily income/expenses with monthly reports.",
                List.of("Java","Collections","File I/O","OOP")),
            new Project("Online Examination System",
                "Multi-user MCQ exam platform with timer and result evaluation.",
                List.of("Java","JDBC","MySQL","OOP","Swing/JSP")),
            new Project("Inventory Management System",
                "Track stock levels, purchases, and sales with low-stock alerts.",
                List.of("Java","JDBC","SQL","Collections")),
            new Project("Library Management System",
                "Issue/return books, fine calculation, and member management.",
                List.of("Java","MySQL","JDBC","OOP")),
            new Project("E-Commerce Backend",
                "Product catalog, cart, order processing REST APIs.",
                List.of("Spring Boot","Hibernate","REST API","MySQL","Git"))
        ));

        PROJECT_MAP.put("Full Stack Developer", List.of(
            new Project("Task Management App",
                "Kanban board with drag-and-drop, user auth, and real-time updates.",
                List.of("React","Node.js","MongoDB","JWT","WebSockets")),
            new Project("Blog Platform",
                "Full CRUD blog with Markdown editor, tags, and comments.",
                List.of("React","Express.js","MongoDB","REST API")),
            new Project("E-Commerce Website",
                "Product listing, cart, payment integration, and admin dashboard.",
                List.of("React","Node.js","MySQL","Stripe API","Redux")),
            new Project("Chat Application",
                "Real-time one-to-one and group chat using WebSockets.",
                List.of("React","Node.js","Socket.io","MongoDB"))
        ));

        PROJECT_MAP.put("Data Scientist", List.of(
            new Project("House Price Predictor",
                "ML model using regression to predict property prices from features.",
                List.of("Python","Pandas","Scikit-Learn","Matplotlib")),
            new Project("Sentiment Analysis",
                "Analyse social media comments/reviews as positive/negative/neutral.",
                List.of("Python","NLP","NLTK","Scikit-Learn")),
            new Project("Customer Churn Prediction",
                "Classify customers likely to leave using historical data.",
                List.of("Python","Pandas","ML","Seaborn")),
            new Project("COVID-19 Data Dashboard",
                "Interactive visualisation of pandemic statistics by country.",
                List.of("Python","Pandas","Plotly","Streamlit"))
        ));

        PROJECT_MAP.put("AI / ML Engineer", List.of(
            new Project("Image Classifier",
                "CNN-based model to classify images into multiple categories.",
                List.of("Python","TensorFlow","CNN","NumPy")),
            new Project("Chatbot",
                "Rule-based + ML-powered chatbot for FAQs.",
                List.of("Python","NLP","NLTK","Flask")),
            new Project("Face Recognition System",
                "Detect and recognise faces in real-time from webcam.",
                List.of("Python","OpenCV","Deep Learning")),
            new Project("Stock Price Predictor",
                "LSTM-based model to forecast stock prices.",
                List.of("Python","PyTorch","LSTM","Pandas"))
        ));

        PROJECT_MAP.put("Cybersecurity Analyst", List.of(
            new Project("Network Scanner",
                "Python tool to scan open ports and services on a network.",
                List.of("Python","Nmap","Networking","Sockets")),
            new Project("Password Manager",
                "Encrypted local password vault using AES.",
                List.of("Python","Cryptography","File I/O")),
            new Project("Log Analyser",
                "Parse and visualise server logs to detect anomalies.",
                List.of("Python","Regex","Pandas","Matplotlib")),
            new Project("Web Vulnerability Scanner",
                "Detect common XSS and SQL injection vulnerabilities.",
                List.of("Python","Web Security","Requests","BeautifulSoup"))
        ));

        PROJECT_MAP.put("Cloud Engineer", List.of(
            new Project("Serverless URL Shortener",
                "AWS Lambda + DynamoDB-based URL shortening service.",
                List.of("AWS Lambda","API Gateway","DynamoDB","Python")),
            new Project("Kubernetes Deployment Pipeline",
                "Deploy a microservices app with Helm on a local K8s cluster.",
                List.of("Docker","Kubernetes","Helm","CI/CD")),
            new Project("Terraform AWS Infrastructure",
                "Provision VPC, EC2, RDS, and S3 with Terraform scripts.",
                List.of("Terraform","AWS","IaC")),
            new Project("Monitoring Dashboard",
                "Set up Prometheus + Grafana monitoring for a Node.js app.",
                List.of("Prometheus","Grafana","Docker","Linux"))
        ));

        PROJECT_MAP.put("Mobile App Developer", List.of(
            new Project("Weather App",
                "Fetch real-time weather data via API and display forecasts.",
                List.of("Android","Kotlin","Retrofit","OpenWeatherMap API")),
            new Project("To-Do List App",
                "Task manager with categories, reminders, and local storage.",
                List.of("Android","Room DB","Kotlin","Material UI")),
            new Project("Fitness Tracker",
                "Log workouts, set goals, and visualise progress.",
                List.of("Android","SQLite","Kotlin","Charts Library")),
            new Project("Chat App",
                "Firebase-powered real-time chat application.",
                List.of("Android","Firebase","Kotlin","RecyclerView"))
        ));

        PROJECT_MAP.put("DevOps Engineer", List.of(
            new Project("CI/CD Pipeline",
                "End-to-end pipeline for a Java app: build → test → Docker → deploy.",
                List.of("Jenkins","Docker","Git","Maven")),
            new Project("Infrastructure Automation",
                "Ansible playbooks to provision and configure Linux servers.",
                List.of("Ansible","Linux","YAML","SSH")),
            new Project("Log Aggregation Stack",
                "ELK stack (Elasticsearch, Logstash, Kibana) for app logs.",
                List.of("Docker Compose","Elasticsearch","Kibana","Linux")),
            new Project("Kubernetes Auto-Scaling Demo",
                "Deploy an app and configure HPA based on CPU metrics.",
                List.of("Kubernetes","Prometheus","Docker","YAML"))
        ));

        // Aliases
        PROJECT_MAP.put("Backend Developer",   PROJECT_MAP.get("Java Developer"));
        PROJECT_MAP.put("Database Administrator", List.of(
            new Project("Library DB Design",
                "Design, normalise, and implement a relational schema for a library.",
                List.of("SQL","MySQL","ER Diagram","Normalization")),
            new Project("Query Optimisation Report",
                "Profile slow queries on a large dataset and apply indexes.",
                List.of("SQL","MySQL","EXPLAIN","Indexing"))
        ));
    }

    public ProjectRecommendation(User user) { this.user = user; }

    public void displayRecommendations() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║      PROJECT RECOMMENDATIONS         ║");
        System.out.println("╚══════════════════════════════════════╝");

        String goal = user.getCareerGoal();
        if (goal == null || goal.isEmpty()) {
            System.out.println("  Please set a career goal first.");
            return;
        }

        List<Project> projects = findProjects(goal);
        if (projects == null || projects.isEmpty()) {
            System.out.println("  No project recommendations for: " + goal);
            return;
        }

        System.out.println("  Recommended projects for: " + goal + "\n");
        for (int i = 0; i < projects.size(); i++) {
            Project p = projects.get(i);
            System.out.printf("  %d. %s%n", i + 1, p.title());
            System.out.println("     " + p.description());
            System.out.println("     Skills: " + String.join(", ", p.skills()));
            System.out.println();
        }
        System.out.println("  Tip: Add completed projects as skills in your profile!");
    }

    private List<Project> findProjects(String goal) {
        if (PROJECT_MAP.containsKey(goal)) return PROJECT_MAP.get(goal);
        for (var entry : PROJECT_MAP.entrySet())
            if (entry.getKey().toLowerCase().contains(goal.toLowerCase()))
                return entry.getValue();
        return null;
    }
}
