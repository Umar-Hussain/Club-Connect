package view;

import controller.ClubController;
import controller.EventController;
import model.*;
import model.Event;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ClubAdminDashboard extends JPanel {
    private ClubAdmin clubAdmin;
    private ClubController clubController;
    private EventController eventController;
    private JTable memberRequestsTable;
    private JTextArea eventsArea;
    private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public ClubAdminDashboard(ClubAdmin clubAdmin) {
        this.clubAdmin = clubAdmin;
        this.clubController = new ClubController();
        this.eventController = new EventController();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("My Club", createClubInfoPanel());
        tabbedPane.addTab("Member Requests", createMemberRequestsPanel());
        tabbedPane.addTab("Manage Events", createManageEventsPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createClubInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        Club club = clubAdmin.getManagedClub();
        JTextArea clubInfo = new JTextArea();
        clubInfo.setEditable(false);
        clubInfo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        clubInfo.setText(
                "Club: " + club.getName() + "\n" +
                        "Description: " + club.getDescription() + "\n" +
                        "Members: " + club.getMembers().size() + "\n" +
                        "Pending Requests: " + club.getPendingMembers().size()
        );

        panel.add(new JScrollPane(clubInfo), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMemberRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        Club club = clubAdmin.getManagedClub();
        String[] columns = {"Name", "Student ID", "Email", "Department"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Student s : club.getPendingMembers()) {
            model.addRow(new Object[]{
                    s.getName(), s.getStudentId(), s.getEmail(), s.getDepartment()
            });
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

        Club club = clubAdmin.getManagedClub();
        eventsArea = new JTextArea();
        eventsArea.setEditable(false);

        refreshEventsList();

        JButton createEventBtn = new JButton("Create New Event");
        createEventBtn.addActionListener(e -> createNewEvent());

        panel.add(new JScrollPane(eventsArea), BorderLayout.CENTER);
        panel.add(createEventBtn, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshEventsList() {
        Club club = clubAdmin.getManagedClub();
        StringBuilder sb = new StringBuilder("Events hosted by " + club.getName() + ":\n\n");

        List<Event> clubEvents = eventController.getEventsByClub(club);
        for (Event e : clubEvents) {
            sb.append("- ").append(e.getTitle()).append(" (")
                    .append(e.getDateTime().format(dtf)).append(")\n");
            sb.append("  Registered: ").append(e.getRegistered().size())
                    .append("/").append(e.getCapacity()).append("\n\n");
        }

        eventsArea.setText(sb.toString());
    }

    private void approveMemberRequest() {
        int row = memberRequestsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a request",
                    "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Club club = clubAdmin.getManagedClub();
        Student student = club.getPendingMembers().get(row);

        clubController.approveMember(club, student);

        JOptionPane.showMessageDialog(this, "Member approved",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        refreshMemberRequestsTable();
    }

    private void rejectMemberRequest() {
        int row = memberRequestsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a request",
                    "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Club club = clubAdmin.getManagedClub();
        Student student = club.getPendingMembers().get(row);

        clubController.rejectMember(club, student);

        JOptionPane.showMessageDialog(this, "Request rejected",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        refreshMemberRequestsTable();
    }

    private void refreshMemberRequestsTable() {
        Club club = clubAdmin.getManagedClub();
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Name", "Student ID", "Email", "Department"}, 0);

        for (Student s : club.getPendingMembers()) {
            model.addRow(new Object[]{
                    s.getName(), s.getStudentId(), s.getEmail(), s.getDepartment()
            });
        }

        memberRequestsTable.setModel(model);
    }

    private void createNewEvent() {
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
                    JOptionPane.showMessageDialog(this, "Fill all fields",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Club club = clubAdmin.getManagedClub();
                eventController.createEvent(title, club,
                        LocalDateTime.now().plusDays(days), venue, capacity, desc);

                JOptionPane.showMessageDialog(this, "Event created successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                refreshEventsList();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Capacity and Days must be numbers",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}