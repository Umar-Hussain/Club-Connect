package view;

import controller.SystemAdminController;
import model.Club;
import model.Student;
import model.ClubAdmin;
import model.Event;
import model.SystemAdmin;
import dao.ClubAdminDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
public class SystemAdminDashboard extends JPanel {

    private final SystemAdmin admin;
    private final SystemAdminController controller;

    private JTable clubsTable;
    private JTable studentsTable;
    private JTable adminsTable;
    private JTable eventsTable;

    private JPanel contentPanel;
    private CardLayout cardLayout;

    private static final Color DARK_BG = new Color(10, 10, 10);
    private static final Color DARK_BG_ALT = new Color(26, 26, 46);
    private static final Color CARD_BG = new Color(30, 30, 46);
    private static final Color NEON_PURPLE = new Color(187, 134, 252);
    private static final Color NEON_PURPLE_DARK = new Color(124, 77, 255);
    private static final Color INPUT_BG = new Color(31, 27, 36);
    private static final Color BORDER_COLOR = new Color(45, 40, 51);
    private static final Color ERROR_RED = new Color(255, 83, 112);
    private static final Color SUCCESS_GREEN = new Color(46, 213, 115);
    private static final Color TEXT_LIGHT_GRAY = new Color(107, 107, 127);
    private static final Color TEXT_GRAY = new Color(139, 139, 159);

    public SystemAdminDashboard(SystemAdmin admin) {
        this.admin = admin;
        this.controller = new SystemAdminController();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());

        // Neon Sidebar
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

        JLabel brandLabel = new JLabel("SYSTEM ADMIN", SwingConstants.CENTER);
        brandLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        brandLabel.setForeground(NEON_PURPLE);
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandPanel.add(logoLabel);
        brandPanel.add(Box.createVerticalStrut(5));
        brandPanel.add(brandLabel);

        sidebar.add(brandPanel);
        sidebar.add(Box.createVerticalStrut(30));

        // Navigation label
        JLabel navLabel = new JLabel("NAVIGATION");
        navLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
        navLabel.setForeground(TEXT_LIGHT_GRAY);
        navLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        navLabel.setBorder(new EmptyBorder(0, 15, 10, 0));
        sidebar.add(navLabel);

        // Navigation buttons with icons
        ButtonGroup btnGroup = new ButtonGroup();

        JToggleButton clubsBtn = createSidebarButton("🏛️", "Clubs", "clubs");
        JToggleButton studentsBtn = createSidebarButton("👨‍🎓", "Students", "students");
        JToggleButton adminsBtn = createSidebarButton("👤", "Club Admins", "admins");
        JToggleButton eventsBtn = createSidebarButton("📅", "Events", "events");
        JToggleButton broadcastBtn = createSidebarButton("📢", "Broadcast", "broadcast");
        JToggleButton pendingBtn = createSidebarButton("⏳", "Pending Requests", "pending");

        btnGroup.add(clubsBtn);
        btnGroup.add(studentsBtn);
        btnGroup.add(adminsBtn);
        btnGroup.add(eventsBtn);
        btnGroup.add(broadcastBtn);
        btnGroup.add(pendingBtn);

