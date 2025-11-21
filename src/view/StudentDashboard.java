
package view;
import controller.ClubController;
import controller.EventController;
import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font; // Only if you’re using Font directly
import java.time.format.DateTimeFormatter;
import java.util.List;


public class StudentDashboard extends JPanel {
    private Student student;
    private ClubController clubController;
    private EventController eventController;
    private JList<Club> clubListView;
    private JTextArea clubDetailsArea;
    private JTable eventTable;
    private JTextField clubSearchField;
    private JTextField eventSearchField;
    private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public StudentDashboard(Student student) {
        this.student = student;
        this.clubController = new ClubController();
        this.eventController = new EventController();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Browse Clubs", createClubsPanel());
        tabbedPane.addTab("Events", createEventsPanel());
        tabbedPane.addTab("My Profile", createProfilePanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createClubsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                createClubsListPanel(), createClubDetailsPanel());
        splitPane.setResizeWeight(0.4);

        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createClubsListPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Available Clubs"));

        List<Club> clubs = clubController.getAllClubs();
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

        searchBtn.addActionListener(e -> {
            String query = clubSearchField.getText().trim();
            List<Club> results = clubController.searchClubs(query);
            clubListView.setListData(results.toArray(new Club[0]));
        });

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
                if (c != null) {
                    clubDetailsArea.setText(
                            "Club: " + c.getName() + "\n" +
                                    "Description: " + c.getDescription() + "\n" +
                                    "Admin: " + c.getAdmin().getName() + "\n" +
                                    "Members: " + c.getMembers().size()
                    );
                }
            }
        });

        JButton requestBtn = new JButton("Request Membership");
        requestBtn.addActionListener(e -> requestMembership());

        panel.add(new JScrollPane(clubDetailsArea), BorderLayout.CENTER);
        panel.add(requestBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createEventsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] columns = {"Title", "Club", "Date", "Venue", "Capacity"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Event event : eventController.getAllEvents()) {
            model.addRow(new Object[]{
                    event.getTitle(),
                    event.getHostClub().getName(),
                    event.getDateTime().format(dtf),
                    event.getVenue(),
                    event.getRegistered().size() + "/" + event.getCapacity()
            });
        }

        eventTable = new JTable(model);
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

        searchBtn.addActionListener(e -> searchEvents());
        registerBtn.addActionListener(e -> registerForEvent());

        return panel;
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JTextArea profileArea = new JTextArea();
        profileArea.setEditable(false);
        profileArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        profileArea.setText(
                "Name: " + student.getName() + "\n" +
                        "ID: " + student.getStudentId() + "\n" +
                        "Email: " + student.getEmail() + "\n" +
                        "Department: " + student.getDepartment() + "\n\n" +
                        "Clubs Joined: " + student.getJoinedClubs().size()
        );

        panel.add(new JScrollPane(profileArea), BorderLayout.CENTER);
        return panel;
    }

    private void requestMembership() {
        Club club = clubListView.getSelectedValue();
        if (club == null) {
            JOptionPane.showMessageDialog(this, "Select a club",
                    "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (clubController.requestMembership(student, club)) {
            JOptionPane.showMessageDialog(this,
                    "Membership request sent to " + club.getName(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Already a member or request pending",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void registerForEvent() {
        int row = eventTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an event",
                    "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Event event = eventController.getAllEvents().get(row);
        String result = eventController.registerForEvent(student, event);

        switch (result) {
            case "REGISTERED":
                JOptionPane.showMessageDialog(this,
                        "Registered successfully for " + event.getTitle(),
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                break;
            case "WAITLISTED":
                JOptionPane.showMessageDialog(this,
                        "Event full, added to waitlist",
                        "Waitlist", JOptionPane.WARNING_MESSAGE);
                break;
            case "ALREADY_REGISTERED":
            case "ALREADY_WAITLISTED":
                JOptionPane.showMessageDialog(this,
                        "Already registered or on waitlist",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
                break;
        }
    }

    private void searchEvents() {
        String query = eventSearchField.getText().trim();
        List<Event> results = eventController.searchEvents(query);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Title", "Club", "Date", "Venue", "Capacity"}, 0);

        for (Event event : results) {
            model.addRow(new Object[]{
                    event.getTitle(),
                    event.getHostClub().getName(),
                    event.getDateTime().format(dtf),
                    event.getVenue(),
                    event.getRegistered().size() + "/" + event.getCapacity()
            });
        }

        eventTable.setModel(model);
    }
}