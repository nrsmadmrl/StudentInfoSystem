public class Course {

    private String courseCode;
    private String courseName;
    private int    credit;
    private int    quota;
    private String instructorUsername;

    public Course(String courseCode, String courseName,
                  int credit, int quota, String instructorUsername) {
        this.courseCode         = courseCode;
        this.courseName         = courseName;
        this.credit             = credit;
        this.quota              = quota;
        this.instructorUsername = instructorUsername;
    }

    public String toFileString() {
        return courseCode + "|" + courseName + "|" + credit + "|" + quota + "|" + instructorUsername;
    }

    public static Course fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 5) return null;
        return new Course(parts[0], parts[1],Integer.parseInt(parts[2]),Integer.parseInt(parts[3]),parts[4]);
    }

    public String getCourseCode()                 { return courseCode; }
    public void   setCourseCode(String v)         { this.courseCode = v; }
    public String getCourseName()                 { return courseName; }
    public void   setCourseName(String v)         { this.courseName = v; }
    public int    getCredit()                     { return credit; }
    public void   setCredit(int v)                { this.credit = v; }
    public int    getQuota()                      { return quota; }
    public void   setQuota(int v)                 { this.quota = v; }
    public String getInstructorUsername()         { return instructorUsername; }
    public void   setInstructorUsername(String v) { this.instructorUsername = v; }

    @Override
    public String toString() {
        return courseCode + " - " + courseName + " (" + credit + " credits)";
    }
}