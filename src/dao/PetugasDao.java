package dao;

import java.sql.*;
import model.Petugas;
import util.Koneksi;

public class PetugasDao {

    // mengembalikan null bila username/password salah
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM petugas WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Petugas(rs.getInt("id_petugas"), rs.getString("username"), "", rs.getString("nama"));
            }
        }
    }
}
