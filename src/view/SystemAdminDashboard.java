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

public class SystemAdminDashboard extends JPanel {

    private final SystemAdmin admin;
    private final SystemAdminController controller;

    private JTable clubsTable;
    private JTable studentsTable;
    private JTable adminsTable;
    private JTable eventsTable;

    public SystemAdminDashboard(SystemAdmin admin) {
        this.admin = admin;
        this.controller = new SystemAdminController();
        initializeUI();
    }

    private void initializeUI() {

        setLayout(new BorderLayout(10, 10));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Clubs", createClubsPanel());
        tabs.addTab("Students", createStudentsPanel());
        tabs.addTab("Club Admins", createAdminsPanel());
        tabs.addTab("Events", createEventsPanel());
        tabs.addTab("Broadcast", createBroadcastPanel());
        tabs.addTab("Pending Admin Requests", createPendingRequestsPanel());


        add(tabs, BorderLayout.CENTER);
    }

    // ============================================================
    //  CLUBS TAB
    // ============================================================
    private JPanel createClubsPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] cols = {"Club ID", "Name", "Description", "Created By"};
        clubsTable = new JTable(new DefaultTableModel(cols, 0));

        refreshClubs();

        JButton deleteBtn = new JButton("Delete Club");
        deleteBtn.addActionListener(e -> deleteSelectedClub());

        panel.add(new JScrollPane(clubsTable), BorderLayout.CENTER);
        panel.add(deleteBtn, BorderLayout.SOUTH);

        return panel;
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

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] cols = {"ID", "Name", "Email", "Department", "Semester"};
        studentsTable = new JTable(new DefaultTableModel(cols, 0));

        refreshStudents();

        JButton deleteBtn = new JButton("Delete Student");
        deleteBtn.addActionListener(e -> deleteSelectedStudent());

        panel.add(new JScrollPane(studentsTable), BorderLayout.CENTER);
        panel.add(deleteBtn, BorderLayout.SOUTH);

        return panel;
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

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] cols = {"Admin ID", "Username", "Name", "Email", "Managed Club ID"};
        adminsTable = new JTable(new DefaultTableModel(cols, 0));

        refreshAdmins();

        JButton createBtn = new JButton("Create Admin");
        //createBtn.addActionListener(e -> openCreateAdminDialog());

        panel.add(new JScrollPane(adminsTable), BorderLayout.CENTER);
        panel.add(createBtn, BorderLayout.SOUTH);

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

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] cols = {"Event ID", "Name", "Club ID", "Date", "Start", "End", "Venue", "Capacity"};
        eventsTable = new JTable(new DefaultTableModel(cols, 0));

        refreshEvents();

        JButton deleteBtn = new JButton("Delete Event");
        deleteBtn.addActionListener(e -> deleteSelectedEvent());

        panel.add(new JScrollPane(eventsTable), BorderLayout.CENTER);
        panel.add(deleteBtn, BorderLayout.SOUTH);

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

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JTextArea msgBox = new JTextArea();
        msgBox.setBorder(BorderFactory.createTitledBorder("Send Message to All Users"));

        JButton sendBtn = new JButton("Send");
        sendBtn.addActionListener(e -> {
            controller.broadcastToAll(msgBox.getText().trim());
            JOptionPane.showMessageDialog(this, "Broadcast sent.");
        });

        panel.add(new JScrollPane(msgBox), BorderLayout.CENTER);
        panel.add(sendBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createPendingRequestsPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] cols = {
                "Request ID", "Username", "Full Name", "Email",
                "Club Name", "Description", "Requested At"
        };

        JTable table = new JTable(new DefaultTableModel(cols, 0));
        refreshPendingRequests(table);

        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");

        approveBtn.addActionListener(e -> handleApproveRequest(table));
        rejectBtn.addActionListener(e -> handleRejectRequest(table));

        JPanel buttons = new JPanel();
        buttons.add(approveBtn);
        buttons.add(rejectBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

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
        refreshAdmins(); // Update approved list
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








}
