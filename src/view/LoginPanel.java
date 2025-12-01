package view;

import controller.AuthController;
import model.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class LoginPanel extends JPanel {

    private JTextField usernameField;
    private JPasswordField passwordField;

    private AuthController authController;
    private ClubConnectApp parentApp;

    // Neon color scheme
    private static final Color DARK_BG = new Color(10, 10, 10);
    private static final Color DARK_BG_ALT = new Color(26, 26, 46);
    private static final Color CARD_BG = new Color(30, 30, 46);
    private static final Color NEON_PURPLE = new Color(187, 134, 252);
    private static final Color NEON_PURPLE_DARK = new Color(124, 77, 255);
    private static final Color TEXT_GRAY = new Color(139, 139, 159);
    private static final Color TEXT_LIGHT_GRAY = new Color(107, 107, 127);
    private static final Color INPUT_BG = new Color(31, 27, 36);
    private static final Color BORDER_COLOR = new Color(45, 40, 51);
    private static final Color ERROR_RED = new Color(255, 83, 112);

    public LoginPanel(ClubConnectApp parentApp) {
        this.parentApp = parentApp;
        this.authController = new AuthController();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new CardLayout());
        setOpaque(false);

        JPanel loginPanel = createLoginPanel();
        JPanel registrationPanel = createRegistrationPanel();

        add(loginPanel, "Login");
        add(registrationPanel, "Register");
    }

    // Custom gradient panel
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

    // --------------------------------------------------------------------
    // LOGIN PANEL
    // --------------------------------------------------------------------
    private JPanel createLoginPanel() {
        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new GridBagLayout());

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(124, 77, 255, 76)),
                BorderFactory.createEmptyBorder(50, 40, 50, 40)
        ));
        card.setPreferredSize(new Dimension(420, 550));

        // Logo section
        JLabel logoEmoji = new JLabel("⚡", SwingConstants.CENTER);
        logoEmoji.setFont(new Font("SansSerif", Font.PLAIN, 48));
        logoEmoji.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel brandLabel = new JLabel("CLUB CONNECT", SwingConstants.CENTER);
        brandLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        brandLabel.setForeground(NEON_PURPLE);
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcomeLabel = new JLabel("Welcome back! Please login to continue", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        welcomeLabel.setForeground(TEXT_GRAY);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(logoEmoji);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(brandLabel);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(welcomeLabel);
        card.add(Box.createRigidArea(new Dimension(0, 30)));

        // Username field
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        usernameLabel.setForeground(NEON_PURPLE);
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField = createStyledTextField("Enter your username");

        card.add(usernameLabel);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(usernameField);
        card.add(Box.createRigidArea(new Dimension(0, 18)));

        // Password field
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        passwordLabel.setForeground(NEON_PURPLE);
        passwordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        passwordField = createStyledPasswordField("Enter your password");

        card.add(passwordLabel);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(passwordField);
        card.add(Box.createRigidArea(new Dimension(0, 25)));

        // Login button
        JButton loginBtn = createNeonButton("Login");
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(this::performLogin);

        card.add(loginBtn);
        card.add(Box.createRigidArea(new Dimension(0, 25)));

        // Divider
        JPanel divider = createDivider();
        card.add(divider);
        card.add(Box.createRigidArea(new Dimension(0, 25)));

        // Register link
        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        registerPanel.setOpaque(false);
        registerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel noAccountLabel = new JLabel("Don't have an account?");
        noAccountLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        noAccountLabel.setForeground(TEXT_GRAY);

        JLabel registerLink = new JLabel("Create Account");
        registerLink.setFont(new Font("SansSerif", Font.BOLD, 14));
        registerLink.setForeground(NEON_PURPLE);
        registerLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                CardLayout cl = (CardLayout) getLayout();
                cl.show(LoginPanel.this, "Register");
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                registerLink.setForeground(NEON_PURPLE_DARK);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                registerLink.setForeground(NEON_PURPLE);
            }
        });

        registerPanel.add(noAccountLabel);
        registerPanel.add(registerLink);
        card.add(registerPanel);

        mainPanel.add(card);
        return mainPanel;
    }

    // --------------------------------------------------------------------
    // REGISTRATION PANEL
    // --------------------------------------------------------------------
    private JPanel createRegistrationPanel() {
        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new BorderLayout(0, 15));

        JPanel formsPanel = new JPanel(new CardLayout());
        formsPanel.setOpaque(false);

        formsPanel.add(createStudentRegistrationForm(), "Student");
        formsPanel.add(createClubAdminRegistrationForm(), "Admin");

        // Top selection
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        topPanel.setOpaque(false);

        JComboBox<String> choose = new JComboBox<>(
                new String[]{"Register as Student", "Register as Club Admin"}
        );
        styleComboBox(choose);

        choose.addActionListener(e -> {
            CardLayout cl = (CardLayout) formsPanel.getLayout();
            if (choose.getSelectedIndex() == 0)
                cl.show(formsPanel, "Student");
            else
                cl.show(formsPanel, "Admin");
        });

        JButton back = createSmallNeonButton("← Back to Login");
        back.addActionListener(e -> {
            CardLayout cl = (CardLayout) getLayout();
            cl.show(this, "Login");
        });

        topPanel.add(choose);
        topPanel.add(back);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(formsPanel, BorderLayout.CENTER);

        return mainPanel;
    }

    // --------------------------------------------------------------------
    // STUDENT REGISTRATION
    // --------------------------------------------------------------------
    private JPanel createStudentRegistrationForm() {
        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.setOpaque(false);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(124, 77, 255, 76)),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        // Title
        JLabel titleLabel = new JLabel("STUDENT REGISTRATION", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(NEON_PURPLE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        // Fields
        JTextField username = createStyledTextField("Choose a username");
        JTextField name = createStyledTextField("Your full name");
        JTextField email = createStyledTextField("your.email@example.com");
        JTextField studentId = createStyledTextField("Your student ID");
        JTextField dept = createStyledTextField("Your department");
        JPasswordField password = createStyledPasswordField("Create a password");

        addFormField(card, "Username", username);
        addFormField(card, "Full Name", name);
        addFormField(card, "Email", email);
        addFormField(card, "Student ID", studentId);
        addFormField(card, "Department", dept);
        addFormField(card, "Password", password);

        card.add(Box.createRigidArea(new Dimension(0, 15)));

        // Register button
        JButton register = createNeonButton("Register Now");
        register.setAlignmentX(Component.CENTER_ALIGNMENT);

        register.addActionListener(e -> {
            boolean ok = authController.registerStudent(
                    username.getText().trim(),
                    new String(password.getPassword()),
                    name.getText().trim(),
                    email.getText().trim(),
                    studentId.getText().trim(),
                    dept.getText().trim()
            );

            showStyledMessage(this,
                    ok ? "Student Registered Successfully!" : "Error: Username or Student ID already exists!",
                    ok ? "Success" : "Error",
                    ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        });

        card.add(register);

        centerWrapper.add(card);

        JScrollPane scrollPane = new JScrollPane(centerWrapper);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        outerPanel.add(scrollPane, BorderLayout.CENTER);
        return outerPanel;
    }

    // --------------------------------------------------------------------
    // CLUB ADMIN REGISTRATION
    // --------------------------------------------------------------------
    private JPanel createClubAdminRegistrationForm() {
        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.setOpaque(false);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(124, 77, 255, 76)),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        // Title
        JLabel titleLabel = new JLabel("CLUB ADMIN REGISTRATION", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(NEON_PURPLE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        // Fields
        JTextField username = createStyledTextField("Choose a username");
        JTextField name = createStyledTextField("Your full name");
        JTextField email = createStyledTextField("your.email@example.com");
        JTextField clubName = createStyledTextField("Club name");
        JTextField clubDesc = createStyledTextField("Brief club description");
        JPasswordField password = createStyledPasswordField("Create a password");

        addFormField(card, "Username", username);
        addFormField(card, "Full Name", name);
        addFormField(card, "Email", email);
        addFormField(card, "Club Name", clubName);
        addFormField(card, "Club Description", clubDesc);
        addFormField(card, "Password", password);

        card.add(Box.createRigidArea(new Dimension(0, 15)));

        // Register button
        JButton register = createNeonButton("Submit for Approval");
        register.setAlignmentX(Component.CENTER_ALIGNMENT);

        register.addActionListener(e -> {
            boolean ok = authController.registerClubAdmin(
                    username.getText().trim(),
                    new String(password.getPassword()),
                    name.getText().trim(),
                    email.getText().trim(),
                    clubName.getText().trim(),
                    clubDesc.getText().trim()
            );

            showStyledMessage(this,
                    ok ? "Club request submitted! Await system admin approval."
                            : "Error: Username already exists!",
                    ok ? "Success" : "Error",
                    ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        });

        card.add(register);

        centerWrapper.add(card);

        JScrollPane scrollPane = new JScrollPane(centerWrapper);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        outerPanel.add(scrollPane, BorderLayout.CENTER);
        return outerPanel;
    }

    private void addFormField(JPanel card, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(NEON_PURPLE);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(label);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(field);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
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
            showStyledMessage(this,
                    "Invalid username or password",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // --------------------------------------------------------------------
    // STYLING HELPER METHODS
    // --------------------------------------------------------------------
    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setMaximumSize(new Dimension(370, 40));
        field.setPreferredSize(new Dimension(370, 40));
        field.setBackground(INPUT_BG);
        field.setForeground(Color.WHITE);
        field.setCaretColor(NEON_PURPLE);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(10, BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        // Placeholder
        field.setText(placeholder);
        field.setForeground(TEXT_LIGHT_GRAY);
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.WHITE);
                }
            }
            public void focusLost(FocusEvent evt) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(TEXT_LIGHT_GRAY);
                }
            }
        });

        return field;
    }

    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField();
        field.setMaximumSize(new Dimension(370, 40));
        field.setPreferredSize(new Dimension(370, 40));
        field.setBackground(INPUT_BG);
        field.setForeground(Color.WHITE);
        field.setCaretColor(NEON_PURPLE);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(10, BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        field.setEchoChar((char) 0);
        field.setText(placeholder);
        field.setForeground(TEXT_LIGHT_GRAY);

        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                if (new String(field.getPassword()).equals(placeholder)) {
                    field.setText("");
                    field.setEchoChar('•');
                    field.setForeground(Color.WHITE);
                }
            }
            public void focusLost(FocusEvent evt) {
                if (new String(field.getPassword()).isEmpty()) {
                    field.setEchoChar((char) 0);
                    field.setForeground(TEXT_LIGHT_GRAY);
                    field.setText(placeholder);
                }
            }
        });

        return field;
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

        button.setMaximumSize(new Dimension(370, 50));
        button.setPreferredSize(new Dimension(370, 50));
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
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

        button.setPreferredSize(new Dimension(150, 40));
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private JPanel createDivider() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(370, 20));

        JSeparator sep1 = new JSeparator();
        sep1.setPreferredSize(new Dimension(100, 1));
        sep1.setBackground(BORDER_COLOR);
        sep1.setForeground(BORDER_COLOR);

        JLabel orLabel = new JLabel("or");
        orLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        orLabel.setForeground(TEXT_LIGHT_GRAY);

        JSeparator sep2 = new JSeparator();
        sep2.setPreferredSize(new Dimension(100, 1));
        sep2.setBackground(BORDER_COLOR);
        sep2.setForeground(BORDER_COLOR);

        panel.add(sep1);
        panel.add(orLabel);
        panel.add(sep2);

        return panel;
    }

    private void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("SansSerif", Font.BOLD, 14));
        comboBox.setBackground(NEON_PURPLE_DARK);
        comboBox.setForeground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(10, NEON_PURPLE),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        comboBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void showStyledMessage(Component parent, String message, String title, int messageType) {
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        UIManager.put("OptionPane.messageFont", new Font("SansSerif", Font.PLAIN, 14));

        JOptionPane.showMessageDialog(parent, message, title, messageType);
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
}