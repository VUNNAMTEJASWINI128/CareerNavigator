# Career Navigator – Complete Implementation Guide

## Project Overview

Career Navigator is a fully-featured, Java-based CLI application that acts as a
virtual career mentor for students and fresh graduates. It analyses a user's
skills, interests, and assessment performance to deliver personalised career
recommendations, skill gap analyses, learning roadmaps, project ideas,
certification guidance, progress tracking, and a placement readiness score.

---

## Project Structure

```
CareerNavigator/
├── build.sh                         ← One-click build + run script
├── data/                            ← Auto-created; stores user data as text files
│   ├── users.txt
│   ├── progress_<uid>.txt
│   └── scores_<uid>.txt
└── src/
    └── careernavigator/
        ├── CareerNavigatorApp.java          ← Main entry point
        ├── model/
        │   ├── User.java                    ← User entity + file serialisation
        │   ├── AssessmentResult.java        ← Holds MCQ scores
        │   └── ProfileManager.java          ← View/edit profile
        ├── auth/
        │   └── AuthenticationManager.java   ← Register / Login
        ├── assessment/
        │   └── SkillAssessment.java         ← 6-category MCQ quiz (30 questions)
        ├── recommendation/
        │   ├── CareerRecommendationEngine.java ← Skill+interest-based career suggestions
        │   ├── SkillGapAnalyzer.java           ← Missing skills for a target role
        │   ├── ProjectRecommendation.java      ← Role-specific project ideas
        │   └── CertificationRecommendation.java← Industry certifications per role
        ├── roadmap/
        │   └── RoadmapGenerator.java        ← Phased learning roadmap (8 careers)
        ├── tracker/
        │   ├── ProgressTracker.java         ← Track completed items
        │   └── PlacementReadinessAnalyzer.java ← Score out of 100
        └── util/
            └── FileManager.java             ← All file I/O (text-file persistence)
```

---

## How to Build & Run

### Prerequisites
- Java Development Kit (JDK) 17 or higher
- Download from https://adoptium.net or https://www.oracle.com/java/

### Steps

```bash
# 1. Extract the project
unzip CareerNavigator.zip
cd CareerNavigator

# 2. Make build script executable (Linux/Mac)
chmod +x build.sh
./build.sh

# --- OR compile manually ---
mkdir -p out data
javac -d out --release 17 src/careernavigator/**/*.java src/careernavigator/*.java
cd out
java careernavigator.CareerNavigatorApp
```

### Windows (Command Prompt)
```cmd
mkdir out
mkdir data
javac -d out src\careernavigator\model\*.java src\careernavigator\util\*.java ^
  src\careernavigator\auth\*.java src\careernavigator\assessment\*.java ^
  src\careernavigator\recommendation\*.java src\careernavigator\roadmap\*.java ^
  src\careernavigator\tracker\*.java src\careernavigator\*.java
cd out
java careernavigator.CareerNavigatorApp
```

---

## Module Details

### Module 1 – User Registration & Login (`AuthenticationManager`)
- Validates email format with regex
- Enforces minimum 6-character passwords with confirmation
- Stores users in `data/users.txt` (pipe-delimited)
- Auto-generates sequential User IDs (U0001, U0002, …)

### Module 2 – Profile Management (`ProfileManager`)
- Add/remove skills, interests, certifications
- Set career goal from 8 predefined domains or custom input
- Update name, department, academic year
- All changes auto-saved to `data/users.txt`

### Module 3 – Skill Assessment (`SkillAssessment`)
| Category | Questions |
|---|---|
| Java | 5 MCQs |
| SQL | 5 MCQs |
| Data Structures & Algorithms | 5 MCQs |
| Object-Oriented Programming | 5 MCQs |
| Aptitude | 5 MCQs |
| Database Management Systems | 5 MCQs |

Scores (0–100%) are persisted in `data/scores_<uid>.txt`.
Can take individual categories or all at once.

### Module 4 – Career Recommendation Engine (`CareerRecommendationEngine`)
**Scoring algorithm:**
- +1 point per matching skill
- +3 bonus per matching interest domain
- +5 bonus for explicit career goal match
- Top 5 careers ranked and displayed

**Supported careers:**
Java Developer · Full Stack Developer · Data Scientist · AI/ML Engineer ·
Cybersecurity Analyst · Cloud Engineer · Mobile App Developer · DevOps Engineer ·
Backend Developer · Database Administrator

### Module 5 – Skill Gap Analyzer (`SkillGapAnalyzer`)
- Compares user skills against required skills for their career goal
- Shows matched skills (✔) and missing skills (✘) with priority learning order
- Skill coverage percentage displayed

