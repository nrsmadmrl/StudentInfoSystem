import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	
    private final DataStore      dataStore;
    private final User           currentUser;
    private final StudentProfile studentProfile;

    // Available Courses tab
    private DefaultTableModel availableTableModel;
    private JTable            availableTable;
    private JButton           enrollButton;
    private JButton           selectAllButton;
    private JButton           clearAllButton;

    // My Courses tab
    private DefaultTableModel myCoursesTableModel;

    // Transcript tab
    private DefaultTableModel transcriptTableModel;
    private JLabel            gpaLabel;

    public StudentPanel(DataStore dataStore, User currentUser) {
        this.dataStore      = dataStore;
        this.currentUser    = currentUser;
        this.studentProfile = dataStore.findStudentByUsername(currentUser.getUsername());
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel infoBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoBar.setBackground(new Color(230, 240, 255));
        infoBar.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        if (studentProfile != null) {
            infoBar.add(new JLabel("Student ID: " + studentProfile.getStudentId()
                    + "   |   Department: " + studentProfile.getDepartment()
                    + "   |   Year: " + studentProfile.getYear()));
        }

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Available Courses", buildAvailableCoursesTab());
        tabs.addTab("My Courses",        buildMyCoursesTab());
        tabs.addTab("Transcript",        buildTranscriptTab());

        add(infoBar, BorderLayout.NORTH);
        add(tabs,    BorderLayout.CENTER);
    }

    // Available Courses (with checkboxes)
    private JPanel buildAvailableCoursesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table model with Boolean column for checkboxes
        availableTableModel = new DefaultTableModel(
                new String[]{"", "Code", "Course Name", "Credits", "Quota", "Enrolled", "Instructor"}, 0) {
            @Override
            public Class<?> getColumnClass(int col) {
                return col == 0 ? Boolean.class : String.class;
            }
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0; // only checkbox column is editable
            }
        };

        availableTable = new JTable(availableTableModel);
        availableTable.setRowHeight(26);

        // Make checkbox column narrow
        availableTable.getColumnModel().getColumn(0).setMaxWidth(40);
        availableTable.getColumnModel().getColumn(0).setMinWidth(40);

        // Center-align the checkbox column header
        availableTable.getColumnModel().getColumn(0)
                .setHeaderRenderer(new DefaultTableCellRenderer() {
                    { setHorizontalAlignment(SwingConstants.CENTER); }
                    public void setValue(Object v) { setText("✓"); }
                });

        // Bottom bar with buttons
        enrollButton    = new JButton("Enroll in Checked Courses");
        selectAllButton = new JButton("Select All");
        clearAllButton  = new JButton("Clear All");

        enrollButton.setBackground(new Color(70, 130, 180));
        enrollButton.setForeground(Color.WHITE);
        enrollButton.setOpaque(true);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomBar.add(selectAllButton);
        bottomBar.add(clearAllButton);
        bottomBar.add(Box.createHorizontalStrut(20));
        bottomBar.add(enrollButton);

        panel.add(new JScrollPane(availableTable), BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);

        // Events
        enrollButton.addActionListener(e -> handleEnroll());
        selectAllButton.addActionListener(e -> setAllChecked(true));
        clearAllButton.addActionListener(e -> setAllChecked(false));

        refreshAvailableTable();
        return panel;
    }

    private void refreshAvailableTable() {
        availableTableModel.setRowCount(0);
        for (Course c : dataStore.getAllCourses()) {
            String  username  = currentUser.getUsername();
            int     enrolled  = dataStore.getEnrollmentCount(c.getCourseCode());
            boolean isFull    = enrolled >= c.getQuota();
            boolean alreadyIn = dataStore.isEnrolled(username, c.getCourseCode());

            if (!isFull && !alreadyIn) {
                availableTableModel.addRow(new Object[]{
                        Boolean.FALSE,
                        c.getCourseCode(),
                        c.getCourseName(),
                        c.getCredit(),
                        c.getQuota(),
                        enrolled + " / " + c.getQuota(),
                        c.getInstructorUsername()
                });
            }
        }
    }

    private void setAllChecked(boolean checked) {
        for (int i = 0; i < availableTableModel.getRowCount(); i++)
            availableTableModel.setValueAt(checked, i, 0);
    }

    private void handleEnroll() {
        // Collect all checked rows
        List<String> checkedCodes = new java.util.ArrayList<>();
        for (int i = 0; i < availableTableModel.getRowCount(); i++) {
            Boolean checked = (Boolean) availableTableModel.getValueAt(i, 0);
            if (Boolean.TRUE.equals(checked))
                checkedCodes.add((String) availableTableModel.getValueAt(i, 1));
        }

        if (checkedCodes.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please check at least one course.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Confirm
        int confirm = JOptionPane.showConfirmDialog(this,
                "Enroll in " + checkedCodes.size() + " checked course(s)?",
                "Confirm Enrollment", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String username    = currentUser.getUsername();
        int    successCount = 0;
        StringBuilder skipped = new StringBuilder();

        for (String courseCode : checkedCodes) {
            if (dataStore.isEnrolled(username, courseCode)) {
                skipped.append("\n- ").append(courseCode).append(" (already enrolled)");
                continue;
            }
            Course course = dataStore.findCourseByCode(courseCode);
            if (course != null && dataStore.getEnrollmentCount(courseCode) >= course.getQuota()) {
                skipped.append("\n- ").append(courseCode).append(" (course full)");
                continue;
            }
            dataStore.addEnrollment(new Enrollment(username, courseCode));
            successCount++;
        }

        refreshAvailableTable();
        refreshMyCoursesTable();

        String msg = "Successfully enrolled in " + successCount + " course(s).";
        if (skipped.length() > 0) msg += "\n\nSkipped:" + skipped;
        JOptionPane.showMessageDialog(this, msg);
    }

    // My Courses
    private JPanel buildMyCoursesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        myCoursesTableModel = new DefaultTableModel(
                new String[]{"Code", "Course Name", "Credits", "Instructor"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(myCoursesTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        JLabel info = new JLabel("Courses you are currently enrolled in:");
        info.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        panel.add(info,                   BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        refreshMyCoursesTable();
        return panel;
    }

    private void refreshMyCoursesTable() {
        myCoursesTableModel.setRowCount(0);
        for (Course c : dataStore.getEnrolledCourses(currentUser.getUsername()))
            myCoursesTableModel.addRow(new Object[]{
                    c.getCourseCode(), c.getCourseName(),
                    c.getCredit(), c.getInstructorUsername()
            });
    }

    // Transcript
    private JPanel buildTranscriptTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        transcriptTableModel = new DefaultTableModel(
                new String[]{"Code", "Course Name", "Credits", "Midterm", "Final", "Average", "Grade"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(transcriptTableModel);
        table.setRowHeight(24);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        gpaLabel = new JLabel("Cumulative GPA: -");
        gpaLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JButton refreshBtn = new JButton("Refresh");
        bottomBar.add(refreshBtn);
        bottomBar.add(gpaLabel);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomBar,              BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> refreshTranscriptTable());
        refreshTranscriptTable();
        return panel;
    }

    private void refreshTranscriptTable() {
        transcriptTableModel.setRowCount(0);
        for (GradeRecord gr : dataStore.getGradesByStudent(currentUser.getUsername())) {
            Course c        = dataStore.findCourseByCode(gr.getCourseCode());
            String name     = c != null ? c.getCourseName() : "Unknown";
            int    credits  = c != null ? c.getCredit() : 0;
            transcriptTableModel.addRow(new Object[]{
                    gr.getCourseCode(), name, credits,
                    gr.getMidterm(), gr.getFinalExam(),
                    String.format("%.1f", gr.getAverage()),
                    gr.getLetterGrade()
            });
        }

        double gpa = dataStore.calculateGPA(currentUser.getUsername());
        gpaLabel.setText(String.format("Cumulative GPA: %.2f / 4.00", gpa));
        if      (gpa >= 3.0) gpaLabel.setForeground(new Color(0, 130, 0));
        else if (gpa >= 2.0) gpaLabel.setForeground(new Color(180, 100, 0));
        else                 gpaLabel.setForeground(Color.RED);
    }
}