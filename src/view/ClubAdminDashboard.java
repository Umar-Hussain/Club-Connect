package view;

import controller.ClubAdminController;
import model.Club;
import model.ClubAdmin;
import model.Event;
import model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class ClubAdminDashboard extends JPanel {

    private ClubAdmin admin;
    private ClubAdminController adminController;
    private JTable pendingRequestsTable;
    private JTable eventsTable;
    private Club managedClub;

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

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Club Info", createClubInfoPanel());
        tabs.addTab("Member Requests", createRequestsPanel());
        tabs.addTab("Manage Events", createEventsPanel());

        add(tabs, BorderLayout.CENTER);
    }

    // ==========================================
    // CLUB INFO
    // ==========================================

    private JPanel createClubInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JTextArea info = new JTextArea();
        info.setEditable(false);
        info.setFont(new Font("SansSerif", Font.PLAIN, 14));

        ArrayList<Student> members =
                adminController.getClubMembers(managedClub.getClubId());

        ArrayList<Student> pending =
                adminController.getPendingRequests(managedClub.getClubId());

        info.setText(
                "Club Name: " + managedClub.getClubName() + "\n" +
                        "Description: " + managedClub.getDescription() + "\n" +
                        "Members: " + members.size() + "\n" +
                        "Pending Requests: " + pending.size()
        );

        panel.add(new JScrollPane(info), BorderLayout.CENTER);
        return panel;
    }

    // ==========================================
    // MEMBER REQUESTS TAB
    // ==========================================

    private JPanel createRequestsPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] cols = {"Student ID", "Name", "Email", "Department", "Semester"};
        pendingRequestsTable = new JTable(new DefaultTableModel(cols, 0));

        refreshPendingRequests();

        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");

        approveBtn.addActionListener(e -> approveSelectedRequest());
        rejectBtn.addActionListener(e -> rejectSelectedRequest());

        JPanel btnPanel = new JPanel();
        btnPanel.add(approveBtn);
        btnPanel.add(rejectBtn);

        panel.add(new JScrollPane(pendingRequestsTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshPendingRequests() {

        ArrayList<Student> pending =
                adminController.getPendingRequests(managedClub.getClubId());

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
            JOptionPane.showMessageDialog(this, "Select a request first.");
            return;
        }

        int studentId = (int) pendingRequestsTable.getValueAt(row, 0);

        boolean ok = adminController.approveRequest(managedClub.getClubId(), studentId);

        JOptionPane.showMessageDialog(this, ok ? "Approved!" : "Error approving request.");

        refreshPendingRequests();
    }

    private void rejectSelectedRequest() {

        int row = pendingRequestsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a request first.");
            return;
        }

        int studentId = (int) pendingRequestsTable.getValueAt(row, 0);

        boolean ok = adminController.rejectRequest(managedClub.getClubId(), studentId);

        JOptionPane.showMessageDialog(this, ok ? "Rejected!" : "Error rejecting request.");

        refreshPendingRequests();
    }

    // ==========================================
    // MANAGE EVENTS TAB
    // ==========================================

    private JPanel createEventsPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] cols = {"ID", "Name", "Start", "End", "Venue", "Capacity", "Registered"};
        eventsTable = new JTable(new DefaultTableModel(cols, 0));

        refreshEventsTable();

        JButton createBtn = new JButton("Create Event");
        JButton deleteBtn = new JButton("Delete Event");

        createBtn.addActionListener(e -> openCreateEventDialog());
        deleteBtn.addActionListener(e -> deleteSelectedEvent());

        JPanel btnPanel = new JPanel();
        btnPanel.add(createBtn);
        btnPanel.add(deleteBtn);

        panel.add(new JScrollPane(eventsTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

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
            JOptionPane.showMessageDialog(this, "Select an event.");
            return;
        }

        int eventId = (int) eventsTable.getValueAt(row, 0);

        boolean success = adminController.deleteEvent(eventId);

        JOptionPane.showMessageDialog(this, success ? "Event deleted" : "Delete failed");

        refreshEventsTable();
    }

    private void openCreateEventDialog() {

        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();
        JTextField venueField = new JTextField();
        JTextField capacityField = new JTextField();
        JTextField hoursField = new JTextField("2");

        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));

        panel.add(new JLabel("Event Name:"));      panel.add(nameField);
        panel.add(new JLabel("Description:"));     panel.add(descField);
        panel.add(new JLabel("Venue:"));           panel.add(venueField);
        panel.add(new JLabel("Capacity:"));        panel.add(capacityField);
        panel.add(new JLabel("Duration (hours):")); panel.add(hoursField);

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

            // REQUIRED
            java.sql.Date eventDate = new java.sql.Date(start.getTime());

            Event event = new Event(
                    0,
                    name,
                    desc,
                    eventDate,
                    start,
                    end,
                    venue,
                    cap,
                    managedClub.getClubId(),
                    admin.getUserId()
            );

            boolean created = adminController.createEvent(event);

            JOptionPane.showMessageDialog(this,
                    created ? "Event Created!" : "Event Conflict!");

            refreshEventsTable();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input.");
        }
    }
}
