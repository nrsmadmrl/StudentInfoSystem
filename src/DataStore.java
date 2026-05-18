import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class DataStore {

    // File paths
    private static final String DATA_DIR;

    static {
        DATA_DIR = System.getProperty("user.dir") + File.separator + "data" + File.separator;
        new File(DATA_DIR).mkdirs();
        System.out.println("Saving data to: " + DATA_DIR);
    }

    private static final String FILE_USERS       = DATA_DIR + "users.txt";
    private static final String FILE_STUDENTS    = DATA_DIR + "students.txt";
    private static final String FILE_COURSES     = DATA_DIR + "courses.txt";
    private static final String FILE_ENROLLMENTS = DATA_DIR + "enrollments.txt";
    private static final String FILE_GRADES      = DATA_DIR + "grades.txt";

    // In-memory lists
    private List<User>           users       = new ArrayList<>();
    private List<StudentProfile> students    = new ArrayList<>();
    private List<Course>         courses     = new ArrayList<>();
    private List<Enrollment>     enrollments = new ArrayList<>();
    private List<GradeRecord>    grades      = new ArrayList<>();

    // Initialization
    public void loadAll() {
        loadUsers();
        loadStudents();
        loadCourses();
        loadEnrollments();
        loadGrades();

        if (users.isEmpty()) {
            users.add(new User("admin", "admin123", "ADMIN", "System Admin", ""));
            saveUsers();
        }

        System.out.println("=== LOADED FROM FILES ===");
        System.out.println("Users:       " + users.size());
        System.out.println("Students:    " + students.size());
        System.out.println("Courses:     " + courses.size());
        System.out.println("Enrollments: " + enrollments.size());
        System.out.println("Grades:      " + grades.size());

        File f = new File(FILE_USERS);
        System.out.println("users.txt exists: " + f.exists());
        System.out.println("users.txt size:   " + f.length() + " bytes");
    }

    // Load methods
    private void loadUsers() {
        for (String line : readLines(FILE_USERS)) {
            User u = User.fromFileString(line);
            if (u != null) users.add(u);
        }
    }

    private void loadStudents() {
        for (String line : readLines(FILE_STUDENTS)) {
            StudentProfile s = StudentProfile.fromFileString(line);
            if (s != null) students.add(s);
        }
    }

    private void loadCourses() {
        for (String line : readLines(FILE_COURSES)) {
            Course c = Course.fromFileString(line);
            if (c != null) courses.add(c);
        }
    }

    private void loadEnrollments() {
        for (String line : readLines(FILE_ENROLLMENTS)) {
            Enrollment e = Enrollment.fromFileString(line);
            if (e != null) enrollments.add(e);
        }
    }

    private void loadGrades() {
        for (String line : readLines(FILE_GRADES)) {
            GradeRecord g = GradeRecord.fromFileString(line);
            if (g != null) grades.add(g);
        }
    }

    // Save methods
    public void saveUsers() {
        List<String> lines = new ArrayList<>();
        for (User u : users) lines.add(u.toFileString());
        writeLines(FILE_USERS, lines);
    }

    public void saveStudents() {
        List<String> lines = new ArrayList<>();
        for (StudentProfile s : students) lines.add(s.toFileString());
        writeLines(FILE_STUDENTS, lines);
    }

    public void saveCourses() {
        List<String> lines = new ArrayList<>();
        for (Course c : courses) lines.add(c.toFileString());
        writeLines(FILE_COURSES, lines);
    }

    public void saveEnrollments() {
        List<String> lines = new ArrayList<>();
        for (Enrollment e : enrollments) lines.add(e.toFileString());
        writeLines(FILE_ENROLLMENTS, lines);
    }

    public void saveGrades() {
        List<String> lines = new ArrayList<>();
        for (GradeRecord g : grades) lines.add(g.toFileString());
        writeLines(FILE_GRADES, lines);
    }

    // User queries
    public User authenticate(String username, String password) {
        for (User u : users)
            if (u.getUsername().equals(username) && u.getPassword().equals(password))
                return u;
        return null;
    }

    public User findUserByUsername(String username) {
        for (User u : users)
            if (u.getUsername().equals(username)) return u;
        return null;
    }

    public List<User> getAllUsers() { return users; }

    public void addUser(User user) {
        users.add(user);
        saveUsers();
    }

    // Student queries
    public List<StudentProfile> getAllStudents() { return students; }

    public StudentProfile findStudentByUsername(String username) {
        for (StudentProfile s : students)
            if (s.getUsername().equals(username)) return s;
        return null;
    }

    public void addStudent(StudentProfile student) {
        students.add(student);
        saveStudents();
    }

    // Course queries
    public List<Course> getAllCourses() { return courses; }

    public Course findCourseByCode(String code) {
        for (Course c : courses)
            if (c.getCourseCode().equals(code)) return c;
        return null;
    }

    public List<Course> getCoursesByInstructor(String instructorUsername) {
        List<Course> result = new ArrayList<>();
        for (Course c : courses)
            if (c.getInstructorUsername().equals(instructorUsername))
                result.add(c);
        return result;
    }

    public void addCourse(Course course) {
        courses.add(course);
        saveCourses();
    }

    // Enrollment queries
    public List<Enrollment> getAllEnrollments() { return enrollments; }

    public List<Course> getEnrolledCourses(String studentUsername) {
        List<Course> result = new ArrayList<>();
        for (Enrollment e : enrollments)
            if (e.getStudentUsername().equals(studentUsername)) {
                Course c = findCourseByCode(e.getCourseCode());
                if (c != null) result.add(c);
            }
        return result;
    }

    public List<StudentProfile> getStudentsInCourse(String courseCode) {
        List<StudentProfile> result = new ArrayList<>();
        for (Enrollment e : enrollments)
            if (e.getCourseCode().equals(courseCode)) {
                StudentProfile s = findStudentByUsername(e.getStudentUsername());
                if (s != null) result.add(s);
            }
        return result;
    }

    public boolean isEnrolled(String studentUsername, String courseCode) {
        for (Enrollment e : enrollments)
            if (e.getStudentUsername().equals(studentUsername) && e.getCourseCode().equals(courseCode))
                return true;
        return false;
    }

    public int getEnrollmentCount(String courseCode) {
        int count = 0;
        for (Enrollment e : enrollments)
            if (e.getCourseCode().equals(courseCode)) count++;
        return count;
    }

    public void addEnrollment(Enrollment enrollment) {
        enrollments.add(enrollment);
        saveEnrollments();
    }
    
    public void removeEnrollment(String studentUsername, String courseCode) {
        enrollments.removeIf(e ->e.getStudentUsername().equals(studentUsername) && e.getCourseCode().equals(courseCode));
        saveEnrollments();
    }

    // Grade queries
    public List<GradeRecord> getAllGrades() { return grades; }

    public GradeRecord findGrade(String studentUsername, String courseCode) {
        for (GradeRecord g : grades)
            if (g.getStudentUsername().equals(studentUsername) && g.getCourseCode().equals(courseCode))
                return g;
        return null;
    }

    public List<GradeRecord> getGradesByStudent(String studentUsername) {
        List<GradeRecord> result = new ArrayList<>();
        for (GradeRecord g : grades)
            if (g.getStudentUsername().equals(studentUsername))
                result.add(g);
        return result;
    }

    public List<GradeRecord> getGradesByCourse(String courseCode) {
        List<GradeRecord> result = new ArrayList<>();
        for (GradeRecord g : grades)
            if (g.getCourseCode().equals(courseCode))
                result.add(g);
        return result;
    }

    public void saveOrUpdateGrade(GradeRecord record) {
        for (int i = 0; i < grades.size(); i++) {
            GradeRecord g = grades.get(i);
            if (g.getStudentUsername().equals(record.getStudentUsername())
                    && g.getCourseCode().equals(record.getCourseCode())) {
                grades.set(i, record);
                saveGrades();
                return;
            }
        }
        grades.add(record);
        saveGrades();
    }

    // GPA calculation
    public double calculateGPA(String studentUsername) {
        List<GradeRecord> studentGrades = getGradesByStudent(studentUsername);
        if (studentGrades.isEmpty()) return 0.0;

        double totalPoints  = 0.0;
        int    totalCredits = 0;

        for (GradeRecord g : studentGrades) {
            Course c = findCourseByCode(g.getCourseCode());
            if (c != null) {
                totalPoints  += g.getGradePoint() * c.getCredit();
                totalCredits += c.getCredit();
            }
        }
        return totalCredits == 0 ? 0.0 : totalPoints / totalCredits;
    }

    // File I/O helpers
    private List<String> readLines(String filePath) {
        List<String> lines = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return lines;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#"))
                    lines.add(line);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "READ ERROR: " + e.getMessage() + "\nFile: " + filePath,
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
        return lines;
    }

    private void writeLines(String filePath, List<String> lines) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
            System.out.println("Saved " + lines.size() + " lines → " + filePath);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "SAVE ERROR: " + e.getMessage() + "\nFile: " + filePath,
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}