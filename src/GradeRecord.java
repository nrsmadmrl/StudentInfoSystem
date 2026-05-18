public class GradeRecord {

    private String studentUsername;
    private String courseCode;
    private double midterm;
    private double finalExam;

    public GradeRecord(String studentUsername, String courseCode,
                       double midterm, double finalExam) {
        this.studentUsername = studentUsername;
        this.courseCode      = courseCode;
        this.midterm         = midterm;
        this.finalExam       = finalExam;
    }

    public double getAverage() {
        return (midterm * 0.4) + (finalExam * 0.6);
    }

    public String getLetterGrade() {
        double avg = getAverage();
        if (avg >= 90) return "AA";
        if (avg >= 85) return "BA";
        if (avg >= 80) return "BB";
        if (avg >= 75) return "CB";
        if (avg >= 70) return "CC";
        if (avg >= 65) return "DC";
        if (avg >= 60) return "DD";
        return "FF";
    }

    public double getGradePoint() {
        switch (getLetterGrade()) {
            case "AA": return 4.0;
            case "BA": return 3.5;
            case "BB": return 3.0;
            case "CB": return 2.5;
            case "CC": return 2.0;
            case "DC": return 1.5;
            case "DD": return 1.0;
            default:   return 0.0;
        }
    }

    public String toFileString() {
        return studentUsername + "|" + courseCode + "|" + midterm + "|" + finalExam;
    }

    public static GradeRecord fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 4) return null;
        return new GradeRecord(parts[0], parts[1],
                               Double.parseDouble(parts[2]),
                               Double.parseDouble(parts[3]));
    }

    public String getStudentUsername()           {return studentUsername;}
    public void   setStudentUsername(String v)   {this.studentUsername = v;}
    public String getCourseCode()                {return courseCode; }
    public void   setCourseCode(String v)        {this.courseCode = v; }
    public double getMidterm()                   {return midterm; }
    public void   setMidterm(double v)           {this.midterm = v;}
    public double getFinalExam()                 {return finalExam; }
    public void   setFinalExam(double v)         {this.finalExam = v; }

    @Override
    public String toString() {
        return courseCode + " | Mid: " + midterm + " | Final: " + finalExam
               + " | Grade: " + getLetterGrade();
    }
}