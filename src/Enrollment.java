public class Enrollment {

    private String studentUsername;
    private String courseCode;

    public Enrollment(String studentUsername, String courseCode) {
        this.studentUsername = studentUsername;
        this.courseCode      = courseCode;
    }

    public String toFileString() {
        return studentUsername + "|" + courseCode;
    }

    public static Enrollment fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 2) return null;
        return new Enrollment(parts[0], parts[1]);
    }

    public String getStudentUsername()           { return studentUsername; }
    public void   setStudentUsername(String v)   { this.studentUsername = v; }
    public String getCourseCode()                { return courseCode; }
    public void   setCourseCode(String v)        { this.courseCode = v; }

    @Override
    public String toString() { return studentUsername + " → " + courseCode; }
}