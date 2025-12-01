package view;

import controller.ClubAdminController;
import model.Club;
import model.ClubAdmin;
import model.Event;
import model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class ClubAdminDashboard extends JPanel {

    private ClubAdmin admin;
    private ClubAdminController adminController;
    private JTable pendingRequestsTable;
    private JTable eventsTable;
    private Club managedClub;

    private JPanel contentPanel;
    private CardLayout cardLayout;

    // Neon color scheme - SAME AS STUDENT PANEL
    private static final Color DARK_BG = new Color(10, 10, 10);
    private static final Color DARK_BG_ALT = new Color(26, 26, 46);
    private static final Color CARD_BG = new Color(30, 30, 46);
    private static final Color NEON_PURPLE = new Color(187, 134, 252);
    private static final Color NEON_PURPLE_DARK = new Color(124, 77, 255);
    private static final Color TEXT_LIGHT_GRAY = new Color(107, 107, 127);
    private static final Color INPUT_BG = new Color(31, 27, 36);
    private static final Color ERROR_RED = new Color(255, 83, 112);
    private static final Color BORDER_COLOR = new Color(220, 220, 220);
    private static final Color SUCCESS_GREEN = new Color(46, 213, 115);

    public ClubAdminDashboard(ClubAdmin admin) {
        this.admin = admin;
        this.adminController = new ClubAdminController();
        this.managedClub = adminController.getManagedClub(admin.getUserId());

        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));

        if (managedClub == null) {
            add(new JLabel("You are not assigned to any club."), BorderLayout.CENTER);
            return;
        }

        // Left sidebar with neon styling
        JPanel sidebar = createSidebar();

        // Content area with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(DARK_BG);

        contentPanel.add(createClubInfoPanel(), "clubInfo");
        contentPanel.add(createRequestsPanel(), "requests");
        contentPanel.add(createEventsPanel(), "events");

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Show club info by default
        cardLayout.show(contentPanel, "clubInfo");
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

        JLabel brandLabel = new JLabel("CLUB ADMIN", SwingConstants.CENTER);
        brandLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        brandLabel.setForeground(NEON_PURPLE);
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandPanel.add(logoLabel);
        brandPanel.add(Box.createVerticalStrut(5));
        brandPanel.add(brandLabel);

        sidebar.add(brandPanel);
        sidebar.add(Box.createVerticalStrut(25));

        // Admin info card
        JPanel adminCard = new JPanel();
        adminCard.setLayout(new BoxLayout(adminCard, BoxLayout.Y_AXIS));
        adminCard.setBackground(INPUT_BG);
        adminCard.setMaximumSize(new Dimension(220, 100));
        adminCard.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(12, BORDER_COLOR),
                new EmptyBorder(12, 15, 12, 15)
        ));

        JLabel welcomeLabel = new JLabel("Managing Club:");
        welcomeLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        welcomeLabel.setForeground(TEXT_LIGHT_GRAY);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel clubNameLabel = new JLabel(managedClub.getClubName());
        clubNameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        clubNameLabel.setForeground(Color.WHITE);
        clubNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel adminNameLabel = new JLabel(admin.getName());
        adminNameLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        adminNameLabel.setForeground(NEON_PURPLE);
        adminNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        adminCard.add(welcomeLabel);
        adminCard.add(Box.createVerticalStrut(4));
        adminCard.add(clubNameLabel);
        adminCard.add(Box.createVerticalStrut(4));
        adminCard.add(adminNameLabel);

        sidebar.add(adminCard);
        sidebar.add(Box.createVerticalStrut(30));

        // Navigation section label
        JLabel navLabel = new JLabel("NAVIGATION");
        navLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
        navLabel.setForeground(TEXT_LIGHT_GRAY);
        navLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        navLabel.setBorder(new EmptyBorder(0, 15, 10, 0));
        sidebar.add(navLabel);

        // Navigation buttons
        String[][] navItems = {
                {"ℹ️", "Club Info", "clubInfo"},
                {"👥", "Member Requests", "requests"},
                {"📅", "Manage Events", "events"}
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

        return sidebar;
    }

    private JToggleButton createNavButton(String icon, String text, String cardName) {
        JToggleButton btn = new JToggleButton(" " + icon + "  " + text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (isSelected()) {
                    GradientPaint gp = new GradientPaint(0, 0, NEON_PURPLE_DARK, getWidth(), 0,
                            new Color(157, 104, 255, 180));
                    g2d.setPaint(gp);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                } else if (getModel().isRollover()) {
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

        btn.addActionListener(e -> {
            if (cardName.equals("requests")) {
                refreshPendingRequests();
            } else if (cardName.equals("events")) {
                refreshEventsTable();
            }
            cardLayout.show(contentPanel, cardName);
        });

        return btn;
    }

    // ==========================================
    // CLUB INFO PANEL
    // ==========================================
    private JPanel createClubInfoPanel() {
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel with visible styling
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(false);

        JLabel headerLabel = new JLabel("ℹ️ CLUB INFORMATION");
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        headerLabel.setForeground(NEON_PURPLE);
        headerPanel.add(headerLabel);

        // Content card
        JPanel contentCard = new JPanel(new BorderLayout(15, 15));
        contentCard.setBackground(CARD_BG);
        contentCard.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(124, 77, 255, 76)),
                new EmptyBorder(30, 30, 30, 30)
        ));

        ArrayList<Student> members = adminController.getClubMembers(managedClub.getClubId());
        ArrayList<Student> pending = adminController.getPendingRequests(managedClub.getClubId());

        JTextArea info = new JTextArea();
        info.setEditable(false);
        info.setFont(new Font("SansSerif", Font.PLAIN, 15));
        info.setBackground(INPUT_BG);
        info.setForeground(Color.WHITE);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setBorder(new EmptyBorder(20, 20, 20, 20));

        info.setText(
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                        "CLUB NAME\n" +
                        managedClub.getClubName() + "\n\n" +
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                        "DESCRIPTION\n\n" +
                        managedClub.getDescription() + "\n\n" +
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                        "STATISTICS\n\n" +
                        "👥 Total Members: " + members.size() + "\n" +
                        "⏳ Pending Requests: " + pending.size() + "\n" +
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
        );

        JScrollPane scrollPane = new JScrollPane(info);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        contentCard.add(scrollPane, BorderLayout.CENTER);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentCard, BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // MEMBER REQUESTS PANEL
    // ==========================================
    private JPanel createRequestsPanel() {
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(false);

        JLabel headerLabel = new JLabel("👥 MEMBERSHIP REQUESTS");
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        headerLabel.setForeground(NEON_PURPLE);
        headerPanel.add(headerLabel);

        // Content card
        JPanel contentCard = new JPanel(new BorderLayout(15, 15));
        contentCard.setBackground(CARD_BG);
        contentCard.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(124, 77, 255, 76)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        String[] cols = {"Student ID", "Name", "Email", "Department", "Semester"};
        pendingRequestsTable = new JTable(new DefaultTableModel(cols, 0));
        styleNeonTable(pendingRequestsTable);

        refreshPendingRequests();

        JScrollPane scrollPane = new JScrollPane(pendingRequestsTable);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JButton approveBtn = createNeonActionButton("✓ Approve", true, SUCCESS_GREEN);
        JButton rejectBtn = createNeonActionButton("✗ Reject", true, ERROR_RED);

        approveBtn.addActionListener(e -> approveSelectedRequest());
        rejectBtn.addActionListener(e -> rejectSelectedRequest());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(approveBtn);
        btnPanel.add(rejectBtn);

        contentCard.add(scrollPane, BorderLayout.CENTER);
        contentCard.add(btnPanel, BorderLayout.SOUTH);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentCard, BorderLayout.CENTER);

        return panel;
    }

    private void refreshPendingRequests() {
        ArrayList<Student> pending = adminController.getPendingRequests(managedClub.getClubId());

        DefaultTableModel model = (DefaultTableModel) pendingRequestsTable.getModel();
        model.setRowCount(0);

        for (Student s : pending) {
            model.addRow(new Object[]{
                    s.getUserId(),
                    s.getName(),
                    s.getEmail(),
                    s.getDepartment(),
                    s.getSemester()
            });
        }
    }

    private void approveSelectedRequest() {
        int row = pendingRequestsTable.getSelectedRow();
        if (row == -1) {
            showStyledMessage("Select a request first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int studentId = (int) pendingRequestsTable.getValueAt(row, 0);
        boolean ok = adminController.approveRequest(managedClub.getClubId(), studentId);

        showStyledMessage(ok ? "Request approved successfully!" : "Error approving request.",
                ok ? "Success" : "Error",
                ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

        refreshPendingRequests();
    }

    private void rejectSelectedRequest() {
        int row = pendingRequestsTable.getSelectedRow();
        if (row == -1) {
            showStyledMessage("Select a request first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int studentId = (int) pendingRequestsTable.getValueAt(row, 0);
        boolean ok = adminController.rejectRequest(managedClub.getClubId(), studentId);

        showStyledMessage(ok ? "Request rejected." : "Error rejecting request.",
                ok ? "Success" : "Error",
                ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

        refreshPendingRequests();
    }

    // ==========================================
    // MANAGE EVENTS PANEL
    // ==========================================
    private JPanel createEventsPanel() {
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(false);

        JLabel headerLabel = new JLabel("📅 MANAGE EVENTS");
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        headerLabel.setForeground(NEON_PURPLE);
        headerPanel.add(headerLabel);

        // Content card
        JPanel contentCard = new JPanel(new BorderLayout(15, 15));
        contentCard.setBackground(CARD_BG);
        contentCard.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(124, 77, 255, 76)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        String[] cols = {"ID", "Name", "Start", "End", "Venue", "Capacity", "Registered"};
        eventsTable = new JTable(new DefaultTableModel(cols, 0));
        styleNeonTable(eventsTable);

        refreshEventsTable();

        JScrollPane scrollPane = new JScrollPane(eventsTable);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JButton createBtn = createNeonActionButton("+ Create Event", true, NEON_PURPLE_DARK);
        JButton deleteBtn = createNeonActionButton("✗ Delete Event", true, ERROR_RED);

        createBtn.addActionListener(e -> openCreateEventDialog());
        deleteBtn.addActionListener(e -> deleteSelectedEvent());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(createBtn);
        btnPanel.add(deleteBtn);

        contentCard.add(scrollPane, BorderLayout.CENTER);
        contentCard.add(btnPanel, BorderLayout.SOUTH);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentCard, BorderLayout.CENTER);

        return panel;
    }

    private void refreshEventsTable() {
        DefaultTableModel model = (DefaultTableModel) eventsTable.getModel();
        model.setRowCount(0);

        ArrayList<Event> events = adminController.getEventsByClub(managedClub.getClubId());

        for (Event e : events) {
            int regCount = adminController.getRegistrationCount(e.getEventId());
            model.addRow(new Object[]{
                    e.getEventId(),
                    e.getEventName(),
                    e.getStartTime(),
                    e.getEndTime(),
                    e.getVenue(),
                    e.getCapacity(),
                    regCount
            });
        }
    }

    private void deleteSelectedEvent() {
        int row = eventsTable.getSelectedRow();
        if (row == -1) {
            showStyledMessage("Select an event first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int eventId = (int) eventsTable.getValueAt(row, 0);
        boolean success = adminController.deleteEvent(eventId);

        showStyledMessage(success ? "Event deleted successfully!" : "Error deleting event.",
                success ? "Success" : "Error",
                success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

        refreshEventsTable();
    }

    private void openCreateEventDialog() {
        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();
        JTextField venueField = new JTextField();
        JTextField capacityField = new JTextField();
        JTextField hoursField = new JTextField("2");

        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));

        panel.add(new JLabel("Event Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        panel.add(new JLabel("Venue:"));
        panel.add(venueField);
        panel.add(new JLabel("Capacity:"));
        panel.add(capacityField);
        panel.add(new JLabel("Duration (hours):"));
        panel.add(hoursField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Create Event",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) return;

        try {
            String name = nameField.getText().trim();
            String desc = descField.getText().trim();
            String venue = venueField.getText().trim();
            int cap = Integer.parseInt(capacityField.getText());
            int hours = Integer.parseInt(hoursField.getText());

            Timestamp start = Timestamp.valueOf(LocalDateTime.now().plusHours(1));
            Timestamp end = Timestamp.valueOf(start.toLocalDateTime().plusHours(hours));
            java.sql.Date eventDate = new java.sql.Date(start.getTime());

            Event event = new Event(
                    0, name, desc, eventDate, start, end, venue, cap,
                    managedClub.getClubId(), admin.getUserId()
            );

            boolean created = adminController.createEvent(event);

            showStyledMessage(created ? "Event created successfully!" : "Event creation failed - conflict detected.",
                    created ? "Success" : "Error",
                    created ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

            refreshEventsTable();

        } catch (Exception ex) {
            showStyledMessage("Invalid input. Please check all fields.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================
    // STYLING METHODS
    // ==========================================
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

        JTableHeader header = table.getTableHeader();
        header.setBackground(NEON_PURPLE_DARK);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setBorder(BorderFactory.createEmptyBorder());
        header.setPreferredSize(new Dimension(header.getWidth(), 50));
    }

    private JButton createNeonActionButton(String text, boolean isPrimary, Color customColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                if (isPrimary) {
                    GradientPaint gp = new GradientPaint(0, 0, customColor, getWidth(), 0,
                            customColor.brighter());
                    g2d.setPaint(gp);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                } else {
                    g2d.setColor(new Color(45, 40, 51));
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2d.setColor(customColor);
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

        button.setPreferredSize(new Dimension(150, 40));
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void showStyledMessage(String message, String title, int messageType) {
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        UIManager.put("OptionPane.messageFont", new Font("SansSerif", Font.PLAIN, 14));

        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}