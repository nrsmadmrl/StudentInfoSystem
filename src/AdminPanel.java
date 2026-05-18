import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DataStore dataStore;
    private final User      currentUser;

    // Users tab
    private JTextField     newUsernameField;
    private JPasswordField newPasswordField;
    private JTextField     newFullNameField;
    private JComboBox<String> roleCombo;
    private JButton        addUserButton;
    private JButton        updateUserButton;
    private JTable         usersTable;
    private DefaultTableModel usersTableModel;

    // Students tab
    private JTextField    studentIdField;
    private JTextField    studentNameField;
    private JTextField    departmentField;
    private JComboBox<Integer> yearCombo;
    private JTextField    studentUsernameField;
    private JPasswordField studentPasswordField;
    private JButton       addStudentButton;
    private JButton       updateStudentButton;
    private JTable        studentsTable;
    private DefaultTableModel studentsTableModel;

    // Courses tab
    private JTextField    courseCodeField;
    private JTextField    courseNameField;
    private JTextField    creditField;
    private JTextField    quotaField;
    private JComboBox<String> instructorCombo;
    private JButton       addCourseButton;
    private JButton       updateCourseButton;
    private JTable        coursesTable;
    private DefaultTableModel coursesTableModel;

    // Reports tab
    private JComboBox<String> reportTypeCombo;
    private DefaultTableModel reportTableModel;
    private JTable            reportTable;

    // Tracks which row is selected for editing
    private String editingUsername    = null;
    private String editingStudentUser = null;
    private String editingCourseCode  = null;

    public AdminPanel(DataStore dataStore, User currentUser) {
        this.dataStore   = dataStore;
        this.currentUser = currentUser;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Users",    buildUsersTab());
        tabs.addTab("Students", buildStudentsTab());
        tabs.addTab("Courses",  buildCoursesTab());
        tabs.addTab("Reports",  buildReportsTab());
        add(tabs, BorderLayout.CENTER);
    }

   
    // TAB 1 — Users
   
    private JPanel buildUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("User Details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill   = GridBagConstraints.HORIZONTAL;

        newUsernameField = new JTextField(15);
        newPasswordField = new JPasswordField(15);
        newFullNameField = new JTextField(15);
        roleCombo        = new JComboBox<>(new String[]{"ADMIN", "INSTRUCTOR"});
        addUserButton    = new JButton("Add User");
        updateUserButton = new JButton("Update Selected");
        updateUserButton.setEnabled(false);
        JButton clearBtn = new JButton("Clear");

        addRow(form, g, 0, "Username:",  newUsernameField);
        addRow(form, g, 1, "Password:",  newPasswordField);
        addRow(form, g, 2, "Full Name:", newFullNameField);
        addRow(form, g, 3, "Role:",      roleCombo);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnRow.add(addUserButton);
        btnRow.add(updateUserButton);
        btnRow.add(clearBtn);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2;
        form.add(btnRow, g);

        usersTableModel = new DefaultTableModel(
                new String[]{"Username", "Full Name", "Role"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        usersTable = new JTable(usersTableModel);
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        usersTable.setRowHeight(24);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(usersTable), BorderLayout.CENTER);

        // Select row → fill form
        usersTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = usersTable.getSelectedRow();
            if (row < 0) return;
            editingUsername = (String) usersTableModel.getValueAt(row, 0);
            User u = dataStore.findUserByUsername(editingUsername);
            if (u == null) return;
            newUsernameField.setText(u.getUsername());
            newPasswordField.setText(u.getPassword());
            newFullNameField.setText(u.getFullName());
            roleCombo.setSelectedItem(u.getRole());
            updateUserButton.setEnabled(true);
            addUserButton.setEnabled(false);
        });

        addUserButton.addActionListener(e -> handleAddUser());
        updateUserButton.addActionListener(e -> handleUpdateUser());
        clearBtn.addActionListener(e -> clearUserForm());

        refreshUsersTable();
        return panel;
    }

    private void handleAddUser() {
        String username = newUsernameField.getText().trim();
        String password = new String(newPasswordField.getPassword()).trim();
        String fullName = newFullNameField.getText().trim();
        String role     = (String) roleCombo.getSelectedItem();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (dataStore.findUserByUsername(username) != null) {
            JOptionPane.showMessageDialog(this, "Username already exists.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        dataStore.addUser(new User(username, password, role, fullName, ""));
        refreshUsersTable();
        refreshInstructorCombo();
        clearUserForm();
        JOptionPane.showMessageDialog(this, "User added successfully.");
    }

    private void handleUpdateUser() {
        if (editingUsername == null) return;
        String newUsername = newUsernameField.getText().trim();
        String password    = new String(newPasswordField.getPassword()).trim();
        String fullName    = newFullNameField.getText().trim();
        String role        = (String) roleCombo.getSelectedItem();

        if (newUsername.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User u = dataStore.findUserByUsername(editingUsername);
        if (u == null) return;
        u.setUsername(newUsername);
        u.setPassword(password);
        u.setFullName(fullName);
        u.setRole(role);
        dataStore.saveUsers();
        refreshUsersTable();
        refreshInstructorCombo();
        clearUserForm();
        JOptionPane.showMessageDialog(this, "User updated successfully.");
    }

    private void clearUserForm() {
        newUsernameField.setText("");
        newPasswordField.setText("");
        newFullNameField.setText("");
        roleCombo.setSelectedIndex(0);
        editingUsername = null;
        updateUserButton.setEnabled(false);
        addUserButton.setEnabled(true);
        usersTable.clearSelection();
    }

    private void refreshUsersTable() {
        usersTableModel.setRowCount(0);
        for (User u : dataStore.getAllUsers())
            usersTableModel.addRow(new Object[]{
                    u.getUsername(), u.getFullName(), u.getRole()
            });
    }

    // TAB 2 — Students
    private JPanel buildStudentsTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Student Details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill   = GridBagConstraints.HORIZONTAL;

        studentIdField       = new JTextField(15);
        studentNameField     = new JTextField(15);
        departmentField      = new JTextField(15);
        yearCombo            = new JComboBox<>(new Integer[]{1, 2, 3, 4});
        studentUsernameField = new JTextField(15);
        studentPasswordField = new JPasswordField(15);
        addStudentButton     = new JButton("Add Student");
        updateStudentButton  = new JButton("Update Selected");
        updateStudentButton.setEnabled(false);
        JButton clearBtn = new JButton("Clear");

        addRow(form, g, 0, "Student ID:",  studentIdField);
        addRow(form, g, 1, "Full Name:",   studentNameField);
        addRow(form, g, 2, "Department:",  departmentField);
        addRow(form, g, 3, "Year:",        yearCombo);
        addRow(form, g, 4, "Username:",    studentUsernameField);
        addRow(form, g, 5, "Password:",    studentPasswordField);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnRow.add(addStudentButton);
        btnRow.add(updateStudentButton);
        btnRow.add(clearBtn);
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2;
        form.add(btnRow, g);

        studentsTableModel = new DefaultTableModel(
                new String[]{"Student ID", "Full Name", "Department", "Year", "Username"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        studentsTable = new JTable(studentsTableModel);
        studentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentsTable.setRowHeight(24);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(studentsTable), BorderLayout.CENTER);

        // Select row → fill form
        studentsTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = studentsTable.getSelectedRow();
            if (row < 0) return;
            editingStudentUser = (String) studentsTableModel.getValueAt(row, 4);
            StudentProfile s = dataStore.findStudentByUsername(editingStudentUser);
            User u = dataStore.findUserByUsername(editingStudentUser);
            if (s == null) return;
            studentIdField.setText(s.getStudentId());
            studentNameField.setText(s.getFullName());
            departmentField.setText(s.getDepartment());
            yearCombo.setSelectedItem(s.getYear());
            studentUsernameField.setText(s.getUsername());
            if (u != null) studentPasswordField.setText(u.getPassword());
            updateStudentButton.setEnabled(true);
            addStudentButton.setEnabled(false);
        });

        addStudentButton.addActionListener(e -> handleAddStudent());
        updateStudentButton.addActionListener(e -> handleUpdateStudent());
        clearBtn.addActionListener(e -> clearStudentForm());

        refreshStudentsTable();
        return panel;
    }

    private void handleAddStudent() {
        String id       = studentIdField.getText().trim();
        String name     = studentNameField.getText().trim();
        String dept     = departmentField.getText().trim();
        int    year     = (Integer) yearCombo.getSelectedItem();
        String username = studentUsernameField.getText().trim();
        String password = new String(studentPasswordField.getPassword()).trim();

        if (id.isEmpty() || name.isEmpty() || dept.isEmpty()
                || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (dataStore.findUserByUsername(username) != null) {
            JOptionPane.showMessageDialog(this, "Username already exists.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        dataStore.addUser(new User(username, password, "STUDENT", name, id));
        dataStore.addStudent(new StudentProfile(id, name, dept, year, username));
        refreshStudentsTable();
        clearStudentForm();
        JOptionPane.showMessageDialog(this, "Student added successfully.");
    }

    private void handleUpdateStudent() {
        if (editingStudentUser == null) return;
        String name     = studentNameField.getText().trim();
        String dept     = departmentField.getText().trim();
        int    year     = (Integer) yearCombo.getSelectedItem();
        String password = new String(studentPasswordField.getPassword()).trim();

        if (name.isEmpty() || dept.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        StudentProfile s = dataStore.findStudentByUsername(editingStudentUser);
        if (s != null) {
            s.setFullName(name);
            s.setDepartment(dept);
            s.setYear(year);
            dataStore.saveStudents();
        }
        User u = dataStore.findUserByUsername(editingStudentUser);
        if (u != null) {
            u.setFullName(name);
            u.setPassword(password);
            dataStore.saveUsers();
        }
        refreshStudentsTable();
        clearStudentForm();
        JOptionPane.showMessageDialog(this, "Student updated successfully.");
    }

    private void clearStudentForm() {
        studentIdField.setText("");
        studentNameField.setText("");
        departmentField.setText("");
        yearCombo.setSelectedIndex(0);
        studentUsernameField.setText("");
        studentPasswordField.setText("");
        editingStudentUser = null;
        updateStudentButton.setEnabled(false);
        addStudentButton.setEnabled(true);
        studentsTable.clearSelection();
    }

    private void refreshStudentsTable() {
        studentsTableModel.setRowCount(0);
        for (StudentProfile s : dataStore.getAllStudents())
            studentsTableModel.addRow(new Object[]{
                    s.getStudentId(), s.getFullName(),
                    s.getDepartment(), s.getYear(), s.getUsername()
            });
    }

    // TAB 3 — Courses
    private JPanel buildCoursesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Course Details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill   = GridBagConstraints.HORIZONTAL;

        courseCodeField    = new JTextField(15);
        courseNameField    = new JTextField(15);
        creditField        = new JTextField(15);
        quotaField         = new JTextField(15);
        instructorCombo    = new JComboBox<>();
        addCourseButton    = new JButton("Add Course");
        updateCourseButton = new JButton("Update Selected");
        updateCourseButton.setEnabled(false);
        JButton clearBtn = new JButton("Clear");

        addRow(form, g, 0, "Course Code:", courseCodeField);
        addRow(form, g, 1, "Course Name:", courseNameField);
        addRow(form, g, 2, "Credits:",     creditField);
        addRow(form, g, 3, "Quota:",       quotaField);
        addRow(form, g, 4, "Instructor:",  instructorCombo);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnRow.add(addCourseButton);
        btnRow.add(updateCourseButton);
        btnRow.add(clearBtn);
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2;
        form.add(btnRow, g);

        coursesTableModel = new DefaultTableModel(
                new String[]{"Code", "Course Name", "Credits", "Quota", "Instructor"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        coursesTable = new JTable(coursesTableModel);
        coursesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        coursesTable.setRowHeight(24);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(coursesTable), BorderLayout.CENTER);

        // Select row → fill form
        coursesTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = coursesTable.getSelectedRow();
            if (row < 0) return;
            editingCourseCode = (String) coursesTableModel.getValueAt(row, 0);
            Course c = dataStore.findCourseByCode(editingCourseCode);
            if (c == null) return;
            courseCodeField.setText(c.getCourseCode());
            courseNameField.setText(c.getCourseName());
            creditField.setText(String.valueOf(c.getCredit()));
            quotaField.setText(String.valueOf(c.getQuota()));
            instructorCombo.setSelectedItem(c.getInstructorUsername());
            updateCourseButton.setEnabled(true);
            addCourseButton.setEnabled(false);
            courseCodeField.setEditable(false);
        });

        addCourseButton.addActionListener(e -> handleAddCourse());
        updateCourseButton.addActionListener(e -> handleUpdateCourse());
        clearBtn.addActionListener(e -> clearCourseForm());

        refreshInstructorCombo();
        refreshCoursesTable();
        return panel;
    }

    private void handleAddCourse() {
        String code       = courseCodeField.getText().trim();
        String name       = courseNameField.getText().trim();
        String creditStr  = creditField.getText().trim();
        String quotaStr   = quotaField.getText().trim();
        String instructor = (String) instructorCombo.getSelectedItem();

        if (code.isEmpty() || name.isEmpty() || creditStr.isEmpty() || quotaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (instructor == null || instructor.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add an instructor first.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int credit, quota;
        try {
            credit = Integer.parseInt(creditStr);
            quota  = Integer.parseInt(quotaStr);
            if (credit <= 0 || quota <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Credits and Quota must be positive integers.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (dataStore.findCourseByCode(code) != null) {
            JOptionPane.showMessageDialog(this, "Course code already exists.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        dataStore.addCourse(new Course(code, name, credit, quota, instructor));
        refreshCoursesTable();
        clearCourseForm();
        JOptionPane.showMessageDialog(this, "Course added successfully.");
    }

    private void handleUpdateCourse() {
        if (editingCourseCode == null) return;
        String name       = courseNameField.getText().trim();
        String creditStr  = creditField.getText().trim();
        String quotaStr   = quotaField.getText().trim();
        String instructor = (String) instructorCombo.getSelectedItem();

        if (name.isEmpty() || creditStr.isEmpty() || quotaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (instructor == null || instructor.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select an instructor.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int credit, quota;
        try {
            credit = Integer.parseInt(creditStr);
            quota  = Integer.parseInt(quotaStr);
            if (credit <= 0 || quota <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Credits and Quota must be positive integers.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Course c = dataStore.findCourseByCode(editingCourseCode);
        if (c == null) return;
        c.setCourseName(name);
        c.setCredit(credit);
        c.setQuota(quota);
        c.setInstructorUsername(instructor);
        dataStore.saveCourses();
        refreshCoursesTable();
        clearCourseForm();
        JOptionPane.showMessageDialog(this, "Course updated successfully.");
    }

    private void clearCourseForm() {
        courseCodeField.setText("");
        courseCodeField.setEditable(true);
        courseNameField.setText("");
        creditField.setText("");
        quotaField.setText("");
        editingCourseCode = null;
        updateCourseButton.setEnabled(false);
        addCourseButton.setEnabled(true);
        coursesTable.clearSelection();
    }

    private void refreshCoursesTable() {
        coursesTableModel.setRowCount(0);
        for (Course c : dataStore.getAllCourses())
            coursesTableModel.addRow(new Object[]{
                    c.getCourseCode(), c.getCourseName(),
                    c.getCredit(), c.getQuota(), c.getInstructorUsername()
            });
    }

    private void refreshInstructorCombo() {
        if (instructorCombo == null) return;
        instructorCombo.removeAllItems();
        for (User u : dataStore.getAllUsers())
            if ("INSTRUCTOR".equals(u.getRole()))
                instructorCombo.addItem(u.getUsername());
    }

    // TAB 4 — Reports (with delete actions)
    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        reportTypeCombo = new JComboBox<>(new String[]{
                "All Users", "All Students", "All Courses",
                "All Enrollments", "All Grades"
        });
        JButton showBtn = new JButton("Show");
        top.add(new JLabel("Report:"));
        top.add(reportTypeCombo);
        top.add(showBtn);

        reportTableModel = new DefaultTableModel() {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        reportTable = new JTable(reportTableModel);
        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reportTable.setRowHeight(24);

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBackground(new Color(200, 50, 50));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setOpaque(true);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.add(deleteBtn);

        panel.add(top,                          BorderLayout.NORTH);
        panel.add(new JScrollPane(reportTable), BorderLayout.CENTER);
        panel.add(bottomBar,                    BorderLayout.SOUTH);

        showBtn.addActionListener(e -> handleRefreshReport());
        deleteBtn.addActionListener(e -> handleDeleteSelected());
        return panel;
    }

    private void handleRefreshReport() {
        reportTableModel.setRowCount(0);
        reportTableModel.setColumnCount(0);

        switch ((String) reportTypeCombo.getSelectedItem()) {
            case "All Users":
                reportTableModel.setColumnIdentifiers(
                        new String[]{"Username", "Full Name", "Role"});
                for (User u : dataStore.getAllUsers())
                    reportTableModel.addRow(new Object[]{
                            u.getUsername(), u.getFullName(), u.getRole()
                    });
                break;

            case "All Students":
                reportTableModel.setColumnIdentifiers(
                        new String[]{"Student ID", "Full Name", "Department", "Year", "Username"});
                for (StudentProfile s : dataStore.getAllStudents())
                    reportTableModel.addRow(new Object[]{
                            s.getStudentId(), s.getFullName(),
                            s.getDepartment(), s.getYear(), s.getUsername()
                    });
                break;

            case "All Courses":
                reportTableModel.setColumnIdentifiers(
                        new String[]{"Code", "Course Name", "Credits", "Quota", "Enrolled", "Instructor"});
                for (Course c : dataStore.getAllCourses())
                    reportTableModel.addRow(new Object[]{
                            c.getCourseCode(), c.getCourseName(), c.getCredit(),
                            c.getQuota(), dataStore.getEnrollmentCount(c.getCourseCode()),
                            c.getInstructorUsername()
                    });
                break;

            case "All Enrollments":
                reportTableModel.setColumnIdentifiers(
                        new String[]{"Student Username", "Student Name", "Course Code", "Course Name"});
                for (Enrollment e : dataStore.getAllEnrollments()) {
                    StudentProfile s = dataStore.findStudentByUsername(e.getStudentUsername());
                    Course c         = dataStore.findCourseByCode(e.getCourseCode());
                    reportTableModel.addRow(new Object[]{
                            e.getStudentUsername(),
                            s != null ? s.getFullName() : "Unknown",
                            e.getCourseCode(),
                            c != null ? c.getCourseName() : "Unknown"
                    });
                }
                break;

            case "All Grades":
                reportTableModel.setColumnIdentifiers(
                        new String[]{"Student Username", "Course Code", "Midterm", "Final", "Average", "Grade"});
                for (GradeRecord g : dataStore.getAllGrades())
                    reportTableModel.addRow(new Object[]{
                            g.getStudentUsername(), g.getCourseCode(),
                            g.getMidterm(), g.getFinalExam(),
                            String.format("%.1f", g.getAverage()),
                            g.getLetterGrade()
                    });
                break;
        }
    }

    private void handleDeleteSelected() {
        int row = reportTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a row to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selected = (String) reportTypeCombo.getSelectedItem();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this record?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        switch (selected) {
            case "All Users":
                String username = (String) reportTableModel.getValueAt(row, 0);
                if (username.equals(currentUser.getUsername())) {
                    JOptionPane.showMessageDialog(this,
                            "You cannot delete your own account.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                dataStore.getAllUsers().removeIf(u -> u.getUsername().equals(username));
                dataStore.saveUsers();
                break;

            case "All Students":
                String studentUser = (String) reportTableModel.getValueAt(row, 4);
                dataStore.getAllStudents().removeIf(s -> s.getUsername().equals(studentUser));
                dataStore.getAllUsers().removeIf(u -> u.getUsername().equals(studentUser));
                dataStore.saveStudents();
                dataStore.saveUsers();
                break;

            case "All Courses":
                String courseCode = (String) reportTableModel.getValueAt(row, 0);
                dataStore.getAllCourses().removeIf(c -> c.getCourseCode().equals(courseCode));
                dataStore.saveCourses();
                break;

            case "All Enrollments":
                String eStudent = (String) reportTableModel.getValueAt(row, 0);
                String eCourse  = (String) reportTableModel.getValueAt(row, 2);
                dataStore.removeEnrollment(eStudent, eCourse);
                break;

            case "All Grades":
                String gStudent = (String) reportTableModel.getValueAt(row, 0);
                String gCourse  = (String) reportTableModel.getValueAt(row, 1);
                dataStore.getAllGrades().removeIf(g ->
                        g.getStudentUsername().equals(gStudent)
                        && g.getCourseCode().equals(gCourse));
                dataStore.saveGrades();
                break;
        }

        handleRefreshReport();
        JOptionPane.showMessageDialog(this, "Record deleted successfully.");
    }

    // =========================================================================
    // Shared helper
    // =========================================================================
    private void addRow(JPanel form, GridBagConstraints g, int row,
                        String label, JComponent field) {
        g.gridx = 0; g.gridy = row; g.gridwidth = 1;
        form.add(new JLabel(label), g);
        g.gridx = 1;
        form.add(field, g);
    }
}