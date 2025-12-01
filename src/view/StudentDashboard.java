package view;

import controller.ClubController;
import controller.EventController;
import controller.StudentController;
import dao.NotificationDAO;
import model.Club;
import model.Event;
import model.Student;
import model.Notification;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
public class StudentDashboard extends JPanel {

    private Student student;

    private StudentController studentController;
    private ClubController clubController;
    private EventController eventController;

    private JList<Club> clubListView;
    private JTextArea clubDetailsArea;
    private JTable eventTable;

    private JTextField clubSearchField;
    private JTextField eventSearchField;

    // Color scheme (matching LoginPanel)
    private static final Color PRIMARY_COLOR = new Color(70, 130, 180);
    private static final Color SECONDARY_COLOR = new Color(100, 149, 237);
    private static final Color BACKGROUND_COLOR = new Color(245, 248, 250);
    private static final Color PANEL_BG = Color.WHITE;
    private static final Color TEXT_COLOR = new Color(50, 50, 50);
    private static final Color BORDER_COLOR = new Color(220, 220, 220);


    // Neon color scheme - SAME AS LOGIN PANEL
    private static final Color DARK_BG = new Color(10, 10, 10);
    private static final Color DARK_BG_ALT = new Color(26, 26, 46);
    private static final Color CARD_BG = new Color(30, 30, 46);
    private static final Color NEON_PURPLE = new Color(187, 134, 252);
    private static final Color NEON_PURPLE_DARK = new Color(124, 77, 255);
    private static final Color TEXT_GRAY = new Color(139, 139, 159);
    private static final Color TEXT_LIGHT_GRAY = new Color(107, 107, 127);
    private static final Color INPUT_BG = new Color(31, 27, 36);
    private static final Color ERROR_RED = new Color(255, 83, 112);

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

        // Placeholder logic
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


    private JPanel contentPanel;
    private CardLayout contentLayout;

    public StudentDashboard(Student student) {
        this.student = student;

        this.studentController = new StudentController();
        this.clubController = new ClubController();
        this.eventController = new EventController();

        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(BACKGROUND_COLOR);

        // Create sidebar navigation
        JPanel sidebar = createSidebar();

        // Create content area with CardLayout
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.setBackground(BACKGROUND_COLOR);

        contentPanel.add(createClubsTab(), "Clubs");
        contentPanel.add(createEventsTab(), "Events");
        contentPanel.add(createProfileTab(), "Profile");
        contentPanel.add(createNotificationPanel(), "Notifications");
        contentPanel.add(createMyRegistrationsPanel(), "Registrations");

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Show clubs tab by default
        contentLayout.show(contentPanel, "Clubs");
    }

