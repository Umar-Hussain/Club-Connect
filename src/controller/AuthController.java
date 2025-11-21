package controller;

import model.*;
import util.DataManager;
import java.util.Optional;

public class AuthController {
    private DataManager dataManager;

    public AuthController() {
        this.dataManager = DataManager.getInstance();
    }

    public User login(String email, String password, String role) {
        switch (role) {
            case "Student":
                return dataManager.getStudents().stream()
                        .filter(s -> s.getEmail().equals(email) && s.getPassword().equals(password))
                        .findFirst()
                        .orElse(null);

            case "Club Admin":
                return dataManager.getClubAdmins().stream()
                        .filter(a -> a.getEmail().equals(email) && a.getPassword().equals(password))
                        .findFirst()
                        .orElse(null);

            case "System Admin":
                return dataManager.getSystemAdmins().stream()
                        .filter(a -> a.getEmail().equals(email) && a.getPassword().equals(password))
                        .findFirst()
                        .orElse(null);

            default:
                return null;
        }
    }

    public boolean registerStudent(String name, String id, String email,
                                   String password, String department) {
        // Check if email already exists
        if (dataManager.getStudents().stream()
                .anyMatch(s -> s.getEmail().equals(email))) {
            return false;
        }

        Student student = new Student(name, id, email, department, password);
        dataManager.addStudent(student);
        return true;
    }

    public boolean registerClubAdmin(String name, String email, String password,
                                     String clubName, String clubDescription) {
        // Check if email already exists
        if (dataManager.getClubAdmins().stream()
                .anyMatch(a -> a.getEmail().equals(email))) {
            return false;
        }

        ClubAdmin admin = new ClubAdmin(name, email, password);
        Club club = new Club(clubName, clubDescription, admin);
        admin.setManagedClub(club);

        dataManager.addPendingClub(club);
        dataManager.addClubAdmin(admin);
        return true;
    }
}