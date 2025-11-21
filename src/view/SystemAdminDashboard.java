package view;

import controller.ClubController;
import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SystemAdminDashboard extends JPanel {
    private SystemAdmin systemAdmin;
    private ClubController clubController;
    private JTable clubRequestsTable;

    public SystemAdminDashboard(SystemAdmin systemAdmin) {
        this.systemAdmin = systemAdmin;
        this.clubController = new ClubController();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Club Requests", createClubRequestsPanel());
        tabbedPane.addTab("All Clubs", createAllClubsPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createClubRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] columns = {"Club Name", "Admin Name", "Admin Email", "Description"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        List<Club> pendingClubs = clubController.getPendingClubs();
        for (Club c : pendingClubs) {
            model.addRow(new Object[]{
                    c.getName(),
                    c.getAdmin().getName(),
                    c.getAdmin().getEmail(),
                    c.getDescription()
            });
        }

        clubRequestsTable = new JTable(model);

        JButton approveBtn = new JButton("Approve Club");
        JButton rejectBtn = new JButton("Reject Club");

        approveBtn.setBackground(new Color(16, 185, 129));
        approveBtn.setForeground(Color.WHITE);
        rejectBtn.setBackground(new Color(239, 68, 68));
        rejectBtn.setForeground(Color.WHITE);

        JPanel btnPanel = new JPanel();
        btnPanel.add(approveBtn);
        btnPanel.add(rejectBtn);

        panel.add(new JScrollPane(clubRequestsTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        approveBtn.addActionListener(e -> approveClubRequest());
        rejectBtn.addActionListener(e -> rejectClubRequest());

        return panel;
    }

    private JPanel createAllClubsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        String[] columns = {"Club Name", "Admin", "Members", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        List<Club> clubs = clubController.getAllClubs();
        for (Club c : clubs) {
            model.addRow(new Object[]{
                    c.getName(),
                    c.getAdmin().getName(),
                    c.getMembers().size(),
                    "Active"
            });
        }

        JTable clubsTable = new JTable(model);
        panel.add(new JScrollPane(clubsTable), BorderLayout.CENTER);

        return panel;
    }

    private void approveClubRequest() {
        int row = clubRequestsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a club request",
                    "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Club club = clubController.getPendingClubs().get(row);

        if (clubController.approveClub(club)) {
            JOptionPane.showMessageDialog(this,
                    "Club '" + club.getName() + "' approved!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshClubRequestsTable();
        }
    }

    private void rejectClubRequest() {
        int row = clubRequestsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a club request",
                    "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Club club = clubController.getPendingClubs().get(row);

        if (clubController.rejectClub(club)) {
            JOptionPane.showMessageDialog(this, "Club request rejected",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshClubRequestsTable();
        }
    }

    private void refreshClubRequestsTable() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Club Name", "Admin Name", "Admin Email", "Description"}, 0);

        List<Club> pendingClubs = clubController.getPendingClubs();
        for (Club c : pendingClubs) {
            model.addRow(new Object[]{
                    c.getName(),
                    c.getAdmin().getName(),
                    c.getAdmin().getEmail(),
                    c.getDescription()
            });
        }

        clubRequestsTable.setModel(model);
    }
}