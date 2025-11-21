package model;

public class ClubAdmin extends User {
    private Club managedClub;

    public ClubAdmin(String name, String email, String password) {
        super(name, email, password);
    }

    public Club getManagedClub() { return managedClub; }
    public void setManagedClub(Club club) { this.managedClub = club; }
}