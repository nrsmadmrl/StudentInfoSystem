import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class UniversityAutomationApp extends JFrame {

	private static final long serialVersionUID = 1L;
	
    // Application-wide data store (shared across all panels)
    private final DataStore dataStore = new DataStore();

    // Login screen components
    private JPanel         loginPanel;
    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JButton        loginButton;
    private JLabel         errorLabel;

    // Main content area (swapped after login)
    private JPanel contentArea;     // holds whichever role panel is active
    private JPanel currentRolePanel; // reference to the active panel

    // Application entry point

    public static void main(String[] args) {
        // Run on the Swing event dispatch thread
        SwingUtilities.invokeLater(() -> {
            UniversityAutomationApp app = new UniversityAutomationApp();
            app.setVisible(true);
        });
    }

    // Constructor

    public UniversityAutomationApp() {
        // Load data before building any UI
        dataStore.loadAll();

        configureWindow();
        buildLoginPanel();
        showLoginScreen();
    }

    // Window configuration

    private void configureWindow() {
        setTitle("University Student Information System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(750, 500));
        setLocationRelativeTo(null); // center on screen
        setLayout(new BorderLayout());
    }

    // Login screen

    private void buildLoginPanel() {
        loginPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel title = new JLabel("University Information System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        loginPanel.add(title, gbc);

        // Username
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        loginPanel.add(new JLabel("Username:"), gbc);
        usernameField = new JTextField(20);
        gbc.gridx = 1;
        loginPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 2;
        loginPanel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        loginPanel.add(passwordField, gbc);

        // Login button
        loginButton = new JButton("Login");
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        loginPanel.add(loginButton, gbc);

        // Error message label (hidden by default)
        errorLabel = new JLabel("", SwingConstants.CENTER);
        errorLabel.setForeground(Color.RED);
        gbc.gridy = 4;
        loginPanel.add(errorLabel, gbc);

        // Wire up login action (button click AND Enter key on password field)
        ActionListener loginAction = e -> handleLogin();
        loginButton.addActionListener(loginAction);
        passwordField.addActionListener(loginAction);
    }

    private void showLoginScreen() {
        getContentPane().removeAll();
        getContentPane().add(loginPanel, BorderLayout.CENTER);
        usernameField.setText("");
        passwordField.setText("");
        errorLabel.setText("");
        revalidate();
        repaint();
        usernameField.requestFocusInWindow();
    }

    // Login logic

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // Basic validation
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both username and password.");
            return;
        }

        User user = dataStore.authenticate(username, password);

        if (user == null) {
            errorLabel.setText("Invalid username or password.");
            passwordField.setText("");
            return;
        }

        // Successful login — show the correct role panel
        showRolePanel(user);
    }

    // Role-based panel switching

    private void showRolePanel(User user) {
        JPanel rolePanel;

        switch (user.getRole()) {
            case "ADMIN":
                rolePanel = new AdminPanel(dataStore, user);
                break;
            case "INSTRUCTOR":
                rolePanel = new InstructorPanel(dataStore, user);
                break;
            case "STUDENT":
                rolePanel = new StudentPanel(dataStore, user);
                break;
            default:
                JOptionPane.showMessageDialog(this, "Unknown role: " + user.getRole(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
        }

        currentRolePanel = rolePanel;

        getContentPane().removeAll();
        getContentPane().add(buildTopBar(user), BorderLayout.NORTH);
        getContentPane().add(rolePanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    // Top navigation bar (shown after login)

    private JPanel buildTopBar(User user) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        bar.setBackground(new Color(50, 100, 160));

        JLabel userInfo = new JLabel(user.getFullName() + "  |  " + user.getRole());
        userInfo.setForeground(Color.WHITE);
        bar.add(userInfo, BorderLayout.WEST);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> handleLogout());
        bar.add(logoutButton, BorderLayout.EAST);

        return bar;
    }

    // Logout

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            currentRolePanel = null;
            showLoginScreen();
        }
    }
}
