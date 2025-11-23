package view;

import controller.AuthController;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginPanel extends JPanel {

    private JTextField usernameField;
    private JPasswordField passwordField;

    private AuthController authController;
    private ClubConnectApp parentApp;

    public LoginPanel(ClubConnectApp parentApp) {
        this.parentApp = parentApp;
        this.authController = new AuthController();
        initializeUI();
    }

    private void initializeUI() {

        setLayout(new CardLayout());

        JPanel loginPanel = createLoginPanel();
        JPanel registrationPanel = createRegistrationPanel();

        add(loginPanel, "Login");
        add(registrationPanel, "Register");
    }

    // --------------------------------------------------------------------
    // LOGIN PANEL
    // --------------------------------------------------------------------
    private JPanel createLoginPanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Login"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);

        JButton loginButton = new JButton("Login");
        JButton switchToSignup = new JButton("Register");

        loginButton.addActionListener(this::performLogin);

        int y = 0;

        gbc.gridx = 0; gbc.gridy = y;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; panel.add(usernameField, gbc);

        y++; gbc.gridx = 0; gbc.gridy = y;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(passwordField, gbc);

        y++; gbc.gridx = 1; gbc.gridy = y;
        panel.add(loginButton, gbc);

        y++; gbc.gridx = 1; gbc.gridy = y;
        panel.add(switchToSignup, gbc);

        switchToSignup.addActionListener(e -> {
            CardLayout cl = (CardLayout) getLayout();
            cl.show(this, "Register");
        });

        return panel;
    }

    // --------------------------------------------------------------------
    // REGISTRATION PANEL
    // --------------------------------------------------------------------
    private JPanel createRegistrationPanel() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel formsPanel = new JPanel(new CardLayout());

        formsPanel.add(createStudentRegistrationForm(), "Student");
        formsPanel.add(createClubAdminRegistrationForm(), "Admin");

        JComboBox<String> choose = new JComboBox<>(
                new String[]{"Register as Student", "Register as Club Admin"}
        );

        choose.addActionListener(e -> {
            CardLayout cl = (CardLayout) formsPanel.getLayout();

            if (choose.getSelectedIndex() == 0)
                cl.show(formsPanel, "Student");
            else
                cl.show(formsPanel, "Admin");
        });

        JButton back = new JButton("Back to Login");
        back.addActionListener(e -> {
            CardLayout cl = (CardLayout) getLayout();
            cl.show(this, "Login");
        });

        mainPanel.add(choose, BorderLayout.NORTH);
        mainPanel.add(formsPanel, BorderLayout.CENTER);
        mainPanel.add(back, BorderLayout.SOUTH);

        return mainPanel;
    }

    // --------------------------------------------------------------------
    // STUDENT REGISTRATION
    // --------------------------------------------------------------------
    private JPanel createStudentRegistrationForm() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Student Registration"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField username = new JTextField(20);
        JTextField name = new JTextField(20);
        JTextField email = new JTextField(20);
        JTextField studentId = new JTextField(20);
        JTextField dept = new JTextField(20);
        JPasswordField password = new JPasswordField(20);

        JButton register = new JButton("Register");

        int y = 0;

        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; panel.add(username, gbc);

        y++; gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; panel.add(name, gbc);

        y++; gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; panel.add(email, gbc);

        y++; gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1; panel.add(studentId, gbc);

        y++; gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1; panel.add(dept, gbc);

        y++; gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(password, gbc);

        y++; gbc.gridx = 1; gbc.gridy = y; panel.add(register, gbc);

        register.addActionListener(e -> {

            boolean ok = authController.registerStudent(
                    username.getText().trim(),
                    new String(password.getPassword()),
                    name.getText().trim(),
                    email.getText().trim(),
                    studentId.getText().trim(),
                    dept.getText().trim()
            );

            JOptionPane.showMessageDialog(this,
                    ok ? "Student Registered!" : "Error: Username or Student ID already exists!");
        });

        return panel;
    }

    // --------------------------------------------------------------------
    // CLUB ADMIN REGISTRATION
    // --------------------------------------------------------------------
    private JPanel createClubAdminRegistrationForm() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Club Admin Registration"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField username = new JTextField(20);
        JTextField name = new JTextField(20);
        JTextField email = new JTextField(20);
        JTextField clubName = new JTextField(20);
        JTextField clubDesc = new JTextField(20);
        JPasswordField password = new JPasswordField(20);

        JButton register = new JButton("Submit for Approval");

        int y = 0;

        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; panel.add(username, gbc);

        y++; gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; panel.add(name, gbc);

        y++; gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; panel.add(email, gbc);

        y++; gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Club Name:"), gbc);
        gbc.gridx = 1; panel.add(clubName, gbc);

        y++; gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Club Description:"), gbc);
        gbc.gridx = 1; panel.add(clubDesc, gbc);

        y++; gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(password, gbc);

        y++; gbc.gridx = 1; gbc.gridy = y; panel.add(register, gbc);

        register.addActionListener(e -> {

            boolean ok = authController.registerClubAdmin(
                    username.getText().trim(),
                    new String(password.getPassword()),
                    name.getText().trim(),
                    email.getText().trim(),
                    clubName.getText().trim(),
                    clubDesc.getText().trim()
            );

            JOptionPane.showMessageDialog(this,
                    ok ? "Club request submitted! Await system admin approval."
                            : "Error: Username already exists!");
        });

        return panel;
    }

    // --------------------------------------------------------------------
    // LOGIN ACTION
    // --------------------------------------------------------------------
    private void performLogin(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        User user = authController.login(username, password);

        if (user != null) {
            parentApp.onLoginSuccess(user, user.getRole());
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid username or password",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
