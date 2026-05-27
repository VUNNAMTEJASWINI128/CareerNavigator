package careernavigator.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a registered user in the Career Navigator system.
 */
public class User {

    private String userId;
    private String name;
    private String email;
    private String password;
    private String department;
    private String academicYear;
    private List<String> skills;
    private List<String> interests;
    private String careerGoal;
    private List<String> certifications;
    private int placementScore;

    public User(String userId, String name, String email, String password,
                String department, String academicYear) {
        this.userId    = userId;
        this.name      = name;
        this.email     = email;
        this.password  = password;
        this.department = department;
        this.academicYear = academicYear;
        this.skills    = new ArrayList<>();
        this.interests = new ArrayList<>();
        this.certifications = new ArrayList<>();
        this.careerGoal = "";
        this.placementScore = 0;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getUserId()      { return userId; }
    public String getName()        { return name; }
    public String getEmail()       { return email; }
    public String getPassword()    { return password; }
    public String getDepartment()  { return department; }
    public String getAcademicYear(){ return academicYear; }
    public List<String> getSkills(){ return skills; }
    public List<String> getInterests(){ return interests; }
    public String getCareerGoal()  { return careerGoal; }
    public List<String> getCertifications(){ return certifications; }
    public int getPlacementScore() { return placementScore; }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setName(String name)               { this.name = name; }
    public void setDepartment(String department)   { this.department = department; }
    public void setAcademicYear(String year)       { this.academicYear = year; }
    public void setCareerGoal(String goal)         { this.careerGoal = goal; }
    public void setPlacementScore(int score)       { this.placementScore = score; }

    public void addSkill(String skill) {
        if (!skills.contains(skill)) skills.add(skill);
    }

    public void addInterest(String interest) {
        if (!interests.contains(interest)) interests.add(interest);
    }

    public void addCertification(String cert) {
        if (!certifications.contains(cert)) certifications.add(cert);
    }

    public void removeSkill(String skill)    { skills.remove(skill); }
    public void removeInterest(String i)     { interests.remove(i); }

    /** Serialise to a single pipe-delimited line for file storage. */
    public String toFileString() {
        return userId + "|" + name + "|" + email + "|" + password + "|"
             + department + "|" + academicYear + "|"
             + String.join(",", skills) + "|"
             + String.join(",", interests) + "|"
             + careerGoal + "|"
             + String.join(",", certifications) + "|"
             + placementScore;
    }

    /** Deserialise from a pipe-delimited line. */
    public static User fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 11) return null;

        User u = new User(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
        if (!parts[6].isEmpty())
            for (String s : parts[6].split(",")) u.addSkill(s);
        if (!parts[7].isEmpty())
            for (String i : parts[7].split(",")) u.addInterest(i);
        u.setCareerGoal(parts[8]);
        if (!parts[9].isEmpty())
            for (String c : parts[9].split(",")) u.addCertification(c);
        u.setPlacementScore(Integer.parseInt(parts[10]));
        return u;
    }

    @Override
    public String toString() {
        return "User{id='" + userId + "', name='" + name + "', email='" + email
             + "', dept='" + department + "', year='" + academicYear + "'}";
    }
}