    // ================================
    // SIDEBAR NAVIGATION
    // ================================
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(CARD_BG);
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR),
                new EmptyBorder(30, 20, 30, 20)
        ));

        // Brand Header
        JPanel brandPanel = new JPanel();
        brandPanel.setBackground(CARD_BG);
        brandPanel.setMaximumSize(new Dimension(260, 100));
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));

        JLabel logoLabel = new JLabel("⚡", SwingConstants.CENTER);
        logoLabel.setFont(new Font("SansSerif", Font.PLAIN, 42));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel brandLabel = new JLabel("CLUB CONNECT", SwingConstants.CENTER);
        brandLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        brandLabel.setForeground(NEON_PURPLE);
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandPanel.add(logoLabel);
        brandPanel.add(Box.createVerticalStrut(5));
        brandPanel.add(brandLabel);

        sidebar.add(brandPanel);
        sidebar.add(Box.createVerticalStrut(25));

        // User info card
        JPanel userCard = new JPanel();
        userCard.setLayout(new BoxLayout(userCard, BoxLayout.Y_AXIS));
        userCard.setBackground(INPUT_BG);
        userCard.setMaximumSize(new Dimension(220, 80));
        userCard.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(12, BORDER_COLOR),
                new EmptyBorder(12, 15, 12, 15)
        ));

        JLabel welcomeLabel = new JLabel("Welcome back,");
        welcomeLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        welcomeLabel.setForeground(TEXT_LIGHT_GRAY);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLabel = new JLabel(student.getName());
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        userCard.add(welcomeLabel);
        userCard.add(Box.createVerticalStrut(4));
        userCard.add(nameLabel);

        sidebar.add(userCard);
        sidebar.add(Box.createVerticalStrut(30));

        // Navigation section label
        JLabel navLabel = new JLabel("NAVIGATION");
        navLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
        navLabel.setForeground(TEXT_LIGHT_GRAY);
        navLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        navLabel.setBorder(new EmptyBorder(0, 15, 10, 0));
        sidebar.add(navLabel);

        // Navigation buttons with icons
        String[][] navItems = {
                {"🏛️", "Browse Clubs", "Clubs"},
                {"📅", "Events", "Events"},
                {"📋", "My Registrations", "Registrations"},
                {"🔔", "Notifications", "Notifications"},
                {"👤", "My Profile", "Profile"}
        };

        ButtonGroup btnGroup = new ButtonGroup();

        for (int i = 0; i < navItems.length; i++) {
            JToggleButton btn = createNavButton(navItems[i][0], navItems[i][1], navItems[i][2]);
            btnGroup.add(btn);
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(8));

            if (i == 0) btn.setSelected(true);
        }

        sidebar.add(Box.createVerticalGlue());

        // Logout button at bottom
        JButton logoutBtn = createLogoutButton();
        sidebar.add(logoutBtn);

        return sidebar;
    }

    private JToggleButton createNavButton(String icon, String text, String cardName) {
        JToggleButton btn = new JToggleButton(" " + icon + "  " + text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (isSelected()) {
                    // Selected state - gradient background
                    GradientPaint gp = new GradientPaint(0, 0, NEON_PURPLE_DARK, getWidth(), 0,
                            new Color(157, 104, 255, 180));
                    g2d.setPaint(gp);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                } else if (getModel().isRollover()) {
                    // Hover state
                    g2d.setColor(new Color(124, 77, 255, 50));
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                }

                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(CARD_BG);
        btn.setMaximumSize(new Dimension(220, 48));
        btn.setPreferredSize(new Dimension(220, 48));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 18, 12, 12));

        btn.addActionListener(e -> contentLayout.show(contentPanel, cardName));

        return btn;
    }

    private JButton createLogoutButton() {
        JButton btn = new JButton("🚪  Logout") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isRollover()) {
                    g2d.setColor(new Color(255, 83, 112, 100));
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                }

                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setForeground(ERROR_RED);
        btn.setBackground(CARD_BG);
        btn.setMaximumSize(new Dimension(220, 48));
        btn.setPreferredSize(new Dimension(220, 48));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 18, 12, 12));

        btn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to logout?",
                    "Confirm Logout",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                // Handle logout - return to login screen
                System.exit(0); // Or navigate back to login
            }
        });

        return btn;
    }

    // ================================
    // CLUBS TAB
    // ================================
    private JPanel createClubsTab() {
        // Main gradient background
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(false);

        JLabel headerLabel = new JLabel("🏛️ BROWSE CLUBS");
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        headerLabel.setForeground(NEON_PURPLE);
        headerPanel.add(headerLabel);

        // Split pane with styled panels
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                createClubListPanel(),
                createClubDetailsPanel()
        );

        splitPane.setResizeWeight(0.4);
        splitPane.setBorder(null);
        splitPane.setDividerSize(3);
        splitPane.setDividerLocation(400);
        splitPane.setOpaque(false);
        splitPane.setBackground(DARK_BG);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createClubListPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(124, 77, 255, 76)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        // Title
        JLabel titleLabel = new JLabel("Available Clubs");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(NEON_PURPLE);

        // Get clubs
        ArrayList<Club> clubs = clubController.getAllClubs();

        clubListView = new JList<>(clubs.toArray(new Club[0]));
        clubListView.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        clubListView.setFont(new Font("SansSerif", Font.PLAIN, 14));
        clubListView.setBackground(INPUT_BG);
        clubListView.setForeground(Color.WHITE);
        clubListView.setSelectionBackground(new Color(124, 77, 255, 100));
        clubListView.setSelectionForeground(Color.WHITE);
        clubListView.setBorder(new EmptyBorder(10, 10, 10, 10));
        clubListView.setFixedCellHeight(50);

        // Custom cell renderer for clubs
        clubListView.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof Club) {
                    Club club = (Club) value;
                    label.setText("  🎯 " + club.getClubName());
                    label.setFont(new Font("SansSerif", Font.PLAIN, 14));
                    label.setBorder(new EmptyBorder(12, 10, 12, 10));
                }

                if (isSelected) {
                    label.setBackground(new Color(124, 77, 255, 100));
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(INPUT_BG);
                    label.setForeground(Color.WHITE);
                }

                return label;
            }
        });

        clubListView.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateClubDetails();
            }
        });

        // Search panel
        JPanel searchPanel = new JPanel(new BorderLayout(12, 0));
        searchPanel.setOpaque(false);

        clubSearchField = createStyledTextField("Search clubs...");
        clubSearchField.setMaximumSize(new Dimension(250, 40));
        clubSearchField.setPreferredSize(new Dimension(250, 40));

        JButton searchBtn = createNeonActionButton("🔍 Search", false);

        searchPanel.add(clubSearchField, BorderLayout.CENTER);
        searchPanel.add(searchBtn, BorderLayout.EAST);

        searchBtn.addActionListener(e -> {
            String keyword = clubSearchField.getText().trim().toLowerCase();
            filterClubs(keyword);
        });

        // Scroll pane for list
        JScrollPane scrollPane = new JScrollPane(clubListView);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(searchPanel, BorderLayout.SOUTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createClubDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(124, 77, 255, 76)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        // Title
        JLabel titleLabel = new JLabel("Club Details");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(NEON_PURPLE);

        // Details text area
        clubDetailsArea = new JTextArea();
        clubDetailsArea.setEditable(false);
        clubDetailsArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        clubDetailsArea.setLineWrap(true);
        clubDetailsArea.setWrapStyleWord(true);
        clubDetailsArea.setBackground(INPUT_BG);
        clubDetailsArea.setForeground(Color.WHITE);
        clubDetailsArea.setCaretColor(NEON_PURPLE);
        clubDetailsArea.setBorder(new EmptyBorder(15, 15, 15, 15));
        clubDetailsArea.setText("Select a club to view details...");

        // Scroll pane for details
        JScrollPane scrollPane = new JScrollPane(clubDetailsArea);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Join button
        JButton joinBtn = createNeonActionButton("✓ Request Membership", true);
        joinBtn.addActionListener(e -> sendJoinRequest());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(joinBtn);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void updateClubDetails() {
        Club club = clubListView.getSelectedValue();
        if (club == null) return;

        String info =
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                        "CLUB NAME\n" +
                        club.getClubName() + "\n\n" +
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                        "DESCRIPTION\n\n" +
                        club.getDescription() + "\n" +
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━";

        clubDetailsArea.setText(info);
        clubDetailsArea.setCaretPosition(0);
    }

    private void filterClubs(String keyword) {
        ArrayList<Club> clubs = clubController.getAllClubs();
        ArrayList<Club> filtered = new ArrayList<>();

        for (Club c : clubs) {
            if (c.getClubName().toLowerCase().contains(keyword))
                filtered.add(c);
        }

        clubListView.setListData(filtered.toArray(new Club[0]));
    }

    private void sendJoinRequest() {
        Club club = clubListView.getSelectedValue();
        if (club == null) {
            showStyledMessage(this, "Please select a club", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        boolean success = clubController.sendJoinRequest(club.getClubId(), student.getUserId());

        if (success)
            showStyledMessage(this, "Request sent successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        else
            showStyledMessage(this, "Already a member or request pending.", "Info", JOptionPane.WARNING_MESSAGE);
    }

    // ================================
    // EVENTS TAB
    // ================================
    private JPanel createEventsTab() {
        // Main gradient background panel
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel with better visibility
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(false);

        JLabel headerLabel = new JLabel("⚡ UPCOMING EVENTS");
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        headerLabel.setForeground(NEON_PURPLE);
        headerPanel.add(headerLabel);

        // Content card with dark background and glow border
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(CARD_BG);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(124, 77, 255, 76)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        // Initialize table with neon styling
        eventTable = new JTable();
        styleNeonTable(eventTable);
        refreshEventsTable();

        // Styled search field
        eventSearchField = createStyledTextField("Search events by name or club...");
        eventSearchField.setMaximumSize(new Dimension(300, 40));
        eventSearchField.setPreferredSize(new Dimension(300, 40));

        // Neon buttons
        JButton searchBtn = createNeonActionButton("🔍 Search", false);
        JButton registerBtn = createNeonActionButton("✓ Register", true);
        JButton clearBtn = createNeonActionButton("↻ Clear", false);

        // Top action bar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        topBar.setBackground(CARD_BG);
        topBar.add(eventSearchField);
        topBar.add(searchBtn);
        topBar.add(registerBtn);
        topBar.add(clearBtn);

        // Action listeners
        searchBtn.addActionListener(e -> searchEvents());
        registerBtn.addActionListener(e -> registerForEvent());
        clearBtn.addActionListener(e -> {
            eventSearchField.setText("");
            refreshEventsTable();
        });

        // Table scroll pane with styling
        JScrollPane scrollPane = new JScrollPane(eventTable);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        contentPanel.add(topBar, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }

    // Neon table styling method
    private void styleNeonTable(JTable table) {
        table.setBackground(INPUT_BG);
        table.setForeground(Color.WHITE);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(new Color(124, 77, 255, 100));
        table.setSelectionForeground(Color.WHITE);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(45);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setBackground(NEON_PURPLE_DARK);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setBorder(BorderFactory.createEmptyBorder());
        header.setPreferredSize(new Dimension(header.getWidth(), 50));
    }

    // Compact action button for toolbars
    private JButton createNeonActionButton(String text, boolean isPrimary) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                if (isPrimary) {
                    // Primary gradient button
                    GradientPaint gp = new GradientPaint(0, 0, NEON_PURPLE_DARK, getWidth(), 0, new Color(157, 104, 255));
                    g2d.setPaint(gp);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                } else {
                    // Secondary outlined button
                    g2d.setColor(new Color(45, 40, 51));
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                    g2d.setColor(NEON_PURPLE);
                    g2d.setStroke(new BasicStroke(1.5f));
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }

                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.setColor(Color.WHITE);
                g2d.drawString(getText(), x, y);
            }
        };

        button.setPreferredSize(new Dimension(130, 40));
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void refreshEventsTable() {
        String[] cols = {"Event Name", "Date", "Start", "End", "Venue", "Capacity"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        ArrayList<Event> events = eventController.getAllEvents();

        for (Event e : events) {
            model.addRow(new Object[]{
                    e.getEventName(),
                    e.getEventDate(),
                    e.getStartTime(),
                    e.getEndTime(),
                    e.getVenue(),
                    e.getCapacity()
            });
        }

        eventTable.setModel(model);
    }

    private void searchEvents() {
        String keyword = eventSearchField.getText().trim().toLowerCase();
        String[] cols = {"Event Name", "Date", "Start", "End", "Venue", "Capacity"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        ArrayList<Event> events = eventController.getAllEvents();

        for (Event e : events) {
            if (e.getEventName().toLowerCase().contains(keyword)) {
                model.addRow(new Object[]{
                        e.getEventName(),
                        e.getEventDate(),
                        e.getStartTime(),
                        e.getEndTime(),
                        e.getVenue(),
                        e.getCapacity()
                });
            }
        }

        eventTable.setModel(model);
    }

    private void registerForEvent() {
        int row = eventTable.getSelectedRow();

        if (row == -1) {
            showStyledMessage("Select an event first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Event event = eventController.getAllEvents().get(row);
        String result = studentController.registerForEvent(event, student.getUserId());

        switch (result) {
            case "registered":
                showStyledMessage("Successfully registered!", "Success", JOptionPane.INFORMATION_MESSAGE);
                break;
            case "waitlisted":
                showStyledMessage("Event full. You were added to waitlist.", "Info", JOptionPane.INFORMATION_MESSAGE);
                break;
            case "already_registered":
                showStyledMessage("You are already registered.", "Info", JOptionPane.WARNING_MESSAGE);
                break;
            default:
                showStyledMessage("Could not register.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ================================
    // PROFILE TAB
    private JPanel createProfileTab() {
        // Main gradient background
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(false);

        JLabel headerLabel = new JLabel("👤 MY PROFILE");
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        headerLabel.setForeground(NEON_PURPLE);
        headerPanel.add(headerLabel);

        // Scrollable content wrapper
        JPanel contentWrapper = new JPanel(new GridBagLayout());
        contentWrapper.setOpaque(false);

        // Profile card with neon glow
        JPanel profileCard = new JPanel();
        profileCard.setLayout(new BoxLayout(profileCard, BoxLayout.Y_AXIS));
        profileCard.setBackground(CARD_BG);
        profileCard.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(124, 77, 255, 76)),
                new EmptyBorder(40, 50, 40, 50)
        ));
        profileCard.setMaximumSize(new Dimension(700, 800));

        // Avatar section
        JPanel avatarSection = new JPanel();
        avatarSection.setOpaque(false);
        avatarSection.setLayout(new BoxLayout(avatarSection, BoxLayout.Y_AXIS));

        JLabel avatarLabel = new JLabel("👨‍🎓", SwingConstants.CENTER);
        avatarLabel.setFont(new Font("SansSerif", Font.PLAIN, 80));
        avatarLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel usernameLabel = new JLabel("@" + student.getUsername(), SwingConstants.CENTER);
        usernameLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        usernameLabel.setForeground(NEON_PURPLE);
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel roleLabel = new JLabel("STUDENT", SwingConstants.CENTER);
        roleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        roleLabel.setForeground(TEXT_LIGHT_GRAY);
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        avatarSection.add(avatarLabel);
        avatarSection.add(Box.createRigidArea(new Dimension(0, 10)));
        avatarSection.add(usernameLabel);
        avatarSection.add(Box.createRigidArea(new Dimension(0, 5)));
        avatarSection.add(roleLabel);

        profileCard.add(avatarSection);
        profileCard.add(Box.createRigidArea(new Dimension(0, 30)));

        // Divider
        JSeparator divider = new JSeparator();
        divider.setMaximumSize(new Dimension(600, 1));
        divider.setBackground(BORDER_COLOR);
        divider.setForeground(BORDER_COLOR);
        profileCard.add(divider);
        profileCard.add(Box.createRigidArea(new Dimension(0, 30)));

        // Profile information
        String[][] profileData = {
                {"Full Name", student.getName()},
                {"Email Address", student.getEmail()},
                {"Student ID", String.valueOf(student.getUserId())},
                {"Department", student.getDepartment()},
                {"Current Semester", String.valueOf(student.getSemester())}
        };

        for (String[] data : profileData) {
            JPanel infoRow = createProfileInfoRow(data[0], data[1]);
            profileCard.add(infoRow);
            profileCard.add(Box.createRigidArea(new Dimension(0, 20)));
        }

        // Statistics section
        profileCard.add(Box.createRigidArea(new Dimension(0, 10)));
        JSeparator divider2 = new JSeparator();
        divider2.setMaximumSize(new Dimension(600, 1));
        divider2.setBackground(BORDER_COLOR);
        divider2.setForeground(BORDER_COLOR);
        profileCard.add(divider2);
        profileCard.add(Box.createRigidArea(new Dimension(0, 30)));

        // Statistics cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);
        statsPanel.setMaximumSize(new Dimension(600, 100));

        statsPanel.add(createStatCard("Member Since", "2024", "⭐"));

        profileCard.add(statsPanel);
        profileCard.add(Box.createRigidArea(new Dimension(0, 30)));

        // Action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(600, 60));

        JButton editBtn = createNeonActionButton("✏️ Edit Profile", true);
        JButton changePassBtn = createNeonActionButton("🔒 Change Password", false);

        editBtn.addActionListener(e -> showEditProfileDialog());
        changePassBtn.addActionListener(e -> showChangePasswordDialog());

        buttonPanel.add(editBtn);
        buttonPanel.add(changePassBtn);

        profileCard.add(buttonPanel);

        contentWrapper.add(profileCard);

        // Add scroll pane
        JScrollPane scrollPane = new JScrollPane(contentWrapper);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // Helper method to create profile info rows
    private JPanel createProfileInfoRow(String label, String value) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(600, 60));

        JLabel labelComponent = new JLabel(label.toUpperCase());
        labelComponent.setFont(new Font("SansSerif", Font.BOLD, 11));
        labelComponent.setForeground(TEXT_LIGHT_GRAY);
        labelComponent.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valueComponent = new JLabel(value);
        valueComponent.setFont(new Font("SansSerif", Font.PLAIN, 16));
        valueComponent.setForeground(Color.WHITE);
        valueComponent.setAlignmentX(Component.LEFT_ALIGNMENT);

        row.add(labelComponent);
        row.add(Box.createRigidArea(new Dimension(0, 5)));
        row.add(valueComponent);

        return row;
    }

    // Helper method to create stat cards
    private JPanel createStatCard(String label, String value, String emoji) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(INPUT_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(12, BORDER_COLOR),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel emojiLabel = new JLabel(emoji, SwingConstants.CENTER);
        emojiLabel.setFont(new Font("SansSerif", Font.PLAIN, 32));
        emojiLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(NEON_PURPLE);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel labelComponent = new JLabel(label, SwingConstants.CENTER);
        labelComponent.setFont(new Font("SansSerif", Font.PLAIN, 11));
        labelComponent.setForeground(TEXT_GRAY);
        labelComponent.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(emojiLabel);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(valueLabel);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(labelComponent);

        return card;
    }

    // Placeholder methods for button actions
    private void showEditProfileDialog() {
        showStyledMessage(this,
                "Edit profile functionality coming soon!",
                "Edit Profile",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showChangePasswordDialog() {
        showStyledMessage(this,
                "Change password functionality coming soon!",
                "Change Password",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Styled message dialog (add this if you don't have it)
    private void showStyledMessage(Component parent, String message, String title, int messageType) {
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        UIManager.put("OptionPane.messageFont", new Font("SansSerif", Font.PLAIN, 14));

        JOptionPane.showMessageDialog(parent, message, title, messageType);
    }

    // ================================
    // NOTIFICATIONS TAB
    // ================================
    private JPanel createNotificationPanel() {
        // Main gradient background
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(false);

        JLabel headerLabel = new JLabel("🔔 NOTIFICATIONS");
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        headerLabel.setForeground(NEON_PURPLE);
        headerPanel.add(headerLabel);

        // Content card with neon glow
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(CARD_BG);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(124, 77, 255, 76)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        // Create notification table
        String[] cols = {"Message", "Time", "Status"};
        JTable notifTable = new JTable(new DefaultTableModel(cols, 0));
        styleNeonTable(notifTable);

        notifTable.getColumnModel().getColumn(0).setPreferredWidth(350);
        notifTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        notifTable.getColumnModel().getColumn(2).setPreferredWidth(100);

        refreshNotifications(notifTable);

        // Table scroll pane
        JScrollPane scrollPane = new JScrollPane(notifTable);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Mark all read button
        JButton markAllRead = createNeonActionButton("✓ Mark All as Read", true);
        markAllRead.addActionListener(e -> {
            new NotificationDAO().markAllAsRead(student.getUserId());
            refreshNotifications(notifTable);
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(markAllRead);

        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }

    private void refreshNotifications(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        NotificationDAO dao = new NotificationDAO();
        ArrayList<Notification> list = dao.getAllNotifications(student.getUserId());

        for (Notification n : list) {
            model.addRow(new Object[]{
                    n.getMessage(),
                    n.getCreatedAt(),
                    n.isRead() ? "Read" : "Unread"
            });
        }
    }
    // ================================
    // MY REGISTRATIONS TAB
    // ================================
    private JTable myEventsTable;

    private JPanel createMyRegistrationsPanel() {
        // Main gradient background
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel with background
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(true);
        headerPanel.setBackground(new Color(20, 20, 30));
        headerPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel headerLabel = new JLabel("📋 MY REGISTRATIONS");
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        headerLabel.setForeground(NEON_PURPLE);
        headerPanel.add(headerLabel);

        // Content card with neon glow
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(CARD_BG);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(124, 77, 255, 76)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        // Create table
        String[] cols = {"Event ID", "Name", "Start", "End", "Venue"};
        myEventsTable = new JTable(new DefaultTableModel(cols, 0));
        styleNeonTable(myEventsTable);

        refreshMyEventsTable();

        // Table scroll pane
        JScrollPane scrollPane = new JScrollPane(myEventsTable);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Cancel button with error color
        JButton cancelBtn = createNeonActionButton("✗ Cancel Registration", false);
        cancelBtn.addActionListener(e -> cancelSelectedEvent());

        // Override button colors for danger action
        cancelBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                cancelBtn.setBackground(ERROR_RED);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                cancelBtn.setBackground(null);
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(cancelBtn);

        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }

    private void refreshMyEventsTable() {
        DefaultTableModel model = (DefaultTableModel) myEventsTable.getModel();
        model.setRowCount(0);

        ArrayList<Event> events = studentController.getRegisteredEvents(student.getUserId());

        for (Event e : events) {
            model.addRow(new Object[]{
                    e.getEventId(),
                    e.getEventName(),
                    e.getStartTime(),
                    e.getEndTime(),
                    e.getVenue()
            });
        }
    }

    private void cancelSelectedEvent() {
        int row = myEventsTable.getSelectedRow();
        if (row == -1) {
            showStyledMessage(this, "Select an event first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int eventId = (int) myEventsTable.getValueAt(row, 0);
        boolean success = studentController.cancelEventRegistration(eventId, student.getUserId());

        showStyledMessage(
                this,
                success ? "Registration cancelled." : "Error cancelling registration.",
                success ? "Success" : "Error",
                success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE
        );

        refreshMyEventsTable();
    }

    // ================================
    // STYLING HELPER METHODS
    // ================================
    private JTextField createStyledTextField(int columns, String placeholder) {
        JTextField field = new JTextField(columns) {
            @Override
            public Insets getInsets() {
                return new Insets(8, 12, 8, 12);
            }
        };
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 35));
        return field;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private JButton createSmallButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBorder(new EmptyBorder(8, 16, 8, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width, 35));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(SECONDARY_COLOR);
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);

        // Style header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(PRIMARY_COLOR);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 35));

        // Center align cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private void showStyledMessage(String message, String title, int messageType) {
        UIManager.put("OptionPane.background", PANEL_BG);
        UIManager.put("Panel.background", PANEL_BG);
        UIManager.put("OptionPane.messageForeground", TEXT_COLOR);
        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 13));

        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}