### Module 6 – Roadmap Generator (`RoadmapGenerator`)
8 complete phased roadmaps. Example – Java Developer (8 phases):
1. Core Java Fundamentals
2. OOP
3. Advanced Java (Exceptions, Collections, Multithreading)
4. Database Integration (JDBC, MySQL)
5. Web Fundamentals (Servlets, JSP)
6. Spring Ecosystem (Spring Boot, Hibernate)
7. APIs & Tools (REST, Git, Maven)
8. Interview Preparation

Each topic is marked ✔ (already known) or ← (to learn) based on skill gap.

### Module 7 – Project Recommendations (`ProjectRecommendation`)
4–5 projects per career, each with:
- Title and description
- List of skills practised

### Module 8 – Certification Recommendations (`CertificationRecommendation`)
3–5 industry certifications per career, each with:
- Certification name and provider
- Level (Beginner / Intermediate / Advanced)
- Official URL
- Marks earned certifications from profile as ✔

### Module 9 – Progress Tracker (`ProgressTracker`)
- View all skills, certifications, and learning items
- Mark any item as complete (also adds it as a skill)
- Visual progress bar for skill coverage
- Persisted in `data/progress_<uid>.txt`

### Module 10 – Placement Readiness Analyzer (`PlacementReadinessAnalyzer`)
**Score breakdown (out of 100):**
| Factor | Max Points |
|---|---|
| Skills (×3 per skill) | 30 |
| Skill coverage of career goal | 25 |
| Certifications (×5 each) | 20 |
| Assessment score average | 15 |
| Profile completeness | 10 |

**Grades:**
- A (85–100): Highly Job-Ready
- B (70–84): Good – minor gaps
- C (55–69): Average – improvement needed
- D (40–54): Below Average
- E (0–39): Just starting

---

## Data Storage

All data is stored as plain text files in the `data/` directory.

### users.txt format (pipe-delimited)
```
U0001|Tejaswini|teju@email.com|pass123|Computer Science|3rd Year|Java,SQL|Backend Development|Java Developer|Oracle OCAJP|72
```

Fields: `userId|name|email|password|department|academicYear|skills|interests|careerGoal|certifications|placementScore`

### scores_U0001.txt
```
Java=85
SQL=75
Data Structures & Algorithms=60
```

### progress_U0001.txt
```
Spring Boot
Hibernate
Project: Expense Tracker
```

---

## Sample Interaction

```
╔══════════════════════════════════════════════════════════╗
║              CAREER NAVIGATOR – Main Application         ║
╚══════════════════════════════════════════════════════════╝

  1. Register
  2. Login
  0. Exit
  Choice: 1

  Full Name: Tejaswini
  Email Address: teju@cse.edu
  Password: ******
  Confirm Password: ******
  Department: Computer Science
  Academic Year: 3rd Year
  ✔ Registration successful! Your User ID: U0001

  [After login → Profile → Add Skill: Java, SQL]
  [Add Interest: Java Development]
  [Set Career Goal: Java Developer]

  [Career Recommendations]
  1. Java Developer            (match score: 10)
  2. Backend Developer         (match score: 8)
  3. Full Stack Developer      (match score: 4)

  [Skill Gap Analysis]
  Target Career : Java Developer
  Skill Coverage: 2/9 (22%)
  ✔ Skills You Have: Java, SQL
  ✘ Missing Skills: Spring Boot, Hibernate, REST API, Git, Maven, OOP, JDBC

  [Placement Readiness]
  Score: 34/100 – Grade E: Just starting – follow the roadmap
  • Set a career goal ✔
  • Learn missing skills for Java Developer
  • Earn at least 2 certifications
  • Complete skill assessments
```

---

## Technologies Used

| Component | Technology |
|---|---|
| Language | Java 17 |
| Data Storage | Text files (no external DB required) |
| IDE | Eclipse / IntelliJ IDEA / VS Code |
| Build | Shell script / manual `javac` |

---

## Future Enhancements

1. **MySQL Database** – Replace text files with JDBC + MySQL for scalability
2. **Spring Boot Web API** – Convert to REST API with JSON responses
3. **React Frontend** – Web dashboard for the career navigator
4. **AI Integration** – Use GPT/Gemini API for dynamic roadmap generation
5. **Resume Analyzer** – Upload PDF resume, auto-extract skills
6. **Job Board Integration** – Scrape LinkedIn/Naukri for live job matching
7. **Email Notifications** – Weekly progress reminders via JavaMail
8. **Android App** – Convert to Android using the same business logic
