package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.*;
import util.Koneksi;

public class PenyewaDao implements Dao<Penyewa> {

    @Override
    public void simpan(Penyewa p) throws SQLException {
        String sql = "INSERT INTO penyewa (jenis, nama, no_hp, no_identitas, keterangan) VALUES (?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Penyewa p) throws SQLException {
        String sql = "UPDATE penyewa SET jenis=?, nama=?, no_hp=?, no_identitas=?, keterangan=? WHERE id_penyewa=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Penyewa p) throws SQLException {
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM penyewa WHERE id_penyewa=?")) {
            ps.setInt(1, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Penyewa> cariSemua() throws SQLException {
        return cari("");
    }

    // overloading: cari(kata) dan cari(kata, jenis)
    public List<Penyewa> cari(String kata) throws SQLException {
        return cari(kata, "");
    }

    public List<Penyewa> cari(String kata, String jenis) throws SQLException {
        String sql = "SELECT * FROM penyewa WHERE (nama LIKE ? OR no_identitas LIKE ?) AND jenis LIKE ? ORDER BY id_penyewa";
        List<Penyewa> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            ps.setString(3, jenis.isEmpty() ? "%" : jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(dariBaris(rs));
            }
        }
        return hasil;
    }

    static Penyewa dariBaris(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_penyewa");
        String nama = rs.getString("nama"), hp = rs.getString("no_hp");
        String ident = rs.getString("no_identitas"), ket = rs.getString("keterangan");
        return rs.getString("jenis").equals("MAHASISWA")
            ? new Mahasiswa(id, nama, hp, ident, ket)
            : new Umum(id, nama, hp, ident, ket);
    }

    private void isi(PreparedStatement ps, Penyewa p) throws SQLException {
        boolean mhs = p instanceof Mahasiswa;
        ps.setString(1, mhs ? "MAHASISWA" : "UMUM");
        ps.setString(2, p.getNama());
        ps.setString(3, p.getNoHp());
        ps.setString(4, mhs ? ((Mahasiswa) p).getNim() : ((Umum) p).getNik());
        ps.setString(5, mhs ? ((Mahasiswa) p).getProdi() : ((Umum) p).getPekerjaan());
    }
}