        sidebar.add(clubsBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(studentsBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(adminsBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(eventsBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(broadcastBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(pendingBtn);
        sidebar.add(Box.createVerticalGlue());

        clubsBtn.setSelected(true);

        // Button actions with refresh
        clubsBtn.addActionListener(e -> refreshClubs());
        studentsBtn.addActionListener(e -> refreshStudents());
        adminsBtn.addActionListener(e -> refreshAdmins());
        eventsBtn.addActionListener(e -> refreshEvents());

        // Content area with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        contentPanel.add(createClubsPanel(), "clubs");
        contentPanel.add(createStudentsPanel(), "students");
        contentPanel.add(createAdminsPanel(), "admins");
        contentPanel.add(createEventsPanel(), "events");
        contentPanel.add(createBroadcastPanel(), "broadcast");
        contentPanel.add(createPendingRequestsPanel(), "pending");

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JToggleButton createSidebarButton(String icon, String text, String cardName) {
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

        btn.addActionListener(e -> cardLayout.show(contentPanel, cardName));

        return btn;
    }

    // ============================================================
    //  CLUBS TAB (For System Admin)
    // ============================================================
    private JPanel createClubsPanel() {
        // Main gradient background
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel with background
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(true);
        headerPanel.setBackground(new Color(20, 20, 30));
        headerPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel headerLabel = new JLabel("🏛️ MANAGE CLUBS");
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

        String[] cols = {"Club ID", "Name", "Description", "Created By"};
        clubsTable = new JTable(new DefaultTableModel(cols, 0));
        styleNeonTable(clubsTable);

        refreshClubs();

        // Table scroll pane
        JScrollPane scrollPane = new JScrollPane(clubsTable);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Delete button
        JButton deleteBtn = createNeonActionButton("🗑 Delete Club", false);
        deleteBtn.addActionListener(e -> deleteSelectedClub());

        // Override for danger color
        deleteBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                deleteBtn.setBackground(ERROR_RED);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                deleteBtn.setBackground(null);
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(deleteBtn);

        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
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

        button.setPreferredSize(new Dimension(150, 40));
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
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

    private void refreshClubs() {
        DefaultTableModel model = (DefaultTableModel) clubsTable.getModel();
        model.setRowCount(0);

        ArrayList<Club> clubs = controller.getAllClubs();
        for (Club c : clubs) {
            model.addRow(new Object[]{
                    c.getClubId(),
                    c.getClubName(),
                    c.getDescription(),
                    c.getCreatedBy()
            });
        }
    }

    private void deleteSelectedClub() {
        int row = clubsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a club first.");
            return;
        }

        int clubId = (int) clubsTable.getValueAt(row, 0);

        if (controller.deleteClub(clubId)) {
            JOptionPane.showMessageDialog(this, "Club deleted.");
            refreshClubs();
            refreshEvents();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete club.");
        }
    }

    // ============================================================
    //  STUDENTS TAB
    // ============================================================
    private JPanel createStudentsPanel() {
        // Main gradient background
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel with background
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(true);
        headerPanel.setBackground(new Color(20, 20, 30));
        headerPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel headerLabel = new JLabel("👨‍🎓 MANAGE STUDENTS");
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

        String[] cols = {"ID", "Name", "Email", "Department", "Semester"};
        studentsTable = new JTable(new DefaultTableModel(cols, 0));
        styleNeonTable(studentsTable);

        refreshStudents();

        // Table scroll pane
        JScrollPane scrollPane = new JScrollPane(studentsTable);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Delete button
        JButton deleteBtn = createNeonActionButton("🗑 Delete Student", false);
        deleteBtn.addActionListener(e -> deleteSelectedStudent());

        // Override for danger color
        deleteBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                deleteBtn.setBackground(ERROR_RED);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                deleteBtn.setBackground(null);
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(deleteBtn);

        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }

    // IMPROVED styleNeonTable - with better header visibility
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

        // Enhanced Header styling for BETTER VISIBILITY
        JTableHeader header = table.getTableHeader();
        header.setBackground(NEON_PURPLE_DARK);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setBorder(BorderFactory.createEmptyBorder());
        header.setPreferredSize(new Dimension(header.getWidth(), 50));
        header.setReorderingAllowed(false);

        // CRITICAL: Make header opaque and repaint
        header.setOpaque(true);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = new JLabel(value != null ? value.toString() : "");
                label.setFont(new Font("SansSerif", Font.BOLD, 14));
                label.setForeground(Color.WHITE);
                label.setBackground(NEON_PURPLE_DARK);
                label.setOpaque(true);
                label.setHorizontalAlignment(CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
                return label;
            }
        });
    }

    private void refreshStudents() {
        DefaultTableModel model = (DefaultTableModel) studentsTable.getModel();
        model.setRowCount(0);

        ArrayList<Student> students = controller.getAllStudents();
        for (Student s : students) {
            model.addRow(new Object[]{
                    s.getUserId(),
                    s.getName(),
                    s.getEmail(),
                    s.getDepartment(),
                    s.getSemester()
            });
        }
    }

    private void deleteSelectedStudent() {
        int row = studentsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student first.");
            return;
        }

        int studentId = (int) studentsTable.getValueAt(row, 0);

        if (controller.deleteUser(studentId)) {
            JOptionPane.showMessageDialog(this, "Student deleted.");
            refreshStudents();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete student.");
        }
    }

    // ============================================================
    //  CLUB ADMINS TAB
    // ============================================================
    private JPanel createAdminsPanel() {
        // Main gradient background
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel with background
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(true);
        headerPanel.setBackground(new Color(20, 20, 30));
        headerPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel headerLabel = new JLabel("👤 MANAGE CLUB ADMINS");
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

        String[] cols = {"Admin ID", "Username", "Name", "Email", "Managed Club ID"};
        adminsTable = new JTable(new DefaultTableModel(cols, 0));
        styleNeonTable(adminsTable);

        refreshAdmins();

        // Table scroll pane
        JScrollPane scrollPane = new JScrollPane(adminsTable);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Create Admin button
        JButton createBtn = createNeonActionButton("➕ Create Admin", true);
        // createBtn.addActionListener(e -> openCreateAdminDialog());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(createBtn);

        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }

    private void refreshAdmins() {
        DefaultTableModel model = (DefaultTableModel) adminsTable.getModel();
        model.setRowCount(0);

        ArrayList<ClubAdmin> admins = controller.getAllAdmins();

        for (ClubAdmin a : admins) {
            model.addRow(new Object[]{
                    a.getUserId(),
                    a.getUsername(),
                    a.getName(),
                    a.getEmail(),
                    a.getManagedClubId()
            });
        }
    }

    // ============================================================
    //  EVENTS TAB
    // ============================================================
    private JPanel createEventsPanel() {
        // Main gradient background
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel with background
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(true);
        headerPanel.setBackground(new Color(20, 20, 30));
        headerPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel headerLabel = new JLabel("📅 MANAGE EVENTS");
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

        String[] cols = {"Event ID", "Name", "Club ID", "Date", "Start", "End", "Venue", "Capacity"};
        eventsTable = new JTable(new DefaultTableModel(cols, 0));
        styleNeonTable(eventsTable);

        refreshEvents();

        // Table scroll pane
        JScrollPane scrollPane = new JScrollPane(eventsTable);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Delete button
        JButton deleteBtn = createNeonActionButton("🗑 Delete Event", false);
        deleteBtn.addActionListener(e -> deleteSelectedEvent());

        // Override for danger color
        deleteBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                deleteBtn.setBackground(ERROR_RED);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                deleteBtn.setBackground(null);
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(deleteBtn);

        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }

    private void refreshEvents() {
        DefaultTableModel model = (DefaultTableModel) eventsTable.getModel();
        model.setRowCount(0);

        ArrayList<Event> events = controller.getAllEvents();

        for (Event e : events) {
            model.addRow(new Object[]{
                    e.getEventId(),
                    e.getEventName(),
                    e.getClubId(),
                    e.getEventDate(),
                    e.getStartTime(),
                    e.getEndTime(),
                    e.getVenue(),
                    e.getCapacity()
            });
        }
    }

    private void deleteSelectedEvent() {
        int row = eventsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an event first.");
            return;
        }

        int eventId = (int) eventsTable.getValueAt(row, 0);

        if (controller.deleteEvent(eventId)) {
            JOptionPane.showMessageDialog(this, "Event deleted.");
            refreshEvents();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete event.");
        }
    }

