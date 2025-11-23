package view;

import controller.ClubController;
import controller.EventController;
import controller.StudentController;
import  dao.NotificationDAO;
import model.Club;
import model.Event;
import model.Student;
import model.Notification;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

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

    public StudentDashboard(Student student) {
        this.student = student;

        this.studentController = new StudentController();
        this.clubController = new ClubController();
        this.eventController = new EventController();

        initializeUI();
    }


    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Browse Clubs", createClubsTab());
        tabs.addTab("Events", createEventsTab());
        tabs.addTab("My Profile", createProfileTab());
        tabs.addTab("Notifications", createNotificationPanel());
        tabs.addTab("My Registrations", createMyRegistrationsPanel());


        add(tabs, BorderLayout.CENTER);
    }

    // ================================
    //  CLUBS TAB
    // ================================
    private JPanel createClubsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                createClubListPanel(),
                createClubDetailsPanel()
        );

        splitPane.setResizeWeight(0.4);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createClubListPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Available Clubs"));

        ArrayList<Club> clubs = clubController.getAllClubs();

        clubListView = new JList<>(clubs.toArray(new Club[0]));
        clubListView.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        clubListView.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateClubDetails();
            }
        });

        // Search bar
        JPanel searchPanel = new JPanel();
        clubSearchField = new JTextField(15);
        JButton searchBtn = new JButton("Search");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(clubSearchField);
        searchPanel.add(searchBtn);

        searchBtn.addActionListener(e -> {
            String keyword = clubSearchField.getText().trim().toLowerCase();
            filterClubs(keyword);
        });

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(clubListView), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createClubDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Club Details"));

        clubDetailsArea = new JTextArea();
        clubDetailsArea.setEditable(false);
        panel.add(new JScrollPane(clubDetailsArea), BorderLayout.CENTER);

        JButton joinBtn = new JButton("Request Membership");
        joinBtn.addActionListener(e -> sendJoinRequest());

        panel.add(joinBtn, BorderLayout.SOUTH);

        return panel;
    }

    private void updateClubDetails() {
        Club club = clubListView.getSelectedValue();
        if (club == null) return;

        String info =
                "Club Name: " + club.getClubName() + "\n\n" +
                        "Description:\n" + club.getDescription() + "\n";

        clubDetailsArea.setText(info);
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
            JOptionPane.showMessageDialog(this, "Please select a club");
            return;
        }

        boolean success = clubController.sendJoinRequest(club.getClubId(), student.getUserId());

        if (success)
            JOptionPane.showMessageDialog(this, "Request sent!");
        else
            JOptionPane.showMessageDialog(this, "Already a member or request pending.");
    }


    // ================================
    // EVENTS TAB
    // ================================
    private JPanel createEventsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        eventTable = new JTable();
        refreshEventsTable();

        eventSearchField = new JTextField(15);
        JButton searchBtn = new JButton("Search");
        JButton registerBtn = new JButton("Register");

        // top bar
        JPanel top = new JPanel();
        top.add(new JLabel("Search:"));
        top.add(eventSearchField);
        top.add(searchBtn);
        top.add(registerBtn);

        searchBtn.addActionListener(e -> searchEvents());
        registerBtn.addActionListener(e -> registerForEvent());

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(eventTable), BorderLayout.CENTER);

        return panel;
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
            JOptionPane.showMessageDialog(this, "Select an event first.");
            return;
        }

        Event event = eventController.getAllEvents().get(row);

        String result = studentController.registerForEvent(event, student.getUserId());

        switch (result) {
            case "registered":
                JOptionPane.showMessageDialog(this, "Successfully registered!");
                break;

            case "waitlisted":
                JOptionPane.showMessageDialog(this, "Event full. You were added to waitlist.");
                break;

            case "already_registered":
                JOptionPane.showMessageDialog(this, "You are already registered.");
                break;

            default:
                JOptionPane.showMessageDialog(this, "Could not register.");
        }
    }


    // ================================
    // PROFILE TAB
    // ================================
    private JPanel createProfileTab() {
        JPanel panel = new JPanel(new BorderLayout());

        JTextArea area = new JTextArea();
        area.setEditable(false);

        area.setText(
                "Name: " + student.getName() + "\n" +
                        "Email: " + student.getEmail() + "\n" +
                        "Department: " + student.getDepartment() + "\n" +
                        "Semester: " + student.getSemester() + "\n"
        );

        panel.add(new JScrollPane(area), BorderLayout.CENTER);

        return panel;
    }
    private JPanel createNotificationPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] cols = {"Message", "Time", "Status"};
        JTable notifTable = new JTable(new DefaultTableModel(cols, 0));

        // Make message column wider
        notifTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        notifTable.getColumnModel().getColumn(0).setPreferredWidth(350); // Message column
        notifTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Time column
        notifTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Status column

        // Row height for readability
        notifTable.setRowHeight(25);

        refreshNotifications(notifTable);

        JButton markAllRead = new JButton("Mark All as Read");
        markAllRead.addActionListener(e -> {
            new NotificationDAO().markAllAsRead(student.getUserId());
            refreshNotifications(notifTable);
        });

        panel.add(new JScrollPane(notifTable), BorderLayout.CENTER);
        panel.add(markAllRead, BorderLayout.SOUTH);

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

    private JTable myEventsTable;

    private JPanel createMyRegistrationsPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] cols = {"Event ID", "Name", "Start", "End", "Venue"};
        myEventsTable = new JTable(new DefaultTableModel(cols, 0));

        refreshMyEventsTable();

        JButton cancelBtn = new JButton("Cancel Registration");
        cancelBtn.addActionListener(e -> cancelSelectedEvent());

        JPanel btnPanel = new JPanel();
        btnPanel.add(cancelBtn);

        panel.add(new JScrollPane(myEventsTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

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
            JOptionPane.showMessageDialog(this, "Select an event first.");
            return;
        }

        int eventId = (int) myEventsTable.getValueAt(row, 0);

        boolean success = studentController.cancelEventRegistration(eventId, student.getUserId());

        JOptionPane.showMessageDialog(this,
                success ? "Registration cancelled." : "Error cancelling registration.");

        refreshMyEventsTable();
    }







}
