package util;

import model.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DataManager {
    private static DataManager instance;

    private List<Student> students;
    private List<ClubAdmin> clubAdmins;
    private List<SystemAdmin> systemAdmins;
    private List<Club> clubs;
    private List<Club> pendingClubs;
    private List<Event> events;

    private DataManager() {
        students = new ArrayList<>();
        clubAdmins = new ArrayList<>();
        systemAdmins = new ArrayList<>();
        clubs = new ArrayList<>();
        pendingClubs = new ArrayList<>();
        events = new ArrayList<>();
        seedMockData();
    }

    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    // Getters
    public List<Student> getStudents() { return students; }
    public List<ClubAdmin> getClubAdmins() { return clubAdmins; }
    public List<SystemAdmin> getSystemAdmins() { return systemAdmins; }
    public List<Club> getClubs() { return clubs; }
    public List<Club> getPendingClubs() { return pendingClubs; }
    public List<Event> getEvents() { return events; }

    // Add methods
    public void addStudent(Student student) { students.add(student); }
    public void addClubAdmin(ClubAdmin admin) { clubAdmins.add(admin); }
    public void addSystemAdmin(SystemAdmin admin) { systemAdmins.add(admin); }
    public void addClub(Club club) { clubs.add(club); }
    public void addPendingClub(Club club) { pendingClubs.add(club); }
    public void addEvent(Event event) { events.add(event); }

    // Remove methods
    public void removeClubAdmin(ClubAdmin admin) { clubAdmins.remove(admin); }
    public void removePendingClub(Club club) { pendingClubs.remove(club); }

    // Move club from pending to approved
    public void approveClub(Club club) {
        pendingClubs.remove(club);
        clubs.add(club);
    }

    private void seedMockData() {
        // System Admin
        SystemAdmin sysAdmin = new SystemAdmin("Admin User", "admin@clubconnect.com", "admin123");
        systemAdmins.add(sysAdmin);

        // Students
        Student s1 = new Student("Umar Hussain", "23I-0701", "umar@example.com", "CS", "pass123");
        Student s2 = new Student("Shahzaib Khan", "23I-0850", "shah@example.com", "SE", "pass123");
        students.add(s1);
        students.add(s2);

        // Club Admins and Clubs
        ClubAdmin ca1 = new ClubAdmin("Ali Ahmed", "ali@example.com", "pass123");
        Club c1 = new Club("Chess Club", "Chess enthusiasts and tournaments", ca1);
        ca1.setManagedClub(c1);
        clubs.add(c1);
        clubAdmins.add(ca1);

        ClubAdmin ca2 = new ClubAdmin("Sara Khan", "sara@example.com", "pass123");
        Club c2 = new Club("Robotics Club", "Build and compete with robots", ca2);
        ca2.setManagedClub(c2);
        clubs.add(c2);
        clubAdmins.add(ca2);

        // Events
        Event e1 = new Event("Chess Blitz Tournament", c1, LocalDateTime.now().plusDays(1),
                "Auditorium", 50, "Fast-paced chess tournament");
        Event e2 = new Event("Arduino Workshop", c2, LocalDateTime.now().plusDays(2),
                "Lab 201", 30, "Hands-on Arduino programming");
        events.add(e1);
        events.add(e2);

        // Add some members
        c1.getMembers().add(s1);
        s1.getJoinedClubs().add(c1);
    }
}