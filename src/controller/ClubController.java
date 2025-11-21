package controller;

import model.*;
import util.DataManager;
import java.util.List;
import java.util.stream.Collectors;

public class ClubController {
    private DataManager dataManager;

    public ClubController() {
        this.dataManager = DataManager.getInstance();
    }

    public List<Club> getAllClubs() {
        return dataManager.getClubs();
    }

    public List<Club> searchClubs(String query) {
        return dataManager.getClubs().stream()
                .filter(c -> c.getName().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
    }

    public boolean requestMembership(Student student, Club club) {
        if (club.getMembers().contains(student)) {
            return false; // Already a member
        }
        if (club.getPendingMembers().contains(student)) {
            return false; // Request already pending
        }
        club.getPendingMembers().add(student);
        return true;
    }

    public void approveMember(Club club, Student student) {
        club.getPendingMembers().remove(student);
        club.getMembers().add(student);
        student.getJoinedClubs().add(club);
    }

    public void rejectMember(Club club, Student student) {
        club.getPendingMembers().remove(student);
    }

    public boolean approveClub(Club club) {
        if (!dataManager.getPendingClubs().contains(club)) {
            return false;
        }
        dataManager.approveClub(club);
        return true;
    }

    public boolean rejectClub(Club club) {
        if (!dataManager.getPendingClubs().contains(club)) {
            return false;
        }
        ClubAdmin admin = club.getAdmin();
        dataManager.removePendingClub(club);
        dataManager.removeClubAdmin(admin);
        return true;
    }

    public List<Club> getPendingClubs() {
        return dataManager.getPendingClubs();
    }
}