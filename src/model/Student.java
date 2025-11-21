package model;

import java.util.ArrayList;
import java.util.List;

public class Student extends User {
    private String studentId;
    private String department;
    private List<Club> joinedClubs;

    public Student(String name, String id, String email, String dept, String pass) {
        super(name, email, pass);
        this.studentId = id;
        this.department = dept;
        this.joinedClubs = new ArrayList<>();
    }

    public String getStudentId() { return studentId; }
    public String getDepartment() { return department; }
    public List<Club> getJoinedClubs() { return joinedClubs; }

    public void setStudentId(String studentId) { this.studentId = studentId; }
    public void setDepartment(String department) { this.department = department; }
}