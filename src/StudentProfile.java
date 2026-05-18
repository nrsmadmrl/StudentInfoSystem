public class StudentProfile {

    private String studentId;
    private String fullName;
    private String department;
    private int    year;
    private String username;

    public StudentProfile(String studentId, String fullName,
                          String department, int year, String username) {
        this.studentId  = studentId;
        this.fullName   = fullName;
        this.department = department;
        this.year       = year;
        this.username   = username;
    }

    public String toFileString() {
        return studentId + "|" + fullName + "|" + department + "|" + year + "|" + username;
    }

    public static StudentProfile fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 5) return null;
        return new StudentProfile(parts[0], parts[1], parts[2],
                                  Integer.parseInt(parts[3]), parts[4]);
    }

    public String getStudentId()              { return studentId; }
    public void   setStudentId(String v)      { this.studentId = v; }
    public String getFullName()               { return fullName; }
    public void   setFullName(String v)       { this.fullName = v; }
    public String getDepartment()             { return department; }
    public void   setDepartment(String v)     { this.department = v; }
    public int    getYear()                   { return year; }
    public void   setYear(int v)              { this.year = v; }
    public String getUsername()               { return username; }
    public void   setUsername(String v)       { this.username = v; }

    @Override
    public String toString() {
        return studentId + " - " + fullName + " (" + department + ", Year " + year + ")";
    }
}