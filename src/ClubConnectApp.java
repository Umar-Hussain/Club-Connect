package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ClubConnectApp extends JFrame {

    // ===============================
    // UI Components
    // ===============================
    private JTabbedPane mainTabbedPane;
    private JLabel statusLabel;

    // Login fields
    private JTextField loginEmailField;
    private JPasswordField loginPasswordField;
    private JComboBox<String> roleSelector;

    // Registration fields
    private JTextField regNameField, regIdField, regEmailField, regDeptField;
    private JPasswordField regPasswordField;
    private JTextField clubRegNameField, clubRegDescField;

    // Dashboard components
    private JList<Club> clubListView;
    private JTextArea clubDetailsArea;
    private JTable eventTable;
    private JTextField clubSearchField, eventSearchField;
    private JTextArea profileArea;

    // Admin components
    private JTable clubRequestsTable;
    private JTable memberRequestsTable;

    // ===============================
    // Data Storage
    // ===============================
    private List<Student> students = new ArrayList<>();
    private List<ClubAdmin> clubAdmins = new ArrayList<>();
    private List<SystemAdmin> systemAdmins = new ArrayList<>();
    private List<Club> clubs = new ArrayList<>();
    private List<Club> pendingClubs = new ArrayList<>();
    private List<Event> events = new ArrayList<>();

    private User currentUser = null;
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public ClubConnectApp() {
        setTitle("Club Connect - Event & Club Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLayout(new BorderLayout());

        seedMockData();

        // Status bar
        statusLabel = new JLabel("Please Login or Register.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statusLabel.setBackground(new Color(240, 240, 240));
        statusLabel.setOpaque(true);
        add(statusLabel, BorderLayout.NORTH);

        // Tabs
        mainTabbedPane = new JTabbedPane();
        mainTabbedPane.addTab("Login/Register", createLoginRegisterPanel());
        add(mainTabbedPane, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ===============================
    // Login/Register Panel
    // ===============================
    private JPanel createLoginRegisterPanel() {
        JPanel mainPanel = new JPanel(new CardLayout());

        // ===== Login Panel =====
        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBorder(BorderFactory.createTitledBorder("Login"));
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
        gbc.gridx = 0; gbc.gridy = y; loginPanel.add(new JLabel("Login As:"), gbc);
        gbc.gridx = 1; loginPanel.add(roleSelector, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; loginPanel.add(new JLabel("Email/ID:"), gbc);
        gbc.gridx = 1; loginPanel.add(loginEmailField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; loginPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; loginPanel.add(loginPasswordField, gbc);

        y++;
        gbc.gridx = 1; gbc.gridy = y; gbc.anchor = GridBagConstraints.EAST;
        loginPanel.add(loginButton, gbc);

        y++;
        gbc.gridx = 1; gbc.gridy = y;
        loginPanel.add(switchToSignup, gbc);

        // ===== Registration Panel =====
        JPanel signupPanel = new JPanel(new CardLayout());

        // Student Registration
        JPanel studentRegPanel = createStudentRegistrationPanel();

        // Club Admin Registration
        JPanel clubAdminRegPanel = createClubAdminRegistrationPanel();

        signupPanel.add(studentRegPanel, "Student");
        signupPanel.add(clubAdminRegPanel, "ClubAdmin");

        JPanel regControlPanel = new JPanel(new BorderLayout());
        JComboBox<String> regTypeSelector = new JComboBox<>(new String[]{"Register as Student", "Register as Club Admin"});
        regControlPanel.add(regTypeSelector, BorderLayout.NORTH);
        regControlPanel.add(signupPanel, BorderLayout.CENTER);

        JButton switchToLogin = new JButton("Back to Login");
        JPanel backPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        backPanel.add(switchToLogin);
        regControlPanel.add(backPanel, BorderLayout.SOUTH);

        // CardLayout switching
        mainPanel.add(loginPanel, "Login");
        mainPanel.add(regControlPanel, "Signup");

        CardLayout cl = (CardLayout) mainPanel.getLayout();
        CardLayout signupCL = (CardLayout) signupPanel.getLayout();

        switchToSignup.addActionListener(e -> cl.show(mainPanel, "Signup"));
        switchToLogin.addActionListener(e -> cl.show(mainPanel, "Login"));

        regTypeSelector.addActionListener(e -> {
            String selected = (String) regTypeSelector.getSelectedItem();
            if(selected.contains("Student")) {
                signupCL.show(signupPanel, "Student");
            } else {
                signupCL.show(signupPanel, "ClubAdmin");
            }
        });

        loginButton.addActionListener(this::performLogin);

        return mainPanel;
    }

    private JPanel createStudentRegistrationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Student Registration"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        regNameField = new JTextField(20);
        regIdField = new JTextField(20);
        regEmailField = new JTextField(20);
        regPasswordField = new JPasswordField(20);
        regDeptField = new JTextField(20);
        JButton registerButton = new JButton("Register");
        registerButton.setBackground(new Color(16, 185, 129));
        registerButton.setForeground(Color.WHITE);

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; panel.add(regNameField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1; panel.add(regIdField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; panel.add(regEmailField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(regPasswordField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1; panel.add(regDeptField, gbc);

        y++;
        gbc.gridx = 1; gbc.gridy = y; gbc.anchor = GridBagConstraints.EAST;
        panel.add(registerButton, gbc);

        registerButton.addActionListener(this::performStudentRegistration);

        return panel;
    }

    private JPanel createClubAdminRegistrationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Club Admin Registration"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField adminNameField = new JTextField(20);
        JTextField adminEmailField = new JTextField(20);
        JPasswordField adminPasswordField = new JPasswordField(20);
        clubRegNameField = new JTextField(20);
        clubRegDescField = new JTextField(20);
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
        gbc.gridx = 1; panel.add(clubRegNameField, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Club Description:"), gbc);
        gbc.gridx = 1; panel.add(clubRegDescField, gbc);

        y++;
        gbc.gridx = 1; gbc.gridy = y; gbc.anchor = GridBagConstraints.EAST;
        panel.add(registerButton, gbc);

        registerButton.addActionListener(e -> performClubAdminRegistration(e,
                adminNameField, adminEmailField, adminPasswordField));

        return panel;
    }

    // ===============================
    // Dashboard Creation
    // ===============================
    private void createDashboardForRole() {
        mainTabbedPane.removeAll();
        mainTabbedPane.addTab("Login/Register", createLoginRegisterPanel());

        if (currentUser instanceof Student) {
            mainTabbedPane.addTab("Browse Clubs", createStudentClubsPanel());
            mainTabbedPane.addTab("My Events", createStudentEventsPanel());
            mainTabbedPane.addTab("Profile", createProfilePanel());
        } else if (currentUser instanceof ClubAdmin) {
            mainTabbedPane.addTab("My Club", createClubAdminDashboard());
            mainTabbedPane.addTab("Member Requests", createMemberRequestsPanel());
            mainTabbedPane.addTab("Manage Events", createManageEventsPanel());
        } else if (currentUser instanceof SystemAdmin) {
            mainTabbedPane.addTab("Club Requests", createClubRequestsPanel());
            mainTabbedPane.addTab("All Clubs", createAllClubsPanel());
        }

        mainTabbedPane.setEnabledAt(0, false);
        mainTabbedPane.setSelectedIndex(1);
    }

    // ===============================
    // Student Panels
    // ===============================
    private JPanel createStudentClubsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                createClubsListPanel(), createClubDetailsPanel());
        splitPane.setResizeWeight(0.4);
        panel.add(splitPane, BorderLayout.CENTER);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> performLogout());
        topPanel.add(logoutBtn);
        panel.add(topPanel, BorderLayout.NORTH);

        return panel;
    }

    private JPanel createClubsListPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Available Clubs"));

        clubListView = new JList<>(clubs.toArray(new Club[0]));
        clubListView.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        clubSearchField = new JTextField(15);
        JButton searchBtn = new JButton("Search");
        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(clubSearchField);
        searchPanel.add(searchBtn);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(clubListView), BorderLayout.CENTER);

        searchBtn.addActionListener(e -> searchClubs(clubSearchField.getText().trim()));

        return panel;
    }

    private JPanel createClubDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Club Details"));

        clubDetailsArea = new JTextArea(10, 20);
        clubDetailsArea.setEditable(false);
        clubDetailsArea.setLineWrap(true);
        clubDetailsArea.setWrapStyleWord(true);

        clubListView.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Club c = clubListView.getSelectedValue();
                if (c != null) clubDetailsArea.setText(formatClubDetails(c));
            }
        });

        JButton requestBtn = new JButton("Request Membership");
        requestBtn.addActionListener(e -> requestClubMembership());

        panel.add(new JScrollPane(clubDetailsArea), BorderLayout.CENTER);
        panel.add(requestBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStudentEventsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        eventTable = new JTable(buildEventTableModel());
        eventTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        eventSearchField = new JTextField(15);
        JButton searchBtn = new JButton("Search");
        JButton registerBtn = new JButton("Register for Event");

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Search:"));
        topPanel.add(eventSearchField);
        topPanel.add(searchBtn);
        topPanel.add(registerBtn);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(eventTable), BorderLayout.CENTER);

        searchBtn.addActionListener(e -> searchEvents(eventSearchField.getText().trim()));
        registerBtn.addActionListener(e -> registerForSelectedEvent());

        return panel;
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        profileArea = new JTextArea();
        profileArea.setEditable(false);
        profileArea.setFont(new Font("SansSerif", Font.PLAIN, 14));

        if (currentUser instanceof Student) {
            Student s = (Student) currentUser;
            profileArea.setText(
                    "Name: " + s.getName() + "\n" +
                            "ID: " + s.getStudentId() + "\n" +
                            "Email: " + s.getEmail() + "\n" +
                            "Department: " + s.getDepartment() + "\n\n" +
                            "Clubs Joined: " + s.getJoinedClubs().size()
            );
        }

        panel.add(new JScrollPane(profileArea), BorderLayout.CENTER);

        return panel;
    }

    // ===============================
    // Club Admin Panels
    // ===============================
    private JPanel createClubAdminDashboard() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        ClubAdmin admin = (ClubAdmin) currentUser;
        Club club = admin.getManagedClub();

        JTextArea clubInfo = new JTextArea();
        clubInfo.setEditable(false);
        clubInfo.setText(
                "Club: " + club.getName() + "\n" +
                        "Description: " + club.getDescription() + "\n" +
                        "Members: " + club.getMembers().size() + "\n" +
                        "Pending Requests: " + club.getPendingMembers().size()
        );

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> performLogout());
        topPanel.add(logoutBtn);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(clubInfo), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMemberRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        ClubAdmin admin = (ClubAdmin) currentUser;
        Club club = admin.getManagedClub();

        String[] columns = {"Name", "Student ID", "Email", "Department"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Student s : club.getPendingMembers()) {
            model.addRow(new Object[]{s.getName(), s.getStudentId(), s.getEmail(), s.getDepartment()});
        }

        memberRequestsTable = new JTable(model);

        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");

        approveBtn.setBackground(new Color(16, 185, 129));
        approveBtn.setForeground(Color.WHITE);
        rejectBtn.setBackground(new Color(239, 68, 68));
        rejectBtn.setForeground(Color.WHITE);

        JPanel btnPanel = new JPanel();
        btnPanel.add(approveBtn);
        btnPanel.add(rejectBtn);

        panel.add(new JScrollPane(memberRequestsTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        approveBtn.addActionListener(e -> approveMemberRequest());
        rejectBtn.addActionListener(e -> rejectMemberRequest());

        return panel;
    }

    private JPanel createManageEventsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        ClubAdmin admin = (ClubAdmin) currentUser;
        Club club = admin.getManagedClub();

        JTextArea eventsArea = new JTextArea();
        eventsArea.setEditable(false);

        StringBuilder sb = new StringBuilder("Events hosted by " + club.getName() + ":\n\n");
        for (Event e : events) {
            if (e.getHostClub().equals(club)) {
                sb.append("- ").append(e.getTitle()).append(" (")
                        .append(e.getDateTime().format(dtf)).append(")\n");
                sb.append("  Registered: ").append(e.getRegistered().size())
                        .append("/").append(e.getCapacity()).append("\n\n");
            }
        }
        eventsArea.setText(sb.toString());

        JButton createEventBtn = new JButton("Create New Event");
        createEventBtn.addActionListener(e -> createNewEvent());

        panel.add(new JScrollPane(eventsArea), BorderLayout.CENTER);
        panel.add(createEventBtn, BorderLayout.SOUTH);

        return panel;
    }

    // ===============================
    // System Admin Panels
    // ===============================
    private JPanel createClubRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Club Name", "Admin Name", "Admin Email", "Description"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Club c : pendingClubs) {
            model.addRow(new Object[]{
                    c.getName(),
                    c.getAdmin().getName(),
                    c.getAdmin().getEmail(),
                    c.getDescription()
            });
        }

        clubRequestsTable = new JTable(model);

        JButton approveBtn = new JButton("Approve Club");
        JButton rejectBtn = new JButton("Reject Club");

        approveBtn.setBackground(new Color(16, 185, 129));
        approveBtn.setForeground(Color.WHITE);
        rejectBtn.setBackground(new Color(239, 68, 68));
        rejectBtn.setForeground(Color.WHITE);

        JPanel btnPanel = new JPanel();
        btnPanel.add(approveBtn);
        btnPanel.add(rejectBtn);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> performLogout());
        topPanel.add(logoutBtn);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(clubRequestsTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        approveBtn.addActionListener(e -> approveClubRequest());
        rejectBtn.addActionListener(e -> rejectClubRequest());

        return panel;
    }

    private JPanel createAllClubsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Club Name", "Admin", "Members", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Club c : clubs) {
            model.addRow(new Object[]{
                    c.getName(),
                    c.getAdmin().getName(),
                    c.getMembers().size(),
                    "Active"
            });
        }

        JTable clubsTable = new JTable(model);
        panel.add(new JScrollPane(clubsTable), BorderLayout.CENTER);

        return panel;
    }

    // ===============================
    // Actions
    // ===============================
    private void performLogin(ActionEvent e) {
        String email = loginEmailField.getText().trim();
        String pass = new String(loginPasswordField.getPassword());
        String role = (String) roleSelector.getSelectedItem();

        if (email.isEmpty() || pass.isEmpty()) {
            showMessage("Error", "Fill all fields", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = null;

        switch (role) {
            case "Student":
                user = students.stream()
                        .filter(s -> s.getEmail().equals(email) && s.getPassword().equals(pass))
                        .findFirst().orElse(null);
                break;
            case "Club Admin":
                user = clubAdmins.stream()
                        .filter(a -> a.getEmail().equals(email) && a.getPassword().equals(pass))
                        .findFirst().orElse(null);
                break;
            case "System Admin":
                user = systemAdmins.stream()
                        .filter(a -> a.getEmail().equals(email) && a.getPassword().equals(pass))
                        .findFirst().orElse(null);
                break;
        }

        if (user != null) {
            currentUser = user;
            statusLabel.setText("Welcome, " + currentUser.getName() + " (" + role + ")");
            createDashboardForRole();
        } else {
            showMessage("Login Failed", "Invalid credentials", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performStudentRegistration(ActionEvent e) {
        String name = regNameField.getText().trim();
        String id = regIdField.getText().trim();
        String email = regEmailField.getText().trim();
        String pass = new String(regPasswordField.getPassword());
        String dept = regDeptField.getText().trim();

        if (name.isEmpty() || id.isEmpty() || email.isEmpty() || pass.isEmpty() || dept.isEmpty()) {
            showMessage("Error", "Fill all fields", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (students.stream().anyMatch(st -> st.getEmail().equals(email))) {
            showMessage("Error", "Email already exists", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Student newSt = new Student(name, id, email, dept, pass);
        students.add(newSt);
        showMessage("Success", "Registered successfully! You can now login.", JOptionPane.INFORMATION_MESSAGE);

        regNameField.setText("");
        regIdField.setText("");
        regEmailField.setText("");
        regPasswordField.setText("");
        regDeptField.setText("");
    }

    private void performClubAdminRegistration(ActionEvent e, JTextField nameField,
                                              JTextField emailField, JPasswordField passField) {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String pass = new String(passField.getPassword());
        String clubName = clubRegNameField.getText().trim();
        String clubDesc = clubRegDescField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty() ||
                clubName.isEmpty() || clubDesc.isEmpty()) {
            showMessage("Error", "Fill all fields", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (clubAdmins.stream().anyMatch(a -> a.getEmail().equals(email))) {
            showMessage("Error", "Email already exists", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ClubAdmin admin = new ClubAdmin(name, email, pass);
        Club club = new Club(clubName, clubDesc, admin);
        admin.setManagedClub(club);

        pendingClubs.add(club);
        clubAdmins.add(admin);

        showMessage("Success",
                "Registration submitted! Your club request is pending admin approval.",
                JOptionPane.INFORMATION_MESSAGE);

        nameField.setText("");
        emailField.setText("");
        passField.setText("");
        clubRegNameField.setText("");
        clubRegDescField.setText("");
    }

    private void performLogout() {
        currentUser = null;
        statusLabel.setText("Please Login or Register.");
        mainTabbedPane.removeAll();
        mainTabbedPane.addTab("Login/Register", createLoginRegisterPanel());
        mainTabbedPane.setSelectedIndex(0);
    }

    private void requestClubMembership() {
        if (!(currentUser instanceof Student)) return;

        Club c = clubListView.getSelectedValue();
        if (c == null) {
            showMessage("Select a club", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Student student = (Student) currentUser;
        if (c.getMembers().contains(student)) {
            showMessage("Info", "Already a member", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (c.getPendingMembers().contains(student)) {
            showMessage("Info", "Request already pending", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        c.getPendingMembers().add(student);
        showMessage("Success", "Membership request sent to " + c.getName(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void approveMemberRequest() {
        if (!(currentUser instanceof ClubAdmin)) return;

        int row = memberRequestsTable.getSelectedRow();
        if (row == -1) {
            showMessage("Error", "Select a request", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ClubAdmin admin = (ClubAdmin) currentUser;
        Club club = admin.getManagedClub();
        Student student = club.getPendingMembers().get(row);

        club.getMembers().add(student);
        student.getJoinedClubs().add(club);
        club.getPendingMembers().remove(row);

        showMessage("Success", "Member approved", JOptionPane.INFORMATION_MESSAGE);
        refreshMemberRequestsPanel();
    }

    private void rejectMemberRequest() {
        if (!(currentUser instanceof ClubAdmin)) return;

        int row = memberRequestsTable.getSelectedRow();
        if (row == -1) {
            showMessage("Error", "Select a request", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ClubAdmin admin = (ClubAdmin) currentUser;
        Club club = admin.getManagedClub();
        club.getPendingMembers().remove(row);

        showMessage("Success", "Request rejected", JOptionPane.INFORMATION_MESSAGE);
        refreshMemberRequestsPanel();
    }

    private void approveClubRequest() {
        if (!(currentUser instanceof SystemAdmin)) return;

        int row = clubRequestsTable.getSelectedRow();
        if (row == -1) {
            showMessage("Error", "Select a club request", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Club club = pendingClubs.get(row);
        clubs.add(club);
        pendingClubs.remove(row);

        showMessage("Success", "Club '" + club.getName() + "' approved!",
                JOptionPane.INFORMATION_MESSAGE);
        refreshClubRequestsPanel();
    }

    private void rejectClubRequest() {
        if (!(currentUser instanceof SystemAdmin)) return;

        int row = clubRequestsTable.getSelectedRow();
        if (row == -1) {
            showMessage("Error", "Select a club request", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Club club = pendingClubs.get(row);
        ClubAdmin admin = club.getAdmin();

        pendingClubs.remove(row);
        clubAdmins.remove(admin);

        showMessage("Success", "Club request rejected", JOptionPane.INFORMATION_MESSAGE);
        refreshClubRequestsPanel();
    }

    private void registerForSelectedEvent() {
        if (!(currentUser instanceof Student)) return;

        int row = eventTable.getSelectedRow();
        if (row == -1) {
            showMessage("Select an event", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Event ev = events.get(row);
        Student student = (Student) currentUser;

        if (ev.getRegistered().contains(student)) {
            showMessage("Info", "Already registered", JOptionPane.INFORMATION_MESSAGE);
        } else if (ev.getRegistered().size() < ev.getCapacity()) {
            ev.getRegistered().add(student);
            showMessage("Success", "Registered successfully for " + ev.getTitle(),
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            if (!ev.getWaitlist().contains(student)) {
                ev.getWaitlist().add(student);
                showMessage("Waitlist", "Event full, added to waitlist",
                        JOptionPane.WARNING_MESSAGE);
            } else {
                showMessage("Info", "Already on waitlist", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void createNewEvent() {
        if (!(currentUser instanceof ClubAdmin)) return;

        ClubAdmin admin = (ClubAdmin) currentUser;
        Club club = admin.getManagedClub();

        JTextField titleField = new JTextField(20);
        JTextField venueField = new JTextField(20);
        JTextField capacityField = new JTextField(20);
        JTextField descField = new JTextField(20);
        JTextField daysField = new JTextField(5);
        daysField.setText("1");

        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.add(new JLabel("Event Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Venue:"));
        panel.add(venueField);
        panel.add(new JLabel("Capacity:"));
        panel.add(capacityField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        panel.add(new JLabel("Days from now:"));
        panel.add(daysField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Create New Event", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String title = titleField.getText().trim();
                String venue = venueField.getText().trim();
                int capacity = Integer.parseInt(capacityField.getText().trim());
                String desc = descField.getText().trim();
                int days = Integer.parseInt(daysField.getText().trim());

                if (title.isEmpty() || venue.isEmpty() || desc.isEmpty()) {
                    showMessage("Error", "Fill all fields", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Event event = new Event(title, club, LocalDateTime.now().plusDays(days),
                        venue, capacity, desc);
                events.add(event);

                showMessage("Success", "Event created successfully!",
                        JOptionPane.INFORMATION_MESSAGE);

                // Refresh the manage events panel
                createDashboardForRole();
                mainTabbedPane.setSelectedIndex(3);

            } catch (NumberFormatException ex) {
                showMessage("Error", "Capacity and Days must be numbers",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshMemberRequestsPanel() {
        createDashboardForRole();
        mainTabbedPane.setSelectedIndex(2);
    }

    private void refreshClubRequestsPanel() {
        createDashboardForRole();
        mainTabbedPane.setSelectedIndex(1);
    }

    private void searchClubs(String query) {
        DefaultListModel<Club> model = new DefaultListModel<>();
        for (Club c : clubs) {
            if (c.getName().toLowerCase().contains(query.toLowerCase())) {
                model.addElement(c);
            }
        }
        clubListView.setModel(model);
    }

    private void searchEvents(String query) {
        DefaultTableModel model = buildEventTableModel();
        DefaultTableModel filtered = new DefaultTableModel(
                new String[]{"Title", "Club", "Date", "Venue", "Capacity"}, 0);

        for (int i = 0; i < model.getRowCount(); i++) {
            String title = model.getValueAt(i, 0).toString().toLowerCase();
            String club = model.getValueAt(i, 1).toString().toLowerCase();

            if (title.contains(query.toLowerCase()) || club.contains(query.toLowerCase())) {
                filtered.addRow(new Object[]{
                        model.getValueAt(i, 0),
                        model.getValueAt(i, 1),
                        model.getValueAt(i, 2),
                        model.getValueAt(i, 3),
                        model.getValueAt(i, 4)
                });
            }
        }
        eventTable.setModel(filtered);
    }

    // ===============================
    // Utilities
    // ===============================
    private void showMessage(String title, String msg, int type) {
        JOptionPane.showMessageDialog(this, msg, title, type);
    }

    private String formatClubDetails(Club c) {
        return "Club: " + c.getName() + "\n" +
                "Description: " + c.getDescription() + "\n" +
                "Admin: " + c.getAdmin().getName() + "\n" +
                "Members: " + c.getMembers().size() + "\n" +
                "Status: " + (clubs.contains(c) ? "Active" : "Pending");
    }

    private DefaultTableModel buildEventTableModel() {
        String[] cols = {"Title", "Club", "Date", "Venue", "Capacity"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Event e : events) {
            model.addRow(new Object[]{
                    e.getTitle(),
                    e.getHostClub().getName(),
                    e.getDateTime().format(dtf),
                    e.getVenue(),
                    e.getRegistered().size() + "/" + e.getCapacity()
            });
        }
        return model;
    }

    // ===============================
    // Mock Data
    // ===============================
    private void seedMockData() {
        // System Admin
        SystemAdmin sysAdmin = new SystemAdmin("Admin User", "admin@clubconnect.com", "admin123");
        systemAdmins.add(sysAdmin);

        // Students
        Student s1 = new Student("Umar Hussain", "23I-0701", "umar@example.com", "CS", "pass123");
        Student s2 = new Student("Shahzaib Khan", "23I-0850", "shah@example.com", "SE", "pass123");
        students.add(s1);
        students.add(s2);

        // Club Admins and Clubs
        ClubAdmin ca1 = new ClubAdmin("Ali Ahmed", "ali@example.com", "pass123");
        Club c1 = new Club("Chess Club", "Chess enthusiasts and tournaments", ca1);
        ca1.setManagedClub(c1);
        clubs.add(c1);
        clubAdmins.add(ca1);

        ClubAdmin ca2 = new ClubAdmin("Sara Khan", "sara@example.com", "pass123");
        Club c2 = new Club("Robotics Club", "Build and compete with robots", ca2);
        ca2.setManagedClub(c2);
        clubs.add(c2);
        clubAdmins.add(ca2);

        // Events
        Event e1 = new Event("Chess Blitz Tournament", c1, LocalDateTime.now().plusDays(1),
                "Auditorium", 50, "Fast-paced chess tournament");
        Event e2 = new Event("Arduino Workshop", c2, LocalDateTime.now().plusDays(2),
                "Lab 201", 30, "Hands-on Arduino programming");
        events.add(e1);
        events.add(e2);

        // Add some members
        c1.getMembers().add(s1);
        s1.getJoinedClubs().add(c1);
    }

    // ===============================
    // Model Classes
    // ===============================
    public static abstract class User {
        protected String name, email, password;

        public User(String name, String email, String password) {
            this.name = name;
            this.email = email;
            this.password = password;
        }

        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPassword() { return password; }
    }

    public static class Student extends User {
        private String studentId, department;
        private List<Club> joinedClubs = new ArrayList<>();

        public Student(String name, String id, String email, String dept, String pass) {
            super(name, email, pass);
            this.studentId = id;
            this.department = dept;
        }

        public String getStudentId() { return studentId; }
        public String getDepartment() { return department; }
        public List<Club> getJoinedClubs() { return joinedClubs; }
    }

    public static class ClubAdmin extends User {
        private Club managedClub;

        public ClubAdmin(String name, String email, String password) {
            super(name, email, password);
        }

        public Club getManagedClub() { return managedClub; }
        public void setManagedClub(Club club) { this.managedClub = club; }
    }

    public static class SystemAdmin extends User {
        public SystemAdmin(String name, String email, String password) {
            super(name, email, password);
        }
    }

    public static class Club {
        private String name, description;
        private ClubAdmin admin;
        private List<Student> members = new ArrayList<>();
        private List<Student> pendingMembers = new ArrayList<>();

        public Club(String name, String description, ClubAdmin admin) {
            this.name = name;
            this.description = description;
            this.admin = admin;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public ClubAdmin getAdmin() { return admin; }
        public List<Student> getMembers() { return members; }
        public List<Student> getPendingMembers() { return pendingMembers; }

        @Override
        public String toString() { return name; }
    }

    public static class Event {
        private String title, venue, description;
        private Club hostClub;
        private LocalDateTime dateTime;
        private int capacity;
        private List<Student> registered = new ArrayList<>();
        private List<Student> waitlist = new ArrayList<>();

        public Event(String title, Club club, LocalDateTime dateTime,
                     String venue, int capacity, String description) {
            this.title = title;
            this.hostClub = club;
            this.dateTime = dateTime;
            this.venue = venue;
            this.capacity = capacity;
            this.description = description;
        }

        public String getTitle() { return title; }
        public Club getHostClub() { return hostClub; }
        public LocalDateTime getDateTime() { return dateTime; }
        public String getVenue() { return venue; }
        public int getCapacity() { return capacity; }
        public String getDescription() { return description; }
        public List<Student> getRegistered() { return registered; }
        public List<Student> getWaitlist() { return waitlist; }
    }

    // ===============================
    // Main
    // ===============================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(ClubConnectApp::new);
    }
}