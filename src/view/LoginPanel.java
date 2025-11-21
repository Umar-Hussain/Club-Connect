package view;

import controller.AuthController;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginPanel extends JPanel {
    private JTextField loginEmailField;
    private JPasswordField loginPasswordField;
    private JComboBox<String> roleSelector;
    private AuthController authController;
    private ClubConnectApp parentApp;

    public LoginPanel(ClubConnectApp parentApp) {
        this.parentApp = parentApp;
        this.authController = new AuthController();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new CardLayout());

        // Login Panel
        JPanel loginPanel = createLoginPanel();

        // Registration Panel
        JPanel registrationPanel = createRegistrationPanel();

        add(loginPanel, "Login");
        add(registrationPanel, "Register");
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Login"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        loginEmailField = new JTextField(20);
        loginPasswordField = new JPasswordField(20);
        roleSelector = new JComboBox<>(new String[]{"Student", "Club Admin", "System Admin"});
        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(79, 70, 229));
        loginButton.setForeground(Color.WHITE);
        JButton switchToSignup = new JButton("Register Instead");

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Login As:"), gbc);
        gbc.gridx = 1; panel.add(roleSelector, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Email/ID:"), gbc);
        gbc.gridx = 1; panel.add(loginEmailField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(loginPasswordField, gbc);

        y++;
        gbc.gridx = 1; gbc.gridy = y; gbc.anchor = GridBagConstraints.EAST;
        panel.add(loginButton, gbc);

        y++;
        gbc.gridx = 1; gbc.gridy = y;
        panel.add(switchToSignup, gbc);

        loginButton.addActionListener(this::performLogin);
        switchToSignup.addActionListener(e -> {
            CardLayout cl = (CardLayout) getLayout();
            cl.show(this, "Register");
        });

        return panel;
    }

    private JPanel createRegistrationPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel formsPanel = new JPanel(new CardLayout());

        // Student Registration
        JPanel studentRegPanel = createStudentRegistrationForm();

        // Club Admin Registration
        JPanel clubAdminRegPanel = createClubAdminRegistrationForm();

        formsPanel.add(studentRegPanel, "Student");
        formsPanel.add(clubAdminRegPanel, "ClubAdmin");

        JComboBox<String> regTypeSelector = new JComboBox<>(
                new String[]{"Register as Student", "Register as Club Admin"});

        JButton switchToLogin = new JButton("Back to Login");

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(regTypeSelector);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(switchToLogin);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(formsPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        regTypeSelector.addActionListener(e -> {
            String selected = (String) regTypeSelector.getSelectedItem();
            CardLayout cl = (CardLayout) formsPanel.getLayout();
            if (selected.contains("Student")) {
                cl.show(formsPanel, "Student");
            } else {
                cl.show(formsPanel, "ClubAdmin");
            }
        });

        switchToLogin.addActionListener(e -> {
            CardLayout cl = (CardLayout) getLayout();
            cl.show(this, "Login");
        });

        return mainPanel;
    }

    private JPanel createStudentRegistrationForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Student Registration"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(20);
        JTextField idField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JTextField deptField = new JTextField(20);
        JButton registerButton = new JButton("Register");
        registerButton.setBackground(new Color(16, 185, 129));
        registerButton.setForeground(Color.WHITE);

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; panel.add(nameField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1; panel.add(idField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; panel.add(emailField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(passwordField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1; panel.add(deptField, gbc);

        y++;
        gbc.gridx = 1; gbc.gridy = y; gbc.anchor = GridBagConstraints.EAST;
        panel.add(registerButton, gbc);

        registerButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String id = idField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String dept = deptField.getText().trim();

            if (name.isEmpty() || id.isEmpty() || email.isEmpty() ||
                    password.isEmpty() || dept.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill all fields",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (authController.registerStudent(name, id, email, password, dept)) {
                JOptionPane.showMessageDialog(this,
                        "Registered successfully! You can now login.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                nameField.setText("");
                idField.setText("");
                emailField.setText("");
                passwordField.setText("");
                deptField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Email already exists",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createClubAdminRegistrationForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Club Admin Registration"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField adminNameField = new JTextField(20);
        JTextField adminEmailField = new JTextField(20);
        JPasswordField adminPasswordField = new JPasswordField(20);
        JTextField clubNameField = new JTextField(20);
        JTextField clubDescField = new JTextField(20);
        JButton registerButton = new JButton("Submit for Approval");
        registerButton.setBackground(new Color(16, 185, 129));
        registerButton.setForeground(Color.WHITE);

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Admin Name:"), gbc);
        gbc.gridx = 1; panel.add(adminNameField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; panel.add(adminEmailField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(adminPasswordField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Club Name:"), gbc);
        gbc.gridx = 1; panel.add(clubNameField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Club Description:"), gbc);
        gbc.gridx = 1; panel.add(clubDescField, gbc);

        y++;
        gbc.gridx = 1; gbc.gridy = y; gbc.anchor = GridBagConstraints.EAST;
        panel.add(registerButton, gbc);

        registerButton.addActionListener(e -> {
            String name = adminNameField.getText().trim();
            String email = adminEmailField.getText().trim();
            String password = new String(adminPasswordField.getPassword());
            String clubName = clubNameField.getText().trim();
            String clubDesc = clubDescField.getText().trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() ||
                    clubName.isEmpty() || clubDesc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill all fields",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (authController.registerClubAdmin(name, email, password, clubName, clubDesc)) {
                JOptionPane.showMessageDialog(this,
                        "Registration submitted! Your club request is pending admin approval.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                adminNameField.setText("");
                adminEmailField.setText("");
                adminPasswordField.setText("");
                clubNameField.setText("");
                clubDescField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Email already exists",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private void performLogin(ActionEvent e) {
        String email = loginEmailField.getText().trim();
        String password = new String(loginPasswordField.getPassword());
        String role = (String) roleSelector.getSelectedItem();

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all fields",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = authController.login(email, password, role);

        if (user != null) {
            parentApp.onLoginSuccess(user, role);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}