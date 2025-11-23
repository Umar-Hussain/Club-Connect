package controller;

import dao.*;
import model.*;

import java.util.ArrayList;

public class SystemAdminController {

    private UserDAO userDAO = new UserDAO();
    private StudentDAO studentDAO = new StudentDAO();
    private ClubDAO clubDAO = new ClubDAO();
    private ClubJoinRequestDAO requestDAO = new ClubJoinRequestDAO();
    private EventDAO eventDAO = new EventDAO();
    private RegistrationDAO regDAO = new RegistrationDAO();
    private NotificationDAO notificationDAO = new NotificationDAO();

    // =========================================
    // USERS
    // =========================================
    public ArrayList<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    public boolean deleteUser(int userId) {
        // Optional: Clear notifications
        notificationDAO.markAllAsRead(userId);
        return userDAO.deleteUser(userId);
    }




    public ArrayList<Student> getAllStudents() {
        return studentDAO.getAllStudents();
    }

    // =========================================
    // CLUBS
    // =========================================
    public ArrayList<Club> getAllClubs() {
        return clubDAO.getAllClubs();
    }

    public int createClub(String name, String description, int adminUserId) {
        return clubDAO.createClub(name, description, adminUserId);
    }





    public boolean deleteClub(int clubId) {

        // 1. Delete join requests
        requestDAO.deleteRequestsForClub(clubId);

        // 2. Delete event registrations & waitlist
        ArrayList<Event> events = eventDAO.getEventsByClub(clubId);
        for (Event e : events) {
            regDAO.deleteAllRegistrationsForEvent(e.getEventId());
            regDAO.deleteAllWaitlistForEvent(e.getEventId());
        }

        // 3. Delete events
        eventDAO.deleteEventsByClub(clubId);

        // 4. Delete members
        clubDAO.deleteAllMembers(clubId);

        // 5. Delete club
        return clubDAO.deleteClub(clubId);
    }

    // =========================================
    // EVENTS
    // =========================================
    public ArrayList<Event> getAllEvents() {
        return eventDAO.getAllEvents();
    }

    public boolean deleteEvent(int eventId) {
        regDAO.deleteAllRegistrationsForEvent(eventId);
        regDAO.deleteAllWaitlistForEvent(eventId);
        return eventDAO.deleteEvent(eventId);
    }

    // =========================================
    // ADMIN MANAGEMENT
    // =========================================
    public boolean createClubAdmin(String username, String password, String name, String email) {
        return userDAO.createUser(username, password, "club_admin");
    }



    // =========================================
    // NOTIFICATIONS
    // =========================================
    public void sendNotificationToUser(int userId, String message) {
        notificationDAO.sendNotification(userId, message);
    }

    public void broadcastToAll(String message) {
        ArrayList<User> all = userDAO.getAllUsers();
        for (User u : all) {
            notificationDAO.sendNotification(u.getUserId(), "[Broadcast] " + message);
        }
    }

    public ArrayList<ClubAdmin> getAllAdmins() {
        ArrayList<User> users = userDAO.getUsersByRole("club_admin");
        ArrayList<ClubAdmin> admins = new ArrayList<>();

        for (User u : users) {
            if (u instanceof ClubAdmin) {
                admins.add((ClubAdmin) u);
            }
        }
        return admins;
    }

}
