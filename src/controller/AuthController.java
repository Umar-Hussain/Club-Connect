package controller;

import dao.UserDAO;
import dao.StudentDAO;
import dao.ClubAdminDAO;
import model.User;
import model.Student;
import model.ClubAdmin;
import model.SystemAdmin;

public class AuthController {

    private UserDAO userDAO = new UserDAO();
    private StudentDAO studentDAO = new StudentDAO();
    private ClubAdminDAO clubAdminDAO = new ClubAdminDAO();

    // ---------------------------
    // LOGIN
    // ---------------------------
    public User login(String username, String password) {
        return userDAO.login(username, password);
    }

    // ---------------------------
    // REGISTER STUDENT
    // ---------------------------
    public boolean registerStudent(String username, String password,
                                   String name, String email,
                                   String studentId, String department) {

        // 1) Create User
        int userId = userDAO.createUserFull(username, password, "student");
        if (userId == -1) return false;

        // 2) Create Student Profile
        Student s = new Student(
                userId,
                name,
                email,
                department,
                1 // default semester
        );

        return studentDAO.createStudent(s);
    }

    // ---------------------------
    // REGISTER CLUB ADMIN
    // ---------------------------
    public boolean registerClubAdmin(String username, String password,
                                     String name, String email,
                                     String clubName, String clubDesc) {

        // 1) Create User
        int adminId = userDAO.createUserFull(username, password, "club_admin");
        if (adminId == -1) return false;

        // 2) Save club admin profile request
        return clubAdminDAO.createAdminRequest(adminId, name, email, clubName, clubDesc);
    }

    // ---------------------------
    // LOAD DASHBOARD DATA
    // ---------------------------
    public Object loadUserDashboardData(User user) {

        switch (user.getRole()) {

            case "student":
                return studentDAO.getStudentById(user.getUserId());

            case "club_admin":
                return clubAdminDAO.getManagedClubId(user.getUserId());

            case "system_admin":
                return "system_admin";

            default:
                return null;
        }
    }
}
