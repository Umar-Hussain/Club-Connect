package dao;

import java.sql.*;

public class ClubAdminDAO {

    public boolean createAdminRequest(int adminId, String name, String email,
                                      String clubName, String clubDesc) {

        String sql = """
            INSERT INTO club_admin_requests 
            (admin_id, full_name, email, club_name, description)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, adminId);
            stmt.setString(2, name);
            stmt.setString(3, email);
            stmt.setString(4, clubName);
            stmt.setString(5, clubDesc);

            stmt.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public int getManagedClubId(int adminId) {
        String sql = "SELECT club_id FROM club_admins WHERE admin_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, adminId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) return rs.getInt("club_id");

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }
}
