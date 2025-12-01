package view;

import model.*;
import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;

public class ClubConnectApp extends JFrame {
    private JPanel contentPanel;
    private JLabel statusLabel;
    private User currentUser;

    // Neon color scheme
    private static final Color DARK_BG = new Color(10, 10, 10);
    private static final Color DARK_BG_ALT = new Color(26, 26, 46);
    private static final Color CARD_BG = new Color(30, 30, 46);
    private static final Color NEON_PURPLE = new Color(187, 134, 252);
    private static final Color NEON_PURPLE_DARK = new Color(124, 77, 255);


    public ClubConnectApp() {
        setTitle("Club Connect - Event & Club Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLayout(new BorderLayout());

        // Create gradient background panel
        contentPanel = new GradientPanel();
        contentPanel.setLayout(new BorderLayout());

        // Show login panel initially
        showLoginPanel();

        add(contentPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Custom panel with gradient background
    class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int w = getWidth();
            int h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, DARK_BG, w, h, DARK_BG_ALT);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);
        }
    }

    private void showLoginPanel() {
        contentPanel.removeAll();

        // Add LoginPanel which handles both login and registration
        contentPanel.add(new LoginPanel(this), BorderLayout.CENTER);

        // Footer
        JLabel footerLabel = new JLabel("© 2024 Club Connect. All rights reserved.", SwingConstants.CENTER);
        footerLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footerLabel.setForeground(new Color(74, 74, 94));
        footerLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        contentPanel.add(footerLabel, BorderLayout.SOUTH);

        contentPanel.revalidate();
        contentPanel.repaint();
    }



    private JButton createNeonButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, NEON_PURPLE_DARK, getWidth(), 0, new Color(157, 104, 255));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.setColor(Color.WHITE);
                g2d.drawString(getText(), x, y);
            }
        };

        button.setMaximumSize(new Dimension(340, 50));
        button.setPreferredSize(new Dimension(340, 50));
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }



    public void onLoginSuccess(User user, String role) {
        currentUser = user;
        showDashboard(user, role);
    }

    private void showDashboard(User user, String role) {
        contentPanel.removeAll();

        // Top bar with user info and logout
        JPanel topBar = createTopBar(user, role);
        contentPanel.add(topBar, BorderLayout.NORTH);

        // Dashboard content
        JPanel dashboardContent = new JPanel(new BorderLayout());
        dashboardContent.setOpaque(false);
        dashboardContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        if (user instanceof Student) {
            dashboardContent.add(new StudentDashboard((Student) user));
        }
        else if (user instanceof ClubAdmin) {
            dashboardContent.add(new ClubAdminDashboard((ClubAdmin) user));
        }
        else if (user instanceof SystemAdmin) {
            dashboardContent.add(new SystemAdminDashboard((SystemAdmin) user));
        }

        contentPanel.add(dashboardContent, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createTopBar(User user, String role) {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(CARD_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, NEON_PURPLE_DARK),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));

        JLabel welcomeLabel = new JLabel("⚡ Welcome, " + user.getName() + " (" + role + ")");
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        welcomeLabel.setForeground(NEON_PURPLE);
        topBar.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutBtn = createSmallNeonButton("Logout");
        logoutBtn.addActionListener(e -> performLogout());

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(logoutBtn);
        topBar.add(rightPanel, BorderLayout.EAST);

        return topBar;
    }

    private JButton createSmallNeonButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                Color bgColor = getModel().isRollover() ? NEON_PURPLE : NEON_PURPLE_DARK;
                g2d.setColor(bgColor);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                g2d.setColor(NEON_PURPLE);
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.setColor(Color.WHITE);
                g2d.drawString(getText(), x, y);
            }
        };

        button.setPreferredSize(new Dimension(100, 40));
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void performLogout() {
        currentUser = null;
        showLoginPanel();
    }

    // Custom rounded border
    class RoundedBorder implements Border {
        private int radius;
        private Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, 2, 2);
        }

        public boolean isBorderOpaque() {
            return false;
        }

        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(ClubConnectApp::new);
    }
}