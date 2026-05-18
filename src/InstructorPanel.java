import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class InstructorPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	
    // -------------------------------------------------------------------------
    // Dependencies
    // -------------------------------------------------------------------------
    private final DataStore dataStore;
    private final User      currentUser;

    // -------------------------------------------------------------------------
    // My Courses tab
    // -------------------------------------------------------------------------
    private DefaultTableModel coursesTableModel;

    // -------------------------------------------------------------------------
    // Grades tab
    // -------------------------------------------------------------------------
    private JComboBox<String> courseSelectCombo;
    private DefaultTableModel gradesTableModel;
    private JTable            gradesTable;
    private JTextField        midtermField;
    private JTextField        finalField;
    private JButton           saveGradeButton;
    private JLabel            selectedStudentLabel;

    // Tracks the currently selected student row
    private String selectedStudentUsername = null;
    private String selectedCourseCode      = null;

    // Constructor
    public InstructorPanel(DataStore dataStore, User currentUser) {
        this.dataStore   = dataStore;
        this.currentUser = currentUser;
        initComponents();
    }

    // UI initialization
    private void initComponents() {
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("My Courses", buildMyCoursesTab());
        tabs.addTab("Grades",     buildGradesTab());
        add(tabs, BorderLayout.CENTER);
    }

    // My Courses
    private JPanel buildMyCoursesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        coursesTableModel = new DefaultTableModel(
                new String[]{"Code", "Course Name", "Credits", "Quota", "Enrolled"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(coursesTableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        JLabel info = new JLabel("Courses assigned to you are listed below.",
                SwingConstants.LEFT);
        info.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        panel.add(info, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        refreshMyCoursesTable();
        return panel;
    }

    private void refreshMyCoursesTable() {
        coursesTableModel.setRowCount(0);
        List<Course> myCourses =
                dataStore.getCoursesByInstructor(currentUser.getUsername());
        for (Course c : myCourses) {
            int enrolled = dataStore.getEnrollmentCount(c.getCourseCode());
            coursesTableModel.addRow(new Object[]{
                    c.getCourseCode(), c.getCourseName(),
                    c.getCredit(), c.getQuota(),
                    enrolled + " / " + c.getQuota()
            });
        }
    }

    // Grades
    private JPanel buildGradesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Top: course selector ---
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        courseSelectCombo = new JComboBox<>();

        // Populate combo with this instructor's courses
        List<Course> myCourses =
                dataStore.getCoursesByInstructor(currentUser.getUsername());
        for (Course c : myCourses) {
            courseSelectCombo.addItem(c.getCourseCode() + " - " + c.getCourseName());
        }

        topBar.add(new JLabel("Select Course:"));
        topBar.add(courseSelectCombo);

        // --- Center: students/grades table ---
        gradesTableModel = new DefaultTableModel(
                new String[]{"Username", "Student Name", "Midterm", "Final", "Average", "Grade"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        gradesTable = new JTable(gradesTableModel);
        gradesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        gradesTable.setRowHeight(24);

        // --- Bottom: grade entry form ---
        JPanel entryPanel = new JPanel(new GridBagLayout());
        entryPanel.setBorder(BorderFactory.createTitledBorder("Enter / Update Grade"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 8, 4, 8);
        g.fill   = GridBagConstraints.HORIZONTAL;

        selectedStudentLabel = new JLabel("No student selected");
        selectedStudentLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        midtermField  = new JTextField(8);
        finalField    = new JTextField(8);
        saveGradeButton = new JButton("Save Grade");
        saveGradeButton.setEnabled(false);

        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        entryPanel.add(selectedStudentLabel, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 1; entryPanel.add(new JLabel("Midterm (0-100):"), g);
        g.gridx = 1;               entryPanel.add(midtermField, g);

        g.gridx = 0; g.gridy = 2; entryPanel.add(new JLabel("Final (0-100):"), g);
        g.gridx = 1;               entryPanel.add(finalField, g);

        g.gridx = 1; g.gridy = 3; entryPanel.add(saveGradeButton, g);

        // --- Assemble ---
        panel.add(topBar,                    BorderLayout.NORTH);
        panel.add(new JScrollPane(gradesTable), BorderLayout.CENTER);
        panel.add(entryPanel,                BorderLayout.SOUTH);

        // --- Events ---
        courseSelectCombo.addActionListener(e -> handleCourseSelected());
        gradesTable.getSelectionModel().addListSelectionListener(
                e -> { if (!e.getValueIsAdjusting()) handleStudentSelected(); });
        saveGradeButton.addActionListener(e -> handleSaveGrade());

        // Load first course by default
        if (courseSelectCombo.getItemCount() > 0) handleCourseSelected();

        return panel;
    }

    // Event handlers

    private void handleCourseSelected() {
        int idx = courseSelectCombo.getSelectedIndex();
        if (idx < 0) return;

        List<Course> myCourses =
                dataStore.getCoursesByInstructor(currentUser.getUsername());
        if (idx >= myCourses.size()) return;

        selectedCourseCode = myCourses.get(idx).getCourseCode();
        selectedStudentUsername = null;
        selectedStudentLabel.setText("No student selected");
        midtermField.setText("");
        finalField.setText("");
        saveGradeButton.setEnabled(false);
        refreshGradesTable(selectedCourseCode);
    }

    private void handleStudentSelected() {
        int row = gradesTable.getSelectedRow();
        if (row < 0) return;

        selectedStudentUsername = (String) gradesTableModel.getValueAt(row, 0);
        String studentName      = (String) gradesTableModel.getValueAt(row, 1);

        selectedStudentLabel.setText("Student: " + studentName
                + "  (" + selectedStudentUsername + ")");

        // Pre-fill existing grades if present
        GradeRecord existing =
                dataStore.findGrade(selectedStudentUsername, selectedCourseCode);
        if (existing != null) {
            midtermField.setText(String.valueOf(existing.getMidterm()));
            finalField.setText(String.valueOf(existing.getFinalExam()));
        } else {
            midtermField.setText("");
            finalField.setText("");
        }

        saveGradeButton.setEnabled(true);
    }

    private void handleSaveGrade() {
        if (selectedStudentUsername == null || selectedCourseCode == null) return;

        double midterm, finalExam;
        try {
            midterm   = Double.parseDouble(midtermField.getText().trim());
            finalExam = Double.parseDouble(finalField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid numbers for Midterm and Final.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (midterm < 0 || midterm > 100 || finalExam < 0 || finalExam > 100) {
            JOptionPane.showMessageDialog(this,
                    "Grades must be between 0 and 100.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        GradeRecord record = new GradeRecord(
                selectedStudentUsername, selectedCourseCode, midterm, finalExam);
        dataStore.saveOrUpdateGrade(record);

        refreshGradesTable(selectedCourseCode);
        midtermField.setText("");
        finalField.setText("");
        saveGradeButton.setEnabled(false);
        selectedStudentLabel.setText("No student selected");
        selectedStudentUsername = null;

        JOptionPane.showMessageDialog(this, "Grade saved successfully.");
    }

    // Table refresh
    private void refreshGradesTable(String courseCode) {
        gradesTableModel.setRowCount(0);
        List<StudentProfile> students = dataStore.getStudentsInCourse(courseCode);

        for (StudentProfile s : students) {
            GradeRecord gr = dataStore.findGrade(s.getUsername(), courseCode);
            if (gr != null) {
                gradesTableModel.addRow(new Object[]{
                        s.getUsername(),
                        s.getFullName(),
                        gr.getMidterm(),
                        gr.getFinalExam(),
                        String.format("%.1f", gr.getAverage()),
                        gr.getLetterGrade()
                });
            } else {
                // Student enrolled but no grade yet
                gradesTableModel.addRow(new Object[]{
                        s.getUsername(),
                        s.getFullName(),
                        "-", "-", "-", "-"
                });
            }
        }
    }
}