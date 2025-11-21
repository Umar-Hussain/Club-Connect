package view;

import model.*;

import javax.swing.*;
import java.awt.*;

public class ClubConnectApp extends JFrame {
    private JTabbedPane mainTabbedPane;
    private JLabel statusLabel;
    private User currentUser;

    public ClubConnectApp() {
        setTitle("Club Connect - Event & Club Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLayout(new BorderLayout());

        // Status bar
        statusLabel = new JLabel("Please Login or Register.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statusLabel.setBackground(new Color(240, 240, 240));
        statusLabel.setOpaque(true);
        add(statusLabel, BorderLayout.NORTH);

        // Tabs
        mainTabbedPane = new JTabbedPane();
        mainTabbedPane.addTab("Login/Register", new LoginPanel(this));
        add(mainTabbedPane, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void onLoginSuccess(User user, String role) {
        currentUser = user;
        statusLabel.setText("Welcome, " + currentUser.getName() + " (" + role + ")");

        mainTabbedPane.removeAll();
        mainTabbedPane.addTab("Login/Register", new LoginPanel(this));

        if (user instanceof Student) {
            StudentDashboard dashboard = new StudentDashboard((Student) user);
            mainTabbedPane.addTab("Dashboard", dashboard);
        } else if (user instanceof ClubAdmin) {
            ClubAdminDashboard dashboard = new ClubAdminDashboard((ClubAdmin) user);
            mainTabbedPane.addTab("Dashboard", dashboard);
        } else if (user instanceof SystemAdmin) {
            SystemAdminDashboard dashboard = new SystemAdminDashboard((SystemAdmin) user);
            mainTabbedPane.addTab("Dashboard", dashboard);
        }

        mainTabbedPane.setEnabledAt(0, false);
        mainTabbedPane.setSelectedIndex(1);

        // Add logout button
        addLogoutButton();
    }

    private void addLogoutButton() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(statusLabel, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> performLogout());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(logoutBtn);
        topPanel.add(btnPanel, BorderLayout.EAST);

        remove(statusLabel);
        add(topPanel, BorderLayout.NORTH);
        revalidate();
        repaint();
    }

    private void performLogout() {
        currentUser = null;
        statusLabel.setText("Please Login or Register.");
        mainTabbedPane.removeAll();
        mainTabbedPane.addTab("Login/Register", new LoginPanel(this));
        mainTabbedPane.setSelectedIndex(0);

        // Reset status bar
        JPanel topPanel = (JPanel) getContentPane().getComponent(0);
        remove(topPanel);
        add(statusLabel, BorderLayout.NORTH);
        revalidate();
        repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ClubConnectApp::new);
    }
}