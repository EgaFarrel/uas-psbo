package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.*;
import util.Koneksi;

public class PerlengkapanDao implements Dao<Perlengkapan> {

    @Override
    public void simpan(Perlengkapan p) throws SQLException {
        String sql = "INSERT INTO perlengkapan (kode, jenis, nama, stok, tarif_per_hari, keterangan) VALUES (?,?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p, false);
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Perlengkapan p) throws SQLException {
        String sql = "UPDATE perlengkapan SET jenis=?, nama=?, stok=?, tarif_per_hari=?, keterangan=? WHERE kode=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p, true);
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Perlengkapan p) throws SQLException {
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM perlengkapan WHERE kode=?")) {
            ps.setString(1, p.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Perlengkapan> cariSemua() throws SQLException {
        return cari("");
    }

    // overloading: cari(kata) dan cari(kata, jenis)
    public List<Perlengkapan> cari(String kata) throws SQLException {
        return cari(kata, "");
    }

    public List<Perlengkapan> cari(String kata, String jenis) throws SQLException {
        String sql = "SELECT * FROM perlengkapan WHERE (nama LIKE ? OR kode LIKE ?) AND jenis LIKE ? ORDER BY kode";
        List<Perlengkapan> hasil = new ArrayList<>();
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

    // jenis di kolom tabel menentukan subclass yang dibuat
    static Perlengkapan dariBaris(ResultSet rs) throws SQLException {
        String k = rs.getString("keterangan");
        return rs.getString("jenis").equals("KAMERA")
            ? new Kamera(rs.getString("kode"), rs.getString("nama"), rs.getInt("stok"), rs.getInt("tarif_per_hari"), k)
            : new Aksesori(rs.getString("kode"), rs.getString("nama"), rs.getInt("stok"), rs.getInt("tarif_per_hari"), k);
    }

    // update=true: urutan kolom sama tapi kode di akhir (untuk WHERE)
    private void isi(PreparedStatement ps, Perlengkapan p, boolean update) throws SQLException {
        boolean kamera = p instanceof Kamera;
        String ket = kamera ? ((Kamera) p).getMerek() : ((Aksesori) p).getKategori();
        int i = 1;
        if (!update) ps.setString(i++, p.getKode());
        ps.setString(i++, kamera ? "KAMERA" : "AKSESORI");
        ps.setString(i++, p.getNama());
        ps.setInt(i++, p.getStok());
        ps.setInt(i++, p.getTarifPerHari());
        ps.setString(i++, ket);
        if (update) ps.setString(i, p.getKode());
    }
}