    // ============================================================
    //  BROADCAST TAB
    // ============================================================
    private JPanel createBroadcastPanel() {
        // Main gradient background
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel with background
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(true);
        headerPanel.setBackground(new Color(20, 20, 30));
        headerPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel headerLabel = new JLabel("📢 BROADCAST MESSAGE");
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

        // Info label
        JLabel infoLabel = new JLabel("Send a message to all users in the system");
        infoLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        infoLabel.setForeground(TEXT_GRAY);

        // Message text area with neon styling
        JTextArea msgBox = new JTextArea(10, 40);
        msgBox.setBackground(INPUT_BG);
        msgBox.setForeground(Color.WHITE);
        msgBox.setCaretColor(NEON_PURPLE);
        msgBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        msgBox.setLineWrap(true);
        msgBox.setWrapStyleWord(true);
        msgBox.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(12, BORDER_COLOR),
                new EmptyBorder(15, 15, 15, 15)
        ));

        // Scroll pane for message box
        JScrollPane scrollPane = new JScrollPane(msgBox);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Character counter
        JLabel charCountLabel = new JLabel("0 characters");
        charCountLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        charCountLabel.setForeground(TEXT_LIGHT_GRAY);

        msgBox.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                int count = msgBox.getText().length();
                charCountLabel.setText(count + " characters");
            }
        });

        // Top panel with info and counter
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(infoLabel, BorderLayout.WEST);
        topPanel.add(charCountLabel, BorderLayout.EAST);

        // Action buttons
        JButton sendBtn = createNeonActionButton("📤 Send Broadcast", true);
        JButton clearBtn = createNeonActionButton("🗑 Clear", false);

        sendBtn.addActionListener(e -> {
            String message = msgBox.getText().trim();
            if (message.isEmpty()) {
                showStyledMessage(this, "Please enter a message to broadcast.",
                        "Empty Message", JOptionPane.WARNING_MESSAGE);
                return;
            }

            controller.broadcastToAll(message);
            showStyledMessage(this, "Broadcast sent to all users successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            msgBox.setText("");
            charCountLabel.setText("0 characters");
        });

        clearBtn.addActionListener(e -> {
            msgBox.setText("");
            charCountLabel.setText("0 characters");
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(clearBtn);
        buttonPanel.add(sendBtn);

        // Assemble content panel
        JPanel messagePanel = new JPanel(new BorderLayout(10, 10));
        messagePanel.setOpaque(false);
        messagePanel.add(topPanel, BorderLayout.NORTH);
        messagePanel.add(scrollPane, BorderLayout.CENTER);

        contentPanel.add(messagePanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }

    // Styled message dialog helper
    private void showStyledMessage(Component parent, String message, String title, int messageType) {
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        UIManager.put("OptionPane.messageFont", new Font("SansSerif", Font.PLAIN, 14));

        JOptionPane.showMessageDialog(parent, message, title, messageType);
    }

    // ============================================================
    //  PENDING ADMIN REQUESTS TAB
    // ============================================================
    private JPanel createPendingRequestsPanel() {
        // Main gradient background
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header panel with background
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setOpaque(true);
        headerPanel.setBackground(new Color(20, 20, 30));
        headerPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel headerLabel = new JLabel("⏳ PENDING ADMIN REQUESTS");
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

        String[] cols = {
                "Request ID", "Username", "Full Name", "Email",
                "Club Name", "Description", "Requested At"
        };

        JTable table = new JTable(new DefaultTableModel(cols, 0));
        styleNeonTable(table);
        refreshPendingRequests(table);

        // Table scroll pane
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new RoundedBorder(12, BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Action buttons
        JButton approveBtn = createNeonActionButton("✓ Approve", true);
        JButton rejectBtn = createNeonActionButton("✗ Reject", false);

        // Override approve button for success green
        approveBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                approveBtn.setBackground(SUCCESS_GREEN);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                approveBtn.setBackground(null);
            }
        });

        // Override reject button for danger red
        rejectBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                rejectBtn.setBackground(ERROR_RED);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                rejectBtn.setBackground(null);
            }
        });

        approveBtn.addActionListener(e -> handleApproveRequest(table));
        rejectBtn.addActionListener(e -> handleRejectRequest(table));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttons.setOpaque(false);
        buttons.add(rejectBtn);
        buttons.add(approveBtn);

        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(buttons, BorderLayout.SOUTH);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }

    private void refreshPendingRequests(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        ArrayList<ClubAdminDAO.AdminRequest> list = controller.getPendingAdminRequests();

        for (ClubAdminDAO.AdminRequest req : list) {
            model.addRow(new Object[]{
                    req.requestId,
                    req.username,
                    req.fullName,
                    req.email,
                    req.clubName,
                    req.clubDesc,
                    req.requestedAt
            });
        }
    }

    private void handleApproveRequest(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a request first.");
            return;
        }

        int requestId = (int) table.getValueAt(row, 0);

        ClubAdminDAO.AdminRequest req = controller.getPendingAdminRequests()
                .stream()
                .filter(r -> r.requestId == requestId)
                .findFirst()
                .orElse(null);

        if (req == null) return;

        boolean ok = controller.approveAdminRequest(req);

        JOptionPane.showMessageDialog(this, ok ? "Approved!" : "Failed!");

        refreshPendingRequests(table);
        refreshAdmins();
    }

    private void handleRejectRequest(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a request first.");
            return;
        }

        int requestId = (int) table.getValueAt(row, 0);

        boolean ok = controller.rejectAdminRequest(requestId);

        JOptionPane.showMessageDialog(this, ok ? "Rejected!" : "Failed!");

        refreshPendingRequests(table);
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 35));

        Color hoverColor = bgColor.brighter();
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
    }
}