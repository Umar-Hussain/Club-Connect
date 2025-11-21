package model;

import java.util.ArrayList;
import java.util.List;

public class Club {
    private String name;
    private String description;
    private ClubAdmin admin;
    private List<Student> members;
    private List<Student> pendingMembers;

    public Club(String name, String description, ClubAdmin admin) {
        this.name = name;
        this.description = description;
        this.admin = admin;
        this.members = new ArrayList<>();
        this.pendingMembers = new ArrayList<>();
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public ClubAdmin getAdmin() { return admin; }
    public List<Student> getMembers() { return members; }
    public List<Student> getPendingMembers() { return pendingMembers; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() { return name; }
}